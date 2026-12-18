package com.example.neurosprint.data

import android.content.Context
import android.content.SharedPreferences
import com.example.neurosprint.games.GameId
import com.example.neurosprint.games.GameResult
import java.util.Calendar
import java.util.Locale

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

class ScoreStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getBestScore(gameId: GameId): Int? {
        val key = bestKey(gameId)
        return if (prefs.contains(key)) prefs.getInt(key, 0) else null
    }

    fun getLastScore(gameId: GameId): Int? {
        val key = lastKey(gameId)
        return if (prefs.contains(key)) prefs.getInt(key, 0) else null
    }

    fun getTotalSessions(): Int = prefs.getInt(KEY_TOTAL_SESSIONS, 0)

    fun getCurrentStreak(): Int {
        val lastDate = prefs.getString(KEY_LAST_PLAYED_DATE, null) ?: return 0
        val today = todayDateString()
        val yesterday = offsetDateString(-1)
        return if (lastDate == today || lastDate == yesterday) {
            prefs.getInt(KEY_CURRENT_STREAK, 0)
        } else {
            0
        }
    }

    fun getLastPlayedDate(): String? = prefs.getString(KEY_LAST_PLAYED_DATE, null)

    fun isDailyGoalCompleted(): Boolean =
        prefs.getString(KEY_LAST_PLAYED_DATE, null) == todayDateString() &&
            prefs.getBoolean(KEY_DAILY_GOAL_DONE, false)

    fun getThemeMode(): ThemeMode =
        ThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.key))

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.key).apply()
    }

    fun isReducedMotion(): Boolean = prefs.getBoolean(KEY_REDUCED_MOTION, false)

    fun setReducedMotion(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REDUCED_MOTION, enabled).apply()
    }

    fun recordResult(result: GameResult): Boolean {
        val gameId = result.gameId
        val editor = prefs.edit()

        val previousBest = getBestScore(gameId)
        val isValidForBest = if (result.isLowerBetter) result.score > 0 else true
        val isNewBest = isValidForBest && when {
            previousBest == null -> true
            result.isLowerBetter -> result.score < previousBest
            else -> result.score > previousBest
        }

        if (isNewBest) {
            editor.putInt(bestKey(gameId), result.score)
        }
        editor.putInt(lastKey(gameId), result.score)
        editor.putInt(KEY_TOTAL_SESSIONS, getTotalSessions() + 1)

        val today = todayDateString()
        val yesterday = offsetDateString(-1)
        val lastDate = prefs.getString(KEY_LAST_PLAYED_DATE, null)
        val newStreak = when (lastDate) {
            today -> prefs.getInt(KEY_CURRENT_STREAK, 1).coerceAtLeast(1)
            yesterday -> prefs.getInt(KEY_CURRENT_STREAK, 0) + 1
            else -> 1
        }
        editor.putInt(KEY_CURRENT_STREAK, newStreak)
        editor.putString(KEY_LAST_PLAYED_DATE, today)
        editor.putBoolean(KEY_DAILY_GOAL_DONE, true)

        editor.apply()
        return isNewBest
    }

    fun resetAllProgress() {
        val currentTheme = getThemeMode()
        val currentReducedMotion = isReducedMotion()
        prefs.edit()
            .clear()
            .putString(KEY_THEME_MODE, currentTheme.key)
            .putBoolean(KEY_REDUCED_MOTION, currentReducedMotion)
            .apply()
    }

    private fun bestKey(gameId: GameId) = "best_${gameId.key}"
    private fun lastKey(gameId: GameId) = "last_${gameId.key}"

    private fun todayDateString(): String = offsetDateString(0)

    private fun offsetDateString(daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    companion object {
        private const val PREFS_NAME = "neurosprint_prefs"
        private const val KEY_TOTAL_SESSIONS = "total_sessions"
        private const val KEY_CURRENT_STREAK = "current_streak"
        private const val KEY_LAST_PLAYED_DATE = "last_played_date"
        private const val KEY_DAILY_GOAL_DONE = "daily_goal_done"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_REDUCED_MOTION = "reduced_motion"
    }
}
