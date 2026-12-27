package com.example.ui.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.InkOnLight
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalTileSkin
import com.example.ui.theme.MarigoldBright
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class GameBannerTone { IDLE, ACTIVE, SUCCESS, WARNING, ERROR }

/**
 * Animated floating status pill shared across games so every action has clear, joyful feedback.
 * Pass an incrementing [pulseKey] to re-trigger the pop/shake animation.
 */
@Composable
fun AnimatedGameStatusBanner(
    text: String,
    tone: GameBannerTone,
    pulseKey: Int = 0,
    modifier: Modifier = Modifier
) {
    val shakeX = remember { Animatable(0f) }
    val popScale = remember { Animatable(1f) }

    LaunchedEffect(pulseKey, tone, text) {
        if (pulseKey == 0) return@LaunchedEffect
        when (tone) {
            GameBannerTone.ERROR -> {
                shakeX.snapTo(0f)
                listOf(-14f, 14f, -10f, 10f, -4f, 0f).forEach { shakeX.animateTo(it, tween(40)) }
            }
            GameBannerTone.SUCCESS, GameBannerTone.WARNING -> {
                popScale.snapTo(0.9f)
                popScale.animateTo(1.08f, spring(dampingRatio = 0.45f, stiffness = 480f))
                popScale.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 380f))
            }
            else -> Unit
        }
    }

    val bg by animateColorAsState(
        when (tone) {
            GameBannerTone.SUCCESS -> EmeraldTertiary
            GameBannerTone.WARNING -> MarigoldBright
            GameBannerTone.ERROR -> CoralError
            GameBannerTone.ACTIVE -> MaterialTheme.colorScheme.primary
            GameBannerTone.IDLE -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
        },
        label = "gameBannerBg"
    )
    val contentColor = if (tone == GameBannerTone.IDLE) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else Color.White

    Surface(
        modifier = modifier
            .heightIn(min = 36.dp)
            .graphicsLayer {
                translationX = shakeX.value
                scaleX = popScale.value
                scaleY = popScale.value
            },
        shape = RoundedCornerShape(18.dp),
        color = bg,
        shadowElevation = if (tone == GameBannerTone.IDLE) 0.dp else 3.dp
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Rising floating score burst (e.g. "+45" or "BONUS +15") triggered whenever [burstKey] increments.
 */
@Composable
fun FloatingScoreBurst(
    label: String,
    burstKey: Int,
    color: Color = EmeraldTertiary,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val offsetY = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(burstKey) {
        if (burstKey == 0 || label.isEmpty()) return@LaunchedEffect
        offsetY.snapTo(4f)
        alpha.snapTo(1f)
        launch { offsetY.animateTo(-44f, tween(820)) }
        delay(360L)
        alpha.animateTo(0f, tween(460))
    }
    if (alpha.value > 0.01f && label.isNotEmpty()) {
        Row(
            modifier = modifier
                .offset(y = offsetY.value.dp)
                .alpha(alpha.value),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (leadingIcon != null) {
                androidx.compose.material3.Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = color
            )
        }
    }
}

/**
 * Clean progress header row used across multi-round games with animated LinearProgressIndicator.
 */
@Composable
fun GameProgressStrip(
    leadingLabel: String,
    progressCurrent: Int,
    progressTotal: Int,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    trailingBadge: String? = null,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    trailingColor: Color = accentColor,
    modifier: Modifier = Modifier
) {
    val targetFraction = (progressCurrent.toFloat() / progressTotal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 240f),
        label = "stripProgress"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = leadingLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (trailingBadge != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = trailingColor.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (trailingIcon != null) {
                            androidx.compose.material3.Icon(
                                imageVector = trailingIcon,
                                contentDescription = null,
                                tint = trailingColor,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = trailingBadge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = trailingColor,
                            maxLines = 1
                        )
                    }
                }
            } else {
                Text(
                    text = "$progressCurrent / $progressTotal",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = accentColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

/**
 * Row of animated heart/life dots (used in Hangman, Connections, etc.).
 */
@Composable
fun LivesDotRow(
    livesLeft: Int,
    maxLives: Int,
    activeColor: Color = CoralError,
    dotSize: Dp = 11.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(maxLives) { i ->
            val alive = i < livesLeft
            val scale by animateFloatAsState(
                targetValue = if (alive) 1f else 0.65f,
                animationSpec = spring(dampingRatio = 0.5f, stiffness = 420f),
                label = "lifeDotScale"
            )
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(CircleShape)
                    .background(if (alive) activeColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
            )
        }
    }
}

/**
 * Beveled tactile 3D-feel tile or keyboard key with a subtle darker bottom lip.
 */
@Composable
fun TactileKeySurface(
    containerColor: Color,
    lipColor: Color,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(10.dp),
    border: BorderStroke? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val skin = LocalTileSkin.current
    val cs = MaterialTheme.colorScheme
    val isNeutralLight = containerColor.luminance() > 0.72f && lipColor.luminance() > 0.42f
    val isNeutralDark = containerColor == cs.surface ||
        containerColor == cs.surfaceVariant ||
        containerColor == cs.surfaceContainerHigh ||
        containerColor == cs.surfaceContainer
    val isNeutralTile = skin.id != "classic" && (isNeutralLight || isNeutralDark)

    val resolvedFace = if (isNeutralTile) skin.faceTint else containerColor
    val resolvedLip = if (isNeutralTile) skin.lipTint else lipColor
    val resolvedBorder = if (isNeutralTile) {
        BorderStroke(1.3.dp, skin.borderColor)
    } else border
    val resolvedContentColor = if (isNeutralTile) {
        if (skin.darkFace) Color.White else InkOnLight
    } else {
        LocalContentColor.current
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(resolvedLip)
            .padding(bottom = 2.5.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .then(if (onClick != null) Modifier.clickable(enabled = enabled, onClick = onClick) else Modifier),
            shape = shape,
            color = resolvedFace,
            contentColor = resolvedContentColor,
            border = resolvedBorder
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = if (isNeutralTile && skin.shimmer) {
                    Modifier.background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (skin.darkFace) 0.16f else 0.34f),
                                Color.Transparent,
                                if (skin.darkFace) skin.borderColor.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.16f)
                            )
                        )
                    )
                } else Modifier,
                content = content
            )
        }
    }
}
