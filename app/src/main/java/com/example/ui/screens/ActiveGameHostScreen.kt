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
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import com.example.data.GameFinishSummary
import com.example.firebase.WordAiRepository
import com.example.games.Difficulty
import com.example.games.GameCatalog
import com.example.games.GameDefinition
import com.example.games.GameMechanic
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
    aiRepo: WordAiRepository,
    isSignedIn: Boolean,
    onChangeDifficulty: (Difficulty) -> Unit = {},
    onRecordResult: suspend (GameDefinition, Difficulty, Int, Boolean, Int, Int, Int) -> GameFinishSummary,
    onBack: () -> Unit,
    onOpenNextGame: (GameDefinition) -> Unit
) {
    BackHandler { onBack() }

    val view = LocalView.current
    val scope = rememberCoroutineScope()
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

    var transitionBanner by remember { mutableStateOf<StageTransitionBanner?>(null) }
    var transitionTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(transitionTick) {
        if (transitionTick > 0) {
            delay(950L)
            transitionBanner = null
        }
    }

    fun triggerTransition(eyebrow: String, headline: String, subtitle: String, accent: Color) {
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
    // Stages gently tighten timed challenge while keeping every stage fair & playable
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
            result = FinishedResult(
                won = won,
                title = if (won) "Stage Clear!" else "Good Try!",
                subtitle = subtitle,
                stageNumber = currentStage,
                starsEarned = stars,
                earnedScore = summary.earnedScore,
                earnedCoins = summary.earnedCoins,
                earnedXp = summary.earnedXp,
                leveledUpFromTo = if (summary.leveledUp) summary.previousLevel to summary.newLevel else null,
                newlyUnlockedStickers = summary.newlyUnlockedStickers,
                newlyUnlockedBadges = summary.newlyUnlockedBadges
            )
        }
    }

    fun requestHint() {
        if (aiHintLoading) return
        if (!isSignedIn) {
            aiHintIsError = false
            aiHintText = hintContext.ifBlank { "Sign in with Google to unlock live Gemini smart hints!" }
                .substringBefore("(word:")
            return
        }
        aiHintLoading = true
        aiHintIsError = false
        scope.launch {
            val res = aiRepo.getSmartHint(
                gameTitle = game.title,
                targetHintContext = hintContext.ifBlank { game.description }
            )
            aiHintLoading = false
            res.onSuccess {
                aiHintIsError = false
                aiHintText = it
            }.onFailure { err ->
                aiHintIsError = true
                aiHintText = err.localizedMessage ?: "Couldn't load AI hint."
            }
        }
    }

    val showHintButton = game.mechanic != GameMechanic.AI_MASTER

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
                    aiHintLoading = aiHintLoading,
                    onBack = onBack,
                    onRequestAiHint = if (showHintButton) ({ requestHint() }) else null
                )
                AiHintBanner(
                    hintText = aiHintText,
                    isError = aiHintIsError,
                    onDismiss = { aiHintText = null }
                )

                // Smooth horizontal slide + fade transitions when moving between stages, games, or levels!
                AnimatedContent(
                    targetState = Triple(game.number, currentStage, activeDifficulty),
                    transitionSpec = {
                        (slideInHorizontally(tween(340)) { it / 3 } + fadeIn(tween(260))) togetherWith
                            (slideOutHorizontally(tween(260)) { -it / 3 } + fadeOut(tween(200)))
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
                                seed = sessionSeed,
                                onScoreDelta = { liveScore += it },
                                onFinish = { s, w, sub -> finishGame(s, w, sub) }
                            )
                            GameMechanic.WORD_HUNT_WHEEL -> WordHuntWheelScreen(
                                seed = sessionSeed,
                                timeLeftSeconds = timeLeft ?: 90,
                                onScoreDelta = { liveScore += it },
                                onFinish = { s, w, sub -> finishGame(s, w, sub) }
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

            // Expressive interstitial splash when advancing stage / level / game
            StageTransitionOverlay(
                visible = transitionBanner != null,
                eyebrow = transitionBanner?.eyebrow.orEmpty(),
                headline = transitionBanner?.headline.orEmpty(),
                subtitle = transitionBanner?.subtitle.orEmpty(),
                accentColor = transitionBanner?.accent ?: game.category.accent
            )
        }
    }
}
