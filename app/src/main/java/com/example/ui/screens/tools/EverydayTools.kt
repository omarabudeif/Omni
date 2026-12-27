package com.example.ui.screens.tools

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.formatMoney
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OmniAmber
import com.example.ui.theme.OmniCoral
import com.example.ui.theme.OmniCyan
import com.example.ui.theme.OmniEmerald
import com.example.ui.theme.OmniIndigoBright
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.delay
import java.security.SecureRandom
import java.util.Locale

private fun copyToClipboard(context: Context, label: String, text: String) {
  val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  cm.setPrimaryClip(ClipData.newPlainText(label, text))
  Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
}

@Composable
fun PasswordAndRandomTool() {
  val context = LocalContext.current
  val secureRandom = remember { SecureRandom() }
  var length by remember { mutableIntStateOf(16) }
  var useUpper by remember { mutableStateOf(true) }
  var useDigits by remember { mutableStateOf(true) }
  var useSymbols by remember { mutableStateOf(true) }

  fun generate(): String {
    val pool = buildString {
      append("abcdefghijklmnopqrstuvwxyz")
      if (useUpper) append("ABCDEFGHIJKLMNOPQRSTUVWXYZ")
      if (useDigits) append("0123456789")
      if (useSymbols) append("!@#$%^&*()-_=+[]{}?")
    }
    return buildString {
      repeat(length) { append(pool[secureRandom.nextInt(pool.length)]) }
    }
  }

  var password by remember { mutableStateOf(generate()) }
  var coinResult by remember { mutableStateOf("Heads") }
  var diceResult by remember { mutableIntStateOf(6) }
  var randResult by remember { mutableIntStateOf(42) }

  val strength = remember(password, useUpper, useDigits, useSymbols) {
    var score = (password.length / 24f).coerceAtMost(0.55f)
    if (useUpper) score += 0.15f
    if (useDigits) score += 0.15f
    if (useSymbols) score += 0.15f
    score.coerceIn(0.1f, 1f)
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, OmniEmerald.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("Password Generator", style = MaterialTheme.typography.titleMedium)
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = password,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = OmniEmerald,
                modifier = Modifier.weight(1f),
              )
              IconButton(onClick = { copyToClipboard(context, "Password", password) }) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy password")
              }
            }
          }
          LinearProgressIndicator(
            progress = { strength },
            color = when {
              strength > 0.75f -> OmniEmerald
              strength > 0.5f -> OmniAmber
              else -> OmniCoral
            },
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(50)),
          )
          Text("Length: $length", style = MaterialTheme.typography.bodyMedium)
          Slider(
            value = length.toFloat(),
            onValueChange = { length = it.toInt() },
            valueRange = 8f..32f,
          )
          ToggleRow("Uppercase (A–Z)", useUpper) { useUpper = it }
          ToggleRow("Numbers (0–9)", useDigits) { useDigits = it }
          ToggleRow("Symbols (!@#…)", useSymbols) { useSymbols = it }
          Button(
            onClick = { password = generate() },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp),
          ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Generate New Password")
          }
        }
      }

      Text("Quick Randomizers", style = MaterialTheme.typography.titleLarge)
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        RandomTile("Coin", coinResult, OmniAmber, Modifier.weight(1f)) {
          coinResult = if (secureRandom.nextBoolean()) "Heads" else "Tails"
        }
        RandomTile("Dice", "$diceResult", OmniIndigoBright, Modifier.weight(1f)) {
          diceResult = secureRandom.nextInt(6) + 1
        }
        RandomTile("1–100", "$randResult", OmniCyan, Modifier.weight(1f)) {
          randResult = secureRandom.nextInt(100) + 1
        }
      }
    }
  }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, style = MaterialTheme.typography.bodyMedium)
    Switch(checked = checked, onCheckedChange = onChange)
  }
}

@Composable
private fun RandomTile(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
  onRoll: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
    modifier = modifier.clickable(onClick = onRoll),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 18.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(Icons.Rounded.Casino, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
      Text(
        value,
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleLarge,
        color = accent,
      )
      Text("Tap · $label", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
fun TipSplitTool(currencySymbol: String) {
  var billText by remember { mutableStateOf("84.50") }
  var tipPercent by remember { mutableIntStateOf(15) }
  var people by remember { mutableIntStateOf(2) }

  val bill = billText.toDoubleOrNull() ?: 0.0
  val tip = bill * tipPercent / 100.0
  val total = bill + tip
  val perPerson = if (people > 0) total / people else total

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = OmniCoral.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, OmniCoral.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
          Text("Per Person", style = MaterialTheme.typography.labelLarge, color = OmniCoral)
          Text(
            formatMoney(perPerson, currencySymbol),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            "Tip ${formatMoney(tip, currencySymbol)} · Total ${formatMoney(total, currencySymbol)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      OutlinedTextField(
        value = billText,
        onValueChange = { raw -> billText = raw.filter { it.isDigit() || it == '.' }.take(10) },
        label = { Text("Bill amount ($currencySymbol)") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Tip: $tipPercent%", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(10, 15, 18, 20, 25).forEach { pct ->
            FilterChip(selected = tipPercent == pct, onClick = { tipPercent = pct }, label = { Text("$pct%") })
          }
        }
        Slider(value = tipPercent.toFloat(), onValueChange = { tipPercent = it.toInt() }, valueRange = 0f..35f)
      }

      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Split between", style = MaterialTheme.typography.titleMedium)
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconButton(onClick = { if (people > 1) people-- }) {
              Icon(Icons.Rounded.Remove, contentDescription = "Fewer people")
            }
            Text("$people", style = MaterialTheme.typography.titleLarge, fontFamily = SpaceGroteskFamily)
            IconButton(onClick = { if (people < 50) people++ }) {
              Icon(Icons.Rounded.Add, contentDescription = "More people")
            }
          }
        }
      }
    }
  }
}

@Composable
fun ColorStudioTool() {
  val context = LocalContext.current
  var red by remember { mutableFloatStateOf(99f) }
  var green by remember { mutableFloatStateOf(102f) }
  var blue by remember { mutableFloatStateOf(241f) }
  val color = Color(red.toInt(), green.toInt(), blue.toInt())
  val hex = String.format(Locale.US, "#%06X", 0xFFFFFF and color.toArgb())
  val comp = Color(255 - red.toInt(), 255 - green.toInt(), 255 - blue.toInt())
  val compHex = String.format(Locale.US, "#%06X", 0xFFFFFF and comp.toArgb())

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = color,
        modifier = Modifier
          .fillMaxWidth()
          .height(150.dp)
          .clickable { copyToClipboard(context, "HEX", hex) },
      ) {
        Box(contentAlignment = Alignment.BottomStart, modifier = Modifier.padding(18.dp)) {
          Surface(shape = RoundedCornerShape(10.dp), color = Color.Black.copy(alpha = 0.45f)) {
            Text(
              "$hex  ·  Tap to copy",
              fontFamily = JetBrainsMonoFamily,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }
      }
      ColorSlider("Red", red, Color(0xFFF43F5E)) { red = it }
      ColorSlider("Green", green, Color(0xFF10B981)) { green = it }
      ColorSlider("Blue", blue, Color(0xFF6366F1)) { blue = it }

      Text("Complementary Harmony", style = MaterialTheme.typography.titleMedium)
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SwatchCard("Primary", hex, color, Modifier.weight(1f)) { copyToClipboard(context, "HEX", hex) }
        SwatchCard("Complement", compHex, comp, Modifier.weight(1f)) { copyToClipboard(context, "HEX", compHex) }
      }
    }
  }
}

@Composable
private fun ColorSlider(label: String, value: Float, tint: Color, onChange: (Float) -> Unit) {
  Column {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(label, style = MaterialTheme.typography.labelLarge)
      Text("${value.toInt()}", fontFamily = JetBrainsMonoFamily, color = tint)
    }
    Slider(value = value, onValueChange = onChange, valueRange = 0f..255f)
  }
}

@Composable
private fun SwatchCard(title: String, hex: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    modifier = modifier.clickable(onClick = onClick),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(color),
      )
      Text(title, style = MaterialTheme.typography.labelMedium)
      Text(hex, fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.bodySmall)
    }
  }
}

@Composable
fun TallyAndBreathTool(
  tallyCount: Int,
  onTallyChange: (Int) -> Unit,
) {
  var phaseIdx by remember { mutableIntStateOf(0) }
  var breathing by remember { mutableStateOf(false) }
  val phases = listOf("Inhale" to 1.0f, "Hold" to 1.0f, "Exhale" to 0.55f, "Hold" to 0.55f)
  LaunchedEffect(breathing) {
    while (breathing) {
      delay(4000L)
      phaseIdx = (phaseIdx + 1) % phases.size
    }
  }
  val orbScale by animateFloatAsState(
    targetValue = if (breathing) phases[phaseIdx].second else 0.7f,
    animationSpec = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
    label = "breath_orb",
  )

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Tally counter
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text("Persistent Tally Counter", style = MaterialTheme.typography.titleMedium)
          Text(
            "$tallyCount",
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.displayLarge,
            color = OmniIndigoBright,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { onTallyChange((tallyCount - 1).coerceAtLeast(0)) }) { Text("−1") }
            Button(onClick = { onTallyChange(tallyCount + 1) }) { Text("+1") }
            FilledTonalButton(onClick = { onTallyChange(tallyCount + 5) }) { Text("+5") }
            OutlinedButton(onClick = { onTallyChange(0) }) { Text("Reset") }
          }
        }
      }

      // Box breathing pacer
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, OmniEmerald.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Text("4–4–4–4 Box Breathing", style = MaterialTheme.typography.titleMedium)
          Box(contentAlignment = Alignment.Center, modifier = Modifier.size(160.dp)) {
            Box(
              modifier = Modifier
                .size(150.dp)
                .scale(orbScale)
                .clip(CircleShape)
                .background(OmniEmerald.copy(alpha = 0.25f)),
            )
            Text(
              text = if (breathing) phases[phaseIdx].first else "Ready",
              style = MaterialTheme.typography.titleLarge,
              color = OmniEmerald,
            )
          }
          Button(onClick = { breathing = !breathing }) {
            Text(if (breathing) "Stop Session" else "Begin Breathing")
          }
        }
      }
    }
  }
}
