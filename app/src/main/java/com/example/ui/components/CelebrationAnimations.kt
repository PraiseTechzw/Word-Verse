package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.games.GamificationCatalog
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

val LocalAnimationsEnabled = compositionLocalOf { true }
val LocalHelpfulHintsEnabled = compositionLocalOf { true }

/**
 * Rotating golden sunburst ray backdrop used behind victor trophies,
 * crowns, and level-up celebrations.
 */
@Composable
fun GoldenSunburstBackdrop(
    modifier: Modifier = Modifier,
    rayColor: Color = MarigoldBright.copy(alpha = 0.24f),
    glowColor: Color = MarigoldBright.copy(alpha = 0.30f),
    rayCount: Int = 14
) {
    val animationsOn = LocalAnimationsEnabled.current
    val angle: Float
    val pulse: Float
    if (animationsOn) {
        val infinite = rememberInfiniteTransition(label = "sunburst")
        angle = infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sunburstAngle"
        ).value
        pulse = infinite.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sunburstPulse"
        ).value
    } else {
        angle = 0f
        pulse = 1f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height * 0.38f)
        val maxRadius = size.maxDimension * 0.85f

        // Soft glowing core halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor, glowColor.copy(alpha = 0.08f), Color.Transparent),
                center = center,
                radius = size.minDimension * 0.62f * pulse
            ),
            radius = size.minDimension * 0.62f * pulse,
            center = center
        )

        rotate(degrees = angle, pivot = center) {
            val step = 360f / rayCount
            val halfW = step * 0.24f
            for (i in 0 until rayCount) {
                val baseDeg = i * step
                val a1 = Math.toRadians((baseDeg - halfW).toDouble())
                val a2 = Math.toRadians((baseDeg + halfW).toDouble())
                val path = Path().apply {
                    moveTo(center.x, center.y)
                    lineTo(
                        center.x + (cos(a1) * maxRadius).toFloat(),
                        center.y + (sin(a1) * maxRadius).toFloat()
                    )
                    lineTo(
                        center.x + (cos(a2) * maxRadius).toFloat(),
                        center.y + (sin(a2) * maxRadius).toFloat()
                    )
                    close()
                }
                drawPath(path = path, color = rayColor)
            }
        }
    }
}

/**
 * Staggered 3-star victory burst row where earned stars pop in sequentially
 * with spring overshoot and a golden ring flash!
 */
@Composable
fun AnimatedStarBurstRow(
    starsEarned: Int,
    starSize: Dp = 38.dp,
    modifier: Modifier = Modifier
) {
    val shown = remember { mutableStateListOf(false, false, false) }

    LaunchedEffect(starsEarned) {
        for (i in 0..2) shown[i] = false
        delay(120L)
        for (i in 0..2) {
            if (i < starsEarned) {
                shown[i] = true
                delay(180L)
            }
        }
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0..2) {
            val isEarned = i < starsEarned
            val active = isEarned && shown[i]
            val scale by animateFloatAsState(
                targetValue = if (active) 1f else if (isEarned) 0.2f else 0.92f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "starScale$i"
            )
            val rot by animateFloatAsState(
                targetValue = if (active) 0f else -24f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "starRot$i"
            )
            val ringProgress = remember { Animatable(0f) }
            LaunchedEffect(active) {
                if (active) {
                    ringProgress.snapTo(0f)
                    ringProgress.animateTo(1f, tween(durationMillis = 480, easing = FastOutSlowInEasing))
                }
            }
            val elevatedDp = if (i == 1) (-6).dp else 0.dp

            Box(
                modifier = Modifier
                    .size(starSize + 14.dp)
                    .offset(y = elevatedDp),
                contentAlignment = Alignment.Center
            ) {
                if (active && ringProgress.value < 1f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = (size.minDimension / 2f) * (0.45f + ringProgress.value * 0.55f)
                        drawCircle(
                            color = MarigoldBright.copy(alpha = (1f - ringProgress.value) * 0.85f),
                            radius = r,
                            style = Stroke(width = 5f * (1f - ringProgress.value))
                        )
                    }
                }
                Icon(
                    imageVector = if (isEarned) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = if (isEarned) "Earned star ${i + 1}" else "Empty star ${i + 1}",
                    tint = if (isEarned) {
                        if (i == 1) MarigoldBright else MarigoldSecondary
                    } else MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier
                        .size(if (i == 1) starSize + 6.dp else starSize)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            rotationZ = rot
                        }
                )
            }
        }
    }
}

/**
 * Smooth numeric count-up ticker for score, coins, and XP reward displays.
 */
@Composable
fun AnimatedCounterText(
    targetValue: Int,
    prefix: String = "+",
    suffix: String = "",
    color: Color,
    fontSizeSp: Float = 20f,
    delayMs: Int = 180
) {
    val animated = remember(targetValue) { Animatable(0f) }
    LaunchedEffect(targetValue) {
        animated.snapTo(0f)
        delay(delayMs.toLong())
        animated.animateTo(
            targetValue = targetValue.toFloat(),
            animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
        )
    }
    Text(
        text = "$prefix${animated.value.toInt()}$suffix",
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = fontSizeSp.sp,
        color = color
    )
}

/**
 * Expressive interstitial splash shown briefly when advancing to the next stage,
 * next game, or next difficulty level so transitions feel rewarding and alive.
 */
@Composable
fun StageTransitionOverlay(
    visible: Boolean,
    eyebrow: String,
    headline: String,
    subtitle: String,
    accentColor: Color = CobaltPrimary,
    modifier: Modifier = Modifier
) {
    if (!LocalAnimationsEnabled.current) return
    val progress = remember { Animatable(0f) }
    LaunchedEffect(visible, headline) {
        if (visible) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 820, easing = FastOutSlowInEasing))
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + scaleIn(
            initialScale = 0.86f,
            animationSpec = spring(dampingRatio = 0.62f, stiffness = 340f)
        ),
        exit = fadeOut(tween(240)) + scaleOut(targetScale = 1.08f, animationSpec = tween(220)),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.94f),
                            CobaltPrimaryDark.copy(alpha = 0.96f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            GoldenSunburstBackdrop(
                rayColor = Color.White.copy(alpha = 0.08f),
                glowColor = Color.White.copy(alpha = 0.14f),
                rayCount = 12
            )
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(110.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 10f
                        val pad = stroke / 2f
                        drawArc(
                            color = Color.White.copy(alpha = 0.25f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke)
                        )
                        drawArc(
                            color = MarigoldBright,
                            startAngle = -90f,
                            sweepAngle = 360f * progress.value,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Surface(
                        modifier = Modifier.size(76.dp),
                        shape = CircleShape,
                        color = Color.White
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.RocketLaunch,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MarigoldBright
                ) {
                    Text(
                        text = eyebrow.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkOnLight,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = headline,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Celebratory floating dialog shown when XP rewards outside a game
 * (Daily Quests, Daily Gift, Lucky Wheel) push the player to a new XP level!
 */
@Composable
fun LevelUpCelebrationDialog(
    newLevel: Int,
    onDismiss: () -> Unit
) {
    val rank = GamificationCatalog.rankTitleForLevel(newLevel)
    val crownPreview = if (LocalInspectionMode.current) painterResource(R.drawable.sticker_3d_crown) else null
    val infinite = rememberInfiniteTransition(label = "lvlBob")
    val bobY by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lvlBobY"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            GoldenSunburstBackdrop(
                rayColor = MarigoldBright.copy(alpha = 0.25f),
                glowColor = AccentViolet.copy(alpha = 0.25f)
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 380.dp),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AccentVioletContainer
                    ) {
                        Text(
                            text = "LEVEL UP!",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = AccentViolet,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .size(104.dp)
                            .graphicsLayer { translationY = bobY },
                        shape = RoundedCornerShape(28.dp),
                        color = MarigoldContainer,
                        shadowElevation = 8.dp,
                        border = BorderStroke(3.dp, Color.White)
                    ) {
                        AsyncImage(
                            model = R.drawable.sticker_3d_crown,
                            contentDescription = "Level up crown",
                            placeholder = crownPreview,
                            error = crownPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Text(
                        text = "Level $newLevel",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "New Rank Unlocked: $rank",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Keep clearing stages and spinning the Lucky Wheel to unlock even more 3D stickers!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("level_up_awesome_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Rounded.Celebration, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Awesome!")
                    }
                }
            }
            ConfettiBurstOverlay(triggerKey = "levelup-$newLevel")
        }
    }
}

/**
 * Subtle breathing pulse scale animation for high-priority CTA cards
 * such as unclaimed daily rewards or the recommended next unlocked stage.
 */
@Composable
fun rememberPulseScale(
    enabled: Boolean,
    minScale: Float = 0.985f,
    maxScale: Float = 1.02f,
    durationMs: Int = 1100
): Float {
    if (!enabled || !LocalAnimationsEnabled.current) return 1f
    val infinite = rememberInfiniteTransition(label = "pulseScale")
    val scale by infinite.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseVal"
    )
    return scale
}
