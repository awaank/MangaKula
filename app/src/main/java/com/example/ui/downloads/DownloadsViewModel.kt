package com.example.ui.downloads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.DownloadedChapterEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.MangaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DownloadedMangaGroup(
  val mangaId: String,
  val mangaTitle: String,
  val mangaCoverUrl: String?,
  val originalLanguage: String,
  val author: String,
  val chapters: List<DownloadedChapterEntity>,
  val totalBytes: Long,
)

data class DownloadsUiState(
  val groups: List<DownloadedMangaGroup> = emptyList(),
  val totalStorageBytes: Long = 0L,
  val totalChapterCount: Int = 0,
  val useDataSaver: Boolean = false,
)

class DownloadsViewModel(
  private val repository: MangaRepository,
  private val preferences: UserPreferencesRepository,
) : ViewModel() {

  val uiState: StateFlow<DownloadsUiState> =
    combine(
      repository.observeAllDownloads(),
      preferences.useDataSaver,
    ) { allDownloads, dataSaver ->
      val grouped = allDownloads
        .groupBy { it.mangaId }
        .map { (mangaId, chapters) ->
          val first = chapters.first()
          DownloadedMangaGroup(
            mangaId = mangaId,
            mangaTitle = first.mangaTitle,
            mangaCoverUrl = first.mangaCoverUrl,
            originalLanguage = first.mangaOriginalLanguage,
            author = first.mangaAuthor,
            chapters = chapters.sortedByDescending { it.chapterNumber?.toFloatOrNull() ?: 0f },
            totalBytes = chapters.sumOf { it.totalBytes },
          )
        }
        .sortedByDescending { group -> group.chapters.maxOfOrNull { it.downloadedAt } ?: 0L }

      DownloadsUiState(
        groups = grouped,
        totalStorageBytes = allDownloads.sumOf { it.totalBytes },
        totalChapterCount = allDownloads.count { it.status == "COMPLETED" },
        useDataSaver = dataSaver,
      )
    }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DownloadsUiState(),
      )

  fun cancelDownload(chapterId: String) {
    repository.cancelDownload(chapterId)
  }

  fun deleteChapterDownload(chapterId: String) {
    viewModelScope.launch { repository.deleteDownload(chapterId) }
  }

  fun deleteMangaDownloads(mangaId: String) {
    viewModelScope.launch { repository.deleteDownloadsForManga(mangaId) }
  }

  fun toggleDataSaver(enabled: Boolean) {
    viewModelScope.launch { preferences.setUseDataSaver(enabled) }
  }

  companion object {
    fun factory(
      repository: MangaRepository,
      preferences: UserPreferencesRepository,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          DownloadsViewModel(repository, preferences) as T
      }
  }
}
