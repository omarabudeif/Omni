package com.example.ui.screens.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OmniAmber
import com.example.ui.theme.OmniEmerald
import com.example.ui.theme.OmniIndigoBright
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun TimerAndStopwatchTool() {
  var tab by remember { mutableIntStateOf(0) }
  Column(modifier = Modifier.fillMaxSize()) {
    PrimaryTabRow(selectedTabIndex = tab) {
      Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Focus Timer") })
      Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Stopwatch") })
    }
    if (tab == 0) FocusTimerView() else StopwatchView()
  }
}

@Composable
private fun FocusTimerView() {
  var totalSeconds by remember { mutableLongStateOf(25 * 60L) }
  var remainingSeconds by remember { mutableLongStateOf(25 * 60L) }
  var running by remember { mutableStateOf(false) }

  LaunchedEffect(running) {
    while (running && remainingSeconds > 0L) {
      delay(1000L)
      remainingSeconds = (remainingSeconds - 1L).coerceAtLeast(0L)
      if (remainingSeconds == 0L) running = false
    }
  }

  val progress = if (totalSeconds > 0L) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f
  val mins = remainingSeconds / 60L
  val secs = remainingSeconds % 60L
  val trackColor = MaterialTheme.colorScheme.surfaceVariant
  val arcColor = if (remainingSeconds == 0L) OmniEmerald else OmniAmber

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .widthIn(max = 520.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(5, 15, 25, 45).forEach { m ->
          FilterChip(
            selected = totalSeconds == m * 60L && !running,
            onClick = {
              running = false
              totalSeconds = m * 60L
              remainingSeconds = m * 60L
            },
            label = { Text("${m}m") },
          )
        }
      }

      Box(contentAlignment = Alignment.Center, modifier = Modifier.size(250.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
          drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = stroke,
          )
          drawArc(
            color = arcColor,
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            style = stroke,
          )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = String.format(Locale.US, "%02d:%02d", mins, secs),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = when {
              remainingSeconds == 0L -> "Complete!"
              running -> "Focusing…"
              else -> "Ready"
            },
            style = MaterialTheme.typography.labelLarge,
            color = arcColor,
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
          onClick = {
            if (remainingSeconds == 0L) remainingSeconds = totalSeconds
            running = !running
          },
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.height(52.dp),
        ) {
          Icon(
            imageVector = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = null,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (running) "Pause" else "Start")
        }
        OutlinedButton(
          onClick = {
            running = false
            remainingSeconds = totalSeconds
          },
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.height(52.dp),
        ) {
          Icon(Icons.Rounded.Refresh, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Reset")
        }
      }
    }
  }
}

@Composable
private fun StopwatchView() {
  var elapsedMs by remember { mutableLongStateOf(0L) }
  var running by remember { mutableStateOf(false) }
  val laps = remember { mutableStateListOf<Long>() }

  LaunchedEffect(running) {
    val startMark = System.currentTimeMillis() - elapsedMs
    while (running) {
      elapsedMs = System.currentTimeMillis() - startMark
      delay(33L)
    }
  }

  fun formatMs(ms: Long): String {
    val minutes = (ms / 60000L)
    val seconds = (ms / 1000L) % 60L
    val centis = (ms / 10L) % 100L
    return String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, centis)
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .widthIn(max = 520.dp)
        .fillMaxSize()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = formatMs(elapsedMs),
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.displayLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
          onClick = { running = !running },
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.height(52.dp),
        ) {
          Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (running) "Pause" else "Start")
        }
        OutlinedButton(
          onClick = {
            if (running) laps.add(0, elapsedMs)
            else {
              elapsedMs = 0L
              laps.clear()
            }
          },
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.height(52.dp),
        ) {
          Icon(if (running) Icons.Rounded.Flag else Icons.Rounded.Refresh, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (running) "Lap" else "Reset")
        }
      }
      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        itemsIndexed(laps) { idx, lapMs ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text("Lap ${laps.size - idx}", style = MaterialTheme.typography.titleSmall)
              Text(
                formatMs(lapMs),
                fontFamily = JetBrainsMonoFamily,
                color = OmniIndigoBright,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun WorldClockAndDateTool() {
  var nowInstant by remember { mutableStateOf(Instant.now()) }
  var addDays by remember { mutableIntStateOf(30) }
  LaunchedEffect(Unit) {
    while (true) {
      nowInstant = Instant.now()
      delay(1000L)
    }
  }

  val zones = remember {
    listOf(
      "Local" to ZoneId.systemDefault().id,
      "New York" to "America/New_York",
      "London" to "Europe/London",
      "Cairo" to "Africa/Cairo",
      "Dubai" to "Asia/Dubai",
      "Tokyo" to "Asia/Tokyo",
      "Sydney" to "Australia/Sydney",
    )
  }
  val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm:ss", Locale.US) }
  val dayFmt = remember { DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US) }
  val targetDate = LocalDate.now().plusDays(addDays.toLong())
  val daysToNewYear = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.of(LocalDate.now().year + 1, 1, 1))

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("World Clocks", style = MaterialTheme.typography.titleLarge)
      zones.forEach { (city, zoneId) ->
        val zdt = nowInstant.atZone(ZoneId.of(zoneId))
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(city, style = MaterialTheme.typography.titleMedium)
              Text(
                zdt.format(dayFmt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              zdt.format(timeFmt),
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.titleLarge,
              color = OmniIndigoBright,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      Text("Date Offset Calculator", style = MaterialTheme.typography.titleLarge)
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "$addDays days from today",
            style = MaterialTheme.typography.titleMedium,
          )
          Text(
            text = targetDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.US)),
            fontFamily = JetBrainsMonoFamily,
            color = OmniEmerald,
            style = MaterialTheme.typography.titleLarge,
          )
          Slider(
            value = addDays.toFloat(),
            onValueChange = { addDays = it.toInt() },
            valueRange = -365f..365f,
          )
          Text(
            text = "$daysToNewYear days remaining until ${LocalDate.now().year + 1}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}
