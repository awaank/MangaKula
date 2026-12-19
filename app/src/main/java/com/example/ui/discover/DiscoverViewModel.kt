package com.example.ui.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.MangaRepository
import com.example.domain.model.MangaItem
import com.example.domain.model.SortOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DiscoverUiState(
  val items: List<MangaItem> = emptyList(),
  val selectedOriginalLang: String = "",
  val selectedChapterLang: String = "id",
  val selectedSort: SortOption = SortOption.POPULAR,
  val isLoading: Boolean = true,
  val isLoadingMore: Boolean = false,
  val canLoadMore: Boolean = true,
  val errorMessage: String? = null,
)

class DiscoverViewModel(
  private val repository: MangaRepository,
  private val preferences: UserPreferencesRepository,
) : ViewModel() {

  private val _rawItems = MutableStateFlow<List<MangaItem>>(emptyList())
  private val _selectedOriginalLang = MutableStateFlow("")
  private val _selectedChapterLang = MutableStateFlow("id")
  private val _selectedSort = MutableStateFlow(SortOption.POPULAR)
  private val _isLoading = MutableStateFlow(true)
  private val _isLoadingMore = MutableStateFlow(false)
  private val _canLoadMore = MutableStateFlow(true)
  private val _errorMessage = MutableStateFlow<String?>(null)

  private var currentOffset = 0
  private val pageSize = 24

  val uiState: StateFlow<DiscoverUiState> =
    combine(
      _rawItems,
      repository.observeBookmarkIds(),
      _selectedOriginalLang,
      _selectedChapterLang,
      _selectedSort,
      _isLoading,
      _isLoadingMore,
      _canLoadMore,
      _errorMessage,
    ) { values ->
      @Suppress("UNCHECKED_CAST")
      val items = values[0] as List<MangaItem>
      @Suppress("UNCHECKED_CAST")
      val bookmarkIds = values[1] as Set<String>
      val origLang = values[2] as String
      val chapLang = values[3] as String
      val sort = values[4] as SortOption
      val loading = values[5] as Boolean
      val loadingMore = values[6] as Boolean
      val canMore = values[7] as Boolean
      val error = values[8] as String?

      DiscoverUiState(
        items = items.map { it.copy(isBookmarked = bookmarkIds.contains(it.id)) },
        selectedOriginalLang = origLang,
        selectedChapterLang = chapLang,
        selectedSort = sort,
        isLoading = loading,
        isLoadingMore = loadingMore,
        canLoadMore = canMore,
        errorMessage = error,
      )
    }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DiscoverUiState(),
      )

  init {
    viewModelScope.launch {
      val savedLang = preferences.preferredChapterLanguage.first()
      _selectedChapterLang.value = savedLang
      loadInitial()
    }
  }

  fun selectOriginalLanguage(langCode: String) {
    if (_selectedOriginalLang.value == langCode) return
    _selectedOriginalLang.value = langCode
    loadInitial()
  }

  fun selectChapterLanguage(langCode: String) {
    if (_selectedChapterLang.value == langCode) return
    _selectedChapterLang.value = langCode
    viewModelScope.launch { preferences.setPreferredChapterLanguage(langCode) }
    loadInitial()
  }

  fun selectSort(sortOption: SortOption) {
    if (_selectedSort.value == sortOption) return
    _selectedSort.value = sortOption
    loadInitial()
  }

  fun refresh() {
    loadInitial()
  }

  private fun loadInitial() {
    viewModelScope.launch {
      _isLoading.value = true
      _errorMessage.value = null
      currentOffset = 0
      val result = repository.searchManga(
        originalLanguage = _selectedOriginalLang.value,
        translatedLanguage = _selectedChapterLang.value,
        sortOption = _selectedSort.value,
        offset = 0,
        limit = pageSize,
      )
      result.fold(
        onSuccess = { list ->
          _rawItems.value = list
          currentOffset = list.size
          _canLoadMore.value = list.size >= pageSize
        },
        onFailure = { e ->
          _errorMessage.value = e.localizedMessage ?: "Gagal terhubung ke server MangaDex."
        },
      )
      _isLoading.value = false
    }
  }

  fun loadMore() {
    if (_isLoading.value || _isLoadingMore.value || !_canLoadMore.value) return
    viewModelScope.launch {
      _isLoadingMore.value = true
      val result = repository.searchManga(
        originalLanguage = _selectedOriginalLang.value,
        translatedLanguage = _selectedChapterLang.value,
        sortOption = _selectedSort.value,
        offset = currentOffset,
        limit = pageSize,
      )
      result.onSuccess { more ->
        _rawItems.update { current ->
          val existingIds = current.map { it.id }.toSet()
          current + more.filterNot { existingIds.contains(it.id) }
        }
        currentOffset += more.size
        _canLoadMore.value = more.size >= pageSize
      }
      _isLoadingMore.value = false
    }
  }

  fun toggleBookmark(manga: MangaItem) {
    viewModelScope.launch { repository.toggleBookmark(manga) }
  }

  companion object {
    fun factory(
      repository: MangaRepository,
      preferences: UserPreferencesRepository,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          DiscoverViewModel(repository, preferences) as T
      }
  }
}
