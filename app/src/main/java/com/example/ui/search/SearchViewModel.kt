package com.example.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.MangaRepository
import com.example.domain.model.MangaItem
import com.example.domain.model.MangaTag
import com.example.domain.model.SortOption
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
  val query: String = "",
  val tags: List<MangaTag> = emptyList(),
  val selectedTagIds: Set<String> = emptySet(),
  val selectedOriginalLang: String = "",
  val selectedChapterLang: String = "",
  val selectedSort: SortOption = SortOption.POPULAR,
  val results: List<MangaItem> = emptyList(),
  val isLoading: Boolean = false,
  val isLoadingMore: Boolean = false,
  val canLoadMore: Boolean = false,
  val errorMessage: String? = null,
)

class SearchViewModel(private val repository: MangaRepository) : ViewModel() {

  private val _query = MutableStateFlow("")
  private val _tags = MutableStateFlow<List<MangaTag>>(emptyList())
  private val _selectedTagIds = MutableStateFlow<Set<String>>(emptySet())
  private val _selectedOriginalLang = MutableStateFlow("")
  private val _selectedChapterLang = MutableStateFlow("")
  private val _selectedSort = MutableStateFlow(SortOption.POPULAR)
  private val _rawResults = MutableStateFlow<List<MangaItem>>(emptyList())
  private val _isLoading = MutableStateFlow(true)
  private val _isLoadingMore = MutableStateFlow(false)
  private val _canLoadMore = MutableStateFlow(false)
  private val _errorMessage = MutableStateFlow<String?>(null)

  private var searchJob: Job? = null
  private var currentOffset = 0
  private val pageSize = 24

  val uiState: StateFlow<SearchUiState> =
    combine(
      _query,
      _tags,
      _selectedTagIds,
      _selectedOriginalLang,
      _selectedChapterLang,
      _selectedSort,
      _rawResults,
      repository.observeBookmarkIds(),
      _isLoading,
      _isLoadingMore,
      _canLoadMore,
      _errorMessage,
    ) { values ->
      @Suppress("UNCHECKED_CAST")
      val rawList = values[6] as List<MangaItem>
      @Suppress("UNCHECKED_CAST")
      val bookmarks = values[7] as Set<String>

      SearchUiState(
        query = values[0] as String,
        tags = values[1] as List<MangaTag>,
        selectedTagIds = values[2] as Set<String>,
        selectedOriginalLang = values[3] as String,
        selectedChapterLang = values[4] as String,
        selectedSort = values[5] as SortOption,
        results = rawList.map { it.copy(isBookmarked = bookmarks.contains(it.id)) },
        isLoading = values[8] as Boolean,
        isLoadingMore = values[9] as Boolean,
        canLoadMore = values[10] as Boolean,
        errorMessage = values[11] as String?,
      )
    }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SearchUiState(isLoading = true),
      )

  init {
    viewModelScope.launch {
      _tags.value = repository.getTags()
    }
    executeSearch(immediate = true)
  }

  fun onQueryChange(newQuery: String) {
    _query.value = newQuery
    executeSearch(immediate = false)
  }

  fun toggleTag(tagId: String) {
    _selectedTagIds.update { current ->
      if (current.contains(tagId)) current - tagId else current + tagId
    }
    executeSearch(immediate = true)
  }

  fun selectOriginalLanguage(langCode: String) {
    _selectedOriginalLang.value = langCode
    executeSearch(immediate = true)
  }

  fun selectChapterLanguage(langCode: String) {
    _selectedChapterLang.value = langCode
    executeSearch(immediate = true)
  }

  fun selectSort(sortOption: SortOption) {
    _selectedSort.value = sortOption
    executeSearch(immediate = true)
  }

  fun clearFilters() {
    _selectedTagIds.value = emptySet()
    _selectedOriginalLang.value = ""
    _selectedChapterLang.value = ""
    _selectedSort.value = SortOption.POPULAR
    executeSearch(immediate = true)
  }

  fun retry() {
    if (_tags.value.isEmpty()) {
      viewModelScope.launch { _tags.value = repository.getTags() }
    }
    executeSearch(immediate = true)
  }

  private fun executeSearch(immediate: Boolean) {
    searchJob?.cancel()
    searchJob = viewModelScope.launch {
      if (!immediate) delay(420L)
      _isLoading.value = true
      _errorMessage.value = null
      currentOffset = 0
      val result = repository.searchManga(
        query = _query.value,
        originalLanguage = _selectedOriginalLang.value,
        translatedLanguage = _selectedChapterLang.value,
        includedTagIds = _selectedTagIds.value.toList(),
        sortOption = _selectedSort.value,
        offset = 0,
        limit = pageSize,
      )
      result.fold(
        onSuccess = { list ->
          _rawResults.value = list
          currentOffset = list.size
          _canLoadMore.value = list.size >= pageSize
        },
        onFailure = { e ->
          _errorMessage.value = e.localizedMessage ?: "Gagal mencari manga di MangaDex."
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
        query = _query.value,
        originalLanguage = _selectedOriginalLang.value,
        translatedLanguage = _selectedChapterLang.value,
        includedTagIds = _selectedTagIds.value.toList(),
        sortOption = _selectedSort.value,
        offset = currentOffset,
        limit = pageSize,
      )
      result.onSuccess { more ->
        _rawResults.update { current ->
          val ids = current.map { it.id }.toSet()
          current + more.filterNot { ids.contains(it.id) }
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
    fun factory(repository: MangaRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          SearchViewModel(repository) as T
      }
  }
}
