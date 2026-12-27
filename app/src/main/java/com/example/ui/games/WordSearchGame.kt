package com.example.ui.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.games.Difficulty
import com.example.games.WordSearchAndHuntBank
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.GoldTrimSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.util.SoundFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin
import kotlin.random.Random

private val HighlighterPalette = listOf(
    Color(0xFF2563EB), // Cobalt
    Color(0xFF10B981), // Emerald
    Color(0xFFF59E0B), // Marigold
    Color(0xFFEC4899), // Rose
    Color(0xFF8B5CF6), // Violet
    Color(0xFF06B6D4), // Cyan
    Color(0xFFF97316), // Tangerine
    Color(0xFF6366F1), // Indigo
    Color(0xFF84CC16), // Lime
    Color(0xFFEF4444)  // Coral
)

private data class FoundWordTrack(
    val word: String,
    val cells: List<Pair<Int, Int>>,
    val color: Color,
    val animKey: Int
)

private enum class SearchFeedbackKind { IDLE, DRAG, FOUND, MISS }

@Composable
internal fun CategoryEmblemBadge(
    emblemRes: Int?,
    icon: ImageVector,
    accent: Color,
    container: Color,
    size: Dp = 26.dp,
    selected: Boolean = false
) {
    val isPreview = LocalInspectionMode.current
    if (emblemRes != null) {
        Surface(
            modifier = Modifier.size(size),
            shape = CircleShape,
            color = Color.White,
            border = if (selected) BorderStroke(1.2.dp, Color.White) else BorderStroke(0.8.dp, accent.copy(alpha = 0.28f))
        ) {
            AsyncImage(
                model = emblemRes,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                placeholder = if (isPreview) ColorPainter(container) else null,
                error = ColorPainter(container),
                modifier = Modifier.fillMaxSize().clip(CircleShape)
            )
        }
    } else {
        Surface(
            modifier = Modifier.size(size),
            shape = CircleShape,
            color = if (selected) Color.White.copy(alpha = 0.24f) else container
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) Color.White else accent,
                    modifier = Modifier.size(size * 0.62f)
                )
            }
        }
    }
}

private fun straightLinePath(
    start: Pair<Int, Int>,
    end: Pair<Int, Int>,
    boardSize: Int
): List<Pair<Int, Int>>? {
    val dr = end.first - start.first
    val dc = end.second - start.second
    if (dr == 0 && dc == 0) return listOf(start)
    if (dr != 0 && dc != 0 && abs(dr) != abs(dc)) return null
    val steps = maxOf(abs(dr), abs(dc))
    val sr = dr.sign
    val sc = dc.sign
    val out = ArrayList<Pair<Int, Int>>(steps + 1)
    for (i in 0..steps) {
        val nr = start.first + sr * i
        val nc = start.second + sc * i
        if (nr !in 0 until boardSize || nc !in 0 until boardSize) return null
        out.add(nr to nc)
    }
    return out
}

/**
 * Smoothly snaps any drag vector from [start] to the nearest 8-way compass direction
 * (horizontal, vertical, or 45° diagonal) so swiping diagonally never stalls or drops out.
 */
private fun snapEightWayLinePath(
    start: Pair<Int, Int>,
    currentPos: Offset,
    stridePx: Float,
    cellPx: Float,
    boardSize: Int
): List<Pair<Int, Int>> {
    val startCenter = Offset(
        x = start.second * stridePx + cellPx / 2f,
        y = start.first * stridePx + cellPx / 2f
    )
    val dx = currentPos.x - startCenter.x
    val dy = currentPos.y - startCenter.y
    if (hypot(dx, dy) < cellPx * 0.42f) return listOf(start)

    val angle = atan2(dy, dx)
    val sector = (angle / (PI / 4.0)).roundToInt()
    val snappedAngle = sector * (PI / 4.0)
    val dc = cos(snappedAngle).roundToInt().coerceIn(-1, 1)
    val dr = sin(snappedAngle).roundToInt().coerceIn(-1, 1)
    if (dr == 0 && dc == 0) return listOf(start)

    val stepLen = if (dr != 0 && dc != 0) stridePx * 1.4142135f else stridePx
    val ux = dc * stridePx / stepLen
    val uy = dr * stridePx / stepLen
    val projectedSteps = ((dx * ux + dy * uy) / stepLen).roundToInt().coerceAtLeast(0)

    val maxRowSteps = when {
        dr > 0 -> boardSize - 1 - start.first
        dr < 0 -> start.first
        else -> boardSize
    }
    val maxColSteps = when {
        dc > 0 -> boardSize - 1 - start.second
        dc < 0 -> start.second
        else -> boardSize
    }
    val steps = projectedSteps.coerceAtMost(minOf(maxRowSteps, maxColSteps))
    return (0..steps).map { i -> (start.first + dr * i) to (start.second + dc * i) }
}

private data class GeneratedSearchBoard(
    val grid: Array<CharArray>,
    val placedWords: List<String>,
    val wordPaths: Map<String, List<Pair<Int, Int>>>
)

private fun generateSearchBoard(
    size: Int,
    words: List<String>,
    directions: List<Pair<Int, Int>>,
    rngSeed: Int
): GeneratedSearchBoard {
    val board = Array(size) { CharArray(size) { ' ' } }
    val rng = Random(rngSeed)
    val wordPaths = mutableMapOf<String, List<Pair<Int, Int>>>()
    val placedWords = mutableListOf<String>()
    val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"

    for (raw in words.sortedByDescending { it.length }) {
        val word = raw.uppercase()
        if (word.length > size) continue
        var placed = false
        val shuffledDirs = directions.shuffled(rng)
        for (attempt in 0 until 120) {
            val (dr, dc) = shuffledDirs[attempt % shuffledDirs.size]
            val rMin = if (dr < 0) word.length - 1 else 0
            val rMax = if (dr > 0) size - word.length else size - 1
            val cMin = if (dc < 0) word.length - 1 else 0
            val cMax = if (dc > 0) size - word.length else size - 1
            if (rMax < rMin || cMax < cMin) continue
            val startR = if (rMax == rMin) rMin else rng.nextInt(rMin, rMax + 1)
            val startC = if (cMax == cMin) cMin else rng.nextInt(cMin, cMax + 1)
            val cells = word.indices.map { i -> (startR + dr * i) to (startC + dc * i) }
            val fits = cells.withIndex().all { (i, rc) ->
                val cur = board[rc.first][rc.second]
                cur == ' ' || cur == word[i]
            }
            if (fits) {
                cells.forEachIndexed { i, rc -> board[rc.first][rc.second] = word[i] }
                wordPaths[word] = cells
                placedWords.add(word)
                placed = true
                break
            }
        }
        if (!placed) {
            // Deterministic non-clobbering scan
            outer@ for ((dr, dc) in directions) {
                for (r in 0 until size) {
                    for (c in 0 until size) {
                        val endR = r + dr * (word.length - 1)
                        val endC = c + dc * (word.length - 1)
                        if (endR !in 0 until size || endC !in 0 until size) continue
                        val cells = word.indices.map { i -> (r + dr * i) to (c + dc * i) }
                        val fits = cells.withIndex().all { (i, rc) ->
                            val cur = board[rc.first][rc.second]
                            cur == ' ' || cur == word[i]
                        }
                        if (fits) {
                            cells.forEachIndexed { i, rc -> board[rc.first][rc.second] = word[i] }
                            wordPaths[word] = cells
                            placedWords.add(word)
                            break@outer
                        }
                    }
                }
            }
        }
    }

    for (r in 0 until size) {
        for (c in 0 until size) {
            if (board[r][c] == ' ') board[r][c] = alphabet[rng.nextInt(alphabet.length)]
        }
    }
    return GeneratedSearchBoard(board, placedWords, wordPaths)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordSearchGameScreen(
    difficulty: Difficulty = Difficulty.BEGINNER,
    stageNumber: Int = 1,
    seed: Int,
    onScoreDelta: (Int) -> Unit,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit,
    onExposeHintContext: (String) -> Unit = {}
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val allCats = WordSearchAndHuntBank.searchCategories
    val unlockedIndices = remember(stageNumber) {
        allCats.indices.filter { stageNumber >= allCats[it].unlockStage }.ifEmpty { listOf(0) }
    }
    var isAllMode by remember(seed, stageNumber) { mutableStateOf(true) }
    var isRandomMode by remember(seed, stageNumber) { mutableStateOf(false) }
    var selectedCategoryIdx by remember(seed, stageNumber) {
        mutableIntStateOf(unlockedIndices[seed.mod(unlockedIndices.size)])
    }
    var boardNonce by remember(seed, difficulty, stageNumber) { mutableIntStateOf(0) }

    val activeCategoryIdx = remember(isAllMode, isRandomMode, selectedCategoryIdx, unlockedIndices, seed, boardNonce, stageNumber) {
        when {
            isAllMode -> unlockedIndices[(seed + stageNumber + boardNonce).mod(unlockedIndices.size)]
            else -> if (selectedCategoryIdx in unlockedIndices) selectedCategoryIdx else unlockedIndices.first()
        }
    }

    val level = remember(activeCategoryIdx, difficulty, stageNumber, seed, boardNonce) {
        WordSearchAndHuntBank.buildSearchLevel(
            categoryIndex = activeCategoryIdx,
            difficulty = difficulty,
            stageNumber = stageNumber,
            seed = seed + boardNonce * 101
        )
    }
    val size = level.gridSize
    val generated = remember(level, boardNonce) {
        generateSearchBoard(
            size = level.gridSize,
            words = level.targetWords,
            directions = level.directions,
            rngSeed = seed + activeCategoryIdx * 43 + boardNonce * 79 + stageNumber * 13
        )
    }
    val board = generated.grid
    val targetWords = generated.placedWords
    val wordPaths = generated.wordPaths

    var selectedCells by remember(generated) { mutableStateOf(listOf<Pair<Int, Int>>()) }
    var dragStartCell by remember(generated) { mutableStateOf<Pair<Int, Int>?>(null) }
    var foundTracks by remember(generated) { mutableStateOf(listOf<FoundWordTrack>()) }
    val foundWordSet = remember(foundTracks) { foundTracks.map { it.word }.toSet() }
    val foundWordColors = remember(foundTracks) { foundTracks.associate { it.word to it.color } }
    var hintCell by remember(generated) { mutableStateOf<Pair<Int, Int>?>(null) }
    var hintCountUsed by remember(generated) { mutableIntStateOf(0) }

    var previewText by remember(generated) { mutableStateOf("") }
    var feedbackKind by remember(generated) { mutableStateOf(SearchFeedbackKind.IDLE) }
    val shakeOffset = remember { Animatable(0f) }
    val popScale = remember { Animatable(1f) }
    var finishedSent by remember(generated) { mutableStateOf(false) }

    // Continuous pulse for hinted cell
    val infinite = rememberInfiniteTransition(label = "hintPulse")
    val hintPulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hintPulseVal"
    )

    // Expose live hint context to global smart hint button
    LaunchedEffect(targetWords, foundWordSet, level.category) {
        val next = targetWords.firstOrNull { it !in foundWordSet }
        if (next != null) {
            val first = wordPaths[next]?.firstOrNull()
            val rowHint = first?.let { "row ${it.first + 1}, col ${it.second + 1}" } ?: "the grid"
            onExposeHintContext(
                "Category ${level.category.title} (${level.tierLabel}). Look for '$next' starting near $rowHint."
            )
        }
    }

    // Track per-word sweep animation progress
    val trackProgress = remember(generated) { mutableStateMapOf<String, Float>() }
    LaunchedEffect(foundTracks.size) {
        foundTracks.lastOrNull()?.let { latest ->
            val anim = Animatable(0f)
            anim.animateTo(1f, tween(340, easing = FastOutSlowInEasing)) {
                trackProgress[latest.word] = value
            }
        }
    }

    // Clear transient FOUND / MISS feedback banner after a short beat
    LaunchedEffect(feedbackKind, previewText) {
        if (feedbackKind == SearchFeedbackKind.FOUND || feedbackKind == SearchFeedbackKind.MISS) {
            delay(1100L)
            if (selectedCells.isEmpty()) {
                feedbackKind = SearchFeedbackKind.IDLE
                previewText = ""
            }
        }
    }

    fun triggerShake() {
        scope.launch {
            shakeOffset.snapTo(0f)
            val seq = listOf(-14f, 14f, -10f, 10f, -5f, 0f)
            seq.forEach { target -> shakeOffset.animateTo(target, tween(45)) }
        }
    }

    fun triggerPop() {
        scope.launch {
            popScale.snapTo(0.92f)
            popScale.animateTo(1.08f, spring(dampingRatio = 0.45f, stiffness = 500f))
            popScale.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 400f))
        }
    }

    fun tryMatch(clearOnMiss: Boolean): Boolean {
        if (selectedCells.isEmpty()) return false
        val selWord = selectedCells.map { board[it.first][it.second] }.joinToString("")
        val revWord = selWord.reversed()
        val matchedWord = targetWords.firstOrNull { (it == selWord || it == revWord) && it !in foundWordSet }
        if (matchedWord != null) {
            SoundFeedback.correct(view, combo = foundTracks.size)
            val trackColor = HighlighterPalette[foundTracks.size % HighlighterPalette.size]
            val pts = 30 + matchedWord.length * 8 + when (difficulty) {
                Difficulty.BEGINNER -> 0
                Difficulty.INTERMEDIATE -> 15
                Difficulty.EXPERT -> 30
            }
            val canonicalPath = selectedCells.toList()
            trackProgress[matchedWord] = 0f
            foundTracks = foundTracks + FoundWordTrack(
                word = matchedWord,
                cells = canonicalPath,
                color = trackColor,
                animKey = foundTracks.size
            )
            if (hintCell != null && wordPaths[matchedWord]?.contains(hintCell) == true) {
                hintCell = null
            }
            selectedCells = emptyList()
            val meaning = level.category.wordMeanings[matchedWord]
            previewText = if (meaning != null) "+$pts  $matchedWord — $meaning" else "+$pts  $matchedWord!"
            feedbackKind = SearchFeedbackKind.FOUND
            triggerPop()
            onScoreDelta(pts)

            if (foundTracks.size >= targetWords.size && !finishedSent) {
                finishedSent = true
                scope.launch {
                    delay(520L)
                    val bonus = (targetWords.size * 35 + size * 10 - hintCountUsed * 15).coerceAtLeast(100)
                    onFinish(
                        bonus,
                        true,
                        "Found all ${targetWords.size} ${level.category.title} words on ${size}×${size}!"
                    )
                }
            }
            return true
        }
        if (clearOnMiss && selectedCells.size >= 2) {
            SoundFeedback.wrong(view)
            previewText = "$selWord — try again"
            feedbackKind = SearchFeedbackKind.MISS
            triggerShake()
            selectedCells = emptyList()
        }
        return false
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isCompact = maxWidth < 360.dp
        val contentMaxW = maxWidth.coerceAtMost(560.dp)
        val screenPad = if (isCompact) 8.dp else 14.dp
        val cardPad = if (size >= 9 || isCompact) 7.dp else 11.dp
        val cellGap = when {
            size >= 10 -> 2.dp
            size >= 8 -> 3.dp
            isCompact -> 3.dp
            else -> 5.dp
        }
        val gridCellSize = ((contentMaxW - screenPad * 2 - cardPad * 2 - cellGap * (size - 1)) / size)
            .coerceIn(26.dp, 48.dp)
        val cellFont = when {
            gridCellSize < 30.dp -> 12.sp
            gridCellSize < 36.dp -> 14.sp
            gridCellSize < 42.dp -> 16.sp
            else -> 18.sp
        }
        val cellPx = with(density) { gridCellSize.toPx() }
        val gapPx = with(density) { cellGap.toPx() }
        val stridePx = cellPx + gapPx
        val primaryColor = MaterialTheme.colorScheme.primary
        val activeColor = HighlighterPalette[foundTracks.size % HighlighterPalette.size]

        fun offsetToCell(pos: Offset): Pair<Int, Int>? {
            val col = (pos.x / stridePx).toInt()
            val row = (pos.y / stridePx).toInt()
            if (row !in 0 until size || col !in 0 until size) return null
            return row to col
        }

        fun cellCenter(rc: Pair<Int, Int>): Offset = Offset(
            x = rc.second * stridePx + cellPx / 2f,
            y = rc.first * stridePx + cellPx / 2f
        )

        Column(
            modifier = Modifier
                .width(contentMaxW)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = screenPad, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Scrollable Category Picker Bar (All + Random + Stage-Locked Categories)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // "All" chip (cycles across unlocked categories)
                Surface(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            SoundFeedback.tap(view)
                            isAllMode = true
                            isRandomMode = false
                            boardNonce += 1
                        }
                        .testTag("search_cat_all"),
                    shape = RoundedCornerShape(24.dp),
                    color = if (isAllMode) primaryColor else MaterialTheme.colorScheme.surface,
                    shadowElevation = if (isAllMode) 3.dp else 0.dp,
                    border = BorderStroke(
                        if (isAllMode) 1.5.dp else 1.2.dp,
                        if (isAllMode) primaryColor else MaterialTheme.colorScheme.outlineVariant
                    )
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
                            selected = isAllMode
                        )
                        Text(
                            text = "All (${unlockedIndices.size}/${allCats.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isAllMode) FontWeight.ExtraBold else FontWeight.SemiBold,
                            maxLines = 1,
                            color = if (isAllMode) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // "Random" chip (rolls a random unlocked category & board each tap)
                val randomAccent = Color(0xFF7C3AED)
                val randomContainer = Color(0xFFEDE9FE)
                Surface(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            SoundFeedback.tap(view)
                            isRandomMode = true
                            isAllMode = false
                            val otherUnlocked = unlockedIndices.filter { it != activeCategoryIdx }
                            val pickPool = if (otherUnlocked.isNotEmpty()) otherUnlocked else unlockedIndices
                            val picked = pickPool.random()
                            selectedCategoryIdx = picked
                            boardNonce += 1
                            previewText = "Random: ${allCats[picked].title}!"
                        }
                        .testTag("search_cat_random"),
                    shape = RoundedCornerShape(24.dp),
                    color = if (isRandomMode) randomAccent else MaterialTheme.colorScheme.surface,
                    shadowElevation = if (isRandomMode) 3.dp else 0.dp,
                    border = BorderStroke(
                        if (isRandomMode) 1.5.dp else 1.2.dp,
                        if (isRandomMode) randomAccent else MaterialTheme.colorScheme.outlineVariant
                    )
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
                            text = "Random",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isRandomMode) FontWeight.ExtraBold else FontWeight.SemiBold,
                            maxLines = 1,
                            color = if (isRandomMode) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Individual category chips with stage-based lock/unlock state
                allCats.forEachIndexed { idx, cat ->
                    val unlocked = stageNumber >= cat.unlockStage
                    val isSelected = !isAllMode && !isRandomMode && idx == activeCategoryIdx
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable {
                                if (!unlocked) {
                                    SoundFeedback.wrong(view)
                                    previewText = "${cat.title} unlocks at Stage ${cat.unlockStage} (you're on Stage $stageNumber)"
                                    feedbackKind = SearchFeedbackKind.MISS
                                    triggerShake()
                                } else {
                                    SoundFeedback.tap(view)
                                    isAllMode = false
                                    isRandomMode = false
                                    if (selectedCategoryIdx != idx) {
                                        selectedCategoryIdx = idx
                                        boardNonce = 0
                                    }
                                }
                            }
                            .testTag("search_cat_${cat.id}"),
                        shape = RoundedCornerShape(24.dp),
                        color = when {
                            isSelected -> cat.accent
                            !unlocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        shadowElevation = if (isSelected) 3.dp else 0.dp,
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.2.dp,
                            when {
                                isSelected -> cat.accent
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
                                    emblemRes = cat.emblemRes,
                                    icon = cat.icon,
                                    accent = cat.accent,
                                    container = cat.container,
                                    size = 26.dp,
                                    selected = isSelected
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
                                            contentDescription = "${cat.title} locked until stage ${cat.unlockStage}",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = cat.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                maxLines = 1,
                                color = when {
                                    isSelected -> Color.White
                                    !unlocked -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                            if (!unlocked) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
                                ) {
                                    Text(
                                        text = "Stg ${cat.unlockStage}",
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

            Spacer(modifier = Modifier.height(10.dp))

            // Difficulty + Progress Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = level.category.container,
                    border = BorderStroke(1.dp, level.category.accent.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier.padding(start = 6.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CategoryEmblemBadge(
                            emblemRes = level.category.emblemRes,
                            icon = level.category.icon,
                            accent = level.category.accent,
                            container = level.category.container,
                            size = 22.dp
                        )
                        Text(
                            text = "${level.category.title} • ${level.tierLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = level.category.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = "${foundWordSet.size} / ${targetWords.size} Found",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (foundWordSet.size == targetWords.size) EmeraldTertiary else MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { foundWordSet.size.toFloat() / targetWords.size.coerceAtLeast(1) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = EmeraldTertiary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Animated Floating Word Preview Pill
            val pillBg by animateColorAsState(
                when (feedbackKind) {
                    SearchFeedbackKind.FOUND -> EmeraldTertiary
                    SearchFeedbackKind.MISS -> CoralError
                    SearchFeedbackKind.DRAG -> activeColor
                    SearchFeedbackKind.IDLE -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                },
                label = "searchPillBg"
            )
            Surface(
                modifier = Modifier
                    .heightIn(min = 38.dp)
                    .graphicsLayer {
                        translationX = shakeOffset.value
                        scaleX = popScale.value
                        scaleY = popScale.value
                    },
                shape = RoundedCornerShape(19.dp),
                color = pillBg
            ) {
                val pillLabel = when {
                    selectedCells.isNotEmpty() -> selectedCells.joinToString(" ") { board[it.first][it.second].toString() }
                    previewText.isNotEmpty() -> previewText
                    level.allowReverse -> "Swipe → ↓ ↘ or ← ↑ backwards"
                    level.allowDiagonal -> "Swipe across, down or diagonally"
                    else -> "Swipe across letters to highlight words"
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = pillLabel,
                        fontFamily = if (selectedCells.isNotEmpty() || feedbackKind == SearchFeedbackKind.FOUND)
                            JetBrainsMonoFontFamily else MaterialTheme.typography.labelMedium.fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (selectedCells.isNotEmpty() || feedbackKind == SearchFeedbackKind.FOUND) 15.sp else 12.sp,
                        color = if (feedbackKind == SearchFeedbackKind.IDLE)
                            MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Word Search Grid Card with Multi-Color Highlighter Capsules
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            ) {
                Box(
                    modifier = Modifier
                        .padding(cardPad)
                        .pointerInput(board, targetWords, foundWordSet, size, stridePx, cellPx) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val startCell = offsetToCell(down.position) ?: return@awaitEachGesture
                                down.consume()
                                val startPos = down.position
                                val prevAnchor = selectedCells.singleOrNull()
                                var dragStarted = false
                                val pointerId = down.id
                                val dragThreshold = cellPx * 0.32f

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                                    if (!change.pressed) {
                                        change.consume()
                                        break
                                    }
                                    change.consume()
                                    val pos = change.position
                                    if (!dragStarted) {
                                        val moved = hypot(pos.x - startPos.x, pos.y - startPos.y) >= dragThreshold
                                        val hovered = offsetToCell(pos)
                                        if (moved || (hovered != null && hovered != startCell)) {
                                            dragStarted = true
                                            dragStartCell = startCell
                                            selectedCells = listOf(startCell)
                                            feedbackKind = SearchFeedbackKind.DRAG
                                            previewText = board[startCell.first][startCell.second].toString()
                                            SoundFeedback.tap(view)
                                        }
                                    }
                                    if (dragStarted) {
                                        val line = snapEightWayLinePath(startCell, pos, stridePx, cellPx, size)
                                        if (line != selectedCells) {
                                            selectedCells = line
                                            feedbackKind = SearchFeedbackKind.DRAG
                                            previewText = line.joinToString("") { board[it.first][it.second].toString() }
                                            SoundFeedback.tap(view)
                                        }
                                    }
                                }

                                dragStartCell = null
                                if (dragStarted) {
                                    if (!tryMatch(clearOnMiss = true)) {
                                        if (selectedCells.size <= 1) {
                                            feedbackKind = SearchFeedbackKind.DRAG
                                        }
                                    }
                                } else {
                                    // Smooth two-tap selection (tap start letter, tap end letter!)
                                    if (prevAnchor != null && prevAnchor != startCell) {
                                        val ray = straightLinePath(prevAnchor, startCell, size)
                                        if (ray != null && ray.size >= 2) {
                                            selectedCells = ray
                                            feedbackKind = SearchFeedbackKind.DRAG
                                            if (!tryMatch(clearOnMiss = true)) {
                                                selectedCells = listOf(startCell)
                                                previewText = board[startCell.first][startCell.second].toString()
                                            }
                                        } else {
                                            SoundFeedback.tap(view)
                                            selectedCells = listOf(startCell)
                                            feedbackKind = SearchFeedbackKind.DRAG
                                            previewText = board[startCell.first][startCell.second].toString()
                                        }
                                    } else if (prevAnchor == startCell) {
                                        SoundFeedback.tap(view)
                                        selectedCells = emptyList()
                                        feedbackKind = SearchFeedbackKind.IDLE
                                        previewText = ""
                                    } else {
                                        SoundFeedback.tap(view)
                                        selectedCells = listOf(startCell)
                                        feedbackKind = SearchFeedbackKind.DRAG
                                        previewText = board[startCell.first][startCell.second].toString()
                                    }
                                }
                            }
                        }
                ) {
                    // Underlying letter tiles
                    Column(verticalArrangement = Arrangement.spacedBy(cellGap)) {
                        for (r in 0 until size) {
                            Row(horizontalArrangement = Arrangement.spacedBy(cellGap)) {
                                for (c in 0 until size) {
                                    val rc = r to c
                                    val isSelected = rc in selectedCells
                                    val isHinted = hintCell == rc
                                    val cellScale by animateFloatAsState(
                                        targetValue = if (isSelected) 1.09f else 1f,
                                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
                                        label = "cellScale"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(gridCellSize)
                                            .scale(cellScale)
                                            .clip(RoundedCornerShape(if (size >= 9) 6.dp else 9.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = board[r][c].toString(),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = cellFont,
                                            color = when {
                                                isSelected -> Color.Transparent
                                                isHinted -> Color(0xFFB45309)
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Animated multi-color highlighter capsules drawn over the board (with crisp translucent fill)
                    Canvas(modifier = Modifier.matchParentSize()) {
                        foundTracks.forEach { track ->
                            if (track.cells.isNotEmpty()) {
                                val start = cellCenter(track.cells.first())
                                val end = cellCenter(track.cells.last())
                                val p = trackProgress[track.word] ?: 1f
                                val animatedEnd = Offset(
                                    x = start.x + (end.x - start.x) * p,
                                    y = start.y + (end.y - start.y) * p
                                )
                                drawLine(
                                    color = track.color.copy(alpha = 0.30f),
                                    start = start,
                                    end = animatedEnd,
                                    strokeWidth = cellPx * 0.84f,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = track.color.copy(alpha = 0.68f),
                                    start = start,
                                    end = animatedEnd,
                                    strokeWidth = 2.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        // Pulsing golden hint ring
                        hintCell?.let { hc ->
                            val c = cellCenter(hc)
                            drawCircle(
                                color = Color(0xFFF59E0B).copy(alpha = 0.32f * hintPulse),
                                radius = cellPx * 0.50f,
                                center = c
                            )
                            drawCircle(
                                color = Color(0xFFD97706),
                                radius = cellPx * 0.46f * hintPulse,
                                center = c,
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                        }

                        // Live dragging highlighter capsule
                        if (selectedCells.isNotEmpty()) {
                            val start = cellCenter(selectedCells.first())
                            val end = cellCenter(selectedCells.last())
                            drawLine(
                                color = activeColor.copy(alpha = 0.36f),
                                start = start,
                                end = end,
                                strokeWidth = cellPx * 0.88f,
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = activeColor.copy(alpha = 0.72f),
                                radius = cellPx * 0.44f,
                                center = end,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }

                    // Crisp high-contrast letters layer specifically for actively dragged cells
                    if (selectedCells.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(cellGap)) {
                            for (r in 0 until size) {
                                Row(horizontalArrangement = Arrangement.spacedBy(cellGap)) {
                                    for (c in 0 until size) {
                                        val isSelected = (r to c) in selectedCells
                                        Box(
                                            modifier = Modifier.size(gridCellSize),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Text(
                                                    text = board[r][c].toString(),
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = cellFont,
                                                    color = activeColor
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

            Spacer(modifier = Modifier.height(12.dp))

            // Word Checklist Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        targetWords.forEach { w ->
                            val foundCol = foundWordColors[w]
                            val done = foundCol != null
                            val chipBg by animateColorAsState(
                                if (done) foundCol!!.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                label = "wordChipBg"
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = chipBg,
                                border = BorderStroke(
                                    width = if (done) 1.5.dp else 1.dp,
                                    color = if (done) foundCol!! else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (done) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = "Found",
                                            tint = foundCol!!,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = if (done && level.category.wordMeanings.containsKey(w))
                                            "$w (${level.category.wordMeanings[w]})"
                                        else w,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (isCompact) 11.sp else 12.sp,
                                        textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                                        color = if (done) foundCol!! else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        selectedCells = emptyList()
                        feedbackKind = SearchFeedbackKind.IDLE
                        previewText = ""
                    },
                    modifier = Modifier.weight(0.9f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Rounded.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear", maxLines = 1, fontSize = 13.sp)
                }
                Button(
                    onClick = {
                        val remaining = targetWords.firstOrNull { it !in foundWordSet }
                        val start = remaining?.let { wordPaths[it]?.firstOrNull() }
                        if (start != null) {
                            SoundFeedback.tap(view)
                            hintCell = start
                            hintCountUsed += 1
                            previewText = "Hint: Look for '$remaining' at pulsing ring"
                            feedbackKind = SearchFeedbackKind.DRAG
                        }
                    },
                    modifier = Modifier.weight(1.2f).heightIn(min = 48.dp).testTag("search_hint_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hint", maxLines = 1, fontSize = 13.sp)
                }
                FilledTonalButton(
                    onClick = {
                        SoundFeedback.tap(view)
                        boardNonce += 1
                    },
                    modifier = Modifier.weight(0.9f).heightIn(min = 48.dp).testTag("search_new_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New", maxLines = 1, fontSize = 13.sp)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
