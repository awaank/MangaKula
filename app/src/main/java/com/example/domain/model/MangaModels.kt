package com.example.domain.model

enum class ReaderMode(val label: String) {
  VERTICAL_WEBTOON("Gulir Vertikal"),
  HORIZONTAL_RTL("Manga (Kanan -> Kiri)"),
  HORIZONTAL_LTR("Komik (Kiri -> Kanan)"),
}

enum class SortOption(val label: String, val apiKey: String, val apiDir: String) {
  POPULAR("Terpopuler", "order[followedCount]", "desc"),
  LATEST("Update Terbaru", "order[latestUploadedChapter]", "desc"),
  TOP_RATED("Rating Tertinggi", "order[rating]", "desc"),
  NEWEST("Rilis Baru", "order[createdAt]", "desc"),
}

data class LanguageOption(
  val code: String,
  val label: String,
  val badge: String,
)

object MangaLanguages {
  val originalLanguageOptions = listOf(
    LanguageOption("", "Semua Negara", "ALL"),
    LanguageOption("id", "Indonesia", "ID"),
    LanguageOption("ja", "Jepang (Manga)", "JP"),
    LanguageOption("ko", "Korea (Manhwa)", "KR"),
    LanguageOption("zh", "Tiongkok (Manhua)", "CN"),
    LanguageOption("zh-hk", "Hong Kong", "HK"),
    LanguageOption("en", "Inggris / Global", "EN"),
    LanguageOption("fr", "Prancis (Manfra)", "FR"),
    LanguageOption("th", "Thailand", "TH"),
    LanguageOption("vi", "Vietnam", "VN"),
  )

  val chapterLanguageOptions = listOf(
    LanguageOption("id", "Bahasa Indonesia", "ID"),
    LanguageOption("en", "English", "EN"),
    LanguageOption("ja", "日本語 (Original)", "JP"),
    LanguageOption("ko", "한국어", "KR"),
    LanguageOption("zh", "中文", "CN"),
    LanguageOption("", "Semua Bahasa", "ALL"),
  )

  fun badgeFor(code: String?): String = when (code?.lowercase()) {
    "id" -> "ID"
    "ja" -> "JP"
    "ko" -> "KR"
    "zh", "zh-hk", "zh-ro" -> "CN"
    "en" -> "EN"
    "fr" -> "FR"
    "es", "es-la" -> "ES"
    "pt-br", "pt" -> "PT"
    "th" -> "TH"
    "vi" -> "VI"
    null, "" -> "??"
    else -> code.uppercase().take(3)
  }

  fun labelFor(code: String?): String = when (code?.lowercase()) {
    "id" -> "Indonesia"
    "ja" -> "Jepang"
    "ko" -> "Korea"
    "zh" -> "Tiongkok"
    "zh-hk" -> "Hong Kong"
    "en" -> "Inggris"
    "fr" -> "Prancis"
    "es", "es-la" -> "Spanyol"
    "pt-br", "pt" -> "Portugis"
    "th" -> "Thailand"
    "vi" -> "Vietnam"
    null, "" -> "Lainnya"
    else -> code.uppercase()
  }
}

data class MangaTag(
  val id: String,
  val name: String,
  val group: String,
)

data class MangaItem(
  val id: String,
  val title: String,
  val altTitle: String?,
  val description: String,
  val coverUrl: String?,
  val originalLanguage: String,
  val status: String,
  val author: String,
  val year: Int?,
  val contentRating: String,
  val tags: List<MangaTag>,
  val isBookmarked: Boolean = false,
)

data class ChapterItem(
  val id: String,
  val mangaId: String,
  val volume: String?,
  val chapter: String?,
  val title: String?,
  val translatedLanguage: String,
  val scanlationGroup: String,
  val publishAt: String?,
  val pageCount: Int,
  val externalUrl: String?,
  val isDownloaded: Boolean = false,
  val isDownloading: Boolean = false,
  val downloadProgress: Float = 0f,
  val isRead: Boolean = false,
  val lastReadPage: Int = 0,
) {
  val displayNumber: String
    get() = when {
      !chapter.isNullOrBlank() -> "Ch. $chapter"
      !volume.isNullOrBlank() -> "Vol. $volume"
      else -> "Oneshot"
    }

  val displayFullTitle: String
    get() = buildString {
      append(displayNumber)
      if (!title.isNullOrBlank()) {
        append(" — ")
        append(title)
      }
    }
}

enum class DownloadStatus {
  QUEUED,
  DOWNLOADING,
  COMPLETED,
  FAILED,
}

data class ReaderPage(
  val index: Int,
  val imageUrl: String?,
  val localFilePath: String?,
)
