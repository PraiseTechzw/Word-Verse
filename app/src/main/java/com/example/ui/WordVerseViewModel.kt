package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameFinishSummary
import com.example.data.PlayerProfileState
import com.example.data.WordVerseRepository
import com.example.data.local.LocalGameProgress
import com.example.data.local.LocalMatchHistory
import com.example.data.local.LocalStageProgress
import com.example.firebase.CloudLeaderboardEntry
import com.example.firebase.WordAiRepository
import com.example.games.DailyQuestDef
import com.example.games.Difficulty
import com.example.games.GameDefinition
import com.example.games.WheelSlice
import com.example.util.SoundFeedback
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

class WordVerseViewModel(
    private val repository: WordVerseRepository,
    val aiRepository: WordAiRepository,
    private val signedInUserId: String?,
    private val signedInDisplayName: String?
) : ViewModel() {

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

    fun dismissLevelUp() {
        _pendingLevelUp.value = null
    }

    init {
        viewModelScope.launch {
            repository.ensureInitialized(signedInDisplayName)
            if (!signedInUserId.isNullOrBlank()) {
                repository.syncProfileToCloud()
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
                _toastMessage.value = "Quest done! +${quest.rewardCoins} coins & +${quest.rewardXp} XP!"
            }
        }
    }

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

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            repository.updateDisplayName(name)
            _toastMessage.value = "Display name updated!"
        }
    }

    fun claimDailyReward() {
        viewModelScope.launch {
            val before = repository.getCurrentLevel()
            val (claimed, coins) = repository.claimDailyReward()
            if (claimed) {
                val after = repository.getCurrentLevel()
                if (after > before) _pendingLevelUp.value = after
            }
            _toastMessage.value = if (claimed) "Daily reward claimed: +$coins coins & +100 pts!"
            else "Already claimed today — come back tomorrow!"
        }
    }

    suspend fun recordGameFinished(
        game: GameDefinition,
        difficulty: Difficulty,
        rawScore: Int,
        won: Boolean,
        durationSeconds: Int,
        stageNumber: Int = 1,
        starsEarned: Int = if (won) 2 else 0
    ): GameFinishSummary {
        return repository.recordGameResult(
            game = game,
            difficulty = difficulty,
            rawScore = rawScore,
            won = won,
            durationSeconds = durationSeconds,
            stageNumber = stageNumber,
            starsEarned = starsEarned
        )
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
