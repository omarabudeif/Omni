package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.OmniRepository
import com.example.model.OmniCountdown
import com.example.model.OmniHabit
import com.example.model.OmniNote
import com.example.model.OmniTask
import com.example.model.OmniTransaction
import com.example.model.TransactionType
import com.example.model.UiState
import com.example.ui.components.OmniSectionHeader
import com.example.ui.components.OmniStatCard
import com.example.ui.components.formatCountdownLabel
import com.example.ui.components.formatMoney
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OmniAmber
import com.example.ui.theme.OmniCoral
import com.example.ui.theme.OmniCyan
import com.example.ui.theme.OmniEmerald
import com.example.ui.theme.OmniIndigoBright
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.accentColorForTag
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
  displayName: String,
  currencySymbol: String,
  tasksState: UiState<List<OmniTask>>,
  notesState: UiState<List<OmniNote>>,
  habitsState: UiState<List<OmniHabit>>,
  transactionsState: UiState<List<OmniTransaction>>,
  countdownsState: UiState<List<OmniCountdown>>,
  onOpenLifeTab: (Int) -> Unit,
  onOpenTool: (String) -> Unit,
  onToggleTask: (OmniTask) -> Unit,
  onAddCountdown: (String, Long, String) -> Unit,
  onDeleteCountdown: (String) -> Unit,
) {
  val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
  val notes = (notesState as? UiState.Success)?.data.orEmpty()
  val habits = (habitsState as? UiState.Success)?.data.orEmpty()
  val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()
  val countdowns = (countdownsState as? UiState.Success)?.data.orEmpty()

  val openTasksCount = tasks.count { !it.done }
  val doneTasksCount = tasks.count { it.done }
  val todayIso = remember { OmniRepository.todayDateString() }
  val habitsDoneToday = habits.count { it.lastCompletedDate == todayIso }
  val bestStreak = habits.maxOfOrNull { it.streakCount } ?: 0L
  val netBalance = transactions.sumOf { tx ->
    if (TransactionType.fromRaw(tx.type) == TransactionType.INCOME) tx.amount else -tx.amount
  }
  val pinnedNotes = notes.filter { it.pinned }.ifEmpty { notes.take(2) }
  val urgentTasks = tasks.filter { !it.done }.take(3)

  var showAddCountdown by remember { mutableStateOf(false) }

  val greeting = remember {
    when (LocalTime.now().hour) {
      in 5..11 -> "Good morning"
      in 12..17 -> "Good afternoon"
      else -> "Good evening"
    }
  }
  val firstName = remember(displayName) {
    displayName.trim().substringBefore(" ").ifEmpty { "there" }
  }
  val dateText = remember {
    LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.US))
  }

  val heroPreview = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_omni_hero_1798367187607)
  } else {
    null
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 720.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      // Hero Banner
      item {
        Surface(
          shape = RoundedCornerShape(28.dp),
          color = Color(0xFF0E1015),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f),
        ) {
          Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
              model = R.drawable.img_omni_hero_1798367187607,
              contentDescription = "Omni workspace banner",
              placeholder = heroPreview,
              error = heroPreview,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.horizontalGradient(
                    colors = listOf(
                      Color(0xE60B0D12),
                      Color(0x990B0D12),
                      Color.Transparent,
                    ),
                  ),
                ),
            )
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.14f),
              ) {
                Text(
                  text = dateText.uppercase(Locale.US),
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
              }
              Column {
                Text(
                  text = "$greeting, $firstName",
                  style = MaterialTheme.typography.headlineLarge,
                  color = Color.White,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = if (openTasksCount == 0) "Clear runway today. Everything is in sync."
                  else "$openTasksCount open task${if (openTasksCount == 1) "" else "s"} · $habitsDoneToday/${habits.size} habits done",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color.White.copy(alpha = 0.8f),
                )
              }
            }
          }
        }
      }

      // Quick Launch Tool Strip
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OmniSectionHeader(title = "Quick Tools")
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            QuickToolPill(Icons.Rounded.Calculate, "Calc", OmniIndigoBright) { onOpenTool("calculator") }
            QuickToolPill(Icons.Rounded.SwapHoriz, "Convert", OmniCyan) { onOpenTool("converter") }
            QuickToolPill(Icons.Rounded.Timer, "Timer", OmniAmber) { onOpenTool("timer") }
            QuickToolPill(Icons.Rounded.Key, "Password", OmniEmerald) { onOpenTool("password") }
            QuickToolPill(Icons.Rounded.ReceiptLong, "Tip Split", OmniCoral) { onOpenTool("tip") }
            QuickToolPill(Icons.Rounded.Explore, "Level", Color(0xFFA78BFA)) { onOpenTool("sensors") }
            QuickToolPill(Icons.Rounded.Palette, "Color", Color(0xFFFB923C)) { onOpenTool("color") }
          }
        }
      }

      // 2x2 Bento KPI Grid
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OmniStatCard(
              icon = Icons.Rounded.CheckCircle,
              accent = OmniIndigoBright,
              label = "Tasks",
              value = "$openTasksCount open",
              subtitle = "$doneTasksCount completed",
              onClick = { onOpenLifeTab(0) },
              modifier = Modifier
                .weight(1f)
                .testTag("kpi_tasks_card"),
            )
            OmniStatCard(
              icon = Icons.Rounded.LocalFireDepartment,
              accent = OmniAmber,
              label = "Habits",
              value = "$habitsDoneToday/${habits.size}",
              subtitle = "Best streak: ${bestStreak}d",
              onClick = { onOpenLifeTab(2) },
              modifier = Modifier
                .weight(1f)
                .testTag("kpi_habits_card"),
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OmniStatCard(
              icon = Icons.Rounded.AccountBalanceWallet,
              accent = if (netBalance >= 0) OmniEmerald else OmniCoral,
              label = "Balance",
              value = formatMoney(netBalance, currencySymbol),
              subtitle = "${transactions.size} entries",
              onClick = { onOpenLifeTab(3) },
              modifier = Modifier
                .weight(1f)
                .testTag("kpi_budget_card"),
            )
            OmniStatCard(
              icon = Icons.Rounded.Event,
              accent = OmniCyan,
              label = "Milestones",
              value = "${countdowns.size}",
              subtitle = countdowns.firstOrNull()?.let { cd ->
                val (num, unit) = formatCountdownLabel(cd.targetEpochDay)
                "${cd.title} ($num $unit)"
              } ?: "Tap to add date",
              onClick = { showAddCountdown = true },
              modifier = Modifier
                .weight(1f)
                .testTag("kpi_countdowns_card"),
            )
          }
        }
      }

      // Upcoming Tasks Preview
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OmniSectionHeader(
            title = "Up Next",
            actionLabel = "All Tasks",
            onAction = { onOpenLifeTab(0) },
          )
          if (urgentTasks.isEmpty()) {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenLifeTab(0) },
            ) {
              Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = OmniEmerald,
                )
                Column {
                  Text("No pending tasks", style = MaterialTheme.typography.titleMedium)
                  Text(
                    "Open Life to plan your day.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          } else {
            urgentTasks.forEach { task ->
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { onToggleTask(task) },
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  IconButton(onClick = { onToggleTask(task) }) {
                    Icon(
                      imageVector = if (task.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                      contentDescription = "Toggle task",
                      tint = if (task.done) OmniEmerald else MaterialTheme.colorScheme.primary,
                    )
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = task.title,
                      style = MaterialTheme.typography.titleMedium,
                      textDecoration = if (task.done) TextDecoration.LineThrough else null,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = listOfNotNull(
                        task.category.takeIf { it.isNotBlank() },
                        task.dueLabel.takeIf { it.isNotBlank() },
                      ).joinToString(" · "),
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Countdowns Section
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OmniSectionHeader(
            title = "Countdowns",
            actionLabel = "Add",
            onAction = { showAddCountdown = true },
          )
          if (countdowns.isEmpty()) {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier
                .fillMaxWidth()
                .clickable { showAddCountdown = true },
            ) {
              Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = OmniCyan)
                Text(
                  "Track trips, launches, birthdays & deadlines",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          } else {
            countdowns.forEach { cd ->
              val (num, unit) = formatCountdownLabel(cd.targetEpochDay)
              val accent = accentColorForTag(cd.colorTag)
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = 0.16f),
                    modifier = Modifier.width(72.dp),
                  ) {
                    Column(
                      modifier = Modifier.padding(vertical = 8.dp),
                      horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                      Text(
                        text = num,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        style = MaterialTheme.typography.titleLarge,
                      )
                      Text(
                        text = unit,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                      )
                    }
                  }
                  Spacer(modifier = Modifier.width(14.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = cd.title,
                      style = MaterialTheme.typography.titleMedium,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = LocalDate.ofEpochDay(cd.targetEpochDay)
                        .format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)),
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  IconButton(onClick = { onDeleteCountdown(cd.id) }) {
                    Icon(
                      imageVector = Icons.Rounded.DeleteOutline,
                      contentDescription = "Delete countdown",
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Pinned Notes Preview
      if (pinnedNotes.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OmniSectionHeader(
              title = "Pinned Notes",
              actionLabel = "Notes",
              onAction = { onOpenLifeTab(1) },
            )
            pinnedNotes.forEach { note ->
              val accent = accentColorForTag(note.colorTag)
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { onOpenLifeTab(1) },
              ) {
                Column(modifier = Modifier.padding(16.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                      modifier = Modifier
                        .size(8.dp)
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
                    if (note.pinned) {
                      Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                  }
                  if (note.content.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                      text = note.content,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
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

  if (showAddCountdown) {
    AddCountdownDialog(
      onDismiss = { showAddCountdown = false },
      onConfirm = { title, daysAhead, colorTag ->
        val epochDay = LocalDate.now().plusDays(daysAhead).toEpochDay()
        onAddCountdown(title, epochDay, colorTag)
        showAddCountdown = false
      },
    )
  }
}

@Composable
private fun QuickToolPill(
  icon: ImageVector,
  label: String,
  accent: Color,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
    modifier = Modifier
      .height(48.dp)
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun AddCountdownDialog(
  onDismiss: () -> Unit,
  onConfirm: (title: String, daysAhead: Long, colorTag: String) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var daysText by remember { mutableStateOf("30") }
  var selectedTag by remember { mutableStateOf("INDIGO") }
  val tags = listOf("INDIGO", "EMERALD", "AMBER", "CORAL")

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("New Countdown") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it.take(80) },
          label = { Text("Event name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = daysText,
          onValueChange = { daysText = it.filter { ch -> ch.isDigit() }.take(5) },
          label = { Text("Days from today") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          tags.forEach { tag ->
            val color = accentColorForTag(tag)
            Surface(
              shape = CircleShape,
              color = color,
              border = if (selectedTag == tag) BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface) else null,
              modifier = Modifier
                .size(48.dp)
                .padding(8.dp)
                .clickable { selectedTag = tag },
            ) {}
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val days = daysText.toLongOrNull() ?: 1L
          onConfirm(title.trim(), days.coerceIn(0L, 36500L), selectedTag)
        },
        enabled = title.isNotBlank(),
      ) { Text("Save") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
