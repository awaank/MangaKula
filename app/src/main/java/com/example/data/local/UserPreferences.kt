package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.ReaderMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mangakula_prefs")

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val PREFERRED_CHAPTER_LANG = stringPreferencesKey("preferred_chapter_lang")
    val READER_MODE = stringPreferencesKey("reader_mode")
    val USE_DATA_SAVER = booleanPreferencesKey("use_data_saver")
  }

  val preferredChapterLanguage: Flow<String> =
    context.dataStore.data.map { prefs -> prefs[Keys.PREFERRED_CHAPTER_LANG] ?: "id" }

  val readerMode: Flow<ReaderMode> =
    context.dataStore.data.map { prefs ->
      val raw = prefs[Keys.READER_MODE] ?: ReaderMode.VERTICAL_WEBTOON.name
      ReaderMode.entries.firstOrNull { it.name == raw } ?: ReaderMode.VERTICAL_WEBTOON
    }

  val useDataSaver: Flow<Boolean> =
    context.dataStore.data.map { prefs -> prefs[Keys.USE_DATA_SAVER] ?: false }

  suspend fun setPreferredChapterLanguage(langCode: String) {
    context.dataStore.edit { it[Keys.PREFERRED_CHAPTER_LANG] = langCode }
  }

  suspend fun setReaderMode(mode: ReaderMode) {
    context.dataStore.edit { it[Keys.READER_MODE] = mode.name }
  }

  suspend fun setUseDataSaver(enabled: Boolean) {
    context.dataStore.edit { it[Keys.USE_DATA_SAVER] = enabled }
  }
}
