package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProfileState
import com.example.data.local.LocalGameProgress
import com.example.data.local.LocalMatchHistory
import com.example.data.local.LocalStageProgress
import com.example.games.GameCatalog
import com.example.games.GameCategory
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class CategoryMasteryRow(
    val category: GameCategory,
    val clearedStages: Int,
    val totalStages: Int,
    val starsEarned: Int,
    val maxStars: Int,
    val accent: Color
) {
    val fraction: Float
        get() = (clearedStages.toFloat() / totalStages.coerceAtLeast(1)).coerceIn(0f, 1f)
}

@Composable
fun CategoryMasteryCard(
    progressMap: Map<Int, LocalGameProgress>,
    stageProgressMap: Map<Pair<Int, Int>, LocalStageProgress>,
    darkMode: Boolean,
    modifier: Modifier = Modifier
) {
    val themePrimary = MaterialTheme.colorScheme.primary
    val rows = remember(progressMap, stageProgressMap, themePrimary) {
        GameCategory.entries.mapIndexed { idx, cat ->
            val catGames = GameCatalog.byCategory(cat)
            val cleared = catGames.sumOf { g ->
                (1..GameCatalog.STAGES_PER_GAME).count { st ->
                    stageProgressMap[g.number to st]?.cleared == true
                }
            }
            val stars = catGames.sumOf { g ->
                (1..GameCatalog.STAGES_PER_GAME).sumOf { st ->
                    stageProgressMap[g.number to st]?.stars ?: 0
                }
            }
            val accent = when (idx % 6) {
                0 -> themePrimary
                1 -> EmeraldTertiary
                2 -> MarigoldSecondary
                3 -> AccentViolet
                4 -> AccentCyan
                else -> AccentRose
            }
            CategoryMasteryRow(
                category = cat,
                clearedStages = cleared,
                totalStages = catGames.size * GameCatalog.STAGES_PER_GAME,
                starsEarned = stars,
                maxStars = catGames.size * GameCatalog.STAGES_PER_GAME * 3,
                accent = accent
            )
        }
    }

    val cardBorder = if (darkMode) GoldTrim.copy(alpha = 0.35f) else GoldTrimSoft

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.3.dp, cardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(11.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AutoGraph,
                            contentDescription = "Category mastery",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Category Mastery",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Progress across all 8 collections",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            rows.forEach { row ->
                val animFrac by animateFloatAsState(
                    targetValue = row.fraction,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 220f),
                    label = "mastery_${row.category.name}"
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = row.category.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = MarigoldBright,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${row.starsEarned}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${row.clearedStages}/${row.totalStages}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = row.accent
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        if (animFrac > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animFrac.coerceAtLeast(0.02f))
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(row.accent)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class HeatmapDay(
    val iso: String,
    val dayNumber: String,
    val matchesPlayed: Int,
    val isToday: Boolean
)

@Composable
fun StreakActivityCalendarCard(
    player: PlayerProfileState,
    recentMatches: List<LocalMatchHistory>,
    darkMode: Boolean,
    modifier: Modifier = Modifier
) {
    val isoFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val dayLabelFormat = remember { SimpleDateFormat("d", Locale.US) }

    val days = remember(recentMatches, player.lastDailyClaimDate) {
        val countsByIso = mutableMapOf<String, Int>()
        recentMatches.forEach { match ->
            val iso = isoFormat.format(match.playedAtMs)
            countsByIso[iso] = (countsByIso[iso] ?: 0) + 1
        }
        val todayCal = Calendar.getInstance()
        val todayIso = isoFormat.format(todayCal.time)
        if (player.lastDailyClaimDate == todayIso && (countsByIso[todayIso] ?: 0) == 0) {
            countsByIso[todayIso] = 1
        }
        (27 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val iso = isoFormat.format(cal.time)
            HeatmapDay(
                iso = iso,
                dayNumber = dayLabelFormat.format(cal.time),
                matchesPlayed = countsByIso[iso] ?: 0,
                isToday = offset == 0
            )
        }
    }

    val activeDaysCount = remember(days) { days.count { it.matchesPlayed > 0 } }
    val totalRecent = remember(recentMatches) { recentMatches.size }
    val winRate = remember(recentMatches) {
        if (recentMatches.isEmpty()) 0 else (recentMatches.count { it.won } * 100) / recentMatches.size
    }

    val cardBorder = if (darkMode) GoldTrim.copy(alpha = 0.35f) else GoldTrimSoft

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.3.dp, cardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(11.dp),
                    color = MarigoldContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Streak calendar",
                            tint = MarigoldSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "28-Day Streak Calendar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "$activeDaysCount active days • $winRate% win rate",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = WheelCtaOrange.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = WheelCtaOrange,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${player.streakDays}d",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = WheelCtaOrange
                        )
                    }
                }
            }

            // 4 rows x 7 columns heatmap
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                days.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        week.forEach { day ->
                            val cellColor = when {
                                day.matchesPlayed >= 4 -> EmeraldTertiary
                                day.matchesPlayed >= 2 -> EmeraldBright.copy(alpha = 0.72f)
                                day.matchesPlayed == 1 -> EmeraldBright.copy(alpha = 0.36f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            }
                            val textColor = when {
                                day.matchesPlayed >= 2 -> Color.White
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.15f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cellColor)
                                    .then(
                                        if (day.isToday) {
                                            Modifier.border(
                                                width = 2.dp,
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                        } else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.dayNumber,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = if (day.isToday || day.matchesPlayed > 0) FontWeight.Bold else FontWeight.Normal,
                                    color = textColor
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$totalRecent recent games logged",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Less", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    listOf(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        EmeraldBright.copy(alpha = 0.36f),
                        EmeraldBright.copy(alpha = 0.72f),
                        EmeraldTertiary
                    ).forEach { swatch ->
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(swatch)
                        )
                    }
                    Text("More", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
