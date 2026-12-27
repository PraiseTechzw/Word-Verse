package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.LocalStageProgress
import com.example.games.Difficulty
import com.example.games.GameCatalog
import com.example.games.GameDefinition
import com.example.games.StageTier
import com.example.ui.theme.*
import com.example.util.SoundFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private fun tierIcon(tier: StageTier): ImageVector = when (tier) {
    StageTier.WARM_UP -> Icons.Rounded.Spa
    StageTier.RISING -> Icons.Rounded.Waves
    StageTier.SKILLED -> Icons.Rounded.Shield
    StageTier.MASTER -> Icons.Rounded.AutoAwesome
    StageTier.LEGEND -> Icons.Rounded.WorkspacePremium
}

private fun nodeHorizontalFraction(index: Int): Float {
    // Graceful serpentine S-curve oscillating between left (0.20), center (0.50), and right (0.80)
    val wave = sin(index * (PI / 2.2)).toFloat()
    return 0.5f + wave * 0.28f
}

private fun cubicBezierPoint(t: Float, p0: Offset, p1: Offset, p2: Offset, p3: Offset): Offset {
    val u = 1f - t
    val tt = t * t
    val uu = u * u
    val uuu = uu * u
    val ttt = tt * t
    return Offset(
        x = uuu * p0.x + 3f * uu * t * p1.x + 3f * u * tt * p2.x + ttt * p3.x,
        y = uuu * p0.y + 3f * uu * t * p1.y + 3f * u * tt * p2.y + ttt * p3.y
    )
}

/**
 * Interactive 100-Stage Storybook Roadmap Picker with winding Bézier trail,
 * milestone citadels, animated traveling beacon, floating owl marker, and auto-scroll.
 */
@Composable
fun StagePickerDialog(
    game: GameDefinition,
    @Suppress("UNUSED_PARAMETER") difficulty: Difficulty = Difficulty.BEGINNER,
    stageProgressMap: Map<Pair<Int, Int>, LocalStageProgress>,
    @Suppress("UNUSED_PARAMETER") onSelectDifficulty: (Difficulty) -> Unit = {},
    onSelectStage: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val isPreview = LocalInspectionMode.current

    val clearedCount = remember(game.number, stageProgressMap) {
        (1..GameCatalog.STAGES_PER_GAME).count { stage ->
            stageProgressMap[game.number to stage]?.cleared == true
        }
    }
    val starsTotal = remember(game.number, stageProgressMap) {
        (1..GameCatalog.STAGES_PER_GAME).sumOf { stage ->
            stageProgressMap[game.number to stage]?.stars ?: 0
        }
    }
    val highestCleared = remember(game.number, stageProgressMap) {
        (1..GameCatalog.STAGES_PER_GAME).lastOrNull { stage ->
            stageProgressMap[game.number to stage]?.cleared == true
        } ?: 0
    }
    val nextUnlockedStage = (highestCleared + 1).coerceAtMost(GameCatalog.STAGES_PER_GAME)
    val nextTier = GameCatalog.stageTierFor(nextUnlockedStage)
    var activeTier by remember(game.number, nextTier) { mutableStateOf(nextTier) }
    var launchingStage by remember { mutableStateOf<Int?>(null) }

    val tierStages = remember(activeTier) {
        (activeTier.startStage..activeTier.endStage).toList()
    }

    val listState = rememberLazyListState()
    val tierAccent by animateColorAsState(activeTier.accent, tween(360), label = "tierAccentAnim")
    val tierContainer by animateColorAsState(activeTier.container, tween(360), label = "tierContainerAnim")

    // Infinite animations: traveling orb along active path, bobbing marker, pulsing current node
    val infinite = rememberInfiniteTransition(label = "roadmapAnim")
    val travelerProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "travelerT"
    )
    val bobOffsetY by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bobY"
    )
    val haloScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.38f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "haloScale"
    )
    val haloAlpha by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "haloAlpha"
    )
    val arrowNudge by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "arrowNudge"
    )

    // Smooth auto-scroll to current unlocked stage inside the active tier
    LaunchedEffect(activeTier, nextUnlockedStage) {
        val targetIdx = tierStages.indexOf(nextUnlockedStage)
        if (targetIdx >= 0) {
            delay(120L)
            listState.animateScrollToItem((targetIdx - 1).coerceAtLeast(0))
        } else {
            listState.animateScrollToItem(0)
        }
    }

    fun launchStageWithHop(stage: Int) {
        if (launchingStage != null) return
        SoundFeedback.tap(view)
        launchingStage = stage
        val tier = GameCatalog.stageTierFor(stage)
        val idx = (tier.startStage..tier.endStage).indexOf(stage)
        scope.launch {
            if (tier == activeTier && idx >= 0) {
                listState.animateScrollToItem((idx - 1).coerceAtLeast(0))
            }
            delay(200L)
            onSelectStage(stage)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .widthIn(max = 460.dp)
                .heightIn(max = 720.dp),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 18.dp,
            border = BorderStroke(1.8.dp, GoldTrim)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // === Header ===
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(46.dp),
                        shape = RoundedCornerShape(15.dp),
                        color = game.category.container,
                        border = BorderStroke(1.2.dp, game.category.accent.copy(alpha = 0.25f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = game.icon,
                                contentDescription = game.title,
                                tint = game.category.accent,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = game.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Flag,
                                    contentDescription = null,
                                    tint = tierAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "$clearedCount/${GameCatalog.STAGES_PER_GAME}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = MarigoldBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "$starsTotal/${GameCatalog.STAGES_PER_GAME * 3}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = MarigoldSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("stage_picker_close")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close stage roadmap")
                    }
                }

                // === Tier Realm Tabs ===
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(StageTier.entries) { tier ->
                        val selected = tier == activeTier
                        val tierCleared = (tier.startStage..tier.endStage).count {
                            stageProgressMap[game.number to it]?.cleared == true
                        }
                        val tierSize = tier.endStage - tier.startStage + 1
                        val tierPct = tierCleared.toFloat() / tierSize.coerceAtLeast(1)

                        Surface(
                            modifier = Modifier
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    SoundFeedback.tap(view)
                                    activeTier = tier
                                }
                                .testTag("stage_tier_${tier.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) tier.accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = if (selected) BorderStroke(1.5.dp, Color.White.copy(alpha = 0.55f))
                            else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = tierIcon(tier),
                                        contentDescription = null,
                                        tint = if (selected) Color.White else tier.accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = tier.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) Color.White.copy(alpha = 0.28f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(tierPct)
                                            .clip(CircleShape)
                                            .background(if (selected) GoldTrim else tier.accent)
                                    )
                                }
                                Text(
                                    text = "${tier.rangeLabel} • ${tier.multiplierText}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // === Interactive Winding Storybook Roadmap Viewport ===
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(390.dp)
                        .padding(horizontal = 12.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.4.dp, tierAccent.copy(alpha = 0.30f), RoundedCornerShape(24.dp))
                ) {
                    // Sunlit generated storybook map backdrop
                    AsyncImage(
                        model = R.drawable.img_stage_roadmap_bg_1798368379174,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        placeholder = if (isPreview) ColorPainter(tierContainer) else null,
                        error = ColorPainter(tierContainer),
                        modifier = Modifier.fillMaxSize()
                    )

                    // Soft realm tint veil so nodes & path maintain sharp contrast in every tier
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        CreamCanvas.copy(alpha = 0.58f),
                                        tierContainer.copy(alpha = 0.34f),
                                        CreamCanvas.copy(alpha = 0.52f)
                                    )
                                )
                            )
                    )

                    // Scrollable serpentine stage trail
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 18.dp, bottom = 28.dp)
                    ) {
                        // Realm Summit Banner at top of path
                        item(key = "realm_header_${activeTier.id}") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                    shadowElevation = 3.dp,
                                    border = BorderStroke(1.2.dp, tierAccent.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = tierIcon(activeTier),
                                            contentDescription = null,
                                            tint = tierAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${activeTier.label} Realm • ${activeTier.multiplierText} pts",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = tierAccent
                                        )
                                    }
                                }
                            }
                        }

                        itemsIndexed(tierStages, key = { _, stage -> stage }) { idx, stage ->
                            val progress = stageProgressMap[game.number to stage]
                            val cleared = progress?.cleared == true
                            val stars = progress?.stars ?: 0
                            val unlocked = stage <= nextUnlockedStage
                            val isCurrent = stage == nextUnlockedStage
                            val isLaunching = launchingStage == stage
                            val isTierFinale = stage == activeTier.endStage
                            val isMilestone = isTierFinale || (stage % 5 == 0)

                            val hasNext = idx < tierStages.lastIndex
                            val xFrac = nodeHorizontalFraction(idx)
                            val nextXFrac = nodeHorizontalFraction(idx + 1)
                            val rowHeight = if (isTierFinale) 124.dp else 96.dp
                            val nodeDiameter = when {
                                isTierFinale -> 68.dp
                                isCurrent -> 64.dp
                                isMilestone -> 60.dp
                                else -> 54.dp
                            }

                            val tapScale by animateFloatAsState(
                                targetValue = if (isLaunching) 1.18f else 1f,
                                animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium),
                                label = "nodeLaunchScale"
                            )

                            val segmentCleared = cleared && (stage + 1) <= nextUnlockedStage
                            val segmentActive = isCurrent || (cleared && stage + 1 == nextUnlockedStage)

                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(rowHeight)
                            ) {
                                val widthPx = constraints.maxWidth.toFloat()
                                val heightPx = constraints.maxHeight.toFloat()
                                val nodeCenterX = widthPx * xFrac
                                val nodeCenterY = heightPx * 0.44f
                                val nextNodeCenterX = widthPx * nextXFrac
                                val nextNodeCenterY = heightPx + heightPx * 0.44f

                                // Winding Bézier path segment connecting current node to next node
                                if (hasNext) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val p0 = Offset(nodeCenterX, nodeCenterY)
                                        val p3 = Offset(nextNodeCenterX, nextNodeCenterY)
                                        val midY = (p0.y + p3.y) * 0.5f
                                        val p1 = Offset(p0.x, midY)
                                        val p2 = Offset(p3.x, midY)

                                        val curve = Path().apply {
                                            moveTo(p0.x, p0.y)
                                            cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y)
                                        }

                                        // Soft warm white road border for crisp separation from hills
                                        drawPath(
                                            path = curve,
                                            color = Color.White.copy(alpha = 0.85f),
                                            style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                                        )

                                        if (segmentCleared) {
                                            drawPath(
                                                path = curve,
                                                color = tierAccent.copy(alpha = 0.25f),
                                                style = Stroke(width = 13.dp.toPx(), cap = StrokeCap.Round)
                                            )
                                            drawPath(
                                                path = curve,
                                                color = if (segmentActive) GoldTrim else tierAccent,
                                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                            )
                                        } else {
                                            drawPath(
                                                path = curve,
                                                color = Color(0xFF94A3B8).copy(alpha = 0.55f),
                                                style = Stroke(
                                                    width = 6.dp.toPx(),
                                                    cap = StrokeCap.Round,
                                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 14f), 0f)
                                                )
                                            )
                                        }

                                        // Animated glowing traveler dot flowing along the active segment toward next stage
                                        if (segmentActive && cleared) {
                                            val dot = cubicBezierPoint(travelerProgress, p0, p1, p2, p3)
                                            drawCircle(
                                                color = GoldTrim.copy(alpha = 0.35f),
                                                radius = 12.dp.toPx(),
                                                center = dot
                                            )
                                            drawCircle(
                                                color = Color.White,
                                                radius = 6.5.dp.toPx(),
                                                center = dot
                                            )
                                            drawCircle(
                                                color = GoldTrim,
                                                radius = 4.dp.toPx(),
                                                center = dot
                                            )
                                        }
                                    }
                                }

                                // Tier Finale Summit Citadel Crest beside the final node
                                if (isTierFinale) {
                                    val crestOnRight = xFrac <= 0.55f
                                    Surface(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .offset(
                                                x = if (crestOnRight) maxWidth * xFrac + 42.dp else maxWidth * xFrac - 98.dp,
                                                y = 14.dp
                                            ),
                                        shape = RoundedCornerShape(16.dp),
                                        color = CreamCanvas.copy(alpha = 0.94f),
                                        shadowElevation = 5.dp,
                                        border = BorderStroke(1.5.dp, GoldTrim)
                                    ) {
                                        AsyncImage(
                                            model = R.drawable.img_stage_checkpoint_castle_1798368380585,
                                            contentDescription = "${activeTier.label} summit citadel",
                                            contentScale = ContentScale.Crop,
                                            placeholder = if (isPreview) ColorPainter(GoldTrimSoft) else null,
                                            error = ColorPainter(GoldTrimSoft),
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                // Stage Node + Stars + Floating Marker
                                val nodeTopLeftX = maxWidth * xFrac - nodeDiameter / 2
                                val nodeTopLeftY = (rowHeight * 0.44f) - nodeDiameter / 2

                                Box(
                                    modifier = Modifier
                                        .offset(x = nodeTopLeftX, y = nodeTopLeftY)
                                        .width(nodeDiameter + 16.dp)
                                        .graphicsLayer {
                                            scaleX = tapScale
                                            scaleY = tapScale
                                            translationX = -8.dp.toPx()
                                        },
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier.size(nodeDiameter),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            // Pulsing halo ring behind the current unlocked stage
                                            if (isCurrent) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .graphicsLayer {
                                                            scaleX = haloScale
                                                            scaleY = haloScale
                                                            alpha = haloAlpha
                                                        }
                                                        .clip(CircleShape)
                                                        .background(tierAccent)
                                                )
                                            }

                                            // 3D Beveled Circular Node
                                            val faceColor = when {
                                                isCurrent -> tierAccent
                                                isTierFinale && cleared -> MarigoldSecondary
                                                cleared -> tierAccent
                                                unlocked -> MaterialTheme.colorScheme.surface
                                                else -> Color(0xFFE7E2D8)
                                            }
                                            val lipColor = when {
                                                isCurrent -> lerp(tierAccent, Color.Black, 0.28f)
                                                isTierFinale && cleared -> Color(0xFF92400E)
                                                cleared -> lerp(tierAccent, Color.Black, 0.25f)
                                                unlocked -> tierAccent.copy(alpha = 0.55f)
                                                else -> Color(0xFFC7C0B3)
                                            }
                                            val rimColor = when {
                                                isCurrent -> GoldTrim
                                                isMilestone && cleared -> GoldTrim
                                                cleared -> Color.White.copy(alpha = 0.9f)
                                                unlocked -> tierAccent
                                                else -> Color.White.copy(alpha = 0.65f)
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                                    .background(lipColor)
                                                    .padding(bottom = 4.dp)
                                                    .clip(CircleShape)
                                                    .background(faceColor)
                                                    .border(if (isCurrent || isMilestone) 3.dp else 2.2.dp, rimColor, CircleShape)
                                                    .clickable(enabled = unlocked) {
                                                        launchStageWithHop(stage)
                                                    }
                                                    .testTag("stage_tile_${game.number}_$stage"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (!unlocked) {
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Lock,
                                                            contentDescription = "Stage $stage locked",
                                                            tint = Color(0xFF7A7265),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Text(
                                                            text = "$stage",
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 10.sp,
                                                            color = Color(0xFF7A7265)
                                                        )
                                                    }
                                                } else {
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        if (isMilestone && !isCurrent) {
                                                            Icon(
                                                                imageVector = if (isTierFinale) Icons.Rounded.EmojiEvents else Icons.Rounded.WorkspacePremium,
                                                                contentDescription = null,
                                                                tint = if (cleared) GoldTrimSoft else tierAccent,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                        }
                                                        Text(
                                                            text = "$stage",
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontWeight = FontWeight.Black,
                                                            fontSize = if (isCurrent) 20.sp else 17.sp,
                                                            color = if (cleared || isCurrent) Color.White else tierAccent
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Stars pill beneath unlocked nodes
                                        if (unlocked) {
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Surface(
                                                shape = CircleShape,
                                                color = Color.White.copy(alpha = 0.92f),
                                                shadowElevation = 2.dp
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(1.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    for (s in 1..3) {
                                                        Icon(
                                                            imageVector = if (s <= stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                                            contentDescription = null,
                                                            tint = if (s <= stars) MarigoldBright else Color(0xFFCBD5E1),
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Floating animated Owl Marker pin bobbing above the current unlocked stage
                                    if (isCurrent) {
                                        Surface(
                                            modifier = Modifier
                                                .offset(y = (-34 + bobOffsetY).dp)
                                                .size(34.dp),
                                            shape = CircleShape,
                                            color = Color.White,
                                            shadowElevation = 6.dp,
                                            border = BorderStroke(2.dp, GoldTrim)
                                        ) {
                                            AsyncImage(
                                                model = R.drawable.sticker_3d_owl,
                                                contentDescription = "Your current stage",
                                                contentScale = ContentScale.Crop,
                                                placeholder = if (isPreview) ColorPainter(tierContainer) else null,
                                                error = ColorPainter(tierContainer),
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(2.dp)
                                                    .clip(CircleShape)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Small encouragement footer at bottom of realm scroll
                        item(key = "realm_footer_${activeTier.id}") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp, bottom = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (activeTier == StageTier.LEGEND) "Crown Summit • Stages 86–100"
                                    else "Tap any unlocked checkpoint to jump in",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = InkOnLight.copy(alpha = 0.65f),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.80f))
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // === Footer CTA ===
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    val ctaColor by animateColorAsState(nextTier.accent, tween(300), label = "ctaColor")
                    Button(
                        onClick = { launchStageWithHop(nextUnlockedStage) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("stage_picker_play_button"),
                        shape = CircleShape,
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ctaColor,
                            contentColor = Color.White
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (clearedCount >= GameCatalog.STAGES_PER_GAME) "Replay Stage $nextUnlockedStage • ${nextTier.label}"
                                else "Play Stage $nextUnlockedStage • ${nextTier.label}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer { translationX = arrowNudge }
                            )
                        }
                    }
                }
            }
        }
    }
}
