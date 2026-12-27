package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.model.EventArtType
import com.example.data.model.HistoryEvent

fun eventArtResId(artType: EventArtType): Int = when (artType) {
  EventArtType.HERO_HERITAGE -> R.drawable.img_hero_bharat
  EventArtType.HISTORY_PILLAR -> R.drawable.img_history_era
  EventArtType.PHYSICAL_ATLAS -> R.drawable.img_geography_india
  EventArtType.STEPWELL_MONUMENT -> R.drawable.img_monument_heritage
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryStoryOverlay(
  event: HistoryEvent,
  eventIndex: Int,
  totalEvents: Int,
  isDarkTheme: Boolean,
  isSaved: Boolean,
  audioState: AudioPlaybackState,
  onToggleBookmark: () -> Unit,
  onToggleNarration: () -> Unit,
  onToggleMusic: () -> Unit,
  onVolumeChange: (Float) -> Unit,
  onPrevEvent: () -> Unit,
  onNextEvent: () -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(onBack = onDismiss)

  val accent = eraColor(event.era)
  val isThisSpeaking = audioState.isNarrating && audioState.narratingEventId == event.id
  val scrollState = rememberScrollState()
  LaunchedEffect(event.id) {
    scrollState.scrollTo(0)
  }

  Surface(
    color = MaterialTheme.colorScheme.background,
    modifier = Modifier.fillMaxSize(),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Scrollable Story Canvas
      Column(
        modifier = Modifier
          .weight(1f)
          .verticalScroll(scrollState),
      ) {
        // Hero Illustrated Header Banner
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.42f),
        ) {
          AtlasImage(
            resId = eventArtResId(event.artType),
            contentDescription = event.title,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .matchParentSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color(0x88140C07), Color(0x22140C07), Color(0xE6140C07)),
                )
              ),
          )

          // Top Action Bar over Artwork
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .statusBarsPadding()
              .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            FilledTonalIconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("story_close_button"),
            ) {
              Icon(Icons.Filled.Close, contentDescription = "Close story")
            }
            Surface(
              color = Color(0x991E120A),
              shape = RoundedCornerShape(12.dp),
            ) {
              Text(
                text = "${eventIndex + 1} / $totalEvents • ${event.era.label.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
            Surface(
              color = Color(0x991E120A),
              shape = CircleShape,
            ) {
              BookmarkIconButton(
                isSaved = isSaved,
                onToggle = onToggleBookmark,
                tint = Color(0xFFFFC98B),
                tag = "story_bookmark_button",
              )
            }
          }

          // Bottom Title Overlay on Hero
          Column(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(horizontal = 20.dp, vertical = 16.dp),
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              CategoryBadge(
                label = event.yearLabel,
                containerColor = accent,
                contentColor = Color.White,
              )
              CategoryBadge(
                label = event.category,
                containerColor = Color(0xCCFFFFFF),
                contentColor = Color(0xFF231811),
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = event.title,
              style = MaterialTheme.typography.displayMedium,
              color = Color.White,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = Color(0xFFFFD8A8),
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = event.location,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFF6E7D6),
              )
            }
          }
        }

        Column(
          modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
          verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
          // 1. Character Narrator & Ambient Raag Music Studio Card
          NarratorStoryCard(
            event = event,
            accent = accent,
            isSpeaking = isThisSpeaking,
            audioState = audioState,
            onToggleNarration = onToggleNarration,
            onToggleMusic = onToggleMusic,
            onVolumeChange = onVolumeChange,
          )

          // 2. Subtitle & Overview
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = event.subtitle,
              style = MaterialTheme.typography.titleMedium,
              color = accent,
            )
            Text(
              text = event.summary,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }

          // 3. Historical Quote / Edict Callout
          if (event.quote.isNotBlank()) {
            Surface(
              color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.30f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(modifier = Modifier.padding(16.dp)) {
                Icon(
                  Icons.Outlined.FormatQuote,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.size(28.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = "\"${event.quote}\"",
                    style = MaterialTheme.typography.headlineMedium.copy(
                      fontStyle = FontStyle.Italic,
                    ),
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                  )
                  if (event.quoteSource.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                      text = "— ${event.quoteSource}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                    )
                  }
                }
              }
            }
          }

          // 4. Related Geographical Map
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeader(
              title = "Geographical Context",
              subtitle = "Explore locations, routes & historic corridors",
            )
            EventGeoMap(event = event, isDarkTheme = isDarkTheme)
          }

          // 5. Historical Dossier (Causes, Aftermath, Impact, Culture & Economy)
          if (event.causes.isNotBlank() || event.aftermath.isNotBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              SectionHeader(
                title = "Causes & Turning Points",
                subtitle = "What ignited this moment & how it reshaped India",
              )
              if (event.causes.isNotBlank()) {
                DossierCard(title = "Root Causes", body = event.causes, accent = accent)
              }
              if (event.aftermath.isNotBlank()) {
                DossierCard(title = "Aftermath & Consequences", body = event.aftermath, accent = MaterialTheme.colorScheme.secondary)
              }
            }
          }

          DossierCard(title = "Enduring Historical Impact", body = event.impact, accent = accent)

          if (event.economyAndCulture.isNotBlank()) {
            DossierCard(
              title = "Economy, Science & Culture",
              body = event.economyAndCulture,
              accent = MaterialTheme.colorScheme.tertiary,
            )
          }

          // 6. Key Figures
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "KEY FIGURES",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              event.keyFigures.forEach { figure ->
                Surface(
                  color = MaterialTheme.colorScheme.surfaceVariant,
                  shape = RoundedCornerShape(10.dp),
                ) {
                  Text(
                    text = figure,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                  )
                }
              }
            }
          }

          // 7. Primary Historical Sources
          if (event.primarySources.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  Icons.Outlined.MenuBook,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "PRIMARY SOURCES & RECORDS",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              event.primarySources.forEach { source ->
                Surface(
                  color = MaterialTheme.colorScheme.surface,
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text = "• $source",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }

      // Bottom Chronological Stepper Bar
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedButton(
            onClick = onPrevEvent,
            enabled = eventIndex > 0,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("story_prev_button"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Earlier")
          }
          Text(
            text = event.yearLabel,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = accent,
          )
          Button(
            onClick = onNextEvent,
            enabled = eventIndex < totalEvents - 1,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("story_next_button"),
          ) {
            Text("Next Era")
            Spacer(modifier = Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun NarratorStoryCard(
  event: HistoryEvent,
  accent: Color,
  isSpeaking: Boolean,
  audioState: AudioPlaybackState,
  onToggleNarration: () -> Unit,
  onToggleMusic: () -> Unit,
  onVolumeChange: (Float) -> Unit,
) {
  val initials = event.narratorName
    .split(" ")
    .filter { it.isNotBlank() && it.first().isLetter() }
    .take(2)
    .joinToString("") { it.first().uppercase() }
    .ifEmpty { "H" }

  val infinite = rememberInfiniteTransition(label = "speakerPulse")
  val ringScale by infinite.animateFloat(
    initialValue = 1.0f,
    targetValue = 1.18f,
    animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
    label = "ringScale",
  )

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(
      width = if (isSpeaking) 2.dp else 1.dp,
      color = if (isSpeaking) accent else MaterialTheme.colorScheme.outlineVariant,
    ),
    tonalElevation = 2.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Character identity row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.size(58.dp),
        ) {
          if (isSpeaking) {
            Box(
              modifier = Modifier
                .size(56.dp)
                .scale(ringScale)
                .background(accent.copy(alpha = 0.22f), CircleShape),
            )
          }
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(50.dp)
              .background(
                Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.72f))),
                CircleShape,
              )
              .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
          ) {
            Text(
              text = initials,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
            )
          }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = if (isSpeaking) Icons.Filled.GraphicEq else Icons.Outlined.RecordVoiceOver,
              contentDescription = null,
              tint = accent,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (isSpeaking) "SPEAKING NOW" else "VOICE FROM HISTORY",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = accent,
            )
          }
          Text(
            text = event.narratorName,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = event.narratorTitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      // First-person monologue speech card
      Surface(
        color = accent.copy(alpha = 0.08f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "“${event.narratorScript}”",
          style = MaterialTheme.typography.bodyMedium.copy(
            fontStyle = FontStyle.Italic,
            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight,
          ),
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(14.dp),
        )
      }

      // Controls: Listen button + Ambient Raag Music toggle
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Button(
          onClick = onToggleNarration,
          colors = ButtonDefaults.buttonColors(containerColor = accent),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("story_narrate_button"),
        ) {
          Icon(
            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.Filled.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isSpeaking) "Stop Voice" else "Hear Story",
            maxLines = 1,
          )
        }

        OutlinedButton(
          onClick = onToggleMusic,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .height(48.dp)
            .testTag("story_music_toggle"),
        ) {
          Icon(
            imageVector = if (audioState.isMusicPlaying) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
            contentDescription = null,
            tint = if (audioState.isMusicPlaying) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (audioState.isMusicPlaying) "Raag On" else "Music",
            maxLines = 1,
          )
        }
      }

      // Light music balance slider when playing
      if (audioState.isMusicPlaying) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "MUSIC",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Slider(
            value = audioState.musicVolume,
            onValueChange = onVolumeChange,
            valueRange = 0.05f..1.0f,
            modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "${(audioState.musicVolume * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }

      if (audioState.ttsUnavailable) {
        Text(
          text = "Voice synthesis is unavailable on this device. You can read the character's monologue above with ambient Raag music.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun DossierCard(title: String, body: String, accent: Color) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = accent,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
