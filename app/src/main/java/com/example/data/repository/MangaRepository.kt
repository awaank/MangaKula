package com.example.data.repository

import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedChapterEntity
import com.example.data.local.MangaKulaDao
import com.example.data.local.ReadHistoryEntity
import com.example.data.remote.MangaDexApiService
import com.example.data.remote.toDomain
import com.example.domain.model.ChapterItem
import com.example.domain.model.DownloadStatus
import com.example.domain.model.MangaItem
import com.example.domain.model.MangaTag
import com.example.domain.model.ReaderPage
import com.example.domain.model.SortOption
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MangaRepository(
  private val apiService: MangaDexApiService,
  private val dao: MangaKulaDao,
  private val downloadManager: ChapterDownloadManager,
) {
  private var cachedTags: List<MangaTag> = emptyList()

  fun observeBookmarks(): Flow<List<MangaItem>> =
    dao.observeBookmarks().map { entities ->
      entities.map { entity -> entity.toDomain() }
    }

  fun observeBookmarkIds(): Flow<Set<String>> =
    dao.observeBookmarkIds().map { it.toSet() }

  fun observeIsBookmarked(mangaId: String): Flow<Boolean> =
    dao.observeIsBookmarked(mangaId)

  fun observeAllDownloads(): Flow<List<DownloadedChapterEntity>> =
    dao.observeAllDownloads()

  fun observeDownloadsForManga(mangaId: String): Flow<List<DownloadedChapterEntity>> =
    dao.observeDownloadsForManga(mangaId)

  fun observeReadHistoryForManga(mangaId: String): Flow<List<ReadHistoryEntity>> =
    dao.observeReadHistoryForManga(mangaId)

  fun observeAllReadHistory(): Flow<List<ReadHistoryEntity>> =
    dao.observeAllReadHistory()

  suspend fun getTags(): List<MangaTag> {
    if (cachedTags.isNotEmpty()) return cachedTags
    return try {
      val response = apiService.getTags()
      val mapped = response.data
        .map { dto ->
          MangaTag(
            id = dto.id,
            name = dto.attributes.name["en"] ?: dto.attributes.name.values.firstOrNull() ?: "Tag",
            group = dto.attributes.group ?: "genre",
          )
        }
        .sortedBy { it.name }
      cachedTags = mapped
      mapped
    } catch (ce: CancellationException) {
      throw ce
    } catch (_: Exception) {
      emptyList()
    }
  }

  suspend fun searchManga(
    query: String = "",
    originalLanguage: String = "",
    translatedLanguage: String = "",
    includedTagIds: List<String> = emptyList(),
    sortOption: SortOption = SortOption.POPULAR,
    offset: Int = 0,
    limit: Int = 24,
  ): Result<List<MangaItem>> {
    return try {
      val origList = originalLanguage.takeIf { it.isNotBlank() }?.let { listOf(it) }
      val transList = translatedLanguage.takeIf { it.isNotBlank() }?.let { listOf(it) }
      val tagList = includedTagIds.takeIf { it.isNotEmpty() }
      val orderMap = if (query.isNotBlank() && sortOption == SortOption.POPULAR) {
        mapOf("order[relevance]" to "desc")
      } else {
        mapOf(sortOption.apiKey to sortOption.apiDir)
      }

      val response = apiService.searchManga(
        limit = limit,
        offset = offset,
        title = query.trim().takeIf { it.isNotBlank() },
        originalLanguages = origList,
        availableTranslatedLanguages = transList,
        includedTags = tagList,
        order = orderMap,
      )
      Result.success(response.data.map { it.toDomain() })
    } catch (ce: CancellationException) {
      throw ce
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun getMangaDetail(mangaId: String): Result<MangaItem> {
    val isBookmarked = dao.getBookmarkById(mangaId) != null
    return try {
      val response = apiService.getMangaDetail(mangaId)
      Result.success(response.data.toDomain(isBookmarked = isBookmarked, thumbSize = 512))
    } catch (ce: CancellationException) {
      throw ce
    } catch (e: Exception) {
      // Fallback to local bookmark or downloaded chapter metadata for full offline reading
      val bookmark = dao.getBookmarkById(mangaId)
      if (bookmark != null) {
        return Result.success(bookmark.toDomain())
      }
      val offlineChapter = dao.getCompletedChaptersForManga(mangaId).firstOrNull()
      if (offlineChapter != null) {
        return Result.success(
          MangaItem(
            id = offlineChapter.mangaId,
            title = offlineChapter.mangaTitle,
            altTitle = null,
            description = offlineChapter.mangaDescription,
            coverUrl = offlineChapter.mangaCoverUrl,
            originalLanguage = offlineChapter.mangaOriginalLanguage,
            status = "offline",
            author = offlineChapter.mangaAuthor,
            year = null,
            contentRating = "safe",
            tags = emptyList(),
            isBookmarked = false,
          )
        )
      }
      Result.failure(e)
    }
  }

  suspend fun getMangaChapters(
    mangaId: String,
    translatedLanguage: String = "",
  ): Result<List<ChapterItem>> {
    return try {
      val transList = translatedLanguage.takeIf { it.isNotBlank() }?.let { listOf(it) }
      val allChapters = mutableListOf<ChapterItem>()
      var offset = 0
      val limit = 100
      // Fetch up to 200 chapters cleanly
      while (offset < 200) {
        val response = apiService.getMangaFeed(
          mangaId = mangaId,
          limit = limit,
          offset = offset,
          translatedLanguages = transList,
          chapterOrder = "desc",
        )
        allChapters += response.data.map { it.toDomain(mangaId) }
        if (response.data.size < limit || allChapters.size >= response.total) break
        offset += limit
      }
      Result.success(allChapters)
    } catch (ce: CancellationException) {
      throw ce
    } catch (e: Exception) {
      // Offline fallback: return locally downloaded chapters for this manga
      val localChapters = dao.getCompletedChaptersForManga(mangaId)
      if (localChapters.isNotEmpty()) {
        val mapped = localChapters.map { entity ->
          ChapterItem(
            id = entity.chapterId,
            mangaId = entity.mangaId,
            volume = entity.chapterVolume,
            chapter = entity.chapterNumber,
            title = entity.chapterTitle,
            translatedLanguage = entity.translatedLanguage,
            scanlationGroup = entity.scanlationGroup,
            publishAt = null,
            pageCount = entity.pageCount,
            externalUrl = null,
            isDownloaded = true,
          )
        }
        return Result.success(mapped)
      }
      Result.failure(e)
    }
  }

  suspend fun getReaderPages(
    chapterId: String,
    useDataSaver: Boolean = false,
  ): Result<Pair<List<ReaderPage>, Boolean>> {
    // Always prefer local offline pages if downloaded!
    val localPages = downloadManager.getLocalPagesIfAvailable(chapterId)
    if (localPages != null) {
      return Result.success(localPages to true)
    }

    return try {
      val response = apiService.getAtHomeServer(chapterId)
      val baseUrl = response.baseUrl.trimEnd('/')
      val hash = response.chapter.hash
      val files = if (useDataSaver && response.chapter.dataSaver.isNotEmpty()) {
        response.chapter.dataSaver
      } else {
        response.chapter.data
      }
      val segment = if (useDataSaver && response.chapter.dataSaver.isNotEmpty()) "data-saver" else "data"
      val pages = files.mapIndexed { idx, fileName ->
        ReaderPage(
          index = idx,
          imageUrl = "$baseUrl/$segment/$hash/$fileName",
          localFilePath = null,
        )
      }
      if (pages.isEmpty()) {
        Result.failure(IllegalStateException("Chapter ini tidak memiliki halaman gambar di server MangaDex."))
      } else {
        Result.success(pages to false)
      }
    } catch (ce: CancellationException) {
      throw ce
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun toggleBookmark(manga: MangaItem) {
    val existing = dao.getBookmarkById(manga.id)
    if (existing != null) {
      dao.deleteBookmark(manga.id)
    } else {
      dao.insertBookmark(manga.toBookmarkEntity())
    }
  }

  fun downloadChapter(manga: MangaItem, chapter: ChapterItem, useDataSaver: Boolean) {
    downloadManager.enqueueDownload(manga, chapter, useDataSaver)
  }

  fun cancelDownload(chapterId: String) {
    downloadManager.cancelDownload(chapterId)
  }

  suspend fun deleteDownload(chapterId: String) {
    downloadManager.deleteDownload(chapterId)
  }

  suspend fun deleteDownloadsForManga(mangaId: String) {
    downloadManager.deleteDownloadsForManga(mangaId)
  }

  suspend fun saveReadProgress(
    chapterId: String,
    mangaId: String,
    chapterNumber: String?,
    lastPage: Int,
    totalPages: Int,
  ) {
    val completed = totalPages > 0 && lastPage >= (totalPages - 2).coerceAtLeast(0)
    dao.upsertReadHistory(
      ReadHistoryEntity(
        chapterId = chapterId,
        mangaId = mangaId,
        chapterNumber = chapterNumber,
        lastPage = lastPage,
        totalPages = totalPages,
        isCompleted = completed,
        readAt = System.currentTimeMillis(),
      )
    )
  }

  suspend fun getReadHistoryForChapter(chapterId: String): ReadHistoryEntity? =
    dao.getReadHistoryForChapter(chapterId)
}

private fun MangaItem.toBookmarkEntity(): BookmarkEntity {
  val tagsSerialized = tags.joinToString("|") { "${it.id}::${it.name}::${it.group}" }
  return BookmarkEntity(
    mangaId = id,
    title = title,
    altTitle = altTitle,
    description = description,
    coverUrl = coverUrl,
    originalLanguage = originalLanguage,
    status = status,
    author = author,
    year = year,
    contentRating = contentRating,
    tagsSerialized = tagsSerialized,
  )
}

private fun BookmarkEntity.toDomain(): MangaItem {
  val parsedTags = if (tagsSerialized.isBlank()) {
    emptyList()
  } else {
    tagsSerialized.split("|").mapNotNull { entry ->
      val parts = entry.split("::")
      if (parts.size >= 2) {
        MangaTag(
          id = parts[0],
          name = parts[1],
          group = parts.getOrElse(2) { "genre" },
        )
      } else null
    }
  }
  return MangaItem(
    id = mangaId,
    title = title,
    altTitle = altTitle,
    description = description,
    coverUrl = coverUrl,
    originalLanguage = originalLanguage,
    status = status,
    author = author,
    year = year,
    contentRating = contentRating,
    tags = parsedTags,
    isBookmarked = true,
  )
}
