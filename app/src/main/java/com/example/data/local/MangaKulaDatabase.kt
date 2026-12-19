package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [BookmarkEntity::class, DownloadedChapterEntity::class, ReadHistoryEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class MangaKulaDatabase : RoomDatabase() {
  abstract fun mangaKulaDao(): MangaKulaDao

  companion object {
    @Volatile private var instance: MangaKulaDatabase? = null

    fun getInstance(context: Context): MangaKulaDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
              context.applicationContext,
              MangaKulaDatabase::class.java,
              "mangakula_db",
            )
              .fallbackToDestructiveMigration(dropAllTables = true)
              .build()
              .also { instance = it }
        }
    }
  }
}
