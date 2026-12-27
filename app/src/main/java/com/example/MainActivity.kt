package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppPreferences
import com.example.data.WordVerseRepository
import com.example.firebase.CloudGameRepository
import com.example.firebase.WordAiRepository
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.firebase.getFirebaseAuthOrNull
import com.example.games.GameCategory
import com.example.games.GameDefinition
import com.example.games.TournamentEvent
import com.example.ui.WordVerseViewModel
import com.example.ui.components.AchievementUnlockBanner
import com.example.ui.components.AchievementsTrophyHallDialog
import com.example.ui.components.CoinShopDialog
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.DailyLuckyWheelDialog
import com.example.ui.components.FloatingCoinBurst
import com.example.ui.components.LevelUpCelebrationDialog
import com.example.ui.components.LocalAnimationsEnabled
import com.example.ui.components.LocalHelpfulHintsEnabled
import com.example.ui.components.OnboardingTourDialog
import com.example.ui.components.StickerAlbumDialog
import com.example.ui.components.UpdatesHubDialog
import com.example.ui.screens.*
import com.example.ui.theme.AccentRose
import com.example.ui.theme.GoldTrimSoft
import com.example.ui.theme.LocalAppTheme
import com.example.ui.theme.MarigoldBright
import com.example.ui.theme.WordVerseTheme
import com.example.util.ReminderScheduler
import com.example.util.SoundFeedback
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.flowOf

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Step 1: Configure App Check with launch intent BEFORE setContent, ViewModels, or Firebase ops.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            WordVerseAppRoot()
        }
    }
}

private enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home),
    GAMES("90 Games", Icons.Rounded.GridView, Icons.Outlined.GridView),
    ARENA("Arena", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
    PROFILE("Profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

@Composable
private fun WordVerseAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val auth = remember { getFirebaseAuthOrNull() }
    val currentUser by (auth?.authStateFlow() ?: remember { flowOf(null) })
        .collectAsStateWithLifecycle(initialValue = auth?.currentUser)
    var guestMode by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (auth != null && auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { guestMode = false },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    if (currentUser == null && !guestMode) {
        WordVerseTheme(darkTheme = false) {
            AuthScreen(
                onAuthSuccess = { guestMode = false },
                onContinueOffline = { guestMode = true }
            )
        }
    } else {
        val uid = currentUser?.uid
        val sessionKey = uid ?: "offline_guest"
        key(sessionKey) {
            val viewModel: WordVerseViewModel = viewModel(
                key = sessionKey,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val prefs = AppPreferences(app)
                        val cloudRepo = if (!uid.isNullOrBlank()) {
                            val fbAuth = getFirebaseAuthOrNull()
                            if (fbAuth != null) {
                                val dbId = app.getString(R.string.firestore_database_id)
                                CloudGameRepository(FirebaseFirestore.getInstance(dbId), fbAuth)
                            } else null
                        } else null
                        WordVerseViewModel(
                            repository = WordVerseRepository(app, cloudRepo, prefs),
                            aiRepository = WordAiRepository(),
                            signedInUserId = uid,
                            signedInDisplayName = currentUser?.displayName,
                            appPreferences = prefs
                        )
                    }
                }
            )
            WordVerseMainShell(
                viewModel = viewModel,
                currentUserId = uid,
                userEmail = currentUser?.email,
                onAuthChanged = {
                    if (getFirebaseAuthOrNull()?.currentUser == null) guestMode = false
                }
            )
        }
    }
}

@Composable
private fun WordVerseMainShell(
    viewModel: WordVerseViewModel,
    currentUserId: String?,
    userEmail: String?,
    onAuthChanged: () -> Unit
) {
    val player by viewModel.playerState.collectAsStateWithLifecycle()
    val extraSettings by viewModel.extraSettings.collectAsStateWithLifecycle()
    val inventory by viewModel.inventoryState.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val progressMap by viewModel.progressMap.collectAsStateWithLifecycle()
    val stageProgressMap by viewModel.stageProgressMap.collectAsStateWithLifecycle()
    val recentMatches by viewModel.recentMatches.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val view = LocalView.current
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()
    val pendingLevelUp by viewModel.pendingLevelUp.collectAsStateWithLifecycle()
    val pendingAchievement by viewModel.pendingAchievement.collectAsStateWithLifecycle()
    val coinBurstEvent by viewModel.coinBurstEvent.collectAsStateWithLifecycle()

    val totalStagesCleared = remember(stageProgressMap) { stageProgressMap.values.count { it.cleared } }
    val totalStarsEarned = remember(stageProgressMap) { stageProgressMap.values.sumOf { it.stars } }
    val homeHasReward = remember(player, extraSettings) {
        !viewModel.isDailyClaimedToday(player) ||
            viewModel.isFreeSpinAvailable(player) ||
            !viewModel.isDailyChallengeCompletedToday(extraSettings)
    }

    var activeTab by remember { mutableStateOf(AppTab.HOME) }
    var selectedCategory by remember { mutableStateOf<GameCategory?>(null) }
    var stagePickerGame by remember { mutableStateOf<GameDefinition?>(null) }
    var activeGameSession by remember { mutableStateOf<Pair<GameDefinition, Int>?>(null) }
    var activeIsDailyChallenge by remember { mutableStateOf(false) }
    var activeTournamentEvent by remember { mutableStateOf<TournamentEvent?>(null) }
    var showSpinWheel by remember { mutableStateOf(false) }
    var showStickerAlbum by remember { mutableStateOf(false) }
    var showTrophyHall by remember { mutableStateOf(false) }
    var showCoinShop by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showUpdatesHub by remember { mutableStateOf(false) }
    var pendingDailyChallengeGame by remember { mutableStateOf<Pair<GameDefinition, Int>?>(null) }
    var homeConfettiKey by remember { mutableStateOf<Int?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMsg) {
        toastMsg?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    LaunchedEffect(extraSettings.dailyRemindersEnabled) {
        ReminderScheduler.ensureChannel(context)
        if (extraSettings.dailyRemindersEnabled && ReminderScheduler.hasNotificationPermission(context)) {
            ReminderScheduler.scheduleDaily(context)
        } else if (!extraSettings.dailyRemindersEnabled) {
            ReminderScheduler.cancelDaily(context)
        }
    }

    LaunchedEffect(pendingAchievement?.id) {
        val badge = pendingAchievement ?: return@LaunchedEffect
        if (extraSettings.dailyRemindersEnabled && ReminderScheduler.hasNotificationPermission(context)) {
            ReminderScheduler.showAchievementNotification(context, badge.title, badge.xpReward)
        }
    }

    LaunchedEffect(coinBurstEvent?.first) {
        if (coinBurstEvent != null) {
            SoundFeedback.coin(view)
        }
    }

    CompositionLocalProvider(
        LocalAnimationsEnabled provides extraSettings.animationsEnabled,
        LocalHelpfulHintsEnabled provides extraSettings.helpfulHintsEnabled
    ) {
        WordVerseTheme(
            darkTheme = player.darkMode,
            themeId = extraSettings.activeThemeId,
            tileSkinId = extraSettings.activeTileSkinId
        ) {
            val currentSession = activeGameSession
            Box(modifier = Modifier.fillMaxSize()) {
                if (currentSession != null) {
                val (currentGame, startStage) = currentSession
                ActiveGameHostScreen(
                    game = currentGame,
                    difficulty = player.preferredDifficulty,
                    initialStage = startStage,
                    inventory = inventory,
                    confirmExitGame = extraSettings.confirmExitGame,
                    aiRepo = viewModel.aiRepository,
                    isSignedIn = !currentUserId.isNullOrBlank(),
                    onChangeDifficulty = { viewModel.setDifficulty(it) },
                    onSpendForHint = { viewModel.spendForHint() },
                    onSpendForTimeBoost = { viewModel.spendForTimeBoost() },
                    onRecordResult = { g, d, s, w, dur, stage, stars ->
                        viewModel.recordGameFinished(
                            game = g,
                            difficulty = d,
                            rawScore = s,
                            won = w,
                            durationSeconds = dur,
                            stageNumber = stage,
                            starsEarned = stars,
                            isDailyChallenge = activeIsDailyChallenge,
                            tournamentId = activeTournamentEvent?.id,
                            tournamentTitle = activeTournamentEvent?.title
                        )
                    },
                    onBack = {
                        activeGameSession = null
                        activeIsDailyChallenge = false
                        activeTournamentEvent = null
                    },
                    onOpenNextGame = { nextGame ->
                        activeIsDailyChallenge = false
                        activeTournamentEvent = null
                        activeGameSession = nextGame to 1
                    }
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 600.dp
                        Scaffold(
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            contentWindowInsets = WindowInsets.safeDrawing,
                            bottomBar = {
                                if (!useRail) {
                                    WordVerseBottomNavBar(
                                        activeTab = activeTab,
                                        homeHasReward = homeHasReward,
                                        darkMode = player.darkMode,
                                        animationsEnabled = extraSettings.animationsEnabled,
                                        onSelectTab = { tab ->
                                            if (activeTab != tab) {
                                                SoundFeedback.tap(view)
                                                activeTab = tab
                                            } else {
                                                SoundFeedback.tick(view)
                                            }
                                        }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                if (useRail) {
                                    NavigationRail(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        AppTab.entries.forEach { tab ->
                                            val selected = activeTab == tab
                                            val showDot = tab == AppTab.HOME && homeHasReward
                                            val iconScale by animateFloatAsState(
                                                targetValue = if (selected && extraSettings.animationsEnabled) 1.1f else 1f,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = 420f
                                                ),
                                                label = "rail_icon_scale_${tab.name}"
                                            )
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = {
                                                    if (activeTab != tab) {
                                                        SoundFeedback.tap(view)
                                                        activeTab = tab
                                                    } else {
                                                        SoundFeedback.tick(view)
                                                    }
                                                },
                                                icon = {
                                                    BadgedBox(
                                                        badge = {
                                                            if (showDot) {
                                                                Badge(containerColor = AccentRose)
                                                            }
                                                        },
                                                        modifier = Modifier.graphicsLayer {
                                                            scaleX = iconScale
                                                            scaleY = iconScale
                                                        }
                                                    ) {
                                                        Icon(
                                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                            contentDescription = tab.label
                                                        )
                                                    }
                                                },
                                                label = {
                                                    Text(
                                                        text = tab.label,
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                    )
                                                },
                                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                            )
                                        }
                                    }
                                    val railDividerColor = if (LocalAppTheme.current.id == "classic") {
                                        GoldTrimSoft.copy(alpha = if (player.darkMode) 0.25f else 0.7f)
                                    } else {
                                        MaterialTheme.colorScheme.primary.copy(alpha = if (player.darkMode) 0.32f else 0.28f)
                                    }
                                    HorizontalDivider(
                                        modifier = Modifier.fillMaxHeight().width(1.dp),
                                        color = railDividerColor
                                    )
                                }
                                AnimatedContent(
                                    targetState = activeTab,
                                    transitionSpec = {
                                        if (extraSettings.animationsEnabled) {
                                            val forward = targetState.ordinal >= initialState.ordinal
                                            val offset: (Int) -> Int = { width -> if (forward) width / 12 else -width / 12 }
                                            (fadeIn(tween(210)) + slideInHorizontally(tween(220), offset)) togetherWith
                                                (fadeOut(tween(140)) + slideOutHorizontally(tween(180)) { width -> -offset(width) })
                                        } else {
                                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                        }
                                    },
                                    label = "tabTransition",
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                ) { tab ->
                                    when (tab) {
                                        AppTab.HOME -> HomeScreen(
                                            player = player,
                                            extraSettings = extraSettings,
                                            inventory = inventory,
                                            updateState = updateState,
                                            dailyChallengeCompleted = viewModel.isDailyChallengeCompletedToday(extraSettings),
                                            progressMap = progressMap,
                                            stageProgressMap = stageProgressMap,
                                            dailyClaimed = viewModel.isDailyClaimedToday(player),
                                            freeSpinAvailable = viewModel.isFreeSpinAvailable(player),
                                            isSignedIn = !currentUserId.isNullOrBlank(),
                                            onClaimDaily = {
                                                viewModel.claimDailyReward()
                                                homeConfettiKey = (homeConfettiKey ?: 0) + 1
                                            },
                                            onClaimQuest = { quest ->
                                                viewModel.claimDailyQuest(quest)
                                                homeConfettiKey = (homeConfettiKey ?: 0) + 1
                                            },
                                            onOpenSpinWheel = { showSpinWheel = true },
                                            onOpenStickerAlbum = { showStickerAlbum = true },
                                            onOpenTrophyHall = { showTrophyHall = true },
                                            onOpenCoinShop = { showCoinShop = true },
                                            onOpenUpdates = { showUpdatesHub = true },
                                            onLaunchDailyChallenge = { game, _ ->
                                                val dayIdx = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR) % 5
                                                val challengeStage = listOf(8, 24, 48, 72, 92)[dayIdx]
                                                pendingDailyChallengeGame = game to challengeStage
                                            },
                                            onSelectDifficulty = { viewModel.setDifficulty(it) },
                                            onLaunchGame = { stagePickerGame = it },
                                            onOpenCategory = { cat ->
                                                selectedCategory = cat
                                                activeTab = AppTab.GAMES
                                            }
                                        )
                                        AppTab.GAMES -> LibraryScreen(
                                            selectedCategory = selectedCategory,
                                            progressMap = progressMap,
                                            stageProgressMap = stageProgressMap,
                                            onSelectCategory = { selectedCategory = it },
                                            onLaunchGame = { stagePickerGame = it }
                                        )
                                        AppTab.ARENA -> LeaderboardScreen(
                                            player = player,
                                            leaderboardState = leaderboardState,
                                            currentUserId = currentUserId,
                                            observeTournamentStandings = { tid ->
                                                viewModel.observeTournamentStandings(tid)
                                            },
                                            onAuthSuccess = onAuthChanged,
                                            onLaunchGame = { stagePickerGame = it },
                                            onStartTournament = { event ->
                                                activeIsDailyChallenge = false
                                                activeTournamentEvent = event
                                                activeGameSession = event.game to event.stageNumber
                                            }
                                        )
                                        AppTab.PROFILE -> ProfileScreen(
                                            player = player,
                                            extraSettings = extraSettings,
                                            inventory = inventory,
                                            progressMap = progressMap,
                                            stageProgressMap = stageProgressMap,
                                            recentMatches = recentMatches,
                                            totalStagesCleared = totalStagesCleared,
                                            totalStarsEarned = totalStarsEarned,
                                            isSignedIn = !currentUserId.isNullOrBlank(),
                                            userEmail = userEmail,
                                            onUpdateName = { viewModel.updateDisplayName(it) },
                                            onToggleDarkMode = { viewModel.setDarkMode(it) },
                                            onToggleSound = { viewModel.setSoundEnabled(it) },
                                            onToggleHaptics = { viewModel.setHapticsEnabled(it) },
                                            onOpenStickerAlbum = { showStickerAlbum = true },
                                            onOpenTrophyHall = { showTrophyHall = true },
                                            onOpenCoinShop = { showCoinShop = true },
                                            onOpenSettings = { showSettings = true },
                                            onAuthChanged = onAuthChanged
                                        )
                                    }
                                }
                            }
                        }
                    }

                    ConfettiBurstOverlay(triggerKey = homeConfettiKey)
                }

                stagePickerGame?.let { pickerGame ->
                    StagePickerDialog(
                        game = pickerGame,
                        difficulty = player.preferredDifficulty,
                        stageProgressMap = stageProgressMap,
                        onSelectDifficulty = { viewModel.setDifficulty(it) },
                        onSelectStage = { chosenStage ->
                            stagePickerGame = null
                            activeGameSession = pickerGame to chosenStage
                        },
                        onDismiss = { stagePickerGame = null }
                    )
                }

                if (showSpinWheel) {
                    DailyLuckyWheelDialog(
                        coins = player.coins,
                        freeSpinAvailable = viewModel.isFreeSpinAvailable(player),
                        onClaimSpin = { slice, isFree ->
                            viewModel.claimLuckySpin(slice, isFree)
                        },
                        onDismiss = { showSpinWheel = false }
                    )
                }

                if (showStickerAlbum) {
                    StickerAlbumDialog(
                        unlockedStickers = player.unlockedStickers,
                        coins = player.coins,
                        onBuySticker = { sticker, cost ->
                            viewModel.buySticker(sticker, cost)
                            homeConfettiKey = (homeConfettiKey ?: 0) + 1
                        },
                        onDismiss = { showStickerAlbum = false }
                    )
                }

                if (showCoinShop) {
                    CoinShopDialog(
                        coins = player.coins,
                        inventory = inventory,
                        extraSettings = extraSettings,
                        unlockedStickers = player.unlockedStickers,
                        freeSpinAvailable = viewModel.isFreeSpinAvailable(player),
                        onBuyBundle = { bundle ->
                            viewModel.buyShopBundle(bundle)
                        },
                        onBuySticker = { sticker, cost ->
                            viewModel.buySticker(sticker, cost)
                            homeConfettiKey = (homeConfettiKey ?: 0) + 1
                        },
                        onBuyOrEquipTheme = { theme -> viewModel.buyOrEquipTheme(theme) },
                        onBuyOrEquipTileSkin = { skin -> viewModel.buyOrEquipTileSkin(skin) },
                        onBuyOrEquipAvatar = { avatar -> viewModel.buyOrEquipAvatar(avatar) },
                        onBuyOrEquipAppIcon = { iconOpt -> viewModel.buyOrEquipAppIcon(iconOpt) },
                        onOpenLuckyWheel = { showSpinWheel = true },
                        onDismiss = { showCoinShop = false }
                    )
                }

                pendingDailyChallengeGame?.let { (dcGame, dcStage) ->
                    com.example.ui.components.DailyChallengeDialog(
                        game = dcGame,
                        challengeStage = dcStage,
                        streakDays = player.streakDays,
                        completedToday = viewModel.isDailyChallengeCompletedToday(extraSettings),
                        onStartChallenge = {
                            pendingDailyChallengeGame = null
                            activeIsDailyChallenge = true
                            activeGameSession = dcGame to dcStage
                        },
                        onDismiss = { pendingDailyChallengeGame = null }
                    )
                }

                if (showTrophyHall) {
                    AchievementsTrophyHallDialog(
                        player = player,
                        progressMap = progressMap,
                        stageProgressMap = stageProgressMap,
                        onDismiss = { showTrophyHall = false }
                    )
                }

                if (showSettings) {
                    SettingsScreenDialog(
                        player = player,
                        extraSettings = extraSettings,
                        inventory = inventory,
                        updateState = updateState,
                        recentMatchCount = recentMatches.size,
                        isSignedIn = !currentUserId.isNullOrBlank(),
                        userEmail = userEmail,
                        onUpdateName = { viewModel.updateDisplayName(it) },
                        onToggleDarkMode = { viewModel.setDarkMode(it) },
                        onToggleSound = { viewModel.setSoundEnabled(it) },
                        onToggleHaptics = { viewModel.setHapticsEnabled(it) },
                        onToggleAnimations = { viewModel.setAnimationsEnabled(it) },
                        onToggleReminders = { viewModel.setDailyRemindersEnabled(it) },
                        onToggleHelpfulHints = { viewModel.setHelpfulHintsEnabled(it) },
                        onToggleConfirmExit = { viewModel.setConfirmExitGame(it) },
                        onToggleAutoUpdates = { viewModel.setAutoCheckUpdates(it) },
                        onSelectUpdateChannel = { viewModel.setUpdateChannel(it) },
                        onSaveUpdateRepoSlug = { viewModel.saveUpdateRepoSlug(it) },
                        onCheckForUpdates = { viewModel.checkForUpdatesNow(silent = false) },
                        onSubmitRating = { viewModel.saveUserRating(it) },
                        onSelectDifficulty = { viewModel.setDifficulty(it) },
                        onSelectTheme = { viewModel.selectUnlockedTheme(it) },
                        onSelectTileSkin = { viewModel.selectUnlockedTileSkin(it) },
                        onSelectAppIcon = { viewModel.selectUnlockedAppIcon(it) },
                        onOpenCoinShop = { showCoinShop = true },
                        onReplayTour = { viewModel.reopenOnboardingTour() },
                        onExportProgress = { viewModel.exportProgressSummary() },
                        onResetAllProgress = { viewModel.resetAllProgress() },
                        onSyncNow = { viewModel.syncCloudNow() },
                        onClearMatchHistory = { viewModel.clearMatchHistory() },
                        onAuthChanged = onAuthChanged,
                        onDismiss = { showSettings = false }
                    )
                }

                if (showUpdatesHub) {
                    UpdatesHubDialog(
                        extraSettings = extraSettings,
                        updateState = updateState,
                        onToggleAutoCheck = { viewModel.setAutoCheckUpdates(it) },
                        onSelectChannel = { viewModel.setUpdateChannel(it) },
                        onSaveRepoSlug = { viewModel.saveUpdateRepoSlug(it) },
                        onCheckNow = { viewModel.checkForUpdatesNow(silent = false) },
                        onDismiss = { showUpdatesHub = false }
                    )
                }

                if (!extraSettings.onboardingCompleted) {
                    OnboardingTourDialog(
                        onFinish = { viewModel.completeOnboarding() }
                    )
                }

                pendingLevelUp?.let { lvl ->
                    LevelUpCelebrationDialog(
                        newLevel = lvl,
                        onDismiss = { viewModel.dismissLevelUp() }
                    )
                }
            }

            AchievementUnlockBanner(
                badge = pendingAchievement,
                onTap = {
                    if (activeGameSession != null) {
                        activeGameSession = null
                        activeIsDailyChallenge = false
                    }
                    showTrophyHall = true
                },
                onDismiss = { viewModel.dismissAchievement() },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            )

            FloatingCoinBurst(
                event = coinBurstEvent,
                onConsumed = { viewModel.consumeCoinBurst() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 86.dp)
            )
            }
        }
    }
}

@Composable
private fun WordVerseBottomNavBar(
    activeTab: AppTab,
    homeHasReward: Boolean,
    darkMode: Boolean,
    animationsEnabled: Boolean,
    onSelectTab: (AppTab) -> Unit
) {
    val isClassicTheme = LocalAppTheme.current.id == "classic"
    val trimColor = if (isClassicTheme) {
        GoldTrimSoft.copy(alpha = if (darkMode) 0.28f else 0.78f)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = if (darkMode) 0.4f else 0.35f)
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 10.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(trimColor)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val showDot = tab == AppTab.HOME && homeHasReward
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected && animationsEnabled) 1.12f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = 440f
                        ),
                        label = "nav_scale_${tab.name}"
                    )
                    val activeColor = MaterialTheme.colorScheme.primary
                    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(role = Role.Tab) { onSelectTab(tab) }
                            .padding(vertical = 4.dp)
                            .testTag("nav_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    Color.Transparent
                                },
                                border = if (selected) {
                                    BorderStroke(
                                        1.dp,
                                        when {
                                            !isClassicTheme -> activeColor.copy(alpha = 0.45f)
                                            darkMode -> MarigoldBright.copy(alpha = 0.45f)
                                            else -> GoldTrimSoft
                                        }
                                    )
                                } else {
                                    null
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        tint = if (selected) activeColor else inactiveColor,
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                            }
                            if (showDot) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-6).dp, y = 1.dp)
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(1.5.dp)
                                        .clip(CircleShape)
                                        .background(AccentRose)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (selected) activeColor else inactiveColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
