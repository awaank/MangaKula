package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.domain.model.TopMangaEntry
import com.example.domain.model.UserProfile
import com.example.domain.model.countWords
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class UserProfileRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("Silakan masuk dengan Google terlebih dahulu.")
  }

  fun observeUserProfile(userId: String): Flow<UserProfile?> =
    db.collection("users").document(userId)
      .snapshots()
      .map { snapshot ->
        if (snapshot.exists()) {
          snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } else {
          null
        }
      }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: (error as? Exception)
        if (rootError != null && auth.currentUser?.uid == userId) {
          handleFirestoreError(rootError, OperationType.GET, "users/$userId")
        }
        throw error
      }

  suspend fun ensureProfileExists(
    userId: String,
    defaultName: String,
    email: String?,
    googlePhotoUrl: String?,
  ): Result<Unit> {
    val docPath = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Sesi pengguna berubah." }
      val docRef = db.collection("users").document(uid)
      val snap = docRef.get().await()
      if (!snap.exists()) {
        val safeName = defaultName.trim().ifBlank { "Pembaca MangaKula" }.take(60)
        val payload = mapOf(
          "userId" to uid,
          "displayName" to safeName,
          "email" to email?.take(160),
          "bio" to "",
          "photoUrl" to googlePhotoUrl?.take(600),
          "topMangaIds" to emptyList<String>(),
          "topMangaTitles" to emptyList<String>(),
          "topMangaCovers" to emptyList<String>(),
          "topMangaLangs" to emptyList<String>(),
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null } as Map<String, Any>
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (ce: CancellationException) {
      throw ce
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun saveProfile(
    userId: String,
    displayName: String,
    bio: String,
    topMangas: List<TopMangaEntry>,
    photoBase64: String? = null,
    email: String? = null,
    photoUrl: String? = null,
  ): Result<Unit> {
    val docPath = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Sesi pengguna berubah." }

      val cleanName = displayName.trim().take(60)
      require(cleanName.isNotEmpty()) { "Nama profil tidak boleh kosong." }

      val cleanBio = bio.trim()
      require(countWords(cleanBio) <= 120) { "Deskripsi maksimal 120 kata." }
      require(cleanBio.length <= 1500) { "Deskripsi maksimal 1500 karakter." }

      val top3 = topMangas.take(3)
      val ids = top3.map { it.id.take(128) }
      val titles = top3.map { it.title.take(120) }
      val covers = top3.map { it.coverUrl.take(500) }
      val langs = top3.map { it.originalLanguage.take(12) }

      val docRef = db.collection("users").document(uid)
      val existing = docRef.get().await()

      if (!existing.exists()) {
        val createPayload = mutableMapOf<String, Any?>(
          "userId" to uid,
          "displayName" to cleanName,
          "email" to email?.take(160),
          "bio" to cleanBio,
          "photoUrl" to photoUrl?.take(600),
          "photoBase64" to photoBase64?.takeIf { it.isNotBlank() && it.length <= 180000 },
          "topMangaIds" to ids,
          "topMangaTitles" to titles,
          "topMangaCovers" to covers,
          "topMangaLangs" to langs,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null } as Map<String, Any>
        docRef.set(createPayload).await()
      } else {
        val updatePayload = mutableMapOf<String, Any>(
          "displayName" to cleanName,
          "bio" to cleanBio,
          "topMangaIds" to ids,
          "topMangaTitles" to titles,
          "topMangaCovers" to covers,
          "topMangaLangs" to langs,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        if (!photoBase64.isNullOrBlank()) {
          require(photoBase64.length <= 180000) { "Ukuran foto terlalu besar." }
          updatePayload["photoBase64"] = photoBase64
        }
        docRef.update(updatePayload).await()
      }
      Result.success(Unit)
    } catch (ce: CancellationException) {
      throw ce
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateProfilePhoto(userId: String, photoBase64: String): Result<Unit> {
    val docPath = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Sesi pengguna berubah." }
      require(photoBase64.length in 1..180000) { "Ukuran foto terlalu besar." }
      db.collection("users").document(uid)
        .update(
          mapOf(
            "photoBase64" to photoBase64,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (ce: CancellationException) {
      throw ce
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun compressUriToBase64(context: Context, uri: Uri): Result<String> =
    withContext(Dispatchers.IO) {
      try {
        val resolver = context.applicationContext.contentResolver
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
          ?: return@withContext Result.failure(IllegalStateException("Gagal membaca gambar."))
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        while (bounds.outWidth / sample > 512 || bounds.outHeight / sample > 512) {
          sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
          ?: return@withContext Result.failure(IllegalStateException("Format gambar tidak didukung."))

        // Center crop to square 256x256 for crisp avatar
        val side = minOf(decoded.width, decoded.height)
        val x = (decoded.width - side) / 2
        val y = (decoded.height - side) / 2
        val square = Bitmap.createBitmap(decoded, x, y, side, side)
        val scaled = Bitmap.createScaledBitmap(square, 256, 256, true)

        var quality = 80
        var encoded: String
        do {
          val out = ByteArrayOutputStream()
          scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
          encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
          quality -= 10
        } while (encoded.length > 150000 && quality >= 30)

        if (square != decoded) decoded.recycle()
        if (scaled != square) square.recycle()
        scaled.recycle()

        Result.success(encoded)
      } catch (ce: CancellationException) {
        throw ce
      } catch (e: Exception) {
        Result.failure(e)
      }
    }
}
