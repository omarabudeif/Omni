package com.example.ui.screens.tools

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OmniCoral
import com.example.ui.theme.OmniEmerald
import com.example.ui.theme.OmniIndigoBright
import java.util.Locale
import kotlin.math.abs

@Composable
fun SensorsTool() {
  val context = LocalContext.current
  var pitchDeg by remember { mutableFloatStateOf(0f) }
  var rollDeg by remember { mutableFloatStateOf(0f) }
  var azimuthDeg by remember { mutableFloatStateOf(0f) }
  var hasAccel by remember { mutableStateOf(false) }
  var hasMag by remember { mutableStateOf(false) }

  DisposableEffect(context) {
    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    val displayManager = context.getSystemService(DisplayManager::class.java)
    val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    val mag = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    hasAccel = accel != null
    hasMag = mag != null

    val gravity = FloatArray(3)
    val geomagnetic = FloatArray(3)
    val rMatrix = FloatArray(9)
    val remappedMatrix = FloatArray(9)
    val orientation = FloatArray(3)

    val listener = object : SensorEventListener {
      override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
          Sensor.TYPE_ACCELEROMETER -> {
            System.arraycopy(event.values, 0, gravity, 0, 3)
            val gx = gravity[0]
            val gy = gravity[1]
            val gz = gravity[2]
            rollDeg = Math.toDegrees(kotlin.math.atan2(gx.toDouble(), gz.toDouble())).toFloat()
            pitchDeg = Math.toDegrees(kotlin.math.atan2(gy.toDouble(), gz.toDouble())).toFloat()
          }
          Sensor.TYPE_MAGNETIC_FIELD -> {
            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
          }
        }
        if (hasAccel && hasMag && SensorManager.getRotationMatrix(rMatrix, null, gravity, geomagnetic)) {
          val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
          val (axisX, axisY) = when (rotation) {
            Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
            Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
            Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
            else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
          }
          SensorManager.remapCoordinateSystem(rMatrix, axisX, axisY, remappedMatrix)
          SensorManager.getOrientation(remappedMatrix, orientation)
          val rawDeg = Math.toDegrees(orientation[0].toDouble()).toFloat()
          azimuthDeg = ((rawDeg + 360f) % 360f)
        }
      }

      override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    if (accel != null) sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
    if (mag != null) sensorManager.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)

    onDispose {
      sensorManager.unregisterListener(listener)
    }
  }

  val isLevel = abs(rollDeg) < 2f && abs(pitchDeg) < 2f
  val levelColor = if (isLevel) OmniEmerald else OmniIndigoBright
  val cardinal = when (azimuthDeg) {
    in 337.5f..360f, in 0f..22.5f -> "N"
    in 22.5f..67.5f -> "NE"
    in 67.5f..112.5f -> "E"
    in 112.5f..157.5f -> "SE"
    in 157.5f..202.5f -> "S"
    in 202.5f..247.5f -> "SW"
    in 247.5f..292.5f -> "W"
    else -> "NW"
  }
  val ringColor = MaterialTheme.colorScheme.outlineVariant

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Spirit Level Card
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, levelColor.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text("Spirit Level", style = MaterialTheme.typography.titleLarge)
          Box(modifier = Modifier.size(190.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val radius = size.minDimension / 2f - 8.dp.toPx()
              val center = Offset(size.width / 2f, size.height / 2f)
              drawCircle(color = ringColor, radius = radius, center = center, style = Stroke(2.dp.toPx()))
              drawCircle(color = ringColor.copy(alpha = 0.6f), radius = radius * 0.45f, center = center, style = Stroke(1.5.dp.toPx()))
              drawLine(ringColor, Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), 1.dp.toPx())
              drawLine(ringColor, Offset(center.x, center.y - radius), Offset(center.x, center.y + radius), 1.dp.toPx())
              val maxOffset = radius * 0.72f
              val bx = (rollDeg / 45f).coerceIn(-1f, 1f) * maxOffset
              val by = (pitchDeg / 45f).coerceIn(-1f, 1f) * maxOffset
              drawCircle(color = levelColor, radius = 18.dp.toPx(), center = Offset(center.x - bx, center.y + by))
            }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Text(
              String.format(Locale.US, "Roll %.1f°", rollDeg),
              fontFamily = JetBrainsMonoFamily,
              color = levelColor,
            )
            Text(
              String.format(Locale.US, "Pitch %.1f°", pitchDeg),
              fontFamily = JetBrainsMonoFamily,
              color = levelColor,
            )
          }
          if (!hasAccel) {
            Text(
              "Accelerometer unavailable on this device.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Compass Card
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text("Compass", style = MaterialTheme.typography.titleLarge)
          Box(modifier = Modifier.size(180.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val radius = size.minDimension / 2f - 8.dp.toPx()
              val center = Offset(size.width / 2f, size.height / 2f)
              drawCircle(color = ringColor, radius = radius, center = center, style = Stroke(3.dp.toPx()))
              rotate(degrees = -azimuthDeg, pivot = center) {
                drawLine(
                  color = OmniCoral,
                  start = center,
                  end = Offset(center.x, center.y - radius + 14.dp.toPx()),
                  strokeWidth = 6.dp.toPx(),
                  cap = StrokeCap.Round,
                )
                drawLine(
                  color = OmniIndigoBright.copy(alpha = 0.5f),
                  start = center,
                  end = Offset(center.x, center.y + radius - 22.dp.toPx()),
                  strokeWidth = 4.dp.toPx(),
                  cap = StrokeCap.Round,
                )
              }
              drawCircle(color = OmniCoral, radius = 6.dp.toPx(), center = center)
            }
          }
          Text(
            text = "${azimuthDeg.toInt()}° $cardinal",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineMedium,
          )
          if (!hasMag) {
            Text(
              "Magnetometer unavailable on this device.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
