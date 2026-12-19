package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.example.data.local.MangaKulaDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.NetworkModule
import com.example.data.repository.ChapterDownloadManager
import com.example.data.repository.MangaRepository
import com.example.data.repository.UserProfileRepository
import com.google.firebase.firestore.FirebaseFirestore

class MangaKulaApplication : Application(), ImageLoaderFactory {

  val database: MangaKulaDatabase by lazy { MangaKulaDatabase.getInstance(this) }
  val preferences: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
  val firestore: FirebaseFirestore by lazy {
    FirebaseFirestore.getInstance(getString(R.string.firestore_database_id))
  }
  val userProfileRepository: UserProfileRepository by lazy {
    UserProfileRepository(db = firestore)
  }
  val downloadManager: ChapterDownloadManager by lazy {
    ChapterDownloadManager(
      context = this,
      apiService = NetworkModule.apiService,
      okHttpClient = NetworkModule.okHttpClient,
      dao = database.mangaKulaDao(),
    )
  }
  val repository: MangaRepository by lazy {
    MangaRepository(
      apiService = NetworkModule.apiService,
      dao = database.mangaKulaDao(),
      downloadManager = downloadManager,
    )
  }

  private val coilImageLoader: ImageLoader by lazy { NetworkModule.createImageLoader(this) }

  override fun newImageLoader(): ImageLoader = coilImageLoader
}
