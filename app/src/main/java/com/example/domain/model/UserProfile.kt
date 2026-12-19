package com.example.domain.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

data class TopMangaEntry(
  val id: String,
  val title: String,
  val coverUrl: String,
  val originalLanguage: String,
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val email: String = "",
  val bio: String = "",
  val photoUrl: String = "",
  val photoBase64: String = "",
  val topMangaIds: List<String> = emptyList(),
  val topMangaTitles: List<String> = emptyList(),
  val topMangaCovers: List<String> = emptyList(),
  val topMangaLangs: List<String> = emptyList(),
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toTopMangaList(): List<TopMangaEntry> {
    val count = minOf(topMangaIds.size, 3)
    return (0 until count).map { idx ->
      TopMangaEntry(
        id = topMangaIds[idx],
        title = topMangaTitles.getOrElse(idx) { "Manga" },
        coverUrl = topMangaCovers.getOrElse(idx) { "" },
        originalLanguage = topMangaLangs.getOrElse(idx) { "ja" },
      )
    }
  }
}

fun countWords(text: String): Int {
  val trimmed = text.trim()
  if (trimmed.isEmpty()) return 0
  return trimmed.split(Regex("\\s+")).count { it.isNotBlank() }
}

fun trimToMaxWords(text: String, maxWords: Int = 120): String {
  val words = text.trimStart().split(Regex("\\s+")).filter { it.isNotBlank() }
  if (words.size <= maxWords) return text
  // Keep exact prefix up to maxWords
  val regex = Regex("\\S+")
  var count = 0
  var endIndex = text.length
  for (match in regex.findAll(text)) {
    count++
    if (count == maxWords) {
      endIndex = match.range.last + 1
      break
    }
  }
  return text.substring(0, endIndex)
}
