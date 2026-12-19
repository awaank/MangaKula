package com.example.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.AbyssalNight
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanBright
import com.example.ui.theme.CyanCrystal
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GlassTextMuted
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.GlassTextSecondary
import com.example.ui.theme.IndigoAurora
import com.example.ui.theme.MangaKulaBrandFontFamily
import com.example.ui.theme.RoseQuartz

private enum class AuthTab(val label: String) {
  SIGN_IN("Masuk"),
  SIGN_UP("Daftar"),
}

@Composable
fun AuthScreen(
  onAuthSuccess: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var selectedTab by remember { mutableStateOf(AuthTab.SIGN_IN) }
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(Unit) {
    attemptAutoSignIn(
      context = context,
      credentialManager = credentialManager,
      onAuthSuccess = onAuthSuccess,
      onUnauthenticated = {},
      scope = scope,
    )
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .statusBarsPadding()
      .navigationBarsPadding(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Spacer(Modifier.height(6.dp))

      // Liquid Glass Brand Hero Card
      LiquidGlassSurface(
        shape = RoundedCornerShape(30.dp),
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
              .clip(RoundedCornerShape(30.dp)),
          )
          Box(
            modifier = Modifier
              .matchParentSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    AbyssalNight.copy(alpha = 0.30f),
                    AbyssalNight.copy(alpha = 0.45f),
                    AbyssalNight.copy(alpha = 0.88f),
                  )
                )
              )
          )

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(CyanCrystal.copy(alpha = 0.16f))
                .border(1.2.dp, CyanBright.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = "Logo MangaKula",
                tint = CyanBright,
                modifier = Modifier.size(34.dp),
              )
            }

            Text(
              text = "MangaKula",
              style = MaterialTheme.typography.displaySmall.copy(
                fontFamily = MangaKulaBrandFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 32.sp,
                letterSpacing = 0.6.sp,
                shadow = Shadow(
                  color = Color.Black.copy(alpha = 0.88f),
                  offset = Offset(0f, 4f),
                  blurRadius = 12f,
                ),
              ),
              color = GlassTextPrimary,
            )

            Text(
              text = "Jelajahi komikmu dengan Mangakula marathon dari pagi sampe lupa mandi.",
              style = MaterialTheme.typography.bodyMedium,
              color = GlassTextSecondary,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      // Sign In / Sign Up Switcher Card
      LiquidGlassSurface(
        shape = RoundedCornerShape(28.dp),
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
          // Segmented Glass Tabs: Masuk / Daftar
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .background(Color.White.copy(alpha = 0.06f))
              .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
              .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            AuthTab.entries.forEach { tab ->
              val active = selectedTab == tab
              val bg by animateColorAsState(
                targetValue = if (active) CyanCrystal.copy(alpha = 0.24f) else Color.Transparent,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "auth_tab_bg",
              )
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(bg)
                  .then(
                    if (active) Modifier.border(1.dp, CyanBright.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    else Modifier
                  )
                  .clickable {
                    selectedTab = tab
                    errorMessage = null
                  }
                  .testTag("auth_tab_${tab.name.lowercase()}"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = tab.label,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                  color = if (active) CyanBright else GlassTextMuted,
                )
              }
            }
          }

          AnimatedContent(targetState = selectedTab, label = "auth_copy") { tab ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = if (tab == AuthTab.SIGN_IN) "Selamat Datang Kembali" else "Buat Akun MangaKula",
                style = MaterialTheme.typography.headlineSmall,
                color = GlassTextPrimary,
              )
              Text(
                text = if (tab == AuthTab.SIGN_IN) {
                  "Masuk untuk membuka profil pembaca, Top 3 manga favorit, bookmark, dan mode baca offline."
                } else {
                  "Daftar dalam satu ketukan menggunakan akun Google untuk mengatur foto profil, bio 120 kata, dan daftar Top 3 komikmu."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = GlassTextSecondary,
              )
            }
          }

          // Primary Google Sign-In / Sign-Up Button
          Button(
            onClick = {
              errorMessage = null
              isLoading = true
              onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                  isLoading = false
                  onAuthSuccess()
                },
                onAuthError = { msg ->
                  isLoading = false
                  errorMessage = msg
                },
                scope = scope,
                onAuthCancelled = {
                  isLoading = false
                },
              )
            },
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(
              containerColor = CyanCrystal,
              contentColor = AbyssalNight,
            ),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(54.dp)
              .testTag("google_sign_in_button"),
          ) {
            if (isLoading) {
              CircularProgressIndicator(
                color = AbyssalNight,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(22.dp),
              )
              Spacer(Modifier.width(10.dp))
              Text("Menghubungkan...", fontWeight = FontWeight.Bold)
            } else {
              Box(
                modifier = Modifier
                  .size(26.dp)
                  .clip(CircleShape)
                  .background(AbyssalNight.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "G",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.ExtraBold,
                  color = AbyssalNight,
                )
              }
              Spacer(Modifier.width(10.dp))
              Text(
                text = if (selectedTab == AuthTab.SIGN_IN) "Masuk dengan Google" else "Daftar dengan Google",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          if (!errorMessage.isNullOrBlank()) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = CoralError.copy(alpha = 0.14f),
              border = BorderStroke(1.dp, CoralError.copy(alpha = 0.45f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = errorMessage!!,
                style = MaterialTheme.typography.bodySmall,
                color = CoralError,
                modifier = Modifier.padding(12.dp),
              )
            }
          }

          // Clear transparency note about Email/Password auth
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White.copy(alpha = 0.05f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = IndigoAurora,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "Saat ini masuk dan daftar akun diaktifkan melalui Google Sign-In yang aman. Metode email & kata sandi memerlukan pengaktifan manual penyedia Email/Password di Firebase Console.",
                style = MaterialTheme.typography.bodySmall,
                color = GlassTextMuted,
              )
            }
          }
        }
      }

      // Feature Highlights Strip
      LiquidGlassSurface(
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          AuthFeatureRow(
            icon = Icons.Rounded.Language,
            title = "Multi-Bahasa MangaDex",
            subtitle = "Bahasa Indonesia, Jepang, Korea, Tiongkok & lainnya",
            tint = CyanBright,
          )
          AuthFeatureRow(
            icon = Icons.Rounded.BookmarkAdded,
            title = "Profil & Top 3 Komik",
            subtitle = "Tunjukkan foto profil, bio 120 kata, dan 3 komik andalan",
            tint = RoseQuartz,
          )
          AuthFeatureRow(
            icon = Icons.Rounded.DownloadDone,
            title = "Unduh & Baca Offline",
            subtitle = "Simpan chapter untuk marathon tanpa kuota",
            tint = EmeraldMint,
          )
          AuthFeatureRow(
            icon = Icons.Rounded.AccountCircle,
            title = "Akun Pribadi Aman",
            subtitle = "Data profil tersimpan aman khusus milik akunmu",
            tint = IndigoAurora,
          )
        }
      }
      Spacer(Modifier.height(10.dp))
    }
  }
}

@Composable
private fun AuthFeatureRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  tint: Color,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(tint.copy(alpha = 0.16f))
        .border(1.dp, tint.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(20.dp),
      )
    }
    Column {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = GlassTextPrimary,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = GlassTextMuted,
      )
    }
  }
}
