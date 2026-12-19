package com.example.data.remote

import android.content.Context
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
  private const val BASE_URL = "https://api.mangadex.org/"
  private const val USER_AGENT = "MangaKula/1.0 (Android; LiquidGlassReader)"

  val okHttpClient: OkHttpClient by lazy {
    val logging = HttpLoggingInterceptor().apply {
      level = HttpLoggingInterceptor.Level.BASIC
    }
    OkHttpClient.Builder()
      .addInterceptor { chain ->
        val req = chain.request().newBuilder()
          .header("User-Agent", USER_AGENT)
          .header("Accept", "application/json")
          .build()
        chain.proceed(req)
      }
      .addInterceptor(logging)
      .connectTimeout(20, TimeUnit.SECONDS)
      .readTimeout(30, TimeUnit.SECONDS)
      .writeTimeout(20, TimeUnit.SECONDS)
      .build()
  }

  val moshi: Moshi by lazy {
    Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()
  }

  val apiService: MangaDexApiService by lazy {
    Retrofit.Builder()
      .baseUrl(BASE_URL)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(MangaDexApiService::class.java)
  }

  fun createImageLoader(context: Context): ImageLoader {
    val imageOkHttp = okHttpClient.newBuilder()
      .addInterceptor { chain ->
        val req = chain.request().newBuilder()
          .header("Referer", "https://mangadex.org/")
          .build()
        chain.proceed(req)
      }
      .build()

    return ImageLoader.Builder(context.applicationContext)
      .okHttpClient(imageOkHttp)
      .memoryCache {
        MemoryCache.Builder(context.applicationContext)
          .maxSizePercent(0.25)
          .build()
      }
      .diskCache {
        DiskCache.Builder()
          .directory(context.applicationContext.cacheDir.resolve("image_cache"))
          .maxSizeBytes(128L * 1024L * 1024L)
          .build()
      }
      .crossfade(true)
      .build()
  }
}
