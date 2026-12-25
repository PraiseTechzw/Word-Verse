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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
 * Interactive 8-slice Fortune Wheel with real spring deceleration, ticker arrow,
 * free daily spin + 50-coin bonus spins, confetti win overlay, and mystery 3D sticker rewards!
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
        // Top pointer is at 270 degrees (12 o'clock). Center of slice targetIndex should land at 270.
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
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .widthIn(max = 420.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Lucky Spin Wheel", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = if (freeSpinAvailable) "1 FREE daily spin ready!" else "Bonus spin: 50 coins",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (freeSpinAvailable) EmeraldTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { if (!spinning) onDismiss() }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close lucky wheel")
                        }
                    }

                    // Interactive Spin Wheel Canvas
                    Box(
                        modifier = Modifier
                            .size(252.dp)
                            .clickable(enabled = canSpin) { spin() },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(240.dp)) {
                            val d = size.minDimension
                            val topLeft = Offset((size.width - d) / 2f, (size.height - d) / 2f)
                            val arcSize = Size(d, d)
                            val sweep = 360f / slices.size

                            rotate(degrees = rotation.value) {
                                slices.forEachIndexed { idx, slice ->
                                    drawArc(
                                        color = slice.color,
                                        startAngle = idx * sweep,
                                        sweepAngle = sweep,
                                        useCenter = true,
                                        topLeft = topLeft,
                                        size = arcSize
                                    )
                                    // Slice border
                                    drawArc(
                                        color = Color.White,
                                        startAngle = idx * sweep,
                                        sweepAngle = sweep,
                                        useCenter = true,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = 3.5f)
                                    )
                                    // Decorative shiny gem dot near outer rim
                                    val midRad = Math.toRadians((idx * sweep + sweep / 2f).toDouble())
                                    val dotR = d * 0.36f
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.85f),
                                        radius = 6f,
                                        center = Offset(
                                            size.width / 2f + (cos(midRad) * dotR).toFloat(),
                                            size.height / 2f + (sin(midRad) * dotR).toFloat()
                                        )
                                    )
                                }
                            }
                            // Outer rim ring
                            drawCircle(
                                color = MarigoldBright,
                                radius = d / 2f,
                                style = Stroke(width = 10f)
                            )
                            // Center button cap
                            drawCircle(color = Color.White, radius = d * 0.14f)
                            drawCircle(color = CobaltPrimary, radius = d * 0.10f)
                        }
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MarigoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        // Top Ticker Pointer
                        Canvas(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = (-4).dp)
                                .size(30.dp)
                        ) {
                            val path = Path().apply {
                                moveTo(size.width / 2f, size.height)
                                lineTo(0f, 0f)
                                lineTo(size.width, 0f)
                                close()
                            }
                            drawPath(path, color = CoralError)
                            drawPath(path, color = Color.White, style = Stroke(width = 3f))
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
                                modifier = Modifier.padding(12.dp),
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

                    Button(
                        onClick = { spin() },
                        enabled = canSpin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("spin_wheel_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            when {
                                spinning -> "Spinning..."
                                freeSpinAvailable -> "SPIN FREE NOW!"
                                coins >= 50 -> "Spin Again (50 coins)"
                                else -> "Need 50 coins"
                            }
                        )
                    }
                    Text(
                        text = "Your balance: $coins coins",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            ConfettiBurstOverlay(triggerKey = confettiKey)
        }
    }
}

/**
 * Interactive 3D Sticker Album Dialog with drag-to-tilt physics, holographic shine,
 * and a detailed inspect view on tap.
 */
@Composable
fun StickerAlbumDialog(
    unlockedStickers: Set<String>,
    onDismiss: () -> Unit
) {
    var inspected by remember { mutableStateOf<StickerItem?>(null) }
    val unlockedCount = GamificationCatalog.stickers.count { it.id in unlockedStickers }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 28.dp)
                .widthIn(max = 460.dp)
                .heightIn(max = 640.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("3D Sticker Album", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "$unlockedCount/${GamificationCatalog.stickers.size} collected • Drag stickers to tilt!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close sticker album")
                    }
                }

                LinearProgressIndicator(
                    progress = { unlockedCount.toFloat() / GamificationCatalog.stickers.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = AccentViolet,
                    trackColor = AccentVioletContainer
                )

                inspected?.let { item ->
                    val isOwned = item.id in unlockedStickers
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = if (isOwned) item.container else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, item.accent.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Interactive3DStickerCard(
                                sticker = item,
                                unlocked = isOwned,
                                size = 90.dp,
                                showLabel = false
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (isOwned) item.subtitle else item.unlockHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = item.accent.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = if (isOwned) item.rarity else "HOW TO UNLOCK",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = item.accent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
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
                                size = 128.dp,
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
 * Interactive Daily Quests panel with animated progress bars and Claim buttons.
 */
@Composable
fun InteractiveQuestsCard(
    player: PlayerProfileState,
    totalStagesCleared: Int,
    onClaimQuest: (DailyQuestDef) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Daily Quests", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${player.dailyQuestsClaimed.size}/${GamificationCatalog.dailyQuests.size} done",
                    style = MaterialTheme.typography.labelSmall,
                    color = CobaltPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            GamificationCatalog.dailyQuests.forEach { quest ->
                val currentValue = when (quest.id) {
                    "quest_play_1" -> player.gamesPlayed
                    "quest_win_1" -> maxOf(player.wins, totalStagesCleared)
                    "quest_score_150" -> player.totalPoints
                    else -> 0
                }
                val progress = (currentValue.toFloat() / quest.target).coerceIn(0f, 1f)
                val ready = currentValue >= quest.target
                val claimed = quest.id in player.dailyQuestsClaimed

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (claimed) EmeraldContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(quest.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(quest.icon, contentDescription = null, tint = quest.accent, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(quest.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "+${quest.rewardCoins} coins • +${quest.rewardXp} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (ready) EmeraldTertiary else quest.accent,
                                trackColor = Color.White.copy(alpha = 0.7f)
                            )
                        }
                        if (claimed) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Claimed",
                                tint = EmeraldTertiary,
                                modifier = Modifier.size(28.dp)
                            )
                        } else if (ready) {
                            Button(
                                onClick = { onClaimQuest(quest) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("claim_${quest.id}"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Claim", fontSize = 12.sp)
                            }
                        } else {
                            Text(
                                text = "${currentValue.coerceAtMost(quest.target)}/${quest.target}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
