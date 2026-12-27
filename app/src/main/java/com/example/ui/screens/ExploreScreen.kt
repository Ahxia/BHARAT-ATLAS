package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material.icons.outlined.Water
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AtlasDetailItem
import com.example.data.model.DidYouKnowFact
import com.example.data.model.GeographyCategory
import com.example.data.model.HistoryEra
import com.example.data.model.HistoryEvent
import com.example.data.model.MonumentFeature
import com.example.data.model.RiverFeature
import com.example.ui.components.AtlasCard
import com.example.ui.components.AtlasImage
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.itemTypeBadgeLabel

@Composable
fun ExploreScreen(
  isDarkTheme: Boolean,
  searchQuery: String,
  searchResults: List<AtlasDetailItem>,
  currentFact: DidYouKnowFact,
  featuredEvents: List<HistoryEvent>,
  featuredRivers: List<RiverFeature>,
  featuredMonuments: List<MonumentFeature>,
  bookmarkedIds: Set<String>,
  exploredCount: Int,
  totalCatalogCount: Int,
  onToggleTheme: () -> Unit,
  onSearchChange: (String) -> Unit,
  onNextFact: () -> Unit,
  onOpenDetail: (AtlasDetailItem) -> Unit,
  onToggleBookmark: (AtlasDetailItem) -> Unit,
  onNavigateToTimeline: (HistoryEra) -> Unit,
  onNavigateToAtlas: (GeographyCategory) -> Unit,
  onNavigateToQuiz: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .widthIn(max = 720.dp),
    contentPadding = PaddingValues(bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    // Editorial Top Header
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(top = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = stringResource(R.string.app_tagline).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = CircleShape,
        ) {
          IconButton(
            onClick = onToggleTheme,
            modifier = Modifier.testTag("theme_toggle_button"),
          ) {
            Icon(
              imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
              contentDescription = stringResource(R.string.cd_theme_toggle),
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }
    }

    // Global Search Field
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        singleLine = true,
        placeholder = {
          Text(
            "Search dynasties, states, rivers, UNESCO...",
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        leadingIcon = {
          Icon(
            Icons.Filled.Search,
            contentDescription = stringResource(R.string.cd_search),
            tint = MaterialTheme.colorScheme.primary,
          )
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchChange("") }) {
              Icon(
                Icons.Filled.Close,
                contentDescription = stringResource(R.string.cd_clear_search),
              )
            }
          }
        },
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .testTag("explore_search_input"),
      )
    }

    // Live Search Results Mode
    if (searchQuery.isNotBlank()) {
      item {
        Text(
          text = "${searchResults.size} matching entries",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }
      if (searchResults.isEmpty()) {
        item {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp),
          ) {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
              Spacer(modifier = Modifier.height(8.dp))
              Text("No entries found for \"$searchQuery\"", style = MaterialTheme.typography.titleSmall)
              Text(
                "Try searching for Ganga, Maurya, Kerala, Hampi, or Himalayas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(searchResults.take(25), key = { "${it.itemType}_${it.itemId}" }) { item ->
          AtlasCard(
            onClick = { onOpenDetail(item) },
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                CategoryBadge(label = itemTypeBadgeLabel(item.itemType))
                Spacer(modifier = Modifier.height(6.dp))
                Text(item.displayTitle, style = MaterialTheme.typography.titleMedium)
                Text(
                  item.displaySubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              BookmarkIconButton(
                isSaved = bookmarkedIds.contains(item.itemId),
                onToggle = { onToggleBookmark(item) },
              )
            }
          }
        }
      }
      return@LazyColumn
    }

    // Editorial Hero Banner
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .clip(RoundedCornerShape(24.dp))
          .clickable { onNavigateToTimeline(HistoryEra.ALL) },
      ) {
        AtlasImage(
          resId = R.drawable.img_hero_bharat,
          contentDescription = stringResource(R.string.cd_hero_banner),
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f),
        )
        Box(
          modifier = Modifier
            .matchParentSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0xCC1E120A)),
                startY = 60f,
              )
            ),
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(18.dp),
        ) {
          CategoryBadge(
            label = "5,000+ Years • 36 Regions",
            containerColor = Color(0xE6B84A14),
            contentColor = Color.White,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Journey Through\nIndia's Living Atlas",
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Explored $exploredCount of $totalCatalogCount archive entries",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFFFE5CC),
          )
        }
      }
    }

    // Quick Stat Strip
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        StatBox("28 + 8", "States & UTs", MaterialTheme.colorScheme.secondary, Modifier.weight(1f)) {
          onNavigateToAtlas(GeographyCategory.STATES)
        }
        StatBox("10", "Major Rivers", MaterialTheme.colorScheme.secondary, Modifier.weight(1f)) {
          onNavigateToAtlas(GeographyCategory.RIVERS)
        }
        StatBox("10", "Great Empires", MaterialTheme.colorScheme.primary, Modifier.weight(1f)) {
          onNavigateToTimeline(HistoryEra.ANCIENT)
        }
      }
    }

    // Quick Action Hubs (2 Illustrated Cards side by side)
    item {
      Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        SectionHeader(
          title = "Explore by Discipline",
          subtitle = "Chronicles, physical cartography & heritage",
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          IllustratedHubCard(
            resId = R.drawable.img_history_era,
            title = "Chronicles",
            subtitle = "Indus to 2023",
            onClick = { onNavigateToTimeline(HistoryEra.ALL) },
            modifier = Modifier.weight(1f),
          )
          IllustratedHubCard(
            resId = R.drawable.img_geography_india,
            title = "Physical Map",
            subtitle = "Peaks & Rivers",
            onClick = { onNavigateToAtlas(GeographyCategory.RIVERS) },
            modifier = Modifier.weight(1f),
          )
        }
        Spacer(modifier = Modifier.height(12.dp))
        // Stepwell Monuments Wide Banner Card
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onNavigateToAtlas(GeographyCategory.MONUMENTS) }
            .testTag("explore_monuments_card"),
        ) {
          AtlasImage(
            resId = R.drawable.img_monument_heritage,
            contentDescription = "Indian heritage stepwell",
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .matchParentSize()
              .background(
                Brush.horizontalGradient(
                  colors = listOf(Color(0xD9231811), Color(0x55231811))
                )
              ),
          )
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("ARCHITECTURAL WONDERS", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFD8A8))
              Text("UNESCO Monuments", style = MaterialTheme.typography.headlineMedium, color = Color.White)
              Text("12 iconic sites across eras", style = MaterialTheme.typography.bodySmall, color = Color(0xFFF3E6D8))
            }
            Surface(color = Color(0x33FFFFFF), shape = CircleShape) {
              Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.padding(10.dp).size(20.dp),
              )
            }
          }
        }
      }
    }

    // Did You Know? Shuffle Card
    item {
      Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f)),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "DID YOU KNOW • ${currentFact.category}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onTertiaryContainer,
              )
            }
            IconButton(
              onClick = onNextFact,
              modifier = Modifier.testTag("shuffle_fact_button"),
            ) {
              Icon(
                Icons.Outlined.Refresh,
                contentDescription = stringResource(R.string.cd_fact_shuffle),
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(20.dp),
              )
            }
          }
          AnimatedContent(
            targetState = currentFact,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "factAnim",
          ) { fact ->
            Column {
              Text(
                text = fact.fact,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = fact.detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
              )
            }
          }
        }
      }
    }

    // Topic Shortcut Chips
    item {
      Column {
        Text(
          text = "Jump to Topic",
          style = MaterialTheme.typography.headlineMedium,
          modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
          contentPadding = PaddingValues(horizontal = 20.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          item {
            QuickTopicPill("Ancient Eras", Icons.Outlined.HistoryEdu) { onNavigateToTimeline(HistoryEra.ANCIENT) }
          }
          item {
            QuickTopicPill("Freedom Struggle", Icons.Outlined.Public) { onNavigateToTimeline(HistoryEra.MODERN) }
          }
          item {
            QuickTopicPill("Sacred Rivers", Icons.Outlined.Water) { onNavigateToAtlas(GeographyCategory.RIVERS) }
          }
          item {
            QuickTopicPill("Himalayas & Ghats", Icons.Outlined.Terrain) { onNavigateToAtlas(GeographyCategory.LANDFORMS) }
          }
          item {
            QuickTopicPill("Heritage Sites", Icons.Outlined.AccountBalance) { onNavigateToAtlas(GeographyCategory.MONUMENTS) }
          }
          item {
            QuickTopicPill("Take a Quiz", Icons.Outlined.Quiz, onNavigateToQuiz)
          }
        }
      }
    }

    // Featured Historical Milestones Horizontal Deck
    item {
      Column {
        SectionHeader(
          title = "Defining Moments",
          subtitle = "Turning points that shaped India",
          actionLabel = "Full Timeline",
          onAction = { onNavigateToTimeline(HistoryEra.ALL) },
          modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
          contentPadding = PaddingValues(horizontal = 20.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(featuredEvents, key = { it.id }) { event ->
            val detail = AtlasDetailItem.Event(event)
            AtlasCard(
              onClick = { onOpenDetail(detail) },
              modifier = Modifier.width(248.dp),
            ) {
              Column {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  CategoryBadge(label = event.yearLabel)
                  BookmarkIconButton(
                    isSaved = bookmarkedIds.contains(event.id),
                    onToggle = { onToggleBookmark(detail) },
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = event.title,
                  style = MaterialTheme.typography.titleMedium,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = event.subtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }

    // Featured Great Rivers Deck
    item {
      Column {
        SectionHeader(
          title = "Lifeline Rivers",
          subtitle = "Himalayan & Peninsular systems",
          actionLabel = "Open Atlas",
          onAction = { onNavigateToAtlas(GeographyCategory.RIVERS) },
          modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
          contentPadding = PaddingValues(horizontal = 20.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(featuredRivers, key = { it.id }) { river ->
            val detail = AtlasDetailItem.River(river)
            AtlasCard(
              onClick = { onOpenDetail(detail) },
              modifier = Modifier.width(220.dp),
            ) {
              Column {
                CategoryBadge(
                  label = "${river.lengthKm} km",
                  containerColor = MaterialTheme.colorScheme.secondaryContainer,
                  contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(river.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  "${river.system} • ${river.emptiesInto}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }

    // Featured Monuments
    item {
      Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        SectionHeader(
          title = "Curated Monuments",
          subtitle = "Enduring stone, brick & marble",
          actionLabel = "See All",
          onAction = { onNavigateToAtlas(GeographyCategory.MONUMENTS) },
        )
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          featuredMonuments.forEach { m ->
            val detail = AtlasDetailItem.Monument(m)
            AtlasCard(
              onClick = { onOpenDetail(detail) },
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryBadge(
                      label = m.state,
                      containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                      contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    if (m.isUnesco) {
                      CategoryBadge(label = "UNESCO")
                    }
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(m.name, style = MaterialTheme.typography.titleMedium)
                  Text(
                    "${m.architecturalStyle} • ${m.builtEra}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                BookmarkIconButton(
                  isSaved = bookmarkedIds.contains(m.id),
                  onToggle = { onToggleBookmark(detail) },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StatBox(
  value: String,
  label: String,
  accent: Color,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier
      .heightIn(min = 66.dp)
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = accent,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun IllustratedHubCard(
  @DrawableRes resId: Int,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .aspectRatio(4f / 3f)
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onClick),
  ) {
    AtlasImage(
      resId = resId,
      contentDescription = title,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier = Modifier
        .matchParentSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color(0xCC1E120A)),
            startY = 40f,
          )
        ),
    )
    Column(
      modifier = Modifier
        .align(Alignment.BottomStart)
        .padding(14.dp),
    ) {
      Text(title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
      Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFE5CC))
    }
  }
}

@Composable
private fun QuickTopicPill(
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(8.dp))
      Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
    }
  }
}
