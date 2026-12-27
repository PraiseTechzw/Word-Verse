package com.example.ui.games

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.AiRiddleChallenge
import com.example.firebase.WordAiRepository
import com.example.games.AntiRepeatDeck
import com.example.games.Difficulty
import com.example.games.GameDefinition
import com.example.games.WordBank
import com.example.ui.theme.*
import com.example.util.SoundFeedback
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.random.Random

private val PairLinePalette = listOf(
    Color(0xFF059669),
    Color(0xFF2563EB),
    Color(0xFFD97706),
    Color(0xFF7C3AED),
    Color(0xFFDB2777)
)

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
        else AntiRepeatDeck.pickBatch(
            pool = WordBank.quizForKind(game.quizKind),
            startIndex = seed * 5,
            count = 5,
            deckSalt = 911 + game.number * 19
        ).map { item -> item.copy(options = item.options.distinct().shuffled(Random(seed + item.answer.hashCode()))) }
    }
    val fourPicItems = remember(game, seed) {
        if (isFourPics) AntiRepeatDeck.pickBatch(
            pool = WordBank.fourPicsPool,
            startIndex = seed * 4,
            count = 4,
            deckSalt = 1237 + game.number * 23
        ) else emptyList()
    }

    var currentIndex by remember(seed, game.number) { mutableIntStateOf(0) }
    var correctCount by remember(seed, game.number) { mutableIntStateOf(0) }
    var streak by remember(seed, game.number) { mutableIntStateOf(0) }
    var totalScore by remember(seed, game.number) { mutableIntStateOf(0) }
    var pickedOption by remember(currentIndex) { mutableStateOf<String?>(null) }
    var aiRiddle by remember { mutableStateOf<AiRiddleChallenge?>(null) }
    var loadingAi by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    var burstLabel by remember { mutableStateOf("") }
    var burstKey by remember { mutableIntStateOf(0) }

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
            SoundFeedback.correct(view, combo = streak)
            streak += 1
            correctCount += 1
            val pts = 45 + (streak - 1).coerceAtLeast(0) * 10
            totalScore += pts
            burstLabel = "+$pts"
            burstKey += 1
            onScoreDelta(pts)
        } else {
            SoundFeedback.wrong(view)
            streak = 0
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
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameProgressStrip(
                leadingLabel = if (aiRiddle != null) "Bonus Case" else "Question ${currentIndex + 1} of $totalRounds",
                progressCurrent = currentIndex + 1,
                progressTotal = totalRounds,
                accentColor = game.category.accent,
                trailingBadge = if (streak >= 2) "$streak Streak" else "$correctCount/$totalRounds Correct",
                trailingIcon = if (streak >= 2) Icons.Rounded.LocalFireDepartment else null,
                trailingColor = if (streak >= 2) CoralError else game.category.accent
            )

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

            Spacer(modifier = Modifier.height(14.dp))

            val roundKey = Pair(currentIndex, aiRiddle != null)
            AnimatedContent(
                targetState = roundKey,
                transitionSpec = {
                    (slideInHorizontally(tween(280)) { it / 4 } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(200)) { -it / 4 } + fadeOut(tween(160)))
                },
                label = "quizSlide"
            ) { _ ->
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
                    else -> return@AnimatedContent
                }

                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.TopCenter) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.5.dp, game.category.accent.copy(alpha = 0.25f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = game.category.container
                                ) {
                                    Text(
                                        text = subtitleText.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = game.category.accent,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                if (activeFourPic != null && aiRiddle == null) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().widthIn(max = 264.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        for (row in 0..1) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                for (col in 0..1) {
                                                    val (icon, label) = activeFourPic.icons[row * 2 + col]
                                                    Surface(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .aspectRatio(1.05f),
                                                        shape = RoundedCornerShape(18.dp),
                                                        color = game.category.container,
                                                        border = BorderStroke(1.5.dp, Color.White),
                                                        shadowElevation = 2.dp
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(6.dp),
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalArrangement = Arrangement.Center
                                                        ) {
                                                            Icon(icon, contentDescription = label, modifier = Modifier.size(34.dp), tint = game.category.accent)
                                                            Spacer(modifier = Modifier.height(4.dp))
                                                            Text(
                                                                text = label,
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                textAlign = TextAlign.Center
                                                            )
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
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        FloatingScoreBurst(
                            label = burstLabel,
                            burstKey = burstKey,
                            leadingIcon = if (streak >= 2) Icons.Rounded.LocalFireDepartment else null,
                            color = if (streak >= 2) CoralError else EmeraldTertiary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    val shuffledOpts = remember(promptText, answer) { options.shuffled(Random(seed + currentIndex)) }
                    val optionLetters = listOf("A", "B", "C", "D")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        shuffledOpts.forEachIndexed { optIdx, option ->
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
                            val lipColor = when {
                                pickedOption == null -> MaterialTheme.colorScheme.outlineVariant
                                isCorrect -> EmeraldTertiary
                                isSelected -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            }
                            val badgeBg = when {
                                pickedOption == null -> game.category.container
                                isCorrect -> EmeraldTertiary
                                isSelected -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            val badgeTextCol = if (pickedOption != null && (isCorrect || isSelected)) Color.White else game.category.accent

                            TactileKeySurface(
                                containerColor = bgColor,
                                lipColor = lipColor,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.2.dp, lipColor.copy(alpha = 0.55f)),
                                enabled = pickedOption == null,
                                onClick = { advance(answer, option) },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(30.dp),
                                        shape = CircleShape,
                                        color = badgeBg
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = optionLetters.getOrElse(optIdx) { "${optIdx + 1}" },
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = badgeTextCol
                                            )
                                        }
                                    }
                                    Text(
                                        text = option,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (pickedOption != null && isCorrect) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = EmeraldTertiary)
                                    } else if (pickedOption != null && isSelected) {
                                        Icon(Icons.Rounded.Cancel, contentDescription = "Incorrect", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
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
                    shape = CircleShape
                ) {
                    Text(
                        if (aiRiddle != null) "Back to Quiz"
                        else if (currentIndex + 1 >= totalRounds) "See Results"
                        else "Next Question",
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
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
    var selectedRight by remember(pairs) { mutableStateOf<String?>(null) }
    var matchedOrder by remember(pairs) { mutableStateOf(listOf<String>()) }
    val matchedLeft = remember(matchedOrder) { matchedOrder.toSet() }
    var mistakes by remember(pairs) { mutableIntStateOf(0) }
    var statusText by remember(pairs) { mutableStateOf("Drag connector dots or tap pairs") }
    var bannerTone by remember(pairs) { mutableStateOf(GameBannerTone.IDLE) }
    var bannerKey by remember(pairs) { mutableIntStateOf(0) }
    var burstLabel by remember(pairs) { mutableStateOf("") }
    var burstKey by remember(pairs) { mutableIntStateOf(0) }

    var dragFromLeft by remember(pairs) { mutableStateOf<String?>(null) }
    var dragFromRight by remember(pairs) { mutableStateOf<String?>(null) }
    var dragPointerRoot by remember(pairs) { mutableStateOf<Offset?>(null) }
    var boardOriginRoot by remember { mutableStateOf(Offset.Zero) }
    val leftBoundsRoot = remember(pairs) { mutableStateMapOf<String, Rect>() }
    val rightBoundsRoot = remember(pairs) { mutableStateMapOf<String, Rect>() }
    val density = LocalDensity.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val dragSlopPx = with(density) { 12.dp.toPx() }
    val hitPadPx = with(density) { 12.dp.toPx() }

    fun attemptMatch(left: String, right: String) {
        if (left in matchedLeft) return
        val owner = pairs.firstOrNull { it.right == right } ?: return
        if (owner.left == left) {
            SoundFeedback.correct(view)
            matchedOrder = matchedOrder + left
            statusText = "Matched $left!"
            bannerTone = GameBannerTone.SUCCESS
            bannerKey += 1
            burstLabel = "+35"
            burstKey += 1
            onScoreDelta(35)
            if (matchedOrder.size == pairs.size) {
                val bonus = (pairs.size * 35 - mistakes * 10).coerceAtLeast(50)
                onFinish(bonus, true, "Cleared all pairs with $mistakes mistakes!")
            }
        } else {
            SoundFeedback.wrong(view)
            mistakes += 1
            statusText = "Not a match — try again!"
            bannerTone = GameBannerTone.ERROR
            bannerKey += 1
        }
        selectedLeft = null
        selectedRight = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            GameProgressStrip(
                leadingLabel = "Pairs Matched",
                progressCurrent = matchedOrder.size,
                progressTotal = pairs.size,
                accentColor = EmeraldTertiary,
                trailingBadge = "Mistakes: $mistakes"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(contentAlignment = Alignment.Center) {
                AnimatedGameStatusBanner(text = statusText, tone = bannerTone, pulseKey = bannerKey)
                FloatingScoreBurst(label = burstLabel, burstKey = burstKey)
            }
            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        boardOriginRoot = coords.positionInRoot()
                    }
                    .pointerInput(pairs, matchedLeft, hitPadPx, dragSlopPx) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val startRoot = down.position + boardOriginRoot
                            val hitL = leftBoundsRoot.entries.firstOrNull {
                                it.key !in matchedLeft && it.value.inflate(hitPadPx).contains(startRoot)
                            }?.key
                            val hitR = rightBoundsRoot.entries.firstOrNull {
                                val owner = pairs.firstOrNull { p -> p.right == it.key }
                                owner != null && owner.left !in matchedLeft && it.value.inflate(hitPadPx).contains(startRoot)
                            }?.key
                            if (hitL == null && hitR == null) return@awaitEachGesture

                            down.consume()
                            val startLocal = down.position
                            var dragStarted = false
                            var lastRoot = startRoot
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
                                lastRoot = pos + boardOriginRoot
                                if (!dragStarted && hypot(pos.x - startLocal.x, pos.y - startLocal.y) >= dragSlopPx) {
                                    dragStarted = true
                                    dragFromLeft = hitL
                                    dragFromRight = hitR
                                    if (hitL != null) {
                                        selectedLeft = hitL; selectedRight = null
                                    } else {
                                        selectedRight = hitR; selectedLeft = null
                                    }
                                    SoundFeedback.tap(view)
                                }
                                if (dragStarted) {
                                    dragPointerRoot = lastRoot
                                }
                            }

                            if (dragStarted) {
                                if (hitL != null) {
                                    val targetR = rightBoundsRoot.entries.firstOrNull {
                                        val owner = pairs.firstOrNull { p -> p.right == it.key }
                                        owner != null && owner.left !in matchedLeft && it.value.inflate(hitPadPx).contains(lastRoot)
                                    }?.key
                                    if (targetR != null) attemptMatch(hitL, targetR)
                                } else if (hitR != null) {
                                    val targetL = leftBoundsRoot.entries.firstOrNull {
                                        it.key !in matchedLeft && it.value.inflate(hitPadPx).contains(lastRoot)
                                    }?.key
                                    if (targetL != null) attemptMatch(targetL, hitR)
                                }
                                dragFromLeft = null; dragFromRight = null; dragPointerRoot = null
                            } else {
                                // Clean tap-to-pair fallback
                                SoundFeedback.tap(view)
                                if (hitL != null) {
                                    val sr = selectedRight
                                    if (sr != null) attemptMatch(hitL, sr)
                                    else selectedLeft = if (selectedLeft == hitL) null else hitL
                                } else if (hitR != null) {
                                    val sl = selectedLeft
                                    if (sl != null) attemptMatch(sl, hitR)
                                    else selectedRight = if (selectedRight == hitR) null else hitR
                                }
                            }
                        }
                    }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(32.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        pairs.forEach { pair ->
                            val matchIdx = matchedOrder.indexOf(pair.left)
                            val done = matchIdx >= 0
                            val pairColor = if (done) PairLinePalette[matchIdx % PairLinePalette.size] else primaryColor
                            val selected = selectedLeft == pair.left
                            TactileKeySurface(
                                containerColor = when {
                                    done -> pairColor.copy(alpha = 0.14f)
                                    selected -> primaryColor
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                lipColor = when {
                                    done -> pairColor
                                    selected -> androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.primary, Color.Black, 0.22f)
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, if (done || selected) pairColor else MaterialTheme.colorScheme.outlineVariant),
                                enabled = !done,
                                onClick = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 58.dp)
                                    .onGloballyPositioned { leftBoundsRoot[pair.left] = it.boundsInRoot() }
                            ) {
                                Text(
                                    text = pair.left,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (selected) Color.White else if (done) pairColor else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rightSide.forEach { rightText ->
                            val owner = pairs.first { it.right == rightText }
                            val matchIdx = matchedOrder.indexOf(owner.left)
                            val done = matchIdx >= 0
                            val pairColor = if (done) PairLinePalette[matchIdx % PairLinePalette.size] else primaryColor
                            val selected = selectedRight == rightText
                            TactileKeySurface(
                                containerColor = when {
                                    done -> pairColor.copy(alpha = 0.14f)
                                    selected -> primaryColor
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                lipColor = when {
                                    done -> pairColor
                                    selected -> androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.primary, Color.Black, 0.22f)
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, if (done || selected) pairColor else MaterialTheme.colorScheme.outlineVariant),
                                enabled = !done,
                                onClick = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 58.dp)
                                    .onGloballyPositioned { rightBoundsRoot[rightText] = it.boundsInRoot() }
                            ) {
                                Text(
                                    text = rightText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    lineHeight = 15.sp,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    color = if (selected) Color.White else if (done) pairColor else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Multi-color anchor dots & glowing curved Bezier connector lines
                Canvas(modifier = Modifier.matchParentSize()) {
                    fun drawCurve(start: Offset, end: Offset, color: Color, widthPx: Float) {
                        val midX = (start.x + end.x) / 2f
                        val path = Path().apply {
                            moveTo(start.x, start.y)
                            cubicTo(midX, start.y, midX, end.y, end.x, end.y)
                        }
                        drawPath(path, color = color.copy(alpha = 0.25f), style = Stroke(width = widthPx * 2f, cap = StrokeCap.Round))
                        drawPath(path, color = color, style = Stroke(width = widthPx, cap = StrokeCap.Round))
                        drawCircle(color = color, radius = 5.5.dp.toPx(), center = start)
                        drawCircle(color = color, radius = 5.5.dp.toPx(), center = end)
                    }

                    // Show subtle idle anchor dots so players intuitively see drag-connecting
                    leftBoundsRoot.forEach { (key, rect) ->
                        if (key !in matchedLeft) {
                            val pt = Offset(rect.right - boardOriginRoot.x, rect.center.y - boardOriginRoot.y)
                            drawCircle(color = primaryColor.copy(alpha = 0.35f), radius = 4.dp.toPx(), center = pt)
                        }
                    }
                    rightBoundsRoot.forEach { (key, rect) ->
                        val owner = pairs.firstOrNull { it.right == key }
                        if (owner != null && owner.left !in matchedLeft) {
                            val pt = Offset(rect.left - boardOriginRoot.x, rect.center.y - boardOriginRoot.y)
                            drawCircle(color = primaryColor.copy(alpha = 0.35f), radius = 4.dp.toPx(), center = pt)
                        }
                    }

                    matchedOrder.forEachIndexed { idx, leftKey ->
                        val pair = pairs.firstOrNull { it.left == leftKey } ?: return@forEachIndexed
                        val lb = leftBoundsRoot[leftKey] ?: return@forEachIndexed
                        val rb = rightBoundsRoot[pair.right] ?: return@forEachIndexed
                        val start = Offset(lb.right - boardOriginRoot.x, lb.center.y - boardOriginRoot.y)
                        val end = Offset(rb.left - boardOriginRoot.x, rb.center.y - boardOriginRoot.y)
                        drawCurve(start, end, PairLinePalette[idx % PairLinePalette.size], 3.5.dp.toPx())
                    }

                    val ptr = dragPointerRoot
                    val fromL = dragFromLeft
                    val fromR = dragFromRight
                    if (ptr != null && fromL != null) {
                        leftBoundsRoot[fromL]?.let { lb ->
                            drawCurve(Offset(lb.right - boardOriginRoot.x, lb.center.y - boardOriginRoot.y), ptr - boardOriginRoot, primaryColor, 4.dp.toPx())
                        }
                    } else if (ptr != null && fromR != null) {
                        rightBoundsRoot[fromR]?.let { rb ->
                            drawCurve(Offset(rb.left - boardOriginRoot.x, rb.center.y - boardOriginRoot.y), ptr - boardOriginRoot, primaryColor, 4.dp.toPx())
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
    var lives by remember(groups) { mutableIntStateOf(4) }
    var shuffleSeed by remember(groups) { mutableIntStateOf(0) }
    var status by remember(groups) { mutableStateOf("Create 4 groups of 4 related words") }
    var bannerTone by remember(groups) { mutableStateOf(GameBannerTone.IDLE) }
    var bannerKey by remember(groups) { mutableIntStateOf(0) }
    var burstLabel by remember(groups) { mutableStateOf("") }
    var burstKey by remember(groups) { mutableIntStateOf(0) }

    val remainingWords = remember(groups, solvedGroups, shuffleSeed) {
        groups.filter { it.colorIndex !in solvedGroups }.flatMap { it.words }.shuffled(Random(seed + 11 + shuffleSeed))
    }

    val groupColors = listOf(MarigoldContainer, EmeraldContainer, MaterialTheme.colorScheme.primaryContainer, AccentVioletContainer)
    val groupTextColors = listOf(OnMarigoldContainer, OnEmeraldContainer, MaterialTheme.colorScheme.onPrimaryContainer, AccentViolet)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Mistakes remaining",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LivesDotRow(livesLeft = lives, maxLives = 4, activeColor = CoralError, dotSize = 12.dp)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(contentAlignment = Alignment.Center) {
                AnimatedGameStatusBanner(text = status, tone = bannerTone, pulseKey = bannerKey)
                FloatingScoreBurst(label = burstLabel, burstKey = burstKey)
            }
            Spacer(modifier = Modifier.height(14.dp))

            solvedGroups.forEach { gIdx ->
                val g = groups.first { it.colorIndex == gIdx }
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = groupColors[gIdx % groupColors.size],
                    border = BorderStroke(1.2.dp, groupTextColors[gIdx % groupTextColors.size].copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            g.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = groupTextColors[gIdx % groupTextColors.size]
                        )
                        Text(
                            g.words.joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            val rows = remainingWords.chunked(4)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                rows.forEach { rowWords ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        rowWords.forEach { word ->
                            val isSel = word in selected
                            val tileScale by animateFloatAsState(
                                targetValue = if (isSel) 0.96f else 1f,
                                animationSpec = spring(dampingRatio = 0.55f, stiffness = 480f),
                                label = "connScale"
                            )
                            TactileKeySurface(
                                containerColor = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                lipColor = if (isSel) androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.primary, Color.Black, 0.22f) else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                onClick = {
                                    SoundFeedback.tap(view)
                                    selected = if (isSel) selected - word
                                    else if (selected.size < 4) selected + word
                                    else selected
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 58.dp).scale(tileScale)
                            ) {
                                Text(
                                    text = word,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 6.dp)
                                )
                            }
                        }
                        repeat(4 - rowWords.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { SoundFeedback.tap(view); shuffleSeed += 1 },
                    modifier = Modifier.weight(0.9f).heightIn(min = 50.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Mix", maxLines = 1, fontSize = 13.sp)
                }
                if (selected.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { selected = emptySet() },
                        modifier = Modifier.weight(0.9f).heightIn(min = 50.dp),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("Clear", maxLines = 1, fontSize = 13.sp)
                    }
                }
                Button(
                    onClick = {
                        val unsolved = groups.filter { it.colorIndex !in solvedGroups }
                        val match = unsolved.firstOrNull { it.words.toSet() == selected }
                        val oneAway = unsolved.any { it.words.count { w -> w in selected } == 3 }
                        if (match != null) {
                            SoundFeedback.correct(view)
                            solvedGroups = solvedGroups + match.colorIndex
                            selected = emptySet()
                            onScoreDelta(55)
                            status = "Found: ${match.title}!"
                            bannerTone = GameBannerTone.SUCCESS
                            bannerKey += 1
                            burstLabel = "+55"
                            burstKey += 1
                            if (solvedGroups.size == groups.size) {
                                onFinish(240 + lives * 20, true, "Grouped all 4 hidden categories!")
                            }
                        } else {
                            SoundFeedback.wrong(view)
                            lives -= 1
                            selected = emptySet()
                            status = when {
                                lives <= 0 -> "Out of tries!"
                                oneAway -> "So close — one away!"
                                else -> "Not quite a matching group"
                            }
                            bannerTone = if (oneAway && lives > 0) GameBannerTone.WARNING else GameBannerTone.ERROR
                            bannerKey += 1
                            if (lives <= 0) {
                                onFinish(solvedGroups.size * 50, false, "You found ${solvedGroups.size}/4 groups.")
                            }
                        }
                    },
                    enabled = selected.size == 4,
                    modifier = Modifier.weight(1.3f).heightIn(min = 50.dp).testTag("connections_submit_button"),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text("Submit (${selected.size}/4)", maxLines = 1, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}
