package com.example.games

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.*
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

enum class TournamentCadence(
    val id: String,
    val label: String,
    val badgeText: String,
    val rewardCoins: Int,
    val rewardXp: Int,
    val accent: Color,
    val container: Color
) {
    FLASH(
        id = "flash",
        label = "Flash Blitz",
        badgeText = "2H BLITZ",
        rewardCoins = 120,
        rewardXp = 80,
        accent = CoralError,
        container = CoralContainer
    ),
    DAILY(
        id = "daily",
        label = "Daily Cup",
        badgeText = "DAILY",
        rewardCoins = 220,
        rewardXp = 150,
        accent = CobaltPrimary,
        container = CobaltContainer
    ),
    WEEKLY(
        id = "weekly",
        label = "Weekly League",
        badgeText = "WEEKLY",
        rewardCoins = 420,
        rewardXp = 280,
        accent = AccentViolet,
        container = AccentVioletContainer
    ),
    CHAMPIONSHIP(
        id = "champ",
        label = "Grand Masters",
        badgeText = "SEASON CUP",
        rewardCoins = 750,
        rewardXp = 500,
        accent = MarigoldSecondary,
        container = MarigoldContainer
    )
}

data class TournamentEvent(
    val id: String,
    val title: String,
    val subtitle: String,
    val cadence: TournamentCadence,
    val game: GameDefinition,
    val stageNumber: Int,
    val endsAtEpochMs: Long,
    val rewardCoins: Int,
    val rewardXp: Int,
    val trophyTitle: String,
    @param:DrawableRes val thumbnailRes: Int,
    val isCustomRoom: Boolean = false,
    val roomCode: String = ""
)

/**
 * Deterministic, intelligent tournament generator so every player worldwide sees
 * synchronized rotating events (Flash, Daily, Weekly, Season Cup) without duplicates,
 * plus instant smart-generated private room codes for online head-to-head play.
 */
object TournamentCatalog {

    private val flashThemes = listOf(
        "Lightning Sprint" to "Fastest fingers take the crown before the clock drops.",
        "Turbo Tile Clash" to "Race other players in a crisp two-hour word dash.",
        "Spark Blitz Arena" to "Short high-adrenaline round with instant bonus coins.",
        "Pulse Rush Cup" to "Beat the room pace and lock in your highest combo."
    )

    private val dailyThemes = listOf(
        "Sunlit Lexicon Open" to "Today's global bracket across WordVerse players.",
        "Golden Quill Cup" to "Climb the daily board with sharp precision & streaks.",
        "Skyline Word Showdown" to "One shared challenge all day — highest score wins.",
        "Crown Jewel Qualifier" to "Rack up clean solves to earn today's champion chest."
    )

    private val weeklyThemes = listOf(
        "Royal Arcade League" to "Seven-day ladder rewarding mastery and consistency.",
        "Starlight Scholars Cup" to "Weekly multi-player division with huge coin payouts.",
        "Emerald Kingdom Open" to "Prove your range across tougher auto-scaled stages.",
        "Horizon Masters Series" to "Compete all week to claim the top podium spot."
    )

    private val seasonThemes = listOf(
        "Grand WordVerse Masters" to "Monthly pinnacle tournament for top word champions.",
        "Legend Sovereign Cup" to "High-stakes championship stage with diamond prestige.",
        "Mythic Lexicon Finals" to "The premier online arena event of the month."
    )

    private val competitivePool = listOf(
        51, 53, 54, 59, 60, 21, 22, 23, 24, 25,
        11, 12, 18, 3, 2, 1, 5, 15, 31, 61, 70, 72
    )

    private fun hashSeed(vararg parts: Int): Int {
        var h = 17
        for (p in parts) h = h * 31 + p
        return abs(h)
    }

    @DrawableRes
    fun thumbnailFor(cadence: TournamentCadence, game: GameDefinition): Int = when (cadence) {
        TournamentCadence.CHAMPIONSHIP -> R.drawable.img_arena_hero_thumb_1798365997552
        TournamentCadence.FLASH -> R.drawable.img_tourney_live_thumb_1798365997300
        TournamentCadence.DAILY -> when (game.category) {
            GameCategory.BRAIN -> R.drawable.game_3d_brain
            GameCategory.SPEED -> R.drawable.game_3d_speed
            GameCategory.ADVANCED -> R.drawable.game_3d_ai
            else -> R.drawable.img_daily_challenge_hero_1798365106573
        }
        TournamentCadence.WEEKLY -> when (game.category) {
            GameCategory.VOCAB -> R.drawable.game_3d_vocab
            GameCategory.CLASSIC -> R.drawable.game_3d_classic
            GameCategory.CREATIVE -> R.drawable.game_3d_creative
            else -> R.drawable.game_3d_arena
        }
    }

    fun generateLiveEvents(nowMs: Long = System.currentTimeMillis()): List<TournamentEvent> {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val weekOfYear = cal.get(Calendar.WEEK_OF_YEAR)
        val twoHourBucket = cal.get(Calendar.HOUR_OF_DAY) / 2

        val usedGames = mutableSetOf<Int>()
        fun pickDistinctGame(seed: Int): GameDefinition {
            val start = seed % competitivePool.size
            for (offset in competitivePool.indices) {
                val num = competitivePool[(start + offset) % competitivePool.size]
                if (usedGames.add(num)) return GameCatalog.byNumber(num)
            }
            return GameCatalog.byNumber(53)
        }

        // Flash ends at next even hour boundary
        val flashEnd = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            set(Calendar.HOUR_OF_DAY, ((twoHourBucket + 1) * 2))
        }.timeInMillis

        // Daily ends at local midnight
        val dailyEnd = Calendar.getInstance().apply {
            timeInMillis = nowMs
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        // Weekly ends next Monday midnight
        val weeklyEnd = Calendar.getInstance().apply {
            timeInMillis = nowMs
            val daysUntilMonday = ((Calendar.MONDAY - get(Calendar.DAY_OF_WEEK) + 7) % 7).let { if (it == 0) 7 else it }
            add(Calendar.DAY_OF_YEAR, daysUntilMonday)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        // Championship ends first of next month
        val monthEnd = Calendar.getInstance().apply {
            timeInMillis = nowMs
            add(Calendar.MONTH, 1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val flashSeed = hashSeed(year, dayOfYear, twoHourBucket, 11)
        val flashGame = pickDistinctGame(flashSeed)
        val (flashTitle, flashSub) = flashThemes[flashSeed % flashThemes.size]

        val dailySeed = hashSeed(year, dayOfYear, 23)
        val dailyGame = pickDistinctGame(dailySeed)
        val (dailyTitle, dailySub) = dailyThemes[dailySeed % dailyThemes.size]

        val weeklySeed = hashSeed(year, weekOfYear, 41)
        val weeklyGame = pickDistinctGame(weeklySeed)
        val (weeklyTitle, weeklySub) = weeklyThemes[weeklySeed % weeklyThemes.size]

        val seasonSeed = hashSeed(year, month, 79)
        val seasonGame = pickDistinctGame(seasonSeed)
        val (seasonTitle, seasonSub) = seasonThemes[seasonSeed % seasonThemes.size]

        return listOf(
            TournamentEvent(
                id = "flash_${year}_${dayOfYear}_${twoHourBucket}",
                title = flashTitle,
                subtitle = flashSub,
                cadence = TournamentCadence.FLASH,
                game = flashGame,
                stageNumber = 18 + (flashSeed % 28),
                endsAtEpochMs = flashEnd,
                rewardCoins = TournamentCadence.FLASH.rewardCoins,
                rewardXp = TournamentCadence.FLASH.rewardXp,
                trophyTitle = "Blitz Medalist",
                thumbnailRes = thumbnailFor(TournamentCadence.FLASH, flashGame)
            ),
            TournamentEvent(
                id = "daily_${year}_${dayOfYear}",
                title = dailyTitle,
                subtitle = dailySub,
                cadence = TournamentCadence.DAILY,
                game = dailyGame,
                stageNumber = 36 + (dailySeed % 29),
                endsAtEpochMs = dailyEnd,
                rewardCoins = TournamentCadence.DAILY.rewardCoins,
                rewardXp = TournamentCadence.DAILY.rewardXp,
                trophyTitle = "Daily Champion",
                thumbnailRes = thumbnailFor(TournamentCadence.DAILY, dailyGame)
            ),
            TournamentEvent(
                id = "weekly_${year}_w${weekOfYear}",
                title = weeklyTitle,
                subtitle = weeklySub,
                cadence = TournamentCadence.WEEKLY,
                game = weeklyGame,
                stageNumber = 55 + (weeklySeed % 28),
                endsAtEpochMs = weeklyEnd,
                rewardCoins = TournamentCadence.WEEKLY.rewardCoins,
                rewardXp = TournamentCadence.WEEKLY.rewardXp,
                trophyTitle = "League Victor",
                thumbnailRes = thumbnailFor(TournamentCadence.WEEKLY, weeklyGame)
            ),
            TournamentEvent(
                id = "season_${year}_m${month}",
                title = seasonTitle,
                subtitle = seasonSub,
                cadence = TournamentCadence.CHAMPIONSHIP,
                game = seasonGame,
                stageNumber = 75 + (seasonSeed % 24),
                endsAtEpochMs = monthEnd,
                rewardCoins = TournamentCadence.CHAMPIONSHIP.rewardCoins,
                rewardXp = TournamentCadence.CHAMPIONSHIP.rewardXp,
                trophyTitle = "Season Sovereign",
                thumbnailRes = thumbnailFor(TournamentCadence.CHAMPIONSHIP, seasonGame)
            )
        )
    }

    /**
     * Generates a friendly shareable 6-char room code (e.g. "W7K9P2") and deterministic event
     * so anyone entering the same code online joins the exact same game, stage, and Firestore board.
     */
    fun generateRoomCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val now = System.nanoTime()
        return buildString(6) {
            var v = abs(now)
            repeat(6) {
                append(alphabet[(v % alphabet.length).toInt()])
                v = v / alphabet.length + (it * 7 + 13)
            }
        }
    }

    fun normalizeRoomCode(raw: String): String =
        raw.uppercase(Locale.US).filter { it in 'A'..'Z' || it in '0'..'9' }.take(8)

    fun eventForRoomCode(rawCode: String): TournamentEvent? {
        val code = normalizeRoomCode(rawCode)
        if (code.length < 4) return null
        val seed = abs(code.hashCode())
        val game = GameCatalog.byNumber(competitivePool[seed % competitivePool.size])
        val stage = 20 + (seed % 56)
        val (themeTitle, themeSub) = flashThemes[seed % flashThemes.size]
        val endMs = System.currentTimeMillis() + 24L * 60L * 60L * 1000L
        return TournamentEvent(
            id = "room_$code",
            title = "Room $code • $themeTitle",
            subtitle = "Private online tournament • $themeSub",
            cadence = TournamentCadence.FLASH,
            game = game,
            stageNumber = stage,
            endsAtEpochMs = endMs,
            rewardCoins = 160,
            rewardXp = 100,
            trophyTitle = "Room Winner",
            thumbnailRes = R.drawable.img_tourney_live_thumb_1798365997300,
            isCustomRoom = true,
            roomCode = code
        )
    }

    fun formatCountdown(endsAtEpochMs: Long, nowMs: Long = System.currentTimeMillis()): String {
        val diffSec = ((endsAtEpochMs - nowMs) / 1000L).coerceAtLeast(0L)
        val days = diffSec / 86_400L
        val hours = (diffSec % 86_400L) / 3600L
        val mins = (diffSec % 3600L) / 60L
        val secs = diffSec % 60L
        return when {
            days > 0L -> "${days}d ${hours}h"
            else -> "%02d:%02d:%02d".format(Locale.US, hours, mins, secs)
        }
    }
}
