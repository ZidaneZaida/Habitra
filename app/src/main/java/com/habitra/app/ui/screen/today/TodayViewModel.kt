package com.habitra.app.ui.screen.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitra.app.data.repository.HabitRepository
import com.habitra.app.domain.model.CompletionLevel
import com.habitra.app.domain.model.Habit
import com.habitra.app.domain.model.HabitLog
import com.habitra.app.domain.model.InputType
import com.habitra.app.domain.model.RoutineBlock
import com.habitra.app.domain.util.EffectiveDateProvider
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * One habit as rendered on the Today screen.
 *
 * @property habit The habit configuration.
 * @property identityName Name of the identity this habit votes for.
 * @property log Today's completion record, if any.
 * @property missedYesterday True when the habit was scheduled yesterday and not completed.
 */
data class TodayHabitRow(
    val habit: Habit,
    val identityName: String,
    val log: HabitLog?,
    val missedYesterday: Boolean
) {
    val level: CompletionLevel get() = log?.completionLevel ?: CompletionLevel.NONE
    val counterValue: Int get() = log?.counterValue ?: 0
}

/**
 * Habits grouped under one routine block header.
 */
data class TodaySection(
    val block: RoutineBlock,
    val rows: List<TodayHabitRow>
) {
    val completed: Int get() = rows.count { it.level != CompletionLevel.NONE }
    val total: Int get() = rows.size
}

/**
 * Immutable snapshot rendered by [TodayScreen].
 *
 * @property date Effective date being displayed.
 * @property sections Routine blocks that have at least one scheduled habit.
 * @property completed Number of scheduled habits completed today.
 * @property total Number of habits scheduled today.
 * @property isLoading True until the first database emission arrives.
 */
data class TodayUiState(
    val date: LocalDate,
    val sections: List<TodaySection> = emptyList(),
    val completed: Int = 0,
    val total: Int = 0,
    val isLoading: Boolean = true
) {
    val progress: Float get() = if (total == 0) 0f else completed.toFloat() / total
    val isEmpty: Boolean get() = !isLoading && total == 0
}

/**
 * Drives the Today screen: resolves which habits are scheduled today, merges today's and
 * yesterday's logs, and applies completion actions.
 *
 * @param repository Persistence entry point.
 * @param dates Effective-date resolver honouring the custom day reset.
 */
class TodayViewModel(
    private val repository: HabitRepository,
    private val dates: EffectiveDateProvider
) : ViewModel() {

    private val today: LocalDate = dates.today()
    private val yesterday: LocalDate = today.minusDays(1)

    /** Single state stream consumed by the screen. */
    val state: StateFlow<TodayUiState> = combine(
        repository.activeHabits(),
        repository.identities,
        repository.logsOn(today),
        repository.logsOn(yesterday)
    ) { habits, identities, todayLogs, yesterdayLogs ->
        val identityNames = identities.associate { it.id to it.name }
        val todayByHabit = todayLogs.associateBy { it.habitId }
        val yesterdayByHabit = yesterdayLogs.associateBy { it.habitId }
        val weekday = today.dayOfWeek.value

        val scheduled = habits.filter { weekday in it.activeDays }
        val yesterdayWeekday = today.minusDays(1).dayOfWeek.value
        val rows = scheduled.map { habit ->
            val yesterdayLog = yesterdayByHabit[habit.id]
            TodayHabitRow(
                habit = habit,
                identityName = identityNames[habit.identityId] ?: "Tanpa identitas",
                log = todayByHabit[habit.id],
                missedYesterday = yesterdayWeekday in habit.activeDays &&
                    (yesterdayLog == null || yesterdayLog.completionLevel == CompletionLevel.NONE)
            )
        }

        TodayUiState(
            date = today,
            sections = RoutineBlock.entries.mapNotNull { block ->
                rows.filter { it.habit.routineBlock == block }
                    .takeIf { it.isNotEmpty() }
                    ?.let { TodaySection(block, it) }
            },
            completed = rows.count { it.level != CompletionLevel.NONE },
            total = rows.size,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState(date = today)
    )

    /**
     * Applies a Mini or Ideal tap on a binary habit, toggling it off when already selected.
     *
     * @param row Habit row that was tapped.
     * @param target Level requested by the user.
     */
    fun onBinaryTap(row: TodayHabitRow, target: CompletionLevel) {
        viewModelScope.launch {
            val next = if (row.level == target) CompletionLevel.NONE else target
            repository.setCompletion(row.habit, today, next)
        }
    }

    /**
     * Increments or decrements a counter habit, clamping at zero.
     *
     * @param row Counter habit row.
     * @param delta +1 or -1.
     */
    fun onCounterChange(row: TodayHabitRow, delta: Int) {
        if (row.habit.inputType != InputType.COUNTER) return
        viewModelScope.launch {
            repository.adjustCounter(row.habit, today, delta)
        }
    }
}
