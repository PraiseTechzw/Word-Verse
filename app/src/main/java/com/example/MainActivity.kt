package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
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
import com.example.games.GameCategory
import com.example.games.GameDefinition
import com.example.ui.WordVerseViewModel
import com.example.ui.components.AchievementsTrophyHallDialog
import com.example.ui.components.CoinShopDialog
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.DailyLuckyWheelDialog
import com.example.ui.components.LevelUpCelebrationDialog
import com.example.ui.components.LocalAnimationsEnabled
import com.example.ui.components.LocalHelpfulHintsEnabled
import com.example.ui.components.OnboardingTourDialog
import com.example.ui.components.StickerAlbumDialog
import com.example.ui.components.UpdatesHubDialog
import com.example.ui.screens.*
import com.example.ui.theme.WordVerseTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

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

    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var guestMode by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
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
                            val dbId = app.getString(R.string.firestore_database_id)
                            CloudGameRepository(FirebaseFirestore.getInstance(dbId), Firebase.auth)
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
                    if (Firebase.auth.currentUser == null) guestMode = false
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
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()
    val pendingLevelUp by viewModel.pendingLevelUp.collectAsStateWithLifecycle()

    val totalStagesCleared = remember(stageProgressMap) { stageProgressMap.values.count { it.cleared } }
    val totalStarsEarned = remember(stageProgressMap) { stageProgressMap.values.sumOf { it.stars } }

    var activeTab by remember { mutableStateOf(AppTab.HOME) }
    var selectedCategory by remember { mutableStateOf<GameCategory?>(null) }
    var stagePickerGame by remember { mutableStateOf<GameDefinition?>(null) }
    var activeGameSession by remember { mutableStateOf<Pair<GameDefinition, Int>?>(null) }
    var activeIsDailyChallenge by remember { mutableStateOf(false) }
    var showSpinWheel by remember { mutableStateOf(false) }
    var showStickerAlbum by remember { mutableStateOf(false) }
    var showTrophyHall by remember { mutableStateOf(false) }
    var showCoinShop by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showUpdatesHub by remember { mutableStateOf(false) }
    var homeConfettiKey by remember { mutableStateOf<Int?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMsg) {
        toastMsg?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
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
                            isDailyChallenge = activeIsDailyChallenge
                        )
                    },
                    onBack = {
                        activeGameSession = null
                        activeIsDailyChallenge = false
                    },
                    onOpenNextGame = { nextGame ->
                        activeIsDailyChallenge = false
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
                                    NavigationBar(
                                        windowInsets = WindowInsets.navigationBars
                                    ) {
                                        AppTab.entries.forEach { tab ->
                                            val selected = activeTab == tab
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { activeTab = tab },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.label
                                                    )
                                                },
                                                label = { Text(tab.label) },
                                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                if (useRail) {
                                    NavigationRail {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        AppTab.entries.forEach { tab ->
                                            val selected = activeTab == tab
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { activeTab = tab },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.label
                                                    )
                                                },
                                                label = { Text(tab.label) }
                                            )
                                        }
                                    }
                                }
                                AnimatedContent(
                                    targetState = activeTab,
                                    transitionSpec = {
                                        if (extraSettings.animationsEnabled) {
                                            fadeIn(tween(200)) togetherWith fadeOut(tween(150))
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
                                            onLaunchDailyChallenge = { game, diff ->
                                                viewModel.setDifficulty(diff)
                                                activeIsDailyChallenge = true
                                                activeGameSession = game to 1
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
                                            onAuthSuccess = onAuthChanged,
                                            onLaunchGame = { stagePickerGame = it }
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
                        onOpenLuckyWheel = { showSpinWheel = true },
                        onDismiss = { showCoinShop = false }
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
        }
    }
}
