package com.habitra.app.domain.util

import com.habitra.app.domain.model.CompletionLevel
import com.habitra.app.domain.model.HabitLog

/**
 * Calculates Habit Strength score and consistency metrics.
 * Uses Exponential Moving Average (EMA) to model habit automaticity without punishing accidental single-day lapses.
 */
object HabitStrengthCalculator {

    private const val SMOOTHING_FACTOR = 0.15 // Alpha factor for recent day weighting

    /**
     * Calculates the Habit Strength percentage (0% to 100%).
     *
     * @param recentLogs Chronological list of daily logs (oldest to newest).
     * @return Score between 0 and 100.
     */
    fun calculateStrength(recentLogs: List<HabitLog>): Int {
        if (recentLogs.isEmpty()) return 0

        var strength = 0.0
        for (log in recentLogs) {
            val dailyScore = when (log.completionLevel) {
                CompletionLevel.IDEAL -> 1.0
                CompletionLevel.MINI -> 0.75 // Two-minute rule rewards significant retention
                CompletionLevel.NONE -> 0.0
            }
            strength = (SMOOTHING_FACTOR * dailyScore) + ((1.0 - SMOOTHING_FACTOR) * strength)
        }
        return (strength * 100).toInt().coerceIn(0, 100)
    }

    /**
     * Calculates the current active streak in days.
     *
     * @param logsByDate Descending map of date string to completion level.
     * @param todayDate Today's effective date string.
     * @return Number of uninterrupted consecutive completed days.
     */
    fun calculateStreak(logsByDate: Map<String, CompletionLevel>, todayDate: String): Int {
        var streak = 0
        var checkDate = todayDate

        // If today is completed or yesterday was completed
        var currentLevel = logsByDate[checkDate]
        if (currentLevel != null && currentLevel != CompletionLevel.NONE) {
            streak++
        }

        // Additional streak verification logic will traverse consecutive dates
        return streak
    }
}
