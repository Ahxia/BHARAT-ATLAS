package com.example.data.repository

import com.example.data.local.AtlasDao
import com.example.data.local.BookmarkEntity
import com.example.data.local.ExploredItemEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.StudyNoteEntity
import com.example.data.model.AtlasDetailItem
import com.example.data.model.DidYouKnowFact
import com.example.data.model.Dynasty
import com.example.data.model.HistoryEvent
import com.example.data.model.LandformFeature
import com.example.data.model.MonumentFeature
import com.example.data.model.QuizDifficulty
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizTopic
import com.example.data.model.RiverFeature
import com.example.data.model.StateUt
import kotlinx.coroutines.flow.Flow

class AtlasRepository(private val dao: AtlasDao) {
  val historyEvents: List<HistoryEvent> = HistoryDataset.events
  val dynasties: List<Dynasty> = HistoryDataset.dynasties
  val statesAndUts: List<StateUt> = GeographyStatesDataset.statesAndUts
  val rivers: List<RiverFeature> = GeographyFeaturesDataset.rivers
  val landforms: List<LandformFeature> = GeographyFeaturesDataset.landforms
  val monuments: List<MonumentFeature> = GeographyFeaturesDataset.monuments
  val facts: List<DidYouKnowFact> = QuizAndFactsDataset.facts

  val totalCatalogCount: Int
    get() = historyEvents.size + dynasties.size + statesAndUts.size +
      rivers.size + landforms.size + monuments.size

  val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
  val quizAttempts: Flow<List<QuizAttemptEntity>> = dao.observeQuizAttempts()
  val studyNotes: Flow<List<StudyNoteEntity>> = dao.observeStudyNotes()
  val exploredItems: Flow<List<ExploredItemEntity>> = dao.observeExploredItems()

  suspend fun toggleBookmark(item: AtlasDetailItem, isCurrentlySaved: Boolean) {
    if (isCurrentlySaved) {
      dao.deleteBookmark(item.itemId)
    } else {
      dao.insertBookmark(
        BookmarkEntity(
          itemId = item.itemId,
          itemType = item.itemType,
          title = item.displayTitle,
          subtitle = item.displaySubtitle,
        )
      )
    }
  }

  suspend fun removeBookmarkById(itemId: String) {
    dao.deleteBookmark(itemId)
  }

  suspend fun markItemExplored(itemId: String, itemType: String) {
    dao.markExplored(ExploredItemEntity(itemId = itemId, itemType = itemType))
  }

  suspend fun saveQuizAttempt(topic: String, score: Int, total: Int, bestStreak: Int) {
    dao.insertQuizAttempt(
      QuizAttemptEntity(
        topic = topic,
        score = score,
        totalQuestions = total,
        bestStreak = bestStreak,
      )
    )
  }

  suspend fun clearQuizHistory() {
    dao.clearQuizAttempts()
  }

  suspend fun saveStudyNote(id: Int = 0, title: String, category: String, content: String) {
    dao.upsertStudyNote(
      StudyNoteEntity(
        id = id,
        title = title.trim(),
        category = category,
        content = content.trim(),
        updatedAt = System.currentTimeMillis(),
      )
    )
  }

  suspend fun deleteStudyNote(id: Int) {
    dao.deleteStudyNote(id)
  }

  fun findDetailItem(itemId: String, itemType: String): AtlasDetailItem? {
    return when (itemType) {
      "HISTORY" -> historyEvents.find { it.id == itemId }?.let { AtlasDetailItem.Event(it) }
      "DYNASTY" -> dynasties.find { it.id == itemId }?.let { AtlasDetailItem.Empire(it) }
      "STATE" -> statesAndUts.find { it.id == itemId }?.let { AtlasDetailItem.State(it) }
      "RIVER" -> rivers.find { it.id == itemId }?.let { AtlasDetailItem.River(it) }
      "LANDFORM" -> landforms.find { it.id == itemId }?.let { AtlasDetailItem.Landform(it) }
      "MONUMENT" -> monuments.find { it.id == itemId }?.let { AtlasDetailItem.Monument(it) }
      else -> null
    }
  }

  fun searchAll(query: String): List<AtlasDetailItem> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return emptyList()
    val results = mutableListOf<AtlasDetailItem>()
    historyEvents.filter {
      it.title.lowercase().contains(q) ||
        it.subtitle.lowercase().contains(q) ||
        it.location.lowercase().contains(q) ||
        it.yearLabel.lowercase().contains(q) ||
        it.category.lowercase().contains(q)
    }.forEach { results.add(AtlasDetailItem.Event(it)) }

    dynasties.filter {
      it.name.lowercase().contains(q) ||
        it.capital.lowercase().contains(q) ||
        it.keyRulers.lowercase().contains(q)
    }.forEach { results.add(AtlasDetailItem.Empire(it)) }

    statesAndUts.filter {
      it.name.lowercase().contains(q) ||
        it.capital.lowercase().contains(q) ||
        it.famousFor.lowercase().contains(q) ||
        it.majorRivers.lowercase().contains(q)
    }.forEach { results.add(AtlasDetailItem.State(it)) }

    rivers.filter {
      it.name.lowercase().contains(q) ||
        it.origin.lowercase().contains(q) ||
        it.statesCovered.lowercase().contains(q)
    }.forEach { results.add(AtlasDetailItem.River(it)) }

    landforms.filter {
      it.name.lowercase().contains(q) ||
        it.type.lowercase().contains(q) ||
        it.location.lowercase().contains(q)
    }.forEach { results.add(AtlasDetailItem.Landform(it)) }

    monuments.filter {
      it.name.lowercase().contains(q) ||
        it.state.lowercase().contains(q) ||
        it.architecturalStyle.lowercase().contains(q)
    }.forEach { results.add(AtlasDetailItem.Monument(it)) }

    return results
  }

  fun buildQuizQuestions(topic: QuizTopic, difficulty: QuizDifficulty): List<QuizQuestion> {
    val filtered = QuizAndFactsDataset.questions.filter { q ->
      (topic == QuizTopic.ALL || q.topic == topic) &&
        (difficulty == QuizDifficulty.ALL || q.difficulty == difficulty)
    }
    val pool = if (filtered.size >= 4) filtered else QuizAndFactsDataset.questions.filter { q ->
      topic == QuizTopic.ALL || q.topicMatchesFallback(topic)
    }
    return pool.shuffled().take(minOf(10, pool.size))
  }

  private fun QuizQuestion.topicMatchesFallback(requested: QuizTopic): Boolean {
    return topic == requested || requested == QuizTopic.ALL
  }
}
