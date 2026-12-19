package com.example.data.remote

import com.example.domain.model.ChapterItem
import com.example.domain.model.MangaItem
import com.example.domain.model.MangaTag
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MangaListResponse(
  val result: String = "",
  val response: String = "",
  val data: List<MangaDto> = emptyList(),
  val limit: Int = 0,
  val offset: Int = 0,
  val total: Int = 0,
)

@JsonClass(generateAdapter = true)
data class MangaSingleResponse(
  val result: String = "",
  val data: MangaDto,
)

@JsonClass(generateAdapter = true)
data class MangaDto(
  val id: String,
  val type: String = "manga",
  val attributes: MangaAttributesDto = MangaAttributesDto(),
  val relationships: List<RelationshipDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class MangaAttributesDto(
  val title: Map<String, String> = emptyMap(),
  val altTitles: List<Map<String, String>> = emptyList(),
  val description: Map<String, String> = emptyMap(),
  val originalLanguage: String? = null,
  val lastVolume: String? = null,
  val lastChapter: String? = null,
  val publicationDemographic: String? = null,
  val status: String? = null,
  val year: Int? = null,
  val contentRating: String? = null,
  val tags: List<TagDto> = emptyList(),
  val updatedAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class TagListResponse(
  val result: String = "",
  val data: List<TagDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class TagDto(
  val id: String,
  val type: String = "tag",
  val attributes: TagAttributesDto = TagAttributesDto(),
)

@JsonClass(generateAdapter = true)
data class TagAttributesDto(
  val name: Map<String, String> = emptyMap(),
  val group: String? = null,
)

@JsonClass(generateAdapter = true)
data class RelationshipDto(
  val id: String,
  val type: String,
  val attributes: Map<String, Any?>? = null,
)

@JsonClass(generateAdapter = true)
data class ChapterFeedResponse(
  val result: String = "",
  val data: List<ChapterDto> = emptyList(),
  val limit: Int = 0,
  val offset: Int = 0,
  val total: Int = 0,
)

@JsonClass(generateAdapter = true)
data class ChapterDto(
  val id: String,
  val type: String = "chapter",
  val attributes: ChapterAttributesDto = ChapterAttributesDto(),
  val relationships: List<RelationshipDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ChapterAttributesDto(
  val volume: String? = null,
  val chapter: String? = null,
  val title: String? = null,
  val translatedLanguage: String? = null,
  val externalUrl: String? = null,
  val publishAt: String? = null,
  val pages: Int = 0,
)

@JsonClass(generateAdapter = true)
data class AtHomeResponse(
  val result: String = "",
  val baseUrl: String = "",
  val chapter: AtHomeChapterDto = AtHomeChapterDto(),
)

@JsonClass(generateAdapter = true)
data class AtHomeChapterDto(
  val hash: String = "",
  val data: List<String> = emptyList(),
  val dataSaver: List<String> = emptyList(),
)

fun MangaDto.toDomain(isBookmarked: Boolean = false, thumbSize: Int = 512): MangaItem {
  val origLang = attributes.originalLanguage ?: "ja"
  val preferredTitle = attributes.title["id"]
    ?: attributes.title["en"]
    ?: attributes.title["ja-ro"]
    ?: attributes.title[origLang]
    ?: attributes.title.values.firstOrNull()
    ?: "Tanpa Judul"

  val altTitle = attributes.altTitles
    .firstNotNullOfOrNull { map ->
      map["id"] ?: map["en"] ?: map[origLang] ?: map.values.firstOrNull()
    }
    ?.takeIf { it != preferredTitle }

  val rawDesc = attributes.description["id"]
    ?: attributes.description["en"]
    ?: attributes.description[origLang]
    ?: attributes.description.values.firstOrNull()
    ?: "Tidak ada sinopsis tersedia."
  val cleanDesc = rawDesc
    .replace(Regex("\\[/?[a-zA-Z0-9=]+\\]"), "")
    .replace(Regex("\\n{3,}"), "\n\n")
    .trim()

  val coverFile = relationships
    .firstOrNull { it.type == "cover_art" }
    ?.attributes
    ?.get("fileName") as? String

  val coverUrl = coverFile?.let {
    "https://uploads.mangadex.org/covers/$id/$it.$thumbSize.jpg"
  }

  val authorName = relationships
    .firstOrNull { it.type == "author" }
    ?.attributes
    ?.get("name") as? String
    ?: relationships.firstOrNull { it.type == "artist" }?.attributes?.get("name") as? String
    ?: "Kreator Tidak Diketahui"

  val mappedTags = attributes.tags.map { tag ->
    MangaTag(
      id = tag.id,
      name = tag.attributes.name["en"] ?: tag.attributes.name.values.firstOrNull() ?: "Tag",
      group = tag.attributes.group ?: "genre",
    )
  }

  return MangaItem(
    id = id,
    title = preferredTitle,
    altTitle = altTitle,
    description = cleanDesc,
    coverUrl = coverUrl,
    originalLanguage = origLang,
    status = attributes.status ?: "ongoing",
    author = authorName,
    year = attributes.year,
    contentRating = attributes.contentRating ?: "safe",
    tags = mappedTags,
    isBookmarked = isBookmarked,
  )
}

fun ChapterDto.toDomain(mangaId: String): ChapterItem {
  val groupName = relationships
    .firstOrNull { it.type == "scanlation_group" }
    ?.attributes
    ?.get("name") as? String
    ?: "Komunitas"

  return ChapterItem(
    id = id,
    mangaId = mangaId,
    volume = attributes.volume,
    chapter = attributes.chapter,
    title = attributes.title,
    translatedLanguage = attributes.translatedLanguage ?: "en",
    scanlationGroup = groupName,
    publishAt = attributes.publishAt,
    pageCount = attributes.pages,
    externalUrl = attributes.externalUrl,
  )
}
