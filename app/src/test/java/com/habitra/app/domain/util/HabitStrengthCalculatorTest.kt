package com.habitra.app.domain.util

import com.habitra.app.domain.model.CompletionLevel
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/**
 * Verifies Habit Strength, streak, and best-streak math against PRD §6.7.
 */
class HabitStrengthCalculatorTest {

    private val monWedFri = setOf(1, 3, 5)
    private val monday = LocalDate.of(2024, 1, 1) // known Monday

    private fun logs(vararg pairs: Pair<LocalDate, CompletionLevel>) = pairs.toMap()

    @Test
    fun `strength is zero without any completion`() {
        val score = HabitStrengthCalculator.calculateStrength(
            logsByDate = emptyMap(),
            activeDays = monWedFri,
            startDate = monday,
            endDate = monday.plusDays(4)
        )
        assertEquals(0, score)
    }

    @Test
    fun `ideal completions on scheduled days raise strength`() {
        val score = HabitStrengthCalculator.calculateStrength(
            logsByDate = logs(
                monday to CompletionLevel.IDEAL,
                monday.plusDays(2) to CompletionLevel.IDEAL,
                monday.plusDays(4) to CompletionLevel.IDEAL
            ),
            activeDays = monWedFri,
            startDate = monday,
            endDate = monday.plusDays(4)
        )
        assertEquals(38, score) // EMA converges towards 100 but never reaches it
    }

    @Test
    fun `unscheduled days are skipped instead of counted as failures`() {
        val scheduledThreeDays = HabitStrengthCalculator.calculateStrength(
            logsByDate = logs(monday to CompletionLevel.IDEAL),
            activeDays = monWedFri,
            startDate = monday,
            endDate = monday.plusDays(6)
        )
        val scheduledEveryDay = HabitStrengthCalculator.calculateStrength(
            logsByDate = logs(monday to CompletionLevel.IDEAL),
            activeDays = (1..7).toSet(),
            startDate = monday,
            endDate = monday.plusDays(6)
        )
        assertEquals(10, scheduledThreeDays)
        assertEquals(5, scheduledEveryDay)
    }

    @Test
    fun `best streak counts consecutive scheduled completions`() {
        val best = HabitStrengthCalculator.calculateBestStreak(
            logsByDate = logs(
                monday to CompletionLevel.IDEAL,
                monday.plusDays(2) to CompletionLevel.MINI
                // Friday (monday.plusDays(4)) missed
            ),
            activeDays = monWedFri,
            startDate = monday,
            endDate = monday.plusDays(4)
        )
        assertEquals(2, best)
    }

    @Test
    fun `current streak keeps yesterday intact while today is still in progress`() {
        val today = monday.plusDays(4) // scheduled, not yet completed
        val streak = HabitStrengthCalculator.calculateStreak(
            logsByDate = logs(
                monday to CompletionLevel.IDEAL,
                monday.plusDays(2) to CompletionLevel.MINI
            ),
            activeDays = monWedFri,
            today = today,
            earliestDate = monday
        )
        // PRD §6.7 reports 0 once Friday has ended and stays missed; while Friday is
        // still in progress the earlier run is preserved rather than shown as broken.
        assertEquals(2, streak)
    }

    @Test
    fun `current streak resets after a missed scheduled day`() {
        val streak = HabitStrengthCalculator.calculateStreak(
            logsByDate = logs(
                monday to CompletionLevel.IDEAL,
                monday.plusDays(2) to CompletionLevel.MINI
            ),
            activeDays = monWedFri,
            today = monday.plusDays(7), // next Monday, nothing completed since
            earliestDate = monday
        )
        assertEquals(0, streak)
    }
}
