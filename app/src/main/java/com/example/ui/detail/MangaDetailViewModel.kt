package com.example.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.DownloadedChapterEntity
import com.example.data.local.ReadHistoryEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.MangaRepository
import com.example.domain.model.ChapterItem
import com.example.domain.model.DownloadStatus
import com.example.domain.model.MangaItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MangaDetailUiState(
  val manga: MangaItem? = null,
  val chapters: List<ChapterItem> = emptyList(),
  val selectedChapterLang: String = "",
  val isLoadingManga: Boolean = true,
  val isLoadingChapters: Boolean = true,
  val errorMessage: String? = null,
  val latestReadChapterId: String? = null,
  val useDataSaver: Boolean = false,
)

class MangaDetailViewModel(
  private val mangaId: String,
  private val repository: MangaRepository,
  private val preferences: UserPreferencesRepository,
) : ViewModel() {

  private val _manga = MutableStateFlow<MangaItem?>(null)
  private val _rawChapters = MutableStateFlow<List<ChapterItem>>(emptyList())
  private val _selectedChapterLang = MutableStateFlow("")
  private val _isLoadingManga = MutableStateFlow(true)
  private val _isLoadingChapters = MutableStateFlow(true)
  private val _errorMessage = MutableStateFlow<String?>(null)

  val uiState: StateFlow<MangaDetailUiState> =
    combine(
      _manga,
      repository.observeIsBookmarked(mangaId),
      _rawChapters,
      repository.observeDownloadsForManga(mangaId),
      repository.observeReadHistoryForManga(mangaId),
      _selectedChapterLang,
      _isLoadingManga,
      _isLoadingChapters,
      _errorMessage,
      preferences.useDataSaver,
    ) { values ->
      val manga = values[0] as MangaItem?
      val isBookmarked = values[1] as Boolean
      @Suppress("UNCHECKED_CAST")
      val chapters = values[2] as List<ChapterItem>
      @Suppress("UNCHECKED_CAST")
      val downloads = values[3] as List<DownloadedChapterEntity>
      @Suppress("UNCHECKED_CAST")
      val history = values[4] as List<ReadHistoryEntity>
      val chapterLang = values[5] as String
      val loadingManga = values[6] as Boolean
      val loadingChapters = values[7] as Boolean
      val error = values[8] as String?
      val dataSaver = values[9] as Boolean

      val downloadMap = downloads.associateBy { it.chapterId }
      val historyMap = history.associateBy { it.chapterId }

      val enrichedChapters = chapters.map { ch ->
        val dl = downloadMap[ch.id]
        val hist = historyMap[ch.id]
        val isCompleted = dl?.status == DownloadStatus.COMPLETED.name
        val isDownloading = dl?.status == DownloadStatus.DOWNLOADING.name
        val progress = if (dl != null && dl.pageCount > 0) {
          dl.downloadedPages.toFloat() / dl.pageCount.toFloat()
        } else 0f

        ch.copy(
          isDownloaded = isCompleted,
          isDownloading = isDownloading,
          downloadProgress = progress.coerceIn(0f, 1f),
          isRead = hist?.isCompleted == true,
          lastReadPage = hist?.lastPage ?: 0,
        )
      }

      MangaDetailUiState(
        manga = manga?.copy(isBookmarked = isBookmarked),
        chapters = enrichedChapters,
        selectedChapterLang = chapterLang,
        isLoadingManga = loadingManga,
        isLoadingChapters = loadingChapters,
        errorMessage = error,
        latestReadChapterId = history.maxByOrNull { it.readAt }?.chapterId,
        useDataSaver = dataSaver,
      )
    }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MangaDetailUiState(),
      )

  init {
    viewModelScope.launch {
      val preferred = preferences.preferredChapterLanguage.first()
      _selectedChapterLang.value = preferred
      loadDetailAndChapters()
    }
  }

  fun selectChapterLanguage(langCode: String) {
    if (_selectedChapterLang.value == langCode) return
    _selectedChapterLang.value = langCode
    loadChaptersOnly()
  }

  fun refresh() {
    loadDetailAndChapters()
  }

  private fun loadDetailAndChapters() {
    viewModelScope.launch {
      _isLoadingManga.value = true
      _isLoadingChapters.value = true
      _errorMessage.value = null

      val detailResult = repository.getMangaDetail(mangaId)
      detailResult.fold(
        onSuccess = { _manga.value = it },
        onFailure = { e ->
          _errorMessage.value = e.localizedMessage ?: "Gagal memuat detail manga."
        },
      )
      _isLoadingManga.value = false

      loadChaptersSuspend()
    }
  }

  private fun loadChaptersOnly() {
    viewModelScope.launch {
      _isLoadingChapters.value = true
      loadChaptersSuspend()
    }
  }

  private suspend fun loadChaptersSuspend() {
    val result = repository.getMangaChapters(
      mangaId = mangaId,
      translatedLanguage = _selectedChapterLang.value,
    )
    result.fold(
      onSuccess = { list ->
        // If user selected a specific language and it returned 0 chapters, auto-fallback once to all languages
        if (list.isEmpty() && _selectedChapterLang.value.isNotBlank()) {
          val fallback = repository.getMangaChapters(mangaId = mangaId, translatedLanguage = "")
          fallback.onSuccess { allList ->
            if (allList.isNotEmpty()) {
              _selectedChapterLang.value = ""
              _rawChapters.value = allList
            } else {
              _rawChapters.value = emptyList()
            }
          }
        } else {
          _rawChapters.value = list
        }
      },
      onFailure = { e ->
        if (_rawChapters.value.isEmpty() && _errorMessage.value == null) {
          _errorMessage.value = e.localizedMessage ?: "Gagal memuat daftar chapter."
        }
      },
    )
    _isLoadingChapters.value = false
  }

  fun toggleBookmark() {
    val current = _manga.value ?: return
    viewModelScope.launch { repository.toggleBookmark(current) }
  }

  fun downloadChapter(chapter: ChapterItem) {
    val current = _manga.value ?: return
    repository.downloadChapter(current, chapter, uiState.value.useDataSaver)
  }

  fun downloadFirstChapters(limit: Int = 5) {
    val current = _manga.value ?: return
    val targets = uiState.value.chapters
      .filter { !it.isDownloaded && !it.isDownloading && it.externalUrl.isNullOrBlank() }
      .take(limit)
    targets.forEach { chapter ->
      repository.downloadChapter(current, chapter, uiState.value.useDataSaver)
    }
  }

  fun cancelDownload(chapterId: String) {
    repository.cancelDownload(chapterId)
  }

  fun deleteDownload(chapterId: String) {
    viewModelScope.launch { repository.deleteDownload(chapterId) }
  }

  companion object {
    fun factory(
      mangaId: String,
      repository: MangaRepository,
      preferences: UserPreferencesRepository,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          MangaDetailViewModel(mangaId, repository, preferences) as T
      }
  }
}
