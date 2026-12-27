package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.HabitIconKey
import com.example.model.NoteColorTag
import com.example.model.OmniHabit
import com.example.model.OmniNote
import com.example.model.OmniTask
import com.example.model.OmniTransaction
import com.example.model.TaskPriority
import com.example.model.TransactionType
import com.example.model.UiState
import com.example.ui.screens.life.AddHabitDialog
import com.example.ui.screens.life.AddTaskDialog
import com.example.ui.screens.life.AddTransactionDialog
import com.example.ui.screens.life.BudgetTabContent
import com.example.ui.screens.life.EditNoteDialog
import com.example.ui.screens.life.HabitsTabContent
import com.example.ui.screens.life.NotesTabContent
import com.example.ui.screens.life.TasksTabContent

@Composable
fun LifeScreen(
  selectedTab: Int,
  onSelectTab: (Int) -> Unit,
  currencySymbol: String,
  tasksState: UiState<List<OmniTask>>,
  notesState: UiState<List<OmniNote>>,
  habitsState: UiState<List<OmniHabit>>,
  transactionsState: UiState<List<OmniTransaction>>,
  onAddTask: (String, String, TaskPriority, String, String) -> Unit,
  onToggleTask: (OmniTask) -> Unit,
  onDeleteTask: (String) -> Unit,
  onSaveNote: (String?, String, String, NoteColorTag, Boolean) -> Unit,
  onToggleNotePin: (OmniNote) -> Unit,
  onDeleteNote: (String) -> Unit,
  onAddHabit: (String, HabitIconKey, String, Long) -> Unit,
  onToggleHabitToday: (OmniHabit) -> Unit,
  onDeleteHabit: (String) -> Unit,
  onAddTransaction: (String, Double, TransactionType, String) -> Unit,
  onDeleteTransaction: (String) -> Unit,
) {
  val tabs = listOf("Tasks", "Notes", "Habits", "Budget")
  var showAddTask by remember { mutableStateOf(false) }
  var editingNote by remember { mutableStateOf<OmniNote?>(null) }
  var showNoteDialog by remember { mutableStateOf(false) }
  var showAddHabit by remember { mutableStateOf(false) }
  var showAddTx by remember { mutableStateOf(false) }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .widthIn(max = 720.dp)
        .fillMaxSize(),
    ) {
      Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 6.dp)) {
        Text(
          text = "Life Hub",
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Synced privately across your devices",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      PrimaryTabRow(
        selectedTabIndex = selectedTab.coerceIn(0, tabs.lastIndex),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth(),
      ) {
        tabs.forEachIndexed { index, title ->
          Tab(
            selected = selectedTab == index,
            onClick = { onSelectTab(index) },
            text = { Text(title) },
            modifier = Modifier.testTag("life_tab_${title.lowercase()}"),
          )
        }
      }

      Box(modifier = Modifier.weight(1f)) {
        when (selectedTab) {
          0 -> TasksTabContent(
            state = tasksState,
            onToggleTask = onToggleTask,
            onDeleteTask = onDeleteTask,
          )
          1 -> NotesTabContent(
            state = notesState,
            onEditNote = { note ->
              editingNote = note
              showNoteDialog = true
            },
            onTogglePin = onToggleNotePin,
            onDeleteNote = onDeleteNote,
          )
          2 -> HabitsTabContent(
            state = habitsState,
            onToggleToday = onToggleHabitToday,
            onDeleteHabit = onDeleteHabit,
          )
          else -> BudgetTabContent(
            currencySymbol = currencySymbol,
            state = transactionsState,
            onDeleteTransaction = onDeleteTransaction,
          )
        }
      }
    }

    FloatingActionButton(
      onClick = {
        when (selectedTab) {
          0 -> showAddTask = true
          1 -> {
            editingNote = null
            showNoteDialog = true
          }
          2 -> showAddHabit = true
          else -> showAddTx = true
        }
      },
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(20.dp)
        .testTag("life_fab_add"),
    ) {
      Icon(Icons.Rounded.Add, contentDescription = "Add new ${tabs[selectedTab]}")
    }
  }

  if (showAddTask) {
    AddTaskDialog(
      onDismiss = { showAddTask = false },
      onSave = { title, notes, prio, cat, due ->
        onAddTask(title, notes, prio, cat, due)
        showAddTask = false
      },
    )
  }

  if (showNoteDialog) {
    EditNoteDialog(
      existingNote = editingNote,
      onDismiss = { showNoteDialog = false },
      onSave = { title, content, tag, pinned ->
        onSaveNote(editingNote?.id, title, content, tag, pinned)
        showNoteDialog = false
      },
    )
  }

  if (showAddHabit) {
    AddHabitDialog(
      onDismiss = { showAddHabit = false },
      onSave = { title, iconKey, tag, target ->
        onAddHabit(title, iconKey, tag, target)
        showAddHabit = false
      },
    )
  }

  if (showAddTx) {
    AddTransactionDialog(
      currencySymbol = currencySymbol,
      onDismiss = { showAddTx = false },
      onSave = { title, amount, type, cat ->
        onAddTransaction(title, amount, type, cat)
        showAddTx = false
      },
    )
  }
}
