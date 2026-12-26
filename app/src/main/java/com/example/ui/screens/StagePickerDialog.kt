package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.ui.components.rememberPulseScale
import com.example.ui.theme.*

/**
 * Clean centered Stage Picker matching the circular 3-column stage grid design:
 * warm cream circles with gold stars underneath, solid cobalt circle for the
 * current recommended stage, padlock icons for locked stages, and bold pill CTA.
 */
@Composable
fun StagePickerDialog(
    game: GameDefinition,
    difficulty: Difficulty,
    stageProgressMap: Map<Pair<Int, Int>, LocalStageProgress>,
    onSelectDifficulty: (Difficulty) -> Unit = {},
    onSelectStage: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val clearedCount = (1..GameCatalog.STAGES_PER_GAME).count { stage ->
        stageProgressMap[game.number to stage]?.cleared == true
    }
    val highestCleared = (1..GameCatalog.STAGES_PER_GAME).lastOrNull { stage ->
        stageProgressMap[game.number to stage]?.cleared == true
    } ?: 0
    val nextUnlockedStage = (highestCleared + 1).coerceAtMost(GameCatalog.STAGES_PER_GAME)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 380.dp),
            shape = RoundedCornerShape(30.dp),
            color = IvorySurface,
            shadowElevation = 14.dp,
            border = BorderStroke(1.5.dp, GoldTrimSoft)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${game.title} - Stages",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkOnLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close stage picker", tint = InkOnLight)
                    }
                }

                // Circular Stage Grid (1..10)
                val rows = (1..GameCatalog.STAGES_PER_GAME).chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { rowStages ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                        ) {
                            rowStages.forEach { stage ->
                                val progress = stageProgressMap[game.number to stage]
                                val cleared = progress?.cleared == true
                                val stars = progress?.stars ?: 0
                                val unlocked = stage <= nextUnlockedStage
                                val isCurrent = stage == nextUnlockedStage
                                val pulse = rememberPulseScale(enabled = isCurrent, minScale = 0.96f, maxScale = 1.06f, durationMs = 950)

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .graphicsLayer {
                                            scaleX = pulse
                                            scaleY = pulse
                                        }
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable(enabled = unlocked) { onSelectStage(stage) }
                                        .padding(vertical = 4.dp)
                                        .testTag("stage_tile_${game.number}_$stage"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isCurrent -> CobaltPrimary
                                                    cleared -> CreamWarmPill
                                                    unlocked -> CreamWarmPill
                                                    else -> CreamWarmPill.copy(alpha = 0.6f)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$stage",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp,
                                            color = when {
                                                isCurrent -> Color.White
                                                unlocked -> InkOnLight
                                                else -> InkMuted.copy(alpha = 0.5f)
                                            }
                                        )
                                    }

                                    if (!unlocked) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = "Stage $stage locked",
                                            tint = InkMuted.copy(alpha = 0.7f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                            for (i in 1..3) {
                                                Icon(
                                                    imageVector = if (i <= stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                                    contentDescription = null,
                                                    tint = if (i <= stars) MarigoldBright else IvoryOutline,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            // Center single trailing stage 10 neatly
                            if (rowStages.size < 3) {
                                repeat(3 - rowStages.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Compact difficulty level chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Difficulty.entries.forEach { diff ->
                        val selected = diff == difficulty
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .clickable { onSelectDifficulty(diff) },
                            shape = CircleShape,
                            color = if (selected) CobaltContainer else CreamWarmPill,
                            border = if (selected) BorderStroke(1.5.dp, CobaltPrimary) else null
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                Text(
                                    text = "${diff.label} ${diff.pointsMultiplier}×",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) CobaltPrimary else InkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = { onSelectStage(nextUnlockedStage) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("stage_picker_play_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CobaltPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = if (clearedCount >= GameCatalog.STAGES_PER_GAME) "Replay Stage $nextUnlockedStage"
                        else "Play Stage $nextUnlockedStage",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
