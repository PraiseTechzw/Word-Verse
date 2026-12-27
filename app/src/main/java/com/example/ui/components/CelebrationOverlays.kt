package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.games.AchievementBadge
import com.example.ui.theme.*
import com.example.util.SoundFeedback
import kotlinx.coroutines.delay

/**
 * Glossy floating golden achievement pop-down banner with celebratory chimes & haptics.
 */
@Composable
fun AchievementUnlockBanner(
    badge: AchievementBadge?,
    onTap: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    LaunchedEffect(badge?.id) {
        if (badge != null) {
            SoundFeedback.achievement(view)
            delay(3600L)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = badge != null,
        enter = slideInVertically(
            initialOffsetY = { -it - 40 },
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 360f)
        ) + fadeIn(tween(180)),
        exit = slideOutVertically(
            targetOffsetY = { -it - 40 },
            animationSpec = tween(220)
        ) + fadeOut(tween(180)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        badge?.let { item ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clickable {
                        onTap()
                        onDismiss()
                    }
                    .testTag("achievement_unlock_banner"),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF1F1646),
                border = BorderStroke(2.2.dp, MarigoldBright),
                shadowElevation = 12.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF2E1065), Color(0xFF1E3A8A))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(46.dp),
                            shape = CircleShape,
                            color = item.tier.accent.copy(alpha = 0.28f),
                            border = BorderStroke(2.dp, MarigoldBright)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = MarigoldBright,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = MarigoldBright,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "ACHIEVEMENT UNLOCKED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.9.sp,
                                    color = MarigoldBright
                                )
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = MarigoldBright
                        ) {
                            Text(
                                text = "+${item.xpReward} XP",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkOnLight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating golden coin gain burst pill that pops up smoothly whenever coins are earned.
 */
@Composable
fun FloatingCoinBurst(
    event: Pair<Int, Int>?, // (eventId, coinsAmount)
    onConsumed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = event != null && event.second > 0
    val offsetY by animateFloatAsState(
        targetValue = if (visible) -18f else 12f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 260f),
        label = "coin_burst_y"
    )
    LaunchedEffect(event?.first) {
        if (event != null) {
            delay(1750L)
            onConsumed()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + slideInVertically { it / 2 },
        exit = fadeOut(tween(260)) + slideOutVertically { -it },
        modifier = modifier
    ) {
        event?.let { (_, amount) ->
            Surface(
                modifier = Modifier
                    .graphicsLayer { translationY = offsetY }
                    .testTag("floating_coin_burst"),
                shape = CircleShape,
                color = MarigoldBright,
                border = BorderStroke(1.8.dp, Color(0xFFB45309).copy(alpha = 0.5f)),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = "Coins earned",
                        tint = Color(0xFF78350F),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "+$amount Coins!",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = InkOnLight
                    )
                }
            }
        }
    }
}
