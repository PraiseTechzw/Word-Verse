package com.example.ui.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.games.Difficulty
import com.example.games.WordSearchAndHuntBank
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MarigoldContainer
import com.example.ui.theme.OnMarigoldContainer
import com.example.util.SoundFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class HuntFeedbackKind { IDLE, DRAG, TARGET, BONUS, MISS }

private fun segmentHitsCircleT(a: Offset, b: Offset, center: Offset, radius: Float): Float? {
    val abx = b.x - a.x
    val aby = b.y - a.y
    val lenSq = abx * abx + aby * aby
    val t = if (lenSq < 1e-4f) 0f
    else (((center.x - a.x) * abx + (center.y - a.y) * aby) / lenSq).coerceIn(0f, 1f)
    val px = a.x + t * abx
    val py = a.y + t * aby
    return if (hypot(center.x - px, center.y - py) <= radius) t else null
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordHuntWheelScreen(
    difficulty: Difficulty = Difficulty.BEGINNER,
    stageNumber: Int = 1,
    seed: Int,
    timeLeftSeconds: Int? = null,
    onScoreDelta: (Int) -> Unit,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit,
    onExposeHintContext: (String) -> Unit = {}
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val unlockedCategorySet = remember(stageNumber) {
        WordSearchAndHuntBank.huntCategories
            .filter { stageNumber >= WordSearchAndHuntBank.huntUnlockStageFor(it) }
            .toSet()
            .ifEmpty { setOf("Shona", "Nature", "Space") }
    }
    var selectedCategory by remember(seed, stageNumber) { mutableStateOf<String?>(null) }
    var isRandomMode by remember(seed, stageNumber) { mutableStateOf(false) }
    var randomNonce by remember(seed, stageNumber) { mutableIntStateOf(0) }
    val level = remember(difficulty, stageNumber, seed, selectedCategory, isRandomMode, randomNonce, unlockedCategorySet) {
        WordSearchAndHuntBank.buildHuntLevel(
            difficulty = difficulty,
            stageNumber = stageNumber,
            seed = seed + if (isRandomMode) randomNonce * 37 else 0,
            categoryFilter = selectedCategory,
            allowedCategories = unlockedCategorySet
        )
    }

    var letters by remember(level) { mutableStateOf(level.letters.toList()) }
    var pickedIndices by remember(level) { mutableStateOf(listOf<Int>()) }
    var dragPointer by remember(level) { mutableStateOf<Offset?>(null) }
    var foundTargets by remember(level) { mutableStateOf(setOf<String>()) }
    var foundBonus by remember(level) { mutableStateOf(listOf<String>()) }
    // Map of targetWord -> set of revealed letter indices from Hint button
    var revealedHints by remember(level) { mutableStateOf(mapOf<String, Set<Int>>()) }
    var showBonusDialog by remember { mutableStateOf(false) }

    var score by remember(level) { mutableIntStateOf(0) }
    var hintsUsed by remember(level) { mutableIntStateOf(0) }
    var shuffleSpinDeg by remember(level) { mutableFloatStateOf(0f) }
    val animatedSpin by animateFloatAsState(
        targetValue = shuffleSpinDeg,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 260f),
        label = "wheelSpin"
    )

    var feedbackKind by remember(level) { mutableStateOf(HuntFeedbackKind.IDLE) }
    var feedbackText by remember(level) { mutableStateOf("") }
    var floatingPtsText by remember(level) { mutableStateOf("") }
    var floatingPtsIsBonus by remember(level) { mutableStateOf(false) }
    val floatOffsetY = remember { Animatable(0f) }
    val floatAlpha = remember { Animatable(0f) }
    val shakeOffset = remember { Animatable(0f) }
    val popScale = remember { Animatable(1f) }
    var finishedSent by remember(level) { mutableStateOf(false) }

    // Timer completion only for timed modes
    LaunchedEffect(timeLeftSeconds) {
        if (timeLeftSeconds != null && timeLeftSeconds <= 0 && !finishedSent) {
            finishedSent = true
            val totalWords = foundTargets.size + foundBonus.size
            val won = foundTargets.size >= (level.targetWords.size + 1) / 2 || totalWords >= 3
            onFinish(
                score.coerceAtLeast(totalWords * 25),
                won,
                "Found ${foundTargets.size}/${level.targetWords.size} targets & ${foundBonus.size} bonus words!"
            )
        }
    }

    // Expose live hint context to global smart hint button
    LaunchedEffect(level, foundTargets) {
        val next = level.targetWords.firstOrNull { it !in foundTargets }
        if (next != null) {
            onExposeHintContext(
                "Category ${level.pack.category} (${level.tierLabel}). Wheel letters: ${level.letters}. One hidden word has ${next.length} letters starting with '${next.first()}'."
            )
        }
    }

    LaunchedEffect(feedbackKind, feedbackText) {
        if (feedbackKind == HuntFeedbackKind.TARGET || feedbackKind == HuntFeedbackKind.BONUS || feedbackKind == HuntFeedbackKind.MISS) {
            delay(1150L)
            if (pickedIndices.isEmpty()) {
                feedbackKind = HuntFeedbackKind.IDLE
                feedbackText = ""
            }
        }
    }

    fun triggerShake() {
        scope.launch {
            shakeOffset.snapTo(0f)
            listOf(-14f, 14f, -10f, 10f, -4f, 0f).forEach { shakeOffset.animateTo(it, tween(42)) }
        }
    }

    fun triggerPop() {
        scope.launch {
            popScale.snapTo(0.9f)
            popScale.animateTo(1.1f, spring(dampingRatio = 0.45f, stiffness = 500f))
            popScale.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 400f))
        }
    }

    fun triggerFloatingPts(label: String, isBonus: Boolean = false) {
        floatingPtsText = label
        floatingPtsIsBonus = isBonus
        scope.launch {
            floatOffsetY.snapTo(0f)
            floatAlpha.snapTo(1f)
            launch { floatOffsetY.animateTo(-42f, tween(820)) }
            delay(380L)
            floatAlpha.animateTo(0f, tween(440))
        }
    }

    fun shuffleLetters() {
        SoundFeedback.tap(view)
        letters = letters.shuffled()
        pickedIndices = emptyList()
        shuffleSpinDeg += 180f
    }

    fun revealOneHintTile() {
        val candidate = level.targetWords.firstOrNull { w ->
            w !in foundTargets && (revealedHints[w]?.size ?: 0) < w.length
        } ?: return
        val already = revealedHints[candidate] ?: emptySet()
        val nextIdx = candidate.indices.firstOrNull { it !in already } ?: return
        SoundFeedback.tap(view)
        hintsUsed += 1
        revealedHints = revealedHints.toMutableMap().also { it[candidate] = already + nextIdx }
        feedbackKind = HuntFeedbackKind.BONUS
        feedbackText = "Hint revealed '${candidate[nextIdx]}'"
    }

    val currentWord = pickedIndices.map { letters[it] }.joinToString("")

    fun submitWord() {
        val w = currentWord.uppercase()
        pickedIndices = emptyList()
        when {
            w.length < 3 -> {
                SoundFeedback.wrong(view)
                feedbackKind = HuntFeedbackKind.MISS
                feedbackText = "Need at least 3 letters"
                triggerShake()
            }
            w in foundTargets || w in foundBonus -> {
                SoundFeedback.wrong(view)
                feedbackKind = HuntFeedbackKind.MISS
                feedbackText = "Already found $w"
                triggerShake()
            }
            w in level.targetWords -> {
                val pts = when (w.length) {
                    3 -> 25; 4 -> 45; 5 -> 70; 6 -> 95; else -> 130
                } + when (difficulty) {
                    Difficulty.BEGINNER -> 0
                    Difficulty.INTERMEDIATE -> 15
                    Difficulty.EXPERT -> 30
                }
                SoundFeedback.correct(view, combo = foundTargets.size + foundBonus.size)
                foundTargets = foundTargets + w
                score += pts
                onScoreDelta(pts)
                feedbackKind = HuntFeedbackKind.TARGET
                val meaning = level.pack.wordMeanings[w]
                feedbackText = if (meaning != null) "$w — $meaning" else "$w!"
                triggerPop()
                triggerFloatingPts("+$pts", isBonus = false)

                if (foundTargets.size >= level.targetWords.size && !finishedSent) {
                    finishedSent = true
                    scope.launch {
                        delay(560L)
                        val totalRaw = (score + foundBonus.size * 15 - hintsUsed * 10).coerceAtLeast(120)
                        onFinish(
                            totalRaw,
                            true,
                            "Cleared all ${level.targetWords.size} ${level.pack.title} words (+${foundBonus.size} bonus)!"
                        )
                    }
                }
            }
            w in level.bonusWords || (!level.pack.category.equals("Shona", ignoreCase = true) && w in WordSearchAndHuntBank.masterDictionary && WordSearchAndHuntBank.canBuildFromLetters(w, level.letters)) -> {
                val pts = 15 + (w.length - 3).coerceAtLeast(0) * 5
                SoundFeedback.correct(view, combo = foundTargets.size + foundBonus.size)
                foundBonus = listOf(w) + foundBonus
                score += pts
                onScoreDelta(pts)
                feedbackKind = HuntFeedbackKind.BONUS
                val meaning = level.pack.wordMeanings[w]
                feedbackText = if (meaning != null) "Bonus! $w — $meaning" else "Bonus! $w"
                triggerPop()
                triggerFloatingPts("+$pts", isBonus = true)
            }
            else -> {
                SoundFeedback.wrong(view)
                feedbackKind = HuntFeedbackKind.MISS
                feedbackText = "$w not in word list"
                triggerShake()
            }
        }
    }

    if (showBonusDialog) {
        AlertDialog(
            onDismissRequest = { showBonusDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF59E0B))
                    Text("Bonus Words (${foundBonus.size})")
                }
            },
            text = {
                if (foundBonus.isEmpty()) {
                    Text("Extra valid words you form on the wheel appear here for bonus points!")
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        foundBonus.forEach { bw ->
                            Surface(shape = RoundedCornerShape(10.dp), color = MarigoldContainer) {
                                Text(
                                    bw,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = OnMarigoldContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBonusDialog = false }) { Text("Close") }
            }
        )
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isCompact = maxWidth < 360.dp
        val contentMaxW = maxWidth.coerceAtMost(540.dp)
        val primaryColor = MaterialTheme.colorScheme.primary
        val wheelDiameter = (contentMaxW - if (isCompact) 62.dp else 96.dp).coerceIn(216.dp, 268.dp)
        val circleSize = when {
            letters.size >= 8 && isCompact -> 40.dp
            letters.size >= 8 -> 45.dp
            letters.size >= 7 && isCompact -> 44.dp
            letters.size >= 7 -> 49.dp
            isCompact -> 48.dp
            else -> 54.dp
        }
        val wheelPx = with(density) { wheelDiameter.toPx() }
        val circlePx = with(density) { circleSize.toPx() }
        val centerPx = wheelPx / 2f
        val orbitRadius = (wheelPx - circlePx) / 2f - with(density) { 8.dp.toPx() }

        val nodeCenters = remember(letters, wheelPx, orbitRadius) {
            val count = letters.size.coerceAtLeast(1)
            List(count) { i ->
                val angle = -PI / 2.0 + (2.0 * PI * i) / count
                Offset(
                    x = centerPx + (orbitRadius * cos(angle)).toFloat(),
                    y = centerPx + (orbitRadius * sin(angle)).toFloat()
                )
            }
        }
        val hitRadius = circlePx * 0.78f
        val dragSlopPx = with(density) { 12.dp.toPx() }

        fun hitNode(pos: Offset): Int? {
            var bestIdx = -1
            var bestDist = Float.MAX_VALUE
            nodeCenters.forEachIndexed { idx, c ->
                val d = hypot(pos.x - c.x, pos.y - c.y)
                if (d <= hitRadius && d < bestDist) {
                    bestDist = d
                    bestIdx = idx
                }
            }
            return bestIdx.takeIf { it >= 0 }
        }

        fun nodesAlongSegment(a: Offset, b: Offset): List<Int> {
            return nodeCenters.mapIndexedNotNull { idx, c ->
                segmentHitsCircleT(a, b, c, hitRadius)?.let { t -> idx to t }
            }.sortedBy { it.second }.map { it.first }
        }

        Column(
            modifier = Modifier
                .width(contentMaxW)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isCompact) 10.dp else 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Scrollable Category Filter Row (All + Random + Stage-Locked Categories)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val allSelected = selectedCategory == null && !isRandomMode
                Surface(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            SoundFeedback.tap(view)
                            selectedCategory = null
                            isRandomMode = false
                        }
                        .testTag("hunt_cat_all"),
                    shape = RoundedCornerShape(24.dp),
                    color = if (allSelected) primaryColor else MaterialTheme.colorScheme.surface,
                    shadowElevation = if (allSelected) 3.dp else 0.dp,
                    border = BorderStroke(1.2.dp, if (allSelected) primaryColor else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CategoryEmblemBadge(
                            emblemRes = null,
                            icon = Icons.Rounded.GridView,
                            accent = primaryColor,
                            container = MaterialTheme.colorScheme.primaryContainer,
                            size = 24.dp,
                            selected = allSelected
                        )
                        Text(
                            "All (${unlockedCategorySet.size}/${WordSearchAndHuntBank.huntCategories.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (allSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (allSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }

                // Random chip (picks a random unlocked category & pack on every tap)
                val randomAccent = Color(0xFF7C3AED)
                val randomContainer = Color(0xFFEDE9FE)
                Surface(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            SoundFeedback.tap(view)
                            isRandomMode = true
                            selectedCategory = null
                            randomNonce += 1
                            feedbackKind = HuntFeedbackKind.BONUS
                            feedbackText = "Shuffling random unlocked pack!"
                        }
                        .testTag("hunt_cat_random"),
                    shape = RoundedCornerShape(24.dp),
                    color = if (isRandomMode) randomAccent else MaterialTheme.colorScheme.surface,
                    shadowElevation = if (isRandomMode) 3.dp else 0.dp,
                    border = BorderStroke(1.2.dp, if (isRandomMode) randomAccent else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CategoryEmblemBadge(
                            emblemRes = null,
                            icon = Icons.Rounded.Casino,
                            accent = randomAccent,
                            container = randomContainer,
                            size = 24.dp,
                            selected = isRandomMode
                        )
                        Text(
                            "Random",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isRandomMode) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (isRandomMode) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }

                WordSearchAndHuntBank.huntCategories.forEach { catName ->
                    val unlockStage = WordSearchAndHuntBank.huntUnlockStageFor(catName)
                    val unlocked = stageNumber >= unlockStage
                    val isSel = !isRandomMode && selectedCategory == catName
                    val catAccent = WordSearchAndHuntBank.categoryAccentFor(catName)
                    val catContainer = WordSearchAndHuntBank.categoryContainerFor(catName)
                    val catIcon = WordSearchAndHuntBank.categoryIconFor(catName)
                    val catEmblem = WordSearchAndHuntBank.categoryEmblemFor(catName)
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable {
                                if (!unlocked) {
                                    SoundFeedback.wrong(view)
                                    feedbackKind = HuntFeedbackKind.MISS
                                    feedbackText = "$catName unlocks at Stage $unlockStage (you're on Stage $stageNumber)"
                                    triggerShake()
                                } else {
                                    SoundFeedback.tap(view)
                                    isRandomMode = false
                                    selectedCategory = catName
                                }
                            }
                            .testTag("hunt_cat_${catName.lowercase()}"),
                        shape = RoundedCornerShape(24.dp),
                        color = when {
                            isSel -> catAccent
                            !unlocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        shadowElevation = if (isSel) 3.dp else 0.dp,
                        border = BorderStroke(
                            1.2.dp,
                            when {
                                isSel -> catAccent
                                !unlocked -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 8.dp, end = 12.dp, top = 7.dp, bottom = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (unlocked) {
                                CategoryEmblemBadge(
                                    emblemRes = catEmblem,
                                    icon = catIcon,
                                    accent = catAccent,
                                    container = catContainer,
                                    size = 24.dp,
                                    selected = isSel
                                )
                            } else {
                                Surface(
                                    modifier = Modifier.size(24.dp),
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = "$catName locked until stage $unlockStage",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                catName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = when {
                                    isSel -> Color.White
                                    !unlocked -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1
                            )
                            if (!unlocked) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
                                ) {
                                    Text(
                                        text = "Stg $unlockStage",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Pack Title + Difficulty + Bonus Jar Row
            val packAccent = WordSearchAndHuntBank.categoryAccentFor(level.pack.category)
            val packContainer = WordSearchAndHuntBank.categoryContainerFor(level.pack.category)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = packContainer,
                    border = BorderStroke(1.dp, packAccent.copy(alpha = 0.28f)),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 6.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CategoryEmblemBadge(
                            emblemRes = level.pack.emblemRes,
                            icon = level.pack.icon,
                            accent = packAccent,
                            container = packContainer,
                            size = 22.dp
                        )
                        Text(
                            text = "${level.pack.title} • ${level.tierLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = packAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showBonusDialog = true }
                        .testTag("hunt_bonus_jar"),
                    shape = RoundedCornerShape(14.dp),
                    color = MarigoldContainer,
                    border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = "Bonus words", tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
                        Text(
                            text = "${foundBonus.size}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = OnMarigoldContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Wordscapes-Style Crossword Target Word Slot Board
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TARGET WORDS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${foundTargets.size}/${level.targetWords.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (foundTargets.size == level.targetWords.size) EmeraldTertiary else primaryColor
                        )
                    }
                    val slotTileSize = if (isCompact) 22.dp else 26.dp
                    val slotFont = if (isCompact) 11.sp else 13.sp
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        level.targetWords.forEach { target ->
                            val solved = target in foundTargets
                            val hintSet = revealedHints[target] ?: emptySet()
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                target.forEachIndexed { idx, ch ->
                                    val hinted = idx in hintSet
                                    val tileScale by animateFloatAsState(
                                        targetValue = if (solved) 1.0f else if (hinted) 0.98f else 0.94f,
                                        animationSpec = spring(dampingRatio = 0.5f, stiffness = 420f),
                                        label = "slotTileScale"
                                    )
                                    val tileBg by animateColorAsState(
                                        when {
                                            solved -> EmeraldTertiary
                                            hinted -> MarigoldContainer
                                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                        },
                                        label = "slotTileBg"
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .size(slotTileSize)
                                            .scale(tileScale),
                                        shape = RoundedCornerShape(6.dp),
                                        color = tileBg,
                                        border = BorderStroke(
                                            1.dp,
                                            when {
                                                solved -> EmeraldTertiary
                                                hinted -> Color(0xFFF59E0B)
                                                else -> MaterialTheme.colorScheme.outlineVariant
                                            }
                                        )
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (solved || hinted) {
                                                Text(
                                                    text = ch.toString(),
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = slotFont,
                                                    color = if (solved) Color.White else OnMarigoldContainer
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

            Spacer(modifier = Modifier.height(10.dp))

            // Animated Word Preview Pill + Floating Score Pop
            Box(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                val pillBg by animateColorAsState(
                    when {
                        currentWord.isNotEmpty() -> primaryColor
                        feedbackKind == HuntFeedbackKind.TARGET -> EmeraldTertiary
                        feedbackKind == HuntFeedbackKind.BONUS -> Color(0xFFF59E0B)
                        feedbackKind == HuntFeedbackKind.MISS -> CoralError
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    },
                    label = "huntPillBg"
                )
                Surface(
                    modifier = Modifier
                        .graphicsLayer {
                            translationX = shakeOffset.value
                            scaleX = popScale.value
                            scaleY = popScale.value
                        },
                    shape = RoundedCornerShape(22.dp),
                    color = pillBg,
                    shadowElevation = if (currentWord.isNotEmpty() || feedbackKind != HuntFeedbackKind.IDLE) 4.dp else 0.dp
                ) {
                    val label = when {
                        currentWord.isNotEmpty() -> currentWord.toList().joinToString(" ")
                        feedbackText.isNotEmpty() -> feedbackText
                        else -> "SWIPE OR TAP"
                    }
                    Text(
                        text = label,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = if (currentWord.isNotEmpty()) 19.sp else 14.sp,
                        color = if (currentWord.isEmpty() && feedbackKind == HuntFeedbackKind.IDLE)
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        else Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 9.dp)
                    )
                }

                // Floating score burst with crisp Star icon (no emoji)
                if (floatAlpha.value > 0.01f && floatingPtsText.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .offset(y = floatOffsetY.value.dp)
                            .alpha(floatAlpha.value),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (floatingPtsIsBonus) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = floatingPtsText,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = if (floatingPtsIsBonus) Color(0xFFD97706) else EmeraldTertiary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Layered Circular Draggable Letter Wheel
            Box(
                modifier = Modifier.size(wheelDiameter),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 5.dp,
                    border = BorderStroke(3.dp, primaryColor.copy(alpha = 0.16f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        primaryColor.copy(alpha = 0.05f),
                                        MaterialTheme.colorScheme.surface
                                    )
                                )
                            )
                            .pointerInput(letters, nodeCenters, wheelPx, circlePx) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    val startIdx = hitNode(down.position) ?: return@awaitEachGesture
                                    down.consume()
                                    val startPos = down.position
                                    var prevPos = startPos
                                    var dragStarted = false
                                    val pointerId = down.id
                                    var cancelled = false

                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                                        if (!change.pressed) {
                                            change.consume()
                                            break
                                        }
                                        val pos = change.position
                                        change.consume()
                                        if (!dragStarted) {
                                            val movedEnough = hypot(pos.x - startPos.x, pos.y - startPos.y) >= dragSlopPx
                                            val crossedOther = hitNode(pos)?.let { it != startIdx } == true
                                            if (movedEnough || crossedOther) {
                                                dragStarted = true
                                                pickedIndices = listOf(startIdx)
                                                feedbackKind = HuntFeedbackKind.DRAG
                                                feedbackText = ""
                                                SoundFeedback.tap(view)
                                            }
                                        }
                                        if (dragStarted) {
                                            dragPointer = pos
                                            val crossed = nodesAlongSegment(prevPos, pos)
                                            crossed.forEach { idx ->
                                                if (idx !in pickedIndices) {
                                                    pickedIndices = pickedIndices + idx
                                                    SoundFeedback.tap(view)
                                                } else if (pickedIndices.size >= 2 && idx == pickedIndices[pickedIndices.size - 2]) {
                                                    pickedIndices = pickedIndices.dropLast(1)
                                                    SoundFeedback.tap(view)
                                                }
                                            }
                                        }
                                        prevPos = pos
                                    }

                                    dragPointer = null
                                    if (cancelled) {
                                        pickedIndices = emptyList()
                                        feedbackKind = HuntFeedbackKind.IDLE
                                    } else if (dragStarted) {
                                        if (pickedIndices.size >= 2) {
                                            submitWord()
                                        } else {
                                            pickedIndices = emptyList()
                                            feedbackKind = HuntFeedbackKind.IDLE
                                        }
                                    } else {
                                        // Clean single tap: toggle/append letter smoothly
                                        SoundFeedback.tap(view)
                                        pickedIndices = if (startIdx in pickedIndices) {
                                            if (pickedIndices.lastOrNull() == startIdx) pickedIndices.dropLast(1)
                                            else pickedIndices
                                        } else {
                                            pickedIndices + startIdx
                                        }
                                        feedbackKind = if (pickedIndices.isEmpty()) HuntFeedbackKind.IDLE else HuntFeedbackKind.DRAG
                                        feedbackText = ""
                                    }
                                }
                            }
                    ) {
                        // Orbit ring & glowing connecting beam
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = primaryColor.copy(alpha = 0.09f),
                                radius = orbitRadius,
                                center = Offset(size.width / 2f, size.height / 2f),
                                style = Stroke(width = 2.dp.toPx())
                            )
                            if (pickedIndices.size >= 2) {
                                for (i in 0 until pickedIndices.lastIndex) {
                                    drawLine(
                                        color = primaryColor.copy(alpha = 0.25f),
                                        start = nodeCenters[pickedIndices[i]],
                                        end = nodeCenters[pickedIndices[i + 1]],
                                        strokeWidth = 15.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = primaryColor,
                                        start = nodeCenters[pickedIndices[i]],
                                        end = nodeCenters[pickedIndices[i + 1]],
                                        strokeWidth = 8.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                            val ptr = dragPointer
                            if (pickedIndices.isNotEmpty() && ptr != null) {
                                drawLine(
                                    color = primaryColor.copy(alpha = 0.65f),
                                    start = nodeCenters[pickedIndices.last()],
                                    end = ptr,
                                    strokeWidth = 8.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        // Center animated Shuffle button
                        Surface(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(50.dp)
                                .clip(CircleShape)
                                .clickable { shuffleLetters() }
                                .testTag("wheel_center_shuffle"),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.Shuffle,
                                    contentDescription = "Shuffle wheel letters",
                                    tint = primaryColor,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .rotate(animatedSpin)
                                )
                            }
                        }

                        // Spring-animated Letter Nodes around the circle
                        letters.forEachIndexed { idx, ch ->
                            val active = idx in pickedIndices
                            val nodeScale by animateFloatAsState(
                                targetValue = if (active) 1.15f else 1f,
                                animationSpec = spring(dampingRatio = 0.48f, stiffness = 480f),
                                label = "nodeScale"
                            )
                            val c = nodeCenters[idx]
                            Surface(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            (c.x - circlePx / 2f).roundToInt(),
                                            (c.y - circlePx / 2f).roundToInt()
                                        )
                                    }
                                    .size(circleSize)
                                    .scale(nodeScale)
                                    .clip(CircleShape),
                                shape = CircleShape,
                                color = if (active) primaryColor else MaterialTheme.colorScheme.primaryContainer,
                                shadowElevation = if (active) 6.dp else 3.dp,
                                border = BorderStroke(
                                    if (active) 2.dp else 1.dp,
                                    if (active) Color.White else primaryColor.copy(alpha = 0.2f)
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = ch.toString(),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = if (circleSize < 48.dp) 18.sp else 21.sp,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Compact 4-button action bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { revealOneHintTile() },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("hunt_hint_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Hint", maxLines = 1, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = {
                        if (pickedIndices.isNotEmpty()) {
                            SoundFeedback.tap(view)
                            pickedIndices = pickedIndices.dropLast(1)
                        }
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Undo", maxLines = 1, fontSize = 12.sp)
                }
                Button(
                    onClick = { submitWord() },
                    enabled = currentWord.length >= 3,
                    modifier = Modifier.weight(1.2f).heightIn(min = 48.dp).testTag("hunt_submit_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Go", maxLines = 1, fontSize = 12.sp)
                }
                FilledTonalButton(
                    onClick = {
                        if (!finishedSent) {
                            finishedSent = true
                            val totalWords = foundTargets.size + foundBonus.size
                            val won = foundTargets.size >= 2 || totalWords >= 3
                            onFinish(
                                score.coerceAtLeast(totalWords * 20),
                                won,
                                "Solved ${foundTargets.size}/${level.targetWords.size} targets & ${foundBonus.size} bonus!"
                            )
                        }
                    },
                    modifier = Modifier.weight(1.05f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Done", maxLines = 1, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
