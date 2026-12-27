package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.ExtraSettingsState
import com.example.data.PlayerInventoryState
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

private enum class ShopTab(val label: String) {
    BOOSTERS("Boosters"),
    THEMES("Themes"),
    SKINS("Tile Skins"),
    AVATARS("Avatars"),
    STICKERS("Stickers")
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
    onOpenLuckyWheel: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val view = LocalView.current
    var shopBanner by remember { mutableStateOf<String?>(null) }
    var activeShopTab by remember { mutableStateOf(ShopTab.BOOSTERS) }

    val lockedStickers = remember(unlockedStickers) {
        GamificationCatalog.stickers.filter { it.id !in unlockedStickers }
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
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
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
                        Text(
                            text = "Coin Shop",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Power-ups, hints & 3D stickers",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MarigoldContainer,
                        border = BorderStroke(1.4.dp, GoldTrim),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = "Coin balance",
                                tint = MarigoldSecondary,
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

                AnimatedVisibility(visible = !shopBanner.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldContainer,
                        border = BorderStroke(1.dp, EmeraldTertiary.copy(alpha = 0.4f))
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

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ShopTab.entries) { tab ->
                        val selected = tab == activeShopTab
                        FilterChip(
                            selected = selected,
                            onClick = {
                                SoundFeedback.tap(view)
                                activeShopTab = tab
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("shop_tab_${tab.name.lowercase()}")
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Inventory Strip showing current owned boosters
                    if (activeShopTab == ShopTab.BOOSTERS) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, GoldTrim),
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "YOUR BACKPACK",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    InventoryBadge(
                                        icon = Icons.Rounded.Lightbulb,
                                        count = inventory.hintTokens,
                                        label = "Hints",
                                        tint = MarigoldSecondary,
                                        bg = MarigoldContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    InventoryBadge(
                                        icon = Icons.Rounded.MoreTime,
                                        count = inventory.timeBoosts,
                                        label = "+20s",
                                        tint = AccentCyan,
                                        bg = AccentCyanContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    InventoryBadge(
                                        icon = Icons.Rounded.Bolt,
                                        count = inventory.doubleRewardRounds,
                                        label = "2× Runs",
                                        tint = CobaltPrimary,
                                        bg = CobaltContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    InventoryBadge(
                                        icon = Icons.Rounded.AcUnit,
                                        count = inventory.streakFreezes,
                                        label = "Freeze",
                                        tint = EmeraldTertiary,
                                        bg = EmeraldContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Power-ups & Boosters section
                    item {
                        Text(
                            text = "Power-Ups & Boosters",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    items(CoinShopCatalog.bundles, key = { it.id }) { bundle ->
                        val ownedCount = when (bundle.kind) {
                            ShopItemKind.HINT_TOKENS -> inventory.hintTokens
                            ShopItemKind.TIME_BOOSTS -> inventory.timeBoosts
                            ShopItemKind.DOUBLE_REWARDS -> inventory.doubleRewardRounds
                            ShopItemKind.STREAK_FREEZE -> inventory.streakFreezes
                        }
                        val canAfford = coins >= bundle.costCoins
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (bundle.badge != null) 1.6.dp else 1.2.dp,
                                color = if (bundle.badge != null) GoldTrim else GoldTrimSoft
                            ),
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(bundle.container),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = bundle.icon,
                                        contentDescription = bundle.title,
                                        tint = bundle.accent,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = bundle.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        bundle.badge?.let { tag ->
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = bundle.accent.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = tag,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = bundle.accent,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = bundle.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                    Text(
                                        text = "Owned: $ownedCount",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = bundle.accent
                                    )
                                }
                                Button(
                                    onClick = {
                                        onBuyBundle(bundle)
                                        SoundFeedback.correct(view)
                                        shopBanner = "Purchased ${bundle.title}!"
                                    },
                                    enabled = canAfford,
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (canAfford) CobaltPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (canAfford) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("buy_${bundle.id}")
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "Buy",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.MonetizationOn,
                                                contentDescription = null,
                                                tint = if (canAfford) MarigoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "${bundle.costCoins}",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bonus Spin Wheel shortcut
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .clickable {
                                    onDismiss()
                                    onOpenLuckyWheel()
                                }
                                .testTag("shop_open_wheel_card"),
                            shape = RoundedCornerShape(22.dp),
                            color = CobaltPrimary,
                            border = BorderStroke(1.5.dp, GoldTrim)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(CobaltPrimary, AccentViolet)
                                        )
                                    )
                                    .padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(46.dp),
                                        shape = CircleShape,
                                        color = MarigoldBright
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Rounded.Casino,
                                                contentDescription = null,
                                                tint = InkOnLight,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Lucky Spin Wheel",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = if (freeSpinAvailable) "Your FREE daily spin is ready!"
                                            else "${CoinShopCatalog.BONUS_SPIN_COIN_COST} coins per spin • Win up to 200c & stickers",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.9f)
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
                    }

                    if (activeShopTab == ShopTab.THEMES) {
                        item {
                            Text(
                                text = "App Color Themes",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        items(CosmeticsCatalog.themes, key = { it.id }) { theme ->
                            val owned = theme.id in extraSettings.unlockedThemes
                            val active = theme.id == extraSettings.activeThemeId
                            ThemeShopCard(
                                theme = theme,
                                owned = owned,
                                active = active,
                                coins = coins,
                                onAction = {
                                    onBuyOrEquipTheme(theme)
                                    shopBanner = if (owned) "Applied ${theme.name}!" else "Unlocked ${theme.name}!"
                                }
                            )
                        }
                    }

                    if (activeShopTab == ShopTab.SKINS) {
                        item {
                            Text(
                                text = "Animated Tile Skins",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        items(CosmeticsCatalog.tileSkins, key = { it.id }) { skin ->
                            val owned = skin.id in extraSettings.unlockedTileSkins
                            val active = skin.id == extraSettings.activeTileSkinId
                            TileSkinShopCard(
                                skin = skin,
                                owned = owned,
                                active = active,
                                coins = coins,
                                onAction = {
                                    onBuyOrEquipTileSkin(skin)
                                    shopBanner = if (owned) "Equipped ${skin.name}!" else "Unlocked ${skin.name}!"
                                }
                            )
                        }
                    }

                    if (activeShopTab == ShopTab.AVATARS) {
                        item {
                            Text(
                                text = "Player Avatars",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        items(CosmeticsCatalog.avatars, key = { it.id }) { avatar ->
                            val owned = avatar.id in extraSettings.unlockedAvatars
                            val active = avatar.id == extraSettings.activeAvatarId
                            AvatarShopCard(
                                avatar = avatar,
                                owned = owned,
                                active = active,
                                coins = coins,
                                onAction = {
                                    onBuyOrEquipAvatar(avatar)
                                    shopBanner = if (owned) "Using ${avatar.name}!" else "Unlocked ${avatar.name}!"
                                }
                            )
                        }
                    }

                    // Buy Locked 3D Stickers Directly
                    if (activeShopTab == ShopTab.STICKERS && lockedStickers.isNotEmpty()) {
                        item {
                            Text(
                                text = "Unlock 3D Stickers",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(lockedStickers, key = { it.id }) { sticker ->
                                    val price = CoinShopCatalog.stickerPrice(sticker.rarity)
                                    val canAfford = coins >= price
                                    val preview = if (LocalInspectionMode.current && sticker.drawableRes != null) {
                                        painterResource(sticker.drawableRes)
                                    } else null
                                    Surface(
                                        modifier = Modifier.width(154.dp),
                                        shape = RoundedCornerShape(22.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.4.dp, sticker.accent.copy(alpha = 0.35f)),
                                        shadowElevation = 2.dp
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                modifier = Modifier.size(64.dp),
                                                shape = RoundedCornerShape(16.dp),
                                                color = sticker.container
                                            ) {
                                                if (sticker.drawableRes != null) {
                                                    AsyncImage(
                                                        model = sticker.drawableRes,
                                                        contentDescription = sticker.title,
                                                        placeholder = preview,
                                                        error = preview,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            sticker.fallbackIcon,
                                                            contentDescription = sticker.title,
                                                            tint = sticker.accent,
                                                            modifier = Modifier.size(34.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = sticker.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = sticker.rarity,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = sticker.accent
                                            )
                                            Button(
                                                onClick = {
                                                    onBuySticker(sticker, price)
                                                    SoundFeedback.victory(view)
                                                    shopBanner = "Unlocked 3D Sticker: ${sticker.title}!"
                                                },
                                                enabled = canAfford,
                                                shape = RoundedCornerShape(50),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .testTag("buy_sticker_${sticker.id}")
                                            ) {
                                                Icon(
                                                    Icons.Rounded.MonetizationOn,
                                                    contentDescription = null,
                                                    tint = if (canAfford) MarigoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("$price", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // How to earn coins info tip
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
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
                                    text = "Earn coins by clearing stages, finishing Daily Quests, claiming your Daily Gift, and spinning the Lucky Wheel!",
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
}

@Composable
private fun InventoryBadge(
    icon: ImageVector,
    count: Int,
    label: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            Text(
                text = "$count",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = tint
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = tint.copy(alpha = 0.9f),
                maxLines = 1
            )
        }
    }
}
