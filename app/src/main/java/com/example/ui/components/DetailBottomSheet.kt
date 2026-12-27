package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Water
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AtlasDetailItem
import com.example.data.model.StateUt
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailBottomSheet(
  item: AtlasDetailItem,
  isSaved: Boolean,
  onToggleBookmark: () -> Unit,
  onCompareState: (StateUt) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 32.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        CategoryBadge(
          label = itemTypeBadgeLabel(item.itemType),
          containerColor = when (item) {
            is AtlasDetailItem.River -> MaterialTheme.colorScheme.secondaryContainer
            is AtlasDetailItem.Monument, is AtlasDetailItem.Empire -> MaterialTheme.colorScheme.tertiaryContainer
            else -> MaterialTheme.colorScheme.primaryContainer
          },
          contentColor = when (item) {
            is AtlasDetailItem.River -> MaterialTheme.colorScheme.onSecondaryContainer
            is AtlasDetailItem.Monument, is AtlasDetailItem.Empire -> MaterialTheme.colorScheme.onTertiaryContainer
            else -> MaterialTheme.colorScheme.onPrimaryContainer
          },
        )
        BookmarkIconButton(
          isSaved = isSaved,
          onToggle = onToggleBookmark,
          tag = "detail_bookmark_button",
        )
      }

      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = item.displayTitle,
        style = MaterialTheme.typography.displayMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = item.displaySubtitle,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(16.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Spacer(modifier = Modifier.height(16.dp))

      when (item) {
        is AtlasDetailItem.Event -> {
          val e = item.event
          Text(
            text = e.subtitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(text = e.summary, style = MaterialTheme.typography.bodyLarge)
          Spacer(modifier = Modifier.height(16.dp))
          DetailFactBlock(title = "Historical Impact", body = e.impact)
          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = "KEY FIGURES",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(8.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            e.keyFigures.forEach { figure ->
              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
              ) {
                Text(
                  text = figure,
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(14.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Outlined.LocationOn,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "${e.region.label} • ${e.category}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        is AtlasDetailItem.Empire -> {
          val d = item.dynasty
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            MetricPill("Period", d.period, modifier = Modifier.weight(1f))
            MetricPill("Capital", d.capital, MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f))
          }
          Spacer(modifier = Modifier.height(16.dp))
          DetailFactBlock(title = "Key Rulers", body = d.keyRulers)
          Spacer(modifier = Modifier.height(12.dp))
          DetailFactBlock(title = "Peak Territorial Extent", body = d.peakExtent)
          Spacer(modifier = Modifier.height(12.dp))
          DetailFactBlock(title = "Architectural Legacy", body = d.architecture)
          Spacer(modifier = Modifier.height(12.dp))
          DetailFactBlock(title = "Enduring Contributions", body = d.legacy)
        }

        is AtlasDetailItem.State -> {
          val s = item.state
          val areaFormatted = NumberFormat.getNumberInstance(Locale.US).format(s.areaSqKm)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            MetricPill("Area", "$areaFormatted km²", modifier = Modifier.weight(1f))
            MetricPill("Formed", s.formedYear, MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f))
          }
          Spacer(modifier = Modifier.height(16.dp))
          Text(text = s.description, style = MaterialTheme.typography.bodyLarge)
          Spacer(modifier = Modifier.height(16.dp))
          DetailFactBlock(title = "Languages", body = s.languages)
          Spacer(modifier = Modifier.height(12.dp))
          DetailFactBlock(title = "Major Rivers", body = s.majorRivers)
          Spacer(modifier = Modifier.height(12.dp))
          DetailFactBlock(title = "Celebrated For", body = s.famousFor)
          Spacer(modifier = Modifier.height(18.dp))
          Button(
            onClick = { onCompareState(s) },
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Outlined.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Compare with Another State / UT")
          }
        }

        is AtlasDetailItem.River -> {
          val r = item.river
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            MetricPill("Length", "${NumberFormat.getNumberInstance(Locale.US).format(r.lengthKm)} km", MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f))
            MetricPill("System", r.system, MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
          }
          Spacer(modifier = Modifier.height(16.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Water, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "Origin: ${r.origin}", style = MaterialTheme.typography.titleSmall)
          }
          Spacer(modifier = Modifier.height(12.dp))
          Text(text = r.significance, style = MaterialTheme.typography.bodyLarge)
          Spacer(modifier = Modifier.height(16.dp))
          DetailFactBlock(title = "Empties Into", body = r.emptiesInto)
          Spacer(modifier = Modifier.height(12.dp))
          DetailFactBlock(title = "Basin States", body = r.statesCovered)
          Spacer(modifier = Modifier.height(12.dp))
          DetailFactBlock(title = "Major Tributaries", body = r.tributaries)
        }

        is AtlasDetailItem.Landform -> {
          val lf = item.landform
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Landscape, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = lf.elevationOrExtent, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
          }
          Spacer(modifier = Modifier.height(12.dp))
          Text(text = lf.description, style = MaterialTheme.typography.bodyLarge)
          Spacer(modifier = Modifier.height(16.dp))
          DetailFactBlock(title = "Ecological & Climate Role", body = lf.ecologicalNote)
          Spacer(modifier = Modifier.height(12.dp))
          DetailFactBlock(title = "Region", body = "${lf.region.label} • ${lf.location}")
        }

        is AtlasDetailItem.Monument -> {
          val m = item.monument
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            MetricPill("Style", m.architecturalStyle, MaterialTheme.colorScheme.tertiary, modifier = Modifier.weight(1f))
            MetricPill("Status", if (m.isUnesco) "UNESCO Site" else "Heritage", MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
          }
          Spacer(modifier = Modifier.height(16.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "${m.state} • ${m.region.label}", style = MaterialTheme.typography.titleSmall)
          }
          Spacer(modifier = Modifier.height(12.dp))
          Text(text = m.description, style = MaterialTheme.typography.bodyLarge)
          Spacer(modifier = Modifier.height(16.dp))
          DetailFactBlock(title = "Historical Context", body = m.historyNote)
        }
      }
    }
  }
}

@Composable
private fun DetailFactBlock(title: String, body: String) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
