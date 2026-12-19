package com.example.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.domain.model.ChapterItem
import com.example.domain.model.MangaLanguages
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.AbyssalNight
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanBright
import com.example.ui.theme.CyanCrystal
import com.example.ui.theme.DeepGlassNavy
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GlassTextMuted
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.GlassTextSecondary
import com.example.ui.theme.IndigoAurora
import com.example.ui.theme.RoseQuartz
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MangaDetailScreen(
  viewModel: MangaDetailViewModel,
  onBack: () -> Unit,
  onOpenReader: (mangaId: String, chapterId: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val uriHandler = LocalUriHandler.current
  var expandSynopsis by remember { mutableStateOf(false) }

  Box(modifier = modifier.fillMaxSize()) {
    // Blurred Atmospheric Cover Backdrop
    val coverUrl = uiState.manga?.coverUrl
    if (coverUrl != null) {
      val model: Any = if (coverUrl.startsWith("/")) File(coverUrl) else coverUrl
      AsyncImage(
        model = model,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        alpha = 0.25f,
        modifier = Modifier
          .fillMaxWidth()
          .height(340.dp)
          .blur(32.dp),
      )
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(360.dp)
          .background(
            Brush.verticalGradient(
              colors = listOf(Color.Transparent, AbyssalNight.copy(alpha = 0.96f))
            )
          )
      )
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top Navigation Bar
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          LiquidGlassSurface(shape = CircleShape) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.testTag("detail_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kembali",
                tint = GlassTextPrimary,
              )
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LiquidGlassSurface(shape = CircleShape) {
              IconButton(
                onClick = { viewModel.toggleBookmark() },
                modifier = Modifier.testTag("detail_bookmark_button"),
              ) {
                Icon(
                  imageVector = if (uiState.manga?.isBookmarked == true) {
                    Icons.Filled.Bookmark
                  } else {
                    Icons.Outlined.BookmarkBorder
                  },
                  contentDescription = "Bookmark favorit",
                  tint = if (uiState.manga?.isBookmarked == true) RoseQuartz else GlassTextPrimary,
                )
              }
            }
          }
        }
      }

      if (uiState.isLoadingManga && uiState.manga == null) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 64.dp),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(color = CyanBright)
          }
        }
      } else if (uiState.manga == null && uiState.errorMessage != null) {
        item {
          LiquidGlassSurface(
            shape = RoundedCornerShape(24.dp),
            contentPadding = PaddingValues(22.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                text = uiState.errorMessage ?: "Gagal memuat detail.",
                style = MaterialTheme.typography.bodyLarge,
                color = GlassTextPrimary,
              )
              Button(
                onClick = { viewModel.refresh() },
                colors = ButtonDefaults.buttonColors(
                  containerColor = CyanCrystal,
                  contentColor = AbyssalNight,
                ),
              ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Coba Lagi")
              }
            }
          }
        }
      } else if (uiState.manga != null) {
        val manga = uiState.manga!!

        // Cover & Metadata Glass Hero
        item {
          LiquidGlassSurface(
            shape = RoundedCornerShape(26.dp),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                val imgModel: Any? = manga.coverUrl?.let { if (it.startsWith("/")) File(it) else it }
                AsyncImage(
                  model = imgModel,
                  contentDescription = manga.title,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(width = 116.dp, height = 166.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DeepGlassNavy),
                )

                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = manga.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = GlassTextPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (!manga.altTitle.isNullOrBlank()) {
                    Text(
                      text = manga.altTitle,
                      style = MaterialTheme.typography.bodySmall,
                      color = GlassTextMuted,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Text(
                    text = manga.author,
                    style = MaterialTheme.typography.labelLarge,
                    color = CyanBright,
                  )
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    BadgePill(
                      text = "${MangaLanguages.badgeFor(manga.originalLanguage)} • ${MangaLanguages.labelFor(manga.originalLanguage)}",
                      tint = IndigoAurora,
                    )
                    BadgePill(
                      text = manga.status.replaceFirstChar { it.uppercase() },
                      tint = EmeraldMint,
                    )
                  }
                }
              }

              // Primary Read CTA + Batch Download CTA
              val readableChapters = uiState.chapters.filter { it.externalUrl.isNullOrBlank() }
              val resumeChapter = uiState.latestReadChapterId?.let { id ->
                readableChapters.firstOrNull { it.id == id }
              } ?: readableChapters.lastOrNull()

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = {
                    if (resumeChapter != null) {
                      onOpenReader(manga.id, resumeChapter.id)
                    }
                  },
                  enabled = resumeChapter != null,
                  colors = ButtonDefaults.buttonColors(
                    containerColor = CyanCrystal,
                    contentColor = AbyssalNight,
                  ),
                  shape = RoundedCornerShape(16.dp),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("read_now_button"),
                ) {
                  Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                  Spacer(Modifier.width(6.dp))
                  Text(
                    text = if (uiState.latestReadChapterId != null && resumeChapter != null) {
                      "Lanjut ${resumeChapter.displayNumber}"
                    } else if (resumeChapter != null) {
                      "Baca ${resumeChapter.displayNumber}"
                    } else {
                      "Belum Ada Chapter"
                    },
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }

                Button(
                  onClick = { viewModel.downloadFirstChapters(5) },
                  enabled = readableChapters.any { !it.isDownloaded && !it.isDownloading },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.14f),
                    contentColor = GlassTextPrimary,
                  ),
                  shape = RoundedCornerShape(16.dp),
                  modifier = Modifier
                    .height(48.dp)
                    .testTag("download_batch_button"),
                ) {
                  Icon(Icons.Rounded.CloudDownload, contentDescription = "Unduh 5 chapter", modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Unduh 5 Ch", fontWeight = FontWeight.SemiBold)
                }
              }

              // Synopsis
              Column {
                Text(
                  text = manga.description,
                  style = MaterialTheme.typography.bodyMedium,
                  color = GlassTextSecondary,
                  maxLines = if (expandSynopsis) Int.MAX_VALUE else 4,
                  overflow = TextOverflow.Ellipsis,
                )
                if (manga.description.length > 180) {
                  TextButton(
                    onClick = { expandSynopsis = !expandSynopsis },
                    contentPadding = PaddingValues(0.dp),
                  ) {
                    Text(
                      text = if (expandSynopsis) "Ringkas Sinopsis" else "Baca Selengkapnya",
                      color = CyanBright,
                    )
                  }
                }
              }

              // Genre tags
              if (manga.tags.isNotEmpty()) {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  manga.tags.take(10).forEach { tag ->
                    Box(
                      modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                      Text(
                        text = tag.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = GlassTextSecondary,
                      )
                    }
                  }
                }
              }
            }
          }
        }

        // Chapter Language Filter Header
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Daftar Chapter (${uiState.chapters.size})",
                style = MaterialTheme.typography.titleLarge,
                color = GlassTextPrimary,
              )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(MangaLanguages.chapterLanguageOptions) { opt ->
                LiquidGlassChip(
                  text = opt.label,
                  leadingText = opt.badge,
                  selected = uiState.selectedChapterLang == opt.code,
                  onClick = { viewModel.selectChapterLanguage(opt.code) },
                )
              }
            }
          }
        }

        when {
          uiState.isLoadingChapters -> {
            item {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center,
              ) {
                CircularProgressIndicator(color = CyanBright, modifier = Modifier.size(30.dp))
              }
            }
          }

          uiState.chapters.isEmpty() -> {
            item {
              LiquidGlassSurface(
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(20.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "Tidak ada chapter yang tersedia untuk filter bahasa ini.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = GlassTextMuted,
                )
              }
            }
          }

          else -> {
            items(uiState.chapters, key = { it.id }) { chapter ->
              ChapterRowCard(
                chapter = chapter,
                onClick = {
                  if (!chapter.externalUrl.isNullOrBlank()) {
                    uriHandler.openUri(chapter.externalUrl)
                  } else {
                    onOpenReader(manga.id, chapter.id)
                  }
                },
                onDownload = { viewModel.downloadChapter(chapter) },
                onCancelDownload = { viewModel.cancelDownload(chapter.id) },
                onDeleteDownload = { viewModel.deleteDownload(chapter.id) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BadgePill(text: String, tint: Color) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(50))
      .background(tint.copy(alpha = 0.16f))
      .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(50))
      .padding(horizontal = 9.dp, vertical = 4.dp)
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = tint,
    )
  }
}

@Composable
private fun ChapterRowCard(
  chapter: ChapterItem,
  onClick: () -> Unit,
  onDownload: () -> Unit,
  onCancelDownload: () -> Unit,
  onDeleteDownload: () -> Unit,
) {
  val isExternal = !chapter.externalUrl.isNullOrBlank()

  LiquidGlassSurface(
    shape = RoundedCornerShape(18.dp),
    tintAlpha = if (chapter.isRead) 0.55f else 0.9f,
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("chapter_row_${chapter.id}"),
  ) {
    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(CyanCrystal.copy(alpha = 0.18f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = MangaLanguages.badgeFor(chapter.translatedLanguage),
                style = MaterialTheme.typography.labelSmall,
                color = CyanBright,
                fontWeight = FontWeight.Bold,
              )
            }
            Text(
              text = chapter.displayFullTitle,
              style = MaterialTheme.typography.titleSmall,
              color = if (chapter.isRead) GlassTextMuted else GlassTextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Spacer(Modifier.height(4.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = buildString {
                append(chapter.scanlationGroup)
                if (chapter.pageCount > 0) append(" • ${chapter.pageCount} hal")
              },
              style = MaterialTheme.typography.labelSmall,
              color = GlassTextMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (chapter.isRead) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Sudah dibaca",
                tint = EmeraldMint,
                modifier = Modifier.size(14.dp),
              )
            }
          }
        }

        when {
          isExternal -> {
            IconButton(onClick = onClick) {
              Icon(
                imageVector = Icons.Rounded.OpenInNew,
                contentDescription = "Buka tautan eksternal",
                tint = GlassTextSecondary,
              )
            }
          }
          chapter.isDownloading -> {
            IconButton(onClick = onCancelDownload) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Batalkan unduhan",
                tint = CoralError,
              )
            }
          }
          chapter.isDownloaded -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.DownloadDone,
                contentDescription = "Tersimpan offline",
                tint = EmeraldMint,
                modifier = Modifier.size(20.dp),
              )
              IconButton(
                onClick = onDeleteDownload,
                modifier = Modifier.testTag("delete_dl_${chapter.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = "Hapus unduhan chapter",
                  tint = GlassTextMuted,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
          else -> {
            IconButton(
              onClick = onDownload,
              modifier = Modifier.testTag("download_btn_${chapter.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.CloudDownload,
                contentDescription = "Unduh chapter untuk baca offline",
                tint = CyanBright,
              )
            }
          }
        }
      }

      if (chapter.isDownloading) {
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
          progress = { chapter.downloadProgress },
          color = CyanCrystal,
          trackColor = Color.White.copy(alpha = 0.14f),
          modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(4.dp)),
        )
      }
    }
  }
}
