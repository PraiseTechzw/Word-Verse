package com.example.data

import android.content.Context
import com.example.util.SoundFeedback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ExtraSettingsState(
    val hapticsEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val dailyRemindersEnabled: Boolean = true,
    val helpfulHintsEnabled: Boolean = true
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
        helpfulHintsEnabled = prefs.getBoolean(KEY_HINTS, true)
    )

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

    fun getLastQuestResetDate(): String = prefs.getString(KEY_LAST_QUEST_RESET_DATE, "") ?: ""

    fun setLastQuestResetDate(dateIso: String) {
        prefs.edit().putString(KEY_LAST_QUEST_RESET_DATE, dateIso).apply()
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
        const val KEY_LAST_QUEST_RESET_DATE = "last_quest_reset_date"
        const val KEY_HINT_TOKENS = "inv_hint_tokens"
        const val KEY_TIME_BOOSTS = "inv_time_boosts"
        const val KEY_DOUBLE_REWARDS = "inv_double_rewards"
        const val KEY_STREAK_FREEZES = "inv_streak_freezes"
    }
}
