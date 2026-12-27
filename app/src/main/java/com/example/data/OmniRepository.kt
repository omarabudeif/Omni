package com.example.data

import com.example.model.HabitIconKey
import com.example.model.NoteColorTag
import com.example.model.OmniCountdown
import com.example.model.OmniHabit
import com.example.model.OmniNote
import com.example.model.OmniTask
import com.example.model.OmniTransaction
import com.example.model.TaskPriority
import com.example.model.TransactionType
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class OmniRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  private fun requireUserId(expectedUserId: String): String {
    val uid = auth.currentUser?.uid
      ?: error("User must be signed in with Google before accessing Firestore.")
    check(uid == expectedUserId) { "Signed-in account changed; refusing cross-user access." }
    return uid
  }

  private fun userDoc(uid: String) = db.collection("users").document(uid)

  private fun <T> observeCollection(
    userId: String,
    collectionName: String,
    clazz: Class<T>,
  ): Flow<List<T>> = flow {
    val uid = requireUserId(userId)
    val path = "users/$uid/$collectionName"
    emitAll(
      userDoc(uid).collection(collectionName)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        },
    )
  }

  // --- Streams ---
  fun observeTasks(userId: String): Flow<List<OmniTask>> =
    observeCollection(userId, "tasks", OmniTask::class.java)

  fun observeNotes(userId: String): Flow<List<OmniNote>> =
    observeCollection(userId, "notes", OmniNote::class.java)

  fun observeHabits(userId: String): Flow<List<OmniHabit>> =
    observeCollection(userId, "habits", OmniHabit::class.java)

  fun observeTransactions(userId: String): Flow<List<OmniTransaction>> =
    observeCollection(userId, "transactions", OmniTransaction::class.java)

  fun observeCountdowns(userId: String): Flow<List<OmniCountdown>> =
    observeCollection(userId, "countdowns", OmniCountdown::class.java)

  // --- Tasks ---
  suspend fun addTask(
    userId: String,
    title: String,
    notes: String,
    priority: TaskPriority,
    category: String,
    dueLabel: String,
  ): Result<Unit> = runMutation(OperationType.CREATE, "users/$userId/tasks") {
    val uid = requireUserId(userId)
    val cleanTitle = title.trim().take(140)
    require(cleanTitle.isNotEmpty()) { "Task title cannot be empty." }
    val cleanCat = category.trim().ifEmpty { "Personal" }.take(40)
    val cleanNotes = notes.trim().take(500)
    val cleanDue = dueLabel.trim().take(40)
    val payload = buildMap<String, Any> {
      put("userId", uid)
      put("title", cleanTitle)
      if (cleanNotes.isNotEmpty()) put("notes", cleanNotes)
      put("priority", priority.name)
      put("category", cleanCat)
      put("done", false)
      if (cleanDue.isNotEmpty()) put("dueLabel", cleanDue)
      put("createdAt", FieldValue.serverTimestamp())
      put("updatedAt", FieldValue.serverTimestamp())
    }
    userDoc(uid).collection("tasks").document().set(payload).await()
  }

  suspend fun toggleTaskDone(
    userId: String,
    taskId: String,
    done: Boolean,
  ): Result<Unit> = runMutation(OperationType.UPDATE, "users/$userId/tasks/$taskId") {
    val uid = requireUserId(userId)
    require(taskId.isNotBlank()) { "Task ID is required." }
    userDoc(uid).collection("tasks").document(taskId)
      .update(
        mapOf(
          "done" to done,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
  }

  suspend fun deleteTask(userId: String, taskId: String): Result<Unit> =
    runMutation(OperationType.DELETE, "users/$userId/tasks/$taskId") {
      val uid = requireUserId(userId)
      require(taskId.isNotBlank()) { "Task ID is required." }
      userDoc(uid).collection("tasks").document(taskId).delete().await()
    }

  // --- Notes ---
  suspend fun saveNote(
    userId: String,
    existingNoteId: String?,
    title: String,
    content: String,
    colorTag: NoteColorTag,
    pinned: Boolean,
  ): Result<Unit> {
    val op = if (existingNoteId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE
    val path = "users/$userId/notes/${existingNoteId ?: "new"}"
    return runMutation(op, path) {
      val uid = requireUserId(userId)
      val cleanTitle = title.trim().ifEmpty { "Untitled Note" }.take(120)
      val cleanContent = content.trim().take(5000)
      val collection = userDoc(uid).collection("notes")
      if (existingNoteId.isNullOrBlank()) {
        val payload = mapOf(
          "userId" to uid,
          "title" to cleanTitle,
          "content" to cleanContent,
          "colorTag" to colorTag.name,
          "pinned" to pinned,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        collection.document().set(payload).await()
      } else {
        collection.document(existingNoteId).update(
          mapOf(
            "title" to cleanTitle,
            "content" to cleanContent,
            "colorTag" to colorTag.name,
            "pinned" to pinned,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        ).await()
      }
    }
  }

  suspend fun toggleNotePinned(
    userId: String,
    noteId: String,
    pinned: Boolean,
  ): Result<Unit> = runMutation(OperationType.UPDATE, "users/$userId/notes/$noteId") {
    val uid = requireUserId(userId)
    require(noteId.isNotBlank()) { "Note ID is required." }
    userDoc(uid).collection("notes").document(noteId).update(
      mapOf("pinned" to pinned, "updatedAt" to FieldValue.serverTimestamp()),
    ).await()
  }

  suspend fun deleteNote(userId: String, noteId: String): Result<Unit> =
    runMutation(OperationType.DELETE, "users/$userId/notes/$noteId") {
      val uid = requireUserId(userId)
      require(noteId.isNotBlank()) { "Note ID is required." }
      userDoc(uid).collection("notes").document(noteId).delete().await()
    }

  // --- Habits ---
  suspend fun addHabit(
    userId: String,
    title: String,
    iconKey: HabitIconKey,
    colorTag: String,
    targetPerWeek: Long,
  ): Result<Unit> = runMutation(OperationType.CREATE, "users/$userId/habits") {
    val uid = requireUserId(userId)
    val cleanTitle = title.trim().take(80)
    require(cleanTitle.isNotEmpty()) { "Habit name cannot be empty." }
    val safeTag = colorTag.uppercase().takeIf { it in setOf("INDIGO", "EMERALD", "AMBER", "CORAL") } ?: "EMERALD"
    val safeTarget = targetPerWeek.coerceIn(1L, 7L)
    val payload = mapOf(
      "userId" to uid,
      "title" to cleanTitle,
      "iconKey" to iconKey.name,
      "colorTag" to safeTag,
      "streakCount" to 0L,
      "bestStreak" to 0L,
      "targetPerWeek" to safeTarget,
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    userDoc(uid).collection("habits").document().set(payload).await()
  }

  suspend fun toggleHabitToday(
    userId: String,
    habit: OmniHabit,
    todayIso: String = todayDateString(),
  ): Result<Unit> = runMutation(OperationType.UPDATE, "users/$userId/habits/${habit.id}") {
    val uid = requireUserId(userId)
    require(habit.id.isNotBlank()) { "Habit ID is required." }
    val alreadyDoneToday = habit.lastCompletedDate == todayIso
    val newStreak = if (alreadyDoneToday) {
      (habit.streakCount - 1L).coerceAtLeast(0L)
    } else {
      (habit.streakCount + 1L).coerceAtMost(10000L)
    }
    val newBest = maxOf(habit.bestStreak, newStreak).coerceAtMost(10000L)
    val newDate = if (alreadyDoneToday) "" else todayIso
    userDoc(uid).collection("habits").document(habit.id).update(
      mapOf(
        "streakCount" to newStreak,
        "bestStreak" to newBest,
        "lastCompletedDate" to newDate,
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
    ).await()
  }

  suspend fun deleteHabit(userId: String, habitId: String): Result<Unit> =
    runMutation(OperationType.DELETE, "users/$userId/habits/$habitId") {
      val uid = requireUserId(userId)
      require(habitId.isNotBlank()) { "Habit ID is required." }
      userDoc(uid).collection("habits").document(habitId).delete().await()
    }

  // --- Transactions ---
  suspend fun addTransaction(
    userId: String,
    title: String,
    amount: Double,
    type: TransactionType,
    category: String,
    dateLabel: String = todayDateString(),
  ): Result<Unit> = runMutation(OperationType.CREATE, "users/$userId/transactions") {
    val uid = requireUserId(userId)
    val cleanTitle = title.trim().take(80)
    require(cleanTitle.isNotEmpty()) { "Description cannot be empty." }
    require(amount.isFinite() && amount > 0.0 && amount <= 10_000_000.0) {
      "Amount must be between 0.01 and 10,000,000."
    }
    val cleanCat = category.trim().ifEmpty { "Other" }.take(40)
    val cleanDate = dateLabel.trim().ifEmpty { todayDateString() }.take(10)
    val payload = mapOf(
      "userId" to uid,
      "title" to cleanTitle,
      "amount" to amount,
      "type" to type.name,
      "category" to cleanCat,
      "dateLabel" to cleanDate,
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    userDoc(uid).collection("transactions").document().set(payload).await()
  }

  suspend fun deleteTransaction(userId: String, txId: String): Result<Unit> =
    runMutation(OperationType.DELETE, "users/$userId/transactions/$txId") {
      val uid = requireUserId(userId)
      require(txId.isNotBlank()) { "Transaction ID is required." }
      userDoc(uid).collection("transactions").document(txId).delete().await()
    }

  // --- Countdowns ---
  suspend fun addCountdown(
    userId: String,
    title: String,
    targetEpochDay: Long,
    colorTag: String,
  ): Result<Unit> = runMutation(OperationType.CREATE, "users/$userId/countdowns") {
    val uid = requireUserId(userId)
    val cleanTitle = title.trim().take(80)
    require(cleanTitle.isNotEmpty()) { "Event title cannot be empty." }
    val safeEpoch = targetEpochDay.coerceIn(1L, 100_000L)
    val safeTag = colorTag.uppercase().takeIf { it in setOf("INDIGO", "EMERALD", "AMBER", "CORAL") } ?: "INDIGO"
    val payload = mapOf(
      "userId" to uid,
      "title" to cleanTitle,
      "targetEpochDay" to safeEpoch,
      "colorTag" to safeTag,
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    userDoc(uid).collection("countdowns").document().set(payload).await()
  }

  suspend fun deleteCountdown(userId: String, countdownId: String): Result<Unit> =
    runMutation(OperationType.DELETE, "users/$userId/countdowns/$countdownId") {
      val uid = requireUserId(userId)
      require(countdownId.isNotBlank()) { "Countdown ID is required." }
      userDoc(uid).collection("countdowns").document(countdownId).delete().await()
    }

  private suspend fun runMutation(
    operationType: OperationType,
    path: String,
    block: suspend () -> Unit,
  ): Result<Unit> = try {
    block()
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    handleFirestoreError(e, operationType, path)
    Result.failure(e)
  }

  companion object {
    fun todayDateString(): String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
  }
}
