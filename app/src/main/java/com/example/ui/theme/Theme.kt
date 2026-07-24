package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
  primary = IndigoPrimary,
  secondary = VioletSecondary,
  tertiary = CyanAccent,
  background = SlateBackground,
  surface = SlateSurface,
  surfaceVariant = SlateSurfaceVariant,
  onPrimary = Color.White,
  onSecondary = Color.White,
  onBackground = Color(0xFFF8FAFC),
  onSurface = Color(0xFFF1F5F9),
  onSurfaceVariant = Color(0xFFCBD5E1)
)

private val LightColorScheme = lightColorScheme(
  primary = IndigoPrimary,
  secondary = VioletSecondary,
  tertiary = CyanAccent,
  background = LightBg,
  surface = LightSurfaceColor,
  surfaceVariant = LightSurfaceVariantColor,
  onPrimary = Color.White,
  onSecondary = Color.White,
  onBackground = Color(0xFF0F172A),
  onSurface = Color(0xFF1E293B),
  onSurfaceVariant = Color(0xFF475569)
)

@Composable
fun VoxDubTheme(
  darkTheme: Boolean = true, // Default to sleek dark mode for gradient pops
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}

