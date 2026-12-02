package com.habitra.app.ui.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitra.app.data.repository.HabitRepository
import com.habitra.app.domain.model.AppSettings
import com.habitra.app.domain.model.Habit
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Immutable settings snapshot.
 *
 * @property settings Persisted preferences.
 * @property archivedHabits Habits hidden from the active routine.
 */
data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val archivedHabits: List<Habit> = emptyList()
)

/**
 * Drives the settings screen.
 *
 * @param repository Persistence entry point.
 */
class SettingsViewModel(private val repository: HabitRepository) : ViewModel() {

    /** Single state stream consumed by the settings screen. */
    val state: StateFlow<SettingsUiState> = combine(
        repository.settings,
        repository.archivedHabits()
    ) { settings, archived ->
        SettingsUiState(settings = settings, archivedHabits = archived)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    /**
     * Persists a new day-reset time.
     *
     * @param hour Selected hour, 0-23.
     * @param minute Selected minute, 0-59.
     */
    fun updateDayReset(hour: Int, minute: Int) = viewModelScope.launch {
        repository.updateDayReset(hour, minute)
    }

    /**
     * Persists the master reminder switch.
     *
     * @param enabled Whether reminders are enabled.
     */
    fun setNotificationsEnabled(enabled: Boolean) = viewModelScope.launch {
        repository.updateNotificationEnabled(enabled)
    }

    /**
     * Restores an archived habit to the active routine.
     *
     * @param habitId Habit identifier.
     */
    fun restoreHabit(habitId: String) = viewModelScope.launch {
        repository.setArchived(habitId, false)
    }
}
