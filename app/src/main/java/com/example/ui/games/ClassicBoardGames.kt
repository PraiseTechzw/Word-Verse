package com.example.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.games.GameDefinition
import com.example.games.WordBank
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.util.SoundFeedback

@Composable
fun HangmanMissingGameScreen(
    game: GameDefinition,
    seed: Int,
    onScoreDelta: (Int) -> Unit,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit,
    onExposeHintContext: (String) -> Unit
) {
    val view = LocalView.current
    val pair = remember(seed) { WordBank.missingWords[seed % WordBank.missingWords.size] }
    val target = pair.first.uppercase()
    val clue = pair.second
    val isMissingVowels = game.number == 81
    val vowels = setOf('A', 'E', 'I', 'O', 'U')

    val initialRevealed = remember(target, isMissingVowels) {
        if (isMissingVowels) target.filter { it !in vowels }.toSet()
        else if (game.number == 6 || game.number == 7 || game.number == 49) {
            setOf(target.first(), target.last())
        } else emptySet()
    }

    var guessed by remember(target) { mutableStateOf(initialRevealed) }
    var wrongCount by remember(target) { mutableStateOf(0) }
    val maxWrong = 6
    val inkColor = MaterialTheme.colorScheme.onSurface
    val errorColor = MaterialTheme.colorScheme.error

    LaunchedEffect(target, clue) {
        onExposeHintContext("Word clue: $clue. Length is ${target.length}. Revealed so far: ${target.map { if (it in guessed) it else '_' }.joinToString("")}.")
    }

    fun pickLetter(ch: Char) {
        if (ch in guessed) return
        guessed = guessed + ch
        if (ch in target) {
            SoundFeedback.correct(view)
            onScoreDelta(15)
            val allFound = target.all { it in guessed }
            if (allFound) {
                onFinish(120 + (maxWrong - wrongCount) * 20, true, "Solved $target with $wrongCount mistakes!")
            }
        } else {
            SoundFeedback.wrong(view)
            wrongCount += 1
            if (wrongCount >= maxWrong) {
                onFinish(20, false, "The word was $target.")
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
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Canvas(modifier = Modifier.size(92.dp)) {
                    val stroke = Stroke(width = 6f, cap = StrokeCap.Round)
                    // Gallows base
                    drawLine(inkColor, Offset(10f, size.height - 10f), Offset(size.width * 0.75f, size.height - 10f), strokeWidth = 6f, cap = StrokeCap.Round)
                    drawLine(inkColor, Offset(size.width * 0.28f, size.height - 10f), Offset(size.width * 0.28f, 12f), strokeWidth = 6f, cap = StrokeCap.Round)
                    drawLine(inkColor, Offset(size.width * 0.28f, 12f), Offset(size.width * 0.68f, 12f), strokeWidth = 6f, cap = StrokeCap.Round)
                    drawLine(inkColor, Offset(size.width * 0.68f, 12f), Offset(size.width * 0.68f, 28f), strokeWidth = 4f, cap = StrokeCap.Round)
                    val cx = size.width * 0.68f
                    if (wrongCount >= 1) drawCircle(errorColor, radius = 13f, center = Offset(cx, 41f), style = stroke)
                    if (wrongCount >= 2) drawLine(errorColor, Offset(cx, 54f), Offset(cx, 92f), strokeWidth = 5f, cap = StrokeCap.Round)
                    if (wrongCount >= 3) drawLine(errorColor, Offset(cx, 62f), Offset(cx - 18f, 78f), strokeWidth = 5f, cap = StrokeCap.Round)
                    if (wrongCount >= 4) drawLine(errorColor, Offset(cx, 62f), Offset(cx + 18f, 78f), strokeWidth = 5f, cap = StrokeCap.Round)
                    if (wrongCount >= 5) drawLine(errorColor, Offset(cx, 92f), Offset(cx - 16f, 114f), strokeWidth = 5f, cap = StrokeCap.Round)
                    if (wrongCount >= 6) drawLine(errorColor, Offset(cx, 92f), Offset(cx + 16f, 114f), strokeWidth = 5f, cap = StrokeCap.Round)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isMissingVowels) "FILL MISSING VOWELS" else "CLUE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = clue, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Lives left: ${maxWrong - wrongCount}/$maxWrong",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (maxWrong - wrongCount <= 2) errorColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            target.forEach { ch ->
                val shown = ch in guessed
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = if (shown) EmeraldContainer else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.5.dp, if (shown) EmeraldTertiary else MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (shown) ch.toString() else "_",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = if (shown) EmeraldTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        val rows = listOf("ABCDEFG", "HIJKLMN", "OPQRSTU", "VWXYZ")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            rows.forEach { rowChars ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    rowChars.forEach { ch ->
                        val used = ch in guessed
                        val hit = used && ch in target
                        Surface(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !used) { pickLetter(ch) },
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                hit -> EmeraldTertiary
                                used -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = ch.toString(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (hit) Color.White else if (used) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MiniCrosswordGameScreen(
    seed: Int,
    onScoreDelta: (Int) -> Unit,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit
) {
    val view = LocalView.current
    val puzzle = remember(seed) { WordBank.verifiedCrosswords[seed % WordBank.verifiedCrosswords.size] }
    val size = puzzle.size
    var entries by remember(puzzle) {
        mutableStateOf(
            Array(size) { r ->
                CharArray(size) { c ->
                    if (r == 0 && c == 0) puzzle.grid[r][c] else ' '
                }
            }.map { it.concatToString() }
        )
    }
    var selectedCell by remember(puzzle) { mutableStateOf(0 to 1) }

    fun setCellChar(ch: Char) {
        val (r, c) = selectedCell
        val rowChars = entries[r].toCharArray()
        rowChars[c] = ch
        entries = entries.toMutableList().also { it[r] = rowChars.concatToString() }
        if (ch == puzzle.grid[r][c]) {
            SoundFeedback.correct(view)
            onScoreDelta(10)
        } else {
            SoundFeedback.tap(view)
        }
        // Auto-advance cursor
        val nextCol = (c + 1) % size
        val nextRow = if (nextCol == 0) (r + 1) % size else r
        selectedCell = nextRow to nextCol
        // Check completion
        val solved = (0 until size).all { row -> entries[row] == puzzle.grid[row] }
        if (solved) {
            onFinish(220, true, "Completed ${puzzle.title} crossword!")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(puzzle.title, style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Row ${selectedCell.first + 1} clue: ${puzzle.acrossClues[selectedCell.first].second}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (r in 0 until size) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0 until size) {
                        val isSel = selectedCell == (r to c)
                        val valChar = entries[r][c]
                        val correct = valChar == puzzle.grid[r][c]
                        Surface(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedCell = r to c },
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isSel -> MaterialTheme.colorScheme.primaryContainer
                                valChar != ' ' && correct -> EmeraldContainer
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = if (isSel) 2.5.dp else 1.dp,
                                color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (valChar == ' ') "" else valChar.toString(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("ACROSS CLUES", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                puzzle.acrossClues.forEach { (num, text) ->
                    Text("$num. $text", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        val keyRows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            keyRows.forEachIndexed { idx, rowStr ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    rowStr.forEach { ch ->
                        Box(
                            modifier = Modifier
                                .widthIn(min = 31.dp)
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { setCellChar(ch) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(ch.toString(), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                    if (idx == 2) {
                        Box(
                            modifier = Modifier
                                .width(48.dp)
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { setCellChar(' ') },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Backspace, contentDescription = "Clear cell", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CipherDecodeGameScreen(
    seed: Int,
    onScoreDelta: (Int) -> Unit,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit
) {
    val view = LocalView.current
    val item = remember(seed) { WordBank.cipherItems[seed % WordBank.cipherItems.size] }
    val encoded = remember(item) {
        item.plain.map { ch ->
            val shifted = ((ch - 'A') + item.shift) % 26
            ('A' + shifted)
        }.joinToString("")
    }
    var guess by remember(item) { mutableStateOf("") }
    var feedback by remember(item) { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer) {
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("CAESAR SHIFT: -${item.shift} LETTERS", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("SECRET CODE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = encoded.toList().joinToString(" "),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("Hint: ${item.hint}", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Example: ${'A' + item.shift} → A", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(
            value = guess,
            onValueChange = { guess = it.uppercase().filter { ch -> ch.isLetter() }.take(item.plain.length) },
            label = { Text("Decoded word (${item.plain.length} letters)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("cipher_input"),
            shape = RoundedCornerShape(16.dp)
        )
        if (feedback.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(feedback, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (guess == item.plain) {
                    onScoreDelta(160)
                    onFinish(180, true, "Cracked the secret word ${item.plain}!")
                } else {
                    SoundFeedback.wrong(view)
                    feedback = "Not quite — shift each letter backward by ${item.shift}!"
                }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("cipher_submit_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Unlock Message")
        }
    }
}
