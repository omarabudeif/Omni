package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OmniAmber
import com.example.ui.theme.OmniCoral
import com.example.ui.theme.OmniCyan
import com.example.ui.theme.OmniEmerald
import com.example.ui.theme.OmniIndigoBright
import com.example.ui.theme.ThemeMode
import java.util.Locale

@Composable
fun MoreScreen(
  displayName: String,
  email: String,
  themeMode: ThemeMode,
  currencySymbol: String,
  onThemeChange: (ThemeMode) -> Unit,
  onCurrencyChange: (String) -> Unit,
  onSignOut: () -> Unit,
) {
  val context = LocalContext.current
  var torchOn by remember { mutableStateOf(false) }
  var torchStatus by remember { mutableStateOf<String?>(null) }

  val batteryPct = remember(context) {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    if (level >= 0 && scale > 0) (level * 100) / scale else -1
  }
  val storageFreeGb = remember {
    try {
      val stat = StatFs(Environment.getDataDirectory().path)
      stat.availableBytes / (1024.0 * 1024.0 * 1024.0)
    } catch (_: Exception) {
      0.0
    }
  }
  val hasFlash = remember(context) {
    context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)
  }

  fun toggleTorch() {
    if (!hasFlash) {
      torchStatus = "No flashlight detected on this device."
      return
    }
    try {
      val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
      val cameraId = cm.cameraIdList.firstOrNull { id ->
        cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
      }
      if (cameraId != null) {
        val next = !torchOn
        cm.setTorchMode(cameraId, next)
        torchOn = next
        torchStatus = null
      } else {
        torchStatus = "Flash hardware unavailable."
      }
    } catch (e: Exception) {
      torchStatus = e.localizedMessage ?: "Couldn't toggle flashlight."
    }
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .widthIn(max = 640.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text("More & System", style = MaterialTheme.typography.headlineLarge)

      // Account Card
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = OmniIndigoBright.copy(alpha = 0.18f),
            modifier = Modifier.size(48.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Person, contentDescription = null, tint = OmniIndigoBright)
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(displayName.ifBlank { "Omni Member" }, style = MaterialTheme.typography.titleMedium)
            Text(
              email.ifBlank { "Signed in with Google" },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Quick Torch Switch
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (torchOn) OmniAmber.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
          1.dp,
          if (torchOn) OmniAmber else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
        ),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { toggleTorch() }
          .testTag("flashlight_toggle"),
      ) {
        Row(
          modifier = Modifier.padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Icon(
            imageVector = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
            contentDescription = null,
            tint = if (torchOn) OmniAmber else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(28.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text("Flashlight", style = MaterialTheme.typography.titleMedium)
            Text(
              torchStatus ?: if (torchOn) "Torch is ON — tap to turn off" else "Tap to toggle rear flash",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Device Info Grid
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("Device Snapshot", style = MaterialTheme.typography.titleMedium)
          DeviceRow(Icons.Rounded.PhoneAndroid, "Model", "${Build.MANUFACTURER} ${Build.MODEL}", OmniIndigoBright)
          DeviceRow(Icons.Rounded.Memory, "Android", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})", OmniCyan)
          DeviceRow(
            Icons.Rounded.BatteryChargingFull,
            "Battery",
            if (batteryPct >= 0) "$batteryPct%" else "N/A",
            OmniEmerald,
          )
          DeviceRow(
            Icons.Rounded.Storage,
            "Free Storage",
            String.format(Locale.US, "%.1f GB", storageFreeGb),
            OmniAmber,
          )
        }
      }

      // Appearance
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = OmniIndigoBright)
            Text("Appearance", style = MaterialTheme.typography.titleMedium)
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
              FilterChip(
                selected = themeMode == mode,
                onClick = { onThemeChange(mode) },
                label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) },
              )
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text("Budget Currency", style = MaterialTheme.typography.titleSmall)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("$", "€", "£", "¥", "₹").forEach { sym ->
              FilterChip(
                selected = currencySymbol == sym,
                onClick = { onCurrencyChange(sym) },
                label = { Text(sym, fontWeight = FontWeight.Bold) },
              )
            }
          }
        }
      }

      OutlinedButton(
        onClick = onSignOut,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = OmniCoral),
        border = BorderStroke(1.dp, OmniCoral.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("sign_out_button"),
      ) {
        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Sign out")
      }
      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}

@Composable
private fun DeviceRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  value: String,
  accent: androidx.compose.ui.graphics.Color,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
      Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Text(value, fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.bodyMedium)
  }
}
