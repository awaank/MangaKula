package com.example.ui.favorites

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.MangaLanguages
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MangaCoverCard
import com.example.ui.theme.AbyssalNight
import com.example.ui.theme.CyanBright
import com.example.ui.theme.CyanCrystal
import com.example.ui.theme.GlassTextMuted
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.GlassTextSecondary
import com.example.ui.theme.RoseQuartz

@Composable
fun FavoritesScreen(
  viewModel: FavoritesViewModel,
  onMangaClick: (String) -> Unit,
  onExploreClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Column(
    modifier = modifier
      .fillMaxSize()
      .statusBarsPadding()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Favorit Saya",
          style = MaterialTheme.typography.headlineMedium,
          color = GlassTextPrimary,
        )
        LiquidGlassSurface(
          shape = RoundedCornerShape(50),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        ) {
          Text(
            text = "${uiState.bookmarks.size} Koleksi",
            style = MaterialTheme.typography.labelMedium,
            color = RoseQuartz,
          )
        }
      }

      LiquidGlassSurface(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp),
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
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(10.dp))
          Box(modifier = Modifier.weight(1f)) {
            if (uiState.filterQuery.isEmpty()) {
              Text(
                text = "Cari di bookmark favorit...",
                style = MaterialTheme.typography.bodyMedium,
                color = GlassTextMuted,
              )
            }
            BasicTextField(
              value = uiState.filterQuery,
              onValueChange = viewModel::updateFilterQuery,
              singleLine = true,
              textStyle = MaterialTheme.typography.bodyLarge.copy(color = GlassTextPrimary),
              cursorBrush = SolidColor(CyanBright),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("favorites_search_input"),
            )
          }
          if (uiState.filterQuery.isNotEmpty()) {
            IconButton(onClick = { viewModel.updateFilterQuery("") }) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Hapus filter",
                tint = GlassTextSecondary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(MangaLanguages.originalLanguageOptions.take(6)) { opt ->
          LiquidGlassChip(
            text = opt.label,
            leadingText = opt.badge,
            selected = uiState.selectedLang == opt.code,
            onClick = { viewModel.selectLang(opt.code) },
          )
        }
      }
    }

    LazyVerticalGrid(
      columns = GridCells.Adaptive(minSize = 156.dp),
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      if (uiState.bookmarks.isEmpty()) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          LiquidGlassSurface(
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_empty_bookmarks),
                contentDescription = "Ilustrasi belum ada bookmark favorit",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(172.dp)
                  .clip(RoundedCornerShape(18.dp)),
              )
              Icon(
                imageVector = Icons.Rounded.BookmarkBorder,
                contentDescription = null,
                tint = RoseQuartz,
                modifier = Modifier.size(36.dp),
              )
              Text(
                text = "Belum Ada Bookmark Favorit",
                style = MaterialTheme.typography.titleLarge,
                color = GlassTextPrimary,
              )
              Text(
                text = "Ketuk ikon bookmark pada manga favorit Anda untuk menyimpannya di koleksi pribadi.",
                style = MaterialTheme.typography.bodyMedium,
                color = GlassTextSecondary,
              )
              Button(
                onClick = onExploreClick,
                colors = ButtonDefaults.buttonColors(
                  containerColor = CyanCrystal,
                  contentColor = AbyssalNight,
                ),
                modifier = Modifier.testTag("favorites_explore_cta"),
              ) {
                Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Jelajahi Manga", fontWeight = FontWeight.SemiBold)
              }
            }
          }
        }
      } else {
        items(uiState.bookmarks, key = { it.id }) { manga ->
          val history = uiState.latestReadByManga[manga.id]
          val badge = if (history?.chapterNumber != null) {
            "${MangaLanguages.badgeFor(manga.originalLanguage)} • Ch.${history.chapterNumber}"
          } else null
          MangaCoverCard(
            manga = manga,
            onClick = { onMangaClick(manga.id) },
            onToggleBookmark = { viewModel.removeBookmark(manga) },
            badgeOverride = badge,
          )
        }
      }
    }
  }
}
