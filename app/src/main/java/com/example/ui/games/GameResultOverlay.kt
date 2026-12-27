package com.example.ui.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.games.Difficulty
import com.example.games.GameCatalog
import com.example.games.GameDefinition
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.AnimatedStarBurstRow
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.GoldenSunburstBackdrop
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun GameHeaderBar(
    game: GameDefinition,
    difficulty: Difficulty,
    stageNumber: Int = 1,
    score: Int,
    timeLeftSeconds: Int? = null,
    hintTokenCount: Int? = null,
    timeBoostCount: Int? = null,
    aiHintLoading: Boolean = false,
    onBack: () -> Unit,
    onRequestAiHint: (() -> Unit)? = null,
    onUseTimeBoost: (() -> Unit)? = null
) {
    var bumpScore by remember { mutableStateOf(false) }
    LaunchedEffect(score) {
        if (score > 0) {
            bumpScore = true
            delay(140L)
            bumpScore = false
        }
    }
    val scoreScale by animateFloatAsState(
        targetValue = if (bumpScore) 1.24f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
        label = "headerScoreScale"
    )

    val lowTimer = timeLeftSeconds != null && timeLeftSeconds <= 10
    val timerPulse = if (lowTimer) {
        val inf = rememberInfiniteTransition(label = "timerPulse")
        inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
            label = "timerScale"
        ).value
    } else 1f

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.80f),
        shadowElevation = 0.dp,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("game_back_button")
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to games",
                                modifier = Modifier.size(20.dp)
                            )
                        }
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
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val stageTier = GameCatalog.stageTierFor(stageNumber)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = stageTier.container
                        ) {
                            Text(
                                text = "S$stageNumber/${GameCatalog.STAGES_PER_GAME} • ${stageTier.label} ${stageTier.multiplierText}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = stageTier.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                // Live animated score pill
                Surface(
                    modifier = Modifier.graphicsLayer {
                        scaleX = scoreScale
                        scaleY = scoreScale
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Star,
                            contentDescription = "Score",
                            tint = MarigoldBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "$score",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                }

                if (timeLeftSeconds != null) {
                    Surface(
                        modifier = Modifier.graphicsLayer {
                            scaleX = timerPulse
                            scaleY = timerPulse
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (lowTimer) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (lowTimer) Color.Transparent else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = "Timer",
                                modifier = Modifier.size(14.dp),
                                tint = if (lowTimer) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${timeLeftSeconds}s",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (lowTimer) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (onRequestAiHint != null) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        IconButton(
                            onClick = onRequestAiHint,
                            enabled = !aiHintLoading,
                            modifier = Modifier.testTag("game_ai_hint_button")
                        ) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = MarigoldContainer,
                                border = BorderStroke(1.2.dp, GoldTrim)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (aiHintLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = MarigoldSecondary
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = "Get hint",
                                            tint = MarigoldSecondary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (hintTokenCount != null) {
                            Surface(
                                shape = CircleShape,
                                color = if (hintTokenCount > 0) MaterialTheme.colorScheme.primary else MarigoldSecondary,
                                border = BorderStroke(1.dp, Color.White),
                                modifier = Modifier.padding(top = 2.dp, end = 2.dp)
                            ) {
                                Text(
                                    text = if (hintTokenCount > 0) "$hintTokenCount" else "25c",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
            if (timeLeftSeconds != null && onUseTimeBoost != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val label = if ((timeBoostCount ?: 0) > 0) {
                        "+20s Boost (${timeBoostCount})"
                    } else {
                        "+20s Boost (45c)"
                    }
                    AssistChip(
                        onClick = onUseTimeBoost,
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.MoreTime,
                                contentDescription = null,
                                tint = AccentCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = AccentCyanContainer.copy(alpha = 0.7f),
                            labelColor = InkOnLight
                        ),
                        border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.4f)),
                        modifier = Modifier.testTag("game_time_boost_chip")
                    )
                }
            }
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )
        }
    }
}

@Composable
fun AiHintBanner(
    hintText: String?,
    isError: Boolean = false,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(visible = !hintText.isNullOrBlank()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            shape = RoundedCornerShape(16.dp),
            color = if (isError) MaterialTheme.colorScheme.errorContainer else MarigoldContainer,
            border = BorderStroke(1.dp, if (isError) MaterialTheme.colorScheme.error.copy(alpha = 0.3f) else MarigoldBright.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isError) Icons.Rounded.Info else Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = if (isError) MaterialTheme.colorScheme.error else MarigoldSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = hintText.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss hint",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Bright, joyful Stage Clear / Victory screen matching Image 3:
 * sunlit sky-blue gradient + rotating golden sunburst + confetti + floating 3D crown/chest,
 * purple gradient LEVEL UP pill, 3 staggered giant stars, 3 bright icon stat pills,
 * and translucent white NEWLY UNLOCKED card with primary Next Stage pill button!
 */
@Composable
fun GameResultCard(
    won: Boolean,
    title: String,
    subtitle: String,
    stageNumber: Int = 1,
    starsEarned: Int = if (won) 2 else 0,
    earnedScore: Int,
    earnedCoins: Int,
    earnedXp: Int = if (won) 55 + starsEarned * 25 else 20,
    doubleRewardsApplied: Boolean = false,
    leveledUpFromTo: Pair<Int, Int>? = null,
    newlyUnlockedStickers: List<String> = emptyList(),
    newlyUnlockedBadges: List<String> = emptyList(),
    nextDifficulty: Difficulty? = null,
    onAdvanceDifficulty: (() -> Unit)? = null,
    onPlayAgain: () -> Unit,
    onNextStage: (() -> Unit)? = null,
    onNextGame: () -> Unit,
    onBack: () -> Unit
) {
    val isGrandStageClear = won && stageNumber >= GameCatalog.STAGES_PER_GAME
    val mainStickerRes = when {
        isGrandStageClear -> R.drawable.sticker_3d_chest
        won -> R.drawable.sticker_3d_crown
        else -> R.drawable.sticker_3d_owl
    }
    val unlockStickerRes = R.drawable.sticker_3d_owl
    val mainPreview = if (LocalInspectionMode.current) painterResource(mainStickerRes) else null
    val unlockPreview = if (LocalInspectionMode.current) painterResource(unlockStickerRes) else null

    var contentVisible by remember { mutableStateOf(false) }
    LaunchedEffect(won, title, stageNumber, earnedScore) {
        contentVisible = true
    }

    val infinite = rememberInfiniteTransition(label = "victoryFloat")
    val bob by infinite.animateFloat(
        initialValue = if (won) -6f else -2f,
        targetValue = if (won) 6f else 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (won) Brush.verticalGradient(
                    colors = listOf(SkyVictoryTop, SkyVictoryMid, SkyVictoryBottom, MeadowGreen.copy(alpha = 0.25f))
                ) else Brush.verticalGradient(
                    colors = listOf(CreamCanvas, IvorySurfaceVariant)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (won) {
            GoldenSunburstBackdrop(
                rayColor = MarigoldBright.copy(alpha = 0.30f),
                glowColor = Color.White.copy(alpha = 0.65f),
                rayCount = 16
            )
        }

        AnimatedVisibility(
            visible = contentVisible,
            enter = fadeIn(tween(220)) + scaleIn(
                initialScale = 0.9f,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = 280f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 440.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = when {
                        isGrandStageClear -> "GAME MASTERED!"
                        won -> "STAGE CLEAR!"
                        else -> title.uppercase()
                    },
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (won) GoldDeep else InkOnLight,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Stage $stageNumber of ${GameCatalog.STAGES_PER_GAME}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkOnLight
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Glowing pearl-framed 3D Crown / Chest / Owl sticker
                Surface(
                    modifier = Modifier
                        .size(116.dp)
                        .graphicsLayer { translationY = bob },
                    shape = RoundedCornerShape(30.dp),
                    color = Color.White.copy(alpha = 0.9f),
                    shadowElevation = 12.dp,
                    border = BorderStroke(3.dp, Color.White)
                ) {
                    AsyncImage(
                        model = mainStickerRes,
                        contentDescription = if (won) "Victory 3D crown" else "Encouragement 3D owl",
                        placeholder = mainPreview,
                        error = mainPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.padding(6.dp).clip(RoundedCornerShape(24.dp))
                    )
                }

                // Bright purple gradient LEVEL UP pill!
                if (leveledUpFromTo != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(listOf(LevelUpPurpleStart, LevelUpPurpleEnd))
                            )
                            .padding(horizontal = 18.dp, vertical = 7.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "LEVEL UP!",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Surface(shape = CircleShape, color = Color.White) {
                                Text(
                                    text = "Lv. ${leveledUpFromTo.second}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LevelUpPurpleEnd,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                if (doubleRewardsApplied) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        border = BorderStroke(1.2.dp, MarigoldBright)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = MarigoldBright,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "2× XP & COINS BOOSTER APPLIED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (won) {
                    AnimatedStarBurstRow(starsEarned = starsEarned, starSize = 44.dp)
                } else {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 3 Bright White Stat Pills with circular icons matching Image 3
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RewardStatPill(
                        label = "POINTS",
                        value = earnedScore,
                        icon = Icons.Rounded.EmojiEvents,
                        circleColor = LevelUpPurpleStart,
                        modifier = Modifier.weight(1f),
                        delayMs = 140
                    )
                    RewardStatPill(
                        label = "COINS",
                        value = earnedCoins,
                        icon = Icons.Rounded.MonetizationOn,
                        circleColor = MarigoldBright,
                        modifier = Modifier.weight(1f),
                        delayMs = 240
                    )
                    RewardStatPill(
                        label = "XP",
                        value = earnedXp,
                        icon = Icons.Rounded.Bolt,
                        circleColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                        delayMs = 340
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Translucent White Unlock + Primary Progression Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White.copy(alpha = 0.88f),
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.5.dp, Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val hasUnlock = newlyUnlockedStickers.isNotEmpty() || newlyUnlockedBadges.isNotEmpty()
                        Text(
                            text = if (hasUnlock) "NEWLY UNLOCKED!" else if (won) "STAGE REWARD" else "KEEP GOING!",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkOnLight
                        )

                        if (won) {
                            Box(
                                modifier = Modifier
                                    .size(78.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(AccentCyanContainer, LevelUpPurpleEnd.copy(alpha = 0.85f))
                                        )
                                    )
                                    .padding(5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = unlockStickerRes,
                                    contentDescription = "Unlocked reward emblem",
                                    placeholder = unlockPreview,
                                    error = unlockPreview,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            }
                            if (hasUnlock) {
                                val unlockName = (newlyUnlockedStickers + newlyUnlockedBadges).first()
                                Text(
                                    text = unlockName,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentViolet,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }

                        if (won && onNextStage != null && stageNumber < GameCatalog.STAGES_PER_GAME) {
                            val nextStage = stageNumber + 1
                            val nextTier = GameCatalog.stageTierFor(nextStage)
                            val tierPromoted = GameCatalog.isTierPromotion(stageNumber, nextStage)
                            Button(
                                onClick = onNextStage,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("next_stage_button"),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (tierPromoted) nextTier.accent else MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    text = if (tierPromoted) {
                                        "Advance to ${nextTier.label} (Stage $nextStage)"
                                    } else {
                                        "Next Stage ($nextStage/${GameCatalog.STAGES_PER_GAME})"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                            }
                        } else if (isGrandStageClear && nextDifficulty != null && onAdvanceDifficulty != null) {
                            Button(
                                onClick = onAdvanceDifficulty,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("next_difficulty_button"),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = LevelUpPurpleStart)
                            ) {
                                Icon(Icons.Rounded.TrendingUp, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Level Up → ${nextDifficulty.label}", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = onPlayAgain,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("play_again_button"),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Play Again", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(
                        onClick = onBack,
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("result_back_button")
                    ) {
                        Text("All Games", color = InkOnLight, fontWeight = FontWeight.SemiBold, maxLines = 1, fontSize = 13.sp)
                    }
                    if (won) {
                        TextButton(
                            onClick = onPlayAgain,
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("play_again_button")
                        ) {
                            Text("Replay", color = InkOnLight, fontWeight = FontWeight.SemiBold, maxLines = 1, fontSize = 13.sp)
                        }
                    }
                    TextButton(
                        onClick = onNextGame,
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("next_game_button")
                    ) {
                        Text("Next Game", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, maxLines = 1, fontSize = 13.sp)
                    }
                }
            }
        }

        if (won) {
            ConfettiBurstOverlay(triggerKey = "$title-$stageNumber-$earnedScore")
        }
    }
}

@Composable
private fun RewardStatPill(
    label: String,
    value: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    circleColor: Color,
    modifier: Modifier = Modifier,
    delayMs: Int
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, circleColor.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(circleColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(17.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = InkMuted,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            AnimatedCounterText(
                targetValue = value,
                color = InkOnLight,
                fontSizeSp = 15f,
                delayMs = delayMs
            )
        }
    }
}
