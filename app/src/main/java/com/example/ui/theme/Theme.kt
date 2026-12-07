package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val RattilLightColorScheme = lightColorScheme(
  primary = RattilGreen,
  onPrimary = Color.White,
  primaryContainer = RattilGreenContainer,
  onPrimaryContainer = RattilOnGreenContainer,
  secondary = RattilGoldDeep,
  onSecondary = RattilOnGold,
  secondaryContainer = RattilGoldContainer,
  onSecondaryContainer = RattilOnGold,
  tertiary = RattilInfo,
  onTertiary = Color.White,
  tertiaryContainer = RattilInfoBg,
  onTertiaryContainer = RattilInk,
  background = RattilBackground,
  onBackground = RattilInk,
  surface = RattilSurface,
  onSurface = RattilInk,
  surfaceVariant = RattilSurfaceVariant,
  onSurfaceVariant = RattilInkSoft,
  outline = RattilOutline,
  error = RattilError,
  onError = Color.White,
  errorContainer = RattilErrorBg,
  onErrorContainer = RattilError,
)

private val RattilDarkColorScheme = darkColorScheme(
  primary = RattilGold,
  onPrimary = RattilOnGold,
  primaryContainer = RattilGreenMid,
  onPrimaryContainer = Color.White,
  secondary = RattilGoldSoft,
  onSecondary = RattilOnGold,
  secondaryContainer = Color(0xFF473712),
  onSecondaryContainer = RattilGoldContainer,
  tertiary = Color(0xFFB5A9FF),
  onTertiary = Color(0xFF21174E),
  background = RattilDarkBackground,
  onBackground = Color(0xFFF3F7F4),
  surface = RattilDarkSurface,
  onSurface = Color(0xFFF3F7F4),
  surfaceVariant = RattilDarkSurfaceVariant,
  onSurfaceVariant = Color(0xFFD0E1D6),
  outline = RattilDarkOutline,
  error = Color(0xFFFF8A9D),
  onError = Color(0xFF4A0A16),
  errorContainer = Color(0xFF5D1724),
  onErrorContainer = Color(0xFFFFD9DF),
)

val RattilShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun RattilTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) RattilDarkColorScheme else RattilLightColorScheme

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = RattilTypography,
      shapes = RattilShapes,
      content = content,
    )
  }
}
