package com.example.ui.screens.life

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OmniRepository
import com.example.model.HabitIconKey
import com.example.model.OmniHabit
import com.example.model.OmniTransaction
import com.example.model.TransactionType
import com.example.model.UiState
import com.example.ui.components.OmniEmptyState
import com.example.ui.components.OmniErrorBanner
import com.example.ui.components.formatMoney
import com.example.ui.components.habitIconForKey
import com.example.ui.theme.OmniAmber
import com.example.ui.theme.OmniCoral
import com.example.ui.theme.OmniEmerald
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.accentColorForTag

@Composable
fun HabitsTabContent(
  state: UiState<List<OmniHabit>>,
  onToggleToday: (OmniHabit) -> Unit,
  onDeleteHabit: (String) -> Unit,
) {
  val todayIso = remember { OmniRepository.todayDateString() }
  when (state) {
    is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    is UiState.Error -> OmniErrorBanner(state.message, Modifier.padding(20.dp))
    is UiState.Success -> {
      val habits = state.data
      val completedToday = habits.count { it.lastCompletedDate == todayIso }
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (habits.isNotEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(22.dp),
              color = MaterialTheme.colorScheme.surfaceContainerHigh,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(18.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text("Today's Rhythm", style = MaterialTheme.typography.titleMedium)
                  Text(
                    "$completedToday / ${habits.size} done",
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    color = OmniEmerald,
                  )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                  progress = { if (habits.isEmpty()) 0f else completedToday.toFloat() / habits.size },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50)),
                  color = OmniEmerald,
                  trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
              }
            }
          }
        }
        if (habits.isEmpty()) {
          item {
            OmniEmptyState(
              icon = Icons.Rounded.LocalFireDepartment,
              title = stringResource(R.string.empty_habits_title),
              subtitle = stringResource(R.string.empty_habits_subtitle),
              accent = OmniEmerald,
            )
          }
        } else {
          items(habits, key = { it.id }) { habit ->
            val accent = accentColorForTag(habit.colorTag)
            val doneToday = habit.lastCompletedDate == todayIso
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = if (doneToday) accent.copy(alpha = 0.14f)
              else MaterialTheme.colorScheme.surfaceContainer,
              border = BorderStroke(
                1.dp,
                if (doneToday) accent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
              ),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleToday(habit) },
            ) {
              Row(
                modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = CircleShape,
                  color = if (doneToday) accent else accent.copy(alpha = 0.16f),
                  modifier = Modifier.size(48.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = if (doneToday) Icons.Rounded.Check else habitIconForKey(habit.iconKey),
                      contentDescription = null,
                      tint = if (doneToday) Color.White else accent,
                    )
                  }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = habit.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.LocalFireDepartment,
                      contentDescription = null,
                      tint = OmniAmber,
                      modifier = Modifier.size(14.dp),
                    )
                    Text(
                      text = "${habit.streakCount}d streak · Best ${habit.bestStreak}d",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                IconButton(onClick = { onDeleteHabit(habit.id) }) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete habit",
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
fun BudgetTabContent(
  currencySymbol: String,
  state: UiState<List<OmniTransaction>>,
  onDeleteTransaction: (String) -> Unit,
) {
  when (state) {
    is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    is UiState.Error -> OmniErrorBanner(state.message, Modifier.padding(20.dp))
    is UiState.Success -> {
      val txs = state.data
      val income = txs.filter { TransactionType.fromRaw(it.type) == TransactionType.INCOME }.sumOf { it.amount }
      val expense = txs.filter { TransactionType.fromRaw(it.type) == TransactionType.EXPENSE }.sumOf { it.amount }
      val balance = income - expense
      val byCategory = txs
        .filter { TransactionType.fromRaw(it.type) == TransactionType.EXPENSE }
        .groupBy { it.category }
        .mapValues { (_, list) -> list.sumOf { it.amount } }
        .entries
        .sortedByDescending { it.value }
        .take(4)

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(20.dp)) {
              Text(
                text = "Net Balance",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = formatMoney(balance, currencySymbol),
                style = MaterialTheme.typography.displayMedium,
                color = if (balance >= 0) OmniEmerald else OmniCoral,
              )
              Spacer(modifier = Modifier.height(16.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryChip(
                  icon = Icons.Rounded.ArrowDownward,
                  color = OmniEmerald,
                  label = "Income",
                  amount = formatMoney(income, currencySymbol),
                  modifier = Modifier.weight(1f),
                )
                SummaryChip(
                  icon = Icons.Rounded.ArrowUpward,
                  color = OmniCoral,
                  label = "Spent",
                  amount = formatMoney(expense, currencySymbol),
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }

        if (byCategory.isNotEmpty() && expense > 0) {
          item {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text("Top Categories", style = MaterialTheme.typography.titleMedium)
                byCategory.forEach { (cat, sum) ->
                  val ratio = (sum / expense).toFloat().coerceIn(0f, 1f)
                  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Text(cat, style = MaterialTheme.typography.bodyMedium)
                      Text(
                        "${formatMoney(sum, currencySymbol)} (${(ratio * 100).toInt()}%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    LinearProgressIndicator(
                      progress = { ratio },
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                      color = OmniCoral,
                      trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }

        if (txs.isEmpty()) {
          item {
            OmniEmptyState(
              icon = Icons.Rounded.AccountBalanceWallet,
              title = stringResource(R.string.empty_budget_title),
              subtitle = stringResource(R.string.empty_budget_subtitle),
              accent = OmniEmerald,
            )
          }
        } else {
          items(txs, key = { it.id }) { tx ->
            val isIncome = TransactionType.fromRaw(tx.type) == TransactionType.INCOME
            val accent = if (isIncome) OmniEmerald else OmniCoral
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = if (isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = tx.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "${tx.category} · ${tx.dateLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Text(
                  text = (if (isIncome) "+" else "-") + formatMoney(tx.amount, currencySymbol),
                  fontFamily = SpaceGroteskFamily,
                  fontWeight = FontWeight.Bold,
                  color = accent,
                )
                IconButton(onClick = { onDeleteTransaction(tx.id) }) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete entry",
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
private fun SummaryChip(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  color: Color,
  label: String,
  amount: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = color.copy(alpha = 0.12f),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
      Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
        Text(
          amount,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun AddHabitDialog(
  onDismiss: () -> Unit,
  onSave: (title: String, iconKey: HabitIconKey, colorTag: String, targetPerWeek: Long) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var selectedIcon by remember { mutableStateOf(HabitIconKey.WATER) }
  var selectedTag by remember { mutableStateOf("EMERALD") }
  val tags = listOf("EMERALD", "INDIGO", "AMBER", "CORAL")

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("New Habit") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it.take(80) },
          label = { Text("Habit name (e.g. Drink 2L water)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          HabitIconKey.entries.forEach { key ->
            FilterChip(
              selected = selectedIcon == key,
              onClick = { selectedIcon = key },
              label = { Text(key.label) },
              leadingIcon = {
                Icon(habitIconForKey(key.name), contentDescription = null, modifier = Modifier.size(16.dp))
              },
            )
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          tags.forEach { tag ->
            Surface(
              shape = CircleShape,
              color = accentColorForTag(tag),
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
        onClick = { onSave(title.trim(), selectedIcon, selectedTag, 7L) },
        enabled = title.isNotBlank(),
      ) { Text("Create") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun AddTransactionDialog(
  currencySymbol: String,
  onDismiss: () -> Unit,
  onSave: (title: String, amount: Double, type: TransactionType, category: String) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var amountText by remember { mutableStateOf("") }
  var type by remember { mutableStateOf(TransactionType.EXPENSE) }
  val categories = if (type == TransactionType.EXPENSE) {
    listOf("Food", "Transport", "Housing", "Health", "Fun", "Other")
  } else {
    listOf("Salary", "Freelance", "Gift", "Other")
  }
  var category by remember(type) { mutableStateOf(categories.first()) }
  val parsedAmount = amountText.toDoubleOrNull()

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Log Entry") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TransactionType.entries.forEach { t ->
            FilterChip(
              selected = type == t,
              onClick = { type = t },
              label = { Text(t.label) },
            )
          }
        }
        OutlinedTextField(
          value = title,
          onValueChange = { title = it.take(80) },
          label = { Text("Description") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = amountText,
          onValueChange = { raw ->
            amountText = raw.filter { it.isDigit() || it == '.' }.take(12)
          },
          label = { Text("Amount ($currencySymbol)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          categories.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat) },
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (parsedAmount != null && parsedAmount > 0.0) {
            onSave(title.trim(), parsedAmount, type, category)
          }
        },
        enabled = title.isNotBlank() && parsedAmount != null && parsedAmount > 0.0 && parsedAmount <= 10_000_000.0,
      ) { Text("Save") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
