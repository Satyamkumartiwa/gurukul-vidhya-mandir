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

private val GurukulLightColorScheme = lightColorScheme(
    primary = GurukulNavy,
    onPrimary = Color.White,
    primaryContainer = GurukulSkySurface,
    onPrimaryContainer = GurukulNavyDark,
    secondary = GurukulCrimson,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFDE8E9),
    onSecondaryContainer = GurukulCrimsonDark,
    tertiary = GurukulGold,
    onTertiary = InkPrimary,
    tertiaryContainer = GurukulGoldSoft,
    onTertiaryContainer = Color(0xFF78350F),
    background = GurukulSkyBg,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = GurukulSkySurface,
    onSurfaceVariant = InkSecondary,
    outline = OutlineLight,
    outlineVariant = GurukulSkyBorder,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = SurfaceMuted,
    surfaceContainer = GurukulSkyBg,
    surfaceContainerHigh = GurukulSkySurface,
    surfaceContainerHighest = Color(0xFFDDE9FA),
)

private val GurukulDarkColorScheme = darkColorScheme(
    primary = Color(0xFF7FB1FF),
    onPrimary = GurukulNavyDark,
    primaryContainer = GurukulNavy,
    onPrimaryContainer = Color(0xFFE1EDFF),
    secondary = Color(0xFFFF7A7E),
    onSecondary = Color(0xFF5D0006),
    secondaryContainer = GurukulCrimsonDark,
    onSecondaryContainer = Color(0xFFFFD9DA),
    tertiary = GurukulGold,
    onTertiary = Color(0xFF3E2200),
    tertiaryContainer = Color(0xFF5F3800),
    onTertiaryContainer = GurukulGoldSoft,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = DarkOutline,
    outlineVariant = Color(0xFF21375C),
    surfaceContainerLowest = Color(0xFF07101F),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = Color(0xFF152745),
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = Color(0xFF243B64),
)

val GurukulShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun GurukulVidyaMandirTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) GurukulDarkColorScheme else GurukulLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = GurukulShapes,
        content = content,
    )
}
