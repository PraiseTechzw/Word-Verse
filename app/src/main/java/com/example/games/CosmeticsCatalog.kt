package com.example.games

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

data class AppThemeOption(
    val id: String,
    val name: String,
    val tagline: String,
    val costCoins: Int,
    val primaryLight: Color,
    val primaryDarkMode: Color,
    val containerLight: Color,
    val onContainerLight: Color,
    val secondaryLight: Color,
    val secondaryContainerLight: Color,
    val tertiaryLight: Color,
    val backgroundLight: Color,
    val surfaceLight: Color,
    val surfaceVariantLight: Color,
    val backgroundDark: Color,
    val surfaceDark: Color,
    val swatchColors: List<Color>
)

data class TileSkinOption(
    val id: String,
    val name: String,
    val tagline: String,
    val costCoins: Int,
    val faceTint: Color,
    val lipTint: Color,
    val borderColor: Color,
    val shimmer: Boolean = false,
    val darkFace: Boolean = false,
    val previewColors: List<Color>
)

data class AvatarOption(
    val id: String,
    val name: String,
    val tagline: String,
    val costCoins: Int,
    @param:DrawableRes val drawableRes: Int? = null,
    val bgStart: Color,
    val bgEnd: Color,
    val ringColor: Color
)

data class AppIconOption(
    val id: String,
    val name: String,
    val tagline: String,
    val costCoins: Int,
    @param:DrawableRes val drawableRes: Int,
    val frameColor: Color,
    val badgeLabel: String
)

object CosmeticsCatalog {
    const val DEFAULT_THEME_ID = "classic"
    const val DEFAULT_TILE_SKIN_ID = "classic"
    const val DEFAULT_AVATAR_ID = "initial"
    const val DEFAULT_APP_ICON_ID = "classic"

    val themes: List<AppThemeOption> = listOf(
        AppThemeOption(
            id = "classic",
            name = "Sunlit Cobalt",
            tagline = "Signature cream, cobalt & gold",
            costCoins = 0,
            primaryLight = Color(0xFF2953E5),
            primaryDarkMode = Color(0xFF93ADFF),
            containerLight = Color(0xFFDDE5FF),
            onContainerLight = Color(0xFF0A1B66),
            secondaryLight = Color(0xFFD97706),
            secondaryContainerLight = Color(0xFFFEF3C7),
            tertiaryLight = Color(0xFF059669),
            backgroundLight = Color(0xFFFBF5E7),
            surfaceLight = Color(0xFFFFFDF9),
            surfaceVariantLight = Color(0xFFF3EBDB),
            backgroundDark = Color(0xFF111522),
            surfaceDark = Color(0xFF181D2F),
            swatchColors = listOf(Color(0xFF2953E5), Color(0xFFF59E0B), Color(0xFFFBF5E7))
        ),
        AppThemeOption(
            id = "ocean",
            name = "Ocean Breeze",
            tagline = "Crisp deep teal & seafoam sky",
            costCoins = 220,
            primaryLight = Color(0xFF0E7490),
            primaryDarkMode = Color(0xFF67E8F9),
            containerLight = Color(0xFFCFFAFE),
            onContainerLight = Color(0xFF083344),
            secondaryLight = Color(0xFF0284C7),
            secondaryContainerLight = Color(0xFFE0F2FE),
            tertiaryLight = Color(0xFF0D9488),
            backgroundLight = Color(0xFFF0FAFC),
            surfaceLight = Color(0xFFFFFFFF),
            surfaceVariantLight = Color(0xFFDDF3F7),
            backgroundDark = Color(0xFF0B1920),
            surfaceDark = Color(0xFF12252F),
            swatchColors = listOf(Color(0xFF0E7490), Color(0xFF38BDF8), Color(0xFFCCFBF1))
        ),
        AppThemeOption(
            id = "forest",
            name = "Emerald Grove",
            tagline = "Botanical sage & sunlit amber",
            costCoins = 240,
            primaryLight = Color(0xFF047857),
            primaryDarkMode = Color(0xFF6EE7B7),
            containerLight = Color(0xFFD1FAE5),
            onContainerLight = Color(0xFF022C22),
            secondaryLight = Color(0xFFB45309),
            secondaryContainerLight = Color(0xFFFEF3C7),
            tertiaryLight = Color(0xFF4D7C0F),
            backgroundLight = Color(0xFFF3FAF5),
            surfaceLight = Color(0xFFFCFFFD),
            surfaceVariantLight = Color(0xFFE0EFE5),
            backgroundDark = Color(0xFF0D1B14),
            surfaceDark = Color(0xFF14271E),
            swatchColors = listOf(Color(0xFF047857), Color(0xFF10B981), Color(0xFFFDE68A))
        ),
        AppThemeOption(
            id = "sunset",
            name = "Sunset Coral",
            tagline = "Warm terracotta, peach & gold",
            costCoins = 260,
            primaryLight = Color(0xFFC2410C),
            primaryDarkMode = Color(0xFFFDBA74),
            containerLight = Color(0xFFFFEDD5),
            onContainerLight = Color(0xFF431407),
            secondaryLight = Color(0xFFBE185D),
            secondaryContainerLight = Color(0xFFFCE7F3),
            tertiaryLight = Color(0xFFD97706),
            backgroundLight = Color(0xFFFFF6EE),
            surfaceLight = Color(0xFFFFFDFB),
            surfaceVariantLight = Color(0xFFFCE8D5),
            backgroundDark = Color(0xFF1F1211),
            surfaceDark = Color(0xFF2B1A18),
            swatchColors = listOf(Color(0xFFC2410C), Color(0xFFEC4899), Color(0xFFFED7AA))
        ),
        AppThemeOption(
            id = "royal",
            name = "Royal Plum",
            tagline = "Regal amethyst & champagne gold",
            costCoins = 320,
            primaryLight = Color(0xFF6D28D9),
            primaryDarkMode = Color(0xFFC4B5FD),
            containerLight = Color(0xFFEDE9FE),
            onContainerLight = Color(0xFF2E1065),
            secondaryLight = Color(0xFFB46908),
            secondaryContainerLight = Color(0xFFFEF3C7),
            tertiaryLight = Color(0xFF0D9488),
            backgroundLight = Color(0xFFF8F4FC),
            surfaceLight = Color(0xFFFFFEFF),
            surfaceVariantLight = Color(0xFFECE4F5),
            backgroundDark = Color(0xFF171024),
            surfaceDark = Color(0xFF211833),
            swatchColors = listOf(Color(0xFF6D28D9), Color(0xFFF59E0B), Color(0xFFEDE9FE))
        )
    )

    val tileSkins: List<TileSkinOption> = listOf(
        TileSkinOption(
            id = "classic",
            name = "Ivory Classic",
            tagline = "Clean tactile beveled finish",
            costCoins = 0,
            faceTint = Color(0xFFFFFFFF),
            lipTint = Color(0xFFD5CCBE),
            borderColor = Color(0xFFE5DDD0),
            shimmer = false,
            darkFace = false,
            previewColors = listOf(Color(0xFFFFFDF9), Color(0xFFD5CCBE))
        ),
        TileSkinOption(
            id = "crystal",
            name = "Sea Glass",
            tagline = "Cool frosted glass with gentle sheen",
            costCoins = 180,
            faceTint = Color(0xFFE0F7FA),
            lipTint = Color(0xFF0E7490),
            borderColor = Color(0xFF38BDF8),
            shimmer = true,
            darkFace = false,
            previewColors = listOf(Color(0xFFBAE6FD), Color(0xFF0E7490))
        ),
        TileSkinOption(
            id = "sakura",
            name = "Blossom Pearl",
            tagline = "Velvet rose-pearl & plum edge",
            costCoins = 200,
            faceTint = Color(0xFFFCE7F3),
            lipTint = Color(0xFFBE185D),
            borderColor = Color(0xFFF472B6),
            shimmer = true,
            darkFace = false,
            previewColors = listOf(Color(0xFFFBCFE8), Color(0xFFBE185D))
        ),
        TileSkinOption(
            id = "obsidian",
            name = "Obsidian Glow",
            tagline = "Sleek midnight slate & neon rim",
            costCoins = 250,
            faceTint = Color(0xFF1E293B),
            lipTint = Color(0xFF0F172A),
            borderColor = Color(0xFF60A5FA),
            shimmer = true,
            darkFace = true,
            previewColors = listOf(Color(0xFF1E293B), Color(0xFF60A5FA))
        ),
        TileSkinOption(
            id = "gold",
            name = "Gilded Gold",
            tagline = "Metallic champagne shimmer tiles",
            costCoins = 280,
            faceTint = Color(0xFFFEF3C7),
            lipTint = Color(0xFFB45309),
            borderColor = Color(0xFFE7B84F),
            shimmer = true,
            darkFace = false,
            previewColors = listOf(Color(0xFFFDE68A), Color(0xFFB45309))
        )
    )

    val avatars: List<AvatarOption> = listOf(
        AvatarOption(
            id = "initial",
            name = "Letter Emblem",
            tagline = "Your classic monogram badge",
            costCoins = 0,
            drawableRes = null,
            bgStart = Color(0xFF2953E5),
            bgEnd = Color(0xFF4F46E5),
            ringColor = Color(0xFFFFFFFF)
        ),
        AvatarOption(
            id = "owl",
            name = "Wise Scholar",
            tagline = "Midnight-smart word owl",
            costCoins = 120,
            drawableRes = R.drawable.sticker_3d_owl,
            bgStart = Color(0xFFDDE5FF),
            bgEnd = Color(0xFFE0F2FE),
            ringColor = Color(0xFF38BDF8)
        ),
        AvatarOption(
            id = "flame",
            name = "Streak Flame",
            tagline = "For unstoppable daily streaks",
            costCoins = 180,
            drawableRes = R.drawable.sticker_3d_flame,
            bgStart = Color(0xFFFFEDD5),
            bgEnd = Color(0xFFFEE2E2),
            ringColor = Color(0xFFF97316)
        ),
        AvatarOption(
            id = "rocket",
            name = "Word Rocket",
            tagline = "Launch straight up the ranks",
            costCoins = 200,
            drawableRes = R.drawable.sticker_3d_rocket,
            bgStart = Color(0xFFEDE9FE),
            bgEnd = Color(0xFFDDE5FF),
            ringColor = Color(0xFF7C3AED)
        ),
        AvatarOption(
            id = "crown",
            name = "Gold Crown",
            tagline = "Royalty of the WordVerse arena",
            costCoins = 220,
            drawableRes = R.drawable.sticker_3d_crown,
            bgStart = Color(0xFFFEF3C7),
            bgEnd = Color(0xFFFDE68A),
            ringColor = Color(0xFFD97706)
        ),
        AvatarOption(
            id = "chest",
            name = "Treasure Keeper",
            tagline = "Collector of rare loot & stars",
            costCoins = 240,
            drawableRes = R.drawable.sticker_3d_chest,
            bgStart = Color(0xFFD1FAE5),
            bgEnd = Color(0xFFFEF3C7),
            ringColor = Color(0xFF059669)
        ),
        AvatarOption(
            id = "crystal_ai",
            name = "Prism Bot",
            tagline = "Holographic AI word companion",
            costCoins = 280,
            drawableRes = R.drawable.game_3d_ai,
            bgStart = Color(0xFFE0F2FE),
            bgEnd = Color(0xFFEDE9FE),
            ringColor = Color(0xFF0284C7)
        ),
        AvatarOption(
            id = "diamond_king",
            name = "Diamond Crown",
            tagline = "Apex prestige of the leaderboard",
            costCoins = 340,
            drawableRes = R.drawable.ach_3d_diamond,
            bgStart = Color(0xFFEDE9FE),
            bgEnd = Color(0xFFCFFAFE),
            ringColor = Color(0xFF7C3AED)
        )
    )

    val appIcons: List<AppIconOption> = listOf(
        AppIconOption(
            id = "classic",
            name = "Sunlit Classic",
            tagline = "Signature WordVerse emblem",
            costCoins = 0,
            drawableRes = R.drawable.ic_wordverse_fg,
            frameColor = Color(0xFF2953E5),
            badgeLabel = "DEFAULT"
        ),
        AppIconOption(
            id = "scholar_owl",
            name = "Scholar Owl",
            tagline = "Cute 3D mascot edition",
            costCoins = 160,
            drawableRes = R.drawable.sticker_3d_owl,
            frameColor = Color(0xFF38BDF8),
            badgeLabel = "CUTE"
        ),
        AppIconOption(
            id = "crystal_ai",
            name = "Prism Bot",
            tagline = "Glowing holographic AI style",
            costCoins = 220,
            drawableRes = R.drawable.game_3d_ai,
            frameColor = Color(0xFF0284C7),
            badgeLabel = "RARE"
        ),
        AppIconOption(
            id = "arena_gold",
            name = "Arena Cup",
            tagline = "Championship sunset icon",
            costCoins = 260,
            drawableRes = R.drawable.game_3d_arena,
            frameColor = Color(0xFFEA580C),
            badgeLabel = "PRO"
        ),
        AppIconOption(
            id = "sky_world",
            name = "Sky Kingdom",
            tagline = "Floating 3D puzzle isle",
            costCoins = 300,
            drawableRes = R.drawable.img_onboard_world_1798364910459,
            frameColor = Color(0xFF059669),
            badgeLabel = "EPIC"
        ),
        AppIconOption(
            id = "royal_trophy",
            name = "Legend Trophy",
            tagline = "Prestigious royal violet cup",
            costCoins = 360,
            drawableRes = R.drawable.img_onboard_trophy_1798364911489,
            frameColor = Color(0xFF6D28D9),
            badgeLabel = "LEGEND"
        )
    )

    fun themeById(id: String): AppThemeOption =
        themes.firstOrNull { it.id == id } ?: themes.first()

    fun tileSkinById(id: String): TileSkinOption =
        tileSkins.firstOrNull { it.id == id } ?: tileSkins.first()

    fun avatarById(id: String): AvatarOption =
        avatars.firstOrNull { it.id == id } ?: avatars.first()

    fun appIconById(id: String): AppIconOption =
        appIcons.firstOrNull { it.id == id } ?: appIcons.first()
}
