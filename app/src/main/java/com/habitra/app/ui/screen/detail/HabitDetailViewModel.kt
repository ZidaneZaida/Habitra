package com.habitra.app.ui.screen.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitra.app.data.repository.HabitRepository
import com.habitra.app.domain.model.CompletionLevel
import com.habitra.app.domain.model.Habit
import com.habitra.app.domain.util.EffectiveDateProvider
import com.habitra.app.domain.util.HabitStrengthCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

/** One day cell of the monthly history calendar. */
data class CalendarDay(val date: LocalDate, val level: CompletionLevel, val scheduled: Boolean)

/**
 * Immutable habit detail snapshot.
 *
 * @property habit The habit being inspected, null while loading or after deletion.
 * @property identityName Identity label shown under the title.
 * @property strength Habit Strength score, 0..100.
 * @property currentStreak Consecutive completed scheduled days up to today.
 * @property bestStreak Longest completed run.
 * @property totalCompletions Number of Mini plus Ideal completions.
 * @property miniCount Number of Mini completions.
 * @property idealCount Number of Ideal completions.
 * @property month Month currently shown in the calendar.
 * @property calendar Day cells for [month].
 */
data class HabitDetailUiState(
    val habit: Habit? = null,
    val identityName: String = "",
    val strength: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalCompletions: Int = 0,
    val miniCount: Int = 0,
    val idealCount: Int = 0,
    val month: YearMonth = YearMonth.now(),
    val calendar: List<CalendarDay> = emptyList()
)

/**
 * Drives the habit detail screen, including the monthly calendar.
 *
 * @param repository Persistence entry point.
 * @param dates Effective-date resolver.
 * @param habitId Habit being inspected.
 */
class HabitDetailViewModel(
    private val repository: HabitRepository,
    private val dates: EffectiveDateProvider,
    private val habitId: String
) : ViewModel() {

    private val today: LocalDate = dates.today()
    private val month = MutableStateFlow(YearMonth.from(today))
    private val habitFlow = MutableStateFlow<Habit?>(null)

    init {
        viewModelScope.launch {
            habitFlow.value = repository.habit(habitId)
        }
    }

    /** Single state stream consumed by the detail screen. */
    val state: StateFlow<HabitDetailUiState> = combine(
        habitFlow,
        repository.logsForHabit(habitId),
        repository.identities,
        month
    ) { habit, logs, identities, selectedMonth ->
        buildState(habit, identities.associate { it.id to it.name }, logs, selectedMonth)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HabitDetailUiState(month = month.value)
    )

    /** Moves the calendar to the previous month. */
    fun previousMonth() = month.update { it.minusMonths(1) }

    /** Moves the calendar to the next month. */
    fun nextMonth() = month.update { it.plusMonths(1) }

    /** Archives the habit and leaves the screen. */
    fun archive(onDone: () -> Unit) = viewModelScope.launch {
        repository.setArchived(habitId, true)
        onDone()
    }

    /** Permanently deletes the habit and leaves the screen. */
    fun delete(onDone: () -> Unit) = viewModelScope.launch {
        repository.deleteHabit(habitId)
        onDone()
    }

    /**
     * Builds the detail snapshot from raw data.
     */
    private fun buildState(
        habit: Habit?,
        identityNames: Map<String, String>,
        logs: List<com.habitra.app.domain.model.HabitLog>,
        selectedMonth: YearMonth
    ): HabitDetailUiState {
        if (habit == null) return HabitDetailUiState(month = selectedMonth)

        val byDate = logs.associate { LocalDate.parse(it.effectiveDate) to it.completionLevel }
        val completed = logs.filter { it.completionLevel != CompletionLevel.NONE }
        val start = LocalDate.ofEpochDay(habit.createdAtEpochMilli / 86_400_000)

        return HabitDetailUiState(
            habit = habit,
            identityName = identityNames[habit.identityId] ?: "Tanpa identitas",
            strength = HabitStrengthCalculator.calculateStrength(byDate, habit.activeDays, start, today),
            currentStreak = HabitStrengthCalculator.calculateStreak(byDate, habit.activeDays, today, start),
            bestStreak = HabitStrengthCalculator.calculateBestStreak(byDate, habit.activeDays, start, today),
            totalCompletions = completed.size,
            miniCount = completed.count { it.completionLevel == CompletionLevel.MINI },
            idealCount = completed.count { it.completionLevel == CompletionLevel.IDEAL },
            month = selectedMonth,
            calendar = calendar(habit, byDate, selectedMonth)
        )
    }

    /**
     * Builds the day cells for one month.
     */
    private fun calendar(
        habit: Habit,
        byDate: Map<LocalDate, CompletionLevel>,
        selectedMonth: YearMonth
    ): List<CalendarDay> = (1..selectedMonth.lengthOfMonth()).map { day ->
        val date = selectedMonth.atDay(day)
        CalendarDay(
            date = date,
            level = byDate[date] ?: CompletionLevel.NONE,
            scheduled = date.dayOfWeek.value in habit.activeDays && !date.isAfter(today)
        )
    }
}
