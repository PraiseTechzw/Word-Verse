package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.games.CosmeticsCatalog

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
    background = CreamCanvas,
    onBackground = InkOnLight,
    surface = IvorySurface,
    onSurface = InkOnLight,
    surfaceVariant = CreamWarmPill,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = IvorySurface,
    surfaceContainerLow = CreamCanvas,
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

val LocalTileSkin = staticCompositionLocalOf { CosmeticsCatalog.tileSkinById(CosmeticsCatalog.DEFAULT_TILE_SKIN_ID) }
val LocalAppTheme = staticCompositionLocalOf { CosmeticsCatalog.themeById(CosmeticsCatalog.DEFAULT_THEME_ID) }

val WordVerseShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun WordVerseTheme(
    darkTheme: Boolean = false,
    themeId: String = CosmeticsCatalog.DEFAULT_THEME_ID,
    tileSkinId: String = CosmeticsCatalog.DEFAULT_TILE_SKIN_ID,
    content: @Composable () -> Unit
) {
    val activeTheme = CosmeticsCatalog.themeById(themeId)
    val colorScheme = if (darkTheme) {
        if (activeTheme.id == CosmeticsCatalog.DEFAULT_THEME_ID) {
            DarkColorScheme
        } else {
            DarkColorScheme.copy(
                primary = activeTheme.primaryDarkMode,
                onPrimary = activeTheme.backgroundDark,
                primaryContainer = activeTheme.primaryLight.copy(alpha = 0.42f),
                onPrimaryContainer = activeTheme.containerLight,
                secondary = activeTheme.secondaryLight,
                secondaryContainer = activeTheme.secondaryLight.copy(alpha = 0.28f),
                onSecondaryContainer = activeTheme.secondaryContainerLight,
                tertiary = activeTheme.tertiaryLight,
                background = activeTheme.backgroundDark,
                surface = activeTheme.surfaceDark,
                surfaceVariant = activeTheme.primaryLight.copy(alpha = 0.20f),
                surfaceContainerLowest = activeTheme.backgroundDark,
                surfaceContainerLow = activeTheme.surfaceDark,
                surfaceContainer = activeTheme.surfaceDark.copy(alpha = 0.94f),
                surfaceContainerHigh = activeTheme.primaryLight.copy(alpha = 0.22f),
                surfaceContainerHighest = activeTheme.primaryLight.copy(alpha = 0.30f),
                outline = activeTheme.primaryDarkMode.copy(alpha = 0.48f),
                outlineVariant = activeTheme.primaryDarkMode.copy(alpha = 0.24f)
            )
        }
    } else {
        if (activeTheme.id == CosmeticsCatalog.DEFAULT_THEME_ID) {
            LightColorScheme
        } else {
            LightColorScheme.copy(
                primary = activeTheme.primaryLight,
                onPrimary = IvorySurface,
                primaryContainer = activeTheme.containerLight,
                onPrimaryContainer = activeTheme.onContainerLight,
                secondary = activeTheme.secondaryLight,
                onSecondary = IvorySurface,
                secondaryContainer = activeTheme.secondaryContainerLight,
                onSecondaryContainer = activeTheme.onContainerLight,
                tertiary = activeTheme.tertiaryLight,
                background = activeTheme.backgroundLight,
                surface = activeTheme.surfaceLight,
                surfaceVariant = activeTheme.surfaceVariantLight,
                surfaceContainerLowest = activeTheme.surfaceLight,
                surfaceContainerLow = activeTheme.backgroundLight,
                surfaceContainer = activeTheme.surfaceVariantLight.copy(alpha = 0.72f),
                surfaceContainerHigh = activeTheme.containerLight.copy(alpha = 0.65f),
                surfaceContainerHighest = activeTheme.containerLight,
                outline = activeTheme.primaryLight.copy(alpha = 0.38f),
                outlineVariant = activeTheme.primaryLight.copy(alpha = 0.18f)
            )
        }
    }
    val activeTileSkin = CosmeticsCatalog.tileSkinById(tileSkinId)
    CompositionLocalProvider(
        LocalTileSkin provides activeTileSkin,
        LocalAppTheme provides activeTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = WordVerseTypography,
            shapes = WordVerseShapes,
            content = content
        )
    }
}
