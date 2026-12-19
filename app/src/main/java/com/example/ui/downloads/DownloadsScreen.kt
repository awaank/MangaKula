package com.example.ui.downloads

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.domain.model.DownloadStatus
import com.example.domain.model.MangaLanguages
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
import java.io.File
import java.util.Locale

@Composable
fun DownloadsScreen(
  viewModel: DownloadsViewModel,
  onOpenMangaDetail: (String) -> Unit,
  onReadOfflineChapter: (mangaId: String, chapterId: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .statusBarsPadding(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Header + Offline Storage Summary
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "Mode Baca Offline",
          style = MaterialTheme.typography.headlineMedium,
          color = GlassTextPrimary,
        )

        LiquidGlassSurface(
          shape = RoundedCornerShape(24.dp),
          contentPadding = PaddingValues(16.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(EmeraldMint.copy(alpha = 0.18f))
                    .border(1.dp, EmeraldMint.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.DownloadDone,
                    contentDescription = null,
                    tint = EmeraldMint,
                  )
                }
                Column {
                  Text(
                    text = "${uiState.totalChapterCount} Chapter Tersimpan",
                    style = MaterialTheme.typography.titleMedium,
                    color = GlassTextPrimary,
                  )
                  Text(
                    text = "Ukuran offline: ${formatBytes(uiState.totalStorageBytes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassTextSecondary,
                  )
                }
              }
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .padding(horizontal = 14.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Mode Hemat Kuota (Data Saver)",
                  style = MaterialTheme.typography.titleSmall,
                  color = GlassTextPrimary,
                )
                Text(
                  text = "Unduh & baca halaman dengan resolusi terkompresi",
                  style = MaterialTheme.typography.bodySmall,
                  color = GlassTextMuted,
                )
              }
              Switch(
                checked = uiState.useDataSaver,
                onCheckedChange = viewModel::toggleDataSaver,
                colors = SwitchDefaults.colors(
                  checkedThumbColor = AbyssalNight,
                  checkedTrackColor = CyanCrystal,
                ),
                modifier = Modifier.testTag("data_saver_switch"),
              )
            }
          }
        }
      }
    }

    if (uiState.groups.isEmpty()) {
      item {
        LiquidGlassSurface(
          shape = RoundedCornerShape(24.dp),
          contentPadding = PaddingValues(26.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.FolderOff,
              contentDescription = null,
              tint = CyanBright,
              modifier = Modifier.size(44.dp),
            )
            Text(
              text = "Belum Ada Chapter Offline",
              style = MaterialTheme.typography.titleLarge,
              color = GlassTextPrimary,
            )
            Text(
              text = "Buka manga apa saja lalu ketuk tombol Unduh di daftar chapter untuk membacanya tanpa koneksi internet.",
              style = MaterialTheme.typography.bodyMedium,
              color = GlassTextSecondary,
            )
          }
        }
      }
    } else {
      items(uiState.groups, key = { it.mangaId }) { group ->
        DownloadedMangaGroupCard(
          group = group,
          onOpenMangaDetail = { onOpenMangaDetail(group.mangaId) },
          onReadChapter = { chapterId -> onReadOfflineChapter(group.mangaId, chapterId) },
          onCancelDownload = viewModel::cancelDownload,
          onDeleteChapter = viewModel::deleteChapterDownload,
          onDeleteAllManga = { viewModel.deleteMangaDownloads(group.mangaId) },
        )
      }
    }
  }
}

@Composable
private fun DownloadedMangaGroupCard(
  group: DownloadedMangaGroup,
  onOpenMangaDetail: () -> Unit,
  onReadChapter: (String) -> Unit,
  onCancelDownload: (String) -> Unit,
  onDeleteChapter: (String) -> Unit,
  onDeleteAllManga: () -> Unit,
) {
  var expanded by remember { mutableStateOf(true) }

  LiquidGlassSurface(
    shape = RoundedCornerShape(24.dp),
    contentPadding = PaddingValues(14.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onOpenMangaDetail() },
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val coverModel: Any? = group.mangaCoverUrl?.let { url ->
          if (url.startsWith("/")) File(url) else url
        }
        AsyncImage(
          model = coverModel,
          contentDescription = group.mangaTitle,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(width = 58.dp, height = 82.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(DeepGlassNavy),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = group.mangaTitle,
            style = MaterialTheme.typography.titleMedium,
            color = GlassTextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text = "${MangaLanguages.badgeFor(group.originalLanguage)} • ${group.chapters.size} chapter • ${formatBytes(group.totalBytes)}",
            style = MaterialTheme.typography.labelMedium,
            color = CyanBright,
          )
        }
        IconButton(onClick = { expanded = !expanded }) {
          Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = if (expanded) "Tutup daftar chapter" else "Buka daftar chapter",
            tint = GlassTextSecondary,
          )
        }
        IconButton(
          onClick = onDeleteAllManga,
          modifier = Modifier.testTag("delete_manga_downloads_${group.mangaId}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = "Hapus semua unduhan manga ini",
            tint = CoralError,
          )
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          group.chapters.forEach { chapter ->
            val isCompleted = chapter.status == DownloadStatus.COMPLETED.name
            val isDownloading = chapter.status == DownloadStatus.DOWNLOADING.name
            val chapLabel = buildString {
              append(
                if (!chapter.chapterNumber.isNullOrBlank()) "Ch. ${chapter.chapterNumber}"
                else "Oneshot"
              )
              if (!chapter.chapterTitle.isNullOrBlank()) {
                append(" — ${chapter.chapterTitle}")
              }
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .clickable(enabled = isCompleted) { onReadChapter(chapter.chapterId) }
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("offline_chapter_${chapter.chapterId}"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = chapLabel,
                  style = MaterialTheme.typography.titleSmall,
                  color = GlassTextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                when {
                  isDownloading -> {
                    val progress = if (chapter.pageCount > 0) {
                      chapter.downloadedPages.toFloat() / chapter.pageCount.toFloat()
                    } else 0f
                    Text(
                      text = "Mengunduh ${chapter.downloadedPages}/${chapter.pageCount} halaman...",
                      style = MaterialTheme.typography.labelSmall,
                      color = CyanBright,
                    )
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                      progress = { progress.coerceIn(0f, 1f) },
                      color = CyanCrystal,
                      trackColor = Color.White.copy(alpha = 0.14f),
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    )
                  }
                  isCompleted -> {
                    Text(
                      text = "${MangaLanguages.badgeFor(chapter.translatedLanguage)} • ${chapter.pageCount} hal • ${formatBytes(chapter.totalBytes)}",
                      style = MaterialTheme.typography.labelSmall,
                      color = EmeraldMint,
                    )
                  }
                  else -> {
                    Text(
                      text = "Unduhan gagal — ketuk hapus untuk ulang",
                      style = MaterialTheme.typography.labelSmall,
                      color = CoralError,
                    )
                  }
                }
              }

              if (isDownloading) {
                IconButton(onClick = { onCancelDownload(chapter.chapterId) }) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Batalkan unduhan",
                    tint = GlassTextSecondary,
                  )
                }
              } else {
                if (isCompleted) {
                  IconButton(onClick = { onReadChapter(chapter.chapterId) }) {
                    Icon(
                      imageVector = Icons.Rounded.PlayArrow,
                      contentDescription = "Baca offline",
                      tint = CyanBright,
                    )
                  }
                }
                IconButton(onClick = { onDeleteChapter(chapter.chapterId) }) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Hapus chapter",
                    tint = CoralError.copy(alpha = 0.85f),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

private fun formatBytes(bytes: Long): String {
  if (bytes <= 0L) return "0 MB"
  val kb = bytes / 1024.0
  val mb = kb / 1024.0
  return if (mb >= 1.0) {
    String.format(Locale.US, "%.1f MB", mb)
  } else {
    String.format(Locale.US, "%.0f KB", kb)
  }
}
