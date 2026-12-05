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

private val LightColors = lightColorScheme(
    primary = OceanCyanDark,
    onPrimary = Color.White,
    primaryContainer = OceanCyanContainer,
    onPrimaryContainer = OnOceanCyanContainer,
    secondary = NileGoldDark,
    onSecondary = Color.White,
    secondaryContainer = NileGoldContainer,
    onSecondaryContainer = OnNileGoldContainer,
    tertiary = CoralPop,
    onTertiary = Color.White,
    tertiaryContainer = CoralPopContainer,
    onTertiaryContainer = OnCoralPopContainer,
    background = WarmSandBg,
    onBackground = InkDark,
    surface = WarmSandCard,
    onSurface = InkDark,
    surfaceVariant = WarmSandVariant,
    onSurfaceVariant = InkMuted,
    outline = Color(0xFFE0D7C5),
    outlineVariant = Color(0xFFECE4D5)
)

private val DarkColors = darkColorScheme(
    primary = OceanCyan,
    onPrimary = StudioNavy,
    primaryContainer = Color(0xFF004B60),
    onPrimaryContainer = Color(0xFFC2F2FF),
    secondary = NileGold,
    onSecondary = StudioNavy,
    secondaryContainer = Color(0xFF4A3400),
    onSecondaryContainer = NileGoldContainer,
    tertiary = CoralPop,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF660D28),
    onTertiaryContainer = CoralPopContainer,
    background = DarkBg,
    onBackground = InkLight,
    surface = DarkCard,
    onSurface = InkLight,
    surfaceVariant = DarkCardVariant,
    onSurfaceVariant = InkLightMuted,
    outline = Color(0xFF2D3A58),
    outlineVariant = Color(0xFF222D47)
)

val MasryShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MasryTtsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MasryTypography,
        shapes = MasryShapes,
        content = content
    )
}
