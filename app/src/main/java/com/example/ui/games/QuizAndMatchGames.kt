package com.example.ui.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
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
import com.example.firebase.AiRiddleChallenge
import com.example.firebase.WordAiRepository
import com.example.games.Difficulty
import com.example.games.GameDefinition
import com.example.games.WordBank
import com.example.ui.theme.*
import com.example.util.SoundFeedback
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun QuizChoiceGameScreen(
    game: GameDefinition,
    difficulty: Difficulty,
    seed: Int,
    aiRepo: WordAiRepository,
    isSignedIn: Boolean,
    onScoreDelta: (Int) -> Unit,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit,
    onExposeHintContext: (String) -> Unit
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val isFourPics = game.quizKind == "fourpics"
    val baseItems = remember(game, seed) {
        if (isFourPics) emptyList()
        else WordBank.quizForKind(game.quizKind).shuffled(Random(seed)).take(5)
    }
    val fourPicItems = remember(game, seed) {
        if (isFourPics) WordBank.fourPicsPool.shuffled(Random(seed)).take(4) else emptyList()
    }

    var currentIndex by remember(seed, game.number) { mutableStateOf(0) }
    var correctCount by remember(seed, game.number) { mutableStateOf(0) }
    var totalScore by remember(seed, game.number) { mutableStateOf(0) }
    var pickedOption by remember(currentIndex) { mutableStateOf<String?>(null) }
    var aiRiddle by remember { mutableStateOf<AiRiddleChallenge?>(null) }
    var loadingAi by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }

    val totalRounds = if (isFourPics) fourPicItems.size else baseItems.size
    val activeFourPic = if (isFourPics) fourPicItems.getOrNull(currentIndex) else null
    val activeQuiz = if (aiRiddle != null) null else baseItems.getOrNull(currentIndex)

    LaunchedEffect(currentIndex, activeQuiz, activeFourPic, aiRiddle) {
        val ctx = when {
            aiRiddle != null -> "Mystery clue: ${aiRiddle!!.clue}. Subtle hint: ${aiRiddle!!.hint}."
            activeFourPic != null -> "Four icons clue: ${activeFourPic.clue}. Answer starts with '${activeFourPic.answer.first()}'."
            activeQuiz != null -> "Prompt: ${activeQuiz.prompt}. Built-in hint: ${activeQuiz.hint}."
            else -> ""
        }
        onExposeHintContext(ctx)
    }

    fun advance(answer: String, chosen: String) {
        if (pickedOption != null) return
        pickedOption = chosen
        if (chosen == answer) {
            SoundFeedback.correct(view)
            correctCount += 1
            totalScore += 45
            onScoreDelta(45)
        } else {
            SoundFeedback.wrong(view)
        }
    }

    fun nextRound() {
        if (aiRiddle != null) {
            aiRiddle = null
            pickedOption = null
            return
        }
        if (currentIndex + 1 >= totalRounds) {
            val won = correctCount >= (totalRounds + 1) / 2
            onFinish(totalScore.coerceAtLeast(20), won, "Answered $correctCount/$totalRounds correctly!")
        } else {
            currentIndex += 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / totalRounds.coerceAtLeast(1) },
                modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "${currentIndex + 1}/$totalRounds",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (game.supportsAi && isSignedIn) {
            Spacer(modifier = Modifier.height(10.dp))
            AssistChip(
                onClick = {
                    loadingAi = true
                    aiError = null
                    scope.launch {
                        val res = aiRepo.generateMysteryRiddle(difficulty.label, game.title)
                        loadingAi = false
                        res.onSuccess {
                            aiRiddle = it
                            pickedOption = null
                        }.onFailure {
                            aiError = it.localizedMessage ?: "Couldn't generate AI riddle."
                        }
                    }
                },
                enabled = !loadingAi,
                leadingIcon = {
                    if (loadingAi) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                label = { Text("Generate Fresh AI Case") }
            )
        }

        if (!aiError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(aiError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(16.dp))

        val promptText: String
        val subtitleText: String
        val answer: String
        val options: List<String>

        when {
            aiRiddle != null -> {
                promptText = aiRiddle!!.clue
                subtitleText = "Gemini AI Mystery"
                answer = aiRiddle!!.answer
                options = aiRiddle!!.options
            }
            activeFourPic != null -> {
                promptText = activeFourPic.clue
                subtitleText = "Four Clues • One Word"
                answer = activeFourPic.answer
                options = activeFourPic.options
            }
            activeQuiz != null -> {
                promptText = activeQuiz.prompt
                subtitleText = activeQuiz.subtitle
                answer = activeQuiz.answer
                options = activeQuiz.options
            }
            else -> return
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = game.category.container
                ) {
                    Text(
                        text = subtitleText.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = game.category.accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                if (activeFourPic != null && aiRiddle == null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (row in 0..1) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                for (col in 0..1) {
                                    val (icon, label) = activeFourPic.icons[row * 2 + col]
                                    Surface(
                                        modifier = Modifier.size(104.dp),
                                        shape = RoundedCornerShape(18.dp),
                                        color = game.category.container
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(icon, contentDescription = label, modifier = Modifier.size(38.dp), tint = game.category.accent)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
                Text(
                    text = promptText,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        val shuffledOpts = remember(promptText, answer) { options.shuffled(Random(seed + currentIndex)) }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            shuffledOpts.forEach { option ->
                val isSelected = pickedOption == option
                val isCorrect = option == answer
                val bgColor by animateColorAsState(
                    when {
                        pickedOption == null -> MaterialTheme.colorScheme.surface
                        isCorrect -> EmeraldContainer
                        isSelected -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                    },
                    label = "optBg"
                )
                val borderCol = when {
                    pickedOption == null -> MaterialTheme.colorScheme.outlineVariant
                    isCorrect -> EmeraldTertiary
                    isSelected -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = pickedOption == null) { advance(answer, option) },
                    shape = RoundedCornerShape(16.dp),
                    color = bgColor,
                    border = BorderStroke(1.5.dp, borderCol)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = option,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (pickedOption != null && isCorrect) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = EmeraldTertiary)
                        }
                    }
                }
            }
        }

        if (pickedOption != null) {
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = { nextRound() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("quiz_next_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (aiRiddle != null) "Back to Quiz" else if (currentIndex + 1 >= totalRounds) "See Results" else "Next Question")
            }
        }
    }
}

@Composable
fun MatchPairsGameScreen(
    game: GameDefinition,
    seed: Int,
    onScoreDelta: (Int) -> Unit,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit
) {
    val view = LocalView.current
    val pairs = remember(game.number, seed) {
        when {
            game.title.contains("Synonym", true) -> WordBank.matchSynonyms
            game.title.contains("Antonym", true) -> WordBank.matchAntonyms
            else -> WordBank.matchDefinitions
        }.shuffled(Random(seed)).take(5)
    }
    val rightSide = remember(pairs) { pairs.map { it.right }.shuffled(Random(seed + 5)) }
    var selectedLeft by remember(pairs) { mutableStateOf<String?>(null) }
    var matchedLeft by remember(pairs) { mutableStateOf(setOf<String>()) }
    var mistakes by remember(pairs) { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Match all ${pairs.size} pairs • Mistakes: $mistakes",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                pairs.forEach { pair ->
                    val done = pair.left in matchedLeft
                    val selected = selectedLeft == pair.left
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !done) { selectedLeft = pair.left },
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            done -> EmeraldContainer
                            selected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(1.5.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = pair.left,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rightSide.forEach { rightText ->
                    val owner = pairs.first { it.right == rightText }
                    val done = owner.left in matchedLeft
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !done && selectedLeft != null) {
                                if (selectedLeft == owner.left) {
                                    SoundFeedback.correct(view)
                                    matchedLeft = matchedLeft + owner.left
                                    selectedLeft = null
                                    onScoreDelta(35)
                                    if (matchedLeft.size == pairs.size) {
                                        val bonus = (pairs.size * 35 - mistakes * 10).coerceAtLeast(50)
                                        onFinish(bonus, true, "Cleared all pairs with $mistakes mistakes!")
                                    }
                                } else {
                                    SoundFeedback.wrong(view)
                                    mistakes += 1
                                    selectedLeft = null
                                }
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (done) EmeraldContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = rightText,
                                style = MaterialTheme.typography.labelLarge,
                                textAlign = TextAlign.Center,
                                color = if (done) EmeraldTertiary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WordConnectionsGameScreen(
    seed: Int,
    onScoreDelta: (Int) -> Unit,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit
) {
    val view = LocalView.current
    val groups = remember(seed) { WordBank.connectionPuzzles[seed % WordBank.connectionPuzzles.size] }
    var solvedGroups by remember(groups) { mutableStateOf(listOf<Int>()) }
    var selected by remember(groups) { mutableStateOf(setOf<String>()) }
    var lives by remember(groups) { mutableStateOf(4) }
    var status by remember(groups) { mutableStateOf("Pick 4 words that share a hidden theme") }

    val remainingWords = remember(groups, solvedGroups) {
        groups.filter { it.colorIndex !in solvedGroups }.flatMap { it.words }.shuffled(Random(seed + 11))
    }

    val groupColors = listOf(MarigoldContainer, EmeraldContainer, CobaltContainer, AccentVioletContainer)
    val groupTextColors = listOf(OnMarigoldContainer, OnEmeraldContainer, OnCobaltContainer, AccentViolet)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(status, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(6.dp))
        Text("Mistakes left: $lives", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
        Spacer(modifier = Modifier.height(14.dp))

        solvedGroups.forEach { gIdx ->
            val g = groups.first { it.colorIndex == gIdx }
            Surface(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                shape = RoundedCornerShape(16.dp),
                color = groupColors[gIdx % groupColors.size]
            ) {
                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(g.title, style = MaterialTheme.typography.labelLarge, color = groupTextColors[gIdx % groupTextColors.size])
                    Text(g.words.joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        val rows = remainingWords.chunked(4)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            rows.forEach { rowWords ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    rowWords.forEach { word ->
                        val isSel = word in selected
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    SoundFeedback.tap(view)
                                    selected = if (isSel) selected - word
                                    else if (selected.size < 4) selected + word
                                    else selected
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                Text(
                                    text = word,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = {
                val match = groups.firstOrNull { g -> g.colorIndex !in solvedGroups && g.words.toSet() == selected }
                if (match != null) {
                    SoundFeedback.correct(view)
                    solvedGroups = solvedGroups + match.colorIndex
                    selected = emptySet()
                    onScoreDelta(55)
                    status = "Found: ${match.title}!"
                    if (solvedGroups.size == groups.size) {
                        onFinish(240 + lives * 20, true, "Grouped all 4 hidden categories!")
                    }
                } else {
                    SoundFeedback.wrong(view)
                    lives -= 1
                    selected = emptySet()
                    status = if (lives <= 0) "Out of tries!" else "Not quite a matching group."
                    if (lives <= 0) {
                        onFinish(solvedGroups.size * 50, false, "You found ${solvedGroups.size}/4 groups.")
                    }
                }
            },
            enabled = selected.size == 4,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("connections_submit_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Submit Group (${selected.size}/4)")
        }
    }
}
