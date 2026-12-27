package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.data.model.AtlasDetailItem
import com.example.data.model.Dynasty
import com.example.data.model.HistoryEra
import com.example.data.model.HistoryEvent
import com.example.ui.components.AtlasCard
import com.example.ui.components.AtlasImage
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.eraColor
import com.example.ui.components.eventArtResId

@Composable
fun TimelineScreen(
  selectedEra: HistoryEra,
  selectedCategory: String,
  allEvents: List<HistoryEvent>,
  allDynasties: List<Dynasty>,
  bookmarkedIds: Set<String>,
  audioState: AudioPlaybackState,
  onSelectEra: (HistoryEra) -> Unit,
  onSelectCategory: (String) -> Unit,
  onToggleAmbientMusic: () -> Unit,
  onToggleEventNarration: (HistoryEvent) -> Unit,
  onOpenDetail: (AtlasDetailItem) -> Unit,
  onToggleBookmark: (AtlasDetailItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val categories = remember { listOf("All", "Empire", "Battle", "Movement", "Culture", "Turning Point", "Science") }
  val filteredEvents = remember(selectedEra, selectedCategory, allEvents) {
    allEvents.filter { ev ->
      (selectedEra == HistoryEra.ALL || ev.era == selectedEra) &&
        (selectedCategory == "All" || ev.category.equals(selectedCategory, ignoreCase = true))
    }
  }
  val filteredDynasties = remember(selectedEra, allDynasties) {
    allDynasties.filter { d ->
      selectedEra == HistoryEra.ALL || d.era == selectedEra
    }
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .widthIn(max = 720.dp),
    contentPadding = PaddingValues(bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Header + Ambient Raag Music Toggle
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(top = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "3300 BCE — 2023 CE • ${allEvents.size} EVENTS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Historical Timeline",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Tap any event for narrator voice, maps & full story.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
          color = if (audioState.isMusicPlaying) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(
            1.dp,
            if (audioState.isMusicPlaying) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
          ),
          modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onToggleAmbientMusic)
            .testTag("timeline_music_toggle"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = if (audioState.isMusicPlaying) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
              contentDescription = "Toggle ambient background music",
              tint = if (audioState.isMusicPlaying) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (audioState.isMusicPlaying) "Raag" else "Music",
              style = MaterialTheme.typography.labelLarge,
              color = if (audioState.isMusicPlaying) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }

    // Active audio indicator banner if narrating or playing music
    if (audioState.isMusicPlaying || audioState.isNarrating) {
      item {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              Icons.Filled.GraphicEq,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = if (audioState.isNarrating && audioState.currentNarratorName != null) {
                "${audioState.currentNarratorName} is speaking with ambient Raag..."
              } else {
                "Ambient Raag Bhupali playing softly in the background"
              },
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    // Interactive Horizontal Era Scrubber Cards
    item {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(HistoryEra.entries) { era ->
          val isSelected = selectedEra == era
          val count = allEvents.count { era == HistoryEra.ALL || it.era == era }
          val color = eraColor(era)
          Surface(
            color = if (isSelected) color.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
              width = if (isSelected) 2.dp else 1.dp,
              color = if (isSelected) color else MaterialTheme.colorScheme.outlineVariant,
            ),
            modifier = Modifier
              .width(142.dp)
              .clip(RoundedCornerShape(16.dp))
              .clickable { onSelectEra(era) }
              .testTag("era_chip_${era.name.lowercase()}"),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier = Modifier
                    .size(10.dp)
                    .background(color, CircleShape),
                )
                Text(
                  text = "$count events",
                  style = MaterialTheme.typography.labelSmall,
                  color = color,
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = era.label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isSelected) color else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
              )
              Text(
                text = era.span,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }

    // Category Filter Chips
    item {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(categories) { cat ->
          FilterChip(
            selected = selectedCategory == cat,
            onClick = { onSelectCategory(cat) },
            label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
          )
        }
      }
    }

    // Dynasties Horizontal Showcase
    if (filteredDynasties.isNotEmpty()) {
      item {
        Column(modifier = Modifier.padding(top = 4.dp)) {
          SectionHeader(
            title = "Great Dynasties & Empires",
            subtitle = "${filteredDynasties.size} ruling lineages",
            modifier = Modifier.padding(horizontal = 20.dp),
          )
          Spacer(modifier = Modifier.height(10.dp))
          LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(filteredDynasties, key = { it.id }) { dynasty ->
              val detail = AtlasDetailItem.Empire(dynasty)
              AtlasCard(
                onClick = { onOpenDetail(detail) },
                modifier = Modifier.width(236.dp),
              ) {
                Column {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    CategoryBadge(
                      label = dynasty.period,
                      containerColor = eraColor(dynasty.era).copy(alpha = 0.14f),
                      contentColor = eraColor(dynasty.era),
                    )
                    BookmarkIconButton(
                      isSaved = bookmarkedIds.contains(dynasty.id),
                      onToggle = { onToggleBookmark(detail) },
                    )
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(dynasty.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(
                    "Capital: ${dynasty.capital}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    dynasty.legacy,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }
    }

    item {
      SectionHeader(
        title = "Chronological Story Spine",
        subtitle = "${filteredEvents.size} interactive stories with voice & map",
        modifier = Modifier
          .padding(horizontal = 20.dp)
          .padding(top = 8.dp),
      )
    }

    if (filteredEvents.isEmpty()) {
      item {
        Text(
          text = "No events match this era and category filter. Try switching to \"All\".",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        )
      }
    }

    // Vertical Spine Events with Thumbnail, Narrator Voice Trigger & Map Cue
    items(filteredEvents, key = { it.id }) { event ->
      val detail = AtlasDetailItem.Event(event)
      val dotColor = eraColor(event.era)
      val isThisSpeaking = audioState.isNarrating && audioState.narratingEventId == event.id
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(IntrinsicSize.Min)
          .padding(horizontal = 20.dp),
      ) {
        // Spine column
        Column(
          modifier = Modifier
            .width(24.dp)
            .fillMaxHeight(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(
            modifier = Modifier
              .width(2.dp)
              .height(18.dp)
              .background(MaterialTheme.colorScheme.outlineVariant),
          )
          Box(
            modifier = Modifier
              .size(if (isThisSpeaking) 16.dp else 13.dp)
              .background(dotColor, CircleShape),
          )
          Box(
            modifier = Modifier
              .width(2.dp)
              .weight(1f)
              .background(MaterialTheme.colorScheme.outlineVariant),
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        AtlasCard(
          onClick = { onOpenDetail(detail) },
          contentPadding = PaddingValues(0.dp),
          modifier = Modifier
            .weight(1f)
            .padding(bottom = 14.dp)
            .testTag("timeline_event_${event.id}"),
        ) {
          Column {
            // Compact Illustrated Strip
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(86.dp),
            ) {
              AtlasImage(
                resId = eventArtResId(event.artType),
                contentDescription = event.title,
                modifier = Modifier.fillMaxSize(),
              )
              Box(
                modifier = Modifier
                  .matchParentSize()
                  .background(Color(0x661C120B)),
              )
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  CategoryBadge(
                    label = event.yearLabel,
                    containerColor = dotColor,
                    contentColor = Color.White,
                  )
                  CategoryBadge(
                    label = event.category,
                    containerColor = Color(0xCCFFFFFF),
                    contentColor = Color(0xFF231811),
                  )
                }
                Surface(
                  color = Color(0x88140C07),
                  shape = CircleShape,
                ) {
                  BookmarkIconButton(
                    isSaved = bookmarkedIds.contains(event.id),
                    onToggle = { onToggleBookmark(detail) },
                    tint = Color(0xFFFFC98B),
                  )
                }
              }
            }

            Column(modifier = Modifier.padding(14.dp)) {
              Text(event.title, style = MaterialTheme.typography.titleMedium)
              Spacer(modifier = Modifier.height(3.dp))
              Text(
                event.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(10.dp))

              // Narrator & Quick Actions Row
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    Icons.Outlined.RecordVoiceOver,
                    contentDescription = null,
                    tint = dotColor,
                    modifier = Modifier.size(15.dp),
                  )
                  Spacer(modifier = Modifier.width(5.dp))
                  Text(
                    text = event.narratorName,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = dotColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                  color = if (isThisSpeaking) dotColor else dotColor.copy(alpha = 0.14f),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onToggleEventNarration(event) }
                    .testTag("timeline_play_${event.id}"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = if (isThisSpeaking) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                      contentDescription = "Listen to narrator",
                      tint = if (isThisSpeaking) Color.White else dotColor,
                      modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                      text = if (isThisSpeaking) "Stop" else "Listen",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = if (isThisSpeaking) Color.White else dotColor,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(6.dp))
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                  Icon(
                    Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp),
                  )
                  Spacer(modifier = Modifier.width(3.dp))
                  Text(
                    event.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    Icons.Outlined.Map,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(13.dp),
                  )
                  Spacer(modifier = Modifier.width(3.dp))
                  Text(
                    "${event.relatedSites.size.coerceAtLeast(1)} pins",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
