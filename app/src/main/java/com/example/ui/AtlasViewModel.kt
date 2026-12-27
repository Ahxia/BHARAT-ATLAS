package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.StoryAudioManager
import com.example.data.local.AtlasDatabase
import com.example.data.local.BookmarkEntity
import com.example.data.local.ExploredItemEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.StudyNoteEntity
import com.example.data.model.AtlasDetailItem
import com.example.data.model.GeographyCategory
import com.example.data.model.HistoryEra
import com.example.data.model.IndiaRegion
import com.example.data.model.QuizDifficulty
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizTopic
import com.example.data.model.StateUt
import com.example.data.repository.AtlasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MapLayer(val label: String) {
  REGIONS("Regions"),
  RIVERS("Rivers"),
  LANDFORMS("Landforms"),
  MONUMENTS("Heritage"),
}

data class QuizSessionState(
  val isActive: Boolean = false,
  val isComplete: Boolean = false,
  val topic: QuizTopic = QuizTopic.ALL,
  val difficulty: QuizDifficulty = QuizDifficulty.ALL,
  val questions: List<QuizQuestion> = emptyList(),
  val currentIndex: Int = 0,
  val selectedOptionIndex: Int? = null,
  val score: Int = 0,
  val currentStreak: Int = 0,
  val bestStreak: Int = 0,
) {
  val currentQuestion: QuizQuestion?
    get() = questions.getOrNull(currentIndex)
}

data class AtlasUiState(
  val isDarkTheme: Boolean = false,
  val searchQuery: String = "",
  val searchResults: List<AtlasDetailItem> = emptyList(),
  val factIndex: Int = 0,
  val selectedEra: HistoryEra = HistoryEra.ALL,
  val selectedHistoryCategory: String = "All",
  val selectedGeoCategory: GeographyCategory = GeographyCategory.STATES,
  val selectedRegion: IndiaRegion? = null,
  val showOnlyUts: Boolean? = null, // null = All, false = States, true = UTs
  val selectedRiverSystem: String = "All",
  val activeMapLayer: MapLayer = MapLayer.REGIONS,
  val selectedMapFeature: AtlasDetailItem? = null,
  val detailItem: AtlasDetailItem? = null,
  val showComparatorSheet: Boolean = false,
  val compareStateA: StateUt? = null,
  val compareStateB: StateUt? = null,
  val savedFilter: String = "ALL",
  val quizSession: QuizSessionState = QuizSessionState(),
)

class AtlasViewModel(application: Application) : AndroidViewModel(application) {
  val repository: AtlasRepository
  private val audioManager = StoryAudioManager(application)
  val audioState: StateFlow<AudioPlaybackState> = audioManager.state

  init {
    val db = AtlasDatabase.getInstance(application)
    repository = AtlasRepository(db.atlasDao())
  }

  private val _uiState = MutableStateFlow(
    AtlasUiState(
      compareStateA = repository.statesAndUts.find { it.id == "st_rj" },
      compareStateB = repository.statesAndUts.find { it.id == "st_kl" },
    )
  )
  val uiState: StateFlow<AtlasUiState> = _uiState.asStateFlow()

  val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val bookmarkedIds: StateFlow<Set<String>> = combine(bookmarks) { arr ->
    arr[0].map { it.itemId }.toSet()
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

  val quizAttempts: StateFlow<List<QuizAttemptEntity>> = repository.quizAttempts
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val studyNotes: StateFlow<List<StudyNoteEntity>> = repository.studyNotes
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val exploredItems: StateFlow<List<ExploredItemEntity>> = repository.exploredItems
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  fun toggleTheme() {
    _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
  }

  fun updateSearch(query: String) {
    val results = repository.searchAll(query)
    _uiState.update { it.copy(searchQuery = query, searchResults = results) }
  }

  fun nextFact() {
    _uiState.update { state ->
      val next = (state.factIndex + 1) % repository.facts.size
      state.copy(factIndex = next)
    }
  }

  fun selectEra(era: HistoryEra) {
    _uiState.update { it.copy(selectedEra = era) }
  }

  fun selectHistoryCategory(category: String) {
    _uiState.update { it.copy(selectedHistoryCategory = category) }
  }

  fun selectGeoCategory(category: GeographyCategory) {
    val mappedLayer = when (category) {
      GeographyCategory.STATES -> MapLayer.REGIONS
      GeographyCategory.RIVERS -> MapLayer.RIVERS
      GeographyCategory.LANDFORMS -> MapLayer.LANDFORMS
      GeographyCategory.MONUMENTS -> MapLayer.MONUMENTS
    }
    _uiState.update {
      it.copy(
        selectedGeoCategory = category,
        activeMapLayer = mappedLayer,
        selectedMapFeature = null,
      )
    }
  }

  fun selectRegion(region: IndiaRegion?) {
    _uiState.update {
      it.copy(
        selectedRegion = if (it.selectedRegion == region) null else region,
        selectedMapFeature = null,
      )
    }
  }

  fun selectStateFilter(onlyUts: Boolean?) {
    _uiState.update { it.copy(showOnlyUts = onlyUts) }
  }

  fun selectRiverSystem(system: String) {
    _uiState.update { it.copy(selectedRiverSystem = system) }
  }

  fun setMapLayer(layer: MapLayer) {
    _uiState.update { it.copy(activeMapLayer = layer, selectedMapFeature = null) }
  }

  fun selectMapFeature(item: AtlasDetailItem?) {
    _uiState.update { it.copy(selectedMapFeature = item) }
  }

  fun openDetail(item: AtlasDetailItem) {
    _uiState.update { it.copy(detailItem = item) }
    viewModelScope.launch {
      repository.markItemExplored(item.itemId, item.itemType)
    }
  }

  fun openDetailById(itemId: String, itemType: String) {
    repository.findDetailItem(itemId, itemType)?.let { openDetail(it) }
  }

  fun closeDetail() {
    audioManager.stopNarration()
    _uiState.update { it.copy(detailItem = null) }
  }

  fun toggleAmbientMusic() {
    audioManager.toggleAmbientMusic()
  }

  fun setMusicVolume(volume: Float) {
    audioManager.setMusicVolume(volume)
  }

  fun toggleEventNarration(event: com.example.data.model.HistoryEvent) {
    audioManager.toggleNarration(
      eventId = event.id,
      narratorName = event.narratorName,
      script = event.narratorScript,
      pitch = event.narratorPitch,
      autoStartMusic = true,
    )
  }

  fun openAdjacentHistoryEvent(currentEventId: String, delta: Int) {
    val list = repository.historyEvents
    val currentIdx = list.indexOfFirst { it.id == currentEventId }
    if (currentIdx == -1) return
    val nextIdx = (currentIdx + delta).coerceIn(0, list.lastIndex)
    if (nextIdx != currentIdx) {
      audioManager.stopNarration()
      openDetail(AtlasDetailItem.Event(list[nextIdx]))
    }
  }

  override fun onCleared() {
    super.onCleared()
    audioManager.release()
  }

  fun toggleBookmark(item: AtlasDetailItem) {
    val currentlySaved = bookmarkedIds.value.contains(item.itemId)
    viewModelScope.launch {
      repository.toggleBookmark(item, currentlySaved)
    }
  }

  fun removeBookmark(itemId: String) {
    viewModelScope.launch {
      repository.removeBookmarkById(itemId)
    }
  }

  fun openComparator(initialA: StateUt? = null) {
    _uiState.update { state ->
      state.copy(
        showComparatorSheet = true,
        compareStateA = initialA ?: state.compareStateA,
      )
    }
  }

  fun closeComparator() {
    _uiState.update { it.copy(showComparatorSheet = false) }
  }

  fun setCompareStateA(stateUt: StateUt) {
    _uiState.update { it.copy(compareStateA = stateUt) }
  }

  fun setCompareStateB(stateUt: StateUt) {
    _uiState.update { it.copy(compareStateB = stateUt) }
  }

  fun setSavedFilter(filter: String) {
    _uiState.update { it.copy(savedFilter = filter) }
  }

  // Study Notes
  fun saveNote(id: Int = 0, title: String, category: String, content: String) {
    if (title.isBlank() || content.isBlank()) return
    viewModelScope.launch {
      repository.saveStudyNote(id, title, category, content)
    }
  }

  fun deleteNote(id: Int) {
    viewModelScope.launch {
      repository.deleteStudyNote(id)
    }
  }

  // Quiz actions
  fun selectQuizTopic(topic: QuizTopic) {
    _uiState.update { it.copy(quizSession = it.quizSession.copy(topic = topic)) }
  }

  fun selectQuizDifficulty(difficulty: QuizDifficulty) {
    _uiState.update { it.copy(quizSession = it.quizSession.copy(difficulty = difficulty)) }
  }

  fun startQuiz() {
    val current = _uiState.value.quizSession
    val questions = repository.buildQuizQuestions(current.topic, current.difficulty)
    _uiState.update {
      it.copy(
        quizSession = QuizSessionState(
          isActive = true,
          isComplete = false,
          topic = current.topic,
          difficulty = current.difficulty,
          questions = questions,
          currentIndex = 0,
          selectedOptionIndex = null,
          score = 0,
          currentStreak = 0,
          bestStreak = 0,
        )
      )
    }
  }

  fun answerQuizQuestion(optionIndex: Int) {
    _uiState.update { state ->
      val session = state.quizSession
      val question = session.currentQuestion ?: return@update state
      if (session.selectedOptionIndex != null) return@update state

      val isCorrect = optionIndex == question.correctIndex
      val newStreak = if (isCorrect) session.currentStreak + 1 else 0
      val newBest = maxOf(session.bestStreak, newStreak)
      state.copy(
        quizSession = session.copy(
          selectedOptionIndex = optionIndex,
          score = if (isCorrect) session.score + 1 else session.score,
          currentStreak = newStreak,
          bestStreak = newBest,
        )
      )
    }
  }

  fun advanceQuizQuestion() {
    val session = _uiState.value.quizSession
    val nextIndex = session.currentIndex + 1
    if (nextIndex >= session.questions.size) {
      _uiState.update {
        it.copy(
          quizSession = session.copy(
            isActive = false,
            isComplete = true,
          )
        )
      }
      viewModelScope.launch {
        repository.saveQuizAttempt(
          topic = session.topic.label,
          score = session.score,
          total = session.questions.size,
          bestStreak = session.bestStreak,
        )
      }
    } else {
      _uiState.update {
        it.copy(
          quizSession = session.copy(
            currentIndex = nextIndex,
            selectedOptionIndex = null,
          )
        )
      }
    }
  }

  fun exitQuiz() {
    _uiState.update { state ->
      state.copy(
        quizSession = QuizSessionState(
          topic = state.quizSession.topic,
          difficulty = state.quizSession.difficulty,
        )
      )
    }
  }

  fun clearQuizHistory() {
    viewModelScope.launch {
      repository.clearQuizHistory()
    }
  }
}
