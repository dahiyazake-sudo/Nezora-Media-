package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
  primary = NezoraCrimsonLight,
  onPrimary = Color.White,
  primaryContainer = NezoraCrimsonDark,
  onPrimaryContainer = Color(0xFFFFD9E2),
  secondary = NezoraGold,
  onSecondary = Color.Black,
  secondaryContainer = Color(0xFF452B00),
  onSecondaryContainer = NezoraGoldLight,
  tertiary = NezoraCyan,
  onTertiary = Color.Black,
  background = DarkBackground,
  onBackground = DarkTextPrimary,
  surface = DarkSurface,
  onSurface = DarkTextPrimary,
  surfaceVariant = DarkSurfaceElevated,
  onSurfaceVariant = DarkTextSecondary,
  outline = NezoraSlateBorder
)

private val LightColorScheme = lightColorScheme(
  primary = NezoraCrimson,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFFFE4E8),
  onPrimaryContainer = NezoraCrimsonDark,
  secondary = NezoraGold,
  onSecondary = Color.Black,
  secondaryContainer = Color(0xFFFEF3C7),
  onSecondaryContainer = Color(0xFF78350F),
  tertiary = NezoraCyan,
  onTertiary = Color.Black,
  background = LightBackground,
  onBackground = LightTextPrimary,
  surface = LightSurface,
  onSurface = LightTextPrimary,
  surfaceVariant = LightSurfaceElevated,
  onSurfaceVariant = LightTextSecondary,
  outline = Color(0xFFE2E8F0)
)

@Composable
fun NezoraMediaTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
