package com.example.ui.screens.life

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.NoteColorTag
import com.example.model.OmniNote
import com.example.model.OmniTask
import com.example.model.TaskPriority
import com.example.model.UiState
import com.example.ui.components.OmniEmptyState
import com.example.ui.components.OmniErrorBanner
import com.example.ui.theme.OmniAmber
import com.example.ui.theme.OmniCoral
import com.example.ui.theme.OmniEmerald
import com.example.ui.theme.OmniIndigoBright
import com.example.ui.theme.accentColorForTag

@Composable
fun TasksTabContent(
  state: UiState<List<OmniTask>>,
  onToggleTask: (OmniTask) -> Unit,
  onDeleteTask: (String) -> Unit,
) {
  var filterMode by remember { mutableStateOf("ALL") }

  when (state) {
    is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    is UiState.Error -> OmniErrorBanner(state.message, Modifier.padding(20.dp))
    is UiState.Success -> {
      val filtered = remember(state.data, filterMode) {
        when (filterMode) {
          "OPEN" -> state.data.filter { !it.done }
          "DONE" -> state.data.filter { it.done }
          else -> state.data
        }
      }
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("ALL" to "All (${state.data.size})", "OPEN" to "Open", "DONE" to "Done").forEach { (key, label) ->
              FilterChip(
                selected = filterMode == key,
                onClick = { filterMode = key },
                label = { Text(label) },
              )
            }
          }
        }
        if (filtered.isEmpty()) {
          item {
            OmniEmptyState(
              icon = Icons.Rounded.TaskAlt,
              title = stringResource(R.string.empty_tasks_title),
              subtitle = stringResource(R.string.empty_tasks_subtitle),
              accent = OmniIndigoBright,
            )
          }
        } else {
          items(filtered, key = { it.id }) { task ->
            val prio = TaskPriority.fromRaw(task.priority)
            val prioColor = when (prio) {
              TaskPriority.HIGH -> OmniCoral
              TaskPriority.MEDIUM -> OmniAmber
              TaskPriority.LOW -> OmniEmerald
            }
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              border = BorderStroke(
                1.dp,
                if (task.done) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                else prioColor.copy(alpha = 0.35f),
              ),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleTask(task) },
            ) {
              Row(
                modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                IconButton(onClick = { onToggleTask(task) }) {
                  Icon(
                    imageVector = if (task.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = "Mark complete",
                    tint = if (task.done) OmniEmerald else prioColor,
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.done) TextDecoration.LineThrough else null,
                    color = if (task.done) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (task.notes.isNotBlank()) {
                    Text(
                      text = task.notes,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    TagBadge(prio.label, prioColor)
                    TagBadge(task.category, MaterialTheme.colorScheme.primary)
                    if (task.dueLabel.isNotBlank()) {
                      TagBadge(task.dueLabel, MaterialTheme.colorScheme.secondary)
                    }
                  }
                }
                IconButton(onClick = { onDeleteTask(task.id) }) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete task",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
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

@Composable
fun NotesTabContent(
  state: UiState<List<OmniNote>>,
  onEditNote: (OmniNote) -> Unit,
  onTogglePin: (OmniNote) -> Unit,
  onDeleteNote: (String) -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }

  when (state) {
    is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    is UiState.Error -> OmniErrorBanner(state.message, Modifier.padding(20.dp))
    is UiState.Success -> {
      val filtered = remember(state.data, searchQuery) {
        if (searchQuery.isBlank()) state.data
        else state.data.filter {
          it.title.contains(searchQuery, ignoreCase = true) ||
            it.content.contains(searchQuery, ignoreCase = true)
        }
      }
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search notes…") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
          )
        }
        if (filtered.isEmpty()) {
          item {
            OmniEmptyState(
              icon = Icons.Rounded.EditNote,
              title = stringResource(R.string.empty_notes_title),
              subtitle = stringResource(R.string.empty_notes_subtitle),
              accent = OmniAmber,
            )
          }
        } else {
          items(filtered, key = { it.id }) { note ->
            val accent = accentColorForTag(note.colorTag)
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onEditNote(note) },
            ) {
              Column(modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier = Modifier
                      .size(10.dp)
                      .clip(CircleShape)
                      .background(accent),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  IconButton(onClick = { onTogglePin(note) }) {
                    Icon(
                      imageVector = Icons.Rounded.PushPin,
                      contentDescription = if (note.pinned) "Unpin note" else "Pin note",
                      tint = if (note.pinned) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                  IconButton(onClick = { onDeleteNote(note.id) }) {
                    Icon(
                      imageVector = Icons.Rounded.DeleteOutline,
                      contentDescription = "Delete note",
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
                if (note.content.isNotBlank()) {
                  Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 10.dp),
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

@Composable
private fun TagBadge(text: String, color: Color) {
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = color.copy(alpha = 0.14f),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = color,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
    )
  }
}

@Composable
fun AddTaskDialog(
  onDismiss: () -> Unit,
  onSave: (title: String, notes: String, priority: TaskPriority, category: String, dueLabel: String) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
  var category by remember { mutableStateOf("Personal") }
  var dueLabel by remember { mutableStateOf("Today") }
  val categories = listOf("Personal", "Work", "Health", "Errands")

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("New Task") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it.take(140) },
          label = { Text("Title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it.take(500) },
          label = { Text("Details (optional)") },
          maxLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          TaskPriority.entries.forEach { p ->
            FilterChip(
              selected = priority == p,
              onClick = { priority = p },
              label = { Text(p.label) },
            )
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          categories.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat) },
            )
          }
        }
        OutlinedTextField(
          value = dueLabel,
          onValueChange = { dueLabel = it.take(40) },
          label = { Text("When (e.g. Today, Fri)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(title.trim(), notes.trim(), priority, category, dueLabel.trim()) },
        enabled = title.isNotBlank(),
      ) { Text("Add Task") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun EditNoteDialog(
  existingNote: OmniNote?,
  onDismiss: () -> Unit,
  onSave: (title: String, content: String, colorTag: NoteColorTag, pinned: Boolean) -> Unit,
) {
  var title by remember(existingNote) { mutableStateOf(existingNote?.title.orEmpty()) }
  var content by remember(existingNote) { mutableStateOf(existingNote?.content.orEmpty()) }
  var colorTag by remember(existingNote) {
    mutableStateOf(NoteColorTag.fromRaw(existingNote?.colorTag ?: NoteColorTag.INDIGO.name))
  }
  var pinned by remember(existingNote) { mutableStateOf(existingNote?.pinned ?: false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (existingNote == null) "New Note" else "Edit Note") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it.take(120) },
          label = { Text("Title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = content,
          onValueChange = { content = it.take(5000) },
          label = { Text("Write anything…") },
          minLines = 3,
          maxLines = 6,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          NoteColorTag.entries.forEach { tag ->
            val color = accentColorForTag(tag.name)
            Surface(
              shape = CircleShape,
              color = color,
              border = if (colorTag == tag) BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface) else null,
              modifier = Modifier
                .size(48.dp)
                .padding(8.dp)
                .clickable { colorTag = tag },
            ) {}
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Pin to Today", style = MaterialTheme.typography.bodyMedium)
          Switch(checked = pinned, onCheckedChange = { pinned = it })
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(title.trim(), content.trim(), colorTag, pinned) },
        enabled = title.isNotBlank() || content.isNotBlank(),
      ) { Text("Save") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
