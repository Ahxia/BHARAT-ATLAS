package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    BookmarkEntity::class,
    QuizAttemptEntity::class,
    StudyNoteEntity::class,
    ExploredItemEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class AtlasDatabase : RoomDatabase() {
  abstract fun atlasDao(): AtlasDao

  companion object {
    @Volatile
    private var INSTANCE: AtlasDatabase? = null

    fun getInstance(context: Context): AtlasDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          AtlasDatabase::class.java,
          "bharat_atlas_local.db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
