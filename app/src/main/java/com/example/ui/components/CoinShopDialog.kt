package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ExtraSettingsState
import com.example.data.PlayerInventoryState
import com.example.games.AppIconOption
import com.example.games.AppThemeOption
import com.example.games.AvatarOption
import com.example.games.CoinShopCatalog
import com.example.games.CosmeticsCatalog
import com.example.games.GamificationCatalog
import com.example.games.ShopBundle
import com.example.games.ShopItemKind
import com.example.games.StickerItem
import com.example.games.TileSkinOption
import com.example.ui.theme.*
import com.example.util.SoundFeedback

private enum class ShopTab(val label: String, val icon: ImageVector) {
    FEATURED("Featured", Icons.Rounded.AutoAwesome),
    BOOSTERS("Boosters", Icons.Rounded.Bolt),
    THEMES("Themes", Icons.Rounded.Palette),
    SKINS("Tile Skins", Icons.Rounded.GridView),
    ICONS("App Icons", Icons.Rounded.Apps),
    AVATARS("Avatars", Icons.Rounded.Face),
    STICKERS("Stickers", Icons.Rounded.Style)
}

@Composable
fun CoinShopDialog(
    coins: Int,
    inventory: PlayerInventoryState,
    extraSettings: ExtraSettingsState = ExtraSettingsState(),
    unlockedStickers: Set<String>,
    freeSpinAvailable: Boolean,
    onBuyBundle: (ShopBundle) -> Unit,
    onBuySticker: (StickerItem, Int) -> Unit,
    onBuyOrEquipTheme: (AppThemeOption) -> Unit = {},
    onBuyOrEquipTileSkin: (TileSkinOption) -> Unit = {},
    onBuyOrEquipAvatar: (AvatarOption) -> Unit = {},
    onBuyOrEquipAppIcon: (AppIconOption) -> Unit = {},
    onOpenLuckyWheel: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val view = LocalView.current
    var shopBanner by remember { mutableStateOf<String?>(null) }
    var activeShopTab by remember { mutableStateOf(ShopTab.FEATURED) }
    var previewingTileSkin by remember { mutableStateOf<TileSkinOption?>(null) }

    val featuredBundle = remember {
        CoinShopCatalog.bundles.firstOrNull { it.id == "hint_pack_10" } ?: CoinShopCatalog.bundles.first()
    }
    val allStickers = remember(unlockedStickers) {
        GamificationCatalog.stickers.sortedBy { it.id in unlockedStickers }
    }

    fun ownedCountFor(bundle: ShopBundle): Int = when (bundle.kind) {
        ShopItemKind.HINT_TOKENS -> inventory.hintTokens
        ShopItemKind.TIME_BOOSTS -> inventory.timeBoosts
        ShopItemKind.DOUBLE_REWARDS -> inventory.doubleRewardRounds
        ShopItemKind.STREAK_FREEZE -> inventory.streakFreezes
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                // Glossy Storefront Header Band
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("coin_shop_close_button")
                        ) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.2.dp, GoldTrimSoft),
                                shadowElevation = 2.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Close coin shop",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Storefront,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "WordVerse Shop",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "Boosters, themes, skins, icons & stickers",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MarigoldBright,
                            border = BorderStroke(2.dp, Color(0xFFB45309).copy(alpha = 0.45f)),
                            shadowElevation = 3.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MonetizationOn,
                                    contentDescription = "Coin balance",
                                    tint = Color(0xFF78350F),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "%,d".format(coins),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkOnLight,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }

                // Compact Live Backpack Pill Strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BackpackPill(
                            icon = Icons.Rounded.Lightbulb,
                            count = inventory.hintTokens,
                            label = "Hints",
                            tint = MarigoldSecondary,
                            bg = MarigoldContainer,
                            modifier = Modifier.weight(1f)
                        )
                        BackpackPill(
                            icon = Icons.Rounded.MoreTime,
                            count = inventory.timeBoosts,
                            label = "+20s",
                            tint = AccentCyan,
                            bg = AccentCyanContainer,
                            modifier = Modifier.weight(1f)
                        )
                        BackpackPill(
                            icon = Icons.Rounded.Bolt,
                            count = inventory.doubleRewardRounds,
                            label = "2×",
                            tint = MaterialTheme.colorScheme.primary,
                            bg = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        BackpackPill(
                            icon = Icons.Rounded.AcUnit,
                            count = inventory.streakFreezes,
                            label = "Freeze",
                            tint = EmeraldTertiary,
                            bg = EmeraldContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                HorizontalDivider(color = GoldTrimSoft.copy(alpha = 0.65f))

                // Icon-driven Category Tabs
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ShopTab.entries) { tab ->
                        val selected = tab == activeShopTab
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    SoundFeedback.tap(view)
                                    activeShopTab = tab
                                }
                                .testTag("shop_tab_${tab.name.lowercase()}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (selected) 1.6.dp else 1.2.dp,
                                color = if (selected) GoldTrim else GoldTrimSoft
                            ),
                            shadowElevation = if (selected) 3.dp else 0.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    tint = if (selected) MarigoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = tab.label,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = !shopBanner.isNullOrBlank(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldContainer,
                        border = BorderStroke(1.2.dp, EmeraldTertiary.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = shopBanner.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = OnEmeraldContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (activeShopTab) {
                        ShopTab.FEATURED -> {
                            item {
                                ShopSpotlightHeroCard(
                                    bundle = featuredBundle,
                                    ownedCount = ownedCountFor(featuredBundle),
                                    coins = coins,
                                    onBuy = {
                                        onBuyBundle(featuredBundle)
                                        SoundFeedback.purchase(view)
                                        shopBanner = "Purchased ${featuredBundle.title}!"
                                    }
                                )
                            }

                            item {
                                LuckyWheelPromoBanner(
                                    freeSpinAvailable = freeSpinAvailable,
                                    onClick = {
                                        onDismiss()
                                        onOpenLuckyWheel()
                                    }
                                )
                            }

                            item {
                                SectionHeaderRow("Popular Boosters", "See All") {
                                    activeShopTab = ShopTab.BOOSTERS
                                }
                            }
                            item {
                                val topBoosters = CoinShopCatalog.bundles.filter { it.id != featuredBundle.id }.take(2)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    topBoosters.forEach { bundle ->
                                        ShopBoosterGridCard(
                                            bundle = bundle,
                                            ownedCount = ownedCountFor(bundle),
                                            coins = coins,
                                            onBuy = {
                                                onBuyBundle(bundle)
                                                SoundFeedback.purchase(view)
                                                shopBanner = "Purchased ${bundle.title}!"
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            item {
                                SectionHeaderRow("Interactive Tile Skins", "See All") {
                                    activeShopTab = ShopTab.SKINS
                                }
                            }
                            item {
                                val showcaseSkins = CosmeticsCatalog.tileSkins.drop(1).take(2)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    showcaseSkins.forEach { skin ->
                                        val owned = skin.id in extraSettings.unlockedTileSkins
                                        val active = skin.id == extraSettings.activeTileSkinId
                                        TileSkinShopCard(
                                            skin = skin,
                                            owned = owned,
                                            active = active,
                                            coins = coins,
                                            onAction = {
                                                onBuyOrEquipTileSkin(skin)
                                                SoundFeedback.purchase(view)
                                                shopBanner = if (owned) "Equipped ${skin.name}!" else "Unlocked ${skin.name}!"
                                            },
                                            onPreview = { previewingTileSkin = skin },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            item {
                                SectionHeaderRow("Collectible App Icons", "See All") {
                                    activeShopTab = ShopTab.ICONS
                                }
                            }
                            item {
                                val showcaseIcons = CosmeticsCatalog.appIcons.drop(1).take(2)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    showcaseIcons.forEach { iconOpt ->
                                        val owned = iconOpt.id in extraSettings.unlockedAppIcons
                                        val active = iconOpt.id == extraSettings.activeAppIconId
                                        AppIconShopCard(
                                            icon = iconOpt,
                                            owned = owned,
                                            active = active,
                                            coins = coins,
                                            onAction = {
                                                onBuyOrEquipAppIcon(iconOpt)
                                                SoundFeedback.purchase(view)
                                                shopBanner = if (owned) "Applied ${iconOpt.name} icon!" else "Unlocked ${iconOpt.name} icon!"
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            item {
                                SectionHeaderRow("App Color Themes", "See All") {
                                    activeShopTab = ShopTab.THEMES
                                }
                            }
                            item {
                                val showcaseThemes = CosmeticsCatalog.themes.drop(1).take(2)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    showcaseThemes.forEach { theme ->
                                        val owned = theme.id in extraSettings.unlockedThemes
                                        val active = theme.id == extraSettings.activeThemeId
                                        ThemeShopCard(
                                            theme = theme,
                                            owned = owned,
                                            active = active,
                                            coins = coins,
                                            onAction = {
                                                onBuyOrEquipTheme(theme)
                                                SoundFeedback.purchase(view)
                                                shopBanner = if (owned) "Applied ${theme.name}!" else "Unlocked ${theme.name}!"
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        ShopTab.BOOSTERS -> {
                            item {
                                ShopSectionIntro(
                                    title = "Power-Ups & Boosters",
                                    subtitle = "3D-illustrated power packs to conquer all 100 stages per game."
                                )
                            }
                            items(CoinShopCatalog.bundles.chunked(2)) { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { bundle ->
                                        ShopBoosterGridCard(
                                            bundle = bundle,
                                            ownedCount = ownedCountFor(bundle),
                                            coins = coins,
                                            onBuy = {
                                                onBuyBundle(bundle)
                                                SoundFeedback.purchase(view)
                                                shopBanner = "Purchased ${bundle.title}!"
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                            item {
                                LuckyWheelPromoBanner(
                                    freeSpinAvailable = freeSpinAvailable,
                                    onClick = {
                                        onDismiss()
                                        onOpenLuckyWheel()
                                    }
                                )
                            }
                        }

                        ShopTab.THEMES -> {
                            item {
                                ShopSectionIntro(
                                    title = "App Color Themes",
                                    subtitle = "Each card shows a live miniature preview of how WordVerse transforms."
                                )
                            }
                            items(CosmeticsCatalog.themes.chunked(2)) { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { theme ->
                                        val owned = theme.id in extraSettings.unlockedThemes
                                        val active = theme.id == extraSettings.activeThemeId
                                        ThemeShopCard(
                                            theme = theme,
                                            owned = owned,
                                            active = active,
                                            coins = coins,
                                            onAction = {
                                                onBuyOrEquipTheme(theme)
                                                SoundFeedback.purchase(view)
                                                shopBanner = if (owned) "Applied ${theme.name}!" else "Unlocked ${theme.name}!"
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        ShopTab.SKINS -> {
                            item {
                                ShopSectionIntro(
                                    title = "Animated Tile Skins",
                                    subtitle = "Tap any preview bay to open an interactive mini-board test drive!"
                                )
                            }
                            items(CosmeticsCatalog.tileSkins.chunked(2)) { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { skin ->
                                        val owned = skin.id in extraSettings.unlockedTileSkins
                                        val active = skin.id == extraSettings.activeTileSkinId
                                        TileSkinShopCard(
                                            skin = skin,
                                            owned = owned,
                                            active = active,
                                            coins = coins,
                                            onAction = {
                                                onBuyOrEquipTileSkin(skin)
                                                SoundFeedback.purchase(view)
                                                shopBanner = if (owned) "Equipped ${skin.name}!" else "Unlocked ${skin.name}!"
                                            },
                                            onPreview = { previewingTileSkin = skin },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        ShopTab.ICONS -> {
                            item {
                                ShopSectionIntro(
                                    title = "Collectible App Icons",
                                    subtitle = "Switch WordVerse's signature emblem inside your header, Profile & About screen."
                                )
                            }
                            items(CosmeticsCatalog.appIcons.chunked(2)) { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { iconOpt ->
                                        val owned = iconOpt.id in extraSettings.unlockedAppIcons
                                        val active = iconOpt.id == extraSettings.activeAppIconId
                                        AppIconShopCard(
                                            icon = iconOpt,
                                            owned = owned,
                                            active = active,
                                            coins = coins,
                                            onAction = {
                                                onBuyOrEquipAppIcon(iconOpt)
                                                SoundFeedback.purchase(view)
                                                shopBanner = if (owned) "Applied ${iconOpt.name} icon!" else "Unlocked ${iconOpt.name} icon!"
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        ShopTab.AVATARS -> {
                            item {
                                ShopSectionIntro(
                                    title = "Player Avatars",
                                    subtitle = "Stand out on Home, Profile & Leaderboards with 3D sculpted portraits."
                                )
                            }
                            items(CosmeticsCatalog.avatars.chunked(2)) { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { avatar ->
                                        val owned = avatar.id in extraSettings.unlockedAvatars
                                        val active = avatar.id == extraSettings.activeAvatarId
                                        AvatarShopCard(
                                            avatar = avatar,
                                            owned = owned,
                                            active = active,
                                            coins = coins,
                                            onAction = {
                                                onBuyOrEquipAvatar(avatar)
                                                SoundFeedback.purchase(view)
                                                shopBanner = if (owned) "Using ${avatar.name}!" else "Unlocked ${avatar.name}!"
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        ShopTab.STICKERS -> {
                            item {
                                ShopSectionIntro(
                                    title = "3D Sticker Vault",
                                    subtitle = "Every sticker features full 3D artwork with tilt-to-shine in your album!"
                                )
                            }
                            items(allStickers.chunked(2)) { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { sticker ->
                                        val owned = sticker.id in unlockedStickers
                                        val price = CoinShopCatalog.stickerPrice(sticker.rarity)
                                        ShopStickerGridCard(
                                            sticker = sticker,
                                            price = price,
                                            owned = owned,
                                            coins = coins,
                                            onBuy = {
                                                onBuySticker(sticker, price)
                                                SoundFeedback.victory(view)
                                                shopBanner = "Unlocked 3D Sticker: ${sticker.title}!"
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, GoldTrimSoft.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.TipsAndUpdates,
                                    contentDescription = null,
                                    tint = MarigoldSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "Earn coins by clearing progressive stages (1–100), beating the Daily Challenge (+75c), claiming Daily Gifts & spinning the Lucky Wheel!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }

    previewingTileSkin?.let { skin ->
        val owned = skin.id in extraSettings.unlockedTileSkins
        val active = skin.id == extraSettings.activeTileSkinId
        TileSkinPreviewDialog(
            skin = skin,
            owned = owned,
            active = active,
            coins = coins,
            onBuyOrEquip = {
                onBuyOrEquipTileSkin(skin)
                SoundFeedback.purchase(view)
                shopBanner = if (owned) "Equipped ${skin.name}!" else "Unlocked ${skin.name}!"
            },
            onDismiss = { previewingTileSkin = null }
        )
    }
}

@Composable
private fun ShopSectionIntro(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold
        )
        TextButton(
            onClick = onAction,
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Text(
                text = actionLabel,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun LuckyWheelPromoBanner(
    freeSpinAvailable: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("shop_open_wheel_card"),
        shape = RoundedCornerShape(22.dp),
        color = WheelCtaOrange,
        border = BorderStroke(1.8.dp, GoldTrim),
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFEA580C), AccentViolet)
                    )
                )
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = MarigoldBright,
                    shadowElevation = 2.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Casino,
                            contentDescription = "Lucky Spin Wheel",
                            tint = InkOnLight,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Lucky Spin Wheel",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        if (freeSpinAvailable) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = EmeraldBright
                            ) {
                                Text(
                                    text = "FREE SPIN",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkOnLight,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = if (freeSpinAvailable) "Tap now to claim your daily free spin!"
                        else "${CoinShopCatalog.BONUS_SPIN_COIN_COST}c per spin • Win up to 200c & rare stickers",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = "Open Lucky Wheel",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun BackpackPill(
    icon: ImageVector,
    count: Int,
    label: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "$count",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = tint,
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = tint.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}
