package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.screens.tools.CalculatorTool
import com.example.ui.screens.tools.ColorStudioTool
import com.example.ui.screens.tools.ConverterTool
import com.example.ui.screens.tools.PasswordAndRandomTool
import com.example.ui.screens.tools.SensorsTool
import com.example.ui.screens.tools.TallyAndBreathTool
import com.example.ui.screens.tools.TimerAndStopwatchTool
import com.example.ui.screens.tools.TipSplitTool
import com.example.ui.screens.tools.WorldClockAndDateTool
import com.example.ui.theme.OmniAmber
import com.example.ui.theme.OmniCoral
import com.example.ui.theme.OmniCyan
import com.example.ui.theme.OmniEmerald
import com.example.ui.theme.OmniIndigoBright

private data class ToolDescriptor(
  val id: String,
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val accent: Color,
)

private val omniTools = listOf(
  ToolDescriptor("calculator", "Calculator", "Scientific & history", Icons.Rounded.Calculate, OmniIndigoBright),
  ToolDescriptor("converter", "Unit Converter", "7 measurement types", Icons.Rounded.SwapHoriz, OmniCyan),
  ToolDescriptor("timer", "Timer & Chrono", "Focus timer & laps", Icons.Rounded.Timer, OmniAmber),
  ToolDescriptor("clock", "World Clock", "Zones & date calc", Icons.Rounded.Public, Color(0xFF38BDF8)),
  ToolDescriptor("password", "Password & Dice", "Secure gen & random", Icons.Rounded.Key, OmniEmerald),
  ToolDescriptor("tip", "Tip & Split", "Fast bill splitter", Icons.Rounded.ReceiptLong, OmniCoral),
  ToolDescriptor("color", "Color Studio", "RGB, HEX & harmony", Icons.Rounded.Palette, Color(0xFFFB923C)),
  ToolDescriptor("sensors", "Level & Compass", "Live device sensors", Icons.Rounded.Explore, Color(0xFFA78BFA)),
  ToolDescriptor("breath", "Tally & Breath", "Counter & calm pacer", Icons.Rounded.SelfImprovement, OmniEmerald),
)

@Composable
fun ToolboxScreen(
  activeToolId: String?,
  onSelectTool: (String?) -> Unit,
  currencySymbol: String,
  tallyCount: Int,
  onTallyChange: (Int) -> Unit,
) {
  if (activeToolId != null) {
    BackHandler { onSelectTool(null) }
    val active = omniTools.firstOrNull { it.id == activeToolId }
    Column(modifier = Modifier.fillMaxSize()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = { onSelectTool(null) },
          modifier = Modifier.testTag("tool_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to tools")
        }
        Text(
          text = active?.title ?: "Tool",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Box(modifier = Modifier.weight(1f)) {
        when (activeToolId) {
          "calculator" -> CalculatorTool()
          "converter" -> ConverterTool()
          "timer" -> TimerAndStopwatchTool()
          "clock" -> WorldClockAndDateTool()
          "password" -> PasswordAndRandomTool()
          "tip" -> TipSplitTool(currencySymbol)
          "color" -> ColorStudioTool()
          "sensors" -> SensorsTool()
          "breath" -> TallyAndBreathTool(tallyCount, onTallyChange)
        }
      }
    }
    return
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .widthIn(max = 760.dp)
        .fillMaxSize(),
    ) {
      Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 10.dp)) {
        Text(
          text = "Toolbox",
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Instant offline utilities, zero clutter",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(omniTools, key = { it.id }) { tool ->
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onSelectTool(tool.id) }
              .testTag("tool_card_${tool.id}"),
          ) {
            Column(modifier = Modifier.padding(18.dp)) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = tool.accent.copy(alpha = 0.16f),
                modifier = Modifier.size(44.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = tool.icon,
                    contentDescription = null,
                    tint = tool.accent,
                    modifier = Modifier.size(22.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = tool.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = tool.subtitle,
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
