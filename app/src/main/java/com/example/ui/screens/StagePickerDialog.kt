package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.LocalStageProgress
import com.example.games.Difficulty
import com.example.games.GameCatalog
import com.example.games.GameDefinition
import com.example.ui.components.rememberPulseScale
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MarigoldBright
import com.example.ui.theme.MarigoldContainer
import com.example.ui.theme.MarigoldSecondary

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
    val starsEarned = (1..GameCatalog.STAGES_PER_GAME).sumOf { stage ->
        stageProgressMap[game.number to stage]?.stars ?: 0
    }
    val highestCleared = (1..GameCatalog.STAGES_PER_GAME).lastOrNull { stage ->
        stageProgressMap[game.number to stage]?.cleared == true
    } ?: 0
    val nextUnlockedStage = (highestCleared + 1).coerceAtMost(GameCatalog.STAGES_PER_GAME)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 440.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(game.category.container),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = game.icon,
                            contentDescription = null,
                            tint = game.category.accent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "#${game.number} • ${game.title}",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$clearedCount/${GameCatalog.STAGES_PER_GAME} stages • $starsEarned/${GameCatalog.STAGES_PER_GAME * 3} ★ • ${difficulty.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close stage picker")
                    }
                }

                LinearProgressIndicator(
                    progress = { clearedCount.toFloat() / GameCatalog.STAGES_PER_GAME },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = game.category.accent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                // Quick Difficulty Level Switcher right inside Stage Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Difficulty.entries.forEach { diff ->
                        val isSelected = diff == difficulty
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectDifficulty(diff) },
                            label = {
                                Text(
                                    text = "${diff.label} ${diff.pointsMultiplier}×",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        )
                    }
                }

                Text(
                    text = "Choose a Stage (Stages unlock as you clear them)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    (1..GameCatalog.STAGES_PER_GAME).chunked(5).forEach { rowStages ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowStages.forEach { stage ->
                                val progress = stageProgressMap[game.number to stage]
                                val cleared = progress?.cleared == true
                                val stars = progress?.stars ?: 0
                                val unlocked = stage <= nextUnlockedStage
                                val isRecommended = stage == nextUnlockedStage && !cleared
                                val recScale = rememberPulseScale(
                                    enabled = isRecommended,
                                    minScale = 0.97f,
                                    maxScale = 1.05f,
                                    durationMs = 950
                                )

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 66.dp)
                                        .graphicsLayer {
                                            scaleX = recScale
                                            scaleY = recScale
                                        }
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable(enabled = unlocked) { onSelectStage(stage) }
                                        .testTag("stage_tile_${game.number}_$stage"),
                                    shape = RoundedCornerShape(16.dp),
                                    color = when {
                                        cleared -> EmeraldContainer
                                        isRecommended -> MaterialTheme.colorScheme.primaryContainer
                                        unlocked -> MaterialTheme.colorScheme.surfaceVariant
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    },
                                    border = if (isRecommended) BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                    else if (cleared) BorderStroke(1.dp, EmeraldTertiary.copy(alpha = 0.35f))
                                    else null
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        if (!unlocked) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = "Stage $stage locked",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "$stage",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                            )
                                        } else {
                                            Text(
                                                text = "$stage",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (cleared) EmeraldTertiary else if (isRecommended) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                                for (i in 1..3) {
                                                    Icon(
                                                        imageVector = if (i <= stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                                        contentDescription = null,
                                                        tint = if (i <= stars) MarigoldSecondary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = { onSelectStage(nextUnlockedStage) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("stage_picker_play_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (clearedCount >= GameCatalog.STAGES_PER_GAME) "Replay Stage $nextUnlockedStage"
                        else "Play Stage $nextUnlockedStage"
                    )
                }

                if (starsEarned > 0) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MarigoldContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MarigoldBright.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = MarigoldSecondary, modifier = Modifier.size(15.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Earn 3★ on every stage for bonus coins!",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF4F3400)
                            )
                        }
                    }
                }
            }
        }
    }
}
