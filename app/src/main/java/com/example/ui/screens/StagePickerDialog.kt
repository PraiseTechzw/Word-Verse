package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.LocalStageProgress
import com.example.games.Difficulty
import com.example.games.GameCatalog
import com.example.games.GameDefinition
import com.example.games.StageTier
import com.example.ui.components.rememberPulseScale
import com.example.ui.theme.*
import com.example.util.SoundFeedback

/**
 * Progressive 100-Stage Roadmap Picker with auto-scaling difficulty tiers:
 * Warm-Up (1–15) → Rising (16–35) → Skilled (36–60) → Master (61–85) → Legend (86–100).
 * Replaces manual Beginner/Intermediate/Expert selection.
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

    val tierStages = remember(activeTier) {
        (activeTier.startStage..activeTier.endStage).toList()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .widthIn(max = 440.dp)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 14.dp,
            border = BorderStroke(1.6.dp, GoldTrim)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header with Title, Stars & Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = game.category.container
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = game.icon,
                                contentDescription = game.title,
                                tint = game.category.accent,
                                modifier = Modifier.size(24.dp)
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "$clearedCount/${GameCatalog.STAGES_PER_GAME} stages",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = MarigoldBright, modifier = Modifier.size(13.dp))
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
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close stage picker")
                    }
                }

                // Auto-Scaling Difficulty Banner
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = activeTier.container.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, activeTier.accent.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = activeTier.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${activeTier.label} Tier (Stages ${activeTier.rangeLabel}) • ${activeTier.multiplierText} pts • Difficulty climbs automatically",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = activeTier.accent,
                            maxLines = 2
                        )
                    }
                }

                // 5 Tier Jump Tabs (no manual difficulty override — purely roadmap navigation)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(StageTier.entries) { tier ->
                        val selected = tier == activeTier
                        val tierCleared = (tier.startStage..tier.endStage).count {
                            stageProgressMap[game.number to it]?.cleared == true
                        }
                        val tierSize = tier.endStage - tier.startStage + 1
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    SoundFeedback.tap(view)
                                    activeTier = tier
                                }
                                .testTag("stage_tier_${tier.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) tier.accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = tier.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${tier.rangeLabel} ($tierCleared/$tierSize)",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.sp,
                                    color = if (selected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Scrollable 4-Column Circular Stage Grid for selected tier
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 210.dp, max = 330.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(tierStages, key = { it }) { stage ->
                        val progress = stageProgressMap[game.number to stage]
                        val cleared = progress?.cleared == true
                        val stars = progress?.stars ?: 0
                        val unlocked = stage <= nextUnlockedStage
                        val isCurrent = stage == nextUnlockedStage
                        val pulse = rememberPulseScale(enabled = isCurrent, minScale = 0.95f, maxScale = 1.07f, durationMs = 950)

                        Column(
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = pulse
                                    scaleY = pulse
                                }
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = unlocked) {
                                    SoundFeedback.tap(view)
                                    onSelectStage(stage)
                                }
                                .padding(vertical = 4.dp)
                                .testTag("stage_tile_${game.number}_$stage"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isCurrent -> activeTier.accent
                                            cleared -> activeTier.container
                                            unlocked -> MaterialTheme.colorScheme.surfaceVariant
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$stage",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp,
                                    color = when {
                                        isCurrent -> Color.White
                                        cleared -> activeTier.accent
                                        unlocked -> MaterialTheme.colorScheme.onSurface
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    }
                                )
                            }

                            if (!unlocked) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Stage $stage locked",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.size(14.dp)
                                )
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                    for (i in 1..3) {
                                        Icon(
                                            imageVector = if (i <= stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                            contentDescription = null,
                                            tint = if (i <= stars) MarigoldBright else MaterialTheme.colorScheme.outlineVariant,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Play Next Unlocked Stage Button
                Button(
                    onClick = {
                        SoundFeedback.tap(view)
                        onSelectStage(nextUnlockedStage)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("stage_picker_play_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = nextTier.accent,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = if (clearedCount >= GameCatalog.STAGES_PER_GAME) "Replay Stage $nextUnlockedStage • ${nextTier.label}"
                        else "Play Stage $nextUnlockedStage • ${nextTier.label}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
