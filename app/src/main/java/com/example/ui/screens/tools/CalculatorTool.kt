package com.example.ui.screens.tools

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OmniAmber
import com.example.ui.theme.OmniCoral
import com.example.ui.theme.OmniEmerald
import com.example.ui.theme.OmniIndigoBright
import java.text.DecimalFormat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

@Composable
fun CalculatorTool() {
  var expression by remember { mutableStateOf("") }
  var lastError by remember { mutableStateOf<String?>(null) }
  var showSci by remember { mutableStateOf(true) }
  val history = remember { mutableStateListOf<Pair<String, String>>() }

  val livePreview = remember(expression) {
    if (expression.isBlank()) ""
    else try {
      formatCalcResult(evaluateExpression(expression))
    } catch (_: Exception) {
      ""
    }
  }

  fun onKey(key: String) {
    lastError = null
    when (key) {
      "C" -> expression = ""
      "⌫" -> if (expression.isNotEmpty()) expression = expression.dropLast(1)
      "=" -> {
        if (expression.isNotBlank()) {
          try {
            val result = formatCalcResult(evaluateExpression(expression))
            history.add(0, expression to result)
            if (history.size > 15) history.removeAt(history.lastIndex)
            expression = result
          } catch (_: Exception) {
            lastError = "Invalid expression"
          }
        }
      }
      else -> expression += key
    }
  }

  val sciRows = listOf(
    listOf("sin(", "cos(", "tan(", "√(", "^"),
    listOf("ln(", "log(", "(", ")", "π"),
  )
  val mainRows = listOf(
    listOf("C", "⌫", "%", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "-"),
    listOf("1", "2", "3", "+"),
    listOf("0", ".", "e", "="),
  )

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Display + History
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f),
            reverseLayout = true,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            items(history) { (expr, res) ->
              Text(
                text = "$expr = $res",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { expression = res },
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End,
          ) {
            Text(
              text = expression.ifEmpty { "0" },
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.End,
              modifier = Modifier.testTag("calculator_display"),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = lastError ?: if (livePreview.isNotEmpty() && livePreview != expression) "= $livePreview" else " ",
              fontFamily = JetBrainsMonoFamily,
              style = MaterialTheme.typography.titleMedium,
              color = if (lastError != null) OmniCoral else OmniEmerald,
              textAlign = TextAlign.End,
            )
          }
        }
      }

      // Toggle sci bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          modifier = Modifier.clickable { showSci = !showSci },
        ) {
          Text(
            text = if (showSci) "Hide Scientific" else "Show Scientific",
            style = MaterialTheme.typography.labelLarge,
            color = OmniIndigoBright,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }

      if (showSci) {
        sciRows.forEach { row ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            row.forEach { key ->
              CalcKey(
                label = key.removeSuffix("("),
                bg = MaterialTheme.colorScheme.surfaceContainerHigh,
                fg = OmniIndigoBright,
                heightDp = 48,
                modifier = Modifier.weight(1f),
                onClick = { onKey(key) },
              )
            }
          }
        }
      }

      mainRows.forEach { row ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          row.forEach { key ->
            val (bg, fg) = when (key) {
              "=" -> OmniEmerald to Color.White
              "C" -> OmniCoral.copy(alpha = 0.2f) to OmniCoral
              "⌫", "%" -> MaterialTheme.colorScheme.surfaceContainerHighest to OmniAmber
              "÷", "×", "-", "+" -> OmniIndigoBright.copy(alpha = 0.2f) to OmniIndigoBright
              else -> MaterialTheme.colorScheme.surfaceContainer to MaterialTheme.colorScheme.onSurface
            }
            CalcKey(
              label = key,
              bg = bg,
              fg = fg,
              heightDp = 60,
              modifier = Modifier
                .weight(1f)
                .testTag("calc_key_$key"),
              onClick = { onKey(key) },
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(6.dp))
    }
  }
}

@Composable
private fun CalcKey(
  label: String,
  bg: Color,
  fg: Color,
  heightDp: Int,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = bg,
    modifier = modifier
      .height(heightDp.dp)
      .clickable(onClick = onClick),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.SemiBold,
        style = MaterialTheme.typography.titleLarge,
        color = fg,
      )
    }
  }
}

private fun formatCalcResult(value: Double): String {
  if (!value.isFinite()) throw IllegalArgumentException("Undefined")
  val cleaned = if (kotlin.math.abs(value) < 1e-12) 0.0 else value
  val df = DecimalFormat("0.##########")
  return df.format(cleaned)
}

/**
 * Recursive descent parser supporting + - * / ^ %, parentheses, π, e, sin, cos, tan (deg), √, ln, log.
 */
fun evaluateExpression(raw: String): Double {
  val expr = raw
    .replace("×", "*")
    .replace("÷", "/")
    .replace("π", PI.toString())
    .replace(" ", "")
  return object {
    var pos = -1
    var ch = 0

    fun nextChar() {
      pos++
      ch = if (pos < expr.length) expr[pos].code else -1
    }

    fun eat(charToEat: Int): Boolean {
      while (ch == ' '.code) nextChar()
      if (ch == charToEat) {
        nextChar()
        return true
      }
      return false
    }

    fun parse(): Double {
      nextChar()
      val x = parseExpression()
      if (pos < expr.length) throw IllegalArgumentException("Unexpected char: ${ch.toChar()}")
      return x
    }

    fun parseExpression(): Double {
      var x = parseTerm()
      while (true) {
        when {
          eat('+'.code) -> x += parseTerm()
          eat('-'.code) -> x -= parseTerm()
          else -> return x
        }
      }
    }

    fun parseTerm(): Double {
      var x = parseFactor()
      while (true) {
        when {
          eat('*'.code) -> x *= parseFactor()
          eat('/'.code) -> {
            val d = parseFactor()
            if (d == 0.0) throw ArithmeticException("Division by zero")
            x /= d
          }
          else -> return x
        }
      }
    }

    fun parseFactor(): Double {
      if (eat('+'.code)) return parseFactor()
      if (eat('-'.code)) return -parseFactor()
      var x: Double
      val startPos = pos
      when {
        eat('('.code) -> {
          x = parseExpression()
          eat(')'.code)
        }
        ch in '0'.code..'9'.code || ch == '.'.code -> {
          while (ch in '0'.code..'9'.code || ch == '.'.code) nextChar()
          x = expr.substring(startPos, pos).toDouble()
        }
        ch == '√'.code -> {
          nextChar()
          x = sqrt(parseFactor())
        }
        ch in 'a'.code..'z'.code -> {
          while (ch in 'a'.code..'z'.code) nextChar()
          val func = expr.substring(startPos, pos)
          x = if (func == "e") {
            Math.E
          } else {
            val arg = parseFactor()
            when (func) {
              "sqrt" -> sqrt(arg)
              "sin" -> sin(Math.toRadians(arg))
              "cos" -> cos(Math.toRadians(arg))
              "tan" -> tan(Math.toRadians(arg))
              "ln" -> ln(arg)
              "log" -> log10(arg)
              else -> throw IllegalArgumentException("Unknown function: $func")
            }
          }
        }
        else -> throw IllegalArgumentException("Unexpected char")
      }
      if (eat('%'.code)) x /= 100.0
      if (eat('^'.code)) x = x.pow(parseFactor())
      return x
    }
  }.parse()
}
