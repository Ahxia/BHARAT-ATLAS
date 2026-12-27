package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.StateUt
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StateComparatorSheet(
  allStates: List<StateUt>,
  stateA: StateUt,
  stateB: StateUt,
  onSelectA: (StateUt) -> Unit,
  onSelectB: (StateUt) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val nf = remember { NumberFormat.getNumberInstance(Locale.US) }
  val maxArea = maxOf(stateA.areaSqKm, stateB.areaSqKm, 1).toFloat()
  val ratioA by animateFloatAsState(targetValue = (stateA.areaSqKm / maxArea).coerceAtLeast(0.06f), label = "barA")
  val ratioB by animateFloatAsState(targetValue = (stateB.areaSqKm / maxArea).coerceAtLeast(0.06f), label = "barB")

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
      CategoryBadge(label = "Atlas Tool")
      Spacer(modifier = Modifier.height(6.dp))
      Text("Compare States & UTs", style = MaterialTheme.typography.displayMedium)
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Inspect scale, rivers, capitals, and cultural highlights side-by-side.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(16.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        StatePickerChip(
          selected = stateA,
          allStates = allStates,
          accent = MaterialTheme.colorScheme.primary,
          onSelect = onSelectA,
          modifier = Modifier.weight(1f),
        )
        StatePickerChip(
          selected = stateB,
          allStates = allStates,
          accent = MaterialTheme.colorScheme.secondary,
          onSelect = onSelectB,
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(20.dp))
      Text("AREA PROPORTION (KM²)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Spacer(modifier = Modifier.height(10.dp))

      AreaBarRow(
        name = stateA.name,
        areaText = "${nf.format(stateA.areaSqKm)} km²",
        fraction = ratioA,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(10.dp))
      AreaBarRow(
        name = stateB.name,
        areaText = "${nf.format(stateB.areaSqKm)} km²",
        fraction = ratioB,
        color = MaterialTheme.colorScheme.secondary,
      )

      Spacer(modifier = Modifier.height(18.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Spacer(modifier = Modifier.height(14.dp))

      CompareRow("Capital", stateA.capital, stateB.capital)
      CompareRow("Region", stateA.region.label, stateB.region.label)
      CompareRow("Formed", stateA.formedYear, stateB.formedYear)
      CompareRow("Status", if (stateA.isUnionTerritory) "Union Territory" else "State", if (stateB.isUnionTerritory) "Union Territory" else "State")
      CompareRow("Languages", stateA.languages, stateB.languages)
      CompareRow("Major Rivers", stateA.majorRivers, stateB.majorRivers)
      CompareRow("Famous For", stateA.famousFor, stateB.famousFor)
    }
  }
}

@Composable
private fun StatePickerChip(
  selected: StateUt,
  allStates: List<StateUt>,
  accent: Color,
  onSelect: (StateUt) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }
  Box(modifier = modifier) {
    Surface(
      color = accent.copy(alpha = 0.12f),
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 50.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable { expanded = true },
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = selected.name,
          style = MaterialTheme.typography.titleSmall,
          color = accent,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Icon(Icons.Outlined.ArrowDropDown, contentDescription = null, tint = accent)
      }
    }
    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      modifier = Modifier.heightIn(max = 360.dp),
    ) {
      allStates.sortedBy { it.name }.forEach { st ->
        DropdownMenuItem(
          text = { Text(st.name, style = MaterialTheme.typography.bodyMedium) },
          onClick = {
            onSelect(st)
            expanded = false
          },
        )
      }
    }
  }
}

@Composable
private fun AreaBarRow(name: String, areaText: String, fraction: Float, color: Color) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(name, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
      Spacer(modifier = Modifier.width(8.dp))
      Text(areaText, style = MaterialTheme.typography.labelMedium, color = color)
    }
    Spacer(modifier = Modifier.height(6.dp))
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(14.dp)
        .clip(RoundedCornerShape(7.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth(fraction)
          .height(14.dp)
          .clip(RoundedCornerShape(7.dp))
          .background(color),
      )
    }
  }
}

@Composable
private fun CompareRow(label: String, valA: String, valB: String) {
  Column(modifier = Modifier.padding(vertical = 8.dp)) {
    Text(
      text = label.uppercase(),
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = valA,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.weight(1f),
      )
      Text(
        text = valB,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.weight(1f),
      )
    }
  }
}
