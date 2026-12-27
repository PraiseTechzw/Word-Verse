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
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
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
        val density = LocalDensity.current
        val sliceFontPx = with(density) { 10.5.sp.toPx() }
        val wheelLabelPaint = remember(sliceFontPx) {
            android.graphics.Paint().apply {
                isAntiAlias = true
                textSize = sliceFontPx
                textAlign = android.graphics.Paint.Align.CENTER
                typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            }
        }
        val bgTop = MaterialTheme.colorScheme.background
        val bgCard = MaterialTheme.colorScheme.surface
        val onBg = MaterialTheme.colorScheme.onBackground

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            bgTop.copy(alpha = 0.98f),
                            MarigoldContainer.copy(alpha = 0.25f),
                            bgTop.copy(alpha = 0.98f)
                        )
                    )
                )
        ) {
            // Subtle sunburst rays radiating behind the wheel card
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height * 0.50f)
                val rayLen = maxOf(size.width, size.height) * 0.9f
                val rayCount = 12
                for (i in 0 until rayCount) {
                    val startA = i * (360f / rayCount)
                    drawArc(
                        color = MarigoldBright.copy(alpha = 0.06f),
                        startAngle = startA,
                        sweepAngle = 360f / (rayCount * 2),
                        useCenter = true,
                        topLeft = Offset(c.x - rayLen, c.y - rayLen),
                        size = Size(rayLen * 2f, rayLen * 2f)
                    )
                }
            }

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
                    Column {
                        Text(
                            text = "Lucky Wheel",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = onBg
                        )
                        Text(
                            text = "Spin daily for coins, XP & 3D stickers!",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MarigoldContainer,
                            border = BorderStroke(1.2.dp, GoldTrim)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = MarigoldSecondary, modifier = Modifier.size(16.dp))
                                Text("%,d".format(coins), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelLarge, color = OnMarigoldContainer)
                            }
                        }
                        IconButton(onClick = { if (!spinning) onDismiss() }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close lucky wheel", tint = onBg)
                        }
                    }
                }
            }

            // Centered Crisp Lucky Wheel Card
            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .widthIn(max = 410.dp),
                shape = RoundedCornerShape(32.dp),
                color = bgCard,
                shadowElevation = 16.dp,
                border = BorderStroke(2.dp, GoldTrim)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Eyebrow pill
                    Surface(
                        shape = CircleShape,
                        color = if (freeSpinAvailable) EmeraldContainer else MarigoldContainer,
                        border = BorderStroke(1.dp, if (freeSpinAvailable) EmeraldTertiary.copy(alpha = 0.4f) else GoldTrim)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (freeSpinAvailable) Icons.Rounded.AutoAwesome else Icons.Rounded.Casino,
                                contentDescription = null,
                                tint = if (freeSpinAvailable) EmeraldTertiary else MarigoldSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (freeSpinAvailable) "FREE DAILY SPIN READY" else "BONUS SPIN • 50 COINS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                color = if (freeSpinAvailable) OnEmeraldContainer else OnMarigoldContainer
                            )
                        }
                    }

                    // Glossy 8-slice Wheel with gold rim, pearl lights & painted slice labels
                    val hubPrimary = MaterialTheme.colorScheme.primary
                    val hubHighlight = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                    Box(
                        modifier = Modifier
                            .size(286.dp)
                            .clickable(enabled = canSpin) { spin() },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(276.dp)) {
                            val d = size.minDimension
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val sweep = 360f / slices.size
                            val rimWidth = 24f

                            // Outer drop aura & double gold rim
                            drawCircle(color = MarigoldBright.copy(alpha = 0.22f), radius = d / 2f + 8f)
                            drawCircle(color = WheelRimGold, radius = d / 2f)

                            rotate(degrees = rotation.value) {
                                val innerD = d - rimWidth * 2f
                                val innerTopLeft = Offset((size.width - innerD) / 2f, (size.height - innerD) / 2f)
                                val innerSize = Size(innerD, innerD)

                                slices.forEachIndexed { idx, slice ->
                                    val startA = idx * sweep
                                    drawArc(
                                        color = slice.color,
                                        startAngle = startA,
                                        sweepAngle = sweep,
                                        useCenter = true,
                                        topLeft = innerTopLeft,
                                        size = innerSize
                                    )
                                    drawArc(
                                        color = Color.White.copy(alpha = 0.82f),
                                        startAngle = startA,
                                        sweepAngle = sweep,
                                        useCenter = true,
                                        topLeft = innerTopLeft,
                                        size = innerSize,
                                        style = Stroke(width = 3f)
                                    )

                                    // Draw crisp radial prize label inside every slice
                                    val midAngle = startA + sweep / 2f
                                    val shortLabel = when {
                                        slice.label.contains("JACKPOT", true) -> "JACKPOT"
                                        slice.unlockSticker -> "STICKER"
                                        slice.label.contains("XP", true) -> "+${slice.xp} XP"
                                        else -> "+${slice.coins}c"
                                    }
                                    rotate(degrees = midAngle, pivot = Offset(cx, cy)) {
                                        wheelLabelPaint.color = slice.textColor.toArgb()
                                        val tx = cx + innerD * 0.31f
                                        val ty = cy + (wheelLabelPaint.textSize * 0.34f)
                                        drawContext.canvas.nativeCanvas.drawText(shortLabel, tx, ty, wheelLabelPaint)
                                    }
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
                                val px = cx + (cos(ang) * pearlR).toFloat()
                                val py = cy + (sin(ang) * pearlR).toFloat()
                                drawCircle(
                                    color = if (i % 2 == 0) Color.White else Color(0xFFFFF3C4),
                                    radius = if (i % 2 == 0) 6f else 4.5f,
                                    center = Offset(px, py)
                                )
                            }

                            // Glossy center hub with gold collar
                            drawCircle(color = WheelRimGold, radius = d * 0.165f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(hubHighlight, hubPrimary),
                                    center = Offset(cx - 8f, cy - 8f),
                                    radius = d * 0.18f
                                ),
                                radius = d * 0.14f
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                        // Red Top Pointer Arrow with white rivet dot
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = (-6).dp)
                                .size(36.dp),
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
                            color = EmeraldContainer,
                            border = BorderStroke(1.2.dp, EmeraldTertiary.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Won ${s.label} • +${s.coins}c & +${s.xp} XP!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = OnEmeraldContainer,
                                    textAlign = TextAlign.Center
                                )
                                unlockedStickerName?.let { name ->
                                    Text(
                                        text = "NEW 3D STICKER: $name!",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentViolet
                                    )
                                }
                            }
                        }
                    }

                    // Bottom CTA bar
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
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, item.accent.copy(alpha = 0.45f)),
                        shadowElevation = 3.dp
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
                                    Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        text = if (isOwned) item.subtitle else item.unlockHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
    val allClaimed = completedCount >= quests.size
    val overallProgress = (completedCount.toFloat() / quests.size).coerceIn(0f, 1f)
    val countdown = rememberMidnightCountdown()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.6.dp, if (allClaimed) EmeraldBright else GoldTrim),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        modifier = Modifier.size(38.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = if (allClaimed) EmeraldContainer else MarigoldContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (allClaimed) Icons.Rounded.Verified else Icons.Rounded.AssignmentTurnedIn,
                                contentDescription = "Daily Quests",
                                tint = if (allClaimed) EmeraldTertiary else MarigoldSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Daily Quests",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Resets in $countdown",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = if (allClaimed) EmeraldContainer else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "$completedCount/${quests.size}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (allClaimed) EmeraldTertiary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { overallProgress.coerceAtLeast(0.05f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(CircleShape),
                color = if (allClaimed) EmeraldTertiary else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            quests.forEach { quest ->
                val currentValue = when (quest.id) {
                    "quest_play_1" -> player.gamesPlayed
                    "quest_win_1" -> maxOf(player.wins, totalStagesCleared)
                    "quest_score_150" -> player.totalPoints
                    else -> 0
                }
                val clamped = currentValue.coerceAtMost(quest.target)
                val qFraction = (clamped.toFloat() / quest.target.coerceAtLeast(1)).coerceIn(0f, 1f)
                val ready = currentValue >= quest.target
                val claimed = quest.id in player.dailyQuestsClaimed

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = when {
                        claimed -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ready -> EmeraldContainer.copy(alpha = 0.52f)
                        else -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f)
                    },
                    border = BorderStroke(
                        width = if (ready && !claimed) 1.4.dp else 1.dp,
                        color = when {
                            ready && !claimed -> EmeraldTertiary.copy(alpha = 0.55f)
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                claimed -> MaterialTheme.colorScheme.primary
                                ready -> EmeraldTertiary
                                else -> quest.accent.copy(alpha = 0.16f)
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (claimed || ready) Icons.Rounded.Check else quest.icon,
                                    contentDescription = quest.title,
                                    tint = if (claimed || ready) Color.White else quest.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = quest.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = quest.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { if (claimed) 1f else qFraction.coerceAtLeast(0.04f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(5.dp)
                                        .clip(CircleShape),
                                    color = if (claimed || ready) EmeraldTertiary else quest.accent,
                                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                )
                                Text(
                                    text = "$clamped/${quest.target}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (ready && !claimed) {
                            Button(
                                onClick = { onClaimQuest(quest) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("claim_${quest.id}"),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldTertiary,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Claim\n+${quest.rewardCoins}c", fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (claimed) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f) else MarigoldContainer
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (claimed) Icons.Rounded.DoneAll else Icons.Rounded.MonetizationOn,
                                            contentDescription = "Reward",
                                            tint = if (claimed) MaterialTheme.colorScheme.primary else MarigoldSecondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (claimed) "DONE" else "${quest.rewardCoins}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp,
                                            color = if (claimed) MaterialTheme.colorScheme.primary else OnMarigoldContainer
                                        )
                                    }
                                    if (!claimed) {
                                        Text(
                                            text = "+${quest.rewardXp} XP",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = OnMarigoldContainer.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (allClaimed) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Celebration, contentDescription = null, tint = EmeraldTertiary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "All daily quests claimed! Fresh quests arrive tomorrow.",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnEmeraldContainer
                        )
                    }
                }
            }
        }
    }
}
