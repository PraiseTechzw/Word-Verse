package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.ExtraSettingsState
import com.example.data.GameFinishSummary
import com.example.data.PlayerInventoryState
import com.example.data.PlayerProfileState
import com.example.data.SpendFeedback
import com.example.data.WordVerseRepository
import com.example.data.local.LocalGameProgress
import com.example.data.local.LocalMatchHistory
import com.example.data.local.LocalStageProgress
import com.example.firebase.CloudLeaderboardEntry
import com.example.firebase.CloudTournamentEntry
import com.example.firebase.WordAiRepository
import com.example.games.AchievementBadge
import com.example.games.AppIconOption
import com.example.games.AppThemeOption
import com.example.games.AvatarOption
import com.example.games.DailyQuestDef
import com.example.games.Difficulty
import com.example.games.GameCatalog
import com.example.games.GameDefinition
import com.example.games.ShopBundle
import com.example.games.StickerItem
import com.example.games.TileSkinOption
import com.example.games.WheelSlice
import com.example.util.AppUpdateHelper
import com.example.util.SoundFeedback
import com.example.util.UpdateChannel
import com.example.util.UpdateCheckResult
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface LeaderboardUiState {
    data object SignedOut : LeaderboardUiState
    data object Loading : LeaderboardUiState
    data class Success(val entries: List<CloudLeaderboardEntry>) : LeaderboardUiState
    data class Error(val message: String) : LeaderboardUiState
}

sealed interface TournamentStandingsUiState {
    data object SignedOut : TournamentStandingsUiState
    data object Loading : TournamentStandingsUiState
    data class Success(val entries: List<CloudTournamentEntry>) : TournamentStandingsUiState
    data class Error(val message: String) : TournamentStandingsUiState
}

class WordVerseViewModel(
    private val repository: WordVerseRepository,
    val aiRepository: WordAiRepository,
    private val signedInUserId: String?,
    private val signedInDisplayName: String?,
    private val appPreferences: AppPreferences? = null
) : ViewModel() {

    val extraSettings: StateFlow<ExtraSettingsState> = appPreferences?.state
        ?: MutableStateFlow(ExtraSettingsState())

    val inventoryState: StateFlow<PlayerInventoryState> = appPreferences?.inventory
        ?: MutableStateFlow(PlayerInventoryState())

    val playerState: StateFlow<PlayerProfileState> = repository.playerStatsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), PlayerProfileState())

    val progressMap: StateFlow<Map<Int, LocalGameProgress>> = repository.progressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val stageProgressMap: StateFlow<Map<Pair<Int, Int>, LocalStageProgress>> = repository.stageProgressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val recentMatches: StateFlow<List<LocalMatchHistory>> = repository.recentMatchesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val leaderboardState: StateFlow<LeaderboardUiState> =
        if (signedInUserId.isNullOrBlank()) {
            MutableStateFlow(LeaderboardUiState.SignedOut)
        } else {
            val flow = repository.observeLeaderboardIfSignedIn()
            if (flow == null) {
                MutableStateFlow(LeaderboardUiState.SignedOut)
            } else {
                flow.map<List<CloudLeaderboardEntry>, LeaderboardUiState> { LeaderboardUiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w("WordVerseVM", "Leaderboard error", rootError)
                        emit(LeaderboardUiState.Error(rootError.message ?: "Unable to load leaderboard right now."))
                    }
                    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LeaderboardUiState.Loading)
            }
        }

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _pendingLevelUp = MutableStateFlow<Int?>(null)
    val pendingLevelUp: StateFlow<Int?> = _pendingLevelUp.asStateFlow()

    private val _pendingAchievement = MutableStateFlow<AchievementBadge?>(null)
    val pendingAchievement: StateFlow<AchievementBadge?> = _pendingAchievement.asStateFlow()

    private val _coinBurstEvent = MutableStateFlow<Pair<Int, Int>?>(null)
    val coinBurstEvent: StateFlow<Pair<Int, Int>?> = _coinBurstEvent.asStateFlow()
    private var burstSeq = 0

    private val _updateState = MutableStateFlow<UpdateCheckResult>(UpdateCheckResult.Idle)
    val updateState: StateFlow<UpdateCheckResult> = _updateState.asStateFlow()

    fun dismissLevelUp() {
        _pendingLevelUp.value = null
    }

    fun dismissAchievement() {
        _pendingAchievement.value = null
    }

    fun consumeCoinBurst() {
        _coinBurstEvent.value = null
    }

    private fun emitCoinBurst(amount: Int) {
        if (amount > 0) {
            burstSeq += 1
            _coinBurstEvent.value = burstSeq to amount
        }
    }

    private fun emitAchievementTitles(titles: List<String>) {
        val firstTitle = titles.firstOrNull() ?: return
        val badge = GameCatalog.badges.firstOrNull { it.title == firstTitle }
        if (badge != null) {
            _pendingAchievement.value = badge
        }
    }

    init {
        viewModelScope.launch {
            repository.ensureInitialized(signedInDisplayName)
            if (!signedInUserId.isNullOrBlank()) {
                repository.syncProfileToCloud()
            }
            // Silent once-per-day auto-update check if enabled & release feed configured
            val settings = extraSettings.value
            val dayMs = 24L * 60L * 60L * 1000L
            if (settings.autoCheckUpdates &&
                settings.updateRepoSlug.isNotBlank() &&
                (System.currentTimeMillis() - settings.lastUpdateCheckMs) > dayMs
            ) {
                checkForUpdatesNow(silent = true)
            }
        }
        viewModelScope.launch {
            playerState.collect { profile ->
                SoundFeedback.setEnabled(profile.soundEnabled)
            }
        }
    }

    fun isDailyClaimedToday(state: PlayerProfileState): Boolean =
        state.lastDailyClaimDate == repository.todayIso()

    fun isFreeSpinAvailable(state: PlayerProfileState): Boolean =
        state.lastSpinDate != repository.todayIso()

    suspend fun claimLuckySpin(slice: WheelSlice, isFree: Boolean): String? {
        val before = repository.getCurrentLevel()
        val unlocked = repository.claimLuckySpin(slice, isFree)
        val after = repository.getCurrentLevel()
        if (after > before) _pendingLevelUp.value = after
        return unlocked
    }

    fun claimDailyQuest(quest: DailyQuestDef) {
        viewModelScope.launch {
            val before = repository.getCurrentLevel()
            val ok = repository.claimDailyQuest(quest)
            if (ok) {
                val after = repository.getCurrentLevel()
                if (after > before) _pendingLevelUp.value = after
                emitCoinBurst(quest.rewardCoins)
                _toastMessage.value = "Quest done! +${quest.rewardCoins} coins & +${quest.rewardXp} XP!"
            }
        }
    }

    fun isDailyChallengeCompletedToday(settings: ExtraSettingsState): Boolean =
        settings.dailyChallengeCompletedDate == repository.todayIso()

    fun completeOnboarding() {
        appPreferences?.setOnboardingCompleted(true)
    }

    fun reopenOnboardingTour() {
        appPreferences?.setOnboardingCompleted(false)
    }

    fun buyShopBundle(bundle: ShopBundle) {
        viewModelScope.launch {
            val ok = repository.purchaseBundle(bundle)
            if (ok) SoundFeedback.purchase() else SoundFeedback.wrong()
            _toastMessage.value = if (ok) {
                "Added ${bundle.title} to your backpack!"
            } else {
                "Not enough coins. Play stages or claim quests to earn more!"
            }
        }
    }

    fun buySticker(sticker: StickerItem, costCoins: Int) {
        viewModelScope.launch {
            val ok = repository.purchaseSticker(sticker, costCoins)
            if (ok) SoundFeedback.purchase() else SoundFeedback.wrong()
            _toastMessage.value = if (ok) {
                "Unlocked 3D Sticker: ${sticker.title}!"
            } else {
                "Not enough coins for ${sticker.title}."
            }
        }
    }

    fun buyOrEquipTheme(theme: AppThemeOption) {
        viewModelScope.launch {
            val alreadyOwned = theme.id in extraSettings.value.unlockedThemes
            val ok = repository.purchaseTheme(theme)
            if (ok) SoundFeedback.purchase() else SoundFeedback.wrong()
            _toastMessage.value = when {
                !ok -> "Need ${theme.costCoins} coins for ${theme.name}."
                alreadyOwned -> "Applied theme: ${theme.name}!"
                else -> "Unlocked & applied ${theme.name} theme!"
            }
        }
    }

    fun buyOrEquipTileSkin(skin: TileSkinOption) {
        viewModelScope.launch {
            val alreadyOwned = skin.id in extraSettings.value.unlockedTileSkins
            val ok = repository.purchaseTileSkin(skin)
            if (ok) SoundFeedback.purchase() else SoundFeedback.wrong()
            _toastMessage.value = when {
                !ok -> "Need ${skin.costCoins} coins for ${skin.name}."
                alreadyOwned -> "Equipped tile skin: ${skin.name}!"
                else -> "Unlocked & equipped ${skin.name}!"
            }
        }
    }

    fun buyOrEquipAvatar(avatar: AvatarOption) {
        viewModelScope.launch {
            val alreadyOwned = avatar.id in extraSettings.value.unlockedAvatars
            val ok = repository.purchaseAvatar(avatar)
            if (ok) SoundFeedback.purchase() else SoundFeedback.wrong()
            _toastMessage.value = when {
                !ok -> "Need ${avatar.costCoins} coins for ${avatar.name}."
                alreadyOwned -> "Avatar updated: ${avatar.name}!"
                else -> "Unlocked ${avatar.name} avatar!"
            }
        }
    }

    fun buyOrEquipAppIcon(icon: AppIconOption) {
        viewModelScope.launch {
            val alreadyOwned = icon.id in extraSettings.value.unlockedAppIcons
            val ok = repository.purchaseAppIcon(icon)
            if (ok) SoundFeedback.purchase() else SoundFeedback.wrong()
            _toastMessage.value = when {
                !ok -> "Need ${icon.costCoins} coins for ${icon.name} icon."
                alreadyOwned -> "Home screen icon changed to ${icon.name}! It may take a few seconds to refresh."
                else -> "Unlocked ${icon.name} icon! Updating home screen icon..."
            }
        }
    }

    fun selectUnlockedTheme(theme: AppThemeOption) {
        if (theme.id !in extraSettings.value.unlockedThemes) return
        repository.applyActiveTheme(theme.id)
        SoundFeedback.purchase()
        _toastMessage.value = "Applied theme: ${theme.name}!"
    }

    fun selectUnlockedTileSkin(skin: TileSkinOption) {
        if (skin.id !in extraSettings.value.unlockedTileSkins) return
        repository.applyActiveTileSkin(skin.id)
        SoundFeedback.purchase()
        _toastMessage.value = "Equipped tile skin: ${skin.name}!"
    }

    fun selectUnlockedAppIcon(icon: AppIconOption) {
        if (icon.id !in extraSettings.value.unlockedAppIcons) return
        repository.applyActiveAppIcon(icon.id)
        SoundFeedback.purchase()
        _toastMessage.value = "Home screen icon changed to ${icon.name}! Refresh takes a moment."
    }

    suspend fun spendForHint(): SpendFeedback = repository.consumeHintTokenOrCoins()

    suspend fun spendForTimeBoost(): SpendFeedback = repository.consumeTimeBoostOrCoins()

    fun setDifficulty(difficulty: Difficulty) {
        viewModelScope.launch { repository.setDifficulty(difficulty) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkMode(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        SoundFeedback.setEnabled(enabled)
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        appPreferences?.setHapticsEnabled(enabled)
        if (!enabled) SoundFeedback.setHapticsEnabled(false)
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        appPreferences?.setAnimationsEnabled(enabled)
    }

    fun setDailyRemindersEnabled(enabled: Boolean) {
        appPreferences?.setDailyRemindersEnabled(enabled)
    }

    fun setHelpfulHintsEnabled(enabled: Boolean) {
        appPreferences?.setHelpfulHintsEnabled(enabled)
    }

    fun setConfirmExitGame(enabled: Boolean) {
        appPreferences?.setConfirmExitGame(enabled)
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        appPreferences?.setAutoCheckUpdates(enabled)
    }

    fun setUpdateChannel(channel: UpdateChannel) {
        appPreferences?.setUpdateChannel(channel)
    }

    fun saveUpdateRepoSlug(rawSlug: String) {
        val normalized = AppUpdateHelper.normalizeRepoSlug(rawSlug)
        appPreferences?.setUpdateRepoSlug(normalized)
        _toastMessage.value = if (normalized.isNotBlank()) {
            "Release feed saved: $normalized"
        } else if (rawSlug.isBlank()) {
            "Release feed cleared."
        } else {
            "Please enter a valid GitHub repo (e.g. PraiseTechZW/WordVerse)."
        }
    }

    fun checkForUpdatesNow(silent: Boolean = false) {
        if (!silent) _updateState.value = UpdateCheckResult.Checking
        viewModelScope.launch {
            val settings = extraSettings.value
            val result = AppUpdateHelper.checkForUpdates(
                repoSlug = settings.updateRepoSlug,
                channel = settings.updateChannel
            )
            _updateState.value = result
            appPreferences?.setLastUpdateCheckMs(System.currentTimeMillis())
            if (!silent && result is UpdateCheckResult.UpdateAvailable) {
                _toastMessage.value = "Update ${result.latestVersion} is available!"
            }
        }
    }

    fun saveUserRating(stars: Int) {
        appPreferences?.setUserRatingStars(stars)
        if (stars >= 4) {
            _toastMessage.value = "Thank you for rating WordVerse $stars stars!"
        }
    }

    fun syncCloudNow() {
        viewModelScope.launch {
            val res = repository.syncProfileToCloud()
            _toastMessage.value = res.fold(
                onSuccess = { "Profile synced to cloud!" },
                onFailure = { it.localizedMessage ?: "Couldn't sync right now." }
            )
        }
    }

    fun clearMatchHistory() {
        viewModelScope.launch {
            repository.clearMatchHistory()
            _toastMessage.value = "Recent game history cleared."
        }
    }

    suspend fun exportProgressSummary(): String = repository.exportProgressSummary()

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllLocalProgress(signedInDisplayName)
            _toastMessage.value = "All local progress has been reset to a fresh start."
        }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            repository.updateDisplayName(name)
            _toastMessage.value = "Display name updated!"
        }
    }

    fun claimDailyReward() {
        viewModelScope.launch {
            val before = repository.getCurrentLevel()
            val res = repository.claimDailyReward()
            if (res.claimed) {
                val after = repository.getCurrentLevel()
                if (after > before) _pendingLevelUp.value = after
                emitCoinBurst(res.coinsEarned)
                _toastMessage.value = when {
                    res.streakFreezeUsed -> "Streak Freeze saved your ${res.newStreakDays}d streak! +${res.coinsEarned} coins"
                    res.streakReset -> "Daily gift: +${res.coinsEarned} coins (streak reset to day 1)"
                    else -> "Daily reward claimed: +${res.coinsEarned} coins & +100 pts!"
                }
            } else {
                _toastMessage.value = "Already claimed today — come back tomorrow!"
            }
        }
    }

    fun observeTournamentStandings(tournamentId: String): Flow<TournamentStandingsUiState> {
        if (signedInUserId.isNullOrBlank()) {
            return flowOf(TournamentStandingsUiState.SignedOut)
        }
        val raw = repository.observeTournamentIfSignedIn(tournamentId)
            ?: return flowOf(TournamentStandingsUiState.SignedOut)
        return raw.map<List<CloudTournamentEntry>, TournamentStandingsUiState> {
            TournamentStandingsUiState.Success(it)
        }.onStart {
            emit(TournamentStandingsUiState.Loading)
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w("WordVerseVM", "Tournament standings error", rootError)
            emit(TournamentStandingsUiState.Error(rootError.message ?: "Unable to load tournament standings."))
        }
    }

    suspend fun recordGameFinished(
        game: GameDefinition,
        difficulty: Difficulty,
        rawScore: Int,
        won: Boolean,
        durationSeconds: Int,
        stageNumber: Int = 1,
        starsEarned: Int = if (won) 2 else 0,
        isDailyChallenge: Boolean = false,
        tournamentId: String? = null,
        tournamentTitle: String? = null
    ): GameFinishSummary {
        val summary = repository.recordGameResult(
            game = game,
            difficulty = difficulty,
            rawScore = rawScore,
            won = won,
            durationSeconds = durationSeconds,
            stageNumber = stageNumber,
            starsEarned = starsEarned
        )
        if (summary.newlyUnlockedBadges.isNotEmpty()) {
            emitAchievementTitles(summary.newlyUnlockedBadges)
        }
        if (won && summary.earnedCoins > 0) {
            emitCoinBurst(summary.earnedCoins)
        }
        if (won && isDailyChallenge) {
            val claimedBonus = repository.claimDailyChallengeBonus()
            if (claimedBonus) {
                SoundFeedback.coin()
                emitCoinBurst(75)
                _toastMessage.value = "Daily Challenge cleared! Bonus +75 coins & +50 XP!"
            }
        }
        if (!tournamentId.isNullOrBlank()) {
            if (won) {
                repository.awardTournamentWinBonus(coinsBonus = 45, xpBonus = 30)
                emitCoinBurst(45)
            }
            if (!signedInUserId.isNullOrBlank()) {
                val postRes = repository.submitTournamentScore(
                    tournamentId = tournamentId,
                    gameNumber = game.number,
                    score = summary.earnedScore.coerceAtLeast(rawScore),
                    won = won
                )
                postRes.onSuccess {
                    val label = tournamentTitle?.takeIf { it.isNotBlank() } ?: "Tournament"
                    _toastMessage.value = "$label score posted live! +${summary.earnedScore} pts"
                }.onFailure { err ->
                    Log.w("WordVerseVM", "Failed posting tournament score", err)
                }
            }
        }
        return summary
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
