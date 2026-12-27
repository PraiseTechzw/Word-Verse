package com.example.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val avatarInitial: String = "P",
    val totalPoints: Long = 0L,
    val coins: Long = 100L,
    val streakDays: Long = 1L,
    val gamesPlayed: Long = 0L,
    val wins: Long = 0L,
    val lastDailyClaimDate: String = "",
    val preferredDifficulty: String = "BEGINNER",
    val unlockedBadges: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudGameProgress(
    @DocumentId val id: String = "",
    val gameNumber: Long = 1L,
    val bestScore: Long = 0L,
    val timesPlayed: Long = 0L,
    val wins: Long = 0L,
    val bestDifficulty: String = "BEGINNER",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudMatchRecord(
    @DocumentId val id: String = "",
    val gameNumber: Long = 1L,
    val gameTitle: String = "",
    val difficulty: String = "BEGINNER",
    val score: Long = 0L,
    val won: Boolean = false,
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudLeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val avatarInitial: String = "P",
    val totalPoints: Long = 0L,
    val wins: Long = 0L,
    val streakDays: Long = 0L,
    val gamesCompleted: Long = 0L,
    val visible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudTournamentEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val tournamentId: String = "",
    val displayName: String = "Player",
    val avatarInitial: String = "P",
    val bestScore: Long = 0L,
    val runs: Long = 1L,
    val wins: Long = 0L,
    val gameNumber: Long = 1L,
    val visible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
