package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TaskPriority(val label: String) {
  LOW("Low"),
  MEDIUM("Medium"),
  HIGH("High");

  companion object {
    fun fromRaw(raw: String): TaskPriority =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MEDIUM
  }
}

enum class NoteColorTag(val label: String) {
  INDIGO("Indigo"),
  EMERALD("Emerald"),
  AMBER("Amber"),
  CORAL("Coral"),
  SLATE("Slate");

  companion object {
    fun fromRaw(raw: String): NoteColorTag =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: INDIGO
  }
}

enum class HabitIconKey(val label: String) {
  WATER("Water"),
  WORKOUT("Workout"),
  READ("Read"),
  MEDITATE("Meditate"),
  SLEEP("Sleep"),
  CODE("Code"),
  WALK("Walk"),
  FOCUS("Focus");

  companion object {
    fun fromRaw(raw: String): HabitIconKey =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: FOCUS
  }
}

enum class TransactionType(val label: String) {
  EXPENSE("Expense"),
  INCOME("Income");

  companion object {
    fun fromRaw(raw: String): TransactionType =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: EXPENSE
  }
}

@Keep
@IgnoreExtraProperties
data class OmniTask(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val notes: String = "",
  val priority: String = TaskPriority.MEDIUM.name,
  val category: String = "Personal",
  val done: Boolean = false,
  val dueLabel: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class OmniNote(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val content: String = "",
  val colorTag: String = NoteColorTag.INDIGO.name,
  val pinned: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class OmniHabit(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val iconKey: String = HabitIconKey.FOCUS.name,
  val colorTag: String = "EMERALD",
  val streakCount: Long = 0L,
  val bestStreak: Long = 0L,
  val targetPerWeek: Long = 7L,
  val lastCompletedDate: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class OmniTransaction(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val amount: Double = 0.0,
  val type: String = TransactionType.EXPENSE.name,
  val category: String = "Food",
  val dateLabel: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class OmniCountdown(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val targetEpochDay: Long = 0L,
  val colorTag: String = "INDIGO",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}
