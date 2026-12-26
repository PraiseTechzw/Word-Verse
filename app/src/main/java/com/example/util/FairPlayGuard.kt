package com.example.util

import android.os.SystemClock
import com.example.games.Difficulty
import com.example.games.GameMechanic
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.max

data class FairPlayCheckResult(
    val sanitizedRawScore: Int,
    val sanitizedDurationSeconds: Int,
    val adjusted: Boolean,
    val blockedDuplicate: Boolean = false,
    val friendlyNote: String? = null
)

/**
 * Lightweight, user-friendly anti-cheat & integrity guard.
 * Protects global leaderboards and daily rewards from accidental double-taps,
 * backward device clocks, and abnormal score spikes without penalizing honest play.
 */
object FairPlayGuard {
    private const val MIN_SUBMIT_INTERVAL_MS = 900L

    @Volatile
    private var lastSubmitRealtimeMs: Long = 0L

    @Volatile
    private var lastSubmitKey: String = ""

    fun maxRealisticRawScore(mechanic: GameMechanic, difficulty: Difficulty): Int {
        val base = when (mechanic) {
            GameMechanic.WORDLE -> 600
            GameMechanic.SCRAMBLE -> 1200
            GameMechanic.WORD_SEARCH -> 1800
            GameMechanic.WORD_HUNT_WHEEL -> 2400
            GameMechanic.QUIZ_CHOICE -> 1500
            GameMechanic.MATCH_PAIRS -> 1200
            GameMechanic.WORD_CONNECTIONS -> 1200
            GameMechanic.HANGMAN_MISSING -> 1200
            GameMechanic.CROSSWORD -> 1500
            GameMechanic.CIPHER_DECODE -> 1200
            GameMechanic.FAST_TYPE -> 2200
            GameMechanic.WORD_CHAIN_LADDER -> 1500
            GameMechanic.SENTENCE_STORY -> 1500
            GameMechanic.AI_MASTER -> 1500
        }
        return base + (difficulty.pointsMultiplier * 300)
    }

    fun validateResult(
        gameNumber: Int,
        stageNumber: Int,
        mechanic: GameMechanic,
        difficulty: Difficulty,
        rawScore: Int,
        durationSeconds: Int
    ): FairPlayCheckResult {
        val now = SystemClock.elapsedRealtime()
        val key = "$gameNumber:$stageNumber:$rawScore"
        if (key == lastSubmitKey && (now - lastSubmitRealtimeMs) in 0L..MIN_SUBMIT_INTERVAL_MS) {
            return FairPlayCheckResult(
                sanitizedRawScore = rawScore.coerceAtLeast(0),
                sanitizedDurationSeconds = max(1, durationSeconds),
                adjusted = true,
                blockedDuplicate = true,
                friendlyNote = "Duplicate submission skipped to keep rewards balanced."
            )
        }
        lastSubmitRealtimeMs = now
        lastSubmitKey = key

        val ceiling = maxRealisticRawScore(mechanic, difficulty)
        val clampedScore = rawScore.coerceIn(0, ceiling)
        val clampedDuration = durationSeconds.coerceIn(1, 3600)
        val scoreAdjusted = clampedScore != rawScore.coerceAtLeast(0)

        return FairPlayCheckResult(
            sanitizedRawScore = clampedScore,
            sanitizedDurationSeconds = clampedDuration,
            adjusted = scoreAdjusted,
            blockedDuplicate = false,
            friendlyNote = if (scoreAdjusted) {
                "Fair Play Check adjusted your score to keep global rankings fair."
            } else null
        )
    }

    fun isClockRolledBack(previousClaimIso: String, candidateTodayIso: String): Boolean {
        if (previousClaimIso.isBlank() || candidateTodayIso.isBlank()) return false
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val prev = fmt.parse(previousClaimIso) ?: return false
            val curr = fmt.parse(candidateTodayIso) ?: return false
            curr.before(prev)
        } catch (_: Exception) {
            false
        }
    }
}
