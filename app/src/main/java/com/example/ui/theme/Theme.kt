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

private val LightColorScheme = lightColorScheme(
    primary = ObsidianPrimary,
    onPrimary = Color.White,
    primaryContainer = TealContainer,
    onPrimaryContainer = OnTealContainer,
    secondary = ChampagneGold,
    onSecondary = Color(0xFF1C1408),
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = SurplusGreen,
    onTertiary = Color.White,
    tertiaryContainer = SurplusBg,
    onTertiaryContainer = SurplusGreen,
    background = LimestoneBg,
    onBackground = InkCharcoal,
    surface = CardIvory,
    onSurface = InkCharcoal,
    surfaceVariant = StoneSurfaceVariant,
    onSurfaceVariant = StoneMuted,
    outline = StoneOutline,
    error = DeficitRed,
    onError = Color.White,
    errorContainer = DeficitBg,
    onErrorContainer = DeficitRed
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkGoldPrimary,
    onPrimary = DarkOnGold,
    primaryContainer = DarkGoldContainer,
    onPrimaryContainer = Color(0xFFFDE68A),
    secondary = DarkCopper,
    onSecondary = Color(0xFF1F0E04),
    secondaryContainer = Color(0xFF3E2212),
    onSecondaryContainer = Color(0xFFFED7AA),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF042F2E),
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkOutline,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val ErpShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SYConstructionErpTheme(
    themeMode: String = "light",
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode.lowercase()) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = ErpShapes,
        content = content
    )
}
