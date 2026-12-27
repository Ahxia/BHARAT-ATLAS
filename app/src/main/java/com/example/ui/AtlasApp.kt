package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.model.AtlasDetailItem
import com.example.ui.components.DetailBottomSheet
import com.example.ui.components.HistoryStoryOverlay
import com.example.ui.components.StateComparatorSheet
import com.example.ui.screens.AtlasScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.TimelineScreen
import com.example.ui.theme.BharatAtlasTheme

private enum class AtlasTab(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  EXPLORE("explore", R.string.nav_explore, Icons.Filled.Explore, Icons.Outlined.Explore),
  TIMELINE("timeline", R.string.nav_timeline, Icons.Filled.HistoryEdu, Icons.Outlined.HistoryEdu),
  ATLAS("atlas", R.string.nav_atlas, Icons.Filled.Map, Icons.Outlined.Map),
  QUIZ("quiz", R.string.nav_quiz, Icons.Filled.Quiz, Icons.Outlined.Quiz),
  SAVED("saved", R.string.nav_saved, Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
}

@Composable
fun AtlasApp(viewModel: AtlasViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
  val bookmarkedIds by viewModel.bookmarkedIds.collectAsStateWithLifecycle()
  val quizAttempts by viewModel.quizAttempts.collectAsStateWithLifecycle()
  val studyNotes by viewModel.studyNotes.collectAsStateWithLifecycle()
  val exploredItems by viewModel.exploredItems.collectAsStateWithLifecycle()
  val audioState by viewModel.audioState.collectAsStateWithLifecycle()

  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: AtlasTab.EXPLORE.route

  val navigateToTab: (AtlasTab) -> Unit = remember(navController) {
    { tab ->
      navController.navigate(tab.route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
      }
    }
  }

  BharatAtlasTheme(darkTheme = uiState.isDarkTheme) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useRail = maxWidth >= 640.dp

      Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          if (!useRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 2.dp,
            ) {
              AtlasTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                val label = stringResource(tab.labelRes)
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateToTab(tab) },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = label,
                    )
                  },
                  label = { Text(label, maxLines = 1) },
                  modifier = Modifier.testTag("nav_${tab.route}"),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          if (useRail) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surface,
              modifier = Modifier
                .fillMaxHeight()
                .windowInsetsPadding(WindowInsets(0)),
            ) {
              AtlasTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                val label = stringResource(tab.labelRes)
                NavigationRailItem(
                  selected = selected,
                  onClick = { navigateToTab(tab) },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = label,
                    )
                  },
                  label = { Text(label, maxLines = 1) },
                  modifier = Modifier.testTag("rail_${tab.route}"),
                )
              }
            }
          }

          Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
          ) {
            NavHost(
              navController = navController,
              startDestination = AtlasTab.EXPLORE.route,
              modifier = Modifier.fillMaxSize(),
            ) {
              composable(AtlasTab.EXPLORE.route) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                  ExploreScreen(
                    isDarkTheme = uiState.isDarkTheme,
                    searchQuery = uiState.searchQuery,
                    searchResults = uiState.searchResults,
                    currentFact = viewModel.repository.facts[uiState.factIndex],
                    featuredEvents = remember { viewModel.repository.historyEvents.take(6) },
                    featuredRivers = remember { viewModel.repository.rivers.take(5) },
                    featuredMonuments = remember { viewModel.repository.monuments.take(4) },
                    bookmarkedIds = bookmarkedIds,
                    exploredCount = exploredItems.size,
                    totalCatalogCount = viewModel.repository.totalCatalogCount,
                    onToggleTheme = viewModel::toggleTheme,
                    onSearchChange = viewModel::updateSearch,
                    onNextFact = viewModel::nextFact,
                    onOpenDetail = viewModel::openDetail,
                    onToggleBookmark = viewModel::toggleBookmark,
                    onNavigateToTimeline = { era ->
                      viewModel.selectEra(era)
                      navigateToTab(AtlasTab.TIMELINE)
                    },
                    onNavigateToAtlas = { cat ->
                      viewModel.selectGeoCategory(cat)
                      navigateToTab(AtlasTab.ATLAS)
                    },
                    onNavigateToQuiz = { navigateToTab(AtlasTab.QUIZ) },
                  )
                }
              }

              composable(AtlasTab.TIMELINE.route) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                  TimelineScreen(
                    selectedEra = uiState.selectedEra,
                    selectedCategory = uiState.selectedHistoryCategory,
                    allEvents = viewModel.repository.historyEvents,
                    allDynasties = viewModel.repository.dynasties,
                    bookmarkedIds = bookmarkedIds,
                    audioState = audioState,
                    onSelectEra = viewModel::selectEra,
                    onSelectCategory = viewModel::selectHistoryCategory,
                    onToggleAmbientMusic = viewModel::toggleAmbientMusic,
                    onToggleEventNarration = viewModel::toggleEventNarration,
                    onOpenDetail = viewModel::openDetail,
                    onToggleBookmark = viewModel::toggleBookmark,
                  )
                }
              }

              composable(AtlasTab.ATLAS.route) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                  AtlasScreen(
                    isDarkTheme = uiState.isDarkTheme,
                    selectedCategory = uiState.selectedGeoCategory,
                    activeMapLayer = uiState.activeMapLayer,
                    selectedRegion = uiState.selectedRegion,
                    showOnlyUts = uiState.showOnlyUts,
                    selectedRiverSystem = uiState.selectedRiverSystem,
                    selectedMapFeature = uiState.selectedMapFeature,
                    states = viewModel.repository.statesAndUts,
                    rivers = viewModel.repository.rivers,
                    landforms = viewModel.repository.landforms,
                    monuments = viewModel.repository.monuments,
                    bookmarkedIds = bookmarkedIds,
                    onSelectCategory = viewModel::selectGeoCategory,
                    onSelectMapLayer = viewModel::setMapLayer,
                    onSelectRegion = viewModel::selectRegion,
                    onSelectStateFilter = viewModel::selectStateFilter,
                    onSelectRiverSystem = viewModel::selectRiverSystem,
                    onMapFeatureSelected = viewModel::selectMapFeature,
                    onOpenDetail = viewModel::openDetail,
                    onToggleBookmark = viewModel::toggleBookmark,
                    onOpenComparator = { viewModel.openComparator() },
                  )
                }
              }

              composable(AtlasTab.QUIZ.route) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                  QuizScreen(
                    session = uiState.quizSession,
                    attempts = quizAttempts,
                    onSelectTopic = viewModel::selectQuizTopic,
                    onSelectDifficulty = viewModel::selectQuizDifficulty,
                    onStartQuiz = viewModel::startQuiz,
                    onAnswer = viewModel::answerQuizQuestion,
                    onNext = viewModel::advanceQuizQuestion,
                    onExit = viewModel::exitQuiz,
                    onClearHistory = viewModel::clearQuizHistory,
                  )
                }
              }

              composable(AtlasTab.SAVED.route) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                  SavedScreen(
                    bookmarks = bookmarks,
                    notes = studyNotes,
                    savedFilter = uiState.savedFilter,
                    exploredCount = exploredItems.size,
                    totalCatalogCount = viewModel.repository.totalCatalogCount,
                    onFilterChange = viewModel::setSavedFilter,
                    onOpenBookmark = { bm -> viewModel.openDetailById(bm.itemId, bm.itemType) },
                    onRemoveBookmark = viewModel::removeBookmark,
                    onSaveNote = viewModel::saveNote,
                    onDeleteNote = viewModel::deleteNote,
                  )
                }
              }
            }
          }
        }
      }

      // Immersive Story View for Historical Events, Detail Sheet for other entries
      val detail = uiState.detailItem
      if (detail is AtlasDetailItem.Event) {
        val events = viewModel.repository.historyEvents
        val idx = events.indexOfFirst { it.id == detail.event.id }.coerceAtLeast(0)
        HistoryStoryOverlay(
          event = detail.event,
          eventIndex = idx,
          totalEvents = events.size,
          isDarkTheme = uiState.isDarkTheme,
          isSaved = bookmarkedIds.contains(detail.itemId),
          audioState = audioState,
          onToggleBookmark = { viewModel.toggleBookmark(detail) },
          onToggleNarration = { viewModel.toggleEventNarration(detail.event) },
          onToggleMusic = viewModel::toggleAmbientMusic,
          onVolumeChange = viewModel::setMusicVolume,
          onPrevEvent = { viewModel.openAdjacentHistoryEvent(detail.event.id, -1) },
          onNextEvent = { viewModel.openAdjacentHistoryEvent(detail.event.id, +1) },
          onDismiss = viewModel::closeDetail,
        )
      } else if (detail != null) {
        DetailBottomSheet(
          item = detail,
          isSaved = bookmarkedIds.contains(detail.itemId),
          onToggleBookmark = { viewModel.toggleBookmark(detail) },
          onCompareState = { st ->
            viewModel.closeDetail()
            viewModel.openComparator(initialA = st)
          },
          onDismiss = viewModel::closeDetail,
        )
      }

      // Side-by-side State Comparator Sheet
      if (uiState.showComparatorSheet && uiState.compareStateA != null && uiState.compareStateB != null) {
        StateComparatorSheet(
          allStates = viewModel.repository.statesAndUts,
          stateA = uiState.compareStateA!!,
          stateB = uiState.compareStateB!!,
          onSelectA = viewModel::setCompareStateA,
          onSelectB = viewModel::setCompareStateB,
          onDismiss = viewModel::closeComparator,
        )
      }
    }
  }
}
