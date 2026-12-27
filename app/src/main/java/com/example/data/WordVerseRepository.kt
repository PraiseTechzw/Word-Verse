package com.example.data

import android.content.Context
import com.example.data.local.LocalGameProgress
import com.example.data.local.LocalMatchHistory
import com.example.data.local.LocalPlayerStats
import com.example.data.local.LocalStageProgress
import com.example.data.local.WordVerseDatabase
import com.example.firebase.CloudGameRepository
import com.example.firebase.CloudLeaderboardEntry
import com.example.firebase.CloudTournamentEntry
import com.example.games.CoinShopCatalog
import com.example.games.DailyQuestDef
import com.example.games.Difficulty
import com.example.games.GameCatalog
import com.example.games.GameDefinition
import com.example.games.GamificationCatalog
import com.example.games.ShopBundle
import com.example.games.ShopItemKind
import com.example.games.StickerItem
import com.example.games.WheelSlice
import com.example.util.FairPlayGuard
import com.example.util.LauncherIconManager
import com.example.firebase.getFirebaseAuthOrNull
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class PlayerProfileState(
    val displayName: String = "Word Explorer",
    val totalPoints: Int = 0,
    val coins: Int = 120,
    val streakDays: Int = 1,
    val gamesPlayed: Int = 0,
    val wins: Int = 0,
    val lastDailyClaimDate: String = "",
    val preferredDifficulty: Difficulty = Difficulty.BEGINNER,
    val darkMode: Boolean = false,
    val soundEnabled: Boolean = true,
    val unlockedBadges: Set<String> = setOf("welcome"),
    val xp: Int = 0,
    val lastSpinDate: String = "",
    val unlockedStickers: Set<String> = setOf("sticker_owl"),
    val dailyQuestsClaimed: Set<String> = emptySet()
)

data class GameFinishSummary(
    val earnedScore: Int,
    val earnedCoins: Int,
    val earnedXp: Int,
    val previousLevel: Int,
    val newLevel: Int,
    val newlyUnlockedStickers: List<String>,
    val newlyUnlockedBadges: List<String>,
    val doubleRewardsApplied: Boolean = false,
    val fairPlayNote: String? = null
) {
    val leveledUp: Boolean get() = newLevel > previousLevel
}

data class DailyClaimResult(
    val claimed: Boolean,
    val coinsEarned: Int,
    val streakFreezeUsed: Boolean = false,
    val streakReset: Boolean = false,
    val newStreakDays: Int = 1
)

sealed interface SpendFeedback {
    data class UsedToken(val remainingTokens: Int) : SpendFeedback
    data class PaidCoins(val coinCost: Int) : SpendFeedback
    data object InsufficientFunds : SpendFeedback
}

class WordVerseRepository(
    context: Context,
    private val cloudRepo: CloudGameRepository? = null,
    private val appPreferences: AppPreferences? = null
) {
    private val appContext = context.applicationContext
    private val dao = WordVerseDatabase.getInstance(context).dao()

    val playerStatsFlow: Flow<PlayerProfileState> = dao.observePlayerStats().map { stats ->
        if (stats == null) PlayerProfileState()
        else PlayerProfileState(
            displayName = stats.displayName,
            totalPoints = stats.totalPoints,
            coins = stats.coins,
            streakDays = stats.streakDays,
            gamesPlayed = stats.gamesPlayed,
            wins = stats.wins,
            lastDailyClaimDate = stats.lastDailyClaimDate,
            preferredDifficulty = Difficulty.entries.firstOrNull { it.name == stats.preferredDifficulty }
                ?: Difficulty.BEGINNER,
            darkMode = stats.darkMode,
            soundEnabled = stats.soundEnabled,
            unlockedBadges = stats.unlockedBadgesCsv.split(",").filter { it.isNotBlank() }.toSet(),
            xp = stats.xp,
            lastSpinDate = stats.lastSpinDate,
            unlockedStickers = stats.unlockedStickersCsv.split(",").filter { it.isNotBlank() }.toSet().ifEmpty { setOf("sticker_owl") },
            dailyQuestsClaimed = stats.dailyQuestClaimedCsv.split(",").filter { it.isNotBlank() }.toSet()
        )
    }

    val progressFlow: Flow<Map<Int, LocalGameProgress>> = dao.observeAllProgress().map { list ->
        list.associateBy { it.gameNumber }
    }

    val stageProgressFlow: Flow<Map<Pair<Int, Int>, LocalStageProgress>> = dao.observeAllStageProgress().map { list ->
        list.associateBy { it.gameNumber to it.stageNumber }
    }

    val recentMatchesFlow: Flow<List<LocalMatchHistory>> = dao.observeRecentMatches()

    fun observeLeaderboardIfSignedIn(): Flow<List<CloudLeaderboardEntry>>? {
        val repo = cloudRepo ?: return null
        if (getFirebaseAuthOrNull()?.currentUser == null) return null
        return repo.observeLeaderboard()
    }

    fun observeTournamentIfSignedIn(tournamentId: String): Flow<List<CloudTournamentEntry>>? {
        val repo = cloudRepo ?: return null
        if (getFirebaseAuthOrNull()?.currentUser == null) return null
        return repo.observeTournamentStandings(tournamentId)
    }

    suspend fun submitTournamentScore(
        tournamentId: String,
        gameNumber: Int,
        score: Int,
        won: Boolean
    ): Result<Unit> {
        val repo = cloudRepo ?: return Result.failure(IllegalStateException("Sign in with Google to join online tournament rankings."))
        if (getFirebaseAuthOrNull()?.currentUser == null) {
            return Result.failure(IllegalStateException("Sign in with Google to join online tournament rankings."))
        }
        val current = dao.getPlayerStats() ?: return Result.failure(IllegalStateException("No player profile yet."))
        return repo.submitTournamentScore(
            tournamentId = tournamentId,
            displayName = current.displayName,
            gameNumber = gameNumber,
            score = score,
            won = won
        )
    }

    suspend fun awardTournamentWinBonus(coinsBonus: Int, xpBonus: Int) {
        val current = dao.getPlayerStats() ?: return
        dao.upsertPlayerStats(
            current.copy(
                coins = current.coins + coinsBonus.coerceAtLeast(0),
                xp = current.xp + xpBonus.coerceAtLeast(0)
            )
        )
    }

    fun todayIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun daysBetweenIso(earlierIso: String, laterIso: String): Long? {
        if (earlierIso.isBlank() || laterIso.isBlank()) return null
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val d1 = fmt.parse(earlierIso) ?: return null
            val d2 = fmt.parse(laterIso) ?: return null
            TimeUnit.MILLISECONDS.toDays(d2.time - d1.time)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun ensureInitialized(defaultName: String? = null) {
        val current = dao.getPlayerStats()
        if (current == null) {
            dao.upsertPlayerStats(
                LocalPlayerStats(
                    displayName = defaultName?.takeIf { it.isNotBlank() }?.take(40) ?: "Word Explorer",
                    coins = 150,
                    streakDays = 1,
                    unlockedBadgesCsv = "welcome"
                )
            )
        } else if (!defaultName.isNullOrBlank() && current.displayName == "Word Explorer") {
            dao.upsertPlayerStats(current.copy(displayName = defaultName.take(40)))
        }
        resetDailyQuestsIfNewDay()
    }

    suspend fun resetDailyQuestsIfNewDay() {
        val prefs = appPreferences ?: return
        val today = todayIso()
        val lastReset = prefs.getLastQuestResetDate()
        if (lastReset != today) {
            val current = dao.getPlayerStats()
            if (current != null && current.dailyQuestClaimedCsv.isNotBlank()) {
                dao.upsertPlayerStats(current.copy(dailyQuestClaimedCsv = ""))
            }
            prefs.setLastQuestResetDate(today)
        }
    }

    suspend fun setDifficulty(difficulty: Difficulty) {
        val current = dao.getPlayerStats() ?: LocalPlayerStats()
        dao.upsertPlayerStats(current.copy(preferredDifficulty = difficulty.name))
        syncProfileToCloud()
    }

    suspend fun setDarkMode(enabled: Boolean) {
        val current = dao.getPlayerStats() ?: LocalPlayerStats()
        dao.upsertPlayerStats(current.copy(darkMode = enabled))
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        val current = dao.getPlayerStats() ?: LocalPlayerStats()
        dao.upsertPlayerStats(current.copy(soundEnabled = enabled))
    }

    suspend fun updateDisplayName(name: String) {
        val cleaned = name.trim().ifBlank { "Word Explorer" }.take(40)
        val current = dao.getPlayerStats() ?: LocalPlayerStats()
        dao.upsertPlayerStats(current.copy(displayName = cleaned))
        syncProfileToCloud()
    }

    suspend fun spendCoins(amount: Int): Boolean {
        if (amount <= 0) return true
        val current = dao.getPlayerStats() ?: LocalPlayerStats()
        if (current.coins < amount) return false
        dao.upsertPlayerStats(current.copy(coins = current.coins - amount))
        syncProfileToCloud()
        return true
    }

    suspend fun purchaseBundle(bundle: ShopBundle): Boolean {
        val spent = spendCoins(bundle.costCoins)
        if (!spent) return false
        val prefs = appPreferences ?: return true
        when (bundle.kind) {
            ShopItemKind.HINT_TOKENS -> prefs.addHintTokens(bundle.quantity)
            ShopItemKind.TIME_BOOSTS -> prefs.addTimeBoosts(bundle.quantity)
            ShopItemKind.DOUBLE_REWARDS -> prefs.addDoubleRewardRounds(bundle.quantity)
            ShopItemKind.STREAK_FREEZE -> prefs.addStreakFreezes(bundle.quantity)
        }
        return true
    }

    suspend fun purchaseSticker(sticker: StickerItem, costCoins: Int): Boolean {
        val current = dao.getPlayerStats() ?: LocalPlayerStats()
        val stickers = current.unlockedStickersCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (sticker.id in stickers) return false
        if (current.coins < costCoins) return false
        stickers.add(sticker.id)
        dao.upsertPlayerStats(
            current.copy(
                coins = current.coins - costCoins,
                unlockedStickersCsv = stickers.joinToString(",")
            )
        )
        syncProfileToCloud()
        return true
    }

    suspend fun purchaseTheme(theme: com.example.games.AppThemeOption): Boolean {
        val prefs = appPreferences ?: return false
        if (theme.id in prefs.state.value.unlockedThemes) {
            prefs.selectTheme(theme.id)
            return true
        }
        if (theme.costCoins > 0 && !spendCoins(theme.costCoins)) return false
        prefs.unlockAndSelectTheme(theme.id)
        return true
    }

    suspend fun purchaseTileSkin(skin: com.example.games.TileSkinOption): Boolean {
        val prefs = appPreferences ?: return false
        if (skin.id in prefs.state.value.unlockedTileSkins) {
            prefs.selectTileSkin(skin.id)
            return true
        }
        if (skin.costCoins > 0 && !spendCoins(skin.costCoins)) return false
        prefs.unlockAndSelectTileSkin(skin.id)
        return true
    }

    suspend fun purchaseAvatar(avatar: com.example.games.AvatarOption): Boolean {
        val prefs = appPreferences ?: return false
        if (avatar.id in prefs.state.value.unlockedAvatars) {
            prefs.selectAvatar(avatar.id)
            return true
        }
        if (avatar.costCoins > 0 && !spendCoins(avatar.costCoins)) return false
        prefs.unlockAndSelectAvatar(avatar.id)
        return true
    }

    suspend fun purchaseAppIcon(icon: com.example.games.AppIconOption): Boolean {
        val prefs = appPreferences ?: return false
        if (icon.id in prefs.state.value.unlockedAppIcons) {
            prefs.selectAppIcon(icon.id)
            LauncherIconManager.applyLauncherIcon(appContext, icon.id)
            return true
        }
        if (icon.costCoins > 0 && !spendCoins(icon.costCoins)) return false
        prefs.unlockAndSelectAppIcon(icon.id)
        LauncherIconManager.applyLauncherIcon(appContext, icon.id)
        return true
    }

    fun applyActiveTheme(themeId: String) {
        appPreferences?.selectTheme(themeId)
    }

    fun applyActiveTileSkin(skinId: String) {
        appPreferences?.selectTileSkin(skinId)
    }

    fun applyActiveAppIcon(iconId: String) {
        val prefs = appPreferences ?: return
        if (iconId !in prefs.state.value.unlockedAppIcons) return
        prefs.selectAppIcon(iconId)
        LauncherIconManager.applyLauncherIcon(appContext, iconId)
    }

    suspend fun claimDailyChallengeBonus(): Boolean {
        val prefs = appPreferences ?: return false
        val today = todayIso()
        if (prefs.state.value.dailyChallengeCompletedDate == today) return false
        val current = dao.getPlayerStats() ?: LocalPlayerStats()
        dao.upsertPlayerStats(
            current.copy(
                coins = current.coins + 75,
                xp = current.xp + 50,
                totalPoints = current.totalPoints + 120
            )
        )
        prefs.markDailyChallengeCompleted(today)
        syncProfileToCloud()
        return true
    }

    suspend fun consumeHintTokenOrCoins(): SpendFeedback {
        val prefs = appPreferences
        if (prefs != null && prefs.consumeHintToken()) {
            return SpendFeedback.UsedToken(prefs.inventory.value.hintTokens)
        }
        return if (spendCoins(CoinShopCatalog.INSTANT_HINT_COIN_COST)) {
            SpendFeedback.PaidCoins(CoinShopCatalog.INSTANT_HINT_COIN_COST)
        } else {
            SpendFeedback.InsufficientFunds
        }
    }

    suspend fun consumeTimeBoostOrCoins(): SpendFeedback {
        val prefs = appPreferences
        if (prefs != null && prefs.consumeTimeBoost()) {
            return SpendFeedback.UsedToken(prefs.inventory.value.timeBoosts)
        }
        return if (spendCoins(CoinShopCatalog.INSTANT_TIME_BOOST_COIN_COST)) {
            SpendFeedback.PaidCoins(CoinShopCatalog.INSTANT_TIME_BOOST_COIN_COST)
        } else {
            SpendFeedback.InsufficientFunds
        }
    }

    suspend fun claimDailyReward(): DailyClaimResult {
        val today = todayIso()
        val current = dao.getPlayerStats() ?: LocalPlayerStats()
        if (current.lastDailyClaimDate == today) {
            return DailyClaimResult(claimed = false, coinsEarned = 0, newStreakDays = current.streakDays)
        }
        val maxRecorded = appPreferences?.getMaxRecordedClaimDate().orEmpty()
        if (FairPlayGuard.isClockRolledBack(maxRecorded, today)) {
            return DailyClaimResult(
                claimed = false,
                coinsEarned = 0,
                newStreakDays = current.streakDays
            )
        }

        val gapDays = daysBetweenIso(current.lastDailyClaimDate, today)
        var freezeUsed = false
        var streakReset = false
        val newStreak = when {
            gapDays == null -> 1
            gapDays <= 1L -> current.streakDays + 1
            appPreferences?.consumeStreakFreeze() == true -> {
                freezeUsed = true
                current.streakDays + 1
            }
            else -> {
                streakReset = true
                1
            }
        }

        val bonusCoins = 50 + (newStreak.coerceAtMost(7) * 15)
        val bonusPoints = 100
        val badges = current.unlockedBadgesCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        val stickers = current.unlockedStickersCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        stickers.add("sticker_owl")
        stickers.add("sticker_chest")
        if (newStreak >= 3) badges.add("streak_3")
        if (newStreak >= 7) badges.add("streak_7")
        val updated = current.copy(
            coins = current.coins + bonusCoins,
            totalPoints = current.totalPoints + bonusPoints,
            xp = current.xp + 60,
            streakDays = newStreak,
            lastDailyClaimDate = today,
            unlockedBadgesCsv = badges.joinToString(","),
            unlockedStickersCsv = stickers.joinToString(",")
        )
        dao.upsertPlayerStats(updated)
        appPreferences?.setMaxRecordedClaimDate(today)
        syncProfileToCloud()
        return DailyClaimResult(
            claimed = true,
            coinsEarned = bonusCoins,
            streakFreezeUsed = freezeUsed,
            streakReset = streakReset,
            newStreakDays = newStreak
        )
    }

    suspend fun claimLuckySpin(slice: WheelSlice, isFree: Boolean): String? {
        val current = dao.getPlayerStats() ?: LocalPlayerStats()
        val spinCost = CoinShopCatalog.BONUS_SPIN_COIN_COST
        if (!isFree && current.coins < spinCost) return null
        val coinCost = if (isFree) 0 else spinCost
        val stickers = current.unlockedStickersCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        stickers.add("sticker_owl")

        var newlyUnlockedTitle: String? = null
        if (slice.unlockSticker) {
            val locked = GamificationCatalog.stickers.firstOrNull { it.id !in stickers }
            if (locked != null) {
                stickers.add(locked.id)
                newlyUnlockedTitle = locked.title
            }
        }
        val bonusForDupSticker = if (slice.unlockSticker && newlyUnlockedTitle == null) 75 else 0
        dao.upsertPlayerStats(
            current.copy(
                coins = (current.coins - coinCost + slice.coins + bonusForDupSticker).coerceAtLeast(0),
                xp = current.xp + slice.xp,
                lastSpinDate = if (isFree) todayIso() else current.lastSpinDate,
                unlockedStickersCsv = stickers.joinToString(",")
            )
        )
        syncProfileToCloud()
        return newlyUnlockedTitle
    }

    suspend fun claimDailyQuest(quest: DailyQuestDef): Boolean {
        resetDailyQuestsIfNewDay()
        val current = dao.getPlayerStats() ?: LocalPlayerStats()
        val claimed = current.dailyQuestClaimedCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (quest.id in claimed) return false
        claimed.add(quest.id)
        dao.upsertPlayerStats(
            current.copy(
                coins = current.coins + quest.rewardCoins,
                xp = current.xp + quest.rewardXp,
                dailyQuestClaimedCsv = claimed.joinToString(",")
            )
        )
        syncProfileToCloud()
        return true
    }

    suspend fun getCurrentLevel(): Int {
        val current = dao.getPlayerStats() ?: return 1
        return GamificationCatalog.levelForXp(current.xp)
    }

    suspend fun recordGameResult(
        game: GameDefinition,
        difficulty: Difficulty,
        rawScore: Int,
        won: Boolean,
        durationSeconds: Int,
        stageNumber: Int = 1,
        starsEarned: Int = if (won) 2 else 0
    ): GameFinishSummary {
        val safeStage = stageNumber.coerceIn(1, GameCatalog.STAGES_PER_GAME)
        val safeStars = if (won) starsEarned.coerceIn(1, 3) else 0
        val fpCheck = FairPlayGuard.validateResult(
            gameNumber = game.number,
            stageNumber = safeStage,
            mechanic = game.mechanic,
            difficulty = difficulty,
            rawScore = rawScore,
            durationSeconds = durationSeconds
        )
        if (fpCheck.blockedDuplicate) {
            val curLvl = getCurrentLevel()
            return GameFinishSummary(
                earnedScore = 0,
                earnedCoins = 0,
                earnedXp = 0,
                previousLevel = curLvl,
                newLevel = curLvl,
                newlyUnlockedStickers = emptyList(),
                newlyUnlockedBadges = emptyList(),
                doubleRewardsApplied = false,
                fairPlayNote = fpCheck.friendlyNote
            )
        }
        val earnedScore = fpCheck.sanitizedRawScore * difficulty.pointsMultiplier
        val safeDuration = fpCheck.sanitizedDurationSeconds
        val doubleApplied = appPreferences?.consumeDoubleRewardRound() == true
        val rewardMult = if (doubleApplied) 2 else 1
        val earnedCoins = (if (won) 20 + (difficulty.pointsMultiplier * 10) + (safeStars * 5) else 5) * rewardMult

        val prev = dao.getProgress(game.number)
        val updatedProgress = LocalGameProgress(
            gameNumber = game.number,
            bestScore = maxOf(prev?.bestScore ?: 0, earnedScore),
            timesPlayed = (prev?.timesPlayed ?: 0) + 1,
            wins = (prev?.wins ?: 0) + if (won) 1 else 0,
            bestDifficulty = difficulty.name,
            completed = (prev?.completed == true) || won,
            lastPlayedMs = System.currentTimeMillis()
        )
        dao.upsertProgress(updatedProgress)

        val prevStage = dao.getStageProgress(game.number, safeStage)
        dao.upsertStageProgress(
            LocalStageProgress(
                gameNumber = game.number,
                stageNumber = safeStage,
                bestScore = maxOf(prevStage?.bestScore ?: 0, earnedScore),
                stars = maxOf(prevStage?.stars ?: 0, safeStars),
                plays = (prevStage?.plays ?: 0) + 1,
                cleared = (prevStage?.cleared == true) || won,
                lastPlayedMs = System.currentTimeMillis()
            )
        )

        dao.insertMatch(
            LocalMatchHistory(
                gameNumber = game.number,
                gameTitle = "${game.title} • S$safeStage",
                difficulty = difficulty.name,
                score = earnedScore,
                won = won,
                durationSeconds = safeDuration
            )
        )

        val current = dao.getPlayerStats() ?: LocalPlayerStats()
        val newPoints = current.totalPoints + earnedScore
        val newWins = current.wins + if (won) 1 else 0
        val newPlays = current.gamesPlayed + 1
        val earnedXp = ((if (won) 55 + (safeStars * 25) else 20) * difficulty.pointsMultiplier) * rewardMult
        val prevLevel = GamificationCatalog.levelForXp(current.xp)
        val newXp = current.xp + earnedXp
        val newLevel = GamificationCatalog.levelForXp(newXp)
        val allProgress = dao.getAllProgressList()
        val distinctPlayed = allProgress.size
        val distinctCompleted = allProgress.count { it.completed }
        val clearedCategories = allProgress.filter { it.completed }
            .map { GameCatalog.byNumber(it.gameNumber).category }
            .toSet()
        val totalStagesCleared = dao.getTotalClearedStages()
        val totalStars = dao.getTotalStarsEarned()

        val prevBadges = current.unlockedBadgesCsv.split(",").filter { it.isNotBlank() }.toSet()
        val prevStickers = current.unlockedStickersCsv.split(",").filter { it.isNotBlank() }.toSet()
        val badges = prevBadges.toMutableSet()
        val stickers = prevStickers.toMutableSet()
        stickers.add("sticker_owl")
        if (newWins >= 1) stickers.add("sticker_flame")
        if (newLevel >= 2 || totalStagesCleared >= 3) stickers.add("sticker_rocket")
        if (newLevel >= 3 || totalStagesCleared >= 10) stickers.add("sticker_crown")
        if (game.number == 61) stickers.add("sticker_ai_spark")
        if (totalStars >= 10) stickers.add("sticker_emerald_star")
        if (newPlays >= 5) stickers.add("sticker_arena_shield")

        if (newWins >= 1) badges.add("first_win")
        if (newWins >= 5) badges.add("five_wins")
        if (newWins >= 20) badges.add("twenty_wins")
        if (newPlays >= 50) badges.add("played_50")
        if (distinctPlayed >= 10) badges.add("explorer_10")
        if (distinctCompleted >= 30) badges.add("explorer_30")
        if (clearedCategories.size >= 8) badges.add("all_categories")
        if (totalStagesCleared >= 10) badges.add("stages_10")
        if (totalStagesCleared >= 50) badges.add("stages_50")
        if (totalStagesCleared >= 100) badges.add("stages_100")
        if (totalStagesCleared >= 300) badges.add("stages_300")
        if (totalStars >= 25) badges.add("stars_25")
        if (totalStars >= 100) badges.add("stars_100")
        if (totalStars >= 300) badges.add("stars_300")
        if (newPoints >= 1000) badges.add("points_1000")
        if (newPoints >= 5000) badges.add("points_5000")
        if (game.number == 61) badges.add("ai_challenger")

        dao.upsertPlayerStats(
            current.copy(
                totalPoints = newPoints,
                coins = current.coins + earnedCoins,
                xp = newXp,
                gamesPlayed = newPlays,
                wins = newWins,
                unlockedBadgesCsv = badges.take(30).joinToString(","),
                unlockedStickersCsv = stickers.joinToString(",")
            )
        )

        val repo = cloudRepo
        if (repo != null && getFirebaseAuthOrNull()?.currentUser != null) {
            try {
                repo.recordGameResult(
                    gameNumber = game.number,
                    gameTitle = game.title,
                    difficulty = difficulty.name,
                    score = earnedScore,
                    won = won,
                    durationSeconds = durationSeconds
                )
                syncProfileToCloud()
            } catch (_: Exception) {
            }
        }
        val newStickerTitles = (stickers - prevStickers).mapNotNull { id ->
            GamificationCatalog.stickers.firstOrNull { it.id == id }?.title
        }
        val newBadgeTitles = (badges - prevBadges).mapNotNull { id ->
            GameCatalog.badges.firstOrNull { it.id == id }?.title
        }
        return GameFinishSummary(
            earnedScore = earnedScore,
            earnedCoins = earnedCoins,
            earnedXp = earnedXp,
            previousLevel = prevLevel,
            newLevel = newLevel,
            newlyUnlockedStickers = newStickerTitles,
            newlyUnlockedBadges = newBadgeTitles,
            doubleRewardsApplied = doubleApplied,
            fairPlayNote = fpCheck.friendlyNote
        )
    }

    suspend fun syncProfileToCloud(): Result<Unit> {
        val repo = cloudRepo ?: return Result.failure(IllegalStateException("Sign in with Google to sync to the cloud."))
        if (getFirebaseAuthOrNull()?.currentUser == null) {
            return Result.failure(IllegalStateException("Sign in with Google to sync to the cloud."))
        }
        val current = dao.getPlayerStats() ?: return Result.failure(IllegalStateException("No profile data yet."))
        return try {
            val completedCount = dao.getAllProgressList().count { it.completed }.coerceAtMost(90)
            val badges = current.unlockedBadgesCsv.split(",").filter { it.isNotBlank() }.take(30)
            repo.upsertProfileAndLeaderboard(
                displayName = current.displayName,
                totalPoints = current.totalPoints.toLong(),
                coins = current.coins.toLong(),
                streakDays = current.streakDays.toLong(),
                gamesPlayed = current.gamesPlayed.toLong(),
                wins = current.wins.toLong(),
                gamesCompleted = completedCount.toLong(),
                lastDailyClaimDate = current.lastDailyClaimDate,
                preferredDifficulty = current.preferredDifficulty,
                unlockedBadges = badges
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearMatchHistory() {
        dao.clearMatchHistory()
    }

    suspend fun exportProgressSummary(): String {
        val stats = dao.getPlayerStats() ?: LocalPlayerStats()
        val cleared = dao.getTotalClearedStages()
        val stars = dao.getTotalStarsEarned()
        val badges = stats.unlockedBadgesCsv.split(",").count { it.isNotBlank() }
        val stickers = stats.unlockedStickersCsv.split(",").count { it.isNotBlank() }
        val inv = appPreferences?.inventory?.value ?: PlayerInventoryState()
        return buildString {
            appendLine("WordVerse Progress Summary")
            appendLine("Player: ${stats.displayName}")
            appendLine("Level: ${GamificationCatalog.levelForXp(stats.xp)} (${GamificationCatalog.rankTitleForLevel(GamificationCatalog.levelForXp(stats.xp))})")
            appendLine("Points: ${stats.totalPoints}")
            appendLine("Coins: ${stats.coins}")
            appendLine("Streak: ${stats.streakDays} days")
            appendLine("Games Played / Wins: ${stats.gamesPlayed} / ${stats.wins}")
            appendLine("Stages Cleared: $cleared / ${GameCatalog.TOTAL_STAGES}")
            appendLine("Stars Earned: $stars / ${GameCatalog.MAX_TOTAL_STARS}")
            appendLine("Badges: $badges / ${GameCatalog.badges.size}")
            appendLine("3D Stickers: $stickers / ${GamificationCatalog.stickers.size}")
            appendLine("Backpack: ${inv.hintTokens} Hints, ${inv.timeBoosts} Time Boosts, ${inv.doubleRewardRounds} 2× Runs, ${inv.streakFreezes} Streak Freeze")
        }
    }

    suspend fun resetAllLocalProgress(defaultName: String? = null) {
        dao.clearMatchHistory()
        dao.clearAllStageProgress()
        dao.clearAllGameProgress()
        dao.clearPlayerStats()
        appPreferences?.resetInventoryToStarter()
        appPreferences?.setMaxRecordedClaimDate("")
        ensureInitialized(defaultName)
    }
}
