package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode {
  SYSTEM,
  DARK,
  LIGHT,
}

private val DarkColors = darkColorScheme(
  primary = OmniIndigoBright,
  onPrimary = Color(0xFF0E1020),
  primaryContainer = Color(0xFF23265A),
  onPrimaryContainer = Color(0xFFE0E7FF),
  secondary = OmniEmeraldSoft,
  onSecondary = Color(0xFF052E1F),
  secondaryContainer = Color(0xFF0E3328),
  onSecondaryContainer = Color(0xFFA7F3D0),
  tertiary = OmniAmberSoft,
  onTertiary = Color(0xFF2A1B02),
  tertiaryContainer = Color(0xFF3A2909),
  onTertiaryContainer = Color(0xFFFDE68A),
  error = OmniCoralSoft,
  onError = Color(0xFF2F050D),
  errorContainer = Color(0xFF4C111E),
  onErrorContainer = Color(0xFFFECDD3),
  background = DarkBackground,
  onBackground = DarkOnSurface,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  surfaceContainerLowest = Color(0xFF080A0E),
  surfaceContainerLow = DarkSurfaceContainerLow,
  surfaceContainer = DarkSurfaceContainer,
  surfaceContainerHigh = DarkSurfaceContainerHigh,
  surfaceContainerHighest = DarkSurfaceContainerHighest,
  outline = DarkOutline,
  outlineVariant = DarkOutlineVariant,
)

private val LightColors = lightColorScheme(
  primary = OmniIndigo,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFE0E7FF),
  onPrimaryContainer = Color(0xFF1E1B4B),
  secondary = OmniEmerald,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFD1FAE5),
  onSecondaryContainer = Color(0xFF064E3B),
  tertiary = OmniAmber,
  onTertiary = Color(0xFF1F1602),
  tertiaryContainer = Color(0xFFFEF3C7),
  onTertiaryContainer = Color(0xFF78350F),
  error = OmniCoral,
  onError = Color.White,
  errorContainer = Color(0xFFFFE4E6),
  onErrorContainer = Color(0xFF881337),
  background = LightBackground,
  onBackground = LightOnSurface,
  surface = LightSurface,
  onSurface = LightOnSurface,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  surfaceContainerLowest = Color.White,
  surfaceContainerLow = LightSurfaceContainerLow,
  surfaceContainer = LightSurfaceContainer,
  surfaceContainerHigh = LightSurfaceContainerHigh,
  surfaceContainerHighest = LightSurfaceContainerHighest,
  outline = LightOutline,
  outlineVariant = LightOutlineVariant,
)

val OmniShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun OmniTheme(
  themeMode: ThemeMode = ThemeMode.DARK,
  content: @Composable () -> Unit,
) {
  val darkTheme = when (themeMode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
  }
  val colorScheme = if (darkTheme) DarkColors else LightColors
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).apply {
          isAppearanceLightStatusBars = !darkTheme
          isAppearanceLightNavigationBars = !darkTheme
        }
      }
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = OmniTypography,
    shapes = OmniShapes,
    content = content,
  )
}

fun accentColorForTag(tag: String): Color = when (tag.uppercase()) {
  "INDIGO" -> OmniIndigo
  "EMERALD" -> OmniEmerald
  "AMBER" -> OmniAmber
  "CORAL" -> OmniCoral
  "CYAN" -> OmniCyan
  else -> OmniSlate
}
