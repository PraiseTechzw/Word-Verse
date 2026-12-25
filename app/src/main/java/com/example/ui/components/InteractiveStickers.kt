package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.games.GamificationCatalog
import com.example.games.StickerItem
import com.example.ui.theme.*
import com.example.util.SoundFeedback
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Interactive glossy 3D sticker card: users can drag to tilt it in 3D space
 * or tap to make it bounce with a sweeping holographic shine!
 */
@Composable
fun Interactive3DStickerCard(
    sticker: StickerItem,
    unlocked: Boolean,
    size: Dp = 128.dp,
    showLabel: Boolean = true,
    onTap: (() -> Unit)? = null
) {
    val view = LocalView.current
    var targetRotX by remember { mutableFloatStateOf(0f) }
    var targetRotY by remember { mutableFloatStateOf(0f) }
    var bounceTrigger by remember { mutableStateOf(false) }

    val rotX by animateFloatAsState(targetRotX, spring(dampingRatio = 0.55f, stiffness = 260f), label = "rx")
    val rotY by animateFloatAsState(targetRotY, spring(dampingRatio = 0.55f, stiffness = 260f), label = "ry")
    val scale by animateFloatAsState(
        if (bounceTrigger) 1.09f else 1f,
        spring(dampingRatio = 0.42f, stiffness = 420f),
        label = "scale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "sheen")
    val sheenOffset by infiniteTransition.animateFloat(
        initialValue = -1.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheenOffset"
    )

    LaunchedEffect(bounceTrigger) {
        if (bounceTrigger) {
            delay(180L)
            bounceTrigger = false
        }
    }

    val previewPainter = if (LocalInspectionMode.current && sticker.drawableRes != null) {
        painterResource(sticker.drawableRes)
    } else null

    Column(
        modifier = Modifier
            .width(size)
            .pointerInput(unlocked) {
                detectTapGestures {
                    bounceTrigger = true
                    if (unlocked) SoundFeedback.tap(view) else SoundFeedback.wrong(view)
                    onTap?.invoke()
                }
            }
            .pointerInput(unlocked) {
                detectDragGestures(
                    onDragEnd = {
                        targetRotX = 0f
                        targetRotY = 0f
                    },
                    onDragCancel = {
                        targetRotX = 0f
                        targetRotY = 0f
                    }
                ) { change, dragAmount ->
                    change.consume()
                    targetRotY = (targetRotY + dragAmount.x * 0.35f).coerceIn(-24f, 24f)
                    targetRotX = (targetRotX - dragAmount.y * 0.35f).coerceIn(-24f, 24f)
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    rotationX = rotX
                    rotationY = rotY
                    scaleX = scale
                    scaleY = scale
                    cameraDistance = 12f * density
                },
            shape = RoundedCornerShape(24.dp),
            color = if (unlocked) sticker.container else MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = if (unlocked) 6.dp else 1.dp,
            border = BorderStroke(
                width = if (unlocked) 2.5.dp else 1.dp,
                color = if (unlocked) Color.White else MaterialTheme.colorScheme.outlineVariant
            )
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (unlocked && sticker.drawableRes != null) {
                    AsyncImage(
                        model = sticker.drawableRes,
                        contentDescription = sticker.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (unlocked) {
                    // Animated holographic vector sticker emblem
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(sticker.accent.copy(alpha = 0.25f), sticker.container, Color.White)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier.size(size * 0.56f),
                            shape = CircleShape,
                            color = sticker.accent,
                            shadowElevation = 6.dp,
                            border = BorderStroke(3.dp, Color.White)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = sticker.fallbackIcon,
                                    contentDescription = sticker.title,
                                    tint = Color.White,
                                    modifier = Modifier.size(size * 0.3f)
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(size * 0.42f)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "${sticker.title} locked",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(size * 0.22f)
                            )
                        }
                    }
                }

                // Dynamic holographic sheen sweeping across unlocked stickers
                if (unlocked) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = this.size.width
                        val h = this.size.height
                        val bandX = w * sheenOffset
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.34f),
                                    Color.Transparent
                                ),
                                start = Offset(bandX - w * 0.35f, 0f),
                                end = Offset(bandX + w * 0.2f, h)
                            ),
                            size = Size(w, h)
                        )
                    }
                }
            }
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = sticker.title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (unlocked) sticker.rarity else "LOCKED",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = if (unlocked) sticker.accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * Live interactive Compose Canvas illustration: tap anywhere on it to spin the orbiting
 * word sparks faster, bounce the glowing mascot core, and trigger sparkle ripples!
 */
@Composable
fun AnimatedWordMascotIllustration(
    modifier: Modifier = Modifier,
    streakDays: Int = 1,
    onInteract: (() -> Unit)? = null
) {
    val view = LocalView.current
    var pulse by remember { mutableStateOf(false) }
    var boostAngle by remember { mutableFloatStateOf(0f) }

    val scale by animateFloatAsState(
        if (pulse) 1.12f else 1f,
        spring(dampingRatio = 0.38f, stiffness = 360f),
        label = "mascotScale"
    )
    val ripple by animateFloatAsState(
        if (pulse) 1f else 0f,
        tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "mascotRipple"
    )
    val infinite = rememberInfiniteTransition(label = "orbit")
    val orbitDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitDeg"
    )
    val bob by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )

    LaunchedEffect(pulse) {
        if (pulse) {
            delay(320L)
            pulse = false
        }
    }

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures {
                    pulse = true
                    boostAngle += 65f
                    SoundFeedback.tap(view)
                    onInteract?.invoke()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = minOf(size.width, size.height) * 0.42f

            // Ambient soft glow halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CobaltPrimary.copy(alpha = 0.25f), Color.Transparent),
                    center = center,
                    radius = radius * 1.18f
                ),
                radius = radius * 1.18f,
                center = center
            )

            // Interactive tap shockwave ring
            if (ripple > 0.02f) {
                drawCircle(
                    color = MarigoldBright.copy(alpha = (1f - ripple) * 0.7f),
                    radius = radius * (0.6f + ripple * 0.65f),
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f * (1f - ripple))
                )
            }

            // Orbiting glossy word spark orbs
            val orbColors = listOf(MarigoldBright, EmeraldTertiary, CoralError, AccentViolet)
            orbColors.forEachIndexed { idx, col ->
                val angleRad = Math.toRadians(((orbitDeg + boostAngle) + idx * 90f).toDouble())
                val ox = center.x + (cos(angleRad) * radius * 0.88f).toFloat()
                val oy = center.y + (sin(angleRad) * radius * 0.56f).toFloat() + bob * (if (idx % 2 == 0) 0.5f else -0.5f)
                drawCircle(color = col.copy(alpha = 0.28f), radius = 14f, center = Offset(ox, oy))
                drawCircle(color = col, radius = 8f, center = Offset(ox, oy))
                drawCircle(color = Color.White.copy(alpha = 0.8f), radius = 2.6f, center = Offset(ox - 2.2f, oy - 2.2f))
            }

            // Center glossy orb badge
            val coreCenter = Offset(center.x, center.y + bob * 0.7f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF5A80FF), CobaltPrimaryDark),
                    center = Offset(coreCenter.x - radius * 0.16f, coreCenter.y - radius * 0.18f),
                    radius = radius * 0.72f
                ),
                radius = radius * 0.52f * scale,
                center = coreCenter
            )
            drawCircle(
                color = Color.White,
                radius = radius * 0.52f * scale,
                center = coreCenter,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 5f)
            )
        }
        Icon(
            imageVector = if (streakDays >= 3) Icons.Rounded.AutoAwesome else Icons.Rounded.Star,
            contentDescription = "Interactive mascot illustration — tap to spin",
            tint = MarigoldBright,
            modifier = Modifier
                .size(28.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationY = bob
                }
        )
    }
}

private data class ConfettiParticle(
    val xFrac: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val color: Color,
    val rotSpeed: Float,
    val isCircle: Boolean
)

/**
 * Celebratory confetti burst overlay triggered on stage wins, wheel spins, and quest claims!
 */
@Composable
fun ConfettiBurstOverlay(
    triggerKey: Any?,
    modifier: Modifier = Modifier
) {
    if (triggerKey == null) return
    val particles = remember(triggerKey) {
        val palette = listOf(CobaltPrimary, MarigoldBright, EmeraldTertiary, CoralError, AccentViolet, AccentCyan)
        val rng = Random(triggerKey.hashCode())
        List(44) {
            ConfettiParticle(
                xFrac = 0.5f + (rng.nextFloat() - 0.5f) * 0.25f,
                vx = (rng.nextFloat() - 0.5f) * 680f,
                vy = -340f - rng.nextFloat() * 520f,
                size = 8f + rng.nextFloat() * 10f,
                color = palette[it % palette.size],
                rotSpeed = (rng.nextFloat() - 0.5f) * 520f,
                isCircle = it % 3 == 0
            )
        }
    }
    val progress = remember(triggerKey) { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1550, easing = LinearEasing))
    }
    if (progress.value >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        val originY = size.height * 0.34f
        val gravity = 1280f
        val alpha = (1f - t * t).coerceIn(0f, 1f)

        particles.forEach { p ->
            val px = size.width * p.xFrac + p.vx * t
            val py = originY + p.vy * t + 0.5f * gravity * t * t
            if (py in -40f..(size.height + 40f)) {
                if (p.isCircle) {
                    drawCircle(
                        color = p.color.copy(alpha = alpha),
                        radius = p.size * 0.55f,
                        center = Offset(px, py)
                    )
                } else {
                    rotate(degrees = p.rotSpeed * t, pivot = Offset(px, py)) {
                        val path = Path().apply {
                            moveTo(px - p.size * 0.6f, py - p.size * 0.35f)
                            lineTo(px + p.size * 0.6f, py - p.size * 0.35f)
                            lineTo(px + p.size * 0.6f, py + p.size * 0.35f)
                            lineTo(px - p.size * 0.6f, py + p.size * 0.35f)
                            close()
                        }
                        drawPath(path, color = p.color.copy(alpha = alpha))
                    }
                }
            }
        }
    }
}

/**
 * Interactive XP Level progress bar with live animated mascot orb.
 */
@Composable
fun XpLevelBar(
    xp: Int,
    streakDays: Int,
    onOpenStickers: () -> Unit,
    modifier: Modifier = Modifier
) {
    val level = GamificationCatalog.levelForXp(xp)
    val into = GamificationCatalog.xpIntoCurrentLevel(xp)
    val frac = GamificationCatalog.levelProgressFraction(xp)
    val rank = GamificationCatalog.rankTitleForLevel(level)

    val animatedProgress by animateFloatAsState(
        targetValue = frac,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 120f),
        label = "xpBar"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedWordMascotIllustration(
                modifier = Modifier.size(62.dp),
                streakDays = streakDays,
                onInteract = onOpenStickers
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lv. $level • $rank",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$into/${GamificationCatalog.XP_PER_LEVEL} XP",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = CobaltPrimary
                    )
                }
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = CobaltPrimary,
                    trackColor = CobaltContainer
                )
            }
        }
    }
}
