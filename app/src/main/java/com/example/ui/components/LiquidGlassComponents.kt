package com.example.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.domain.model.MangaItem
import com.example.domain.model.MangaLanguages
import com.example.ui.theme.AbyssalNight
import com.example.ui.theme.CyanBright
import com.example.ui.theme.CyanCrystal
import com.example.ui.theme.DeepGlassNavy
import com.example.ui.theme.GlassBorderBottomRight
import com.example.ui.theme.GlassBorderMid
import com.example.ui.theme.GlassBorderTopLeft
import com.example.ui.theme.GlassFillBottom
import com.example.ui.theme.GlassFillTop
import com.example.ui.theme.GlassTextMuted
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.GlassTextSecondary
import com.example.ui.theme.IndigoAurora
import com.example.ui.theme.MidnightIndigo
import com.example.ui.theme.RoseQuartz
import java.io.File

@Composable
fun LiquidGlassBackground(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "aurora_motion")
  val drift by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 12000, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "aurora_drift",
  )

  val orbModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    Modifier.blur(85.dp)
  } else {
    Modifier
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(AbyssalNight, MidnightIndigo, DeepGlassNavy, AbyssalNight)
        )
      )
  ) {
    // Top-left cyan liquid glass light orb
    Box(
      modifier = Modifier
        .size(300.dp)
        .offset(x = (-70 + drift * 32).dp, y = (-60 + drift * 24).dp)
        .then(orbModifier)
        .background(
          Brush.radialGradient(
            colors = listOf(CyanCrystal.copy(alpha = 0.28f), Color.Transparent)
          ),
          shape = CircleShape,
        )
    )

    // Mid-right indigo aurora orb
    Box(
      modifier = Modifier
        .align(Alignment.CenterEnd)
        .size(320.dp)
        .offset(x = (90 - drift * 28).dp, y = (-40 + drift * 40).dp)
        .then(orbModifier)
        .background(
          Brush.radialGradient(
            colors = listOf(IndigoAurora.copy(alpha = 0.26f), Color.Transparent)
          ),
          shape = CircleShape,
        )
    )

    // Bottom-left rose quartz glow orb
    Box(
      modifier = Modifier
        .align(Alignment.BottomStart)
        .size(260.dp)
        .offset(x = (-40 + drift * 24).dp, y = (70 - drift * 20).dp)
        .then(orbModifier)
        .background(
          Brush.radialGradient(
            colors = listOf(RoseQuartz.copy(alpha = 0.16f), Color.Transparent)
          ),
          shape = CircleShape,
        )
    )

    content()
  }
}

@Composable
fun LiquidGlassSurface(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(24.dp),
  tintAlpha: Float = 1f,
  borderWidth: Dp = 1.dp,
  contentPadding: PaddingValues = PaddingValues(0.dp),
  content: @Composable BoxScope.() -> Unit,
) {
  val fillBrush = Brush.linearGradient(
    colors = listOf(
      GlassFillTop.copy(alpha = GlassFillTop.alpha * tintAlpha),
      Color.White.copy(alpha = 0.08f * tintAlpha),
      GlassFillBottom.copy(alpha = GlassFillBottom.alpha * tintAlpha),
    ),
    start = Offset(0f, 0f),
    end = Offset(800f, 800f),
  )

  val borderBrush = Brush.linearGradient(
    colors = listOf(
      GlassBorderTopLeft,
      GlassBorderMid,
      GlassBorderBottomRight,
      Color.White.copy(alpha = 0.22f),
    ),
    start = Offset(0f, 0f),
    end = Offset(700f, 700f),
  )

  Box(
    modifier = modifier
      .clip(shape)
      .background(fillBrush)
      .border(width = borderWidth, brush = borderBrush, shape = shape)
      .padding(contentPadding),
    content = content,
  )
}

@Composable
fun LiquidGlassChip(
  text: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  leadingText: String? = null,
  testTag: String? = null,
) {
  val containerColor by animateColorAsState(
    targetValue = if (selected) CyanCrystal.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.07f),
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "chip_bg",
  )
  val borderColor by animateColorAsState(
    targetValue = if (selected) CyanBright.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.22f),
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "chip_border",
  )
  val contentColor by animateColorAsState(
    targetValue = if (selected) CyanBright else GlassTextSecondary,
    label = "chip_text",
  )

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(50),
    color = containerColor,
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier
      .minimumInteractiveComponentSize()
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (!leadingText.isNullOrBlank()) {
        Text(
          text = leadingText,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = if (selected) CyanBright else IndigoAurora,
        )
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = contentColor,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
  val transition = rememberInfiniteTransition(label = "shimmer")
  val shift by transition.animateFloat(
    initialValue = -300f,
    targetValue = 900f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1300, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "shimmer_shift",
  )

  Box(
    modifier = modifier.background(
      Brush.linearGradient(
        colors = listOf(
          Color.White.copy(alpha = 0.05f),
          Color.White.copy(alpha = 0.16f),
          Color.White.copy(alpha = 0.05f),
        ),
        start = Offset(shift, 0f),
        end = Offset(shift + 300f, 300f),
      )
    )
  )
}

@Composable
fun MangaCoverCard(
  manga: MangaItem,
  onClick: () -> Unit,
  onToggleBookmark: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
  badgeOverride: String? = null,
) {
  LiquidGlassSurface(
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("manga_card_${manga.id}"),
    shape = RoundedCornerShape(20.dp),
    tintAlpha = 0.9f,
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(0.70f)
          .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
      ) {
        val imageModel: Any? = manga.coverUrl?.let { url ->
          if (url.startsWith("/")) File(url) else url
        }

        SubcomposeAsyncImage(
          model = imageModel,
          contentDescription = manga.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
          loading = { ShimmerBox(Modifier.fillMaxSize()) },
          error = {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(DeepGlassNavy),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = manga.title.take(2).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = CyanCrystal.copy(alpha = 0.6f),
              )
            }
          },
        )

        // Subtle bottom gradient vignette for crisp badge readability
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .align(Alignment.BottomCenter)
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, AbyssalNight.copy(alpha = 0.82f))
              )
            )
        )

        // Original language badge (e.g., ID, JP, KR, CN)
        val langBadge = badgeOverride ?: MangaLanguages.badgeFor(manga.originalLanguage)
        Box(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(8.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(AbyssalNight.copy(alpha = 0.72f))
            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text(
            text = langBadge,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = CyanBright,
          )
        }

        // Bookmark button with >=48dp touch target
        if (onToggleBookmark != null) {
          IconButton(
            onClick = onToggleBookmark,
            modifier = Modifier
              .align(Alignment.TopEnd)
              .testTag("bookmark_btn_${manga.id}"),
          ) {
            Box(
              modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(AbyssalNight.copy(alpha = 0.68f))
                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = if (manga.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = if (manga.isBookmarked) "Hapus dari favorit" else "Simpan ke favorit",
                tint = if (manga.isBookmarked) RoseQuartz else GlassTextPrimary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 11.dp, vertical = 10.dp)
      ) {
        Text(
          text = manga.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = GlassTextPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = "${MangaLanguages.labelFor(manga.originalLanguage)} • ${manga.author}",
          style = MaterialTheme.typography.labelSmall,
          color = GlassTextMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

data class GlassNavItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val badgeCount: Int = 0,
)

@Composable
fun LiquidGlassBottomBar(
  items: List<GlassNavItem>,
  currentRoute: String,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 16.dp, vertical = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    LiquidGlassSurface(
      shape = RoundedCornerShape(30.dp),
      tintAlpha = 1.25f,
      borderWidth = 1.2.dp,
      modifier = Modifier
        .fillMaxWidth()
        .background(AbyssalNight.copy(alpha = 0.58f), RoundedCornerShape(30.dp)),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        items.forEach { item ->
          val selected = currentRoute == item.route
          val pillColor by animateColorAsState(
            targetValue = if (selected) CyanCrystal.copy(alpha = 0.22f) else Color.Transparent,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "nav_pill",
          )
          val iconTint by animateColorAsState(
            targetValue = if (selected) CyanBright else GlassTextMuted,
            label = "nav_icon",
          )

          Box(
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(22.dp))
              .background(pillColor)
              .then(
                if (selected) {
                  Modifier.border(
                    width = 1.dp,
                    color = CyanBright.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(22.dp),
                  )
                } else Modifier
              )
              .clickable { onSelect(item.route) }
              .padding(vertical = 8.dp)
              .testTag("nav_${item.route}"),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Box {
                Icon(
                  imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                  contentDescription = item.label,
                  tint = iconTint,
                  modifier = Modifier.size(22.dp),
                )
                if (item.badgeCount > 0) {
                  Box(
                    modifier = Modifier
                      .align(Alignment.TopEnd)
                      .offset(x = 6.dp, y = (-3).dp)
                      .size(16.dp)
                      .clip(CircleShape)
                      .background(RoseQuartz),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = item.badgeCount.coerceAtMost(99).toString(),
                      style = MaterialTheme.typography.labelSmall,
                      color = AbyssalNight,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
              Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) GlassTextPrimary else GlassTextMuted,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}
