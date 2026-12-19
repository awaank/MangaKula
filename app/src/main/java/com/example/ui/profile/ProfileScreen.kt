package com.example.ui.profile

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.domain.model.MangaItem
import com.example.domain.model.MangaLanguages
import com.example.domain.model.TopMangaEntry
import com.example.ui.auth.performSignOut
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.AbyssalNight
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanBright
import com.example.ui.theme.CyanCrystal
import com.example.ui.theme.DeepGlassNavy
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GlassTextMuted
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.GlassTextSecondary
import com.example.ui.theme.IndigoAurora
import com.example.ui.theme.MidnightIndigo
import com.example.ui.theme.RoseQuartz

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
  viewModel: ProfileViewModel,
  onOpenMangaDetail: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var pickerSlotIndex by remember { mutableStateOf<Int?>(null) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
    onResult = { uri ->
      if (uri != null) {
        viewModel.onPhotoPicked(context, uri)
      }
    },
  )

  val decodedAvatar = remember(uiState.photoBase64) {
    if (uiState.photoBase64.isBlank()) null
    else try {
      val bytes = Base64.decode(uiState.photoBase64, Base64.DEFAULT)
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (_: Exception) {
      null
    }
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .statusBarsPadding(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Header + Sign out
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Profil Pembaca",
          style = MaterialTheme.typography.headlineMedium,
          color = GlassTextPrimary,
        )
        OutlinedButton(
          onClick = { performSignOut(credentialManager, scope) },
          border = BorderStroke(1.dp, CoralError.copy(alpha = 0.5f)),
          shape = RoundedCornerShape(16.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          modifier = Modifier.testTag("profile_sign_out_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Logout,
            contentDescription = "Keluar akun",
            tint = CoralError,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text("Keluar", color = CoralError, style = MaterialTheme.typography.labelLarge)
        }
      }
    }

    // Avatar + Name + Stats Glass Card
    item {
      LiquidGlassSurface(
        shape = RoundedCornerShape(28.dp),
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(104.dp)
              .clickable {
                photoPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              }
              .testTag("profile_photo_picker"),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                  Brush.linearGradient(
                    colors = listOf(CyanCrystal.copy(alpha = 0.35f), IndigoAurora.copy(alpha = 0.35f))
                  )
                )
                .border(2.dp, CyanBright.copy(alpha = 0.75f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              when {
                uiState.isUploadingPhoto -> {
                  CircularProgressIndicator(color = CyanBright, modifier = Modifier.size(28.dp))
                }
                decodedAvatar != null -> {
                  Image(
                    bitmap = decodedAvatar,
                    contentDescription = "Foto profil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                }
                uiState.photoUrl.isNotBlank() -> {
                  AsyncImage(
                    model = uiState.photoUrl,
                    contentDescription = "Foto profil Google",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                }
                else -> {
                  Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = "Avatar default",
                    tint = GlassTextPrimary,
                    modifier = Modifier.size(48.dp),
                  )
                }
              }
            }

            Box(
              modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(34.dp)
                .clip(CircleShape)
                .background(CyanCrystal)
                .border(2.dp, AbyssalNight, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.CameraAlt,
                contentDescription = "Ganti foto profil",
                tint = AbyssalNight,
                modifier = Modifier.size(18.dp),
              )
            }
          }

          if (uiState.email.isNotBlank()) {
            Text(
              text = uiState.email,
              style = MaterialTheme.typography.bodySmall,
              color = GlassTextMuted,
            )
          }

          // Quick Editable Display Name Field
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "Nama Tampilan",
              style = MaterialTheme.typography.labelLarge,
              color = CyanBright,
            )
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
              if (uiState.displayName.isEmpty()) {
                Text("Masukkan nama...", color = GlassTextMuted, style = MaterialTheme.typography.bodyLarge)
              }
              BasicTextField(
                value = uiState.displayName,
                onValueChange = viewModel::onDisplayNameChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(color = GlassTextPrimary),
                cursorBrush = SolidColor(CyanBright),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("profile_name_input"),
              )
            }
          }

          // Reader Stats Row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            StatGlassPill(
              label = "Favorit",
              value = uiState.bookmarkCount.toString(),
              tint = RoseQuartz,
              modifier = Modifier.weight(1f),
            )
            StatGlassPill(
              label = "Offline",
              value = "${uiState.downloadCount} Ch",
              tint = EmeraldMint,
              modifier = Modifier.weight(1f),
            )
            StatGlassPill(
              label = "Top Komik",
              value = "${uiState.topMangas.size}/3",
              tint = AmberWarm,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    // Bio Description Card (Max 120 words)
    item {
      LiquidGlassSurface(
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Tentang Saya",
              style = MaterialTheme.typography.titleMedium,
              color = GlassTextPrimary,
            )
            val atLimit = uiState.bioWordCount >= 120
            Text(
              text = "${uiState.bioWordCount}/120 kata",
              style = MaterialTheme.typography.labelMedium,
              color = if (atLimit) AmberWarm else CyanBright,
              fontWeight = FontWeight.Bold,
            )
          }

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(128.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(Color.White.copy(alpha = 0.06f))
              .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
              .padding(14.dp)
          ) {
            if (uiState.bio.isEmpty()) {
              Text(
                text = "Ceritakan genre kesukaanmu, jadwal marathon manga, atau rekomendasi terbaikmu (maksimal 120 kata)...",
                style = MaterialTheme.typography.bodyMedium,
                color = GlassTextMuted,
              )
            }
            BasicTextField(
              value = uiState.bio,
              onValueChange = viewModel::onBioChange,
              textStyle = MaterialTheme.typography.bodyMedium.copy(color = GlassTextPrimary),
              cursorBrush = SolidColor(CyanBright),
              modifier = Modifier
                .fillMaxSize()
                .testTag("profile_bio_input"),
            )
          }
        }
      }
    }

    // Top 3 Manga / Komik Showcase
    item {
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
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = AmberWarm,
                modifier = Modifier.size(22.dp),
              )
              Text(
                text = "Top 3 Manga & Komik",
                style = MaterialTheme.typography.titleMedium,
                color = GlassTextPrimary,
              )
            }
            Text(
              text = "Ketuk untuk pilih",
              style = MaterialTheme.typography.labelSmall,
              color = GlassTextMuted,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            for (slot in 0 until 3) {
              val entry = uiState.topMangas.getOrNull(slot)
              TopMangaSlotCard(
                rank = slot + 1,
                entry = entry,
                onPick = { pickerSlotIndex = slot },
                onOpenDetail = { entry?.let { onOpenMangaDetail(it.id) } },
                onRemove = { viewModel.removeTopMangaAtSlot(slot) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }

    // Feedback Messages & Save Button
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!uiState.statusMessage.isNullOrBlank()) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = EmeraldMint.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(18.dp))
              Text(uiState.statusMessage!!, style = MaterialTheme.typography.bodySmall, color = EmeraldMint)
            }
          }
        }

        if (!uiState.errorMessage.isNullOrBlank()) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = CoralError.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, CoralError.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = uiState.errorMessage!!,
              style = MaterialTheme.typography.bodySmall,
              color = CoralError,
              modifier = Modifier.padding(12.dp),
            )
          }
        }

        Button(
          onClick = { viewModel.saveProfile() },
          enabled = !uiState.isSaving,
          colors = ButtonDefaults.buttonColors(
            containerColor = CyanCrystal,
            contentColor = AbyssalNight,
          ),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("profile_save_button"),
        ) {
          if (uiState.isSaving) {
            CircularProgressIndicator(color = AbyssalNight, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Menyimpan...", fontWeight = FontWeight.Bold)
          } else {
            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Simpan Profil", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
          }
        }
      }
    }
  }

  // Modal Bottom Sheet to pick a Manga for Top 3 slot
  val activeSlot = pickerSlotIndex
  if (activeSlot != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { pickerSlotIndex = null },
      sheetState = sheetState,
      containerColor = MidnightIndigo,
      contentColor = GlassTextPrimary,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Pilih Manga Top #${activeSlot + 1}",
          style = MaterialTheme.typography.headlineSmall,
          color = GlassTextPrimary,
        )

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = CyanBright, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
              if (uiState.searchQuery.isEmpty()) {
                Text("Cari judul manga di MangaDex...", color = GlassTextMuted, style = MaterialTheme.typography.bodyMedium)
              }
              BasicTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = GlassTextPrimary),
                cursorBrush = SolidColor(CyanBright),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("top_manga_search_input"),
              )
            }
          }
        }

        val displayList = if (uiState.searchQuery.trim().length >= 2) {
          uiState.searchResults
        } else {
          uiState.bookmarkedMangas
        }

        if (uiState.isSearchingManga) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 28.dp),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(color = CyanBright)
          }
        } else if (displayList.isEmpty()) {
          Text(
            text = if (uiState.searchQuery.trim().length >= 2) {
              "Manga tidak ditemukan."
            } else {
              "Belum ada bookmark favorit. Ketik minimal 2 huruf di atas untuk mencari langsung dari MangaDex."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = GlassTextMuted,
            modifier = Modifier.padding(vertical = 24.dp),
          )
        } else {
          Text(
            text = if (uiState.searchQuery.trim().length >= 2) "Hasil Pencarian MangaDex" else "Dari Bookmark Favoritmu",
            style = MaterialTheme.typography.labelLarge,
            color = CyanBright,
          )
          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .height(340.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(displayList, key = { it.id }) { manga ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.White.copy(alpha = 0.06f))
                  .clickable {
                    viewModel.setTopMangaAtSlot(activeSlot, manga)
                    pickerSlotIndex = null
                  }
                  .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                AsyncImage(
                  model = manga.coverUrl,
                  contentDescription = manga.title,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(width = 42.dp, height = 60.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DeepGlassNavy),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = manga.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = GlassTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "${MangaLanguages.badgeFor(manga.originalLanguage)} • ${manga.author}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GlassTextMuted,
                    maxLines = 1,
                  )
                }
                Icon(Icons.Rounded.Add, contentDescription = "Pilih", tint = CyanBright)
              }
            }
          }
        }
        Spacer(Modifier.height(10.dp))
      }
    }
  }
}

@Composable
private fun StatGlassPill(
  label: String,
  value: String,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .background(tint.copy(alpha = 0.12f))
      .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
      .padding(vertical = 10.dp, horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = tint,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = GlassTextSecondary,
    )
  }
}

@Composable
private fun TopMangaSlotCard(
  rank: Int,
  entry: TopMangaEntry?,
  onPick: () -> Unit,
  onOpenDetail: () -> Unit,
  onRemove: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val rankColor = when (rank) {
    1 -> AmberWarm
    2 -> CyanBright
    else -> RoseQuartz
  }

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(0.68f)
        .clip(RoundedCornerShape(16.dp))
        .background(Color.White.copy(alpha = 0.06f))
        .border(1.dp, rankColor.copy(alpha = if (entry != null) 0.7f else 0.32f), RoundedCornerShape(16.dp))
        .clickable { onPick() }
        .testTag("top_manga_slot_$rank"),
      contentAlignment = Alignment.Center,
    ) {
      if (entry != null) {
        AsyncImage(
          model = entry.coverUrl,
          contentDescription = entry.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(6.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(AbyssalNight.copy(alpha = 0.82f))
            .border(1.dp, rankColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
          Text(
            text = "#$rank",
            style = MaterialTheme.typography.labelSmall,
            color = rankColor,
            fontWeight = FontWeight.ExtraBold,
          )
        }
        IconButton(
          onClick = onRemove,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .testTag("top_manga_remove_$rank"),
        ) {
          Box(
            modifier = Modifier
              .size(22.dp)
              .clip(CircleShape)
              .background(AbyssalNight.copy(alpha = 0.78f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Hapus Top #$rank",
              tint = GlassTextPrimary,
              modifier = Modifier.size(14.dp),
            )
          }
        }
      } else {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "#$rank",
            style = MaterialTheme.typography.labelMedium,
            color = rankColor,
            fontWeight = FontWeight.Bold,
          )
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = "Tambah Top #$rank",
            tint = GlassTextSecondary,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }

    Text(
      text = entry?.title ?: "Pilih #$rank",
      style = MaterialTheme.typography.labelSmall,
      color = if (entry != null) GlassTextPrimary else GlassTextMuted,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .clickable(enabled = entry != null) { onOpenDetail() },
    )
  }
}
