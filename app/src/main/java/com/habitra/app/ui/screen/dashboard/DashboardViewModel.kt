package com.habitra.app.ui.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitra.app.data.repository.HabitRepository
import com.habitra.app.domain.model.CompletionLevel
import com.habitra.app.domain.model.Habit
import com.habitra.app.domain.model.HabitLog
import com.habitra.app.domain.model.Identity
import com.habitra.app.domain.util.EffectiveDateProvider
import com.habitra.app.domain.util.HabitStrengthCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

/** Identity name paired with its vote count inside the selected window. */
data class IdentityVote(val name: String, val votes: Int)

/** One cell of the 90-day consistency heatmap. */
data class HeatmapDay(val date: LocalDate, val level: CompletionLevel, val scheduled: Boolean)

/** Habit strength summary row. */
data class StrengthCard(val name: String, val score: Int, val currentStreak: Int, val bestStreak: Int)

/** Completion ratio for one weekday. */
data class WeekdayPattern(val label: String, val fraction: Float)

/**
 * Immutable dashboard snapshot.
 */
data class DashboardUiState(
    val totalCompletions: Int = 0,
    val consistencyPercent: Int = 0,
    val miniCount: Int = 0,
    val idealCount: Int = 0,
    val identityVotes: List<IdentityVote> = emptyList(),
    val heatmap: List<HeatmapDay> = emptyList(),
    val strengths: List<StrengthCard> = emptyList(),
    val weekly: List<WeekdayPattern> = emptyList(),
    val isLoading: Boolean = true
) {
    val isEmpty: Boolean get() = !isLoading && totalCompletions == 0
}

/**
 * Aggregates completion history into the metrics rendered by the dashboard.
 *
 * @param repository Persistence entry point.
 * @param dates Effective-date resolver.
 */
class DashboardViewModel(
    private val repository: HabitRepository,
    private val dates: EffectiveDateProvider
) : ViewModel() {

    private val today: LocalDate = dates.today()
    private val heatmapStart: LocalDate = today.minusDays(89)
    private val monthStart: LocalDate = today.minusDays(29)
    private val weekdayLabels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    /** Single state stream consumed by the dashboard screen. */
    val state: StateFlow<DashboardUiState> = combine(
        repository.activeHabits(),
        repository.identities,
        repository.logsBetween(heatmapStart, today)
    ) { habits, identities, logs ->
        buildState(habits, identities, logs.map { it.toDomain() })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    /**
     * Builds the dashboard snapshot from the raw habit, identity, and log data.
     */
    private fun buildState(
        habits: List<Habit>,
        identities: List<Identity>,
        logs: List<HabitLog>
    ): DashboardUiState {
        val completed = logs.filter { it.completionLevel != CompletionLevel.NONE }
        val levelByHabitDate = completed.associate { (it.habitId to it.effectiveDate) to it.completionLevel }

        val scheduledDays = (0..89).count { offset ->
            val date = heatmapStart.plusDays(offset.toLong())
            habits.any { date.dayOfWeek.value in it.activeDays }
        }
        val completedDays = (0..89).count { offset ->
            val date = heatmapStart.plusDays(offset.toLong())
            habits.any { habit ->
                date.dayOfWeek.value in habit.activeDays &&
                    levelByHabitDate[(habit.id to date.toString())] != null
            }
        }

        return DashboardUiState(
            totalCompletions = completed.size,
            consistencyPercent = if (scheduledDays == 0) 0 else completedDays * 100 / scheduledDays,
            miniCount = completed.count { it.completionLevel == CompletionLevel.MINI },
            idealCount = completed.count { it.completionLevel == CompletionLevel.IDEAL },
            identityVotes = identityVotes(habits, identities, completed),
            heatmap = heatmap(habits, levelByHabitDate),
            strengths = strengths(habits, logs),
            weekly = weekly(habits, levelByHabitDate),
            isLoading = false
        )
    }

    /**
     * Counts identity votes in the last 30 days.
     */
    private fun identityVotes(
        habits: List<Habit>,
        identities: List<Identity>,
        completed: List<HabitLog>
    ): List<IdentityVote> {
        val habitById = habits.associateBy { it.id }
        val counts = completed
            .filter { it.effectiveDate >= monthStart.toString() }
            .groupingBy { habitById[it.habitId]?.identityId.orEmpty() }
            .eachCount()
        return identities
            .map { IdentityVote(it.name, counts[it.id] ?: 0) }
            .sortedByDescending { it.votes }
    }

    /**
     * Builds the 90-day heatmap, marking days without a scheduled habit as unscheduled.
     */
    private fun heatmap(
        habits: List<Habit>,
        levelByHabitDate: Map<Pair<String, String>, CompletionLevel>
    ): List<HeatmapDay> = (0..89).map { offset ->
        val date = heatmapStart.plusDays(offset.toLong())
        val scheduled = habits.filter { date.dayOfWeek.value in it.activeDays }
        val levels = scheduled.mapNotNull { levelByHabitDate[(it.id to date.toString())] }
        HeatmapDay(
            date = date,
            level = when {
                levels.contains(CompletionLevel.IDEAL) -> CompletionLevel.IDEAL
                levels.contains(CompletionLevel.MINI) -> CompletionLevel.MINI
                else -> CompletionLevel.NONE
            },
            scheduled = scheduled.isNotEmpty()
        )
    }

    /**
     * Computes strength and streaks for the three most recently created habits.
     */
    private fun strengths(habits: List<Habit>, logs: List<HabitLog>): List<StrengthCard> =
        habits.sortedByDescending { it.createdAtEpochMilli }.take(3).map { habit ->
            val byDate = logs.filter { it.habitId == habit.id }
                .associate { LocalDate.parse(it.effectiveDate) to it.completionLevel }
            // The window is bounded by the logs loaded for this screen, so an old habit is
            // scored over the last 90 days rather than being penalised for unloaded history.
            val created = LocalDate.ofEpochDay(habit.createdAtEpochMilli / 86_400_000)
            val start = maxOf(created, heatmapStart)
            StrengthCard(
                name = habit.name,
                score = HabitStrengthCalculator.calculateStrength(byDate, habit.activeDays, start, today),
                currentStreak = HabitStrengthCalculator.calculateStreak(byDate, habit.activeDays, today, start),
                bestStreak = HabitStrengthCalculator.calculateBestStreak(byDate, habit.activeDays, start, today)
            )
        }

    /**
     * Computes the completion ratio per weekday over the heatmap window.
     */
    private fun weekly(
        habits: List<Habit>,
        levelByHabitDate: Map<Pair<String, String>, CompletionLevel>
    ): List<WeekdayPattern> = weekdayLabels.mapIndexed { index, label ->
        val day = index + 1
        val dates = (0..89).map { heatmapStart.plusDays(it.toLong()) }
            .filter { it.dayOfWeek.value == day }
        val scheduled = dates.count { habits.any { habit -> day in habit.activeDays } }
        val done = dates.count { date ->
            habits.any { habit -> day in habit.activeDays && levelByHabitDate[(habit.id to date.toString())] != null }
        }
        WeekdayPattern(label, if (scheduled == 0) 0f else done.toFloat() / scheduled)
    }
}

