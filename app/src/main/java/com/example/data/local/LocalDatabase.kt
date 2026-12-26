package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "local_game_progress")
data class LocalGameProgress(
    @PrimaryKey val gameNumber: Int,
    val bestScore: Int = 0,
    val timesPlayed: Int = 0,
    val wins: Int = 0,
    val bestDifficulty: String = "BEGINNER",
    val completed: Boolean = false,
    val lastPlayedMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_player_stats")
data class LocalPlayerStats(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Word Explorer",
    val totalPoints: Int = 0,
    val coins: Int = 120,
    val streakDays: Int = 1,
    val gamesPlayed: Int = 0,
    val wins: Int = 0,
    val lastDailyClaimDate: String = "",
    val preferredDifficulty: String = "BEGINNER",
    val darkMode: Boolean = false,
    val soundEnabled: Boolean = true,
    val unlockedBadgesCsv: String = "welcome",
    val xp: Int = 0,
    val lastSpinDate: String = "",
    val unlockedStickersCsv: String = "sticker_owl",
    val dailyQuestClaimedCsv: String = ""
)

@Entity(
    tableName = "local_stage_progress",
    primaryKeys = ["gameNumber", "stageNumber"]
)
data class LocalStageProgress(
    val gameNumber: Int,
    val stageNumber: Int,
    val bestScore: Int = 0,
    val stars: Int = 0,
    val plays: Int = 0,
    val cleared: Boolean = false,
    val lastPlayedMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_match_history")
data class LocalMatchHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val gameNumber: Int,
    val gameTitle: String,
    val difficulty: String,
    val score: Int,
    val won: Boolean,
    val durationSeconds: Int,
    val playedAtMs: Long = System.currentTimeMillis()
)

@Dao
interface WordVerseDao {
    @Query("SELECT * FROM local_game_progress ORDER BY gameNumber ASC")
    fun observeAllProgress(): Flow<List<LocalGameProgress>>

    @Query("SELECT * FROM local_game_progress")
    suspend fun getAllProgressList(): List<LocalGameProgress>

    @Query("SELECT * FROM local_game_progress WHERE gameNumber = :gameNumber LIMIT 1")
    suspend fun getProgress(gameNumber: Int): LocalGameProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: LocalGameProgress)

    @Query("SELECT * FROM local_stage_progress ORDER BY gameNumber ASC, stageNumber ASC")
    fun observeAllStageProgress(): Flow<List<LocalStageProgress>>

    @Query("SELECT * FROM local_stage_progress WHERE gameNumber = :gameNumber AND stageNumber = :stageNumber LIMIT 1")
    suspend fun getStageProgress(gameNumber: Int, stageNumber: Int): LocalStageProgress?

    @Query("SELECT COUNT(*) FROM local_stage_progress WHERE cleared = 1")
    suspend fun getTotalClearedStages(): Int

    @Query("SELECT COALESCE(SUM(stars), 0) FROM local_stage_progress")
    suspend fun getTotalStarsEarned(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStageProgress(stage: LocalStageProgress)

    @Query("SELECT * FROM local_player_stats WHERE id = 1 LIMIT 1")
    fun observePlayerStats(): Flow<LocalPlayerStats?>

    @Query("SELECT * FROM local_player_stats WHERE id = 1 LIMIT 1")
    suspend fun getPlayerStats(): LocalPlayerStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayerStats(stats: LocalPlayerStats)

    @Query("SELECT * FROM local_match_history ORDER BY playedAtMs DESC LIMIT 40")
    fun observeRecentMatches(): Flow<List<LocalMatchHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: LocalMatchHistory)

    @Query("DELETE FROM local_match_history")
    suspend fun clearMatchHistory()

    @Query("DELETE FROM local_game_progress")
    suspend fun clearAllGameProgress()

    @Query("DELETE FROM local_stage_progress")
    suspend fun clearAllStageProgress()

    @Query("DELETE FROM local_player_stats")
    suspend fun clearPlayerStats()
}

@Database(
    entities = [
        LocalGameProgress::class,
        LocalStageProgress::class,
        LocalPlayerStats::class,
        LocalMatchHistory::class
    ],
    version = 3,
    exportSchema = false
)
abstract class WordVerseDatabase : RoomDatabase() {
    abstract fun dao(): WordVerseDao

    companion object {
        @Volatile
        private var INSTANCE: WordVerseDatabase? = null

        fun getInstance(context: Context): WordVerseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WordVerseDatabase::class.java,
                    "wordverse_local.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
