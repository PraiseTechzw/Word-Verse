package com.example.ui.screens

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PlayerProfileState
import com.example.data.local.LocalGameProgress
import com.example.data.local.LocalStageProgress
import com.example.games.DailyQuestDef
import com.example.games.Difficulty
import com.example.games.GameCatalog
import com.example.games.GameCategory
import com.example.games.GameDefinition
import com.example.games.GamificationCatalog
import com.example.ui.components.Interactive3DStickerCard
import com.example.ui.components.InteractiveQuestsCard
import com.example.ui.components.XpLevelBar
import com.example.ui.components.rememberPulseScale
import com.example.ui.theme.*
import java.util.Calendar

@Composable
fun HomeScreen(
    player: PlayerProfileState,
    progressMap: Map<Int, LocalGameProgress>,
    stageProgressMap: Map<Pair<Int, Int>, LocalStageProgress>,
    dailyClaimed: Boolean,
    freeSpinAvailable: Boolean,
    isSignedIn: Boolean,
    onClaimDaily: () -> Unit,
    onClaimQuest: (DailyQuestDef) -> Unit,
    onOpenSpinWheel: () -> Unit,
    onOpenStickerAlbum: () -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onLaunchGame: (GameDefinition) -> Unit,
    onOpenCategory: (GameCategory) -> Unit
) {
    val dailyGame = GameCatalog.dailyGame(Calendar.getInstance().get(Calendar.DAY_OF_YEAR))
    val aiMaster = GameCatalog.byNumber(61)
    val wordStory = GameCatalog.byNumber(41)
    val wordKingdom = GameCatalog.byNumber(63)
    val completedCount = progressMap.values.count { it.completed }
    val totalStagesCleared = stageProgressMap.values.count { it.cleared }
    val totalStarsEarned = stageProgressMap.values.sumOf { it.stars }

    val heroPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_word_hero) else null
    val aiPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_ai_master) else null
    val trophyPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_daily_trophy) else null
    val kingdomPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_kingdom_banner) else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Greeting + Stats Pills
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hello, ${player.displayName.substringBefore(" ")}",
                        style = MaterialTheme.typography.headlineLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$completedCount of 90 games mastered • ${if (isSignedIn) "Cloud Synced" else "Offline Mode"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatPill(Icons.Rounded.LocalFireDepartment, "${player.streakDays}", AccentCoral, AccentCoralContainer)
                    StatPill(Icons.Rounded.MonetizationOn, "${player.coins}", MarigoldSecondary, MarigoldContainer)
                }
            }
        }

        // XP Level Bar with Live Interactive Mascot Illustration
        item {
            XpLevelBar(
                xp = player.xp,
                streakDays = player.streakDays,
                onOpenStickers = onOpenStickerAlbum
            )
        }

        // Interactive Arcade Strip: Spin Wheel + 3D Sticker Book
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val spinPulse = rememberPulseScale(enabled = freeSpinAvailable, minScale = 0.99f, maxScale = 1.025f)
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
                    color = if (freeSpinAvailable) MarigoldContainer else MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(MarigoldSecondary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Casino, contentDescription = null, tint = MarigoldSecondary, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Lucky Wheel", style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            Text(
                                text = if (freeSpinAvailable) "FREE spin!" else "50c bonus",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (freeSpinAvailable) EmeraldTertiary else MaterialTheme.colorScheme.onSurfaceVariant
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
                    color = AccentVioletContainer
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(AccentViolet.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AccentViolet, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("3D Stickers", style = MaterialTheme.typography.titleSmall, maxLines = 1, color = InkOnLight)
                            Text(
                                text = "${player.unlockedStickers.size}/${GamificationCatalog.stickers.size} owned",
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentViolet
                            )
                        }
                    }
                }
            }
        }

        // Hero Banner Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .clickable { onLaunchGame(dailyGame) }
                    .testTag("hero_daily_card"),
                shape = RoundedCornerShape(26.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                    AsyncImage(
                        model = R.drawable.img_word_hero,
                        contentDescription = "WordVerse daily challenge banner",
                        placeholder = heroPreview,
                        error = heroPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xE0111B4F), Color(0x55111B4F), Color.Transparent)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(20.dp)
                            .fillMaxWidth(0.68f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(50), color = MarigoldBright) {
                            Text(
                                text = "DAILY CHALLENGE #${dailyGame.number}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF181C2E),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = dailyGame.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            maxLines = 2
                        )
                        Text(
                            text = dailyGame.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(shape = RoundedCornerShape(12.dp), color = Color.White) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = CobaltPrimary, modifier = Modifier.size(16.dp))
                                Text("Play Now", style = MaterialTheme.typography.labelMedium, color = CobaltPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Difficulty Selector Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Play Level", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Difficulty.entries.forEach { diff ->
                        val selected = player.preferredDifficulty == diff
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectDifficulty(diff) },
                            label = { Text("${diff.label} (${diff.pointsMultiplier}×)") },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        )
                    }
                }
            }
        }

        // 900-Stage Campaign Progress Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("campaign_progress_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "900-Stage Campaign",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "$totalStagesCleared/${GameCatalog.TOTAL_STAGES} Stages • 3 Levels (2,700 Challenges)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MarigoldContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = MarigoldSecondary, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "$totalStarsEarned/${GameCatalog.MAX_TOTAL_STARS}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkOnLight
                                )
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { (totalStagesCleared.toFloat() / GameCatalog.TOTAL_STAGES).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = CobaltPrimary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // Interactive 3D Stickers Shelf (drag to tilt & tap to bounce!)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("3D Sticker Shelf", style = MaterialTheme.typography.titleLarge)
                    TextButton(
                        onClick = onOpenStickerAlbum,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Open Album (${player.unlockedStickers.size}/${GamificationCatalog.stickers.size})")
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(GamificationCatalog.stickers.take(5), key = { it.id }) { sticker ->
                        Interactive3DStickerCard(
                            sticker = sticker,
                            unlocked = sticker.id in player.unlockedStickers,
                            size = 112.dp,
                            showLabel = true,
                            onTap = onOpenStickerAlbum
                        )
                    }
                }
            }
        }

        // Interactive Daily Quests
        item {
            InteractiveQuestsCard(
                player = player,
                totalStagesCleared = totalStagesCleared,
                onClaimQuest = onClaimQuest
            )
        }

        // Dual Spotlight Row: Daily Reward + AI Word Master
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Daily Reward Card
                val dailyPulse = rememberPulseScale(enabled = !dailyClaimed, minScale = 0.99f, maxScale = 1.025f)
                Card(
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
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                                text = if (dailyClaimed) "Streak: ${player.streakDays}d" else "Tap for coins +100 pts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // AI Word Master Spotlight
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onLaunchGame(aiMaster) }
                        .testTag("ai_master_card"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                                color = CobaltPrimary
                            )
                            Text(
                                text = "Live Gemini word duel",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 8 Category Quick Launchers
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Explore 8 Collections (90 Games)", style = MaterialTheme.typography.titleLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(GameCategory.entries) { category ->
                        val count = GameCatalog.byCategory(category).size
                        Surface(
                            modifier = Modifier
                                .width(138.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenCategory(category) },
                            shape = RoundedCornerShape(18.dp),
                            color = category.container
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(category.accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(category.icon, contentDescription = null, tint = category.accent, modifier = Modifier.size(20.dp))
                                }
                                Text(
                                    text = category.shortTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkOnLight
                                )
                                Text(
                                    text = "$count games",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = category.accent
                                )
                            }
                        }
                    }
                }
            }
        }

        // Word Kingdom Adventure Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onLaunchGame(wordKingdom) },
                shape = RoundedCornerShape(24.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                    AsyncImage(
                        model = R.drawable.img_kingdom_banner,
                        contentDescription = "Word Kingdom floating island castle",
                        placeholder = kingdomPreview,
                        error = kingdomPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC101830))))
                    )
                    Row(
                        modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Word Kingdom & Adventure", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text("Conquer quests, mysteries & Word Story AI", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                        }
                        FilledTonalButton(
                            onClick = { onLaunchGame(wordStory) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Word Story")
                        }
                    }
                }
            }
        }

        // Popular Quick Plays
        item {
            Text("Quick Launch Favorites", style = MaterialTheme.typography.titleLarge)
        }
        val favorites = listOf(11, 1, 3, 18, 5, 21, 71, 45).map { GameCatalog.byNumber(it) }
        items(favorites.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { game ->
                    val best = progressMap[game.number]?.bestScore ?: 0
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onLaunchGame(game) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(game.category.container),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(game.icon, contentDescription = null, tint = game.category.accent, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(game.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = if (best > 0) "Best: $best" else game.modeTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun StatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    bg: Color
) {
    Surface(shape = RoundedCornerShape(50), color = bg) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, color = InkOnLight)
        }
    }
}
