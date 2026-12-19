package com.example.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ReadHistoryEntity
import com.example.data.repository.MangaRepository
import com.example.domain.model.MangaItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritesUiState(
  val bookmarks: List<MangaItem> = emptyList(),
  val latestReadByManga: Map<String, ReadHistoryEntity> = emptyMap(),
  val filterQuery: String = "",
  val selectedLang: String = "",
)

class FavoritesViewModel(private val repository: MangaRepository) : ViewModel() {

  private val _filterQuery = MutableStateFlow("")
  private val _selectedLang = MutableStateFlow("")

  val uiState: StateFlow<FavoritesUiState> =
    combine(
      repository.observeBookmarks(),
      repository.observeAllReadHistory(),
      _filterQuery,
      _selectedLang,
    ) { bookmarks, history, query, lang ->
      val latestByManga = history
        .groupBy { it.mangaId }
        .mapValues { (_, list) -> list.maxBy { it.readAt } }

      val filtered = bookmarks.filter { item ->
        val matchesQuery = query.isBlank() || item.title.contains(query, ignoreCase = true)
        val matchesLang = lang.isBlank() || item.originalLanguage.equals(lang, ignoreCase = true)
        matchesQuery && matchesLang
      }

      FavoritesUiState(
        bookmarks = filtered,
        latestReadByManga = latestByManga,
        filterQuery = query,
        selectedLang = lang,
      )
    }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FavoritesUiState(),
      )

  fun updateFilterQuery(query: String) {
    _filterQuery.value = query
  }

  fun selectLang(lang: String) {
    _selectedLang.value = lang
  }

  fun removeBookmark(manga: MangaItem) {
    viewModelScope.launch { repository.toggleBookmark(manga) }
  }

  companion object {
    fun factory(repository: MangaRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          FavoritesViewModel(repository) as T
      }
  }
}
