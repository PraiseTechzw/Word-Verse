package com.example.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DoneAll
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.games.WordBank
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.util.SoundFeedback
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordSearchGameScreen(
    seed: Int,
    onScoreDelta: (Int) -> Unit,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit
) {
    val view = LocalView.current
    val theme = remember(seed) { WordBank.searchThemes[seed % WordBank.searchThemes.size] }
    val size = 7
    val gridData = remember(theme, seed) {
        val board = Array(size) { CharArray(size) { ' ' } }
        val rng = Random(seed + 13)
        val wordCells = mutableMapOf<String, Set<Pair<Int, Int>>>()
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"

        theme.words.forEachIndexed { idx, rawWord ->
            val word = rawWord.uppercase()
            var placed = false
            for (attempt in 0 until 40) {
                val horizontal = (idx + attempt) % 2 == 0
                val row = if (horizontal) rng.nextInt(size) else rng.nextInt(size - word.length + 1)
                val col = if (horizontal) rng.nextInt(size - word.length + 1) else rng.nextInt(size)
                val cells = (word.indices).map { i ->
                    if (horizontal) row to (col + i) else (row + i) to col
                }
                val fits = cells.withIndex().all { (i, rc) ->
                    board[rc.first][rc.second] == ' ' || board[rc.first][rc.second] == word[i]
                }
                if (fits) {
                    cells.forEachIndexed { i, rc -> board[rc.first][rc.second] = word[i] }
                    wordCells[word] = cells.toSet()
                    placed = true
                    break
                }
            }
            if (!placed) {
                val row = idx % size
                val cells = word.indices.filter { it < size }.map { c -> row to c }
                cells.forEachIndexed { i, rc -> board[rc.first][rc.second] = word[i] }
                wordCells[word] = cells.toSet()
            }
        }
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (board[r][c] == ' ') board[r][c] = alphabet[rng.nextInt(alphabet.length)]
            }
        }
        board to wordCells
    }

    val board = gridData.first
    val wordCells = gridData.second

    var selectedCells by remember(theme) { mutableStateOf(listOf<Pair<Int, Int>>()) }
    var foundWords by remember(theme) { mutableStateOf(setOf<String>()) }
    var foundCells by remember(theme) { mutableStateOf(setOf<Pair<Int, Int>>()) }

    fun tryMatch() {
        val selWord = selectedCells.map { board[it.first][it.second] }.joinToString("")
        val revWord = selWord.reversed()
        val match = theme.words.firstOrNull { (it == selWord || it == revWord) && it !in foundWords }
        if (match != null) {
            SoundFeedback.correct(view)
            foundWords = foundWords + match
            foundCells = foundCells + (wordCells[match] ?: selectedCells.toSet())
            selectedCells = emptyList()
            onScoreDelta(45)
            if (foundWords.size == theme.words.size) {
                onFinish(theme.words.size * 45 + 60, true, "Found all ${theme.words.size} hidden words!")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Theme: ${theme.title} • Tap letters in order",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            theme.words.forEach { w ->
                val done = w in foundWords
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (done) EmeraldContainer else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = w,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (done) EmeraldTertiary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (r in 0 until size) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (c in 0 until size) {
                            val rc = r to c
                            val isSelected = rc in selectedCells
                            val isFound = rc in foundCells
                            val bg = when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                isFound -> EmeraldTertiary
                                else -> MaterialTheme.colorScheme.surfaceContainer
                            }
                            Surface(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        SoundFeedback.tap(view)
                                        selectedCells = if (isSelected) selectedCells - rc else selectedCells + rc
                                        tryMatch()
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = bg
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = board[r][c].toString(),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = if (isSelected || isFound) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = if (selectedCells.isEmpty()) "Selected: —" else "Selected: ${selectedCells.joinToString("") { board[it.first][it.second].toString() }}",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { selectedCells = emptyList() },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Clear Selection")
            }
            Button(
                onClick = {
                    val remaining = theme.words.firstOrNull { it !in foundWords }
                    if (remaining != null) {
                        val firstCell = wordCells[remaining]?.firstOrNull()
                        if (firstCell != null) selectedCells = listOf(firstCell)
                    }
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Reveal Letter")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordHuntWheelScreen(
    seed: Int,
    timeLeftSeconds: Int,
    onScoreDelta: (Int) -> Unit,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit
) {
    val view = LocalView.current
    val pack = remember(seed) { WordBank.huntPacks[seed % WordBank.huntPacks.size] }
    var letters by remember(pack) { mutableStateOf(pack.letters.toList()) }
    var pickedIndices by remember(pack) { mutableStateOf(listOf<Int>()) }
    var foundWords by remember(pack) { mutableStateOf(listOf<String>()) }
    var message by remember(pack) { mutableStateOf("Forge 3+ letter words using these tiles!") }
    var score by remember(pack) { mutableStateOf(0) }

    LaunchedEffect(timeLeftSeconds) {
        if (timeLeftSeconds <= 0) {
            onFinish(score.coerceAtLeast(foundWords.size * 25), foundWords.isNotEmpty(), "Found ${foundWords.size} words before time ran out!")
        }
    }

    val currentWord = pickedIndices.map { letters[it] }.joinToString("")

    fun submitWord() {
        val w = currentWord
        when {
            w.length < 3 -> {
                SoundFeedback.wrong(view)
                message = "Words must be at least 3 letters."
            }
            w in foundWords -> {
                SoundFeedback.wrong(view)
                message = "Already discovered $w!"
            }
            w in pack.validWords || w in WordBank.validDictionarySet -> {
                val pts = when (w.length) {
                    3 -> 20; 4 -> 35; 5 -> 55; else -> 80
                }
                SoundFeedback.correct(view)
                foundWords = listOf(w) + foundWords
                score += pts
                onScoreDelta(pts)
                message = "Nice! +$pts for $w"
            }
            else -> {
                SoundFeedback.wrong(view)
                message = "Not in this letter pack's dictionary."
            }
        }
        pickedIndices = emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${pack.title} • ${foundWords.size} words found",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(14.dp))
        Surface(
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(16.dp)) {
                Text(
                    text = currentWord.ifEmpty { "TAP LETTERS" },
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = if (currentWord.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
        Spacer(modifier = Modifier.height(18.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            letters.forEachIndexed { idx, ch ->
                val active = idx in pickedIndices
                Surface(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !active) {
                            SoundFeedback.tap(view)
                            pickedIndices = pickedIndices + idx
                        },
                    shape = CircleShape,
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                    shadowElevation = if (active) 0.dp else 4.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = ch.toString(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { letters = letters.shuffled(); pickedIndices = emptyList() },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Shuffle")
            }
            OutlinedButton(
                onClick = { if (pickedIndices.isNotEmpty()) pickedIndices = pickedIndices.dropLast(1) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Backspace, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Undo")
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { submitWord() },
                enabled = currentWord.length >= 3,
                modifier = Modifier.weight(1.4f).heightIn(min = 52.dp).testTag("hunt_submit_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Submit")
            }
            FilledTonalButton(
                onClick = {
                    onFinish(score.coerceAtLeast(10), foundWords.size >= 2, "Submitted ${foundWords.size} words for $score pts!")
                },
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Finish")
            }
        }

        if (foundWords.isNotEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                foundWords.forEach { w ->
                    AssistChip(onClick = {}, label = { Text(w, fontFamily = JetBrainsMonoFontFamily) })
                }
            }
        }
    }
}
