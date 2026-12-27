package com.example.games

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.*

enum class ShopItemKind {
    HINT_TOKENS,
    TIME_BOOSTS,
    DOUBLE_REWARDS,
    STREAK_FREEZE
}

data class ShopBundle(
    val id: String,
    val title: String,
    val description: String,
    val badge: String? = null,
    val costCoins: Int,
    val quantity: Int,
    val kind: ShopItemKind,
    val icon: ImageVector,
    @param:DrawableRes val artRes: Int,
    val accent: Color,
    val container: Color
)

object CoinShopCatalog {
    const val INSTANT_HINT_COIN_COST = 25
    const val INSTANT_TIME_BOOST_COIN_COST = 45
    const val TIME_BOOST_SECONDS = 20
    const val BONUS_SPIN_COIN_COST = 50

    val bundles: List<ShopBundle> = listOf(
        ShopBundle(
            id = "hint_pack_3",
            title = "3 Smart Hints",
            description = "Reveal instant clues or live AI hints in any of the 90 games.",
            costCoins = 60,
            quantity = 3,
            kind = ShopItemKind.HINT_TOKENS,
            icon = Icons.Rounded.Lightbulb,
            artRes = R.drawable.game_3d_ai,
            accent = MarigoldSecondary,
            container = MarigoldContainer
        ),
        ShopBundle(
            id = "hint_pack_10",
            title = "10 Smart Hints",
            description = "Stock up and save 40 coins for tough Master & Legend stages.",
            badge = "BEST VALUE",
            costCoins = 160,
            quantity = 10,
            kind = ShopItemKind.HINT_TOKENS,
            icon = Icons.Rounded.AutoAwesome,
            artRes = R.drawable.img_onboard_vault_1798364910517,
            accent = AccentViolet,
            container = AccentVioletContainer
        ),
        ShopBundle(
            id = "time_boost_2",
            title = "2× Extra Time (+20s)",
            description = "Adds 20 seconds mid-round in timed speed & arcade games.",
            costCoins = 80,
            quantity = 2,
            kind = ShopItemKind.TIME_BOOSTS,
            icon = Icons.Rounded.MoreTime,
            artRes = R.drawable.game_3d_speed,
            accent = AccentCyan,
            container = AccentCyanContainer
        ),
        ShopBundle(
            id = "double_rewards_3",
            title = "2× XP & Coins (3 Runs)",
            description = "Doubles your earned XP and coins on your next 3 finished rounds.",
            badge = "POPULAR",
            costCoins = 120,
            quantity = 3,
            kind = ShopItemKind.DOUBLE_REWARDS,
            icon = Icons.Rounded.Bolt,
            artRes = R.drawable.ach_3d_gold,
            accent = CobaltPrimary,
            container = CobaltContainer
        ),
        ShopBundle(
            id = "streak_freeze_1",
            title = "Streak Freeze",
            description = "Automatically saves your daily streak if you miss a day.",
            costCoins = 100,
            quantity = 1,
            kind = ShopItemKind.STREAK_FREEZE,
            icon = Icons.Rounded.AcUnit,
            artRes = R.drawable.sticker_3d_flame,
            accent = EmeraldTertiary,
            container = EmeraldContainer
        )
    )

    fun stickerPrice(rarity: String): Int = when (rarity.uppercase()) {
        "COMMON" -> 100
        "RARE" -> 160
        "EPIC" -> 220
        "LEGENDARY" -> 300
        else -> 160
    }
}
