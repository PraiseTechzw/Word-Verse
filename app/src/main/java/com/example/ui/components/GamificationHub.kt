package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.PlayerProfileState
import com.example.games.DailyQuestDef
import com.example.games.GamificationCatalog
import com.example.games.StickerItem
import com.example.games.WheelSlice
import com.example.ui.theme.*
import com.example.util.SoundFeedback
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Glossy 8-slice Lucky Spin Wheel matching WordVerse's Daily Bonus design:
 * pastel Sticker Album backdrop peek, sculpted gold rim with pearl dots,
 * red pointer arrow, glossy blue star center, and bold orange SPIN FREE NOW! CTA.
 */
@Composable
fun DailyLuckyWheelDialog(
    coins: Int,
    freeSpinAvailable: Boolean,
    onClaimSpin: suspend (WheelSlice, Boolean) -> String?,
    onDismiss: () -> Unit
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val slices = GamificationCatalog.wheelSlices
    val rotation = remember { Animatable(0f) }
    var spinning by remember { mutableStateOf(false) }
    var wonSlice by remember { mutableStateOf<WheelSlice?>(null) }
    var unlockedStickerName by remember { mutableStateOf<String?>(null) }
    var confettiKey by remember { mutableStateOf<Int?>(null) }

    val canSpin = !spinning && (freeSpinAvailable || coins >= 50)

    fun spin() {
        if (!canSpin) return
        spinning = true
        wonSlice = null
        unlockedStickerName = null
        val isFree = freeSpinAvailable
        val targetIndex = Random.nextInt(slices.size)
        val sweep = 360f / slices.size
        val sliceCenter = targetIndex * sweep + sweep / 2f
        val extraTurns = 360f * 5
        val targetMod = ((270f - sliceCenter) % 360f + 360f) % 360f
        val currentMod = ((rotation.value % 360f) + 360f) % 360f
        val delta = (targetMod - currentMod + 360f) % 360f
        val finalAngle = rotation.value + extraTurns + delta

        SoundFeedback.tap(view)
        scope.launch {
            rotation.animateTo(
                targetValue = finalAngle,
                animationSpec = tween(durationMillis = 3200, easing = FastOutSlowInEasing)
            )
            val chosen = slices[targetIndex]
            val unlockedTitle = onClaimSpin(chosen, isFree)
            wonSlice = chosen
            unlockedStickerName = unlockedTitle
            confettiKey = (confettiKey ?: 0) + 1
            SoundFeedback.victory(view)
            spinning = false
        }
    }

    Dialog(
        onDismissRequest = { if (!spinning) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamCanvas.copy(alpha = 0.96f))
        ) {
            // Subtle Sticker Album pastel grid backdrop matching the Daily Bonus showcase
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "WordVerse",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MarigoldSecondary
                    )
                    Text(
                        text = "Daily Bonus",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkOnLight
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, GoldTrimSoft)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = MarigoldBright, modifier = Modifier.size(16.dp))
                                Text("$coins", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge, color = InkOnLight)
                            }
                        }
                        IconButton(onClick = { if (!spinning) onDismiss() }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close lucky wheel", tint = InkOnLight)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Sticker Album",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkOnLight
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Soft decorative 4-col sticker preview tiles behind the centered Wheel Card
                Row(
                    modifier = Modifier.fillMaxWidth().alpha(0.92f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GamificationCatalog.stickers.take(4).forEach { st ->
                        val preview = if (LocalInspectionMode.current && st.drawableRes != null) painterResource(st.drawableRes) else null
                        Surface(
                            modifier = Modifier.weight(1f).aspectRatio(1f),
                            shape = RoundedCornerShape(16.dp),
                            color = st.container
                        ) {
                            if (st.drawableRes != null) {
                                AsyncImage(
                                    model = st.drawableRes,
                                    contentDescription = st.title,
                                    placeholder = preview,
                                    error = preview,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.padding(6.dp).clip(RoundedCornerShape(12.dp))
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(st.fallbackIcon, contentDescription = st.title, tint = st.accent, modifier = Modifier.size(32.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Centered Crisp White Lucky Wheel Card
            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .widthIn(max = 400.dp),
                shape = RoundedCornerShape(30.dp),
                color = Color.White,
                shadowElevation = 14.dp,
                border = BorderStroke(1.5.dp, GoldTrimSoft)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Glossy 8-slice Wheel with gold rim & pearl dots
                    val hubPrimary = MaterialTheme.colorScheme.primary
                    val hubHighlight = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                    Box(
                        modifier = Modifier
                            .size(268.dp)
                            .clickable(enabled = canSpin) { spin() },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(256.dp)) {
                            val d = size.minDimension
                            val topLeft = Offset((size.width - d) / 2f, (size.height - d) / 2f)
                            val arcSize = Size(d, d)
                            val sweep = 360f / slices.size
                            val rimWidth = 22f

                            // Outer sculpted gold rim base
                            drawCircle(color = WheelRimGold, radius = d / 2f)

                            rotate(degrees = rotation.value) {
                                val innerD = d - rimWidth * 2f
                                val innerTopLeft = Offset((size.width - innerD) / 2f, (size.height - innerD) / 2f)
                                val innerSize = Size(innerD, innerD)

                                slices.forEachIndexed { idx, slice ->
                                    drawArc(
                                        color = slice.color,
                                        startAngle = idx * sweep,
                                        sweepAngle = sweep,
                                        useCenter = true,
                                        topLeft = innerTopLeft,
                                        size = innerSize
                                    )
                                    drawArc(
                                        color = Color.White.copy(alpha = 0.85f),
                                        startAngle = idx * sweep,
                                        sweepAngle = sweep,
                                        useCenter = true,
                                        topLeft = innerTopLeft,
                                        size = innerSize,
                                        style = Stroke(width = 3.5f)
                                    )
                                }
                            }

                            // Gold rim border ring + glowing white pearl studs
                            drawCircle(
                                color = MarigoldBright,
                                radius = d / 2f - rimWidth * 0.5f,
                                style = Stroke(width = rimWidth * 0.72f)
                            )
                            val pearlCount = 16
                            val pearlR = d / 2f - rimWidth * 0.5f
                            for (i in 0 until pearlCount) {
                                val ang = Math.toRadians((i * (360.0 / pearlCount)))
                                drawCircle(
                                    color = Color.White,
                                    radius = 5.5f,
                                    center = Offset(
                                        size.width / 2f + (cos(ang) * pearlR).toFloat(),
                                        size.height / 2f + (sin(ang) * pearlR).toFloat()
                                    )
                                )
                            }

                            // Glossy royal-blue center hub with gold collar
                            drawCircle(color = WheelRimGold, radius = d * 0.165f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(hubHighlight, hubPrimary),
                                    center = Offset(size.width / 2f - 8f, size.height / 2f - 8f),
                                    radius = d * 0.18f
                                ),
                                radius = d * 0.14f
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        // Red Top Pointer Arrow with white rivet dot
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = (-6).dp)
                                .size(34.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val path = Path().apply {
                                    moveTo(size.width / 2f, size.height)
                                    lineTo(2f, 2f)
                                    lineTo(size.width - 2f, 2f)
                                    close()
                                }
                                drawPath(path, color = CoralError)
                                drawPath(path, color = Color.White, style = Stroke(width = 3f))
                                drawCircle(color = Color.White, radius = 4.5f, center = Offset(size.width / 2f, 10f))
                            }
                        }
                    }

                    // Prize readout banner
                    wonSlice?.let { s ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = EmeraldContainer
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Won: ${s.label} (+${s.coins} coins, +${s.xp} XP)!",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EmeraldTertiary,
                                    textAlign = TextAlign.Center
                                )
                                unlockedStickerName?.let { name ->
                                    Text(
                                        text = "NEW 3D STICKER: $name!",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AccentViolet
                                    )
                                }
                            }
                        }
                    }

                    // Bottom bar matching reference: label on left + fiery orange pill CTA on right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (freeSpinAvailable) "1 FREE SPIN\nDAILY!" else "BONUS SPIN\n50 COINS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkOnLight,
                                textAlign = TextAlign.Center,
                                lineHeight = 13.sp
                            )
                        }
                        Button(
                            onClick = { spin() },
                            enabled = canSpin,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .testTag("spin_wheel_button"),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WheelCtaOrange,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                        ) {
                            Text(
                                text = when {
                                    spinning -> "SPINNING..."
                                    freeSpinAvailable -> "SPIN FREE NOW!"
                                    coins >= 50 -> "SPIN AGAIN!"
                                    else -> "NEED 50 COINS"
                                },
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            ConfettiBurstOverlay(triggerKey = confettiKey)
        }
    }
}

/**
 * Bright pastel 3D Sticker Album Dialog with drag-to-tilt cards and die-cut tile grid.
 */
@Composable
fun StickerAlbumDialog(
    unlockedStickers: Set<String>,
    coins: Int = 0,
    onBuySticker: ((StickerItem, Int) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var inspected by remember { mutableStateOf<StickerItem?>(null) }
    val unlockedCount = GamificationCatalog.stickers.count { it.id in unlockedStickers }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 28.dp)
                .widthIn(max = 460.dp)
                .heightIn(max = 650.dp),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.background,
            shadowElevation = 14.dp,
            border = BorderStroke(1.5.dp, GoldTrimSoft)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Sticker Album", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
                        Text(
                            text = "$unlockedCount/${GamificationCatalog.stickers.size} collected • Drag to tilt in 3D!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close sticker album", tint = MaterialTheme.colorScheme.onBackground)
                    }
                }

                LinearProgressIndicator(
                    progress = { unlockedCount.toFloat() / GamificationCatalog.stickers.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                inspected?.let { item ->
                    val isOwned = item.id in unlockedStickers
                    val price = com.example.games.CoinShopCatalog.stickerPrice(item.rarity)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = BorderStroke(1.5.dp, item.accent.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Interactive3DStickerCard(
                                    sticker = item,
                                    unlocked = isOwned,
                                    size = 86.dp,
                                    showLabel = false
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkOnLight)
                                    Text(
                                        text = if (isOwned) item.subtitle else item.unlockHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = item.accent.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = if (isOwned) item.rarity else "HOW TO UNLOCK",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = item.accent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            if (!isOwned && onBuySticker != null) {
                                val canAfford = coins >= price
                                Button(
                                    onClick = { onBuySticker(item, price) },
                                    enabled = canAfford,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("album_buy_${item.id}")
                                ) {
                                    Icon(
                                        Icons.Rounded.MonetizationOn,
                                        contentDescription = null,
                                        tint = if (canAfford) MarigoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (canAfford) "Unlock Now for $price Coins" else "Need $price Coins (You have $coins)",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    items(GamificationCatalog.stickers, key = { it.id }) { sticker ->
                        Box(contentAlignment = Alignment.Center) {
                            Interactive3DStickerCard(
                                sticker = sticker,
                                unlocked = sticker.id in unlockedStickers,
                                size = 132.dp,
                                showLabel = true,
                                onTap = { inspected = sticker }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Gold-trimmed Daily Quests card matching Image 1's clean check-circle rows & coin badges.
 */
@Composable
fun InteractiveQuestsCard(
    player: PlayerProfileState,
    totalStagesCleared: Int,
    onClaimQuest: (DailyQuestDef) -> Unit
) {
    val quests = GamificationCatalog.dailyQuests
    val completedCount = player.dailyQuestsClaimed.size
    val overallProgress = (completedCount.toFloat() / quests.size).coerceIn(0f, 1f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, GoldTrim),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Daily Quests", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Text(
                    text = "$completedCount/${quests.size}",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LinearProgressIndicator(
                progress = { overallProgress.coerceAtLeast(0.06f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            quests.forEach { quest ->
                val currentValue = when (quest.id) {
                    "quest_play_1" -> player.gamesPlayed
                    "quest_win_1" -> maxOf(player.wins, totalStagesCleared)
                    "quest_score_150" -> player.totalPoints
                    else -> 0
                }
                val ready = currentValue >= quest.target
                val claimed = quest.id in player.dailyQuestsClaimed

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    claimed -> MaterialTheme.colorScheme.primary
                                    ready -> EmeraldTertiary
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (claimed || ready) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Text(
                        text = quest.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (ready && !claimed) FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (ready && !claimed) {
                        Button(
                            onClick = { onClaimQuest(quest) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("claim_${quest.id}"),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("Claim +${quest.rewardCoins}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${quest.rewardCoins}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = "Coins",
                                tint = MarigoldBright,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
