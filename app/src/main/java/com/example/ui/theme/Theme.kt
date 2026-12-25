package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = IvorySurface,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = OnCobaltContainer,
    secondary = MarigoldSecondary,
    onSecondary = IvorySurface,
    secondaryContainer = MarigoldContainer,
    onSecondaryContainer = OnMarigoldContainer,
    tertiary = EmeraldTertiary,
    onTertiary = IvorySurface,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    error = CoralError,
    onError = IvorySurface,
    errorContainer = CoralContainer,
    onErrorContainer = OnCoralContainer,
    background = IvoryBackground,
    onBackground = InkOnLight,
    surface = IvorySurface,
    onSurface = InkOnLight,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = IvorySurface,
    surfaceContainerLow = IvoryBackground,
    surfaceContainer = IvorySurfaceContainer,
    surfaceContainerHigh = IvorySurfaceContainerHigh,
    surfaceContainerHighest = IvoryOutlineVariant,
    outline = IvoryOutline,
    outlineVariant = IvoryOutlineVariant,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = CoralError,
    onError = IvorySurface,
    errorContainer = OnCoralContainer,
    onErrorContainer = CoralContainer,
    background = DarkBackground,
    onBackground = InkOnDark,
    surface = DarkSurface,
    onSurface = InkOnDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = InkMutedDark,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
)

val WordVerseShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun WordVerseTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = WordVerseTypography,
        shapes = WordVerseShapes,
        content = content
    )
}
