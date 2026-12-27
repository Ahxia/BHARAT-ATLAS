package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Water
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AtlasDetailItem
import com.example.data.model.GeographyCategory
import com.example.data.model.IndiaRegion
import com.example.data.model.LandformFeature
import com.example.data.model.MonumentFeature
import com.example.data.model.RiverFeature
import com.example.data.model.StateUt
import com.example.ui.MapLayer
import com.example.ui.components.AtlasCard
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.CategoryBadge
import com.example.ui.components.IndiaMapCanvas
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AtlasScreen(
  isDarkTheme: Boolean,
  selectedCategory: GeographyCategory,
  activeMapLayer: MapLayer,
  selectedRegion: IndiaRegion?,
  showOnlyUts: Boolean?,
  selectedRiverSystem: String,
  selectedMapFeature: AtlasDetailItem?,
  states: List<StateUt>,
  rivers: List<RiverFeature>,
  landforms: List<LandformFeature>,
  monuments: List<MonumentFeature>,
  bookmarkedIds: Set<String>,
  onSelectCategory: (GeographyCategory) -> Unit,
  onSelectMapLayer: (MapLayer) -> Unit,
  onSelectRegion: (IndiaRegion?) -> Unit,
  onSelectStateFilter: (Boolean?) -> Unit,
  onSelectRiverSystem: (String) -> Unit,
  onMapFeatureSelected: (AtlasDetailItem) -> Unit,
  onOpenDetail: (AtlasDetailItem) -> Unit,
  onToggleBookmark: (AtlasDetailItem) -> Unit,
  onOpenComparator: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val nf = remember { NumberFormat.getNumberInstance(Locale.US) }
  val filteredStates = remember(states, selectedRegion, showOnlyUts) {
    states.filter { st ->
      (selectedRegion == null || st.region == selectedRegion) &&
        (showOnlyUts == null || st.isUnionTerritory == showOnlyUts)
    }.sortedBy { it.name }
  }
  val filteredRivers = remember(rivers, selectedRiverSystem) {
    rivers.filter { r ->
      selectedRiverSystem == "All" || r.system.equals(selectedRiverSystem, ignoreCase = true)
    }
  }
  val filteredLandforms = remember(landforms, selectedRegion) {
    landforms.filter { selectedRegion == null || it.region == selectedRegion }
  }
  val filteredMonuments = remember(monuments, selectedRegion) {
    monuments.filter { selectedRegion == null || it.region == selectedRegion }
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .widthIn(max = 720.dp),
    contentPadding = PaddingValues(bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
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
            text = "INTERACTIVE CARTOGRAPHY",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = "Atlas of India",
            style = MaterialTheme.typography.displayMedium,
          )
        }
        OutlinedButton(
          onClick = onOpenComparator,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.testTag("open_comparator_button"),
        ) {
          Icon(Icons.Outlined.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Compare")
        }
      }
    }

    // Map Layer Selector Chips
    item {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        item {
          Icon(
            Icons.Outlined.Layers,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
        items(MapLayer.entries) { layer ->
          FilterChip(
            selected = activeMapLayer == layer,
            onClick = { onSelectMapLayer(layer) },
            label = { Text(layer.label) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            modifier = Modifier.testTag("map_layer_${layer.name.lowercase()}"),
          )
        }
      }
    }

    // Interactive India Canvas Map
    item {
      IndiaMapCanvas(
        isDarkTheme = isDarkTheme,
        activeLayer = activeMapLayer,
        selectedRegion = selectedRegion,
        selectedFeature = selectedMapFeature,
        states = states,
        rivers = rivers,
        landforms = landforms,
        monuments = monuments,
        onRegionSelected = { onSelectRegion(it) },
        onFeatureSelected = onMapFeatureSelected,
        modifier = Modifier.padding(horizontal = 20.dp),
      )
    }

    // Selected Map Feature or Region Summary Card
    item {
      AnimatedVisibility(visible = selectedMapFeature != null || (activeMapLayer == MapLayer.REGIONS && selectedRegion != null)) {
        val feature = selectedMapFeature
        if (feature != null) {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(feature.displayTitle, style = MaterialTheme.typography.titleMedium)
                Text(feature.displaySubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
              }
              Spacer(modifier = Modifier.width(8.dp))
              Button(onClick = { onOpenDetail(feature) }, shape = RoundedCornerShape(12.dp)) {
                Text("Inspect")
              }
            }
          }
        } else if (selectedRegion != null) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp),
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(selectedRegion.label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                FilterChip(
                  selected = false,
                  onClick = { onSelectRegion(null) },
                  label = { Text("Show All") },
                )
              }
              Text(selectedRegion.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
          }
        }
      }
    }

    // Category Tabs
    item {
      TabRow(
        selectedTabIndex = selectedCategory.ordinal,
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.padding(horizontal = 12.dp),
      ) {
        GeographyCategory.entries.forEach { cat ->
          Tab(
            selected = selectedCategory == cat,
            onClick = { onSelectCategory(cat) },
            text = {
              Text(
                text = cat.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelLarge,
              )
            },
            modifier = Modifier.testTag("geo_tab_${cat.name.lowercase()}"),
          )
        }
      }
    }

    // Sub-filters per Category
    when (selectedCategory) {
      GeographyCategory.STATES -> {
        item {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            item {
              FilterChip(selected = showOnlyUts == null, onClick = { onSelectStateFilter(null) }, label = { Text("All (36)") })
            }
            item {
              FilterChip(selected = showOnlyUts == false, onClick = { onSelectStateFilter(false) }, label = { Text("States (28)") })
            }
            item {
              FilterChip(selected = showOnlyUts == true, onClick = { onSelectStateFilter(true) }, label = { Text("UTs (8)") })
            }
            items(IndiaRegion.entries) { reg ->
              FilterChip(
                selected = selectedRegion == reg,
                onClick = { onSelectRegion(reg) },
                label = { Text(reg.shortLabel) },
              )
            }
          }
        }
        items(filteredStates, key = { it.id }) { st ->
          val detail = AtlasDetailItem.State(st)
          AtlasCard(
            onClick = { onOpenDetail(detail) },
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  CategoryBadge(
                    label = if (st.isUnionTerritory) "UT" else "State",
                    containerColor = if (st.isUnionTerritory) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (st.isUnionTerritory) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                  CategoryBadge(label = st.region.shortLabel)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(st.name, style = MaterialTheme.typography.titleMedium)
                Text(
                  "Capital: ${st.capital} • ${nf.format(st.areaSqKm)} km²",
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  st.famousFor,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              BookmarkIconButton(
                isSaved = bookmarkedIds.contains(st.id),
                onToggle = { onToggleBookmark(detail) },
              )
            }
          }
        }
      }

      GeographyCategory.RIVERS -> {
        item {
          Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf("All", "Himalayan", "Peninsular").forEach { sys ->
              FilterChip(
                selected = selectedRiverSystem == sys,
                onClick = { onSelectRiverSystem(sys) },
                label = { Text(sys) },
              )
            }
          }
        }
        items(filteredRivers, key = { it.id }) { river ->
          val detail = AtlasDetailItem.River(river)
          AtlasCard(
            onClick = { onOpenDetail(detail) },
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(48.dp),
              ) {
                Icon(
                  Icons.Outlined.Water,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(12.dp),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(river.name, style = MaterialTheme.typography.titleMedium)
                Text(
                  "${nf.format(river.lengthKm)} km • ${river.system} System",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                  "Origin: ${river.origin}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              BookmarkIconButton(
                isSaved = bookmarkedIds.contains(river.id),
                onToggle = { onToggleBookmark(detail) },
              )
            }
          }
        }
      }

      GeographyCategory.LANDFORMS -> {
        items(filteredLandforms, key = { it.id }) { lf ->
          val detail = AtlasDetailItem.Landform(lf)
          AtlasCard(
            onClick = { onOpenDetail(detail) },
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(48.dp),
              ) {
                Icon(
                  Icons.Outlined.Landscape,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(12.dp),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                CategoryBadge(label = lf.type)
                Spacer(modifier = Modifier.height(4.dp))
                Text(lf.name, style = MaterialTheme.typography.titleMedium)
                Text(
                  lf.elevationOrExtent,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              BookmarkIconButton(
                isSaved = bookmarkedIds.contains(lf.id),
                onToggle = { onToggleBookmark(detail) },
              )
            }
          }
        }
      }

      GeographyCategory.MONUMENTS -> {
        items(filteredMonuments, key = { it.id }) { m ->
          val detail = AtlasDetailItem.Monument(m)
          AtlasCard(
            onClick = { onOpenDetail(detail) },
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  if (m.isUnesco) {
                    CategoryBadge(
                      label = "UNESCO",
                      containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                      contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                  }
                  CategoryBadge(label = m.state)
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
