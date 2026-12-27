package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
  @PrimaryKey val itemId: String,
  val itemType: String,
  val title: String,
  val subtitle: String,
  val savedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val topic: String,
  val score: Int,
  val totalQuestions: Int,
  val bestStreak: Int,
  val completedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "study_notes")
data class StudyNoteEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val title: String,
  val category: String,
  val content: String,
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "explored_items")
data class ExploredItemEntity(
  @PrimaryKey val itemId: String,
  val itemType: String,
  val visitedAt: Long = System.currentTimeMillis(),
)
