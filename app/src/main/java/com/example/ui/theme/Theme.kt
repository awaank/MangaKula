package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LiquidGlassColorScheme =
  darkColorScheme(
    primary = CyanCrystal,
    onPrimary = AbyssalNight,
    primaryContainer = DeepGlassNavy,
    onPrimaryContainer = CyanBright,
    secondary = IndigoAurora,
    onSecondary = AbyssalNight,
    secondaryContainer = ElevatedGlassSurface,
    onSecondaryContainer = GlassTextPrimary,
    tertiary = RoseQuartz,
    onTertiary = AbyssalNight,
    background = AbyssalNight,
    onBackground = GlassTextPrimary,
    surface = MidnightIndigo,
    onSurface = GlassTextPrimary,
    surfaceVariant = DeepGlassNavy,
    onSurfaceVariant = GlassTextSecondary,
    outline = GlassBorderMid,
    outlineVariant = GlassBorderBottomRight,
    error = CoralError,
    onError = AbyssalNight,
  )

val LiquidGlassShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun MangaKulaTheme(content: @Composable () -> Unit) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
      }
    }
  }

  MaterialTheme(
    colorScheme = LiquidGlassColorScheme,
    typography = Typography,
    shapes = LiquidGlassShapes,
    content = content,
  )
}
