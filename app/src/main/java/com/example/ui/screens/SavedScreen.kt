package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BookmarkEntity
import com.example.data.local.StudyNoteEntity
import com.example.ui.components.AtlasCard
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.itemTypeBadgeLabel

@Composable
fun SavedScreen(
  bookmarks: List<BookmarkEntity>,
  notes: List<StudyNoteEntity>,
  savedFilter: String,
  exploredCount: Int,
  totalCatalogCount: Int,
  onFilterChange: (String) -> Unit,
  onOpenBookmark: (BookmarkEntity) -> Unit,
  onRemoveBookmark: (String) -> Unit,
  onSaveNote: (id: Int, title: String, category: String, content: String) -> Unit,
  onDeleteNote: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showNoteDialog by remember { mutableStateOf(false) }
  var editingNote by remember { mutableStateOf<StudyNoteEntity?>(null) }

  val filterOptions = remember { listOf("ALL", "HISTORY", "DYNASTY", "STATE", "RIVER", "LANDFORM", "MONUMENT") }
  val filteredBookmarks = remember(bookmarks, savedFilter) {
    bookmarks.filter { savedFilter == "ALL" || it.itemType == savedFilter }
  }
  val exploredProgress = (exploredCount.toFloat() / totalCatalogCount.coerceAtLeast(1)).coerceIn(0f, 1f)

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .widthIn(max = 720.dp),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column {
        Text("PERSONAL ARCHIVE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Text("Saved & Study Notes", style = MaterialTheme.typography.displayMedium)
        Text(
          "Bookmarks, revision notes & reading progress stored offline.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Exploration Progress card
    item {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("Atlas Exploration", style = MaterialTheme.typography.titleSmall)
            Text(
              "$exploredCount / $totalCatalogCount entries",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          LinearProgressIndicator(
            progress = { exploredProgress },
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp)),
          )
        }
      }
    }

    // Study Notes Section
    item {
      SectionHeader(
        title = "Field Study Notes",
        subtitle = "${notes.size} saved notes",
        actionLabel = "+ Add Note",
        onAction = {
          editingNote = null
          showNoteDialog = true
        },
      )
    }

    if (notes.isEmpty()) {
      item {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Outlined.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text("Jot mnemonics or key dates", style = MaterialTheme.typography.titleSmall)
              Text(
                "Tap + Add Note to save personal revision summaries.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    } else {
      items(notes, key = { "note_${it.id}" }) { note ->
        AtlasCard(
          onClick = {
            editingNote = note
            showNoteDialog = true
          },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              CategoryBadge(
                label = note.category,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(note.title, style = MaterialTheme.typography.titleMedium)
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                note.content,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
              )
            }
            IconButton(onClick = { onDeleteNote(note.id) }) {
              Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      }
    }

    // Bookmarks Section
    item {
      SectionHeader(
        title = "Bookmarks",
        subtitle = "${bookmarks.size} pinned items",
        modifier = Modifier.padding(top = 6.dp),
      )
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(filterOptions) { opt ->
          FilterChip(
            selected = savedFilter == opt,
            onClick = { onFilterChange(opt) },
            label = { Text(if (opt == "ALL") "All" else itemTypeBadgeLabel(opt)) },
          )
        }
      }
    }

    if (filteredBookmarks.isEmpty()) {
      item {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("No bookmarks yet", style = MaterialTheme.typography.titleSmall)
            Text(
              "Tap the bookmark icon on any historical event, state, river, or monument to keep it handy.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      items(filteredBookmarks, key = { "bm_${it.itemId}" }) { bm ->
        AtlasCard(
          onClick = { onOpenBookmark(bm) },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              CategoryBadge(label = itemTypeBadgeLabel(bm.itemType))
              Spacer(modifier = Modifier.height(6.dp))
              Text(bm.title, style = MaterialTheme.typography.titleMedium)
              Text(
                bm.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            IconButton(
              onClick = { onRemoveBookmark(bm.itemId) },
              modifier = Modifier.testTag("remove_bookmark_${bm.itemId}"),
            ) {
              Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove bookmark", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      }
    }
    item { Spacer(modifier = Modifier.height(16.dp)) }
  }

  if (showNoteDialog) {
    StudyNoteDialog(
      initialNote = editingNote,
      onDismiss = { showNoteDialog = false },
      onSave = { title, category, content ->
        onSaveNote(editingNote?.id ?: 0, title, category, content)
        showNoteDialog = false
      },
    )
  }
}

@Composable
private fun StudyNoteDialog(
  initialNote: StudyNoteEntity?,
  onDismiss: () -> Unit,
  onSave: (title: String, category: String, content: String) -> Unit,
) {
  var title by remember { mutableStateOf(initialNote?.title ?: "") }
  var content by remember { mutableStateOf(initialNote?.content ?: "") }
  var category by remember { mutableStateOf(initialNote?.category ?: "History") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initialNote == null) "New Study Note" else "Edit Study Note", style = MaterialTheme.typography.headlineMedium) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("History", "Geography", "Heritage").forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat) },
            )
          }
        }
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("note_title_input"),
        )
        OutlinedTextField(
          value = content,
          onValueChange = { content = it },
          label = { Text("Notes / Mnemonic") },
          minLines = 3,
          maxLines = 6,
          modifier = Modifier.fillMaxWidth().testTag("note_content_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(title, category, content) },
        enabled = title.isNotBlank() && content.isNotBlank(),
        modifier = Modifier.testTag("note_save_button"),
      ) {
        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Save")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
