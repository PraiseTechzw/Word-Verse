package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.R
import com.example.games.GameCatalog
import com.example.games.GameDefinition
import com.example.ui.theme.*
import com.example.util.SoundFeedback
import kotlinx.coroutines.delay
import java.util.Calendar

/**
 * Formats remaining time until local midnight as "HH:MM:SS" for Daily Challenge reset.
 */
@Composable
fun rememberMidnightCountdown(): String {
    var remainingText by remember { mutableStateOf(computeMidnightCountdown()) }
    LaunchedEffect(Unit) {
        while (true) {
            remainingText = computeMidnightCountdown()
            delay(1000L)
        }
    }
    return remainingText
}

private fun computeMidnightCountdown(): String {
    val now = Calendar.getInstance()
    val midnight = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val diffSec = ((midnight.timeInMillis - now.timeInMillis) / 1000L).coerceAtLeast(0L)
    val h = diffSec / 3600L
    val m = (diffSec % 3600L) / 60L
    val s = diffSec % 60L
    return "%02d:%02d:%02d".format(h, m, s)
}

@Composable
fun DailyChallengeDialog(
    game: GameDefinition,
    challengeStage: Int,
    streakDays: Int,
    completedToday: Boolean,
    onStartChallenge: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val view = LocalView.current
    val countdown = rememberMidnightCountdown()
    val tier = remember(challengeStage) { GameCatalog.stageTierFor(challengeStage) }
    val heroPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_daily_challenge_hero_1798365106573)
    } else null

    val infiniteTransition = rememberInfiniteTransition(label = "dc_shimmer")
    val sheen by infiniteTransition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dc_sheen"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.58f))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.2.dp, GoldTrim),
                shadowElevation = 18.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Full-bleed 3D Hero Artwork Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(216.dp)
                            .background(Color(0xFF1E1B4B))
                    ) {
                        AsyncImage(
                            model = R.drawable.img_daily_challenge_hero_1798365106573,
                            contentDescription = "Daily Challenge 3D lightning medal and treasure pouch",
                            placeholder = heroPreview,
                            error = heroPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Subtle gradient vignette for crisp text readability
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Black.copy(alpha = 0.28f),
                                            Color.Transparent,
                                            Color(0xFF18143F).copy(alpha = 0.92f)
                                        )
                                    )
                                )
                        )
                        // Moving subtle sheen
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val x = size.width * sheen
                            drawRect(
                                brush = Brush.linearGradient(
                                    listOf(Color.Transparent, Color.White.copy(alpha = 0.14f), Color.Transparent),
                                    start = Offset(x - 120f, 0f),
                                    end = Offset(x + 120f, size.height)
                                )
                            )
                        }

                        // Top Row: Countdown Pill + Close Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, MarigoldBright.copy(alpha = 0.65f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = "Time left",
                                        tint = MarigoldBright,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Resets in $countdown",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("daily_challenge_close_button")
                            ) {
                                Surface(
                                    modifier = Modifier.size(36.dp),
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.5f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Close Daily Challenge",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Bottom Overlay Title
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = if (completedToday) EmeraldBright else MarigoldBright
                                ) {
                                    Text(
                                        text = if (completedToday) "CLEARED TODAY" else "FEATURED TODAY",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.7.sp,
                                        color = InkOnLight,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = tier.accent.copy(alpha = 0.92f)
                                ) {
                                    Text(
                                        text = "${tier.label.uppercase()} • S$challengeStage",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = game.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Body Content
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = if (completedToday) {
                                "Awesome victory! You already claimed today's bonus treasure chest. Replay anytime to sharpen your skills before midnight reset."
                            } else {
                                "Win today's featured round of ${game.title} (${game.category.title}) to crack open the daily bonus chest!"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        // Loot Chest 3-Reward Showcase
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DailyLootTile(
                                icon = Icons.Rounded.MonetizationOn,
                                value = "+75",
                                label = "Coins",
                                tint = MarigoldSecondary,
                                bg = MarigoldContainer,
                                claimed = completedToday,
                                modifier = Modifier.weight(1f)
                            )
                            DailyLootTile(
                                icon = Icons.Rounded.AutoAwesome,
                                value = "+50",
                                label = "XP",
                                tint = AccentViolet,
                                bg = AccentVioletContainer,
                                claimed = completedToday,
                                modifier = Modifier.weight(1f)
                            )
                            DailyLootTile(
                                icon = Icons.Rounded.EmojiEvents,
                                value = "+120",
                                label = "Arena Pts",
                                tint = MaterialTheme.colorScheme.primary,
                                bg = MaterialTheme.colorScheme.primaryContainer,
                                claimed = completedToday,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Streak Callout Strip
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, GoldTrimSoft)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(34.dp),
                                    shape = CircleShape,
                                    color = WheelCtaOrange.copy(alpha = 0.16f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = "Streak",
                                            tint = WheelCtaOrange,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (streakDays > 0) "$streakDays-Day Streak Active!" else "Start Your Daily Streak",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "Beat one challenge each day to stack coins & unlock rare 3D stickers.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Tactile 3D Beveled Launch CTA
                        BeveledShopButton(
                            text = if (completedToday) "PLAY AGAIN FOR PRACTICE" else "PLAY DAILY CHALLENGE",
                            isEquipped = false,
                            isOwned = true,
                            enabled = true,
                            accentColor = if (completedToday) EmeraldTertiary else AccentViolet,
                            onClick = {
                                SoundFeedback.victory(view)
                                onStartChallenge()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "daily_challenge_launch_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyLootTile(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    bg: Color,
    claimed: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = if (claimed) EmeraldContainer.copy(alpha = 0.7f) else bg,
        border = BorderStroke(
            width = 1.4.dp,
            color = if (claimed) EmeraldTertiary.copy(alpha = 0.45f) else tint.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = if (claimed) Icons.Rounded.CheckCircle else icon,
                contentDescription = label,
                tint = if (claimed) EmeraldTertiary else tint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = if (claimed) "✓" else value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = if (claimed) EmeraldTertiary else InkOnLight
            )
            Text(
                text = if (claimed) "Claimed" else label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (claimed) EmeraldTertiary else InkOnLight.copy(alpha = 0.75f),
                maxLines = 1
            )
        }
    }
}
