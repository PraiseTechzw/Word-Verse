package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import com.example.data.GameFinishSummary
import com.example.data.PlayerInventoryState
import com.example.data.SpendFeedback
import com.example.firebase.WordAiRepository
import com.example.games.CoinShopCatalog
import com.example.games.Difficulty
import com.example.games.GameCatalog
import com.example.games.GameDefinition
import com.example.games.GameMechanic
import com.example.ui.components.LocalAnimationsEnabled
import com.example.ui.components.LocalHelpfulHintsEnabled
import com.example.ui.components.StageTransitionOverlay
import com.example.ui.games.*
import com.example.ui.theme.AccentViolet
import com.example.util.SoundFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class FinishedResult(
    val won: Boolean,
    val title: String,
    val subtitle: String,
    val stageNumber: Int,
    val starsEarned: Int,
    val earnedScore: Int,
    val earnedCoins: Int,
    val earnedXp: Int,
    val doubleRewardsApplied: Boolean = false,
    val leveledUpFromTo: Pair<Int, Int>? = null,
    val newlyUnlockedStickers: List<String> = emptyList(),
    val newlyUnlockedBadges: List<String> = emptyList()
)

private data class StageTransitionBanner(
    val eyebrow: String,
    val headline: String,
    val subtitle: String,
    val accent: Color
)

@Composable
fun ActiveGameHostScreen(
    game: GameDefinition,
    difficulty: Difficulty,
    initialStage: Int = 1,
    inventory: PlayerInventoryState = PlayerInventoryState(),
    confirmExitGame: Boolean = true,
    aiRepo: WordAiRepository,
    isSignedIn: Boolean,
    onChangeDifficulty: (Difficulty) -> Unit = {},
    onSpendForHint: suspend () -> SpendFeedback = { SpendFeedback.UsedToken(0) },
    onSpendForTimeBoost: suspend () -> SpendFeedback = { SpendFeedback.UsedToken(0) },
    onRecordResult: suspend (GameDefinition, Difficulty, Int, Boolean, Int, Int, Int) -> GameFinishSummary,
    onBack: () -> Unit,
    onOpenNextGame: (GameDefinition) -> Unit
) {
    var showExitConfirm by remember { mutableStateOf(false) }

    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val animationsOn = LocalAnimationsEnabled.current
    val helpfulHintsOn = LocalHelpfulHintsEnabled.current

    var activeDifficulty by remember(game.number, difficulty) { mutableStateOf(difficulty) }
    var currentStage by remember(game.number, initialStage) {
        mutableStateOf(initialStage.coerceIn(1, GameCatalog.STAGES_PER_GAME))
    }
    var retryOffset by remember(game.number, currentStage, activeDifficulty) { mutableStateOf(0) }
    val sessionSeed = remember(game.number, currentStage, activeDifficulty, retryOffset) {
        (game.number * 37 + currentStage * 13 + activeDifficulty.ordinal * 29 + retryOffset * 7).coerceAtLeast(1)
    }
    var liveScore by remember(sessionSeed, game.number, currentStage, activeDifficulty) { mutableStateOf(0) }
    var elapsedSeconds by remember(sessionSeed, game.number, currentStage, activeDifficulty) { mutableStateOf(0) }
    var result by remember(sessionSeed, game.number, currentStage, activeDifficulty) { mutableStateOf<FinishedResult?>(null) }

    val requestBack: () -> Unit = {
        if (confirmExitGame && result == null && liveScore > 0) {
            showExitConfirm = true
        } else {
            onBack()
        }
    }
    BackHandler { requestBack() }

    var transitionBanner by remember { mutableStateOf<StageTransitionBanner?>(null) }
    var transitionTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(transitionTick) {
        if (transitionTick > 0) {
            delay(if (animationsOn) 950L else 10L)
            transitionBanner = null
        }
    }

    fun triggerTransition(eyebrow: String, headline: String, subtitle: String, accent: Color) {
        if (!animationsOn) return
        transitionBanner = StageTransitionBanner(eyebrow, headline, subtitle, accent)
        transitionTick += 1
    }

    val nextDifficulty = remember(activeDifficulty) {
        when (activeDifficulty) {
            Difficulty.BEGINNER -> Difficulty.INTERMEDIATE
            Difficulty.INTERMEDIATE -> Difficulty.EXPERT
            Difficulty.EXPERT -> null
        }
    }

    val baseTimer = if (game.isTimed) game.timerOverrideSeconds ?: activeDifficulty.timeSeconds else null
    val initialTimer = baseTimer?.let { (it - ((currentStage - 1) * 2)).coerceAtLeast(25) }
    var timeLeft by remember(sessionSeed, game.number, currentStage, activeDifficulty) { mutableStateOf(initialTimer) }

    var hintContext by remember(sessionSeed, game.number, currentStage, activeDifficulty) { mutableStateOf("") }
    var aiHintText by remember(sessionSeed, game.number, currentStage, activeDifficulty) { mutableStateOf<String?>(null) }
    var aiHintIsError by remember(sessionSeed, game.number, currentStage, activeDifficulty) { mutableStateOf(false) }
    var aiHintLoading by remember(sessionSeed, game.number, currentStage, activeDifficulty) { mutableStateOf(false) }

    LaunchedEffect(sessionSeed, game.number, currentStage, activeDifficulty, result, transitionBanner) {
        if (result != null || transitionBanner != null) return@LaunchedEffect
        while (true) {
            delay(1000L)
            elapsedSeconds += 1
            timeLeft?.let { t ->
                if (t > 0) timeLeft = t - 1
            }
        }
    }

    fun mechanicFallbackHint(): String = when (game.mechanic) {
        GameMechanic.WORDLE -> "Try common vowels (A, E, I, O) and frequent consonants (R, S, T, L, N) first."
        GameMechanic.SCRAMBLE -> "Group common endings like -ING, -ED, -ER, or prefixes like RE-, UN-."
        GameMechanic.WORD_SEARCH -> "Scan row-by-row for the first letter of the longest word in your list."
        GameMechanic.WORD_HUNT_WHEEL -> "Build short 3-letter words first to spark ideas for longer combos."
        GameMechanic.QUIZ_CHOICE -> "Eliminate the two most unlikely options before locking your final answer."
        GameMechanic.MATCH_PAIRS -> "Connect the pair you are 100% sure about first to narrow down the rest."
        GameMechanic.WORD_CONNECTIONS -> "Look for 4 words that share a tight theme like colors, actions, or objects."
        GameMechanic.HANGMAN_MISSING -> "Guess vowels (E, A, O, I, U) early — they reveal the word shape fast."
        GameMechanic.CROSSWORD -> "Solve the easiest clue first so crossing letters unlock the tougher rows."
        GameMechanic.CIPHER_DECODE -> "Spot single-letter or double-letter patterns using the Caesar shift strip."
        GameMechanic.FAST_TYPE -> "Focus on smooth rhythm and accuracy — streaks multiply your speed score."
        GameMechanic.WORD_CHAIN_LADDER -> "Change just one letter at a time — try swapping vowels in the middle slot."
        GameMechanic.SENTENCE_STORY -> "Drop required words near the start of each short sentence to clear checks fast."
        GameMechanic.AI_MASTER -> "Think creatively and keep your reply crisp to score maximum points."
    }

    fun computeStars(rawScore: Int, won: Boolean): Int {
        if (!won) return 0
        return when {
            rawScore >= 210 || (timeLeft != null && timeLeft!! >= 20) -> 3
            rawScore >= 140 -> 2
            else -> 1
        }
    }

    fun finishGame(rawScore: Int, won: Boolean, subtitle: String) {
        if (result != null) return
        val stars = computeStars(rawScore, won)
        if (won) SoundFeedback.victory(view) else SoundFeedback.wrong(view)
        scope.launch {
            val summary = onRecordResult(
                game,
                activeDifficulty,
                rawScore,
                won,
                elapsedSeconds.coerceAtLeast(1),
                currentStage,
                stars
            )
            summary.fairPlayNote?.let { note ->
                aiHintIsError = false
                aiHintText = note
            }
            result = FinishedResult(
                won = won,
                title = if (won) "Stage Clear!" else "Good Try!",
                subtitle = subtitle,
                stageNumber = currentStage,
                starsEarned = stars,
                earnedScore = summary.earnedScore,
                earnedCoins = summary.earnedCoins,
                earnedXp = summary.earnedXp,
                doubleRewardsApplied = summary.doubleRewardsApplied,
                leveledUpFromTo = if (summary.leveledUp) summary.previousLevel to summary.newLevel else null,
                newlyUnlockedStickers = summary.newlyUnlockedStickers,
                newlyUnlockedBadges = summary.newlyUnlockedBadges
            )
        }
    }

    fun requestHint() {
        if (aiHintLoading) return
        scope.launch {
            val payment = onSpendForHint()
            if (payment is SpendFeedback.InsufficientFunds) {
                aiHintIsError = true
                aiHintText = "Out of hint tokens! Buy more in the Coin Shop (${CoinShopCatalog.INSTANT_HINT_COIN_COST}c per hint)."
                SoundFeedback.wrong(view)
                return@launch
            }
            val costTag = when (payment) {
                is SpendFeedback.UsedToken -> "(Hint token used • ${payment.remainingTokens} left)"
                is SpendFeedback.PaidCoins -> "(Paid ${payment.coinCost} coins)"
                SpendFeedback.InsufficientFunds -> ""
            }
            val localClue = hintContext.ifBlank { mechanicFallbackHint() }
                .substringBefore("(word:")
                .trim()
                .ifBlank { mechanicFallbackHint() }

            if (!isSignedIn) {
                SoundFeedback.correct(view)
                aiHintIsError = false
                aiHintText = "$localClue  $costTag"
                return@launch
            }
            aiHintLoading = true
            aiHintIsError = false
            val res = aiRepo.getSmartHint(
                gameTitle = game.title,
                targetHintContext = hintContext.ifBlank { game.description }
            )
            aiHintLoading = false
            res.onSuccess {
                SoundFeedback.correct(view)
                aiHintIsError = false
                aiHintText = "$it  $costTag"
            }.onFailure {
                SoundFeedback.correct(view)
                aiHintIsError = false
                aiHintText = "$localClue  $costTag"
            }
        }
    }

    fun useTimeBoost() {
        if (timeLeft == null) return
        scope.launch {
            val payment = onSpendForTimeBoost()
            when (payment) {
                is SpendFeedback.UsedToken -> {
                    timeLeft = (timeLeft ?: 0) + CoinShopCatalog.TIME_BOOST_SECONDS
                    SoundFeedback.correct(view)
                    aiHintIsError = false
                    aiHintText = "+${CoinShopCatalog.TIME_BOOST_SECONDS}s added! (${payment.remainingTokens} boosts left)"
                }
                is SpendFeedback.PaidCoins -> {
                    timeLeft = (timeLeft ?: 0) + CoinShopCatalog.TIME_BOOST_SECONDS
                    SoundFeedback.correct(view)
                    aiHintIsError = false
                    aiHintText = "+${CoinShopCatalog.TIME_BOOST_SECONDS}s added! (${payment.coinCost} coins used)"
                }
                SpendFeedback.InsufficientFunds -> {
                    SoundFeedback.wrong(view)
                    aiHintIsError = true
                    aiHintText = "Need 1 Time Boost or ${CoinShopCatalog.INSTANT_TIME_BOOST_COIN_COST} coins — visit the Coin Shop!"
                }
            }
        }
    }

    val showHintButton = game.mechanic != GameMechanic.AI_MASTER && helpfulHintsOn

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Column(modifier = Modifier.fillMaxSize()) {
                GameHeaderBar(
                    game = game,
                    difficulty = activeDifficulty,
                    stageNumber = currentStage,
                    score = liveScore,
                    timeLeftSeconds = timeLeft,
                    hintTokenCount = inventory.hintTokens,
                    timeBoostCount = inventory.timeBoosts,
                    aiHintLoading = aiHintLoading,
                    onBack = {
                        if (result == null) requestBack() else onBack()
                    },
                    onRequestAiHint = if (showHintButton) ({ requestHint() }) else null,
                    onUseTimeBoost = if (timeLeft != null && result == null) ({ useTimeBoost() }) else null
                )
                AiHintBanner(
                    hintText = aiHintText,
                    isError = aiHintIsError,
                    onDismiss = { aiHintText = null }
                )

                AnimatedContent(
                    targetState = Triple(game.number, currentStage, activeDifficulty),
                    transitionSpec = {
                        if (animationsOn) {
                            (slideInHorizontally(tween(340)) { it / 3 } + fadeIn(tween(260))) togetherWith
                                (slideOutHorizontally(tween(260)) { -it / 3 } + fadeOut(tween(200)))
                        } else {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        }
                    },
                    label = "stageTransition",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) { _ ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        when (game.mechanic) {
                            GameMechanic.WORDLE -> WordleGameScreen(
                                difficulty = activeDifficulty,
                                seed = sessionSeed,
                                onFinish = { s, w, sub -> finishGame(s, w, sub) },
                                onExposeHintContext = { hintContext = it }
                            )
                            GameMechanic.SCRAMBLE -> ScrambleGameScreen(
                                difficulty = activeDifficulty,
                                seed = sessionSeed,
                                onScoreDelta = { liveScore += it },
                                onFinish = { s, w, sub -> finishGame(s, w, sub) },
                                onExposeHintContext = { hintContext = it }
                            )
                            GameMechanic.WORD_SEARCH -> WordSearchGameScreen(
                                difficulty = activeDifficulty,
                                stageNumber = currentStage,
                                seed = sessionSeed,
                                onScoreDelta = { liveScore += it },
                                onFinish = { s, w, sub -> finishGame(s, w, sub) },
                                onExposeHintContext = { hintContext = it }
                            )
                            GameMechanic.WORD_HUNT_WHEEL -> WordHuntWheelScreen(
                                difficulty = activeDifficulty,
                                stageNumber = currentStage,
                                seed = sessionSeed,
                                timeLeftSeconds = timeLeft,
                                onScoreDelta = { liveScore += it },
                                onFinish = { s, w, sub -> finishGame(s, w, sub) },
                                onExposeHintContext = { hintContext = it }
                            )
                            GameMechanic.QUIZ_CHOICE -> QuizChoiceGameScreen(
                                game = game,
                                difficulty = activeDifficulty,
                                seed = sessionSeed,
                                aiRepo = aiRepo,
                                isSignedIn = isSignedIn,
                                onScoreDelta = { liveScore += it },
                                onFinish = { s, w, sub -> finishGame(s, w, sub) },
                                onExposeHintContext = { hintContext = it }
                            )
                            GameMechanic.MATCH_PAIRS -> MatchPairsGameScreen(
                                game = game,
                                seed = sessionSeed,
                                onScoreDelta = { liveScore += it },
                                onFinish = { s, w, sub -> finishGame(s, w, sub) }
                            )
                            GameMechanic.WORD_CONNECTIONS -> WordConnectionsGameScreen(
                                seed = sessionSeed,
                                onScoreDelta = { liveScore += it },
                                onFinish = { s, w, sub -> finishGame(s, w, sub) }
                            )
                            GameMechanic.HANGMAN_MISSING -> HangmanMissingGameScreen(
                                game = game,
                                seed = sessionSeed,
                                onScoreDelta = { liveScore += it },
                                onFinish = { s, w, sub -> finishGame(s, w, sub) },
                                onExposeHintContext = { hintContext = it }
                            )
                            GameMechanic.CROSSWORD -> MiniCrosswordGameScreen(
                                seed = sessionSeed,
                                onScoreDelta = { liveScore += it },
                                onFinish = { s, w, sub -> finishGame(s, w, sub) }
                            )
                            GameMechanic.CIPHER_DECODE -> CipherDecodeGameScreen(
                                seed = sessionSeed,
                                onScoreDelta = { liveScore += it },
                                onFinish = { s, w, sub -> finishGame(s, w, sub) }
                            )
                            GameMechanic.FAST_TYPE -> FastTypeGameScreen(
                                game = game,
                                seed = sessionSeed,
                                timeLeftSeconds = timeLeft ?: 60,
                                onScoreDelta = { liveScore += it },
                                onFinish = { s, w, sub -> finishGame(s, w, sub) }
                            )
                            GameMechanic.WORD_CHAIN_LADDER -> WordChainLadderScreen(
                                game = game,
                                seed = sessionSeed,
                                onScoreDelta = { liveScore += it },
                                onFinish = { s, w, sub -> finishGame(s, w, sub) }
                            )
                            GameMechanic.SENTENCE_STORY -> SentenceStoryGameScreen(
                                game = game,
                                seed = sessionSeed,
                                aiRepo = aiRepo,
                                isSignedIn = isSignedIn,
                                onScoreDelta = { liveScore += it },
                                onFinish = { s, w, sub -> finishGame(s, w, sub) }
                            )
                            GameMechanic.AI_MASTER -> AiWordMasterScreen(
                                difficulty = activeDifficulty,
                                aiRepo = aiRepo,
                                isSignedIn = isSignedIn,
                                onScoreDelta = { liveScore += it },
                                onFinish = { s, w, sub -> finishGame(s, w, sub) }
                            )
                        }
                    }
                }
            }

            result?.let { r ->
                GameResultCard(
                    won = r.won,
                    title = r.title,
                    subtitle = r.subtitle,
                    stageNumber = r.stageNumber,
                    starsEarned = r.starsEarned,
                    earnedScore = r.earnedScore,
                    earnedCoins = r.earnedCoins,
                    earnedXp = r.earnedXp,
                    doubleRewardsApplied = r.doubleRewardsApplied,
                    leveledUpFromTo = r.leveledUpFromTo,
                    newlyUnlockedStickers = r.newlyUnlockedStickers,
                    newlyUnlockedBadges = r.newlyUnlockedBadges,
                    nextDifficulty = nextDifficulty,
                    onAdvanceDifficulty = nextDifficulty?.let { nd ->
                        {
                            result = null
                            liveScore = 0
                            elapsedSeconds = 0
                            aiHintText = null
                            retryOffset = 0
                            activeDifficulty = nd
                            currentStage = 1
                            onChangeDifficulty(nd)
                            triggerTransition(
                                eyebrow = "LEVEL UP • ${nd.pointsMultiplier}× POINTS",
                                headline = nd.label,
                                subtitle = "${game.title} • Stage 1 of ${GameCatalog.STAGES_PER_GAME}",
                                accent = AccentViolet
                            )
                        }
                    },
                    onPlayAgain = {
                        result = null
                        liveScore = 0
                        elapsedSeconds = 0
                        aiHintText = null
                        timeLeft = initialTimer
                        retryOffset += 1
                    },
                    onNextStage = if (currentStage < GameCatalog.STAGES_PER_GAME) {
                        {
                            val upcomingStage = currentStage + 1
                            result = null
                            liveScore = 0
                            elapsedSeconds = 0
                            aiHintText = null
                            retryOffset = 0
                            currentStage = upcomingStage
                            triggerTransition(
                                eyebrow = "NEXT STAGE • ${activeDifficulty.label}",
                                headline = "Stage $upcomingStage / ${GameCatalog.STAGES_PER_GAME}",
                                subtitle = game.title,
                                accent = game.category.accent
                            )
                        }
                    } else null,
                    onNextGame = {
                        val nextNum = if (game.number >= 90) 1 else game.number + 1
                        val nextGame = GameCatalog.byNumber(nextNum)
                        triggerTransition(
                            eyebrow = "GAME #${nextGame.number}",
                            headline = nextGame.title,
                            subtitle = "Stage 1 • ${activeDifficulty.label}",
                            accent = nextGame.category.accent
                        )
                        onOpenNextGame(nextGame)
                    },
                    onBack = onBack
                )
            }

            StageTransitionOverlay(
                visible = transitionBanner != null,
                eyebrow = transitionBanner?.eyebrow.orEmpty(),
                headline = transitionBanner?.headline.orEmpty(),
                subtitle = transitionBanner?.subtitle.orEmpty(),
                accentColor = transitionBanner?.accent ?: game.category.accent
            )

            if (showExitConfirm) {
                AlertDialog(
                    onDismissRequest = { showExitConfirm = false },
                    title = { Text("Leave Stage?", fontWeight = FontWeight.ExtraBold) },
                    text = { Text("Your current progress in this round hasn't been saved yet. Are you sure you want to exit?") },
                    confirmButton = {
                        Button(
                            onClick = {
                                showExitConfirm = false
                                onBack()
                            },
                            shape = RoundedCornerShape(50)
                        ) { Text("Leave") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showExitConfirm = false }) { Text("Keep Playing") }
                    }
                )
            }
        }
    }
}
