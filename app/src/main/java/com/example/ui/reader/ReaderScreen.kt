package com.example.ui.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import com.example.domain.model.ReaderMode
import com.example.domain.model.ReaderPage
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.ShimmerBox
import com.example.ui.theme.AbyssalNight
import com.example.ui.theme.CyanBright
import com.example.ui.theme.CyanCrystal
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GlassDarkScrim
import com.example.ui.theme.GlassTextMuted
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.GlassTextSecondary
import com.example.ui.theme.MidnightIndigo
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun ReaderScreen(
  viewModel: ReaderViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var showHud by remember { mutableStateOf(true) }
  var showModeMenu by remember { mutableStateOf(false) }

  val scope = rememberCoroutineScope()
  val listState = rememberLazyListState()
  val pagerState = rememberPagerState(
    initialPage = uiState.currentPage,
    pageCount = { uiState.pages.size.coerceAtLeast(1) },
  )

  // Sync vertical scroll position -> currentPage
  val firstVisibleIndex by remember {
    derivedStateOf { listState.firstVisibleItemIndex }
  }
  LaunchedEffect(firstVisibleIndex, uiState.readerMode, uiState.pages.size) {
    if (uiState.readerMode == ReaderMode.VERTICAL_WEBTOON && uiState.pages.isNotEmpty()) {
      viewModel.onPageChanged(firstVisibleIndex)
    }
  }

  // Sync HorizontalPager -> currentPage
  LaunchedEffect(pagerState.currentPage, uiState.readerMode, uiState.pages.size) {
    if (uiState.readerMode != ReaderMode.VERTICAL_WEBTOON && uiState.pages.isNotEmpty()) {
      viewModel.onPageChanged(pagerState.currentPage)
    }
  }

  // Jump to saved initial page when chapter finishes loading
  LaunchedEffect(uiState.currentChapterId, uiState.pages.size) {
    if (uiState.pages.isNotEmpty()) {
      val target = uiState.currentPage.coerceIn(0, uiState.pages.lastIndex)
      listState.scrollToItem(target)
      if (pagerState.currentPage != target) {
        pagerState.scrollToPage(target)
      }
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color.Black)
  ) {
    when {
      uiState.isLoading -> {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            CircularProgressIndicator(color = CyanBright)
            Text(
              text = "Memuat halaman komik...",
              style = MaterialTheme.typography.bodyMedium,
              color = GlassTextSecondary,
            )
          }
        }
      }

      uiState.errorMessage != null -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
          contentAlignment = Alignment.Center,
        ) {
          LiquidGlassSurface(
            shape = RoundedCornerShape(24.dp),
            contentPadding = PaddingValues(22.dp),
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                text = "Gagal Membuka Chapter",
                style = MaterialTheme.typography.titleMedium,
                color = GlassTextPrimary,
              )
              Text(
                text = uiState.errorMessage ?: "Periksa koneksi internet Anda.",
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
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Muat Ulang")
              }
            }
          }
        }
      }

      uiState.readerMode == ReaderMode.VERTICAL_WEBTOON -> {
        var scale by remember { mutableFloatStateOf(1f) }
        var offset by remember { mutableStateOf(Offset.Zero) }
        val transformState = rememberTransformableState { zoomChange, panChange, _ ->
          val nextScale = (scale * zoomChange).coerceIn(1f, 3f)
          scale = nextScale
          offset = if (nextScale > 1f) offset + panChange else Offset.Zero
        }

        LazyColumn(
          state = listState,
          modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
              detectTapGestures(
                onTap = { showHud = !showHud },
                onDoubleTap = {
                  if (scale > 1.1f) {
                    scale = 1f
                    offset = Offset.Zero
                  } else {
                    scale = 2f
                  }
                },
              )
            }
            .then(
              if (scale > 1.02f) {
                Modifier.transformable(state = transformState)
              } else {
                Modifier
              }
            )
            .graphicsLayer {
              scaleX = scale
              scaleY = scale
              translationX = offset.x
              translationY = offset.y
            },
          contentPadding = PaddingValues(vertical = 8.dp),
        ) {
          items(uiState.pages, key = { it.index }) { page ->
            MangaReaderPageImage(
              page = page,
              contentScale = ContentScale.FillWidth,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }

      else -> {
        HorizontalPager(
          state = pagerState,
          reverseLayout = uiState.readerMode == ReaderMode.HORIZONTAL_RTL,
          modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
              detectTapGestures(onTap = { showHud = !showHud })
            },
        ) { pageIndex ->
          val page = uiState.pages[pageIndex]
          var scale by remember(pageIndex) { mutableFloatStateOf(1f) }
          var offset by remember(pageIndex) { mutableStateOf(Offset.Zero) }
          val transformState = rememberTransformableState { zoomChange, panChange, _ ->
            val next = (scale * zoomChange).coerceIn(1f, 3.2f)
            scale = next
            offset = if (next > 1f) offset + panChange else Offset.Zero
          }

          Box(
            modifier = Modifier
              .fillMaxSize()
              .pointerInput(pageIndex) {
                detectTapGestures(
                  onTap = { showHud = !showHud },
                  onDoubleTap = {
                    if (scale > 1.1f) {
                      scale = 1f
                      offset = Offset.Zero
                    } else {
                      scale = 2.2f
                    }
                  },
                )
              }
              .then(
                if (scale > 1.02f) Modifier.transformable(transformState) else Modifier
              )
              .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
              },
            contentAlignment = Alignment.Center,
          ) {
            MangaReaderPageImage(
              page = page,
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxSize(),
            )
          }
        }
      }
    }

    // Floating Liquid Glass Top Bar
    AnimatedVisibility(
      visible = showHud,
      enter = fadeIn() + slideInVertically { -it },
      exit = fadeOut() + slideOutVertically { -it },
      modifier = Modifier.align(Alignment.TopCenter),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 14.dp, vertical = 10.dp)
      ) {
        LiquidGlassSurface(
          shape = RoundedCornerShape(24.dp),
          tintAlpha = 1.3f,
          modifier = Modifier
            .fillMaxWidth()
            .background(GlassDarkScrim, RoundedCornerShape(24.dp)),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.testTag("reader_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Tutup pembaca",
                tint = GlassTextPrimary,
              )
            }

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = uiState.mangaTitle,
                style = MaterialTheme.typography.titleSmall,
                color = GlassTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = uiState.chapterTitle,
                  style = MaterialTheme.typography.labelSmall,
                  color = CyanBright,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                if (uiState.isOfflineMode) {
                  Row(
                    modifier = Modifier
                      .clip(RoundedCornerShape(50))
                      .background(EmeraldMint.copy(alpha = 0.2f))
                      .border(1.dp, EmeraldMint.copy(alpha = 0.5f), RoundedCornerShape(50))
                      .padding(horizontal = 6.dp, vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.OfflinePin,
                      contentDescription = null,
                      tint = EmeraldMint,
                      modifier = Modifier.size(11.dp),
                    )
                    Text(
                      text = "OFFLINE",
                      style = MaterialTheme.typography.labelSmall,
                      color = EmeraldMint,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
            }

            Box {
              IconButton(
                onClick = { showModeMenu = true },
                modifier = Modifier.testTag("reader_mode_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoStories,
                  contentDescription = "Mode baca",
                  tint = CyanBright,
                )
              }
              DropdownMenu(
                expanded = showModeMenu,
                onDismissRequest = { showModeMenu = false },
                containerColor = MidnightIndigo,
              ) {
                ReaderMode.entries.forEach { mode ->
                  DropdownMenuItem(
                    text = {
                      Text(
                        text = mode.label,
                        color = if (uiState.readerMode == mode) CyanBright else GlassTextPrimary,
                        fontWeight = if (uiState.readerMode == mode) FontWeight.Bold else FontWeight.Normal,
                      )
                    },
                    onClick = {
                      viewModel.setReaderMode(mode)
                      showModeMenu = false
                    },
                  )
                }
              }
            }
          }
        }
      }
    }

    // Floating Liquid Glass Bottom Scrubber Bar
    AnimatedVisibility(
      visible = showHud && uiState.pages.isNotEmpty(),
      enter = fadeIn() + slideInVertically { it },
      exit = fadeOut() + slideOutVertically { it },
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 14.dp, vertical = 12.dp)
      ) {
        LiquidGlassSurface(
          shape = RoundedCornerShape(26.dp),
          tintAlpha = 1.3f,
          modifier = Modifier
            .fillMaxWidth()
            .background(GlassDarkScrim, RoundedCornerShape(26.dp)),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(
                onClick = { uiState.prevChapterId?.let { viewModel.loadChapter(it) } },
                enabled = uiState.prevChapterId != null,
                modifier = Modifier.testTag("reader_prev_chapter"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                  contentDescription = "Chapter sebelumnya",
                  tint = if (uiState.prevChapterId != null) GlassTextPrimary else GlassTextMuted,
                )
              }

              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = "Halaman ${uiState.currentPage + 1} / ${uiState.pages.size}",
                  style = MaterialTheme.typography.labelLarge,
                  color = GlassTextPrimary,
                )
                Text(
                  text = uiState.readerMode.label,
                  style = MaterialTheme.typography.labelSmall,
                  color = CyanBright,
                )
              }

              IconButton(
                onClick = { uiState.nextChapterId?.let { viewModel.loadChapter(it) } },
                enabled = uiState.nextChapterId != null,
                modifier = Modifier.testTag("reader_next_chapter"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                  contentDescription = "Chapter berikutnya",
                  tint = if (uiState.nextChapterId != null) GlassTextPrimary else GlassTextMuted,
                )
              }
            }

            if (uiState.pages.size > 1) {
              Slider(
                value = uiState.currentPage.toFloat(),
                onValueChange = { value ->
                  val target = value.toInt().coerceIn(0, uiState.pages.lastIndex)
                  scope.launch {
                    if (uiState.readerMode == ReaderMode.VERTICAL_WEBTOON) {
                      listState.scrollToItem(target)
                    } else {
                      pagerState.scrollToPage(target)
                    }
                  }
                },
                valueRange = 0f..(uiState.pages.lastIndex).toFloat(),
                colors = SliderDefaults.colors(
                  thumbColor = CyanBright,
                  activeTrackColor = CyanCrystal,
                  inactiveTrackColor = Color.White.copy(alpha = 0.22f),
                ),
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MangaReaderPageImage(
  page: ReaderPage,
  contentScale: ContentScale,
  modifier: Modifier = Modifier,
) {
  val model: Any? = page.localFilePath?.let { File(it) } ?: page.imageUrl
  SubcomposeAsyncImage(
    model = model,
    contentDescription = "Halaman ${page.index + 1}",
    contentScale = contentScale,
    modifier = modifier,
    loading = {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(420.dp),
        contentAlignment = Alignment.Center,
      ) {
        ShimmerBox(modifier = Modifier.fillMaxSize())
        Text(
          text = "${page.index + 1}",
          style = MaterialTheme.typography.headlineMedium,
          color = CyanBright.copy(alpha = 0.5f),
        )
      }
    },
    error = {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(260.dp)
          .background(MidnightIndigo),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "Gagal memuat halaman ${page.index + 1}",
          style = MaterialTheme.typography.bodyMedium,
          color = GlassTextMuted,
        )
      }
    },
  )
}
