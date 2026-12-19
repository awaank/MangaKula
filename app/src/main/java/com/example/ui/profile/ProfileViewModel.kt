package com.example.ui.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.MangaRepository
import com.example.data.repository.UserProfileRepository
import com.example.domain.model.MangaItem
import com.example.domain.model.TopMangaEntry
import com.example.domain.model.UserProfile
import com.example.domain.model.countWords
import com.example.domain.model.trimToMaxWords
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
  val isLoading: Boolean = true,
  val displayName: String = "",
  val email: String = "",
  val bio: String = "",
  val bioWordCount: Int = 0,
  val photoUrl: String = "",
  val photoBase64: String = "",
  val topMangas: List<TopMangaEntry> = emptyList(),
  val bookmarkCount: Int = 0,
  val downloadCount: Int = 0,
  val bookmarkedMangas: List<MangaItem> = emptyList(),
  val searchQuery: String = "",
  val searchResults: List<MangaItem> = emptyList(),
  val isSearchingManga: Boolean = false,
  val isSaving: Boolean = false,
  val isUploadingPhoto: Boolean = false,
  val statusMessage: String? = null,
  val errorMessage: String? = null,
  val isDirty: Boolean = false,
)

class ProfileViewModel(
  private val userId: String,
  private val initialName: String,
  private val initialEmail: String,
  private val initialPhotoUrl: String,
  private val profileRepository: UserProfileRepository,
  private val mangaRepository: MangaRepository,
) : ViewModel() {

  private val _draftName = MutableStateFlow(initialName.ifBlank { "Pembaca MangaKula" })
  private val _draftBio = MutableStateFlow("")
  private val _draftPhotoBase64 = MutableStateFlow("")
  private val _draftPhotoUrl = MutableStateFlow(initialPhotoUrl)
  private val _draftTopMangas = MutableStateFlow<List<TopMangaEntry>>(emptyList())
  private val _isDirty = MutableStateFlow(false)
  private val _hasSeededDraft = MutableStateFlow(false)
  private val _isLoading = MutableStateFlow(true)
  private val _isSaving = MutableStateFlow(false)
  private val _isUploadingPhoto = MutableStateFlow(false)
  private val _statusMessage = MutableStateFlow<String?>(null)
  private val _errorMessage = MutableStateFlow<String?>(null)

  private val _searchQuery = MutableStateFlow("")
  private val _searchResults = MutableStateFlow<List<MangaItem>>(emptyList())
  private val _isSearchingManga = MutableStateFlow(false)
  private var searchJob: Job? = null

  private val profileStream = profileRepository.observeUserProfile(userId)
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      _errorMessage.value = (firestoreError ?: error).localizedMessage ?: "Gagal memuat profil."
      emit(null)
    }

  val uiState: StateFlow<ProfileUiState> =
    combine(
      _draftName,
      _draftBio,
      _draftPhotoBase64,
      _draftPhotoUrl,
      _draftTopMangas,
      mangaRepository.observeBookmarks(),
      mangaRepository.observeAllDownloads(),
      _searchQuery,
      _searchResults,
      _isSearchingManga,
      _isLoading,
      _isSaving,
      _isUploadingPhoto,
      _statusMessage,
      _errorMessage,
      _isDirty,
    ) { values ->
      @Suppress("UNCHECKED_CAST")
      val topList = values[4] as List<TopMangaEntry>
      @Suppress("UNCHECKED_CAST")
      val bookmarks = values[5] as List<MangaItem>
      @Suppress("UNCHECKED_CAST")
      val downloads = values[6] as List<com.example.data.local.DownloadedChapterEntity>
      @Suppress("UNCHECKED_CAST")
      val searchList = values[8] as List<MangaItem>
      val bioText = values[1] as String

      ProfileUiState(
        isLoading = values[10] as Boolean,
        displayName = values[0] as String,
        email = initialEmail,
        bio = bioText,
        bioWordCount = countWords(bioText),
        photoBase64 = values[2] as String,
        photoUrl = values[3] as String,
        topMangas = topList,
        bookmarkCount = bookmarks.size,
        downloadCount = downloads.count { it.status == "COMPLETED" },
        bookmarkedMangas = bookmarks,
        searchQuery = values[7] as String,
        searchResults = searchList,
        isSearchingManga = values[9] as Boolean,
        isSaving = values[11] as Boolean,
        isUploadingPhoto = values[12] as Boolean,
        statusMessage = values[13] as String?,
        errorMessage = values[14] as String?,
        isDirty = values[15] as Boolean,
      )
    }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileUiState(
          displayName = initialName.ifBlank { "Pembaca MangaKula" },
          email = initialEmail,
          photoUrl = initialPhotoUrl,
        ),
      )

  init {
    viewModelScope.launch {
      profileRepository.ensureProfileExists(
        userId = userId,
        defaultName = initialName,
        email = initialEmail.takeIf { it.isNotBlank() },
        googlePhotoUrl = initialPhotoUrl.takeIf { it.isNotBlank() },
      )
      profileStream.collect { profile ->
        _isLoading.value = false
        if (profile != null && (!_hasSeededDraft.value || !_isDirty.value)) {
          applyRemoteProfile(profile)
          _hasSeededDraft.value = true
        }
      }
    }
  }

  private fun applyRemoteProfile(profile: UserProfile) {
    _draftName.value = profile.displayName.ifBlank { initialName.ifBlank { "Pembaca MangaKula" } }
    _draftBio.value = profile.bio
    _draftPhotoBase64.value = profile.photoBase64
    _draftPhotoUrl.value = profile.photoUrl.ifBlank { initialPhotoUrl }
    _draftTopMangas.value = profile.toTopMangaList()
  }

  fun onDisplayNameChange(value: String) {
    _draftName.value = value.take(60)
    _isDirty.value = true
    _statusMessage.value = null
  }

  fun onBioChange(value: String) {
    _draftBio.value = trimToMaxWords(value, 120)
    _isDirty.value = true
    _statusMessage.value = null
  }

  fun onPhotoPicked(context: Context, uri: Uri) {
    viewModelScope.launch {
      _isUploadingPhoto.value = true
      _errorMessage.value = null
      _statusMessage.value = null
      val compressed = profileRepository.compressUriToBase64(context, uri)
      compressed.fold(
        onSuccess = { base64 ->
          _draftPhotoBase64.value = base64
          val saveResult = profileRepository.updateProfilePhoto(userId, base64)
          saveResult.fold(
            onSuccess = { _statusMessage.value = "Foto profil diperbarui!" },
            onFailure = { e ->
              _isDirty.value = true
              _errorMessage.value = e.localizedMessage ?: "Foto siap disimpan saat menekan Simpan."
            },
          )
        },
        onFailure = { e ->
          _errorMessage.value = e.localizedMessage ?: "Gagal memproses foto profil."
        },
      )
      _isUploadingPhoto.value = false
    }
  }

  fun onSearchQueryChange(query: String) {
    _searchQuery.value = query
    searchJob?.cancel()
    if (query.trim().length < 2) {
      _searchResults.value = emptyList()
      _isSearchingManga.value = false
      return
    }
    searchJob = viewModelScope.launch {
      delay(400L)
      _isSearchingManga.value = true
      mangaRepository.searchManga(query = query.trim(), limit = 15)
        .onSuccess { _searchResults.value = it }
      _isSearchingManga.value = false
    }
  }

  fun setTopMangaAtSlot(slotIndex: Int, manga: MangaItem) {
    val entry = TopMangaEntry(
      id = manga.id,
      title = manga.title,
      coverUrl = manga.coverUrl.orEmpty(),
      originalLanguage = manga.originalLanguage,
    )
    _draftTopMangas.update { current ->
      val mutable = current.toMutableList()
      // Remove duplicate if already selected in another slot
      mutable.removeAll { it.id == manga.id }
      if (slotIndex in mutable.indices) {
        mutable[slotIndex] = entry
      } else {
        mutable.add(entry)
      }
      mutable.take(3)
    }
    _isDirty.value = true
    _statusMessage.value = null
  }

  fun removeTopMangaAtSlot(slotIndex: Int) {
    _draftTopMangas.update { current ->
      if (slotIndex in current.indices) current.filterIndexed { i, _ -> i != slotIndex }
      else current
    }
    _isDirty.value = true
    _statusMessage.value = null
  }

  fun clearMessages() {
    _statusMessage.value = null
    _errorMessage.value = null
  }

  fun saveProfile() {
    viewModelScope.launch {
      val cleanName = _draftName.value.trim()
      if (cleanName.isEmpty()) {
        _errorMessage.value = "Nama tampilan tidak boleh kosong."
        return@launch
      }
      if (countWords(_draftBio.value) > 120) {
        _errorMessage.value = "Deskripsi maksimal 120 kata."
        return@launch
      }

      _isSaving.value = true
      _errorMessage.value = null
      _statusMessage.value = null
      val result = profileRepository.saveProfile(
        userId = userId,
        displayName = cleanName,
        bio = _draftBio.value,
        topMangas = _draftTopMangas.value,
        photoBase64 = _draftPhotoBase64.value.takeIf { it.isNotBlank() },
        email = initialEmail.takeIf { it.isNotBlank() },
        photoUrl = _draftPhotoUrl.value.takeIf { it.isNotBlank() },
      )
      result.fold(
        onSuccess = {
          _isDirty.value = false
          _statusMessage.value = "Profil MangaKula berhasil disimpan!"
        },
        onFailure = { e ->
          _errorMessage.value = e.localizedMessage ?: "Gagal menyimpan profil."
        },
      )
      _isSaving.value = false
    }
  }

  companion object {
    fun factory(
      userId: String,
      initialName: String,
      initialEmail: String,
      initialPhotoUrl: String,
      profileRepository: UserProfileRepository,
      mangaRepository: MangaRepository,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          ProfileViewModel(
            userId = userId,
            initialName = initialName,
            initialEmail = initialEmail,
            initialPhotoUrl = initialPhotoUrl,
            profileRepository = profileRepository,
            mangaRepository = mangaRepository,
          ) as T
      }
  }
}
