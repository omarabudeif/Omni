package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OmniRepository
import com.example.model.HabitIconKey
import com.example.model.NoteColorTag
import com.example.model.OmniCountdown
import com.example.model.OmniHabit
import com.example.model.OmniNote
import com.example.model.OmniTask
import com.example.model.OmniTransaction
import com.example.model.TaskPriority
import com.example.model.TransactionType
import com.example.model.UiState
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OmniLifeViewModel(
  private val repository: OmniRepository,
  private val currentUserId: String,
) : ViewModel() {

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val messages = _messages.asSharedFlow()

  val tasks: StateFlow<UiState<List<OmniTask>>> = repository.observeTasks(currentUserId)
    .map { list ->
      list.sortedWith(
        compareBy<OmniTask> { it.done }
          .thenByDescending { TaskPriority.fromRaw(it.priority).ordinal }
          .thenByDescending { it.createdAt ?: Timestamp(0, 0) },
      )
    }
    .toUiState("tasks")

  val notes: StateFlow<UiState<List<OmniNote>>> = repository.observeNotes(currentUserId)
    .map { list ->
      list.sortedWith(
        compareByDescending<OmniNote> { it.pinned }
          .thenByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) },
      )
    }
    .toUiState("notes")

  val habits: StateFlow<UiState<List<OmniHabit>>> = repository.observeHabits(currentUserId)
    .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
    .toUiState("habits")

  val transactions: StateFlow<UiState<List<OmniTransaction>>> =
    repository.observeTransactions(currentUserId)
      .map { list ->
        list.sortedWith(
          compareByDescending<OmniTransaction> { it.dateLabel }
            .thenByDescending { it.createdAt ?: Timestamp(0, 0) },
        )
      }
      .toUiState("transactions")

  val countdowns: StateFlow<UiState<List<OmniCountdown>>> =
    repository.observeCountdowns(currentUserId)
      .map { list -> list.sortedBy { it.targetEpochDay } }
      .toUiState("countdowns")

  private fun <T> Flow<List<T>>.toUiState(label: String): StateFlow<UiState<List<T>>> =
    map<List<T>, UiState<List<T>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $label", rootError)
        emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $label."))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  fun addTask(
    title: String,
    notes: String,
    priority: TaskPriority,
    category: String,
    dueLabel: String,
  ) = launchAction("Task added") {
    repository.addTask(currentUserId, title, notes, priority, category, dueLabel)
  }

  fun toggleTask(task: OmniTask) = launchAction(null) {
    repository.toggleTaskDone(currentUserId, task.id, !task.done)
  }

  fun deleteTask(taskId: String) = launchAction("Task removed") {
    repository.deleteTask(currentUserId, taskId)
  }

  fun saveNote(
    existingNoteId: String?,
    title: String,
    content: String,
    colorTag: NoteColorTag,
    pinned: Boolean,
  ) = launchAction(if (existingNoteId == null) "Note saved" else "Note updated") {
    repository.saveNote(currentUserId, existingNoteId, title, content, colorTag, pinned)
  }

  fun toggleNotePin(note: OmniNote) = launchAction(null) {
    repository.toggleNotePinned(currentUserId, note.id, !note.pinned)
  }

  fun deleteNote(noteId: String) = launchAction("Note deleted") {
    repository.deleteNote(currentUserId, noteId)
  }

  fun addHabit(
    title: String,
    iconKey: HabitIconKey,
    colorTag: String,
    targetPerWeek: Long,
  ) = launchAction("Habit created") {
    repository.addHabit(currentUserId, title, iconKey, colorTag, targetPerWeek)
  }

  fun toggleHabitToday(habit: OmniHabit) = launchAction(null) {
    repository.toggleHabitToday(currentUserId, habit)
  }

  fun deleteHabit(habitId: String) = launchAction("Habit deleted") {
    repository.deleteHabit(currentUserId, habitId)
  }

  fun addTransaction(
    title: String,
    amount: Double,
    type: TransactionType,
    category: String,
  ) = launchAction(if (type == TransactionType.EXPENSE) "Expense logged" else "Income logged") {
    repository.addTransaction(currentUserId, title, amount, type, category)
  }

  fun deleteTransaction(txId: String) = launchAction("Entry removed") {
    repository.deleteTransaction(currentUserId, txId)
  }

  fun addCountdown(
    title: String,
    targetEpochDay: Long,
    colorTag: String,
  ) = launchAction("Countdown added") {
    repository.addCountdown(currentUserId, title, targetEpochDay, colorTag)
  }

  fun deleteCountdown(countdownId: String) = launchAction("Countdown removed") {
    repository.deleteCountdown(currentUserId, countdownId)
  }

  private fun launchAction(successMsg: String?, block: suspend () -> Result<Unit>) {
    viewModelScope.launch {
      block()
        .onSuccess { if (successMsg != null) _messages.emit(successMsg) }
        .onFailure { err ->
          _messages.emit(err.localizedMessage ?: "Couldn't save your change.")
        }
    }
  }

  private companion object {
    const val TAG = "OmniLifeVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
