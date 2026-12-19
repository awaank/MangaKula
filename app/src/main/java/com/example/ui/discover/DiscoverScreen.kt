package com.example.ui.discover

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.MangaLanguages
import com.example.domain.model.SortOption
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MangaCoverCard
import com.example.ui.components.ShimmerBox
import com.example.ui.theme.AbyssalNight
import com.example.ui.theme.CyanBright
import com.example.ui.theme.CyanCrystal
import com.example.ui.theme.GlassTextMuted
import com.example.ui.theme.MangaKulaBrandFontFamily
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.GlassTextSecondary
import com.example.ui.theme.IndigoAurora

@Composable
fun DiscoverScreen(
  viewModel: DiscoverViewModel,
  onMangaClick: (String) -> Unit,
  onNavigateToSearch: () -> Unit,
  onNavigateToDownloads: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val gridState = rememberLazyGridState()

  val shouldLoadMore by remember {
    derivedStateOf {
      val layoutInfo = gridState.layoutInfo
      val totalItems = layoutInfo.totalItemsCount
      val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
      totalItems > 0 && lastVisible >= totalItems - 6
    }
  }

  LaunchedEffect(shouldLoadMore) {
    if (shouldLoadMore && uiState.canLoadMore && !uiState.isLoading && !uiState.isLoadingMore) {
      viewModel.loadMore()
    }
  }

  LazyVerticalGrid(
    state = gridState,
    columns = GridCells.Adaptive(minSize = 156.dp),
    modifier = modifier
      .fillMaxSize()
      .statusBarsPadding(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Liquid Glass Hero Header
    item(span = { GridItemSpan(maxLineSpan) }) {
      LiquidGlassSurface(
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(modifier = Modifier.fillMaxWidth()) {
          Image(
            painter = painterResource(id = R.drawable.img_mangakula_banner),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.72f,
            modifier = Modifier
              .matchParentSize()
              .clip(RoundedCornerShape(28.dp)),
          )
          Box(
            modifier = Modifier
              .matchParentSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    AbyssalNight.copy(alpha = 0.56f),
                    AbyssalNight.copy(alpha = 0.38f),
                    AbyssalNight.copy(alpha = 0.80f),
                  )
                )
              )
          )

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = CyanBright,
                  modifier = Modifier.size(22.dp),
                )
                Text(
                  text = "MangaKula",
                  style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = MangaKulaBrandFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 26.sp,
                    letterSpacing = 0.4.sp,
                    shadow = Shadow(
                      color = Color.Black.copy(alpha = 0.85f),
                      offset = Offset(0f, 3f),
                      blurRadius = 10f,
                    ),
                  ),
                  color = GlassTextPrimary,
                )
              }

              LiquidGlassSurface(
                shape = RoundedCornerShape(50),
                modifier = Modifier
                  .clickable(onClick = onNavigateToSearch)
                  .testTag("discover_quick_search"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Cari manga",
                    tint = CyanBright,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = "Cari",
                    style = MaterialTheme.typography.labelLarge,
                    color = GlassTextPrimary,
                  )
                }
              }
            }

            Text(
              text = "Jelajahi komikmu dengan Mangakula marathon dari pagi sampe lupa mandi",
              style = MaterialTheme.typography.bodyMedium,
              color = GlassTextSecondary,
            )
          }
        }
      }
    }

    // Chapter Translation Language Selector
    item(span = { GridItemSpan(maxLineSpan) }) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Translate,
            contentDescription = null,
            tint = CyanCrystal,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "Bahasa Chapter",
            style = MaterialTheme.typography.titleSmall,
            color = GlassTextPrimary,
          )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(MangaLanguages.chapterLanguageOptions) { option ->
            LiquidGlassChip(
              text = option.label,
              leadingText = option.badge,
              selected = uiState.selectedChapterLang == option.code,
              onClick = { viewModel.selectChapterLanguage(option.code) },
              testTag = "chap_lang_${option.code.ifBlank { "all" }}",
            )
          }
        }
      }
    }

    // Original Language (Country of Origin) Selector
    item(span = { GridItemSpan(maxLineSpan) }) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Bahasa Original / Negara Asal",
          style = MaterialTheme.typography.titleSmall,
          color = GlassTextPrimary,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(MangaLanguages.originalLanguageOptions) { option ->
            LiquidGlassChip(
              text = option.label,
              leadingText = option.badge,
              selected = uiState.selectedOriginalLang == option.code,
              onClick = { viewModel.selectOriginalLanguage(option.code) },
              testTag = "orig_lang_${option.code.ifBlank { "all" }}",
            )
          }
        }
      }
    }

    // Sort Options
    item(span = { GridItemSpan(maxLineSpan) }) {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(SortOption.entries) { sort ->
          LiquidGlassChip(
            text = sort.label,
            selected = uiState.selectedSort == sort,
            onClick = { viewModel.selectSort(sort) },
            testTag = "sort_${sort.name}",
          )
        }
      }
    }

    // Content State
    when {
      uiState.isLoading -> {
        items(6) {
          LiquidGlassSurface(shape = RoundedCornerShape(20.dp)) {
            Column {
              ShimmerBox(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(220.dp)
              )
              Column(modifier = Modifier.padding(12.dp)) {
                ShimmerBox(
                  modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(6.dp))
                )
                Spacer(modifier = Modifier.height(6.dp))
                ShimmerBox(
                  modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(11.dp)
                    .clip(RoundedCornerShape(6.dp))
                )
              }
            }
          }
        }
      }

      uiState.errorMessage != null && uiState.items.isEmpty() -> {
        item(span = { GridItemSpan(maxLineSpan) }) {
          LiquidGlassSurface(
            shape = RoundedCornerShape(24.dp),
            contentPadding = PaddingValues(22.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = IndigoAurora,
                modifier = Modifier.size(44.dp),
              )
              Text(
                text = "Tidak Dapat Terhubung ke MangaDex",
                style = MaterialTheme.typography.titleMedium,
                color = GlassTextPrimary,
              )
              Text(
                text = uiState.errorMessage ?: "Periksa koneksi internet Anda atau baca komik yang sudah diunduh.",
                style = MaterialTheme.typography.bodyMedium,
                color = GlassTextSecondary,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                  onClick = { viewModel.refresh() },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = CyanCrystal,
                    contentColor = AbyssalNight,
                  ),
                  modifier = Modifier.testTag("discover_retry_button"),
                ) {
                  Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Coba Lagi", fontWeight = FontWeight.SemiBold)
                }
                Button(
                  onClick = onNavigateToDownloads,
                  colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.14f),
                    contentColor = GlassTextPrimary,
                  ),
                  modifier = Modifier.testTag("discover_offline_button"),
                ) {
                  Text("Baca Offline")
                }
              }
            }
          }
        }
      }

      uiState.items.isEmpty() -> {
        item(span = { GridItemSpan(maxLineSpan) }) {
          LiquidGlassSurface(
            shape = RoundedCornerShape(24.dp),
            contentPadding = PaddingValues(24.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "Belum Ada Komik Untuk Kombinasi Bahasa Ini",
                style = MaterialTheme.typography.titleMedium,
                color = GlassTextPrimary,
              )
              Text(
                text = "Coba pilih 'Semua Bahasa' atau 'Semua Negara' di filter atas.",
                style = MaterialTheme.typography.bodyMedium,
                color = GlassTextMuted,
              )
            }
          }
        }
      }

      else -> {
        items(uiState.items, key = { it.id }) { manga ->
          MangaCoverCard(
            manga = manga,
            onClick = { onMangaClick(manga.id) },
            onToggleBookmark = { viewModel.toggleBookmark(manga) },
          )
        }

        if (uiState.isLoadingMore) {
          item(span = { GridItemSpan(maxLineSpan) }) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator(
                color = CyanBright,
                modifier = Modifier.size(28.dp),
              )
            }
          }
        }
      }
    }
  }
}
