package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ExtraSettingsState
import com.example.data.PlayerInventoryState
import com.example.data.PlayerProfileState
import com.example.data.local.LocalGameProgress
import com.example.data.local.LocalMatchHistory
import com.example.data.local.LocalStageProgress
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.signOutFromGoogle
import com.example.games.AchievementBadge
import com.example.games.CosmeticsCatalog
import com.example.games.GameCatalog
import com.example.games.GamificationCatalog
import com.example.ui.components.AchievementDetailDialog
import com.example.ui.components.AchievementsHeroBanner
import com.example.ui.components.AnimatedAchievementTileCard
import com.example.ui.components.BadgeProgressState
import com.example.ui.components.CategoryMasteryCard
import com.example.ui.components.DeveloperContactCard
import com.example.ui.components.StreakActivityCalendarCard
import com.example.ui.components.XpLevelBar
import com.example.ui.components.computeBadgeProgress
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltPrimaryDark
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldTrim
import com.example.ui.theme.GoldTrimSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAppTheme
import com.example.ui.theme.MarigoldBright
import com.example.ui.theme.MarigoldContainer
import com.example.ui.theme.MarigoldSecondary
import com.example.util.SoundFeedback

@Composable
fun ProfileScreen(
    player: PlayerProfileState,
    extraSettings: ExtraSettingsState,
    inventory: PlayerInventoryState = PlayerInventoryState(),
    progressMap: Map<Int, LocalGameProgress>,
    stageProgressMap: Map<Pair<Int, Int>, LocalStageProgress>,
    recentMatches: List<LocalMatchHistory>,
    totalStagesCleared: Int,
    totalStarsEarned: Int,
    isSignedIn: Boolean,
    userEmail: String?,
    onUpdateName: (String) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onOpenStickerAlbum: () -> Unit,
    onOpenTrophyHall: () -> Unit,
    onOpenCoinShop: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onAuthChanged: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var editingName by remember { mutableStateOf(false) }
    var nameDraft by remember(player.displayName) { mutableStateOf(player.displayName) }
    var signingIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var inspectedBadge by remember { mutableStateOf<AchievementBadge?>(null) }

    val cardBorder = if (player.darkMode) GoldTrim.copy(alpha = 0.35f) else GoldTrim
    val cardBorderSoft = if (player.darkMode) MaterialTheme.colorScheme.outlineVariant else GoldTrimSoft
    val currentLevel = remember(player.xp) { GamificationCatalog.levelForXp(player.xp) }
    val currentRank = remember(currentLevel) { GamificationCatalog.rankTitleForLevel(currentLevel) }

    val badgeProgressMap = remember(player, progressMap, stageProgressMap) {
        GameCatalog.badges.associate { it.id to computeBadgeProgress(it, player, progressMap, stageProgressMap) }
    }
    val featuredBadges = remember(badgeProgressMap) {
        GameCatalog.badges.sortedWith(
            compareByDescending<AchievementBadge> { badgeProgressMap[it.id]?.unlocked == true }
                .thenByDescending { badgeProgressMap[it.id]?.fraction ?: 0f }
                .thenBy { it.tier.rankOrder }
        ).take(4)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top Bar Header with Settings Gear Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Profile",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = currentRank,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (player.darkMode) MarigoldBright else GoldDeep
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, cardBorder),
                    shadowElevation = 2.dp
                ) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("open_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Open settings",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 2. Hero Identity Card with Floating Level Badge
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.6.dp, cardBorder),
                shadowElevation = 3.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Subtle sunlit top accent banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(66.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = if (player.darkMode) 0.35f else 0.16f),
                                        MaterialTheme.colorScheme.secondary.copy(alpha = if (player.darkMode) 0.25f else 0.16f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val equippedAvatar = remember(extraSettings.activeAvatarId) {
                            CosmeticsCatalog.avatarById(extraSettings.activeAvatarId)
                        }
                        val avatarPreview = if (LocalInspectionMode.current && equippedAvatar.drawableRes != null) {
                            painterResource(equippedAvatar.drawableRes)
                        } else null
                        Box(contentAlignment = Alignment.Center) {
                            Surface(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(CircleShape)
                                    .clickable { onOpenCoinShop() },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                border = BorderStroke(3.dp, equippedAvatar.ringColor),
                                shadowElevation = 6.dp
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.linearGradient(
                                                listOf(equippedAvatar.bgStart, equippedAvatar.bgEnd)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (equippedAvatar.drawableRes != null) {
                                        AsyncImage(
                                            model = equippedAvatar.drawableRes,
                                            contentDescription = equippedAvatar.name,
                                            placeholder = avatarPreview,
                                            error = avatarPreview,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                                        )
                                    } else {
                                        Text(
                                            text = player.displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "W",
                                            style = MaterialTheme.typography.headlineLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .offset(y = 10.dp),
                                shape = RoundedCornerShape(50),
                                color = MarigoldBright,
                                border = BorderStroke(1.5.dp, Color.White),
                                shadowElevation = 3.dp
                            ) {
                                Text(
                                    text = "LV. $currentLevel",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF3E2200),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        if (editingName) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = nameDraft,
                                    onValueChange = { nameDraft = it.take(40) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { onUpdateName(nameDraft); editingName = false },
                                    shape = RoundedCornerShape(50)
                                ) { Text("Save") }
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = player.displayName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                IconButton(onClick = { editingName = true }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit display name",
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSignedIn) EmeraldTertiary.copy(alpha = 0.13f)
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (isSignedIn) EmeraldTertiary.copy(alpha = 0.4f) else cardBorderSoft
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSignedIn) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                    contentDescription = null,
                                    tint = if (isSignedIn) EmeraldTertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isSignedIn) userEmail ?: "Signed in with Google" else "Offline Guest Mode",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSignedIn) EmeraldTertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        authError?.let {
                            Text(it, color = CoralError, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        if (isSignedIn) {
                            OutlinedButton(
                                onClick = {
                                    signOutFromGoogle(credentialManager, scope) { onAuthChanged() }
                                },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.2.dp, cardBorderSoft),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sign Out", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = {
                                    signingIn = true
                                    authError = null
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = { signingIn = false; onAuthChanged() },
                                        onAuthError = { signingIn = false; authError = it },
                                        scope = scope,
                                        onAuthCancelled = { signingIn = false }
                                    )
                                },
                                enabled = !signingIn,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_sign_in_button")
                            ) {
                                if (signingIn) {
                                    CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(modifier = Modifier.size(22.dp), shape = CircleShape, color = Color.White) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    painter = painterResource(R.drawable.ic_google_g),
                                                    contentDescription = "Google logo",
                                                    tint = Color.Unspecified,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        Text("Sign in with Google to Sync", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Stats Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileMetricBox(
                        label = "POINTS",
                        value = "%,d".format(player.totalPoints),
                        icon = Icons.Rounded.EmojiEvents,
                        bg = MaterialTheme.colorScheme.surface,
                        accent = MaterialTheme.colorScheme.primary,
                        borderColor = cardBorderSoft,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileMetricBox(
                        label = "COINS • SHOP",
                        value = "%,d".format(player.coins),
                        icon = Icons.Rounded.MonetizationOn,
                        bg = MaterialTheme.colorScheme.surface,
                        accent = MarigoldSecondary,
                        borderColor = cardBorder,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onOpenCoinShop() }
                            .testTag("profile_coins_shop_box")
                    )
                    ProfileMetricBox(
                        label = "STREAK",
                        value = "${player.streakDays}d",
                        icon = Icons.Rounded.LocalFireDepartment,
                        bg = MaterialTheme.colorScheme.surface,
                        accent = Color(0xFFF4511E),
                        borderColor = cardBorderSoft,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileMetricBox(
                        label = "STAGES CLEARED",
                        value = "$totalStagesCleared / ${GameCatalog.TOTAL_STAGES}",
                        icon = Icons.Rounded.AutoAwesome,
                        bg = MaterialTheme.colorScheme.surface,
                        accent = EmeraldTertiary,
                        borderColor = cardBorderSoft,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileMetricBox(
                        label = "STARS EARNED",
                        value = "$totalStarsEarned / ${GameCatalog.MAX_TOTAL_STARS}",
                        icon = Icons.Rounded.Star,
                        bg = MaterialTheme.colorScheme.surface,
                        accent = MarigoldBright,
                        borderColor = cardBorderSoft,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3b. Category Mastery Bars across all 8 collections
        item {
            CategoryMasteryCard(
                progressMap = progressMap,
                stageProgressMap = stageProgressMap,
                darkMode = player.darkMode
            )
        }

        // 3c. 28-Day Streak & Play Activity Heatmap Calendar
        item {
            StreakActivityCalendarCard(
                player = player,
                recentMatches = recentMatches,
                darkMode = player.darkMode
            )
        }

        // 4. XP Level Bar + 3D Sticker & Trophy Duo
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                XpLevelBar(
                    xp = player.xp,
                    streakDays = player.streakDays,
                    onOpenStickers = onOpenStickerAlbum
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CollectionShortcutCard(
                        drawableRes = R.drawable.sticker_3d_crown,
                        title = "3D Stickers",
                        subtitle = "${player.unlockedStickers.size}/${GamificationCatalog.stickers.size} collected",
                        borderColor = cardBorder,
                        onClick = onOpenStickerAlbum,
                        modifier = Modifier.weight(1f).testTag("profile_stickers_button")
                    )
                    CollectionShortcutCard(
                        drawableRes = R.drawable.ach_3d_gold,
                        title = "Trophy Hall",
                        subtitle = "${player.unlockedBadges.size}/${GameCatalog.badges.size} earned",
                        borderColor = cardBorder,
                        onClick = onOpenTrophyHall,
                        modifier = Modifier.weight(1f).testTag("profile_trophy_shortcut_button")
                    )
                }
                OutlinedButton(
                    onClick = onOpenCoinShop,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.3.dp, cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("profile_open_coin_shop_button")
                ) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = MarigoldSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Coin Shop • ${inventory.hintTokens} Hints • ${inventory.timeBoosts} +20s • ${inventory.streakFreezes} Freeze",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 5. Consistent Settings Card + Full Settings Navigation
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Preferences & Settings",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    TextButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("profile_all_settings_link")
                    ) {
                        Text("All Settings", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, cardBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SettingsToggleRow(
                            icon = Icons.Rounded.DarkMode,
                            iconTint = MaterialTheme.colorScheme.primary,
                            title = "Dark Theme",
                            subtitle = "${LocalAppTheme.current.name} • ${if (player.darkMode) "Dark" else "Light"}",
                            checked = player.darkMode,
                            onCheckedChange = onToggleDarkMode,
                            testTag = "profile_dark_mode_switch"
                        )
                        HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                        SettingsToggleRow(
                            icon = Icons.Rounded.VolumeUp,
                            iconTint = EmeraldTertiary,
                            title = "Sound Effects",
                            subtitle = "Chimes & victory fanfare",
                            checked = player.soundEnabled,
                            onCheckedChange = { enabled ->
                                onToggleSound(enabled)
                                if (enabled) SoundFeedback.tap(view)
                            },
                            testTag = "profile_sound_switch"
                        )
                        HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                        SettingsToggleRow(
                            icon = Icons.Rounded.Vibration,
                            iconTint = MarigoldSecondary,
                            title = "Haptic Feedback",
                            subtitle = "Tactile taps & celebrations",
                            checked = extraSettings.hapticsEnabled,
                            onCheckedChange = { enabled ->
                                onToggleHaptics(enabled)
                                if (enabled) SoundFeedback.tap(view)
                            },
                            testTag = "profile_haptics_switch"
                        )
                        HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenSettings() }
                                .padding(vertical = 6.dp)
                                .testTag("profile_open_settings_row"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SettingsIconBadge(Icons.Rounded.Tune, AccentViolet)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "More Settings & Account",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Difficulty, hints, reminders, sync & about",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Open full settings",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // 6. Animated 3D Achievements Trophy Hall Showcase
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Achievements (${player.unlockedBadges.size}/${GameCatalog.badges.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                TextButton(
                    onClick = onOpenTrophyHall,
                    modifier = Modifier.testTag("profile_see_all_achievements")
                ) {
                    Text("See All", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
        item {
            AchievementsHeroBanner(
                player = player,
                onOpenTrophyHall = onOpenTrophyHall
            )
        }
        items(featuredBadges.chunked(2).withIndex().toList()) { (rowIdx, pair) ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEachIndexed { colIdx, badge ->
                    val prog = badgeProgressMap[badge.id] ?: BadgeProgressState(0, badge.target, false)
                    AnimatedAchievementTileCard(
                        badge = badge,
                        progress = prog,
                        index = rowIdx * 2 + colIdx,
                        onClick = { inspectedBadge = badge },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
        item {
            Button(
                onClick = onOpenTrophyHall,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("profile_open_trophy_hall_button"),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open Full Trophy Hall (${player.unlockedBadges.size}/${GameCatalog.badges.size})", fontWeight = FontWeight.Bold)
            }
        }

        // 7. Recent Games
        if (recentMatches.isNotEmpty()) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                    Text("Recent Games", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                }
            }
            items(recentMatches.take(8), key = { it.id }) { m ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, cardBorderSoft),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.gameTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${m.difficulty} • ${m.durationSeconds}s",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (m.won) EmeraldContainer else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "${if (m.won) "WIN " else ""}+${m.score}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (m.won) EmeraldTertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            DeveloperContactCard(borderColor = cardBorderSoft)
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }

    inspectedBadge?.let { badge ->
        val prog = badgeProgressMap[badge.id] ?: BadgeProgressState(0, badge.target, false)
        AchievementDetailDialog(
            badge = badge,
            progress = prog,
            onDismiss = { inspectedBadge = null }
        )
    }
}

@Composable
private fun ProfileMetricBox(
    label: String,
    value: String,
    icon: ImageVector,
    bg: Color,
    accent: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = bg,
        border = BorderStroke(1.2.dp, borderColor),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CollectionShortcutCard(
    drawableRes: Int,
    title: String,
    subtitle: String,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, borderColor),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(12.dp),
                color = MarigoldContainer,
                border = BorderStroke(1.dp, Color.White),
                shadowElevation = 2.dp
            ) {
                AsyncImage(
                    model = drawableRes,
                    contentDescription = title,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
