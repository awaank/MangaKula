package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MangaKulaDao {

  // --- Bookmarks ---
  @Query("SELECT * FROM bookmarks ORDER BY bookmarkedAt DESC")
  fun observeBookmarks(): Flow<List<BookmarkEntity>>

  @Query("SELECT mangaId FROM bookmarks")
  fun observeBookmarkIds(): Flow<List<String>>

  @Query("SELECT * FROM bookmarks WHERE mangaId = :mangaId LIMIT 1")
  suspend fun getBookmarkById(mangaId: String): BookmarkEntity?

  @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE mangaId = :mangaId)")
  fun observeIsBookmarked(mangaId: String): Flow<Boolean>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBookmark(bookmark: BookmarkEntity)

  @Query("DELETE FROM bookmarks WHERE mangaId = :mangaId")
  suspend fun deleteBookmark(mangaId: String)

  // --- Downloaded Chapters ---
  @Query("SELECT * FROM downloaded_chapters ORDER BY downloadedAt DESC")
  fun observeAllDownloads(): Flow<List<DownloadedChapterEntity>>

  @Query("SELECT * FROM downloaded_chapters WHERE mangaId = :mangaId ORDER BY downloadedAt DESC")
  fun observeDownloadsForManga(mangaId: String): Flow<List<DownloadedChapterEntity>>

  @Query("SELECT * FROM downloaded_chapters WHERE chapterId = :chapterId LIMIT 1")
  suspend fun getDownloadedChapter(chapterId: String): DownloadedChapterEntity?

  @Query("SELECT * FROM downloaded_chapters WHERE mangaId = :mangaId AND status = 'COMPLETED'")
  suspend fun getCompletedChaptersForManga(mangaId: String): List<DownloadedChapterEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertDownload(download: DownloadedChapterEntity)

  @Query(
    "UPDATE downloaded_chapters SET downloadedPages = :pages, totalBytes = :bytes, status = :status WHERE chapterId = :chapterId"
  )
  suspend fun updateDownloadProgress(chapterId: String, pages: Int, bytes: Long, status: String)

  @Query("DELETE FROM downloaded_chapters WHERE chapterId = :chapterId")
  suspend fun deleteDownload(chapterId: String)

  @Query("DELETE FROM downloaded_chapters WHERE mangaId = :mangaId")
  suspend fun deleteDownloadsForManga(mangaId: String)

  // --- Read History ---
  @Query("SELECT * FROM read_history WHERE mangaId = :mangaId ORDER BY readAt DESC")
  fun observeReadHistoryForManga(mangaId: String): Flow<List<ReadHistoryEntity>>

  @Query("SELECT * FROM read_history ORDER BY readAt DESC")
  fun observeAllReadHistory(): Flow<List<ReadHistoryEntity>>

  @Query("SELECT * FROM read_history WHERE chapterId = :chapterId LIMIT 1")
  suspend fun getReadHistoryForChapter(chapterId: String): ReadHistoryEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertReadHistory(history: ReadHistoryEntity)
}
