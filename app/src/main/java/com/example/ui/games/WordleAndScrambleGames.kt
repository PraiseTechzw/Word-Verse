package com.example.ui.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.games.Difficulty
import com.example.games.WordBank
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.TileAbsent
import com.example.ui.theme.TileCorrect
import com.example.ui.theme.TilePresent
import com.example.util.SoundFeedback
import kotlin.random.Random

private enum class TileMark { NONE, ABSENT, PRESENT, CORRECT }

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
    val pool = if (difficulty == Difficulty.EXPERT) WordBank.wordle6Words else WordBank.wordle5Words
    val target = remember(seed, difficulty) { pool[seed % pool.size].uppercase() }
    val wordLen = target.length
    val maxAttempts = 6

    LaunchedEffect(target) {
        onExposeHintContext("Target is a $wordLen-letter English word starting with '${target.first()}' and containing '${target.last()}' as its last letter (word: $target).")
    }

    var guesses by remember(target) { mutableStateOf(listOf<String>()) }
    var currentInput by remember(target) { mutableStateOf("") }
    var statusMsg by remember(target) { mutableStateOf("Guess the $wordLen-letter secret word!") }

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

    fun submitGuess() {
        if (currentInput.length != wordLen) {
            SoundFeedback.wrong(view)
            statusMsg = "Enter $wordLen letters first!"
            return
        }
        val nextGuesses = guesses + currentInput
        guesses = nextGuesses
        val guessed = currentInput
        currentInput = ""
        if (guessed == target) {
            val score = (maxAttempts - nextGuesses.size + 1) * 40 + 60
            onFinish(score, true, "Solved $target in ${nextGuesses.size}/$maxAttempts tries!")
        } else if (nextGuesses.size >= maxAttempts) {
            onFinish(20, false, "The secret word was $target.")
        } else {
            SoundFeedback.tap(view)
            statusMsg = "${maxAttempts - nextGuesses.size} tries left"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = statusMsg,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (row in 0 until maxAttempts) {
                val submittedWord = guesses.getOrNull(row)
                val marks = submittedWord?.let { evaluateWordleGuess(it, target) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (col in 0 until wordLen) {
                        val charText = when {
                            submittedWord != null -> submittedWord[col].toString()
                            row == guesses.size -> currentInput.getOrNull(col)?.toString().orEmpty()
                            else -> ""
                        }
                        val mark = marks?.getOrNull(col) ?: TileMark.NONE
                        val bgColor by animateColorAsState(
                            when (mark) {
                                TileMark.CORRECT -> TileCorrect
                                TileMark.PRESENT -> TilePresent
                                TileMark.ABSENT -> TileAbsent
                                TileMark.NONE -> MaterialTheme.colorScheme.surface
                            },
                            label = "tileBg"
                        )
                        val borderColor = if (mark == TileMark.NONE && charText.isNotEmpty())
                            MaterialTheme.colorScheme.primary
                        else if (mark == TileMark.NONE) MaterialTheme.colorScheme.outlineVariant
                        else Color.Transparent
                        Surface(
                            modifier = Modifier.size(if (wordLen == 6) 48.dp else 54.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = bgColor,
                            border = BorderStroke(if (mark == TileMark.NONE) 1.5.dp else 0.dp, borderColor)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = charText,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = if (mark == TileMark.NONE) MaterialTheme.colorScheme.onSurface else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        val keyboardRows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            keyboardRows.forEachIndexed { idx, rowLetters ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (idx == 2) {
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .widthIn(min = 52.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { submitGuess() }
                                .testTag("wordle_enter_key"),
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Icon(Icons.Rounded.Check, contentDescription = "Submit guess", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    rowLetters.forEach { ch ->
                        val mark = letterStates[ch] ?: TileMark.NONE
                        val keyBg = when (mark) {
                            TileMark.CORRECT -> TileCorrect
                            TileMark.PRESENT -> TilePresent
                            TileMark.ABSENT -> TileAbsent.copy(alpha = 0.7f)
                            TileMark.NONE -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .widthIn(min = 31.dp)
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(keyBg)
                                .clickable {
                                    if (currentInput.length < wordLen) {
                                        SoundFeedback.tap(view)
                                        currentInput += ch
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ch.toString(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (mark == TileMark.NONE) MaterialTheme.colorScheme.onSurface else Color.White
                            )
                        }
                    }
                    if (idx == 2) {
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .widthIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (currentInput.isNotEmpty()) {
                                        SoundFeedback.tap(view)
                                        currentInput = currentInput.dropLast(1)
                                    }
                                }
                                .testTag("wordle_backspace_key"),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Delete letter", modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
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
    val pool = remember(difficulty, seed) {
        val list = WordBank.scramblePool[difficulty] ?: WordBank.scramblePool.getValue(Difficulty.BEGINNER)
        list.shuffled(Random(seed)).take(3)
    }
    var roundIndex by remember(seed, difficulty) { mutableStateOf(0) }
    var totalRawScore by remember(seed, difficulty) { mutableStateOf(0) }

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
    var feedback by remember(roundIndex, targetWord) { mutableStateOf("") }

    LaunchedEffect(targetWord, clue) {
        onExposeHintContext("Scrambled word clue: $clue. Word length is ${targetWord.length}, starts with '${targetWord.first()}'.")
    }

    val currentWord = pickedIndices.map { targetWord[it] }.joinToString("")

    fun checkAnswer() {
        if (currentWord == targetWord) {
            val pts = 60 + targetWord.length * 8
            totalRawScore += pts
            onScoreDelta(pts)
            feedback = "Spot on!"
            if (roundIndex + 1 >= pool.size) {
                onFinish(totalRawScore, true, "Unscrambled all ${pool.size} words!")
            } else {
                SoundFeedback.correct(view)
                roundIndex += 1
            }
        } else {
            SoundFeedback.wrong(view)
            feedback = "Not quite — rearrange and try again!"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                text = "Round ${roundIndex + 1} of ${pool.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("CLUE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = clue,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Answer slots
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            for (i in targetWord.indices) {
                val pickedIdx = pickedIndices.getOrNull(i)
                val ch = pickedIdx?.let { targetWord[it].toString() }.orEmpty()
                Surface(
                    modifier = Modifier
                        .size(if (targetWord.length > 7) 36.dp else 46.dp)
                        .clickable(enabled = pickedIdx != null) {
                            pickedIndices = pickedIndices.filterIndexed { idx, _ -> idx != i }
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = if (ch.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.5.dp, if (ch.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = ch,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Scrambled letter tiles
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            shuffledIndices.forEach { origIdx ->
                val used = origIdx in pickedIndices
                Surface(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !used) {
                            SoundFeedback.tap(view)
                            pickedIndices = pickedIndices + origIdx
                            feedback = ""
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = if (used) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface,
                    shadowElevation = if (used) 0.dp else 3.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = targetWord[origIdx].toString(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = if (used) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (feedback.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = feedback,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { pickedIndices = emptyList(); feedback = "" },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Clear, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Clear")
            }
            OutlinedButton(
                onClick = { shuffledIndices = shuffledIndices.shuffled() },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Shuffle")
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = { checkAnswer() },
            enabled = currentWord.length == targetWord.length,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("scramble_submit_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Check Word")
        }
    }
}
