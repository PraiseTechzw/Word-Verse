package com.example.ui.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LockOpen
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.games.GameDefinition
import com.example.games.WordBank
import com.example.ui.theme.*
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
    val pair = remember(seed, game.number) {
        com.example.games.AntiRepeatDeck.pick(
            pool = WordBank.missingWords,
            index = seed,
            deckSalt = 419 + game.number * 13
        )
    }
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
    var wrongCount by remember(target) { mutableIntStateOf(0) }
    val maxWrong = 6
    var statusText by remember(target) { mutableStateOf(if (isMissingVowels) "Tap missing vowels" else "Pick a letter to solve") }
    var bannerTone by remember(target) { mutableStateOf(GameBannerTone.IDLE) }
    var bannerKey by remember(target) { mutableIntStateOf(0) }
    var burstLabel by remember(target) { mutableStateOf("") }
    var burstKey by remember(target) { mutableIntStateOf(0) }
    val inkColor = MaterialTheme.colorScheme.onSurface
    val errorColor = MaterialTheme.colorScheme.error

    LaunchedEffect(target, clue, guessed) {
        onExposeHintContext("Word clue: $clue. Length is ${target.length}. Revealed: ${target.map { if (it in guessed) it else '_' }.joinToString("")}.")
    }

    fun pickLetter(ch: Char) {
        if (ch in guessed) return
        guessed = guessed + ch
        if (ch in target) {
            SoundFeedback.correct(view)
            onScoreDelta(15)
            statusText = "Found '$ch'!"
            bannerTone = GameBannerTone.SUCCESS
            bannerKey += 1
            burstLabel = "+15"
            burstKey += 1
            if (target.all { it in guessed }) {
                onFinish(120 + (maxWrong - wrongCount) * 20, true, "Solved $target with $wrongCount mistakes!")
            }
        } else {
            SoundFeedback.wrong(view)
            wrongCount += 1
            statusText = "No '$ch' in word"
            bannerTone = GameBannerTone.ERROR
            bannerKey += 1
            if (wrongCount >= maxWrong) {
                onFinish(20, false, "The word was $target.")
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isCompact = maxWidth < 360.dp
        val contentMaxW = maxWidth.coerceAtMost(540.dp)

        Column(
            modifier = Modifier
                .width(contentMaxW)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isCompact) 10.dp else 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Storybook Gallows & Clue Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, GoldTrimSoft.copy(alpha = 0.7f)),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(if (isCompact) 12.dp else 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.size(if (isCompact) 82.dp else 98.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                            val sw = (size.minDimension * 0.05f).coerceAtLeast(3f)
                            val stroke = Stroke(width = sw, cap = StrokeCap.Round)
                            val pad = size.minDimension * 0.08f
                            val cx = size.width * 0.68f
                            val topY = pad
                            val bottomY = size.height - pad
                            val postX = size.width * 0.26f
                            val ropeEndY = size.height * 0.22f
                            val r = size.height * 0.095f
                            val headY = ropeEndY + r
                            val shoulderY = headY + r + size.height * 0.06f
                            val hipY = size.height * 0.66f
                            drawLine(inkColor, Offset(pad, bottomY), Offset(size.width * 0.78f, bottomY), strokeWidth = sw, cap = StrokeCap.Round)
                            drawLine(inkColor, Offset(postX, bottomY), Offset(postX, topY), strokeWidth = sw, cap = StrokeCap.Round)
                            drawLine(inkColor, Offset(postX, topY), Offset(cx, topY), strokeWidth = sw, cap = StrokeCap.Round)
                            drawLine(inkColor, Offset(cx, topY), Offset(cx, ropeEndY), strokeWidth = sw * 0.72f, cap = StrokeCap.Round)
                            if (wrongCount >= 1) drawCircle(errorColor, radius = r, center = Offset(cx, headY), style = stroke)
                            if (wrongCount >= 2) drawLine(errorColor, Offset(cx, headY + r), Offset(cx, hipY), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
                            if (wrongCount >= 3) drawLine(errorColor, Offset(cx, shoulderY), Offset(cx - size.width * 0.16f, size.height * 0.56f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
                            if (wrongCount >= 4) drawLine(errorColor, Offset(cx, shoulderY), Offset(cx + size.width * 0.16f, size.height * 0.56f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
                            if (wrongCount >= 5) drawLine(errorColor, Offset(cx, hipY), Offset(cx - size.width * 0.14f, size.height * 0.84f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
                            if (wrongCount >= 6) drawLine(errorColor, Offset(cx, hipY), Offset(cx + size.width * 0.14f, size.height * 0.84f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                text = if (isMissingVowels) "FILL VOWELS" else "CLUE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = clue,
                            style = if (isCompact) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LivesDotRow(livesLeft = (maxWrong - wrongCount).coerceAtLeast(0), maxLives = maxWrong, dotSize = 9.dp)
                            Text(
                                "${maxWrong - wrongCount}/$maxWrong",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (maxWrong - wrongCount <= 2) errorColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Box(contentAlignment = Alignment.Center) {
                AnimatedGameStatusBanner(text = statusText, tone = bannerTone, pulseKey = bannerKey)
                FloatingScoreBurst(label = burstLabel, burstKey = burstKey)
            }
            Spacer(modifier = Modifier.height(14.dp))

            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                target.forEach { ch ->
                    val shown = ch in guessed
                    val tileScale by animateFloatAsState(
                        targetValue = if (shown) 1f else 0.94f,
                        animationSpec = spring(dampingRatio = 0.5f, stiffness = 460f),
                        label = "hangSlotScale"
                    )
                    TactileKeySurface(
                        containerColor = if (shown) EmeraldContainer else MaterialTheme.colorScheme.surface,
                        lipColor = if (shown) EmeraldTertiary else MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, if (shown) EmeraldTertiary else MaterialTheme.colorScheme.outline),
                        modifier = Modifier.size(if (isCompact) 34.dp else 40.dp).scale(tileScale)
                    ) {
                        Text(
                            text = if (shown) ch.toString() else "_",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = if (isCompact) 16.sp else 19.sp,
                            color = if (shown) EmeraldTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            val rows = listOf("ABCDEFG", "HIJKLMN", "OPQRSTU", "VWXYZ")
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                rows.forEach { rowChars ->
                    val sidePad = (7 - rowChars.length) / 2f
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (isCompact) 4.dp else 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (sidePad > 0f) Spacer(modifier = Modifier.weight(sidePad))
                        rowChars.forEach { ch ->
                            val used = ch in guessed
                            val hit = used && ch in target
                            val bg by animateColorAsState(
                                when {
                                    hit -> EmeraldTertiary
                                    used -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                label = "hKeyBg"
                            )
                            val lip = when {
                                hit -> Color(0xFF047857)
                                used -> Color.Transparent
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            TactileKeySurface(
                                containerColor = bg,
                                lipColor = lip,
                                shape = RoundedCornerShape(10.dp),
                                border = if (!used) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                                enabled = !used,
                                onClick = { pickLetter(ch) },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text(
                                    text = ch.toString(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = if (isCompact) 13.sp else 15.sp,
                                    color = if (hit) Color.White else if (used) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f) else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        if (sidePad > 0f) Spacer(modifier = Modifier.weight(sidePad))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(
                onClick = {
                    val hidden = target.firstOrNull { it !in guessed }
                    if (hidden != null) pickLetter(hidden)
                },
                shape = CircleShape,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reveal a Letter", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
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

    val filledCorrect = remember(entries, puzzle) {
        var count = 0
        for (r in 0 until size) for (c in 0 until size) {
            if (entries[r][c] == puzzle.grid[r][c]) count++
        }
        count
    }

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
        if (ch != ' ') {
            val nextCol = (c + 1) % size
            val nextRow = if (nextCol == 0) (r + 1) % size else r
            selectedCell = nextRow to nextCol
        }
        if ((0 until size).all { row -> entries[row] == puzzle.grid[row] }) {
            onFinish(220, true, "Completed ${puzzle.title} crossword!")
        }
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isCompact = maxWidth < 360.dp
        val contentMaxW = maxWidth.coerceAtMost(540.dp)
        val cellGap = if (isCompact) 4.dp else 6.dp
        val cellSize = ((contentMaxW - 44.dp - cellGap * (size - 1)) / size).coerceIn(44.dp, 62.dp)

        Column(
            modifier = Modifier
                .width(contentMaxW)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isCompact) 8.dp else 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameProgressStrip(
                leadingLabel = puzzle.title,
                progressCurrent = filledCorrect,
                progressTotal = size * size,
                accentColor = EmeraldTertiary
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Active Row Clue Highlight Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                "${selectedCell.first + 1}",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Text(
                        text = puzzle.acrossClues[selectedCell.first].second,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(if (isCompact) 10.dp else 14.dp),
                    verticalArrangement = Arrangement.spacedBy(cellGap)
                ) {
                    for (r in 0 until size) {
                        val isActiveRow = selectedCell.first == r
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(cellGap),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isActiveRow) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else Color.Transparent)
                                .padding(horizontal = 2.dp, vertical = 2.dp)
                        ) {
                            for (c in 0 until size) {
                                val isSel = selectedCell == (r to c)
                                val valChar = entries[r][c]
                                val correct = valChar == puzzle.grid[r][c]
                                val bg = when {
                                    isSel -> MaterialTheme.colorScheme.primary
                                    valChar != ' ' && correct -> EmeraldContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainer
                                }
                                Surface(
                                    modifier = Modifier
                                        .size(cellSize)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedCell = r to c },
                                    shape = RoundedCornerShape(12.dp),
                                    color = bg,
                                    border = BorderStroke(
                                        width = if (isSel) 2.dp else if (valChar != ' ' && correct) 1.5.dp else 1.dp,
                                        color = if (isSel) androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.primary, Color.Black, 0.22f) else if (valChar != ' ' && correct) EmeraldTertiary else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        if (c == 0) {
                                            Text(
                                                "${r + 1}",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSel) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.align(Alignment.TopStart).padding(start = 5.dp, top = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = if (valChar == ' ') "" else valChar.toString(),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = if (cellSize < 48.dp) 19.sp else 23.sp,
                                            color = if (isSel) Color.White else if (correct) EmeraldTertiary else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("ACROSS CLUES", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        TextButton(
                            onClick = { setCellChar(puzzle.grid[selectedCell.first][selectedCell.second]) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Hint Cell", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    puzzle.acrossClues.forEach { (num, text) ->
                        val active = num - 1 == selectedCell.first
                        Text(
                            "$num. $text",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            val keyRows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
            val keyGap = if (isCompact) 3.dp else 4.dp
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                keyRows.forEachIndexed { idx, rowStr ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(keyGap),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (idx == 1) Spacer(modifier = Modifier.weight(0.5f))
                        if (idx == 2) Spacer(modifier = Modifier.weight(0.75f))
                        rowStr.forEach { ch ->
                            TactileKeySurface(
                                containerColor = MaterialTheme.colorScheme.surface,
                                lipColor = MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                onClick = { setCellChar(ch) },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text(
                                    ch.toString(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = if (isCompact) 12.sp else 13.sp,
                                    maxLines = 1
                                )
                            }
                        }
                        if (idx == 1) Spacer(modifier = Modifier.weight(0.5f))
                        if (idx == 2) {
                            TactileKeySurface(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                lipColor = MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(8.dp),
                                onClick = { setCellChar(' ') },
                                modifier = Modifier.weight(1.5f).height(48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Clear cell", modifier = Modifier.size(18.dp))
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
    var statusText by remember(item) { mutableStateOf("Shift every letter back by ${item.shift}") }
    var bannerTone by remember(item) { mutableStateOf(GameBannerTone.IDLE) }
    var bannerKey by remember(item) { mutableIntStateOf(0) }

    fun submitCipher() {
        if (guess == item.plain) {
            SoundFeedback.correct(view)
            statusText = "Message Unlocked!"
            bannerTone = GameBannerTone.SUCCESS
            bannerKey += 1
            onScoreDelta(160)
            onFinish(180, true, "Cracked the secret word ${item.plain}!")
        } else {
            SoundFeedback.wrong(view)
            statusText = "Not quite — shift back by ${item.shift}!"
            bannerTone = GameBannerTone.ERROR
            bannerKey += 1
        }
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isCompact = maxWidth < 360.dp
        val contentMaxW = maxWidth.coerceAtMost(540.dp)
        Column(
            modifier = Modifier
                .width(contentMaxW)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isCompact) 14.dp else 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                        "CAESAR SHIFT: -${item.shift} LETTERS",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))

            // Secret Encoded Tiles Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, GoldTrimSoft),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("ENCRYPTED CODE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        encoded.forEach { ch ->
                            TactileKeySurface(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                lipColor = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(if (isCompact) 34.dp else 38.dp)
                            ) {
                                Text(
                                    ch.toString(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Hint: ${item.hint}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Interactive Horizontal Shift Reference Key Strip
            Text(
                "CIPHER KEY (scroll to decode)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ('A'..'Z').forEach { plainCh ->
                    val encCh = 'A' + ((plainCh - 'A') + item.shift) % 26
                    val highlight = encCh in encoded
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (highlight) MarigoldContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, if (highlight) GoldTrim else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(encCh.toString(), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = if (highlight) OnMarigoldContainer else MaterialTheme.colorScheme.onSurface)
                            Text("↓", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(plainCh.toString(), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            AnimatedGameStatusBanner(text = statusText, tone = bannerTone, pulseKey = bannerKey)
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = guess,
                onValueChange = { guess = it.uppercase().filter { ch -> ch.isLetter() }.take(item.plain.length) },
                label = { Text("Decoded word (${item.plain.length} letters)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submitCipher() }),
                modifier = Modifier.fillMaxWidth().testTag("cipher_input"),
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        if (guess.length < item.plain.length) {
                            guess = item.plain.take(guess.length + 1)
                            SoundFeedback.tap(view)
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier.weight(0.8f).heightIn(min = 52.dp)
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hint")
                }
                Button(
                    onClick = { submitCipher() },
                    modifier = Modifier.weight(1.3f).heightIn(min = 52.dp).testTag("cipher_submit_button"),
                    shape = CircleShape
                ) {
                    Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Unlock", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
