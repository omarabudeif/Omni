package com.example.ui.screens.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OmniCyan
import java.text.DecimalFormat

private data class UnitDef(val label: String, val toBase: Double)
private data class UnitCategory(val name: String, val units: List<UnitDef>)

private val unitCategories = listOf(
  UnitCategory(
    "Length",
    listOf(
      UnitDef("m", 1.0),
      UnitDef("km", 1000.0),
      UnitDef("cm", 0.01),
      UnitDef("mm", 0.001),
      UnitDef("mi", 1609.344),
      UnitDef("ft", 0.3048),
      UnitDef("in", 0.0254),
      UnitDef("yd", 0.9144),
    ),
  ),
  UnitCategory(
    "Weight",
    listOf(
      UnitDef("kg", 1.0),
      UnitDef("g", 0.001),
      UnitDef("mg", 1e-6),
      UnitDef("lb", 0.45359237),
      UnitDef("oz", 0.028349523),
      UnitDef("st", 6.35029318),
    ),
  ),
  UnitCategory(
    "Temp",
    listOf(
      UnitDef("°C", 1.0),
      UnitDef("°F", 1.0),
      UnitDef("K", 1.0),
    ),
  ),
  UnitCategory(
    "Speed",
    listOf(
      UnitDef("m/s", 1.0),
      UnitDef("km/h", 1.0 / 3.6),
      UnitDef("mph", 0.44704),
      UnitDef("knot", 0.514444),
    ),
  ),
  UnitCategory(
    "Volume",
    listOf(
      UnitDef("L", 1.0),
      UnitDef("mL", 0.001),
      UnitDef("gal", 3.785411784),
      UnitDef("cup", 0.2365882365),
      UnitDef("fl oz", 0.0295735296),
    ),
  ),
  UnitCategory(
    "Data",
    listOf(
      UnitDef("B", 1.0),
      UnitDef("KB", 1024.0),
      UnitDef("MB", 1024.0 * 1024.0),
      UnitDef("GB", 1024.0 * 1024.0 * 1024.0),
      UnitDef("TB", 1024.0 * 1024.0 * 1024.0 * 1024.0),
    ),
  ),
  UnitCategory(
    "Time",
    listOf(
      UnitDef("sec", 1.0),
      UnitDef("min", 60.0),
      UnitDef("hr", 3600.0),
      UnitDef("day", 86400.0),
      UnitDef("wk", 604800.0),
    ),
  ),
)

private fun convertValue(catName: String, value: Double, from: UnitDef, to: UnitDef): Double {
  if (catName != "Temp") {
    return (value * from.toBase) / to.toBase
  }
  val celsius = when (from.label) {
    "°F" -> (value - 32.0) * 5.0 / 9.0
    "K" -> value - 273.15
    else -> value
  }
  return when (to.label) {
    "°F" -> celsius * 9.0 / 5.0 + 32.0
    "K" -> celsius + 273.15
    else -> celsius
  }
}

@Composable
fun ConverterTool() {
  var categoryIdx by remember { mutableIntStateOf(0) }
  val category = unitCategories[categoryIdx]
  var fromIdx by remember(categoryIdx) { mutableIntStateOf(0) }
  var toIdx by remember(categoryIdx) { mutableIntStateOf(if (category.units.size > 1) 1 else 0) }
  var inputText by remember { mutableStateOf("1") }

  val df = remember { DecimalFormat("0.######") }
  val inputValue = inputText.toDoubleOrNull()
  val converted = if (inputValue != null) {
    df.format(convertValue(category.name, inputValue, category.units[fromIdx], category.units[toIdx]))
  } else "—"

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        unitCategories.forEachIndexed { idx, cat ->
          FilterChip(
            selected = categoryIdx == idx,
            onClick = { categoryIdx = idx },
            label = { Text(cat.name) },
          )
        }
      }

      // From card
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("From", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
          OutlinedTextField(
            value = inputText,
            onValueChange = { raw ->
              inputText = raw.filter { it.isDigit() || it == '.' || it == '-' }.take(16)
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          )
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            category.units.forEachIndexed { idx, unit ->
              FilterChip(
                selected = fromIdx == idx,
                onClick = { fromIdx = idx },
                label = { Text(unit.label) },
              )
            }
          }
        }
      }

      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        FilledTonalIconButton(
          onClick = {
            val tmp = fromIdx
            fromIdx = toIdx
            toIdx = tmp
          },
        ) {
          Icon(Icons.Rounded.SwapVert, contentDescription = "Swap units", tint = OmniCyan)
        }
      }

      // To card
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = OmniCyan.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, OmniCyan.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("To", style = MaterialTheme.typography.labelLarge, color = OmniCyan)
          Text(
            text = "$converted ${category.units[toIdx].label}",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            category.units.forEachIndexed { idx, unit ->
              FilterChip(
                selected = toIdx == idx,
                onClick = { toIdx = idx },
                label = { Text(unit.label) },
              )
            }
          }
        }
      }

      // Reference Table
      if (inputValue != null) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("All ${category.name} Equivalents", style = MaterialTheme.typography.titleSmall)
            category.units.forEach { target ->
              val res = df.format(convertValue(category.name, inputValue, category.units[fromIdx], target))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(target.label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(res, fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.bodyMedium)
              }
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
