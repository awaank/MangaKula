package com.example.ui.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.MangaRepository
import com.example.domain.model.ChapterItem
import com.example.domain.model.ReaderMode
import com.example.domain.model.ReaderPage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ReaderUiState(
  val mangaTitle: String = "",
  val chapterTitle: String = "",
  val currentChapterId: String = "",
  val pages: List<ReaderPage> = emptyList(),
  val currentPage: Int = 0,
  val isOfflineMode: Boolean = false,
  val readerMode: ReaderMode = ReaderMode.VERTICAL_WEBTOON,
  val isLoading: Boolean = true,
  val errorMessage: String? = null,
  val prevChapterId: String? = null,
  val nextChapterId: String? = null,
)

class ReaderViewModel(
  private val mangaId: String,
  initialChapterId: String,
  private val repository: MangaRepository,
  private val preferences: UserPreferencesRepository,
) : ViewModel() {

  private val _mangaTitle = MutableStateFlow("MangaKula")
  private val _currentChapterId = MutableStateFlow(initialChapterId)
  private val _chapterTitle = MutableStateFlow("")
  private val _chapterNumber = MutableStateFlow<String?>(null)
  private val _pages = MutableStateFlow<List<ReaderPage>>(emptyList())
  private val _currentPage = MutableStateFlow(0)
  private val _isOfflineMode = MutableStateFlow(false)
  private val _isLoading = MutableStateFlow(true)
  private val _errorMessage = MutableStateFlow<String?>(null)
  private val _prevChapterId = MutableStateFlow<String?>(null)
  private val _nextChapterId = MutableStateFlow<String?>(null)

  private var orderedChaptersAsc: List<ChapterItem> = emptyList()

  val uiState: StateFlow<ReaderUiState> =
    combine(
      _mangaTitle,
      _chapterTitle,
      _currentChapterId,
      _pages,
      _currentPage,
      _isOfflineMode,
      preferences.readerMode,
      _isLoading,
      _errorMessage,
      _prevChapterId,
      _nextChapterId,
    ) { values ->
      @Suppress("UNCHECKED_CAST")
      ReaderUiState(
        mangaTitle = values[0] as String,
        chapterTitle = values[1] as String,
        currentChapterId = values[2] as String,
        pages = values[3] as List<ReaderPage>,
        currentPage = values[4] as Int,
        isOfflineMode = values[5] as Boolean,
        readerMode = values[6] as ReaderMode,
        isLoading = values[7] as Boolean,
        errorMessage = values[8] as String?,
        prevChapterId = values[9] as String?,
        nextChapterId = values[10] as String?,
      )
    }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ReaderUiState(currentChapterId = initialChapterId),
      )

  init {
    viewModelScope.launch {
      loadMetadataAndChapter(initialChapterId)
    }
  }

  private suspend fun loadMetadataAndChapter(chapterId: String) {
    repository.getMangaDetail(mangaId).onSuccess { manga ->
      _mangaTitle.value = manga.title
    }
    val preferredLang = preferences.preferredChapterLanguage.first()
    repository.getMangaChapters(mangaId, preferredLang).onSuccess { list ->
      val readable = list.filter { it.externalUrl.isNullOrBlank() }
      orderedChaptersAsc = readable.reversed()
      if (orderedChaptersAsc.none { it.id == chapterId }) {
        // Fallback to all languages so sibling navigation works reliably
        repository.getMangaChapters(mangaId, "").onSuccess { all ->
          orderedChaptersAsc = all.filter { it.externalUrl.isNullOrBlank() }.reversed()
        }
      }
    }
    loadChapter(chapterId)
  }

  fun loadChapter(chapterId: String) {
    viewModelScope.launch {
      _currentChapterId.value = chapterId
      _isLoading.value = true
      _errorMessage.value = null
      _pages.value = emptyList()

      val idx = orderedChaptersAsc.indexOfFirst { it.id == chapterId }
      val meta = orderedChaptersAsc.getOrNull(idx)
      _chapterTitle.value = meta?.displayFullTitle ?: "Chapter"
      _chapterNumber.value = meta?.chapter
      _prevChapterId.value = if (idx > 0) orderedChaptersAsc[idx - 1].id else null
      _nextChapterId.value = if (idx >= 0 && idx < orderedChaptersAsc.lastIndex) orderedChaptersAsc[idx + 1].id else null

      val dataSaver = preferences.useDataSaver.first()
      val result = repository.getReaderPages(chapterId, useDataSaver = dataSaver)
      result.fold(
        onSuccess = { (pagesList, offline) ->
          _pages.value = pagesList
          _isOfflineMode.value = offline
          val savedHistory = repository.getReadHistoryForChapter(chapterId)
          val initialPage = (savedHistory?.lastPage ?: 0).coerceIn(0, (pagesList.size - 1).coerceAtLeast(0))
          _currentPage.value = initialPage
          repository.saveReadProgress(
            chapterId = chapterId,
            mangaId = mangaId,
            chapterNumber = _chapterNumber.value,
            lastPage = initialPage,
            totalPages = pagesList.size,
          )
        },
        onFailure = { e ->
          _errorMessage.value = e.localizedMessage ?: "Gagal memuat halaman chapter."
        },
      )
      _isLoading.value = false
    }
  }

  fun onPageChanged(pageIndex: Int) {
    val total = _pages.value.size
    if (total == 0) return
    val clamped = pageIndex.coerceIn(0, total - 1)
    if (_currentPage.value == clamped) return
    _currentPage.value = clamped
    viewModelScope.launch {
      repository.saveReadProgress(
        chapterId = _currentChapterId.value,
        mangaId = mangaId,
        chapterNumber = _chapterNumber.value,
        lastPage = clamped,
        totalPages = total,
      )
    }
  }

  fun setReaderMode(mode: ReaderMode) {
    viewModelScope.launch { preferences.setReaderMode(mode) }
  }

  fun retry() {
    loadChapter(_currentChapterId.value)
  }

  companion object {
    fun factory(
      mangaId: String,
      chapterId: String,
      repository: MangaRepository,
      preferences: UserPreferencesRepository,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          ReaderViewModel(mangaId, chapterId, repository, preferences) as T
      }
  }
}
