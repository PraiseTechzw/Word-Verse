package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PlayerInventoryState
import com.example.data.PlayerProfileState
import com.example.data.local.LocalGameProgress
import com.example.data.local.LocalStageProgress
import com.example.games.DailyQuestDef
import com.example.games.Difficulty
import com.example.games.GameCatalog
import com.example.games.GameCategory
import com.example.games.GameDefinition
import com.example.games.GamificationCatalog
import com.example.ui.components.HomeAchievementsBannerCard
import com.example.ui.components.InteractiveQuestsCard
import com.example.ui.components.XpLevelBar
import com.example.ui.components.rememberMidnightCountdown
import com.example.ui.components.rememberPulseScale
import com.example.ui.theme.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.data.ExtraSettingsState
import com.example.games.CosmeticsCatalog
import com.example.util.UpdateCheckResult
import java.util.Calendar

@Composable
fun HomeScreen(
    player: PlayerProfileState,
    extraSettings: ExtraSettingsState = ExtraSettingsState(),
    inventory: PlayerInventoryState = PlayerInventoryState(),
    updateState: UpdateCheckResult = UpdateCheckResult.Idle,
    dailyChallengeCompleted: Boolean = false,
    progressMap: Map<Int, LocalGameProgress>,
    stageProgressMap: Map<Pair<Int, Int>, LocalStageProgress>,
    dailyClaimed: Boolean,
    freeSpinAvailable: Boolean,
    isSignedIn: Boolean,
    onClaimDaily: () -> Unit,
    onClaimQuest: (DailyQuestDef) -> Unit,
    onOpenSpinWheel: () -> Unit,
    onOpenStickerAlbum: () -> Unit,
    onOpenTrophyHall: () -> Unit,
    onOpenCoinShop: () -> Unit = {},
    onOpenUpdates: () -> Unit = {},
    onLaunchDailyChallenge: (GameDefinition, Difficulty) -> Unit = { g, _ -> },
    onSelectDifficulty: (Difficulty) -> Unit,
    onLaunchGame: (GameDefinition) -> Unit,
    onOpenCategory: (GameCategory) -> Unit
) {
    var dismissUpdateBanner by remember { mutableStateOf(false) }
    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val featuredChallengeGame = remember(dayOfYear) {
        GameCatalog.dailyGame(dayOfYear + 13)
    }
    val featuredChallengeStage = remember(dayOfYear) {
        listOf(8, 24, 48, 72, 92)[dayOfYear % 5]
    }
    val featuredChallengeTier = remember(featuredChallengeStage) {
        GameCatalog.stageTierFor(featuredChallengeStage)
    }
    val featuredChallengeDiff = remember(featuredChallengeStage) {
        GameCatalog.difficultyForStage(featuredChallengeStage)
    }
    val equippedAvatar = remember(extraSettings.activeAvatarId) {
        CosmeticsCatalog.avatarById(extraSettings.activeAvatarId)
    }
    val avatarPreview = if (LocalInspectionMode.current && equippedAvatar.drawableRes != null) {
        painterResource(equippedAvatar.drawableRes)
    } else null
    val dailyGame = GameCatalog.dailyGame(Calendar.getInstance().get(Calendar.DAY_OF_YEAR))
    val aiMaster = GameCatalog.byNumber(61)
    val wordStory = GameCatalog.byNumber(41)
    val totalStagesCleared = stageProgressMap.values.count { it.cleared }
    val totalStarsEarned = stageProgressMap.values.sumOf { it.stars }
    val nextStageDisplay = (totalStagesCleared + 1).coerceAtMost(GameCatalog.TOTAL_STAGES)

    val aiPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_ai_master) else null
    val trophyPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_daily_trophy) else null
    val kingdomPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_kingdom_banner) else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Greeting + Streak & Coins pills with crisp captions below
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f).padding(top = 2.dp)
                ) {
                    if (equippedAvatar.drawableRes != null) {
                        Surface(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .clickable { onOpenCoinShop() },
                            shape = CircleShape,
                            border = BorderStroke(2.dp, equippedAvatar.ringColor)
                        ) {
                            AsyncImage(
                                model = equippedAvatar.drawableRes,
                                contentDescription = equippedAvatar.name,
                                placeholder = avatarPreview,
                                error = avatarPreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Text(
                        text = "Hi, ${player.displayName.substringBefore(" ")}!",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TopMetricPill(
                        icon = Icons.Rounded.LocalFireDepartment,
                        value = "${player.streakDays}",
                        caption = "Streak",
                        iconTint = WheelCtaOrange,
                        bg = MaterialTheme.colorScheme.surfaceVariant
                    )
                    TopMetricPill(
                        icon = Icons.Rounded.MonetizationOn,
                        value = "%,d".format(player.coins),
                        caption = "Shop",
                        iconTint = MarigoldBright,
                        bg = MaterialTheme.colorScheme.surfaceVariant,
                        onClick = onOpenCoinShop,
                        testTag = "home_coins_shop_pill"
                    )
                }
            }
        }

        // 1b. Subtle Update Available Banner (dismissible, opens Updates Hub)
        if (updateState is UpdateCheckResult.UpdateAvailable && !dismissUpdateBanner) {
            item {
                AnimatedVisibility(visible = true) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenUpdates() }
                            .testTag("home_update_banner"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = "Update available",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "WordVerse ${updateState.latestVersion} is ready",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Tap to view release notes & download",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                    maxLines = 1
                                )
                            }
                            IconButton(onClick = { dismissUpdateBanner = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss update banner",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Gold-Trimmed XP Level Bar + Cute Smiling Mascot Orb on right
        item {
            XpLevelBar(
                xp = player.xp,
                streakDays = player.streakDays,
                onOpenStickers = onOpenStickerAlbum
            )
        }

        // 3. Dual Gold-Trimmed Action Cards: Lucky Wheel & 3D Stickers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val spinPulse = rememberPulseScale(enabled = freeSpinAvailable, minScale = 0.99f, maxScale = 1.02f)
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = spinPulse
                            scaleY = spinPulse
                        }
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenSpinWheel() }
                        .testTag("open_spin_wheel_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, GoldTrim),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MiniWheelBadge(modifier = Modifier.size(40.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Lucky Wheel",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = if (freeSpinAvailable) "FREE SPIN ready" else "50c bonus spin",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (freeSpinAvailable) EmeraldTertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenStickerAlbum() }
                        .testTag("open_stickers_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, GoldTrim),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(AccentVioletContainer, MarigoldContainer)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MarigoldSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "3D Stickers",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = "Collect & Complete",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 3b. Coin Shop & Active Boosters Bar
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpenCoinShop() }
                    .testTag("home_coin_shop_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.3.dp, GoldTrimSoft),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = RoundedCornerShape(11.dp),
                        color = MarigoldContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Storefront,
                                contentDescription = "Coin Shop",
                                tint = MarigoldSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Coin Shop & Boosters",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        Text(
                            text = "Hints: ${inventory.hintTokens} • +20s: ${inventory.timeBoosts} • 2×: ${inventory.doubleRewardRounds} • Freeze: ${inventory.streakFreezes}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = "SHOP",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // 3c. Daily Featured Challenge 3D Hero Card (+75 Bonus Coins & +50 XP)
        item {
            val dcCountdown = rememberMidnightCountdown()
            val dcHeroPreview = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_daily_challenge_hero_1798365106573)
            } else null
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable {
                        onLaunchDailyChallenge(featuredChallengeGame, featuredChallengeDiff)
                    }
                    .testTag("home_daily_challenge_card"),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1E1B4B),
                border = BorderStroke(2.dp, if (dailyChallengeCompleted) EmeraldBright else GoldTrim),
                shadowElevation = 5.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = R.drawable.img_daily_challenge_hero_1798365106573,
                        contentDescription = "Daily Featured Challenge 3D lightning medal and treasure pouch",
                        placeholder = dcHeroPreview,
                        error = dcHeroPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Deep indigo scrim on the left for crisp typography readability
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to (if (dailyChallengeCompleted) Color(0xFF064E3B) else Color(0xFF191547)).copy(alpha = 0.94f),
                                    0.55f to (if (dailyChallengeCompleted) Color(0xFF065F46) else Color(0xFF281F68)).copy(alpha = 0.78f),
                                    1.0f to Color.Transparent
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = if (dailyChallengeCompleted) EmeraldBright else MarigoldBright
                                ) {
                                    Text(
                                        text = if (dailyChallengeCompleted) "CLEARED" else "DAILY CHALLENGE",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.7.sp,
                                        color = InkOnLight,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = featuredChallengeTier.accent.copy(alpha = 0.9f)
                                ) {
                                    Text(
                                        text = featuredChallengeTier.label.uppercase(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.52f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = "Reset countdown",
                                        tint = MarigoldBright,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = dcCountdown,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = featuredChallengeGame.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (dailyChallengeCompleted) {
                                    "Bonus claimed today! Play again anytime."
                                } else {
                                    "Stage $featuredChallengeStage • Win for bonus treasure"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = if (dailyChallengeCompleted) "✓ Claimed" else "+75c • +50 XP",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MarigoldBright,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (dailyChallengeCompleted) EmeraldBright else MarigoldBright,
                                shadowElevation = 3.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (dailyChallengeCompleted) "REPLAY" else "PLAY",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InkOnLight
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = InkOnLight,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Theme + Gold-Trimmed Campaign Card with Curved Nature Artwork
        item {
            val campaignColor = if (player.darkMode) {
                LocalAppTheme.current.primaryLight
            } else {
                MaterialTheme.colorScheme.primary
            }
            val campaignTrim = if (LocalAppTheme.current.id == "classic") GoldTrim else MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onLaunchGame(dailyGame) }
                    .testTag("hero_daily_card"),
                shape = RoundedCornerShape(24.dp),
                color = campaignColor,
                border = BorderStroke(2.dp, campaignTrim),
                shadowElevation = 5.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Right-side kingdom artwork masked cleanly under a themed curve
                    AsyncImage(
                        model = R.drawable.img_kingdom_banner,
                        contentDescription = "WordVerse 9,000-stage campaign artwork",
                        placeholder = kingdomPreview,
                        error = kingdomPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(0.56f)
                            .align(Alignment.CenterEnd)
                    )
                    // Smooth curved wave dividing artwork from left text
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val wave = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(w * 0.56f, 0f)
                            cubicTo(
                                w * 0.68f, h * 0.34f,
                                w * 0.38f, h * 0.66f,
                                w * 0.52f, h
                            )
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(wave, color = campaignColor)
                        val strokePath = Path().apply {
                            moveTo(w * 0.56f, 0f)
                            cubicTo(
                                w * 0.68f, h * 0.34f,
                                w * 0.38f, h * 0.66f,
                                w * 0.52f, h
                            )
                        }
                        drawPath(strokePath, color = campaignTrim.copy(alpha = 0.78f), style = Stroke(width = 5f))
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                            .fillMaxWidth(0.56f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Campaign",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = " | 9,000",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        Text(
                            text = "Stage $nextStageDisplay: ${dailyGame.title}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "$totalStarsEarned★ ",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                            repeat(3) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = MarigoldBright,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.5.dp, GoldTrim),
                            shadowElevation = 3.dp
                        ) {
                            Text(
                                text = "PLAY NOW",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkOnLight,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. Sculpted 3D Sticker Collection Shelf
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "STICKER COLLECTION",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    letterSpacing = 1.1.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenStickerAlbum() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                val shelfItems = listOf(
                    Triple("sticker_owl", R.drawable.sticker_3d_owl, "smart"),
                    Triple("sticker_flame", R.drawable.sticker_3d_flame, "streak"),
                    Triple("sticker_rocket", R.drawable.sticker_3d_rocket, "fast"),
                    Triple("sticker_chest", R.drawable.sticker_3d_chest, "rewards"),
                    Triple("sticker_crown", R.drawable.sticker_3d_crown, "champion")
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Sculpted cream wooden shelf bar behind sticker bases
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .align(Alignment.BottomCenter)
                            .shadow(4.dp, RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp),
                        color = ShelfSurface,
                        border = BorderStroke(1.dp, ShelfEdge)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .align(Alignment.BottomCenter)
                                .background(ShelfEdge.copy(alpha = 0.7f))
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        shelfItems.forEach { (id, drawable, caption) ->
                            val owned = id in player.unlockedStickers
                            val previewPainter = if (LocalInspectionMode.current) painterResource(drawable) else null
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenStickerAlbum() },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .graphicsLayer { alpha = if (owned) 1f else 0.42f },
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White,
                                    shadowElevation = if (owned) 6.dp else 1.dp,
                                    border = BorderStroke(2.dp, Color.White)
                                ) {
                                    AsyncImage(
                                        model = drawable,
                                        contentDescription = caption,
                                        placeholder = previewPainter,
                                        error = previewPainter,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = caption,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (owned) InkOnLight else InkMuted.copy(alpha = 0.65f),
                                    maxLines = 1,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Gold-Trimmed Daily Quests Card
        item {
            InteractiveQuestsCard(
                player = player,
                totalStagesCleared = totalStagesCleared,
                onClaimQuest = onClaimQuest
            )
        }

        // 6b. Animated 3D Achievements Trophy Hall Card
        item {
            HomeAchievementsBannerCard(
                player = player,
                onOpenTrophyHall = onOpenTrophyHall
            )
        }

        // 7. Progressive Difficulty Roadmap Strip (replaces manual Beginner/Intermediate/Expert chips)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.3.dp, GoldTrimSoft)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Progressive Challenge Roadmap",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "100 stages per game • gets tougher automatically",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = "Auto-scaling difficulty",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        com.example.games.StageTier.entries.forEach { tier ->
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                color = tier.container.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, tier.accent.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 7.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = tier.label,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = tier.accent,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = tier.rangeLabel,
                                        fontSize = 8.sp,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = tier.accent.copy(alpha = 0.85f),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = tier.multiplierText,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = tier.accent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 8. Daily Gift + AI Word Master Spotlight Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val dailyPulse = rememberPulseScale(enabled = !dailyClaimed, minScale = 0.99f, maxScale = 1.02f)
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = dailyPulse
                            scaleY = dailyPulse
                        }
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onClaimDaily() }
                        .testTag("claim_daily_reward_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, if (dailyClaimed) GoldTrimSoft else GoldTrim)
                ) {
                    Column {
                        AsyncImage(
                            model = R.drawable.img_daily_trophy,
                            contentDescription = "Daily reward trophy",
                            placeholder = trophyPreview,
                            error = trophyPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)
                        )
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (dailyClaimed) "Reward Claimed" else "Daily Gift!",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (dailyClaimed) EmeraldTertiary else MarigoldSecondary
                            )
                            Text(
                                text = if (dailyClaimed) "Streak: ${player.streakDays}d" else "Coins + 100 pts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onLaunchGame(aiMaster) }
                        .testTag("ai_master_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, GoldTrimSoft)
                ) {
                    Column {
                        AsyncImage(
                            model = R.drawable.img_ai_master,
                            contentDescription = "AI Word Master owl artwork",
                            placeholder = aiPreview,
                            error = aiPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)
                        )
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "AI Word Master",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isSignedIn) "Live Gemini duel" else "Sign in for AI",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 9. Explore 8 Categories
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Explore 8 Collections", style = MaterialTheme.typography.titleLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(GameCategory.entries) { category ->
                        val count = GameCatalog.byCategory(category).size
                        val stickerRes = when (category) {
                            GameCategory.CLASSIC -> R.drawable.game_3d_classic
                            GameCategory.BRAIN -> R.drawable.game_3d_brain
                            GameCategory.SPEED -> R.drawable.game_3d_speed
                            GameCategory.VOCAB -> R.drawable.game_3d_vocab
                            GameCategory.CREATIVE -> R.drawable.game_3d_creative
                            GameCategory.MULTIPLAYER -> R.drawable.game_3d_arena
                            GameCategory.ADVANCED -> R.drawable.game_3d_ai
                            GameCategory.BONUS -> R.drawable.game_3d_bonus
                        }
                        val catPreview = if (LocalInspectionMode.current) painterResource(stickerRes) else null
                        Surface(
                            modifier = Modifier
                                .width(126.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onOpenCategory(category) },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.2.dp, category.accent.copy(alpha = 0.28f)),
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                AsyncImage(
                                    model = stickerRes,
                                    contentDescription = "${category.shortTitle} 3D icon",
                                    placeholder = catPreview,
                                    error = catPreview,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(60.dp).clip(RoundedCornerShape(16.dp))
                                )
                                Text(category.shortTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("$count games", style = MaterialTheme.typography.labelSmall, color = category.accent)
                            }
                        }
                    }
                }
            }
        }

        // Quick Word Story shortcut
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onLaunchGame(wordStory) },
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, GoldTrimSoft)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MarigoldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = MarigoldSecondary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Word Story Lab", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Create a story from random words", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Rounded.PlayCircleFilled, contentDescription = "Play Word Story", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun TopMetricPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    caption: String,
    iconTint: Color,
    bg: Color,
    onClick: (() -> Unit)? = null,
    testTag: String? = null
) {
    val clickMod = if (onClick != null) {
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .let { if (testTag != null) it.testTag(testTag) else it }
    } else Modifier
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = clickMod
    ) {
        Surface(
            shape = CircleShape,
            color = bg,
            border = BorderStroke(1.dp, GoldTrimSoft)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(icon, contentDescription = caption, tint = iconTint, modifier = Modifier.size(16.dp))
                Text(
                    text = value,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = if (onClick != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (onClick != null) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun MiniWheelBadge(modifier: Modifier = Modifier) {
    val wheelPrimary = MaterialTheme.colorScheme.primary
    val wheelSecondary = MarigoldBright
    Canvas(modifier = modifier) {
        val d = size.minDimension
        val topLeft = Offset((size.width - d) / 2f, (size.height - d) / 2f)
        val arcSize = Size(d, d)
        val colors = listOf(wheelPrimary, wheelSecondary, Color.White, wheelPrimary, wheelSecondary, Color.White, wheelPrimary, wheelSecondary)
        val sweep = 360f / colors.size
        colors.forEachIndexed { idx, col ->
            drawArc(col, idx * sweep, sweep, true, topLeft, arcSize)
            drawArc(Color.White, idx * sweep, sweep, true, topLeft, arcSize, style = Stroke(2f))
        }
        drawCircle(WheelRimGold, radius = d / 2f, style = Stroke(5f))
        drawCircle(Color.White, radius = d * 0.16f)
    }
}
