package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val TacticalDarkColorScheme = darkColorScheme(
  primary = SolarAmber,
  onPrimary = OnSolarAmber,
  primaryContainer = SolarAmberContainer,
  onPrimaryContainer = SolarAmberLight,
  secondary = CyberCyan,
  onSecondary = OnCyberCyan,
  secondaryContainer = CyberCyanContainer,
  onSecondaryContainer = CyberCyan,
  tertiary = GoldCrest,
  onTertiary = ObsidianBg,
  tertiaryContainer = GoldCrestContainer,
  onTertiaryContainer = GoldCrest,
  background = ObsidianBg,
  onBackground = TextPrimary,
  surface = ObsidianSurface,
  onSurface = TextPrimary,
  surfaceVariant = ObsidianSurfaceHigh,
  onSurfaceVariant = TextSecondary,
  surfaceContainerLowest = ObsidianBg,
  surfaceContainerLow = ObsidianSurface,
  surfaceContainer = ObsidianSurfaceHigh,
  surfaceContainerHigh = ObsidianSurfaceHighest,
  surfaceContainerHighest = ObsidianSurfaceHighest,
  outline = ObsidianOutline,
  outlineVariant = ObsidianOutlineSubtle,
  error = DangerCoral,
  onError = ObsidianBg,
  errorContainer = DangerCoralContainer,
  onErrorContainer = DangerCoral,
)

private val TacticalShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AimLabTheme(
  content: @Composable () -> Unit,
) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      val controller = WindowCompat.getInsetsController(window, view)
      controller.isAppearanceLightStatusBars = false
      controller.isAppearanceLightNavigationBars = false
    }
  }

  MaterialTheme(
    colorScheme = TacticalDarkColorScheme,
    typography = AppTypography,
    shapes = TacticalShapes,
    content = content,
  )
}
