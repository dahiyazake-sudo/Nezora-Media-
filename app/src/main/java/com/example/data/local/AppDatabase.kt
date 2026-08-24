package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.entities.ArticleEntity
import com.example.data.local.entities.EventEntity
import com.example.data.local.entities.VideoEntity

@Database(
  entities = [ArticleEntity::class, EventEntity::class, VideoEntity::class],
  version = 1,
  exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun articleDao(): ArticleDao
  abstract fun eventDao(): EventDao
  abstract fun videoDao(): VideoDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "nezora_media_database"
        ).fallbackToDestructiveMigration().build()
        INSTANCE = instance
        instance
      }
    }
  }
}
