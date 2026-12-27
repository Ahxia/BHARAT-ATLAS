package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AtlasDao {
  @Query("SELECT * FROM bookmarks ORDER BY savedAt DESC")
  fun observeBookmarks(): Flow<List<BookmarkEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBookmark(bookmark: BookmarkEntity)

  @Query("DELETE FROM bookmarks WHERE itemId = :itemId")
  suspend fun deleteBookmark(itemId: String)

  @Query("SELECT * FROM quiz_attempts ORDER BY completedAt DESC")
  fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

  @Insert
  suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

  @Query("DELETE FROM quiz_attempts")
  suspend fun clearQuizAttempts()

  @Query("SELECT * FROM study_notes ORDER BY updatedAt DESC")
  fun observeStudyNotes(): Flow<List<StudyNoteEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStudyNote(note: StudyNoteEntity)

  @Query("DELETE FROM study_notes WHERE id = :id")
  suspend fun deleteStudyNote(id: Int)

  @Query("SELECT * FROM explored_items ORDER BY visitedAt DESC")
  fun observeExploredItems(): Flow<List<ExploredItemEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun markExplored(item: ExploredItemEntity)
}
