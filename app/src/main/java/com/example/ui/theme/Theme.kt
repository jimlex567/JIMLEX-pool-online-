package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val JimlexDarkColorScheme = darkColorScheme(
  primary = EmeraldPrimary,
  onPrimary = ObsidianFelt,
  primaryContainer = EmeraldDeep,
  onPrimaryContainer = IvoryText,
  secondary = GoldPrimary,
  onSecondary = ObsidianFelt,
  secondaryContainer = GoldTintSurface,
  onSecondaryContainer = GoldLight,
  tertiary = EmeraldBright,
  onTertiary = ObsidianFelt,
  background = ObsidianFelt,
  onBackground = IvoryText,
  surface = DeepBaize,
  onSurface = IvoryText,
  surfaceVariant = ElevatedBaize,
  onSurfaceVariant = SageSecondary,
  outline = EmeraldBorder,
  outlineVariant = Color(0xFF163D2E),
  error = RubyError,
  onError = IvoryText,
  errorContainer = RubyContainer,
  onErrorContainer = Color(0xFFFCA5A5),
)

val JimlexShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun JimlexPoolTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = JimlexDarkColorScheme,
    typography = JimlexTypography,
    shapes = JimlexShapes,
    content = content,
  )
}
