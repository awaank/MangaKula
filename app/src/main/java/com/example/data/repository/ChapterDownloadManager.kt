package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.local.DownloadedChapterEntity
import com.example.data.local.MangaKulaDao
import com.example.data.remote.MangaDexApiService
import com.example.domain.model.ChapterItem
import com.example.domain.model.DownloadStatus
import com.example.domain.model.MangaItem
import com.example.domain.model.ReaderPage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap

class ChapterDownloadManager(
  private val context: Context,
  private val apiService: MangaDexApiService,
  private val okHttpClient: OkHttpClient,
  private val dao: MangaKulaDao,
) {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val activeJobs = ConcurrentHashMap<String, Job>()

  private val downloadsRootDir: File
    get() = File(context.filesDir, "mangakula_downloads").apply { mkdirs() }

  fun enqueueDownload(
    manga: MangaItem,
    chapter: ChapterItem,
    useDataSaver: Boolean = false,
  ) {
    if (activeJobs.containsKey(chapter.id)) return
    if (!chapter.externalUrl.isNullOrBlank()) return

    val chapterDir = File(File(downloadsRootDir, manga.id), chapter.id).apply { mkdirs() }

    val job = scope.launch {
      try {
        // Save local cover copy for offline library browsing
        val localCoverPath = saveLocalCoverIfNeeded(manga)

        dao.upsertDownload(
          DownloadedChapterEntity(
            chapterId = chapter.id,
            mangaId = manga.id,
            mangaTitle = manga.title,
            mangaCoverUrl = localCoverPath ?: manga.coverUrl,
            mangaOriginalLanguage = manga.originalLanguage,
            mangaAuthor = manga.author,
            mangaDescription = manga.description,
            chapterNumber = chapter.chapter,
            chapterVolume = chapter.volume,
            chapterTitle = chapter.title,
            translatedLanguage = chapter.translatedLanguage,
            scanlationGroup = chapter.scanlationGroup,
            pageCount = chapter.pageCount.coerceAtLeast(1),
            downloadedPages = 0,
            totalBytes = 0L,
            status = DownloadStatus.DOWNLOADING.name,
            localDirPath = chapterDir.absolutePath,
          )
        )

        val atHome = apiService.getAtHomeServer(chapter.id)
        val baseUrl = atHome.baseUrl.trimEnd('/')
        val hash = atHome.chapter.hash
        val files = if (useDataSaver && atHome.chapter.dataSaver.isNotEmpty()) {
          atHome.chapter.dataSaver
        } else {
          atHome.chapter.data
        }
        val modeSegment = if (useDataSaver && atHome.chapter.dataSaver.isNotEmpty()) "data-saver" else "data"

        if (files.isEmpty()) {
          dao.updateDownloadProgress(chapter.id, 0, 0L, DownloadStatus.FAILED.name)
          return@launch
        }

        dao.upsertDownload(
          DownloadedChapterEntity(
            chapterId = chapter.id,
            mangaId = manga.id,
            mangaTitle = manga.title,
            mangaCoverUrl = localCoverPath ?: manga.coverUrl,
            mangaOriginalLanguage = manga.originalLanguage,
            mangaAuthor = manga.author,
            mangaDescription = manga.description,
            chapterNumber = chapter.chapter,
            chapterVolume = chapter.volume,
            chapterTitle = chapter.title,
            translatedLanguage = chapter.translatedLanguage,
            scanlationGroup = chapter.scanlationGroup,
            pageCount = files.size,
            downloadedPages = 0,
            totalBytes = 0L,
            status = DownloadStatus.DOWNLOADING.name,
            localDirPath = chapterDir.absolutePath,
          )
        )

        var totalBytes = 0L
        files.forEachIndexed { index, fileName ->
          val pageUrl = "$baseUrl/$modeSegment/$hash/$fileName"
          val ext = fileName.substringAfterLast('.', "jpg").take(5)
          val outFile = File(chapterDir, "page_${index.toString().padStart(4, '0')}.$ext")
          val bytes = downloadFile(pageUrl, outFile)
          totalBytes += bytes
          dao.updateDownloadProgress(
            chapterId = chapter.id,
            pages = index + 1,
            bytes = totalBytes,
            status = DownloadStatus.DOWNLOADING.name,
          )
        }

        dao.updateDownloadProgress(
          chapterId = chapter.id,
          pages = files.size,
          bytes = totalBytes,
          status = DownloadStatus.COMPLETED.name,
        )
      } catch (ce: CancellationException) {
        dao.deleteDownload(chapter.id)
        chapterDir.deleteRecursively()
        throw ce
      } catch (e: Exception) {
        Log.e("ChapterDownloadManager", "Failed downloading chapter ${chapter.id}", e)
        dao.updateDownloadProgress(chapter.id, 0, 0L, DownloadStatus.FAILED.name)
      } finally {
        activeJobs.remove(chapter.id)
      }
    }
    activeJobs[chapter.id] = job
  }

  fun cancelDownload(chapterId: String) {
    activeJobs.remove(chapterId)?.cancel()
    scope.launch {
      val existing = dao.getDownloadedChapter(chapterId)
      if (existing != null) {
        File(existing.localDirPath).deleteRecursively()
      }
      dao.deleteDownload(chapterId)
    }
  }

  suspend fun deleteDownload(chapterId: String) {
    activeJobs.remove(chapterId)?.cancel()
    val existing = dao.getDownloadedChapter(chapterId)
    if (existing != null) {
      File(existing.localDirPath).deleteRecursively()
    }
    dao.deleteDownload(chapterId)
  }

  suspend fun deleteDownloadsForManga(mangaId: String) {
    val mangaDownloads = dao.getCompletedChaptersForManga(mangaId)
    mangaDownloads.forEach { activeJobs.remove(it.chapterId)?.cancel() }
    File(downloadsRootDir, mangaId).deleteRecursively()
    dao.deleteDownloadsForManga(mangaId)
  }

  suspend fun getLocalPagesIfAvailable(chapterId: String): List<ReaderPage>? {
    val entity = dao.getDownloadedChapter(chapterId) ?: return null
    if (entity.status != DownloadStatus.COMPLETED.name) return null
    val dir = File(entity.localDirPath)
    if (!dir.exists() || !dir.isDirectory) return null
    val files = dir.listFiles()
      ?.filter { it.isFile && it.name.startsWith("page_") && it.length() > 0L }
      ?.sortedBy { it.name }
      ?: return null
    if (files.isEmpty()) return null
    return files.mapIndexed { idx, file ->
      ReaderPage(
        index = idx,
        imageUrl = null,
        localFilePath = file.absolutePath,
      )
    }
  }

  private fun saveLocalCoverIfNeeded(manga: MangaItem): String? {
    val coverUrl = manga.coverUrl ?: return null
    if (!coverUrl.startsWith("http")) return coverUrl
    val mangaDir = File(downloadsRootDir, manga.id).apply { mkdirs() }
    val coverFile = File(mangaDir, "cover.jpg")
    if (coverFile.exists() && coverFile.length() > 0L) {
      return coverFile.absolutePath
    }
    return try {
      downloadFile(coverUrl, coverFile)
      coverFile.absolutePath
    } catch (_: Exception) {
      null
    }
  }

  private fun downloadFile(url: String, target: File): Long {
    val request = Request.Builder()
      .url(url)
      .header("Referer", "https://mangadex.org/")
      .build()
    okHttpClient.newCall(request).execute().use { response ->
      if (!response.isSuccessful) {
        throw IllegalStateException("HTTP ${response.code} for $url")
      }
      val body = response.body ?: throw IllegalStateException("Empty response body for $url")
      FileOutputStream(target).use { output ->
        body.byteStream().use { input ->
          input.copyTo(output)
        }
      }
    }
    return target.length()
  }
}
