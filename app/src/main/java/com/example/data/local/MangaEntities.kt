package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
  @PrimaryKey val mangaId: String,
  val title: String,
  val altTitle: String?,
  val description: String,
  val coverUrl: String?,
  val originalLanguage: String,
  val status: String,
  val author: String,
  val year: Int?,
  val contentRating: String,
  val tagsSerialized: String,
  val bookmarkedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "downloaded_chapters")
data class DownloadedChapterEntity(
  @PrimaryKey val chapterId: String,
  val mangaId: String,
  val mangaTitle: String,
  val mangaCoverUrl: String?,
  val mangaOriginalLanguage: String,
  val mangaAuthor: String,
  val mangaDescription: String,
  val chapterNumber: String?,
  val chapterVolume: String?,
  val chapterTitle: String?,
  val translatedLanguage: String,
  val scanlationGroup: String,
  val pageCount: Int,
  val downloadedPages: Int,
  val totalBytes: Long,
  val status: String,
  val localDirPath: String,
  val downloadedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "read_history")
data class ReadHistoryEntity(
  @PrimaryKey val chapterId: String,
  val mangaId: String,
  val chapterNumber: String?,
  val lastPage: Int,
  val totalPages: Int,
  val isCompleted: Boolean,
  val readAt: Long = System.currentTimeMillis(),
)
