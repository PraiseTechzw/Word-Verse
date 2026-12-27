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
 * Live interactive Compose Canvas mascot orb matching WordVerse's cute smiling pastel orb!
 * Tap anywhere on it to bounce, flash sparkles, and emit a gentle shockwave ring.
 */
@Composable
fun AnimatedWordMascotIllustration(
    modifier: Modifier = Modifier,
    streakDays: Int = 1,
    onInteract: (() -> Unit)? = null
) {
    val view = LocalView.current
    var pulse by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        if (pulse) 1.16f else 1f,
        spring(dampingRatio = 0.4f, stiffness = 360f),
        label = "mascotScale"
    )
    val ripple by animateFloatAsState(
        if (pulse) 1f else 0f,
        tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "mascotRipple"
    )
    val infinite = rememberInfiniteTransition(label = "mascotFloat")
    val bob by infinite.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val sparkleAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkleAlpha"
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
                    SoundFeedback.tap(view)
                    onInteract?.invoke()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f + bob)
            val r = minOf(size.width, size.height) * 0.41f * scale

            // Soft golden-yellow outer aura glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(MascotButter.copy(alpha = 0.85f), Color.Transparent),
                    center = center,
                    radius = r * 1.38f
                ),
                radius = r * 1.38f,
                center = center
            )

            // Interactive tap ripple ring
            if (ripple > 0.02f) {
                drawCircle(
                    color = MarigoldBright.copy(alpha = (1f - ripple) * 0.7f),
                    radius = r * (1.0f + ripple * 0.42f),
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f * (1f - ripple))
                )
            }

            // Main iridescent pastel orb body
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, MascotMint, MascotBlue),
                    center = Offset(center.x - r * 0.25f, center.y - r * 0.28f),
                    radius = r * 1.45f
                ),
                radius = r,
                center = center
            )
            // Soft outer rim sheen
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = r,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
            )

            // Glossy top-left highlight oval
            drawOval(
                color = Color.White.copy(alpha = 0.65f),
                topLeft = Offset(center.x - r * 0.56f, center.y - r * 0.64f),
                size = Size(r * 0.48f, r * 0.26f)
            )

            // Cute rosy blush cheeks
            drawCircle(
                color = Color(0xFFFF8FAB).copy(alpha = 0.55f),
                radius = r * 0.16f,
                center = Offset(center.x - r * 0.42f, center.y + r * 0.16f)
            )
            drawCircle(
                color = Color(0xFFFF8FAB).copy(alpha = 0.55f),
                radius = r * 0.16f,
                center = Offset(center.x + r * 0.42f, center.y + r * 0.16f)
            )

            // Cute dark glossy eyes + tiny white sparkle dots
            val eyeOffsetX = r * 0.28f
            val eyeY = center.y - r * 0.04f
            val eyeR = r * 0.11f
            drawCircle(color = InkOnLight, radius = eyeR, center = Offset(center.x - eyeOffsetX, eyeY))
            drawCircle(color = InkOnLight, radius = eyeR, center = Offset(center.x + eyeOffsetX, eyeY))
            drawCircle(color = Color.White, radius = eyeR * 0.38f, center = Offset(center.x - eyeOffsetX - eyeR * 0.28f, eyeY - eyeR * 0.28f))
            drawCircle(color = Color.White, radius = eyeR * 0.38f, center = Offset(center.x + eyeOffsetX - eyeR * 0.28f, eyeY - eyeR * 0.28f))

            // Tiny happy curved smile
            val smilePath = Path().apply {
                moveTo(center.x - r * 0.17f, center.y + r * 0.16f)
                quadraticTo(center.x, center.y + r * 0.34f, center.x + r * 0.17f, center.y + r * 0.16f)
            }
            drawPath(
                path = smilePath,
                color = InkOnLight,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = r * 0.08f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )

            // Floating gold sparkle star at top-right
            val spX = center.x + r * 0.85f
            val spY = center.y - r * 0.72f
            val sp = r * 0.22f
            val starPath = Path().apply {
                moveTo(spX, spY - sp)
                quadraticTo(spX, spY, spX + sp, spY)
                quadraticTo(spX, spY, spX, spY + sp)
                quadraticTo(spX, spY, spX - sp, spY)
                quadraticTo(spX, spY, spX, spY - sp)
                close()
            }
            drawPath(starPath, color = MarigoldBright.copy(alpha = sparkleAlpha))
        }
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
    if (triggerKey == null || !LocalAnimationsEnabled.current) return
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
 * Gold-rimmed XP Level card matching WordVerse's Home Hub layout with the cute
 * smiling mascot orb on the right side.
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

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, GoldTrimSoft),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Level $level  |  $rank",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                LinearProgressIndicator(
                    progress = { animatedProgress.coerceAtLeast(0.06f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    text = "$into/${GamificationCatalog.XP_PER_LEVEL} XP",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AnimatedWordMascotIllustration(
                modifier = Modifier.size(64.dp),
                streakDays = streakDays,
                onInteract = onOpenStickers
            )
        }
    }
}

