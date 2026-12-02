package com.habitra.app.domain.util

import com.habitra.app.domain.model.CompletionLevel
import java.time.LocalDate

/**
 * Calculates Habit Strength score and consistency metrics.
 * Uses Exponential Moving Average (EMA) to model habit automaticity without punishing accidental single-day lapses.
 *
 * Scheduled days without a completion count as zero; days outside the schedule are skipped
 * entirely so a Mon/Wed/Fri habit is not penalised for the other four days (PRD §6.7).
 */
object HabitStrengthCalculator {

    private const val SMOOTHING_FACTOR = 0.15 // Alpha factor for recent day weighting

    /**
     * Calculates the Habit Strength percentage (0% to 100%).
     *
     * @param logsByDate Completion level per effective date.
     * @param activeDays Scheduled ISO day numbers (1 = Monday .. 7 = Sunday).
     * @param startDate First date considered, usually the habit creation date.
     * @param endDate Last date considered, usually the effective today.
     * @return Score between 0 and 100.
     */
    fun calculateStrength(
        logsByDate: Map<LocalDate, CompletionLevel>,
        activeDays: Set<Int>,
        startDate: LocalDate,
        endDate: LocalDate
    ): Int {
        if (activeDays.isEmpty() || startDate.isAfter(endDate)) return 0

        var strength = 0.0
        var date = startDate
        while (!date.isAfter(endDate)) {
            if (date.dayOfWeek.value in activeDays) {
                val dailyScore = when (logsByDate[date]) {
                    CompletionLevel.IDEAL -> 1.0
                    CompletionLevel.MINI -> 0.75 // Two-minute rule rewards significant retention
                    else -> 0.0
                }
                strength = (SMOOTHING_FACTOR * dailyScore) + ((1.0 - SMOOTHING_FACTOR) * strength)
            }
            date = date.plusDays(1)
        }
        return (strength * 100).toInt().coerceIn(0, 100)
    }

    /**
     * Calculates the current active streak, counted in scheduled days only.
     *
     * An unfinished scheduled today does not break the streak yet: the user still has
     * the rest of the day to complete it.
     *
     * @param logsByDate Completion level per effective date.
     * @param activeDays Scheduled ISO day numbers (1 = Monday .. 7 = Sunday).
     * @param today Effective today.
     * @param earliestDate Lower bound to stop walking backwards.
     * @return Number of consecutive completed scheduled days.
     */
    fun calculateStreak(
        logsByDate: Map<LocalDate, CompletionLevel>,
        activeDays: Set<Int>,
        today: LocalDate,
        earliestDate: LocalDate? = null
    ): Int {
        if (activeDays.isEmpty()) return 0

        var streak = 0
        var date = today
        var firstScheduledDay = true
        val lowerBound = earliestDate ?: today.minusYears(5)

        while (!date.isBefore(lowerBound)) {
            if (date.dayOfWeek.value in activeDays) {
                val level = logsByDate[date]
                val completed = level != null && level != CompletionLevel.NONE
                if (completed) {
                    streak++
                } else if (firstScheduledDay && date == today) {
                    // Today is still in progress, so keep yesterday's streak intact.
                } else {
                    break
                }
                firstScheduledDay = false
            }
            date = date.minusDays(1)
        }
        return streak
    }

    /**
     * Calculates the longest run of completed scheduled days within the given range.
     *
     * @param logsByDate Completion level per effective date.
     * @param activeDays Scheduled ISO day numbers (1 = Monday .. 7 = Sunday).
     * @param startDate First date considered.
     * @param endDate Last date considered.
     * @return Longest streak found, in scheduled days.
     */
    fun calculateBestStreak(
        logsByDate: Map<LocalDate, CompletionLevel>,
        activeDays: Set<Int>,
        startDate: LocalDate,
        endDate: LocalDate
    ): Int {
        if (activeDays.isEmpty() || startDate.isAfter(endDate)) return 0

        var best = 0
        var current = 0
        var date = startDate
        while (!date.isAfter(endDate)) {
            if (date.dayOfWeek.value in activeDays) {
                val level = logsByDate[date]
                val completed = level != null && level != CompletionLevel.NONE
                if (completed) {
                    current++
                    if (current > best) best = current
                } else {
                    current = 0
                }
            }
            date = date.plusDays(1)
        }
        return best
    }
}

