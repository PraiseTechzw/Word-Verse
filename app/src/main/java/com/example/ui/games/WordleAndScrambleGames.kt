package com.example.ui.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.games.AntiRepeatDeck
import com.example.games.Difficulty
import com.example.games.WordBank
import com.example.games.WordSearchAndHuntBank
import com.example.ui.theme.*
import com.example.util.SoundFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.random.Random

private enum class TileMark { NONE, ABSENT, PRESENT, CORRECT }

@Composable
private fun WordPackToggleRow(
    useShona: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val view = LocalView.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val options = listOf(false to "English", true to "Shona")
        options.forEach { (isShonaOpt, label) ->
            val selected = useShona == isShonaOpt
            val accent = if (isShonaOpt) WordSearchAndHuntBank.categoryAccentFor("shona") else MaterialTheme.colorScheme.primary
            val container = if (isShonaOpt) WordSearchAndHuntBank.categoryContainerFor("shona") else MaterialTheme.colorScheme.primaryContainer
            Surface(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable {
                        if (!selected) {
                            SoundFeedback.tap(view)
                            onToggle(isShonaOpt)
                        }
                    }
                    .testTag(if (isShonaOpt) "lang_chip_shona" else "lang_chip_english"),
                shape = RoundedCornerShape(24.dp),
                color = if (selected) accent else MaterialTheme.colorScheme.surface,
                shadowElevation = if (selected) 2.dp else 0.dp,
                border = BorderStroke(1.2.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(start = 8.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CategoryEmblemBadge(
                        emblemRes = if (isShonaOpt) R.drawable.img_cat_shona_emblem_1798368380060 else null,
                        icon = if (isShonaOpt) Icons.Rounded.Translate else Icons.Rounded.MenuBook,
                        accent = accent,
                        container = container,
                        size = 24.dp,
                        selected = selected
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

private fun evaluateWordleGuess(guess: String, target: String): List<TileMark> {
    val result = MutableList(target.length) { TileMark.ABSENT }
    val remaining = target.toMutableList()
    for (i in target.indices) {
        if (guess[i] == target[i]) {
            result[i] = TileMark.CORRECT
            remaining[i] = '_'
        }
    }
    for (i in target.indices) {
        if (result[i] == TileMark.CORRECT) continue
        val idx = remaining.indexOf(guess[i])
        if (idx >= 0) {
            result[i] = TileMark.PRESENT
            remaining[idx] = '_'
        }
    }
    return result
}

@Composable
fun WordleGameScreen(
    difficulty: Difficulty,
    seed: Int,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit,
    onExposeHintContext: (String) -> Unit
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    var useShona by remember(seed, difficulty) { mutableStateOf(false) }
    val pool = remember(difficulty, useShona) {
        when {
            useShona && difficulty == Difficulty.EXPERT -> WordBank.shonaWordle6Words
            useShona -> WordBank.shonaWordle5Words
            difficulty == Difficulty.EXPERT -> WordBank.wordle6Words
            else -> WordBank.wordle5Words
        }
    }
    val target = remember(seed, difficulty, useShona) {
        val salt = (if (difficulty == Difficulty.EXPERT) 607 else 503) + if (useShona) 97 else 0
        AntiRepeatDeck.pick(pool, index = seed, deckSalt = salt).uppercase()
    }
    val wordLen = target.length
    val maxAttempts = 6
    val shonaMeaning = if (useShona) WordSearchAndHuntBank.shonaMeanings[target] else null

    LaunchedEffect(target, useShona) {
        val lang = if (useShona) "Shona" else "English"
        val meaningHint = shonaMeaning?.let { " Meaning: '$it'." }.orEmpty()
        onExposeHintContext("Target is a $wordLen-letter $lang word starting with '${target.first()}' and ending with '${target.last()}'.$meaningHint")
    }

    var guesses by remember(target) { mutableStateOf(listOf<String>()) }
    var currentInput by remember(target) { mutableStateOf("") }
    var statusMsg by remember(target) {
        mutableStateOf(
            if (useShona) "Guess the $wordLen-letter Shona word" else "Guess the $wordLen-letter secret word"
        )
    }
    var bannerTone by remember(target) { mutableStateOf(GameBannerTone.IDLE) }
    var bannerKey by remember(target) { mutableIntStateOf(0) }
    var popCol by remember(target) { mutableIntStateOf(-1) }
    val activeRowShake = remember { Animatable(0f) }

    val letterStates = remember(guesses, target) {
        val map = mutableMapOf<Char, TileMark>()
        guesses.forEach { g ->
            val marks = evaluateWordleGuess(g, target)
            g.forEachIndexed { idx, ch ->
                val prev = map[ch] ?: TileMark.NONE
                val next = marks[idx]
                if (next.ordinal > prev.ordinal) map[ch] = next
            }
        }
        map
    }

    fun shakeActiveRow() {
        scope.launch {
            activeRowShake.snapTo(0f)
            listOf(-14f, 14f, -10f, 10f, -4f, 0f).forEach { activeRowShake.animateTo(it, tween(42)) }
        }
    }

    fun submitGuess() {
        if (currentInput.length != wordLen) {
            SoundFeedback.wrong(view)
            statusMsg = "Enter $wordLen letters first!"
            bannerTone = GameBannerTone.ERROR
            bannerKey += 1
            shakeActiveRow()
            return
        }
        val nextGuesses = guesses + currentInput
        guesses = nextGuesses
        val guessed = currentInput
        currentInput = ""
        popCol = -1
        if (guessed == target) {
            SoundFeedback.correct(view)
            statusMsg = if (shonaMeaning != null) "$target — $shonaMeaning!" else "Brilliant! $target!"
            bannerTone = GameBannerTone.SUCCESS
            bannerKey += 1
            scope.launch {
                delay(520L)
                val score = (maxAttempts - nextGuesses.size + 1) * 40 + 60
                val sub = if (shonaMeaning != null) "Solved $target ($shonaMeaning) in ${nextGuesses.size}/$maxAttempts tries!"
                else "Solved $target in ${nextGuesses.size}/$maxAttempts tries!"
                onFinish(score, true, sub)
            }
        } else if (nextGuesses.size >= maxAttempts) {
            SoundFeedback.wrong(view)
            statusMsg = if (shonaMeaning != null) "Word was $target ($shonaMeaning)" else "Word was $target"
            bannerTone = GameBannerTone.ERROR
            bannerKey += 1
            scope.launch {
                delay(650L)
                val sub = if (shonaMeaning != null) "The Shona word was $target ($shonaMeaning)."
                else "The secret word was $target."
                onFinish(20, false, sub)
            }
        } else {
            SoundFeedback.tap(view)
            statusMsg = "${maxAttempts - nextGuesses.size} tries left"
            bannerTone = GameBannerTone.IDLE
        }
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isCompact = maxWidth < 360.dp
        val contentMaxW = maxWidth.coerceAtMost(520.dp)
        val boardGap = if (isCompact) 5.dp else 7.dp
        val boardAvail = (contentMaxW - 36.dp - boardGap * (wordLen - 1))
        val tileSize = (boardAvail / wordLen).coerceIn(38.dp, 54.dp)
        val tileFont = if (tileSize < 44.dp) 18.sp else 22.sp

        Column(
            modifier = Modifier
                .width(contentMaxW)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isCompact) 8.dp else 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WordPackToggleRow(useShona = useShona, onToggle = { useShona = it })
            Spacer(modifier = Modifier.height(8.dp))

            // Compact legend + tries dots
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    LegendDot(TileCorrect, "Exact")
                    LegendDot(TilePresent, "Close")
                    LegendDot(TileAbsent, "Miss")
                }
                LivesDotRow(
                    livesLeft = (maxAttempts - guesses.size).coerceAtLeast(0),
                    maxLives = maxAttempts,
                    activeColor = MaterialTheme.colorScheme.primary,
                    dotSize = 9.dp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedGameStatusBanner(
                text = statusMsg,
                tone = bannerTone,
                pulseKey = bannerKey
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Elevated game board container
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(if (isCompact) 10.dp else 14.dp),
                    verticalArrangement = Arrangement.spacedBy(boardGap)
                ) {
                    for (row in 0 until maxAttempts) {
                        val submittedWord = guesses.getOrNull(row)
                        val marks = submittedWord?.let { evaluateWordleGuess(it, target) }
                        val isActiveRow = row == guesses.size
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(boardGap),
                            modifier = if (isActiveRow) {
                                Modifier.graphicsLayer { translationX = activeRowShake.value }
                            } else Modifier
                        ) {
                            for (col in 0 until wordLen) {
                                val charText = when {
                                    submittedWord != null -> submittedWord[col].toString()
                                    isActiveRow -> currentInput.getOrNull(col)?.toString().orEmpty()
                                    else -> ""
                                }
                                val mark = marks?.getOrNull(col) ?: TileMark.NONE
                                WordleFlipTile(
                                    charText = charText,
                                    mark = mark,
                                    colIndex = col,
                                    popNow = isActiveRow && col == popCol && charText.isNotEmpty(),
                                    tileSize = tileSize,
                                    fontSize = tileFont
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (isCompact) 14.dp else 18.dp))

            // Beveled 3D tactile keyboard
            val keyboardRows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
            val keyGap = if (isCompact) 3.dp else 4.dp
            val keyFont = if (isCompact) 12.sp else 14.sp
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                keyboardRows.forEachIndexed { idx, rowLetters ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(keyGap),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (idx == 1) Spacer(modifier = Modifier.weight(0.5f))
                        if (idx == 2) {
                            TactileKeySurface(
                                containerColor = MaterialTheme.colorScheme.primary,
                                lipColor = androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.primary, Color.Black, 0.22f),
                                shape = RoundedCornerShape(10.dp),
                                onClick = { submitGuess() },
                                modifier = Modifier
                                    .weight(1.45f)
                                    .height(48.dp)
                                    .testTag("wordle_enter_key")
                            ) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = "Submit guess",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        rowLetters.forEach { ch ->
                            val mark = letterStates[ch] ?: TileMark.NONE
                            val keyBg by animateColorAsState(
                                when (mark) {
                                    TileMark.CORRECT -> TileCorrect
                                    TileMark.PRESENT -> TilePresent
                                    TileMark.ABSENT -> TileAbsent.copy(alpha = 0.72f)
                                    TileMark.NONE -> MaterialTheme.colorScheme.surface
                                },
                                label = "wKeyBg"
                            )
                            val lipColor = when (mark) {
                                TileMark.CORRECT -> Color(0xFF047857)
                                TileMark.PRESENT -> Color(0xFFB45309)
                                TileMark.ABSENT -> Color(0xFF4B5563)
                                TileMark.NONE -> MaterialTheme.colorScheme.outlineVariant
                            }
                            TactileKeySurface(
                                containerColor = keyBg,
                                lipColor = lipColor,
                                shape = RoundedCornerShape(8.dp),
                                border = if (mark == TileMark.NONE) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)) else null,
                                onClick = {
                                    if (currentInput.length < wordLen) {
                                        SoundFeedback.tap(view)
                                        popCol = currentInput.length
                                        currentInput += ch
                                    }
                                },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text(
                                    text = ch.toString(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = keyFont,
                                    maxLines = 1,
                                    color = if (mark == TileMark.NONE) MaterialTheme.colorScheme.onSurface else Color.White
                                )
                            }
                        }
                        if (idx == 1) Spacer(modifier = Modifier.weight(0.5f))
                        if (idx == 2) {
                            TactileKeySurface(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                lipColor = MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(10.dp),
                                onClick = {
                                    if (currentInput.isNotEmpty()) {
                                        SoundFeedback.tap(view)
                                        currentInput = currentInput.dropLast(1)
                                        popCol = -1
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.45f)
                                    .height(48.dp)
                                    .testTag("wordle_backspace_key")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = "Delete letter",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun WordleFlipTile(
    charText: String,
    mark: TileMark,
    colIndex: Int,
    popNow: Boolean,
    tileSize: androidx.compose.ui.unit.Dp,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    val flipAnim = remember(mark) { Animatable(if (mark != TileMark.NONE) 0f else 180f) }
    var revealed by remember(mark) { mutableStateOf(mark == TileMark.NONE) }
    LaunchedEffect(mark) {
        if (mark != TileMark.NONE) {
            delay(colIndex * 85L)
            flipAnim.animateTo(90f, tween(130))
            revealed = true
            flipAnim.animateTo(0f, tween(160))
        }
    }
    val typeScale by animateFloatAsState(
        targetValue = if (popNow) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 520f),
        label = "typePop"
    )
    val bg = if (revealed) {
        when (mark) {
            TileMark.CORRECT -> TileCorrect
            TileMark.PRESENT -> TilePresent
            TileMark.ABSENT -> TileAbsent
            TileMark.NONE -> MaterialTheme.colorScheme.surface
        }
    } else MaterialTheme.colorScheme.surface

    val borderCol = when {
        revealed && mark != TileMark.NONE -> Color.Transparent
        charText.isNotEmpty() -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = Modifier
            .size(tileSize)
            .graphicsLayer {
                rotationX = if (mark != TileMark.NONE) flipAnim.value else 0f
                scaleX = typeScale
                scaleY = typeScale
                cameraDistance = 12f * density
            },
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(if (revealed && mark != TileMark.NONE) 0.dp else 1.8.dp, borderCol)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = charText,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = fontSize,
                color = if (revealed && mark != TileMark.NONE) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun ScrambleGameScreen(
    difficulty: Difficulty,
    seed: Int,
    onScoreDelta: (Int) -> Unit,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit,
    onExposeHintContext: (String) -> Unit
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    var useShona by remember(seed, difficulty) { mutableStateOf(false) }
    val pool = remember(difficulty, seed, useShona) {
        if (useShona) {
            AntiRepeatDeck.pickBatch(WordBank.shonaScramblePool, startIndex = seed * 3, count = 3, deckSalt = 743)
        } else {
            val primary = WordBank.scramblePool[difficulty] ?: WordBank.scramblePool.getValue(Difficulty.BEGINNER)
            val combined = (primary + WordBank.scramblePool.values.flatten()).distinctBy { it.first }
            val activePool = if (combined.size >= 30) combined else primary
            AntiRepeatDeck.pickBatch(activePool, startIndex = seed * 3, count = 3, deckSalt = 811 + difficulty.ordinal * 31)
        }
    }
    var roundIndex by remember(seed, difficulty, useShona) { mutableIntStateOf(0) }
    var totalRawScore by remember(seed, difficulty, useShona) { mutableIntStateOf(0) }

    val (targetWord, clue) = pool[roundIndex]
    var shuffledIndices by remember(roundIndex, targetWord) {
        val indices = targetWord.indices.toList()
        var s = indices.shuffled(Random(seed + roundIndex + 7))
        if (s.map { targetWord[it] }.joinToString("") == targetWord && indices.size > 1) {
            s = indices.reversed()
        }
        mutableStateOf(s)
    }
    var pickedIndices by remember(roundIndex, targetWord) { mutableStateOf(listOf<Int>()) }
    var statusText by remember(roundIndex, targetWord) { mutableStateOf("Tap or swipe tiles in order") }
    var bannerTone by remember(roundIndex, targetWord) { mutableStateOf(GameBannerTone.IDLE) }
    var bannerKey by remember(roundIndex, targetWord) { mutableIntStateOf(0) }
    var burstLabel by remember(roundIndex, targetWord) { mutableStateOf("") }
    var burstKey by remember(roundIndex, targetWord) { mutableIntStateOf(0) }

    LaunchedEffect(targetWord, clue) {
        onExposeHintContext("Scrambled word clue: $clue. Word length is ${targetWord.length}, starts with '${targetWord.first()}'.")
    }

    val currentWord = pickedIndices.map { targetWord[it] }.joinToString("")

    fun revealHintLetter() {
        val nextPos = pickedIndices.size
        if (nextPos >= targetWord.length) return
        val neededChar = targetWord[nextPos]
        val origIdx = targetWord.indices.firstOrNull { it !in pickedIndices && targetWord[it] == neededChar } ?: return
        SoundFeedback.tap(view)
        pickedIndices = pickedIndices + origIdx
        statusText = "Placed '$neededChar' in slot #${nextPos + 1}"
        bannerTone = GameBannerTone.WARNING
        bannerKey += 1
    }

    fun checkAnswer() {
        if (currentWord == targetWord) {
            val pts = 60 + targetWord.length * 8
            totalRawScore += pts
            onScoreDelta(pts)
            statusText = "+$pts  $targetWord!"
            bannerTone = GameBannerTone.SUCCESS
            bannerKey += 1
            burstLabel = "+$pts"
            burstKey += 1
            SoundFeedback.correct(view)
            scope.launch {
                delay(520L)
                if (roundIndex + 1 >= pool.size) {
                    onFinish(totalRawScore, true, "Unscrambled all ${pool.size} words!")
                } else {
                    roundIndex += 1
                }
            }
        } else {
            SoundFeedback.wrong(view)
            statusText = "Not quite — rearrange and try again!"
            bannerTone = GameBannerTone.ERROR
            bannerKey += 1
        }
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val contentMaxW = maxWidth.coerceAtMost(540.dp)
        val isCompact = maxWidth < 360.dp
        val slotGap = 5.dp
        val slotSize = ((contentMaxW - 36.dp - slotGap * (targetWord.length - 1)) / targetWord.length.coerceAtLeast(1))
            .coerceIn(30.dp, 48.dp)
        val slotFont = if (slotSize < 34.dp) 15.sp else 19.sp
        val letterTileSize = if (isCompact) 44.dp else 52.dp

        Column(
            modifier = Modifier
                .width(contentMaxW)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isCompact) 12.dp else 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WordPackToggleRow(useShona = useShona, onToggle = { useShona = it })
            Spacer(modifier = Modifier.height(10.dp))

            GameProgressStrip(
                leadingLabel = if (useShona) "Shona Round ${roundIndex + 1} of ${pool.size}" else "Round ${roundIndex + 1} of ${pool.size}",
                progressCurrent = roundIndex + 1,
                progressTotal = pool.size,
                accentColor = if (useShona) WordSearchAndHuntBank.categoryAccentFor("shona") else MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Gold-trimmed Clue Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                border = BorderStroke(1.5.dp, GoldTrim.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(if (isCompact) 16.dp else 20.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(shape = RoundedCornerShape(10.dp), color = MarigoldContainer) {
                        Text(
                            "CLUE • ${targetWord.length} LETTERS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = OnMarigoldContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = clue,
                        style = if (isCompact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(contentAlignment = Alignment.Center) {
                AnimatedGameStatusBanner(text = statusText, tone = bannerTone, pulseKey = bannerKey)
                FloatingScoreBurst(label = burstLabel, burstKey = burstKey)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Responsive answer slots
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(slotGap, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                for (i in targetWord.indices) {
                    val pickedIdx = pickedIndices.getOrNull(i)
                    val ch = pickedIdx?.let { targetWord[it].toString() }.orEmpty()
                    val slotScale by animateFloatAsState(
                        targetValue = if (ch.isNotEmpty()) 1f else 0.94f,
                        animationSpec = spring(dampingRatio = 0.5f, stiffness = 460f),
                        label = "scrambleSlotScale"
                    )
                    TactileKeySurface(
                        containerColor = if (ch.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        lipColor = if (ch.isNotEmpty()) androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.primary, Color.Black, 0.22f) else MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(10.dp),
                        border = if (ch.isEmpty()) BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)) else null,
                        enabled = pickedIdx != null,
                        onClick = { pickedIndices = pickedIndices.filterIndexed { idx, _ -> idx != i } },
                        modifier = Modifier.size(slotSize).scale(slotScale)
                    ) {
                        Text(
                            text = ch,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = slotFont,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Scrambled letter tiles (tap or drag across tiles to build your word)
            val tileBounds = remember(roundIndex, targetWord, shuffledIndices) {
                mutableStateMapOf<Int, Rect>()
            }
            var dragPoint by remember(roundIndex, targetWord) { mutableStateOf<Offset?>(null) }
            var dragChain by remember(roundIndex, targetWord) { mutableStateOf<List<Int>>(emptyList()) }
            val lineColor = MaterialTheme.colorScheme.primary

            val scrambleDensity = LocalDensity.current
            val scrambleSlopPx = with(scrambleDensity) { 10.dp.toPx() }
            val scramblePadPx = with(scrambleDensity) { 6.dp.toPx() }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .pointerInput(shuffledIndices, targetWord, scrambleSlopPx, scramblePadPx) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val startHit = tileBounds.entries.firstOrNull {
                                it.key !in pickedIndices && it.value.inflate(scramblePadPx).contains(down.position)
                            }?.key ?: return@awaitEachGesture

                            down.consume()
                            val startPos = down.position
                            var dragStarted = false
                            val pointerId = down.id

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
                                    val moved = hypot(pos.x - startPos.x, pos.y - startPos.y) >= scrambleSlopPx
                                    val overOther = tileBounds.entries.firstOrNull {
                                        it.key != startHit && it.key !in pickedIndices && it.value.inflate(scramblePadPx).contains(pos)
                                    }?.key != null
                                    if (moved || overOther) {
                                        dragStarted = true
                                        pickedIndices = pickedIndices + startHit
                                        dragChain = listOf(startHit)
                                        statusText = pickedIndices.joinToString(" ") { targetWord[it].toString() }
                                        bannerTone = GameBannerTone.ACTIVE
                                        SoundFeedback.tap(view)
                                    }
                                }
                                if (dragStarted) {
                                    dragPoint = pos
                                    val hit = tileBounds.entries.firstOrNull {
                                        it.value.inflate(scramblePadPx).contains(pos)
                                    }?.key
                                    if (hit != null) {
                                        if (hit !in pickedIndices) {
                                            pickedIndices = pickedIndices + hit
                                            dragChain = dragChain + hit
                                            statusText = pickedIndices.joinToString(" ") { targetWord[it].toString() }
                                            bannerTone = GameBannerTone.ACTIVE
                                            SoundFeedback.tap(view)
                                        } else if (dragChain.size >= 2 && hit == dragChain[dragChain.size - 2]) {
                                            val last = dragChain.last()
                                            dragChain = dragChain.dropLast(1)
                                            pickedIndices = pickedIndices - last
                                            statusText = pickedIndices.joinToString(" ") { targetWord[it].toString() }
                                            SoundFeedback.tap(view)
                                        }
                                    }
                                }
                            }

                            dragPoint = null
                            if (dragStarted) {
                                dragChain = emptyList()
                                if (pickedIndices.size == targetWord.length) {
                                    checkAnswer()
                                }
                            } else {
                                SoundFeedback.tap(view)
                                pickedIndices = pickedIndices + startHit
                                statusText = pickedIndices.joinToString(" ") { targetWord[it].toString() }
                                bannerTone = GameBannerTone.ACTIVE
                            }
                        }
                    }
            ) {
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(if (isCompact) 8.dp else 10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(if (isCompact) 8.dp else 10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    shuffledIndices.forEach { origIdx ->
                        val used = origIdx in pickedIndices
                        val inDrag = origIdx in dragChain
                        val scale by animateFloatAsState(
                            targetValue = if (inDrag) 1.12f else if (used) 0.9f else 1f,
                            animationSpec = spring(dampingRatio = 0.5f, stiffness = 480f),
                            label = "scrambleTileScale"
                        )
                        TactileKeySurface(
                            containerColor = when {
                                inDrag -> MaterialTheme.colorScheme.primaryContainer
                                used -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            lipColor = when {
                                inDrag -> lineColor
                                used -> Color.Transparent
                                else -> GoldTrimSoft
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                if (inDrag) 2.dp else 1.2.dp,
                                if (inDrag) lineColor else if (used) Color.Transparent else MaterialTheme.colorScheme.outlineVariant
                            ),
                            enabled = !used,
                            onClick = null,
                            modifier = Modifier
                                .size(letterTileSize)
                                .scale(scale)
                                .onGloballyPositioned { coords ->
                                    tileBounds[origIdx] = coords.boundsInParent()
                                }
                        ) {
                            Text(
                                text = targetWord[origIdx].toString(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = if (isCompact) 19.sp else 22.sp,
                                color = when {
                                    inDrag -> lineColor
                                    used -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }

                Canvas(modifier = Modifier.matchParentSize()) {
                    if (dragChain.size >= 2) {
                        for (i in 0 until dragChain.lastIndex) {
                            val a = tileBounds[dragChain[i]]?.center ?: continue
                            val b = tileBounds[dragChain[i + 1]]?.center ?: continue
                            drawLine(lineColor.copy(alpha = 0.45f), a, b, strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
                        }
                    }
                    val ptr = dragPoint
                    if (dragChain.isNotEmpty() && ptr != null) {
                        tileBounds[dragChain.last()]?.center?.let { lastCenter ->
                            drawLine(lineColor.copy(alpha = 0.35f), lastCenter, ptr, strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        pickedIndices = emptyList()
                        statusText = "Tap or swipe tiles in order"
                        bannerTone = GameBannerTone.IDLE
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(Icons.Rounded.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Clear", maxLines = 1, fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = { revealHintLetter() },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Hint", maxLines = 1, fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = { SoundFeedback.tap(view); shuffledIndices = shuffledIndices.shuffled() },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Shuffle", maxLines = 1, fontSize = 13.sp)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { checkAnswer() },
                enabled = currentWord.length == targetWord.length,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("scramble_submit_button"),
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Check Word", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
