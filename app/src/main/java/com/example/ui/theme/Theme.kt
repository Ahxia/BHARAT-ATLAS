package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightAtlasColorScheme = lightColorScheme(
  primary = TerracottaSaffron,
  onPrimary = Color.White,
  primaryContainer = SaffronContainer,
  onPrimaryContainer = OnSaffronContainer,
  secondary = PeacockTeal,
  onSecondary = Color.White,
  secondaryContainer = TealContainer,
  onSecondaryContainer = OnTealContainer,
  tertiary = AntiqueGold,
  onTertiary = Color.White,
  tertiaryContainer = GoldContainer,
  onTertiaryContainer = OnGoldContainer,
  background = IvoryParchment,
  onBackground = InkEspresso,
  surface = WarmCardWhite,
  onSurface = InkEspresso,
  surfaceVariant = CreamSandstone,
  onSurfaceVariant = MutedUmber,
  surfaceContainerLowest = Color.White,
  surfaceContainerLow = Color(0xFFF7F1E7),
  surfaceContainer = CreamSandstone,
  surfaceContainerHigh = Color(0xFFECE0CE),
  surfaceContainerHighest = Color(0xFFE4D5BF),
  outline = SandDivider,
  outlineVariant = Color(0xFFEBE0CE),
)

private val DarkAtlasColorScheme = darkColorScheme(
  primary = LanternSaffron,
  onPrimary = Color(0xFF3E1803),
  primaryContainer = NightSaffronContainer,
  onPrimaryContainer = Color(0xFFFFDCC7),
  secondary = RiverTealLight,
  onSecondary = Color(0xFF002D30),
  secondaryContainer = NightTealContainer,
  onSecondaryContainer = Color(0xFFB7F0F3),
  tertiary = BurnishedGold,
  onTertiary = Color(0xFF382800),
  tertiaryContainer = NightGoldContainer,
  onTertiaryContainer = Color(0xFFFFE6A3),
  background = ObsidianInk,
  onBackground = ParchmentText,
  surface = NightSurface,
  onSurface = ParchmentText,
  surfaceVariant = NightVariant,
  onSurfaceVariant = NightMutedText,
  surfaceContainerLowest = Color(0xFF100C09),
  surfaceContainerLow = NightSurface,
  surfaceContainer = NightCard,
  surfaceContainerHigh = NightVariant,
  surfaceContainerHighest = Color(0xFF3D3026),
  outline = NightDivider,
  outlineVariant = Color(0xFF362A22),
)

val AtlasShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BharatAtlasTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkAtlasColorScheme else LightAtlasColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AtlasTypography,
    shapes = AtlasShapes,
    content = content,
  )
}
