package com.example.ui.search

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.GlassTextSecondary
import com.example.ui.theme.MidnightIndigo
import com.example.ui.theme.RoseQuartz

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
  viewModel: SearchViewModel,
  onMangaClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var showFilterSheet by remember { mutableStateOf(false) }
  val gridState = rememberLazyGridState()

  val activeFilterCount =
    uiState.selectedTagIds.size +
      (if (uiState.selectedOriginalLang.isNotBlank()) 1 else 0) +
      (if (uiState.selectedChapterLang.isNotBlank()) 1 else 0)

  val genreTags = remember(uiState.tags) {
    uiState.tags.filter { it.group.equals("genre", ignoreCase = true) }
  }

  val shouldLoadMore by remember {
    derivedStateOf {
      val info = gridState.layoutInfo
      val total = info.totalItemsCount
      val last = info.visibleItemsInfo.lastOrNull()?.index ?: 0
      total > 0 && last >= total - 6
    }
  }

  LaunchedEffect(shouldLoadMore) {
    if (shouldLoadMore && uiState.canLoadMore && !uiState.isLoading && !uiState.isLoadingMore) {
      viewModel.loadMore()
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .statusBarsPadding()
  ) {
    // Search Bar + Filter Trigger
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Cari & Filter Genre",
        style = MaterialTheme.typography.headlineMedium,
        color = GlassTextPrimary,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LiquidGlassSurface(
          shape = RoundedCornerShape(22.dp),
          modifier = Modifier
            .weight(1f)
            .height(52.dp),
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = null,
              tint = CyanBright,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
              if (uiState.query.isEmpty()) {
                Text(
                  text = "Judul manga, manhwa, manhua...",
                  style = MaterialTheme.typography.bodyMedium,
                  color = GlassTextMuted,
                )
              }
              BasicTextField(
                value = uiState.query,
                onValueChange = viewModel::onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = GlassTextPrimary),
                cursorBrush = SolidColor(CyanBright),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("search_input"),
              )
            }
            if (uiState.query.isNotEmpty()) {
              IconButton(
                onClick = { viewModel.onQueryChange("") },
                modifier = Modifier.testTag("clear_search_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = "Hapus pencarian",
                  tint = GlassTextSecondary,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }

        LiquidGlassSurface(
          shape = RoundedCornerShape(20.dp),
          modifier = Modifier
            .height(52.dp)
            .clickable { showFilterSheet = true }
            .testTag("open_genre_filter_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.FilterList,
              contentDescription = "Filter genre dan bahasa",
              tint = CyanBright,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = "Genre",
              style = MaterialTheme.typography.labelLarge,
              color = GlassTextPrimary,
            )
            if (activeFilterCount > 0) {
              Box(
                modifier = Modifier
                  .size(20.dp)
                  .clip(CircleShape)
                  .background(RoseQuartz),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = activeFilterCount.toString(),
                  style = MaterialTheme.typography.labelSmall,
                  color = AbyssalNight,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }

      // Quick Genre Chips row
      if (genreTags.isNotEmpty()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(genreTags.take(14), key = { it.id }) { tag ->
            LiquidGlassChip(
              text = tag.name,
              selected = uiState.selectedTagIds.contains(tag.id),
              onClick = { viewModel.toggleTag(tag.id) },
              testTag = "quick_genre_${tag.name}",
            )
          }
        }
      }
    }

    // Results Grid
    LazyVerticalGrid(
      state = gridState,
      columns = GridCells.Adaptive(minSize = 156.dp),
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      when {
        uiState.isLoading -> {
          items(6) {
            LiquidGlassSurface(shape = RoundedCornerShape(20.dp)) {
              Column {
                ShimmerBox(modifier = Modifier.fillMaxWidth().height(210.dp))
                Column(modifier = Modifier.padding(12.dp)) {
                  ShimmerBox(modifier = Modifier.fillMaxWidth(0.75f).height(14.dp))
                  Spacer(Modifier.height(6.dp))
                  ShimmerBox(modifier = Modifier.fillMaxWidth(0.45f).height(10.dp))
                }
              }
            }
          }
        }

        uiState.errorMessage != null && uiState.results.isEmpty() -> {
          item(span = { GridItemSpan(maxLineSpan) }) {
            LiquidGlassSurface(
              shape = RoundedCornerShape(24.dp),
              contentPadding = PaddingValues(22.dp),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = "Pencarian Gagal",
                  style = MaterialTheme.typography.titleMedium,
                  color = GlassTextPrimary,
                )
                Text(
                  text = uiState.errorMessage ?: "Terjadi kesalahan jaringan.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = GlassTextSecondary,
                )
                Button(
                  onClick = { viewModel.retry() },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = CyanCrystal,
                    contentColor = AbyssalNight,
                  ),
                ) {
                  Text("Muat Ulang")
                }
              }
            }
          }
        }

        uiState.results.isEmpty() -> {
          item(span = { GridItemSpan(maxLineSpan) }) {
            LiquidGlassSurface(
              shape = RoundedCornerShape(24.dp),
              contentPadding = PaddingValues(24.dp),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.SearchOff,
                  contentDescription = null,
                  tint = CyanCrystal,
                  modifier = Modifier.size(40.dp),
                )
                Text(
                  text = "Komik Tidak Ditemukan",
                  style = MaterialTheme.typography.titleMedium,
                  color = GlassTextPrimary,
                )
                Text(
                  text = "Coba kata kunci lain atau kurangi filter genre yang aktif.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = GlassTextMuted,
                )
                if (activeFilterCount > 0) {
                  TextButton(onClick = { viewModel.clearFilters() }) {
                    Text("Reset Semua Filter", color = CyanBright)
                  }
                }
              }
            }
          }
        }

        else -> {
          items(uiState.results, key = { it.id }) { manga ->
            MangaCoverCard(
              manga = manga,
              onClick = { onMangaClick(manga.id) },
              onToggleBookmark = { viewModel.toggleBookmark(manga) },
            )
          }
          if (uiState.isLoadingMore) {
            item(span = { GridItemSpan(maxLineSpan) }) {
              Box(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                contentAlignment = Alignment.Center,
              ) {
                CircularProgressIndicator(color = CyanBright, modifier = Modifier.size(28.dp))
              }
            }
          }
        }
      }
    }
  }

  if (showFilterSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showFilterSheet = false },
      sheetState = sheetState,
      containerColor = MidnightIndigo,
      contentColor = GlassTextPrimary,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Filter Genre & Bahasa",
            style = MaterialTheme.typography.headlineSmall,
            color = GlassTextPrimary,
          )
          TextButton(onClick = { viewModel.clearFilters() }) {
            Text("Reset", color = RoseQuartz)
          }
        }

        Text("Urutkan", style = MaterialTheme.typography.titleSmall, color = CyanBright)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SortOption.entries.forEach { sort ->
            LiquidGlassChip(
              text = sort.label,
              selected = uiState.selectedSort == sort,
              onClick = { viewModel.selectSort(sort) },
            )
          }
        }

        Text("Bahasa Original (Negara)", style = MaterialTheme.typography.titleSmall, color = CyanBright)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          MangaLanguages.originalLanguageOptions.forEach { opt ->
            LiquidGlassChip(
              text = opt.label,
              leadingText = opt.badge,
              selected = uiState.selectedOriginalLang == opt.code,
              onClick = { viewModel.selectOriginalLanguage(opt.code) },
            )
          }
        }

        Text("Bahasa Terjemahan Chapter", style = MaterialTheme.typography.titleSmall, color = CyanBright)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          MangaLanguages.chapterLanguageOptions.forEach { opt ->
            LiquidGlassChip(
              text = opt.label,
              leadingText = opt.badge,
              selected = uiState.selectedChapterLang == opt.code,
              onClick = { viewModel.selectChapterLanguage(opt.code) },
            )
          }
        }

        val grouped = uiState.tags.groupBy { it.group.lowercase() }
        val orderedGroups = listOf("genre" to "Genre", "theme" to "Tema", "format" to "Format")
        orderedGroups.forEach { (key, title) ->
          val list = grouped[key].orEmpty()
          if (list.isNotEmpty()) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = CyanBright)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              list.forEach { tag ->
                LiquidGlassChip(
                  text = tag.name,
                  selected = uiState.selectedTagIds.contains(tag.id),
                  onClick = { viewModel.toggleTag(tag.id) },
                )
              }
            }
          }
        }

        Button(
          onClick = { showFilterSheet = false },
          colors = ButtonDefaults.buttonColors(
            containerColor = CyanCrystal,
            contentColor = AbyssalNight,
          ),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
        ) {
          Text("Terapkan Filter", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
      }
    }
  }
}
