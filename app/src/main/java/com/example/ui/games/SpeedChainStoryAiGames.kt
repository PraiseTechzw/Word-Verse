package com.example.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.AiWordEvaluation
import com.example.firebase.WordAiRepository
import com.example.games.Difficulty
import com.example.games.GameDefinition
import com.example.games.WordBank
import com.example.ui.theme.*
import com.example.util.SoundFeedback
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun FastTypeGameScreen(
    game: GameDefinition,
    seed: Int,
    timeLeftSeconds: Int,
    onScoreDelta: (Int) -> Unit,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit
) {
    val view = LocalView.current
    val words = remember(seed) { WordBank.fastTypeWords.shuffled(Random(seed)).take(8) }
    var idx by remember(words) { mutableStateOf(0) }
    var input by remember(words) { mutableStateOf("") }
    var score by remember(words) { mutableStateOf(0) }
    val showRival = game.number in listOf(23, 51, 52, 53, 54, 59)
    val rivalProgress = ((idx * 10 + (60 - timeLeftSeconds.coerceAtMost(60)) * 2) / 100f).coerceIn(0.05f, 0.96f)

    LaunchedEffect(timeLeftSeconds) {
        if (timeLeftSeconds <= 0) {
            onFinish(score, idx >= 3, "Typed $idx/${words.size} words before the clock stopped!")
        }
    }

    val target = words.getOrElse(idx) { words.last() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showRival) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("LIVE ARENA PROGRESS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("You", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(46.dp))
                        LinearProgressIndicator(
                            progress = { idx.toFloat() / words.size },
                            modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = EmeraldTertiary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Rival", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(46.dp))
                        LinearProgressIndicator(
                            progress = { rivalProgress },
                            modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = CoralError
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Text("Word ${idx + 1} of ${words.size}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = target,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(
            value = input,
            onValueChange = { raw ->
                val clean = raw.uppercase().filter { it.isLetter() }
                input = clean
                if (clean == target) {
                    val pts = 35 + target.length * 4
                    score += pts
                    onScoreDelta(pts)
                    input = ""
                    if (idx + 1 >= words.size) {
                        onFinish(score + timeLeftSeconds * 2, true, "Cleared all ${words.size} words with ${timeLeftSeconds}s to spare!")
                    } else {
                        SoundFeedback.correct(view)
                        idx += 1
                    }
                }
            },
            label = { Text("Type the word above") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("fast_type_input"),
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordChainLadderScreen(
    game: GameDefinition,
    seed: Int,
    onScoreDelta: (Int) -> Unit,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit
) {
    val view = LocalView.current
    val isLadder = game.number == 74
    if (isLadder) {
        val pack = remember(seed) { WordBank.ladderPacks[seed % WordBank.ladderPacks.size] }
        var stepIndex by remember(pack) { mutableStateOf(1) }
        var input by remember(pack) { mutableStateOf("") }
        var feedback by remember(pack) { mutableStateOf("Change 1 letter at a time to reach ${pack.goal}") }
        val current = pack.steps[stepIndex - 1]
        val nextWord = pack.steps[stepIndex]

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("${pack.start} → ${pack.goal}", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(feedback, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pack.steps.forEachIndexed { idx, w ->
                    val revealed = idx < stepIndex || idx == pack.steps.lastIndex
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (revealed) EmeraldContainer else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (revealed) w else "????",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            color = if (revealed) EmeraldTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            val diffHint = current.indices.firstOrNull { current[it] != nextWord[it] } ?: 0
            Text("Hint: Change letter #${diffHint + 1} of $current to '${nextWord[diffHint]}'", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = input,
                onValueChange = { input = it.uppercase().filter { ch -> ch.isLetter() }.take(nextWord.length) },
                label = { Text("Next rung (${nextWord.length} letters)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("ladder_input"),
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    if (input == nextWord) {
                        onScoreDelta(45)
                        input = ""
                        if (stepIndex + 1 >= pack.steps.size - 1) {
                            onFinish(180, true, "Climbed from ${pack.start} to ${pack.goal}!")
                        } else {
                            SoundFeedback.correct(view)
                            stepIndex += 1
                            feedback = "Step cleared! Keep climbing."
                        }
                    } else {
                        SoundFeedback.wrong(view)
                        feedback = "Try again — check the single changed letter."
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Step Up Ladder")
            }
        }
    } else {
        var chain by remember(seed) { mutableStateOf(listOf(listOf("SPARK", "LIGHT", "CROWN", "MAGIC")[seed % 4])) }
        var input by remember { mutableStateOf("") }
        var feedback by remember { mutableStateOf("Play a word starting with the last letter!") }
        val lastWord = chain.last()
        val requiredStart = lastWord.last()

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Chain target: 6 words", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                chain.forEach { w ->
                    AssistChip(onClick = {}, label = { Text(w, fontFamily = JetBrainsMonoFontFamily) })
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("START NEXT WORD WITH", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(requiredStart.toString(), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 42.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(feedback, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = input,
                onValueChange = { input = it.uppercase().filter { ch -> ch.isLetter() } },
                label = { Text("Word starting with '$requiredStart'") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("chain_input"),
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    val w = input.trim().uppercase()
                    when {
                        w.length < 3 -> {
                            SoundFeedback.wrong(view)
                            feedback = "Use at least 3 letters!"
                        }
                        w.first() != requiredStart -> {
                            SoundFeedback.wrong(view)
                            feedback = "Must start with '$requiredStart'!"
                        }
                        w in chain -> {
                            SoundFeedback.wrong(view)
                            feedback = "You already used $w!"
                        }
                        else -> {
                            SoundFeedback.correct(view)
                            chain = chain + w
                            input = ""
                            onScoreDelta(30)
                            feedback = "Great link!"
                            if (chain.size >= 6) {
                                onFinish(180, true, "Built a 6-word chain!")
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("chain_submit_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Add to Chain (${chain.size}/6)")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentenceStoryGameScreen(
    game: GameDefinition,
    seed: Int,
    aiRepo: WordAiRepository,
    isSignedIn: Boolean,
    onScoreDelta: (Int) -> Unit,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit
) {
    val view = LocalView.current
    val pack = remember(seed) { WordBank.sentencePacks[seed % WordBank.sentencePacks.size] }
    if (game.number == 41) {
        val scope = rememberCoroutineScope()
        var story by remember { mutableStateOf("") }
        var evaluating by remember { mutableStateOf(false) }
        var evaluation by remember { mutableStateOf<AiWordEvaluation?>(null) }
        var errorMsg by remember { mutableStateOf<String?>(null) }

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Weave a short story using these 3 words:", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pack.storyWords.forEach { w ->
                    val used = story.contains(w, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (used) EmeraldContainer else MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            w,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            color = if (used) EmeraldTertiary else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = story,
                onValueChange = { story = it },
                label = { Text("Write 1–3 creative sentences...") },
                minLines = 4,
                maxLines = 7,
                modifier = Modifier.fillMaxWidth().testTag("story_input"),
                shape = RoundedCornerShape(16.dp)
            )
            if (!errorMsg.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    if (isSignedIn) {
                        evaluating = true
                        errorMsg = null
                        scope.launch {
                            val res = aiRepo.evaluateWordStory(pack.storyWords, story)
                            evaluating = false
                            res.onSuccess { eval ->
                                evaluation = eval
                                onScoreDelta(eval.score)
                            }.onFailure {
                                errorMsg = it.localizedMessage ?: "Couldn't score story."
                            }
                        }
                    } else {
                        val usedCount = pack.storyWords.count { story.contains(it, ignoreCase = true) }
                        onFinish(60 + usedCount * 35, usedCount >= 2, "Used $usedCount/3 story words!")
                    }
                },
                enabled = story.trim().length >= 12 && !evaluating,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("story_submit_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (evaluating) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI Grading...")
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isSignedIn) "Score Story with Gemini AI" else "Complete Story")
                }
            }

            evaluation?.let { eval ->
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldContainer)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${eval.title} • ${eval.score}/100", style = MaterialTheme.typography.titleMedium, color = OnEmeraldContainer)
                        Text(eval.feedback, style = MaterialTheme.typography.bodyMedium, color = OnEmeraldContainer)
                        Text("Bonus word: ${eval.bonusWord}", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = EmeraldTertiary)
                        Spacer(modifier = Modifier.height(8.dp))
                        FilledTonalButton(
                            onClick = { onFinish(eval.score * 2, true, "${eval.title} — ${eval.score}/100") },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text("Claim Points & Finish")
                        }
                    }
                }
            }
        }
    } else {
        val targetTokens = remember(pack) { pack.sentence.split(" ") }
        val scrambled = remember(pack, seed) { targetTokens.indices.toList().shuffled(Random(seed + 17)) }
        var chosen by remember(pack) { mutableStateOf(listOf<Int>()) }
        var msg by remember(pack) { mutableStateOf("Tap word tiles in order to build the sentence") }

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(msg, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                FlowRow(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chosen.forEachIndexed { pos, tokIdx ->
                        SuggestionChip(
                            onClick = { chosen = chosen.filterIndexed { i, _ -> i != pos } },
                            label = { Text(targetTokens[tokIdx]) }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                scrambled.forEach { tokIdx ->
                    val used = tokIdx in chosen
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !used) { chosen = chosen + tokIdx },
                        shape = RoundedCornerShape(12.dp),
                        color = if (used) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f) else MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = targetTokens[tokIdx],
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (used) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f) else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = {
                    val built = chosen.joinToString(" ") { targetTokens[it] }
                    if (built == pack.sentence) {
                        onScoreDelta(140)
                        onFinish(160, true, "Sentence crafted perfectly!")
                    } else {
                        SoundFeedback.wrong(view)
                        msg = "Almost! Try rearranging the word order."
                    }
                },
                enabled = chosen.size == targetTokens.size,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Check Sentence")
            }
        }
    }
}

private data class DuelMessage(val fromAi: Boolean, val text: String)

@Composable
fun AiWordMasterScreen(
    difficulty: Difficulty,
    aiRepo: WordAiRepository,
    isSignedIn: Boolean,
    onScoreDelta: (Int) -> Unit,
    onFinish: (rawScore: Int, won: Boolean, subtitle: String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var wordInput by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(
            listOf(
                DuelMessage(
                    fromAi = true,
                    text = if (isSignedIn) {
                        "Welcome to the AI Word Master arena! Play any sharp English word and I'll judge it, then counter with a stronger word starting with its last letter."
                    } else {
                        "Sign in with Google from your Profile to unlock live Gemini AI duels. You can still practice a 4-round offline word duel right here!"
                    }
                )
            )
        )
    }
    var historyTurns by remember { mutableStateOf(listOf<Pair<String, String>>()) }
    var loading by remember { mutableStateOf(false) }
    var roundsPlayed by remember { mutableStateOf(0) }
    var streamingText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun playTurn() {
        val word = wordInput.trim().uppercase().filter { it.isLetter() }
        if (word.length < 3 || loading) return
        wordInput = ""
        errorMsg = null
        messages = messages + DuelMessage(fromAi = false, text = word)
        roundsPlayed += 1
        onScoreDelta(word.length * 8)

        if (!isSignedIn) {
            val counterPool = WordBank.fastTypeWords.filter { it.first() == word.last() }.ifEmpty { WordBank.fastTypeWords }
            val counter = counterPool.random()
            messages = messages + DuelMessage(
                fromAi = true,
                text = "Solid ${word.length}-letter play! My counter starting with '${word.last()}' is $counter."
            )
            if (roundsPlayed >= 4) {
                onFinish(roundsPlayed * 45, true, "Completed $roundsPlayed rounds in Word Master!")
            }
            return
        }

        loading = true
        streamingText = ""
        scope.launch {
            val res = aiRepo.streamMasterDuelTurn(historyTurns, word, difficulty.label) { partial ->
                streamingText = partial
            }
            loading = false
            res.onSuccess { reply ->
                streamingText = ""
                messages = messages + DuelMessage(fromAi = true, text = reply)
                historyTurns = historyTurns + ("Player played $word" to reply)
            }.onFailure { err ->
                streamingText = ""
                errorMsg = err.localizedMessage ?: "AI Master couldn't respond right now."
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            messages.forEach { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.fromAi) Arrangement.Start else Arrangement.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (msg.fromAi) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary,
                        border = if (msg.fromAi) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                        modifier = Modifier.widthIn(max = 290.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (msg.fromAi) "AI Word Master" else "You",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.fromAi) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.fromAi) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
            if (loading) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.widthIn(max = 290.dp)
                ) {
                    Text(
                        text = streamingText.ifEmpty { "Thinking..." },
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            errorMsg?.let { err ->
                Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = wordInput,
                onValueChange = { wordInput = it.uppercase().filter { ch -> ch.isLetter() }.take(18) },
                placeholder = { Text("Enter a bold word...") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("ai_master_input"),
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { playTurn() })
            )
            FilledIconButton(
                onClick = { playTurn() },
                enabled = wordInput.length >= 3 && !loading,
                modifier = Modifier.size(52.dp).testTag("ai_master_send_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Play word")
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        if (roundsPlayed >= 1) {
            TextButton(
                onClick = { onFinish(roundsPlayed * 55, true, "Dueled AI Word Master for $roundsPlayed rounds!") },
                modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp)
            ) {
                Text("Finish Duel & Save Score")
            }
        }
    }
}
