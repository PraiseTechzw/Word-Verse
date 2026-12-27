package com.example.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudGameRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeProfile(userId: String): Flow<CloudUserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(): Flow<List<CloudLeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboards"
        emitAll(
            db.collection("leaderboards")
                .whereEqualTo("visible", true)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CloudLeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.totalPoints }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeProgress(userId: String): Flow<List<CloudGameProgress>> = flow {
        val path = "users/$userId/progress"
        emitAll(
            db.collection("users").document(userId).collection("progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CloudGameProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertProfileAndLeaderboard(
        displayName: String,
        totalPoints: Long,
        coins: Long,
        streakDays: Long,
        gamesPlayed: Long,
        wins: Long,
        gamesCompleted: Long,
        lastDailyClaimDate: String,
        preferredDifficulty: String,
        unlockedBadges: List<String>
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeName = displayName.trim().ifBlank { "Word Player" }.take(40)
        val initial = safeName.first().uppercaseChar().toString()
        val safeDiff = if (preferredDifficulty in listOf("BEGINNER", "INTERMEDIATE", "EXPERT")) preferredDifficulty else "BEGINNER"
        val safeBadges = unlockedBadges.distinct().take(30)
        val userRef = db.collection("users").document(uid)
        val lbRef = db.collection("leaderboards").document(uid)

        return try {
            val existingUser = userRef.get().await()
            if (!existingUser.exists()) {
                val createMap = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "avatarInitial" to initial,
                    "totalPoints" to totalPoints.coerceIn(0L, 100_000_000L),
                    "coins" to coins.coerceIn(0L, 10_000_000L),
                    "streakDays" to streakDays.coerceIn(0L, 10_000L),
                    "gamesPlayed" to gamesPlayed.coerceIn(0L, 1_000_000L),
                    "wins" to wins.coerceIn(0L, 1_000_000L),
                    "lastDailyClaimDate" to lastDailyClaimDate.take(20),
                    "preferredDifficulty" to safeDiff,
                    "unlockedBadges" to safeBadges,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(createMap).await()
            } else {
                val updateMap = mapOf(
                    "displayName" to safeName,
                    "avatarInitial" to initial,
                    "totalPoints" to totalPoints.coerceIn(0L, 100_000_000L),
                    "coins" to coins.coerceIn(0L, 10_000_000L),
                    "streakDays" to streakDays.coerceIn(0L, 10_000L),
                    "gamesPlayed" to gamesPlayed.coerceIn(0L, 1_000_000L),
                    "wins" to wins.coerceIn(0L, 1_000_000L),
                    "lastDailyClaimDate" to lastDailyClaimDate.take(20),
                    "preferredDifficulty" to safeDiff,
                    "unlockedBadges" to safeBadges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.update(updateMap).await()
            }

            val existingLb = lbRef.get().await()
            if (!existingLb.exists()) {
                lbRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "avatarInitial" to initial,
                        "totalPoints" to totalPoints.coerceIn(0L, 100_000_000L),
                        "wins" to wins.coerceIn(0L, 1_000_000L),
                        "streakDays" to streakDays.coerceIn(0L, 10_000L),
                        "gamesCompleted" to gamesCompleted.coerceIn(0L, 90L),
                        "visible" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                lbRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "avatarInitial" to initial,
                        "totalPoints" to totalPoints.coerceIn(0L, 100_000_000L),
                        "wins" to wins.coerceIn(0L, 1_000_000L),
                        "streakDays" to streakDays.coerceIn(0L, 10_000L),
                        "gamesCompleted" to gamesCompleted.coerceIn(0L, 90L),
                        "visible" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordGameResult(
        gameNumber: Int,
        gameTitle: String,
        difficulty: String,
        score: Int,
        won: Boolean,
        durationSeconds: Int
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeGameNum = gameNumber.coerceIn(1, 90)
        val safeDiff = if (difficulty in listOf("BEGINNER", "INTERMEDIATE", "EXPERT")) difficulty else "BEGINNER"
        val progressRef = db.collection("users").document(uid)
            .collection("progress").document("game_$safeGameNum")
        val matchRef = db.collection("users").document(uid)
            .collection("matches").document()

        return try {
            val snap = progressRef.get().await()
            if (!snap.exists()) {
                progressRef.set(
                    mapOf(
                        "gameNumber" to safeGameNum.toLong(),
                        "bestScore" to score.coerceAtLeast(0).toLong(),
                        "timesPlayed" to 1L,
                        "wins" to if (won) 1L else 0L,
                        "bestDifficulty" to safeDiff,
                        "completed" to won,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val prevBest = snap.getLong("bestScore") ?: 0L
                val prevPlays = snap.getLong("timesPlayed") ?: 0L
                val prevWins = snap.getLong("wins") ?: 0L
                val prevCompleted = snap.getBoolean("completed") ?: false
                progressRef.update(
                    mapOf(
                        "bestScore" to maxOf(prevBest, score.coerceAtLeast(0).toLong()),
                        "timesPlayed" to prevPlays + 1L,
                        "wins" to prevWins + if (won) 1L else 0L,
                        "bestDifficulty" to safeDiff,
                        "completed" to (prevCompleted || won),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            matchRef.set(
                mapOf(
                    "gameNumber" to safeGameNum.toLong(),
                    "gameTitle" to gameTitle.trim().ifBlank { "Word Game" }.take(80),
                    "difficulty" to safeDiff,
                    "score" to score.coerceIn(0, 1_000_000).toLong(),
                    "won" to won,
                    "durationSeconds" to durationSeconds.coerceIn(0, 86_400).toLong(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, progressRef.path)
            Result.failure(e)
        }
    }

    fun observeTournamentStandings(tournamentId: String): Flow<List<CloudTournamentEntry>> = flow {
        val uid = requireUserId()
        val safeTid = tournamentId.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(128)
        if (safeTid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "tournaments/$safeTid/entries"
        emitAll(
            db.collection("tournaments").document(safeTid)
                .collection("entries")
                .whereEqualTo("visible", true)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudTournamentEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<CloudTournamentEntry> { it.bestScore }
                            .thenByDescending { it.wins }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun submitTournamentScore(
        tournamentId: String,
        displayName: String,
        gameNumber: Int,
        score: Int,
        won: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeTid = tournamentId.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(128)
        if (safeTid.isBlank()) return Result.failure(IllegalArgumentException("Invalid tournament ID"))
        val safeName = displayName.trim().ifBlank { "Word Player" }.take(40)
        val initial = safeName.first().uppercaseChar().toString()
        val safeGameNum = gameNumber.coerceIn(1, 90).toLong()
        val safeScore = score.coerceIn(0, 10_000_000).toLong()
        val entryRef = db.collection("tournaments").document(safeTid).collection("entries").document(uid)

        return try {
            val snap = entryRef.get().await()
            if (!snap.exists()) {
                entryRef.set(
                    mapOf(
                        "userId" to uid,
                        "tournamentId" to safeTid,
                        "displayName" to safeName,
                        "avatarInitial" to initial,
                        "bestScore" to safeScore,
                        "runs" to 1L,
                        "wins" to if (won) 1L else 0L,
                        "gameNumber" to safeGameNum,
                        "visible" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val prevBest = snap.getLong("bestScore") ?: 0L
                val prevRuns = (snap.getLong("runs") ?: 0L).coerceIn(1L, 9_999L)
                val prevWins = (snap.getLong("wins") ?: 0L).coerceIn(0L, 9_999L)
                entryRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "avatarInitial" to initial,
                        "bestScore" to maxOf(prevBest, safeScore),
                        "runs" to prevRuns + 1L,
                        "wins" to prevWins + if (won) 1L else 0L,
                        "gameNumber" to safeGameNum,
                        "visible" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, entryRef.path)
            Result.failure(e)
        }
    }
}
