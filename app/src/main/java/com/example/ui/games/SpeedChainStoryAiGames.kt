package com.example.ui.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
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

@OptIn(ExperimentalLayoutApi::class)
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
    var idx by remember(words) { mutableIntStateOf(0) }
    var input by remember(words) { mutableStateOf("") }
    var score by remember(words) { mutableIntStateOf(0) }
    var streak by remember(words) { mutableIntStateOf(0) }
    var burstLabel by remember(words) { mutableStateOf("") }
    var burstKey by remember(words) { mutableIntStateOf(0) }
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
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 540.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            GameProgressStrip(
                leadingLabel = "Word ${idx + 1} of ${words.size}",
                progressCurrent = idx,
                progressTotal = words.size,
                accentColor = MaterialTheme.colorScheme.primary,
                trailingBadge = if (streak >= 2) "${streak}× Streak" else "Speed Mode",
                trailingIcon = Icons.Rounded.Bolt,
                trailingColor = if (streak >= 2) MarigoldSecondary else MaterialTheme.colorScheme.primary
            )

            if (showRival) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("LIVE ARENA RACE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = CircleShape, color = EmeraldContainer, modifier = Modifier.size(26.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = EmeraldTertiary, modifier = Modifier.size(16.dp))
                                }
                            }
                            LinearProgressIndicator(
                                progress = { idx.toFloat() / words.size },
                                modifier = Modifier.weight(1f).height(9.dp).clip(RoundedCornerShape(5.dp)),
                                color = EmeraldTertiary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = CircleShape, color = CoralContainer, modifier = Modifier.size(26.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.SmartToy, contentDescription = null, tint = CoralError, modifier = Modifier.size(16.dp))
                                }
                            }
                            LinearProgressIndicator(
                                progress = { rivalProgress },
                                modifier = Modifier.weight(1f).height(9.dp).clip(RoundedCornerShape(5.dp)),
                                color = CoralError
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Character-by-character live target card
            Box(contentAlignment = Alignment.TopCenter) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.8.dp, GoldTrimSoft),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("TYPE EXACTLY", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            target.forEachIndexed { pos, ch ->
                                val typed = input.getOrNull(pos)
                                val bg by animateColorAsState(
                                    when {
                                        typed == null && pos == input.length -> MaterialTheme.colorScheme.primaryContainer
                                        typed == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                        typed == ch -> EmeraldTertiary
                                        else -> CoralError
                                    },
                                    label = "ftCharBg"
                                )
                                val fg = if (typed != null) Color.White else if (pos == input.length) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                TactileKeySurface(
                                    containerColor = bg,
                                    lipColor = when {
                                        typed == ch -> Color(0xFF047857)
                                        typed != null -> Color(0xFFBE123C)
                                        pos == input.length -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.size(if (target.length > 8) 30.dp else 36.dp)
                                ) {
                                    Text(
                                        ch.toString(),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = if (target.length > 8) 15.sp else 18.sp,
                                        color = fg
                                    )
                                }
                            }
                        }
                    }
                }
                FloatingScoreBurst(label = burstLabel, burstKey = burstKey, modifier = Modifier.padding(top = 6.dp))
            }

            Spacer(modifier = Modifier.height(18.dp))
            OutlinedTextField(
                value = input,
                onValueChange = { raw ->
                    val clean = raw.uppercase().filter { it.isLetter() }.take(target.length)
                    input = clean
                    if (clean == target) {
                        streak += 1
                        val pts = 35 + target.length * 4 + (streak - 1) * 5
                        score += pts
                        burstLabel = "+$pts"
                        burstKey += 1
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
        var stepIndex by remember(pack) { mutableIntStateOf(1) }
        var input by remember(pack) { mutableStateOf("") }
        var statusText by remember(pack) { mutableStateOf("Change 1 letter per rung to reach ${pack.goal}") }
        var bannerTone by remember(pack) { mutableStateOf(GameBannerTone.IDLE) }
        var bannerKey by remember(pack) { mutableIntStateOf(0) }
        val current = pack.steps[stepIndex - 1]
        val nextWord = pack.steps[stepIndex]

        fun submitLadderStep() {
            if (input == nextWord) {
                onScoreDelta(45)
                input = ""
                if (stepIndex + 1 >= pack.steps.size - 1) {
                    onFinish(180, true, "Climbed from ${pack.start} to ${pack.goal}!")
                } else {
                    SoundFeedback.correct(view)
                    stepIndex += 1
                    statusText = "Rung cleared! Keep climbing"
                    bannerTone = GameBannerTone.SUCCESS
                    bannerKey += 1
                }
            } else {
                SoundFeedback.wrong(view)
                statusText = "Try again — change 1 letter"
                bannerTone = GameBannerTone.ERROR
                bannerKey += 1
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 540.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                GameProgressStrip(
                    leadingLabel = "${pack.start} → ${pack.goal}",
                    progressCurrent = stepIndex - 1,
                    progressTotal = (pack.steps.size - 2).coerceAtLeast(1),
                    accentColor = EmeraldTertiary
                )
                Spacer(modifier = Modifier.height(10.dp))
                AnimatedGameStatusBanner(text = statusText, tone = bannerTone, pulseKey = bannerKey)
                Spacer(modifier = Modifier.height(14.dp))

                // Visual vertical word ladder rungs
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pack.steps.forEachIndexed { idx, w ->
                            val isRevealed = idx < stepIndex || idx == pack.steps.lastIndex
                            val isActive = idx == stepIndex
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(16.dp)
                                )
                                w.forEachIndexed { cIdx, ch ->
                                    val changed = isActive && current.getOrNull(cIdx) != nextWord.getOrNull(cIdx)
                                    val bg = when {
                                        isRevealed -> EmeraldContainer
                                        isActive && changed -> MarigoldContainer
                                        isActive -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                    TactileKeySurface(
                                        containerColor = bg,
                                        lipColor = if (isRevealed) EmeraldTertiary else if (changed) MarigoldBright else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Text(
                                            text = if (isRevealed) ch.toString() else if (changed) "?" else "•",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 16.sp,
                                            color = if (isRevealed) EmeraldTertiary else if (changed) OnMarigoldContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                val diffHint = current.indices.firstOrNull { current[it] != nextWord[it] } ?: 0
                Surface(shape = RoundedCornerShape(12.dp), color = MarigoldContainer) {
                    Text(
                        "Hint: Change letter #${diffHint + 1} of $current to '${nextWord[diffHint]}'",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnMarigoldContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.uppercase().filter { ch -> ch.isLetter() }.take(nextWord.length) },
                    label = { Text("Next rung (${nextWord.length} letters)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submitLadderStep() }),
                    modifier = Modifier.fillMaxWidth().testTag("ladder_input"),
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { submitLadderStep() },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = CircleShape
                ) {
                    Text("Step Up Ladder", fontWeight = FontWeight.Bold)
                }
            }
        }
    } else {
        var chain by remember(seed) { mutableStateOf(listOf(listOf("SPARK", "LIGHT", "CROWN", "MAGIC")[seed % 4])) }
        var input by remember { mutableStateOf("") }
        var statusText by remember { mutableStateOf("Match the last letter to link words!") }
        var bannerTone by remember { mutableStateOf(GameBannerTone.IDLE) }
        var bannerKey by remember { mutableIntStateOf(0) }
        val lastWord = chain.last()
        val requiredStart = lastWord.last()

        fun submitChainWord() {
            val w = input.trim().uppercase()
            when {
                w.length < 3 -> {
                    SoundFeedback.wrong(view)
                    statusText = "Use at least 3 letters!"
                    bannerTone = GameBannerTone.ERROR
                    bannerKey += 1
                }
                w.first() != requiredStart -> {
                    SoundFeedback.wrong(view)
                    statusText = "Must start with '$requiredStart'!"
                    bannerTone = GameBannerTone.ERROR
                    bannerKey += 1
                }
                w in chain -> {
                    SoundFeedback.wrong(view)
                    statusText = "Already used $w!"
                    bannerTone = GameBannerTone.ERROR
                    bannerKey += 1
                }
                else -> {
                    SoundFeedback.correct(view)
                    chain = chain + w
                    input = ""
                    onScoreDelta(30)
                    statusText = "Linked +30!"
                    bannerTone = GameBannerTone.SUCCESS
                    bannerKey += 1
                    if (chain.size >= 6) {
                        onFinish(180, true, "Built a 6-word chain!")
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 540.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                GameProgressStrip(
                    leadingLabel = "Word Chain Progress",
                    progressCurrent = chain.size,
                    progressTotal = 6,
                    accentColor = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    chain.forEachIndexed { cIdx, w ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                        ) {
                            val themePrimary = MaterialTheme.colorScheme.primary
                            Text(
                                text = buildAnnotatedString {
                                    if (cIdx > 0 && w.isNotEmpty()) {
                                        withStyle(SpanStyle(color = EmeraldTertiary, fontWeight = FontWeight.Black)) { append(w.first()) }
                                        append(w.substring(1, (w.length - 1).coerceAtLeast(1)))
                                    } else {
                                        append(w.dropLast(1))
                                    }
                                    if (w.length > 1) {
                                        withStyle(SpanStyle(color = themePrimary, fontWeight = FontWeight.Black)) { append(w.last()) }
                                    }
                                },
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("START NEXT WORD WITH", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        Text(requiredStart.toString(), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Black, fontSize = 48.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                AnimatedGameStatusBanner(text = statusText, tone = bannerTone, pulseKey = bannerKey)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.uppercase().filter { ch -> ch.isLetter() } },
                    label = { Text("Word starting with '$requiredStart'") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submitChainWord() }),
                    modifier = Modifier.fillMaxWidth().testTag("chain_input"),
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { submitChainWord() },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("chain_submit_button"),
                    shape = CircleShape
                ) {
                    Text("Add to Chain (${chain.size}/6)", fontWeight = FontWeight.Bold)
                }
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
        val usedCount = pack.storyWords.count { story.contains(it, ignoreCase = true) }

        Column(
            modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                GameProgressStrip(
                    leadingLabel = "Required Story Words",
                    progressCurrent = usedCount,
                    progressTotal = pack.storyWords.size,
                    accentColor = EmeraldTertiary
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    pack.storyWords.forEach { w ->
                        val used = story.contains(w, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (used) EmeraldContainer else MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.2.dp, if (used) EmeraldTertiary else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (used) Icon(Icons.Rounded.Check, contentDescription = null, tint = EmeraldTertiary, modifier = Modifier.size(14.dp))
                                Text(
                                    w,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = if (used) EmeraldTertiary else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = story,
                    onValueChange = { story = it },
                    label = { Text("Weave 1–3 creative sentences...") },
                    minLines = 4,
                    maxLines = 7,
                    supportingText = { Text("${story.trim().length} characters") },
                    modifier = Modifier.fillMaxWidth().testTag("story_input"),
                    shape = RoundedCornerShape(18.dp)
                )
                if (!errorMsg.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (isSignedIn) {
                            evaluating = true; errorMsg = null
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
                            onFinish(60 + usedCount * 35, usedCount >= 2, "Used $usedCount/3 story words!")
                        }
                    },
                    enabled = story.trim().length >= 12 && !evaluating,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("story_submit_button"),
                    shape = CircleShape
                ) {
                    if (evaluating) {
                        CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Grading...")
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isSignedIn) "Score Story with Gemini AI" else "Complete Story", fontWeight = FontWeight.Bold)
                    }
                }

                evaluation?.let { eval ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = EmeraldContainer),
                        border = BorderStroke(1.2.dp, EmeraldTertiary.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${eval.title} • ${eval.score}/100", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OnEmeraldContainer)
                            Text(eval.feedback, style = MaterialTheme.typography.bodyMedium, color = OnEmeraldContainer)
                            Text("Bonus word: ${eval.bonusWord}", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = EmeraldTertiary)
                            Spacer(modifier = Modifier.height(8.dp))
                            FilledTonalButton(
                                onClick = { onFinish(eval.score * 2, true, "${eval.title} — ${eval.score}/100") },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                shape = CircleShape
                            ) {
                                Text("Claim Points & Finish", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    } else {
        val targetTokens = remember(pack) { pack.sentence.split(" ") }
        val scrambled = remember(pack, seed) { targetTokens.indices.toList().shuffled(Random(seed + 17)) }
        var chosen by remember(pack) { mutableStateOf(listOf<Int>()) }
        var statusText by remember(pack) { mutableStateOf("Tap word tiles in order") }
        var bannerTone by remember(pack) { mutableStateOf(GameBannerTone.IDLE) }
        var bannerKey by remember(pack) { mutableIntStateOf(0) }

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                GameProgressStrip(
                    leadingLabel = "Sentence Progress",
                    progressCurrent = chosen.size,
                    progressTotal = targetTokens.size,
                    accentColor = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                AnimatedGameStatusBanner(text = statusText, tone = bannerTone, pulseKey = bannerKey)
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 112.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, GoldTrimSoft)
                ) {
                    FlowRow(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chosen.forEachIndexed { pos, tokIdx ->
                            TactileKeySurface(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                lipColor = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(10.dp),
                                onClick = {
                                    SoundFeedback.tap(view)
                                    chosen = chosen.filterIndexed { i, _ -> i != pos }
                                },
                                modifier = Modifier.heightIn(min = 40.dp)
                            ) {
                                Text(
                                    targetTokens[tokIdx],
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    scrambled.forEach { tokIdx ->
                        val used = tokIdx in chosen
                        TactileKeySurface(
                            containerColor = if (used) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                            lipColor = if (used) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = if (!used) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                            enabled = !used,
                            onClick = { SoundFeedback.tap(view); chosen = chosen + tokIdx },
                            modifier = Modifier.heightIn(min = 46.dp)
                        ) {
                            Text(
                                text = targetTokens[tokIdx],
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (used) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val nextIdx = chosen.size
                            if (nextIdx < targetTokens.size) {
                                val nextWord = targetTokens[nextIdx]
                                val matchTok = targetTokens.indices.firstOrNull { it !in chosen && targetTokens[it] == nextWord }
                                if (matchTok != null) {
                                    chosen = chosen + matchTok
                                    SoundFeedback.tap(view)
                                }
                            }
                        },
                        modifier = Modifier.weight(0.8f).heightIn(min = 50.dp),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Hint", maxLines = 1, fontSize = 13.sp)
                    }
                    if (chosen.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { chosen = emptyList(); statusText = "Tap word tiles in order"; bannerTone = GameBannerTone.IDLE },
                            modifier = Modifier.weight(0.8f).heightIn(min = 50.dp),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Text("Clear", maxLines = 1, fontSize = 13.sp)
                        }
                    }
                    Button(
                        onClick = {
                            val built = chosen.joinToString(" ") { targetTokens[it] }
                            if (built == pack.sentence) {
                                SoundFeedback.correct(view)
                                onScoreDelta(140)
                                onFinish(160, true, "Sentence crafted perfectly!")
                            } else {
                                SoundFeedback.wrong(view)
                                statusText = "Almost! Check the word order"
                                bannerTone = GameBannerTone.ERROR
                                bannerKey += 1
                            }
                        },
                        enabled = chosen.size == targetTokens.size,
                        modifier = Modifier.weight(1.3f).heightIn(min = 50.dp),
                        shape = CircleShape
                    ) {
                        Text("Check", maxLines = 1, fontWeight = FontWeight.Bold)
                    }
                }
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
    var roundsPlayed by remember { mutableIntStateOf(0) }
    var streamingText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val inf = rememberInfiniteTransition(label = "aiThink")
    val dotAlpha by inf.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(550, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dotAlpha"
    )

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
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Arena Duel Status Strip
        Surface(
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, GoldTrimSoft)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(shape = CircleShape, color = AccentVioletContainer, modifier = Modifier.size(32.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AccentViolet, modifier = Modifier.size(18.dp))
                        }
                    }
                    Column {
                        Text("AI Word Master", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
                        Text(if (isSignedIn) "Live Gemini Arena" else "Practice Arena", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        "Round $roundsPlayed",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            messages.forEach { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.fromAi) Arrangement.Start else Arrangement.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (msg.fromAi) 4.dp else 18.dp,
                            bottomEnd = if (msg.fromAi) 18.dp else 4.dp
                        ),
                        color = if (msg.fromAi) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary,
                        border = if (msg.fromAi) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                        shadowElevation = 2.dp,
                        modifier = Modifier.widthIn(max = 290.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (msg.fromAi) "AI Word Master" else "You",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (msg.fromAi) AccentViolet else Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (msg.fromAi) FontWeight.Normal else FontWeight.Bold,
                                fontFamily = if (msg.fromAi) MaterialTheme.typography.bodyMedium.fontFamily else JetBrainsMonoFontFamily,
                                color = if (msg.fromAi) MaterialTheme.colorScheme.onSurface else Color.White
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
                        modifier = Modifier.padding(14.dp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = dotAlpha)
                    )
                }
            }
            errorMsg?.let { err ->
                Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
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
                Text("Finish Duel & Save Score", fontWeight = FontWeight.Bold)
            }
        }
    }
}
