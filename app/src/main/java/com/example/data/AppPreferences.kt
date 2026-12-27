package com.example.data

import android.content.Context
import com.example.util.SoundFeedback
import com.example.util.UpdateChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ExtraSettingsState(
    val hapticsEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val dailyRemindersEnabled: Boolean = true,
    val helpfulHintsEnabled: Boolean = true,
    val confirmExitGame: Boolean = true,
    val autoCheckUpdates: Boolean = true,
    val updateChannel: UpdateChannel = UpdateChannel.STABLE,
    val updateRepoSlug: String = "",
    val lastUpdateCheckMs: Long = 0L,
    val userRatingStars: Int = 0,
    val activeThemeId: String = "classic",
    val unlockedThemes: Set<String> = setOf("classic"),
    val activeTileSkinId: String = "classic",
    val unlockedTileSkins: Set<String> = setOf("classic"),
    val activeAvatarId: String = "initial",
    val unlockedAvatars: Set<String> = setOf("initial"),
    val activeAppIconId: String = "classic",
    val unlockedAppIcons: Set<String> = setOf("classic"),
    val dailyChallengeCompletedDate: String = "",
    val onboardingCompleted: Boolean = false
)

data class PlayerInventoryState(
    val hintTokens: Int = 3,
    val timeBoosts: Int = 2,
    val doubleRewardRounds: Int = 0,
    val streakFreezes: Int = 1
)

class AppPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(readState())
    val state: StateFlow<ExtraSettingsState> = _state.asStateFlow()

    private val _inventory = MutableStateFlow(readInventory())
    val inventory: StateFlow<PlayerInventoryState> = _inventory.asStateFlow()

    init {
        SoundFeedback.setHapticsEnabled(_state.value.hapticsEnabled)
    }

    private fun readState() = ExtraSettingsState(
        hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
        animationsEnabled = prefs.getBoolean(KEY_ANIMATIONS, true),
        dailyRemindersEnabled = prefs.getBoolean(KEY_REMINDERS, true),
        helpfulHintsEnabled = prefs.getBoolean(KEY_HINTS, true),
        confirmExitGame = prefs.getBoolean(KEY_CONFIRM_EXIT, true),
        autoCheckUpdates = prefs.getBoolean(KEY_AUTO_UPDATES, true),
        updateChannel = UpdateChannel.entries.firstOrNull {
            it.name == prefs.getString(KEY_UPDATE_CHANNEL, UpdateChannel.STABLE.name)
        } ?: UpdateChannel.STABLE,
        updateRepoSlug = prefs.getString(KEY_UPDATE_REPO_SLUG, "") ?: "",
        lastUpdateCheckMs = prefs.getLong(KEY_LAST_UPDATE_CHECK, 0L),
        userRatingStars = prefs.getInt(KEY_USER_RATING, 0).coerceIn(0, 5),
        activeThemeId = prefs.getString(KEY_ACTIVE_THEME, "classic") ?: "classic",
        unlockedThemes = parseCsvSet(prefs.getString(KEY_UNLOCKED_THEMES, "classic"), "classic"),
        activeTileSkinId = prefs.getString(KEY_ACTIVE_TILE_SKIN, "classic") ?: "classic",
        unlockedTileSkins = parseCsvSet(prefs.getString(KEY_UNLOCKED_TILE_SKINS, "classic"), "classic"),
        activeAvatarId = prefs.getString(KEY_ACTIVE_AVATAR, "initial") ?: "initial",
        unlockedAvatars = parseCsvSet(prefs.getString(KEY_UNLOCKED_AVATARS, "initial"), "initial"),
        activeAppIconId = prefs.getString(KEY_ACTIVE_APP_ICON, "classic") ?: "classic",
        unlockedAppIcons = parseCsvSet(prefs.getString(KEY_UNLOCKED_APP_ICONS, "classic"), "classic"),
        dailyChallengeCompletedDate = prefs.getString(KEY_DAILY_CHALLENGE_DATE, "") ?: "",
        onboardingCompleted = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
    )

    private fun parseCsvSet(raw: String?, fallback: String): Set<String> {
        val parsed = raw.orEmpty().split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableSet()
        parsed.add(fallback)
        return parsed
    }

    private fun readInventory() = PlayerInventoryState(
        hintTokens = prefs.getInt(KEY_HINT_TOKENS, 3).coerceAtLeast(0),
        timeBoosts = prefs.getInt(KEY_TIME_BOOSTS, 2).coerceAtLeast(0),
        doubleRewardRounds = prefs.getInt(KEY_DOUBLE_REWARDS, 0).coerceAtLeast(0),
        streakFreezes = prefs.getInt(KEY_STREAK_FREEZES, 1).coerceAtLeast(0)
    )

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS, enabled).apply()
        SoundFeedback.setHapticsEnabled(enabled)
        _state.value = readState()
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ANIMATIONS, enabled).apply()
        _state.value = readState()
    }

    fun setDailyRemindersEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REMINDERS, enabled).apply()
        _state.value = readState()
    }

    fun setHelpfulHintsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HINTS, enabled).apply()
        _state.value = readState()
    }

    fun setConfirmExitGame(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_CONFIRM_EXIT, enabled).apply()
        _state.value = readState()
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_UPDATES, enabled).apply()
        _state.value = readState()
    }

    fun setUpdateChannel(channel: UpdateChannel) {
        prefs.edit().putString(KEY_UPDATE_CHANNEL, channel.name).apply()
        _state.value = readState()
    }

    fun setUpdateRepoSlug(slug: String) {
        prefs.edit().putString(KEY_UPDATE_REPO_SLUG, slug.trim()).apply()
        _state.value = readState()
    }

    fun setLastUpdateCheckMs(timeMs: Long) {
        prefs.edit().putLong(KEY_LAST_UPDATE_CHECK, timeMs).apply()
        _state.value = readState()
    }

    fun setUserRatingStars(stars: Int) {
        prefs.edit().putInt(KEY_USER_RATING, stars.coerceIn(0, 5)).apply()
        _state.value = readState()
    }

    fun getLastQuestResetDate(): String = prefs.getString(KEY_LAST_QUEST_RESET_DATE, "") ?: ""

    fun setLastQuestResetDate(dateIso: String) {
        prefs.edit().putString(KEY_LAST_QUEST_RESET_DATE, dateIso).apply()
    }

    fun getMaxRecordedClaimDate(): String = prefs.getString(KEY_MAX_CLAIM_DATE, "") ?: ""

    fun setMaxRecordedClaimDate(dateIso: String) {
        prefs.edit().putString(KEY_MAX_CLAIM_DATE, dateIso).apply()
    }

    fun unlockAndSelectTheme(themeId: String) {
        val next = readState().unlockedThemes + themeId
        prefs.edit()
            .putString(KEY_UNLOCKED_THEMES, next.joinToString(","))
            .putString(KEY_ACTIVE_THEME, themeId)
            .apply()
        _state.value = readState()
    }

    fun selectTheme(themeId: String) {
        if (themeId !in readState().unlockedThemes) return
        prefs.edit().putString(KEY_ACTIVE_THEME, themeId).apply()
        _state.value = readState()
    }

    fun unlockAndSelectTileSkin(skinId: String) {
        val next = readState().unlockedTileSkins + skinId
        prefs.edit()
            .putString(KEY_UNLOCKED_TILE_SKINS, next.joinToString(","))
            .putString(KEY_ACTIVE_TILE_SKIN, skinId)
            .apply()
        _state.value = readState()
    }

    fun selectTileSkin(skinId: String) {
        if (skinId !in readState().unlockedTileSkins) return
        prefs.edit().putString(KEY_ACTIVE_TILE_SKIN, skinId).apply()
        _state.value = readState()
    }

    fun unlockAndSelectAvatar(avatarId: String) {
        val next = readState().unlockedAvatars + avatarId
        prefs.edit()
            .putString(KEY_UNLOCKED_AVATARS, next.joinToString(","))
            .putString(KEY_ACTIVE_AVATAR, avatarId)
            .apply()
        _state.value = readState()
    }

    fun selectAvatar(avatarId: String) {
        if (avatarId !in readState().unlockedAvatars) return
        prefs.edit().putString(KEY_ACTIVE_AVATAR, avatarId).apply()
        _state.value = readState()
    }

    fun unlockAndSelectAppIcon(iconId: String) {
        val next = readState().unlockedAppIcons + iconId
        prefs.edit()
            .putString(KEY_UNLOCKED_APP_ICONS, next.joinToString(","))
            .putString(KEY_ACTIVE_APP_ICON, iconId)
            .apply()
        _state.value = readState()
    }

    fun selectAppIcon(iconId: String) {
        if (iconId !in readState().unlockedAppIcons) return
        prefs.edit().putString(KEY_ACTIVE_APP_ICON, iconId).apply()
        _state.value = readState()
    }

    fun markDailyChallengeCompleted(dateIso: String) {
        prefs.edit().putString(KEY_DAILY_CHALLENGE_DATE, dateIso).apply()
        _state.value = readState()
    }

    fun setOnboardingCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, completed).apply()
        _state.value = readState()
    }

    fun resetInventoryToStarter() {
        prefs.edit()
            .putInt(KEY_HINT_TOKENS, 3)
            .putInt(KEY_TIME_BOOSTS, 2)
            .putInt(KEY_DOUBLE_REWARDS, 0)
            .putInt(KEY_STREAK_FREEZES, 1)
            .putString(KEY_LAST_QUEST_RESET_DATE, "")
            .apply()
        _inventory.value = readInventory()
    }

    fun addHintTokens(amount: Int) {
        val next = (readInventory().hintTokens + amount).coerceAtLeast(0)
        prefs.edit().putInt(KEY_HINT_TOKENS, next).apply()
        _inventory.value = readInventory()
    }

    fun consumeHintToken(): Boolean {
        val cur = readInventory().hintTokens
        if (cur <= 0) return false
        prefs.edit().putInt(KEY_HINT_TOKENS, cur - 1).apply()
        _inventory.value = readInventory()
        return true
    }

    fun addTimeBoosts(amount: Int) {
        val next = (readInventory().timeBoosts + amount).coerceAtLeast(0)
        prefs.edit().putInt(KEY_TIME_BOOSTS, next).apply()
        _inventory.value = readInventory()
    }

    fun consumeTimeBoost(): Boolean {
        val cur = readInventory().timeBoosts
        if (cur <= 0) return false
        prefs.edit().putInt(KEY_TIME_BOOSTS, cur - 1).apply()
        _inventory.value = readInventory()
        return true
    }

    fun addDoubleRewardRounds(amount: Int) {
        val next = (readInventory().doubleRewardRounds + amount).coerceAtLeast(0)
        prefs.edit().putInt(KEY_DOUBLE_REWARDS, next).apply()
        _inventory.value = readInventory()
    }

    fun consumeDoubleRewardRound(): Boolean {
        val cur = readInventory().doubleRewardRounds
        if (cur <= 0) return false
        prefs.edit().putInt(KEY_DOUBLE_REWARDS, cur - 1).apply()
        _inventory.value = readInventory()
        return true
    }

    fun addStreakFreezes(amount: Int) {
        val next = (readInventory().streakFreezes + amount).coerceAtLeast(0)
        prefs.edit().putInt(KEY_STREAK_FREEZES, next).apply()
        _inventory.value = readInventory()
    }

    fun consumeStreakFreeze(): Boolean {
        val cur = readInventory().streakFreezes
        if (cur <= 0) return false
        prefs.edit().putInt(KEY_STREAK_FREEZES, cur - 1).apply()
        _inventory.value = readInventory()
        return true
    }

    private companion object {
        const val PREFS_NAME = "wordverse_settings_prefs"
        const val KEY_HAPTICS = "haptics_enabled"
        const val KEY_ANIMATIONS = "animations_enabled"
        const val KEY_REMINDERS = "daily_reminders_enabled"
        const val KEY_HINTS = "helpful_hints_enabled"
        const val KEY_CONFIRM_EXIT = "confirm_exit_game"
        const val KEY_AUTO_UPDATES = "auto_check_updates"
        const val KEY_UPDATE_CHANNEL = "update_channel"
        const val KEY_UPDATE_REPO_SLUG = "update_repo_slug"
        const val KEY_LAST_UPDATE_CHECK = "last_update_check_ms"
        const val KEY_USER_RATING = "user_rating_stars"
        const val KEY_LAST_QUEST_RESET_DATE = "last_quest_reset_date"
        const val KEY_MAX_CLAIM_DATE = "max_recorded_claim_date"
        const val KEY_HINT_TOKENS = "inv_hint_tokens"
        const val KEY_TIME_BOOSTS = "inv_time_boosts"
        const val KEY_DOUBLE_REWARDS = "inv_double_rewards"
        const val KEY_STREAK_FREEZES = "inv_streak_freezes"
        const val KEY_ACTIVE_THEME = "active_theme_id"
        const val KEY_UNLOCKED_THEMES = "unlocked_themes_csv"
        const val KEY_ACTIVE_TILE_SKIN = "active_tile_skin_id"
        const val KEY_UNLOCKED_TILE_SKINS = "unlocked_tile_skins_csv"
        const val KEY_ACTIVE_AVATAR = "active_avatar_id"
        const val KEY_UNLOCKED_AVATARS = "unlocked_avatars_csv"
        const val KEY_ACTIVE_APP_ICON = "active_app_icon_id"
        const val KEY_UNLOCKED_APP_ICONS = "unlocked_app_icons_csv"
        const val KEY_DAILY_CHALLENGE_DATE = "daily_challenge_completed_date"
        const val KEY_ONBOARDING_DONE = "onboarding_completed"
    }
}
