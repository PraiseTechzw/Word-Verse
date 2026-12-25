package com.example.ui.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.AccentVioletContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MarigoldBright
import com.example.ui.theme.MarigoldContainer
import com.example.ui.theme.MarigoldSecondary
import kotlinx.coroutines.delay

@Composable
fun GameHeaderBar(
    game: GameDefinition,
    difficulty: Difficulty,
    stageNumber: Int = 1,
    score: Int,
    timeLeftSeconds: Int? = null,
    aiHintLoading: Boolean = false,
    onBack: () -> Unit,
    onRequestAiHint: (() -> Unit)? = null
) {
    // Live spring pop on score increase!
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

    // Subtle pulse when timer is running low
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("game_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back to games"
            )
        }
        Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
            Text(
                text = game.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "#${game.number} • S$stageNumber/${GameCatalog.STAGES_PER_GAME} • ${difficulty.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "• $score pts",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.graphicsLayer {
                        scaleX = scoreScale
                        scaleY = scoreScale
                    }
                )
            }
        }
        if (timeLeftSeconds != null) {
            Surface(
                modifier = Modifier.graphicsLayer {
                    scaleX = timerPulse
                    scaleY = timerPulse
                },
                shape = RoundedCornerShape(12.dp),
                color = if (lowTimer) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = "Timer",
                        modifier = Modifier.size(16.dp),
                        tint = if (lowTimer) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${timeLeftSeconds}s",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (lowTimer) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        if (onRequestAiHint != null) {
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(
                onClick = onRequestAiHint,
                enabled = !aiHintLoading,
                modifier = Modifier.testTag("game_ai_hint_button")
            ) {
                if (aiHintLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Get AI hint",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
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
    val stickerRes = when {
        isGrandStageClear -> R.drawable.sticker_3d_chest
        won -> R.drawable.sticker_3d_crown
        else -> R.drawable.sticker_3d_owl
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(stickerRes) else null

    var cardVisible by remember { mutableStateOf(false) }
    var unlocksVisible by remember { mutableStateOf(false) }
    LaunchedEffect(won, title, stageNumber, earnedScore) {
        cardVisible = true
        delay(420L)
        unlocksVisible = true
    }

    // Gentle celebration bob for winner 3D sticker or encouraging tilt wobble on try again
    val infinite = rememberInfiniteTransition(label = "resultAvatar")
    val avatarBob by infinite.animateFloat(
        initialValue = if (won) -7f else -2f,
        targetValue = if (won) 7f else 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (won) 1250 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "avatarBob"
    )
    val avatarRot by infinite.animateFloat(
        initialValue = if (won) -3.5f else -6f,
        targetValue = if (won) 3.5f else 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (won) 1500 else 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "avatarRot"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.94f)),
        contentAlignment = Alignment.Center
    ) {
        // Golden rotating sunburst behind the card on victory!
        if (won) {
            GoldenSunburstBackdrop(
                rayColor = if (isGrandStageClear) AccentViolet.copy(alpha = 0.16f) else MarigoldBright.copy(alpha = 0.22f),
                glowColor = MarigoldBright.copy(alpha = 0.28f),
                rayCount = if (isGrandStageClear) 16 else 12
            )
        }

        AnimatedVisibility(
            visible = cardVisible,
            enter = fadeIn(tween(240)) + scaleIn(
                initialScale = 0.84f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 18.dp)
                    .widthIn(max = 420.dp),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Floating 3D Trophy / Crown / Owl Sticker
                    Surface(
                        modifier = Modifier
                            .size(98.dp)
                            .graphicsLayer {
                                translationY = avatarBob
                                rotationZ = avatarRot
                            },
                        shape = RoundedCornerShape(26.dp),
                        color = when {
                            isGrandStageClear -> AccentVioletContainer
                            won -> MarigoldContainer
                            else -> MaterialTheme.colorScheme.primaryContainer
                        },
                        shadowElevation = 10.dp,
                        border = BorderStroke(3.dp, Color.White)
                    ) {
                        AsyncImage(
                            model = stickerRes,
                            contentDescription = when {
                                isGrandStageClear -> "Grand stage clear 3D treasure chest"
                                won -> "Victory 3D crown sticker"
                                else -> "Encouragement 3D owl sticker"
                            },
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Level-up Banner
                    AnimatedVisibility(
                        visible = leveledUpFromTo != null,
                        enter = fadeIn() + scaleIn(
                            initialScale = 0.7f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                        )
                    ) {
                        leveledUpFromTo?.let { (from, to) ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = AccentViolet,
                                shadowElevation = 4.dp,
                                modifier = Modifier.padding(bottom = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MarigoldBright, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "LEVEL UP!  Lv. $from → Lv. $to",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Staggered animated 3-star victory burst!
                    if (won) {
                        AnimatedStarBurstRow(starsEarned = starsEarned, starSize = 36.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Text(
                        text = when {
                            isGrandStageClear -> "Game Mastered!"
                            else -> title
                        },
                        style = MaterialTheme.typography.headlineLarge,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Stage $stageNumber of ${GameCatalog.STAGES_PER_GAME}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isGrandStageClear) AccentViolet else MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Animated Count-Up Rewards Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("POINTS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                AnimatedCounterText(
                                    targetValue = earnedScore,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontSizeSp = 19f,
                                    delayMs = 150
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            color = MarigoldContainer
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("COINS", style = MaterialTheme.typography.labelSmall, color = MarigoldSecondary)
                                AnimatedCounterText(
                                    targetValue = earnedCoins,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSizeSp = 19f,
                                    delayMs = 260
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            color = AccentVioletContainer
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("XP", style = MaterialTheme.typography.labelSmall, color = AccentViolet)
                                AnimatedCounterText(
                                    targetValue = earnedXp,
                                    color = AccentViolet,
                                    fontSizeSp = 19f,
                                    delayMs = 370
                                )
                            }
                        }
                    }

                    // Newly unlocked Stickers & Badges reveal banner
                    AnimatedVisibility(
                        visible = unlocksVisible && (newlyUnlockedStickers.isNotEmpty() || newlyUnlockedBadges.isNotEmpty()),
                        enter = fadeIn(tween(300)) + slideInVertically { it / 2 }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            newlyUnlockedStickers.forEach { name ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = AccentVioletContainer,
                                    border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AccentViolet, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "NEW 3D STICKER: $name",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentViolet
                                        )
                                    }
                                }
                            }
                            newlyUnlockedBadges.forEach { titleBadge ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = EmeraldContainer,
                                    border = BorderStroke(1.dp, EmeraldTertiary.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = EmeraldTertiary, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "BADGE UNLOCKED: $titleBadge",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldTertiary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Primary Progression Actions
                    if (won && onNextStage != null && stageNumber < GameCatalog.STAGES_PER_GAME) {
                        Button(
                            onClick = onNextStage,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("next_stage_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Next Stage (${stageNumber + 1}/${GameCatalog.STAGES_PER_GAME})")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onPlayAgain,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("play_again_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Replay Stage $stageNumber")
                        }
                    } else if (isGrandStageClear && nextDifficulty != null && onAdvanceDifficulty != null) {
                        Button(
                            onClick = onAdvanceDifficulty,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("next_difficulty_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentViolet)
                        ) {
                            Icon(Icons.Rounded.TrendingUp, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Level Up → ${nextDifficulty.label} (${nextDifficulty.pointsMultiplier}×)")
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onPlayAgain,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("play_again_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Replay Stage $stageNumber")
                        }
                    } else {
                        Button(
                            onClick = onPlayAgain,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("play_again_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Play Again")
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("result_back_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("All Games")
                        }
                        FilledTonalButton(
                            onClick = onNextGame,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("next_game_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Next Game")
                        }
                    }
                }
            }
        }
        if (won) {
            ConfettiBurstOverlay(triggerKey = "$title-$stageNumber-$earnedScore")
        }
    }
}
