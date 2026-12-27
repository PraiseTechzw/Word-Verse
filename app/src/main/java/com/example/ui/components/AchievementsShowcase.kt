package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PlayerProfileState
import com.example.data.local.LocalGameProgress
import com.example.data.local.LocalStageProgress
import com.example.games.AchievementBadge
import com.example.games.AchievementGroup
import com.example.games.AchievementTier
import com.example.games.GameCatalog
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltPrimaryDark
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.CreamWarmPill
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldTrim
import com.example.ui.theme.GoldTrimSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkOnLight
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MarigoldBright
import com.example.ui.theme.MarigoldContainer
import kotlinx.coroutines.delay

fun tierMedallionDrawable(tier: AchievementTier): Int = when (tier) {
    AchievementTier.BRONZE -> R.drawable.ach_3d_bronze
    AchievementTier.SILVER -> R.drawable.ach_3d_silver
    AchievementTier.GOLD -> R.drawable.ach_3d_gold
    AchievementTier.DIAMOND -> R.drawable.ach_3d_diamond
}

data class BadgeProgressState(
    val current: Int,
    val target: Int,
    val unlocked: Boolean
) {
    val fraction: Float get() = if (target <= 0) 0f else (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val percent: Int get() = (fraction * 100f).toInt()
}

fun computeBadgeProgress(
    badge: AchievementBadge,
    player: PlayerProfileState,
    progressMap: Map<Int, LocalGameProgress>,
    stageProgressMap: Map<Pair<Int, Int>, LocalStageProgress>
): BadgeProgressState {
    val unlocked = badge.id in player.unlockedBadges
    val distinctPlayed = progressMap.size
    val distinctCompleted = progressMap.values.count { it.completed }
    val clearedCategories = progressMap.values
        .filter { it.completed }
        .map { GameCatalog.byNumber(it.gameNumber).category }
        .toSet()
        .size
    val totalStagesCleared = stageProgressMap.values.count { it.cleared }
    val totalStars = stageProgressMap.values.sumOf { it.stars }
    val playedAi = if (progressMap.containsKey(61) || unlocked) 1 else 0

    val raw = when (badge.id) {
        "welcome" -> 1
        "first_win", "five_wins", "twenty_wins" -> player.wins
        "played_50" -> player.gamesPlayed
        "explorer_10" -> distinctPlayed
        "explorer_30" -> distinctCompleted
        "all_categories" -> clearedCategories
        "stages_10", "stages_50", "stages_100", "stages_300" -> totalStagesCleared
        "stars_25", "stars_100", "stars_300" -> totalStars
        "streak_3", "streak_7" -> player.streakDays
        "points_1000", "points_5000" -> player.totalPoints
        "ai_challenger" -> playedAi
        else -> if (unlocked) badge.target else 0
    }
    val clamped = if (unlocked) badge.target else raw.coerceIn(0, badge.target)
    return BadgeProgressState(current = clamped, target = badge.target, unlocked = unlocked)
}

/**
 * Compact shimmering gold-trimmed Trophy Hall card for HomeScreen & ProfileScreen.
 */
@Composable
fun AchievementsHeroBanner(
    player: PlayerProfileState,
    modifier: Modifier = Modifier,
    onOpenTrophyHall: (() -> Unit)? = null
) {
    val unlockedBadges = remember(player.unlockedBadges) {
        GameCatalog.badges.filter { it.id in player.unlockedBadges }
    }
    val total = GameCatalog.badges.size
    val unlockedCount = unlockedBadges.size
    val targetFraction = if (total == 0) 0f else unlockedCount.toFloat() / total.toFloat()
    val animatedSweep by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "trophyRingSweep"
    )
    val heroPreview = if (LocalInspectionMode.current) painterResource(R.drawable.ach_3d_trophy_hero) else null

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onOpenTrophyHall != null) {
                    Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onOpenTrophyHall() }
                        .testTag("achievements_hero_card")
                } else Modifier
            ),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.8.dp, GoldTrim),
        shadowElevation = 4.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(168.dp)) {
            AsyncImage(
                model = R.drawable.ach_3d_trophy_hero,
                contentDescription = "WordVerse Trophy Hall",
                placeholder = heroPreview,
                error = heroPreview,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Soft readable scrim on left so ring & text pop vividly over the cream sky
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xFFFBF5E7).copy(alpha = 0.94f),
                                0.56f to Color(0xFFFBF5E7).copy(alpha = 0.80f),
                                0.78f to Color.Transparent,
                                1.0f to Color.Transparent
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(0.68f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val ringPrimary = MaterialTheme.colorScheme.primary
                        Box(
                            modifier = Modifier.size(60.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 7.dp.toPx()
                                val inset = stroke / 2f
                                drawArc(
                                    color = GoldTrimSoft.copy(alpha = 0.55f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = Size(size.width - stroke, size.height - stroke),
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        colors = listOf(ringPrimary, MarigoldBright, GoldDeep, ringPrimary)
                                    ),
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedSweep,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = Size(size.width - stroke, size.height - stroke),
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "$unlockedCount/$total",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = InkOnLight
                            )
                        }
                        Column {
                            Text(
                                text = "Trophy Hall",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkOnLight
                            )
                            Text(
                                text = "${(targetFraction * 100).toInt()}% Mastered",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = GoldDeep
                            )
                        }
                    }

                    // Tier mini breakdown row
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AchievementTier.entries.forEach { tier ->
                            val tTotal = GameCatalog.badges.count { it.tier == tier }
                            val tDone = unlockedBadges.count { it.tier == tier }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = tier.accentSoft.copy(alpha = 0.96f),
                                border = BorderStroke(1.dp, tier.accent.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(tier.accent)
                                    )
                                    Text(
                                        text = "$tDone/$tTotal",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = InkOnLight
                                    )
                                }
                            }
                        }
                    }
                    if (onOpenTrophyHall != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "View All Badges",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(0.32f))
            }
        }
    }
}

/**
 * Compact gold-trimmed Achievements showcase strip placed on HomeScreen.
 */
@Composable
fun HomeAchievementsBannerCard(
    player: PlayerProfileState,
    onOpenTrophyHall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unlockedCount = player.unlockedBadges.size
    val totalCount = GameCatalog.badges.size
    val progressFraction = if (totalCount == 0) 0f else unlockedCount.toFloat() / totalCount.toFloat()
    val animatedBar by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "homeAchBar"
    )
    val medalDrawables = listOf(
        R.drawable.ach_3d_bronze,
        R.drawable.ach_3d_silver,
        R.drawable.ach_3d_gold,
        R.drawable.ach_3d_diamond
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { onOpenTrophyHall() }
            .testTag("home_achievements_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, GoldTrim),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Overlapping glossy 3D tier medallion cluster
            Box(modifier = Modifier.width(84.dp).height(44.dp)) {
                medalDrawables.forEachIndexed { idx, resId ->
                    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .align(Alignment.CenterStart)
                            .offset(x = (idx * 16).dp),
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.5.dp, Color.White),
                        shadowElevation = 3.dp
                    ) {
                        AsyncImage(
                            model = resId,
                            contentDescription = null,
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Achievements",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "$unlockedCount/$totalCount",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = GoldDeep
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedBar.coerceAtLeast(0.05f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(MaterialTheme.colorScheme.primary, MarigoldBright)
                                )
                            )
                    )
                }
                Text(
                    text = "Tap to open animated Trophy Hall",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Open achievements",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/**
 * Glossy animated achievement card with shimmer sweep (when unlocked),
 * floating 3D tier medallion, tier ribbon, and live animated progress bar.
 */
@Composable
fun AnimatedAchievementTileCard(
    badge: AchievementBadge,
    progress: BadgeProgressState,
    index: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tier = badge.tier
    val unlocked = progress.unlocked
    val entryAnim = remember(badge.id) { Animatable(0f) }
    LaunchedEffect(badge.id) {
        delay((index.coerceAtMost(8) * 45).toLong())
        entryAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.72f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val infinite = rememberInfiniteTransition(label = "achCard${badge.id}")
    val shimmerShift by infinite.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800 + (index % 3) * 400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerShift"
    )
    val bobY by infinite.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900 + (index % 4) * 200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "medalBob"
    )

    val barProgress by animateFloatAsState(
        targetValue = progress.fraction,
        animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
        label = "badgeBar"
    )

    val drawableRes = tierMedallionDrawable(tier)
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.18f) })
    }

    Card(
        modifier = modifier
            .graphicsLayer {
                alpha = entryAnim.value.coerceIn(0f, 1f)
                val s = 0.88f + 0.12f * entryAnim.value
                scaleX = s
                scaleY = s
                translationY = (1f - entryAnim.value) * 26f
            }
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .testTag("achievement_card_${badge.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (unlocked) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        ),
        border = BorderStroke(
            width = if (unlocked) 1.8.dp else 1.dp,
            color = if (unlocked) tier.accent.copy(alpha = 0.68f) else GoldTrimSoft.copy(alpha = 0.55f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (unlocked) 5.dp else 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithContent {
                    drawContent()
                    if (unlocked) {
                        val bandWidth = size.width * 0.42f
                        val startX = shimmerShift * size.width - bandWidth
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.30f),
                                    tier.metallicEnd.copy(alpha = 0.18f),
                                    Color.Transparent
                                ),
                                start = Offset(startX, 0f),
                                end = Offset(startX + bandWidth, size.height)
                            )
                        )
                    }
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                // Tier ribbon pill at top
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (unlocked) tier.accentSoft else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(0.8.dp, if (unlocked) tier.accent.copy(alpha = 0.5f) else Color.Transparent)
                    ) {
                        Text(
                            text = tier.label.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                            color = if (unlocked) tier.accent else InkMuted,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    if (unlocked) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Unlocked",
                            tint = tier.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = InkMuted.copy(alpha = 0.55f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Glossy 3D tier medallion with mini badge icon emblem
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .graphicsLayer {
                            translationY = if (unlocked) bobY else 0f
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (unlocked) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            tier.metallicEnd.copy(alpha = 0.35f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .size(66.dp)
                            .graphicsLayer { alpha = if (unlocked) 1f else 0.55f },
                        shape = RoundedCornerShape(20.dp),
                        color = if (unlocked) tier.accentSoft else MaterialTheme.colorScheme.surfaceVariant,
                        shadowElevation = if (unlocked) 6.dp else 1.dp,
                        border = BorderStroke(2.dp, Color.White)
                    ) {
                        AsyncImage(
                            model = drawableRes,
                            contentDescription = "${badge.title} ${tier.label} medallion",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            colorFilter = if (unlocked) null else grayscaleFilter,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    // Signature badge glyph inside white circular jewel
                    Surface(
                        modifier = Modifier
                            .size(26.dp)
                            .align(Alignment.BottomEnd)
                            .offset(x = 2.dp, y = 2.dp),
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.dp, if (unlocked) tier.accent else GoldTrimSoft),
                        shadowElevation = 2.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = badge.icon,
                                contentDescription = null,
                                tint = if (unlocked) badge.color else InkMuted.copy(alpha = 0.55f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Text(
                    text = badge.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = badge.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    lineHeight = 14.sp
                )

                if (unlocked) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = EmeraldTertiary.copy(alpha = 0.13f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldTertiary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "+${badge.xpReward} XP",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = EmeraldTertiary
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.85f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(barProgress.coerceAtLeast(if (progress.current > 0) 0.08f else 0f))
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(tier.accent, tier.metallicEnd)
                                        )
                                    )
                            )
                        }
                        Text(
                            text = "${progress.current} / ${progress.target} ${badge.unitLabel}".trim(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkMuted,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

/**
 * Celebratory tap-to-inspect dialog for any achievement badge, with rotating
 * sunburst, 3D floating medallion, live progress, and confetti for unlocked honors.
 */
@Composable
fun AchievementDetailDialog(
    badge: AchievementBadge,
    progress: BadgeProgressState,
    onDismiss: () -> Unit
) {
    val tier = badge.tier
    val unlocked = progress.unlocked
    val drawableRes = tierMedallionDrawable(tier)
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.22f) })
    }

    val popScale = remember(badge.id) { Animatable(0.65f) }
    val spinY = remember(badge.id) { Animatable(if (unlocked) -28f else 0f) }
    LaunchedEffect(badge.id) {
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.58f, stiffness = 320f)
        )
    }
    LaunchedEffect(badge.id) {
        if (unlocked) {
            spinY.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.52f, stiffness = 220f)
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "achDetailFloat")
    val floatY by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "detailFloatY"
    )
    val barFraction by animateFloatAsState(
        targetValue = progress.fraction,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "detailBar"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            if (unlocked) {
                GoldenSunburstBackdrop(
                    rayColor = tier.metallicEnd.copy(alpha = 0.28f),
                    glowColor = tier.accent.copy(alpha = 0.30f)
                )
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 380.dp)
                    .graphicsLayer {
                        scaleX = popScale.value
                        scaleY = popScale.value
                    }
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(2.5.dp, if (unlocked) tier.accent else GoldTrimSoft),
                elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (unlocked) tier.accentSoft else CreamWarmPill,
                        border = BorderStroke(1.dp, tier.accent.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (unlocked) tier.accent else InkMuted,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${tier.label.uppercase()} ACHIEVEMENT",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (unlocked) tier.accent else InkMuted
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(134.dp)
                            .graphicsLayer {
                                translationY = if (unlocked) floatY else 0f
                                rotationY = spinY.value
                                cameraDistance = 12f * density
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier.size(120.dp),
                            shape = RoundedCornerShape(32.dp),
                            color = tier.accentSoft,
                            shadowElevation = if (unlocked) 12.dp else 2.dp,
                            border = BorderStroke(3.5.dp, Color.White)
                        ) {
                            AsyncImage(
                                model = drawableRes,
                                contentDescription = badge.title,
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                colorFilter = if (unlocked) null else grayscaleFilter,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .size(40.dp)
                                .align(Alignment.BottomEnd)
                                .offset(x = 2.dp, y = 2.dp),
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(2.dp, if (unlocked) tier.accent else GoldTrimSoft),
                            shadowElevation = 4.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = badge.icon,
                                    contentDescription = null,
                                    tint = if (unlocked) badge.color else InkMuted,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = badge.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = badge.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    // XP Reward Pill
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (unlocked) EmeraldTertiary.copy(alpha = 0.12f) else MarigoldContainer,
                        border = BorderStroke(1.dp, if (unlocked) EmeraldTertiary.copy(alpha = 0.4f) else GoldTrim)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = if (unlocked) EmeraldTertiary else GoldDeep,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (unlocked) "Earned +${badge.xpReward} XP Honor"
                                else "Reward: +${badge.xpReward} XP Honor",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (unlocked) EmeraldTertiary else GoldDeep
                            )
                        }
                    }

                    // Progress readout
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (unlocked) "Completed!" else "Progress",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (unlocked) EmeraldTertiary else InkOnLight
                            )
                            Text(
                                text = "${progress.current} / ${progress.target} ${badge.unitLabel} (${progress.percent}%)".trim(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (unlocked) EmeraldTertiary else tier.accent
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(barFraction.coerceAtLeast(if (progress.current > 0) 0.06f else 0f))
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = if (unlocked) listOf(EmeraldTertiary, MarigoldBright)
                                            else listOf(tier.accent, tier.metallicEnd)
                                        )
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (unlocked) MaterialTheme.colorScheme.primary else tier.accent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("achievement_detail_close_button")
                    ) {
                        Text(
                            text = if (unlocked) "Awesome!" else "Keep Playing",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            if (unlocked) {
                ConfettiBurstOverlay(triggerKey = "ach-${badge.id}")
            }
        }
    }
}

/**
 * Full-screen warm-cream animated Trophy Hall dialog showcasing all 20
 * WordVerse achievements with filter pills, 3D tier medallions, and shimmer.
 */
@Composable
fun AchievementsTrophyHallDialog(
    player: PlayerProfileState,
    progressMap: Map<Int, LocalGameProgress>,
    stageProgressMap: Map<Pair<Int, Int>, LocalStageProgress>,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var activeGroup by remember { mutableStateOf(AchievementGroup.ALL) }
    var selectedBadge by remember { mutableStateOf<AchievementBadge?>(null) }

    val progressById = remember(player, progressMap, stageProgressMap) {
        GameCatalog.badges.associate { badge ->
            badge.id to computeBadgeProgress(badge, player, progressMap, stageProgressMap)
        }
    }

    val filteredBadges = remember(activeGroup, progressById) {
        val list = when (activeGroup) {
            AchievementGroup.ALL -> GameCatalog.badges
            AchievementGroup.UNLOCKED -> GameCatalog.badges.filter { progressById[it.id]?.unlocked == true }
            else -> GameCatalog.badges.filter { it.group == activeGroup }
        }
        // Sort unlocked first, then highest progress % for super motivating layout
        list.sortedWith(
            compareByDescending<AchievementBadge> { progressById[it.id]?.unlocked == true }
                .thenByDescending { progressById[it.id]?.fraction ?: 0f }
                .thenBy { it.tier.rankOrder }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Achievements",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${player.unlockedBadges.size} of ${GameCatalog.badges.size} honors earned",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, GoldTrimSoft)
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_trophy_hall_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close Trophy Hall",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        AchievementsHeroBanner(player = player)
                    }

                    // Filter Pills
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(AchievementGroup.entries) { group ->
                                val selected = activeGroup == group
                                val bg by animateColorAsState(
                                    targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    label = "achFilterBg"
                                )
                                val fg by animateColorAsState(
                                    targetValue = if (selected) Color.White else MaterialTheme.colorScheme.primary,
                                    label = "achFilterFg"
                                )
                                val count = when (group) {
                                    AchievementGroup.ALL -> GameCatalog.badges.size
                                    AchievementGroup.UNLOCKED -> player.unlockedBadges.size
                                    else -> GameCatalog.badges.count { it.group == group }
                                }
                                Surface(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable { activeGroup = group }
                                        .testTag("ach_filter_${group.name.lowercase()}"),
                                    shape = RoundedCornerShape(50),
                                    color = bg,
                                    border = BorderStroke(1.5.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    ) {
                                        Text(
                                            text = "${group.label} ($count)",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = fg
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (filteredBadges.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, GoldTrimSoft)
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = GoldTrim,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Text(
                                        text = "No badges in this filter yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Keep playing stages and spinning the wheel to unlock more!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        val rows = filteredBadges.chunked(2)
                        itemsIndexed(rows) { rowIdx, pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEachIndexed { colIdx, badge ->
                                    val prog = progressById[badge.id] ?: BadgeProgressState(0, badge.target, false)
                                    AnimatedAchievementTileCard(
                                        badge = badge,
                                        progress = prog,
                                        index = rowIdx * 2 + colIdx,
                                        onClick = { selectedBadge = badge },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }

    selectedBadge?.let { badge ->
        val prog = progressById[badge.id] ?: BadgeProgressState(0, badge.target, false)
        AchievementDetailDialog(
            badge = badge,
            progress = prog,
            onDismiss = { selectedBadge = null }
        )
    }
}
