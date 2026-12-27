package com.example.games

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.*

data class StickerItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val unlockHint: String,
    val rarity: String,
    val accent: Color,
    val container: Color,
    @DrawableRes val drawableRes: Int? = null,
    val fallbackIcon: ImageVector = Icons.Rounded.AutoAwesome
)

data class DailyQuestDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val target: Int,
    val rewardCoins: Int,
    val rewardXp: Int,
    val icon: ImageVector,
    val accent: Color
)

data class WheelSlice(
    val label: String,
    val coins: Int,
    val xp: Int,
    val unlockSticker: Boolean = false,
    val color: Color,
    val textColor: Color = Color.White
)

object GamificationCatalog {
    val stickers: List<StickerItem> = listOf(
        StickerItem(
            id = "sticker_owl",
            title = "Scholar Owl",
            subtitle = "Your curious 3D word companion",
            unlockHint = "Starter gift — unlocked!",
            rarity = "COMMON",
            accent = CobaltPrimary,
            container = CobaltContainer,
            drawableRes = R.drawable.sticker_3d_owl,
            fallbackIcon = Icons.Rounded.School
        ),
        StickerItem(
            id = "sticker_flame",
            title = "Streak Sparky",
            subtitle = "Keeps your daily word fire blazing",
            unlockHint = "Win 1 game or spin the wheel",
            rarity = "RARE",
            accent = CoralError,
            container = CoralContainer,
            drawableRes = R.drawable.sticker_3d_flame,
            fallbackIcon = Icons.Rounded.LocalFireDepartment
        ),
        StickerItem(
            id = "sticker_rocket",
            title = "Blast-Off Word",
            subtitle = "Launches your score sky high",
            unlockHint = "Reach Level 2 or clear 3 stages",
            rarity = "RARE",
            accent = CobaltPrimaryDark,
            container = CobaltContainer,
            drawableRes = R.drawable.sticker_3d_rocket,
            fallbackIcon = Icons.Rounded.RocketLaunch
        ),
        StickerItem(
            id = "sticker_chest",
            title = "Loot Chest",
            subtitle = "Packed with coins & glowing letter gems",
            unlockHint = "Claim a daily gift or win the wheel",
            rarity = "EPIC",
            accent = MarigoldSecondary,
            container = MarigoldContainer,
            drawableRes = R.drawable.sticker_3d_chest,
            fallbackIcon = Icons.Rounded.Inventory2
        ),
        StickerItem(
            id = "sticker_crown",
            title = "Royal Lexicon",
            subtitle = "Crown of a true 2027 Word Master",
            unlockHint = "Reach Level 3 or clear 10 stages",
            rarity = "LEGENDARY",
            accent = AccentViolet,
            container = AccentVioletContainer,
            drawableRes = R.drawable.sticker_3d_crown,
            fallbackIcon = Icons.Rounded.WorkspacePremium
        ),
        StickerItem(
            id = "sticker_ai_spark",
            title = "Gemini Prism",
            subtitle = "Interactive holographic AI crest",
            unlockHint = "Play AI Word Master (#61)",
            rarity = "EPIC",
            accent = AccentCyan,
            container = AccentCyanContainer,
            drawableRes = R.drawable.game_3d_ai,
            fallbackIcon = Icons.Rounded.AutoAwesome
        ),
        StickerItem(
            id = "sticker_emerald_star",
            title = "Diamond Crown",
            subtitle = "Crystalline emblem for sharp streaks",
            unlockHint = "Earn 10+ campaign stars",
            rarity = "RARE",
            accent = EmeraldTertiary,
            container = EmeraldContainer,
            drawableRes = R.drawable.ach_3d_diamond,
            fallbackIcon = Icons.Rounded.Stars
        ),
        StickerItem(
            id = "sticker_arena_shield",
            title = "Arena Cup",
            subtitle = "Symbol of competitive word mastery",
            unlockHint = "Play 5 rounds across any game",
            rarity = "EPIC",
            accent = AccentCoral,
            container = AccentCoralContainer,
            drawableRes = R.drawable.game_3d_arena,
            fallbackIcon = Icons.Rounded.Shield
        ),
        StickerItem(
            id = "sticker_sky_island",
            title = "Sky Kingdom",
            subtitle = "Floating isle of 9,000 word stages",
            unlockHint = "Buy in Shop or spin the Lucky Wheel",
            rarity = "LEGENDARY",
            accent = CobaltPrimary,
            container = CobaltContainer,
            drawableRes = R.drawable.img_onboard_world_1798364910459,
            fallbackIcon = Icons.Rounded.Public
        ),
        StickerItem(
            id = "sticker_chime_notes",
            title = "Melody Tiles",
            subtitle = "Musical chimes of a combo master",
            unlockHint = "Buy in Shop or spin the Lucky Wheel",
            rarity = "RARE",
            accent = EmeraldTertiary,
            container = EmeraldContainer,
            drawableRes = R.drawable.img_onboard_chimes_1798364910766,
            fallbackIcon = Icons.Rounded.MusicNote
        )
    )

    val wheelSlices: List<WheelSlice> = listOf(
        WheelSlice("+50 Coins", coins = 50, xp = 25, color = CobaltPrimary),
        WheelSlice("+40 XP", coins = 20, xp = 40, color = EmeraldTertiary),
        WheelSlice("+100 Coins", coins = 100, xp = 35, color = MarigoldSecondary),
        WheelSlice("3D Sticker!", coins = 40, xp = 60, unlockSticker = true, color = AccentViolet),
        WheelSlice("+75 Coins", coins = 75, xp = 30, color = AccentCyan),
        WheelSlice("+80 XP", coins = 25, xp = 80, color = AccentCoral),
        WheelSlice("+150 Coins", coins = 150, xp = 50, color = MarigoldBright, textColor = InkOnLight),
        WheelSlice("JACKPOT!", coins = 200, xp = 120, unlockSticker = true, color = CoralError)
    )

    val dailyQuests: List<DailyQuestDef> = listOf(
        DailyQuestDef(
            id = "quest_play_1",
            title = "Warm-Up Round",
            subtitle = "Play any game stage today",
            target = 1,
            rewardCoins = 40,
            rewardXp = 50,
            icon = Icons.Rounded.PlayCircle,
            accent = CobaltPrimary
        ),
        DailyQuestDef(
            id = "quest_win_1",
            title = "Stage Conqueror",
            subtitle = "Clear 1 stage with any star rating",
            target = 1,
            rewardCoins = 65,
            rewardXp = 85,
            icon = Icons.Rounded.EmojiEvents,
            accent = EmeraldTertiary
        ),
        DailyQuestDef(
            id = "quest_score_150",
            title = "Score Spark",
            subtitle = "Build 150+ total points in your profile",
            target = 150,
            rewardCoins = 80,
            rewardXp = 100,
            icon = Icons.Rounded.Bolt,
            accent = MarigoldSecondary
        )
    )

    const val XP_PER_LEVEL: Int = 250

    fun levelForXp(xp: Int): Int = (xp.coerceAtLeast(0) / XP_PER_LEVEL) + 1

    fun xpIntoCurrentLevel(xp: Int): Int = xp.coerceAtLeast(0) % XP_PER_LEVEL

    fun levelProgressFraction(xp: Int): Float =
        (xpIntoCurrentLevel(xp).toFloat() / XP_PER_LEVEL).coerceIn(0f, 1f)

    fun rankTitleForLevel(level: Int): String = when {
        level >= 15 -> "WordVerse Legend"
        level >= 10 -> "Lexicon Grandmaster"
        level >= 7 -> "Phrase Wizard"
        level >= 5 -> "Vocab Knight"
        level >= 3 -> "Clue Hunter"
        level >= 2 -> "Word Scout"
        else -> "Letter Explorer"
    }
}
