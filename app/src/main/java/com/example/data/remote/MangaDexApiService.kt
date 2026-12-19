package com.example.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap

interface MangaDexApiService {

  @GET("manga")
  suspend fun searchManga(
    @Query("limit") limit: Int = 24,
    @Query("offset") offset: Int = 0,
    @Query("title") title: String? = null,
    @Query("includes[]") includes: List<String> = listOf("cover_art", "author", "artist"),
    @Query("originalLanguage[]") originalLanguages: List<String>? = null,
    @Query("availableTranslatedLanguage[]") availableTranslatedLanguages: List<String>? = null,
    @Query("includedTags[]") includedTags: List<String>? = null,
    @Query("contentRating[]") contentRating: List<String> = listOf("safe", "suggestive"),
    @Query("hasAvailableChapters") hasAvailableChapters: String = "true",
    @QueryMap order: Map<String, String> = mapOf("order[followedCount]" to "desc"),
  ): MangaListResponse

  @GET("manga/{id}")
  suspend fun getMangaDetail(
    @Path("id") mangaId: String,
    @Query("includes[]") includes: List<String> = listOf("cover_art", "author", "artist"),
  ): MangaSingleResponse

  @GET("manga/tag")
  suspend fun getTags(): TagListResponse

  @GET("manga/{id}/feed")
  suspend fun getMangaFeed(
    @Path("id") mangaId: String,
    @Query("limit") limit: Int = 100,
    @Query("offset") offset: Int = 0,
    @Query("translatedLanguage[]") translatedLanguages: List<String>? = null,
    @Query("includes[]") includes: List<String> = listOf("scanlation_group"),
    @Query("contentRating[]") contentRating: List<String> = listOf("safe", "suggestive", "erotica"),
    @Query("order[chapter]") chapterOrder: String = "desc",
  ): ChapterFeedResponse

  @GET("at-home/server/{chapterId}")
  suspend fun getAtHomeServer(
    @Path("chapterId") chapterId: String,
  ): AtHomeResponse
}
