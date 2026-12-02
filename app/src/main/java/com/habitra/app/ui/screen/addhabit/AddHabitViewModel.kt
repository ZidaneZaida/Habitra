package com.habitra.app.ui.screen.addhabit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitra.app.data.repository.HabitRepository
import com.habitra.app.domain.model.Habit
import com.habitra.app.domain.model.Identity
import com.habitra.app.domain.model.InputType
import com.habitra.app.domain.model.RoutineBlock
import com.habitra.app.domain.validation.ValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Form state for creating or editing a habit.
 *
 * Numeric targets stay as strings so the user can clear a field without it snapping to 0.
 */
data class AddHabitUiState(
    val habitId: String = UUID.randomUUID().toString(),
    val name: String = "",
    val routineBlock: RoutineBlock = RoutineBlock.PAGI,
    val identityId: String = "",
    val inputType: InputType = InputType.BINARY,
    val targetMini: String = "1",
    val targetIdeal: String = "1",
    val unit: String = "kali",
    val activeDays: Set<Int> = (1..7).toSet(),
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val identities: List<Identity> = emptyList(),
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

/**
 * Drives the Add / Edit Habit form.
 *
 * @param repository Persistence entry point.
 * @param habitId Null when creating, an existing id when editing.
 */
class AddHabitViewModel(
    private val repository: HabitRepository,
    private val habitId: String?
) : ViewModel() {

    private val _state = MutableStateFlow(AddHabitUiState(isEditing = habitId != null))
    val state: StateFlow<AddHabitUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.identities.collect { identities ->
                _state.update { current ->
                    current.copy(
                        identities = identities,
                        identityId = current.identityId.ifBlank { identities.firstOrNull()?.id.orEmpty() }
                    )
                }
            }
        }
        if (habitId != null) loadHabit(habitId)
    }

    /** Loads an existing habit into the form. */
    private fun loadHabit(id: String) {
        viewModelScope.launch {
            val habit = repository.habit(id) ?: return@launch
            _state.update {
                it.copy(
                    habitId = habit.id,
                    name = habit.name,
                    routineBlock = habit.routineBlock,
                    identityId = habit.identityId,
                    inputType = habit.inputType,
                    targetMini = habit.targetMini.toString(),
                    targetIdeal = habit.targetIdeal.toString(),
                    unit = habit.unit,
                    activeDays = habit.activeDays,
                    reminderEnabled = habit.reminderHour != null,
                    reminderHour = habit.reminderHour ?: 8,
                    reminderMinute = habit.reminderMinute ?: 0
                )
            }
        }
    }

    /** Updates the habit name, clearing any previous error. */
    fun onNameChange(value: String) = _state.update { it.copy(name = value, error = null) }

    /** Updates the routine block. */
    fun onBlockChange(value: RoutineBlock) = _state.update { it.copy(routineBlock = value) }

    /** Updates the identity the habit votes for. */
    fun onIdentityChange(value: String) = _state.update { it.copy(identityId = value) }

    /** Switches between binary and counter input. */
    fun onInputTypeChange(value: InputType) = _state.update { it.copy(inputType = value, error = null) }

    /** Updates the minimum target. */
    fun onMiniChange(value: String) = _state.update { it.copy(targetMini = value.filter(Char::isDigit), error = null) }

    /** Updates the ideal target. */
    fun onIdealChange(value: String) = _state.update { it.copy(targetIdeal = value.filter(Char::isDigit), error = null) }

    /** Updates the measurement unit. */
    fun onUnitChange(value: String) = _state.update { it.copy(unit = value, error = null) }

    /** Toggles a scheduled weekday, keeping at least one day selected. */
    fun onDayToggle(day: Int) = _state.update { current ->
        val next = if (day in current.activeDays) current.activeDays - day else current.activeDays + day
        current.copy(activeDays = next, error = null)
    }

    /** Enables or disables the daily reminder. */
    fun onReminderToggle(enabled: Boolean) = _state.update { it.copy(reminderEnabled = enabled) }

    /** Updates the reminder time. */
    fun onReminderTimeChange(hour: Int, minute: Int) =
        _state.update { it.copy(reminderHour = hour, reminderMinute = minute) }

    /**
     * Validates and persists the habit.
     *
     * @param onSaved Invoked after a successful write so the screen can navigate back.
     */
    fun save(onSaved: () -> Unit) {
        val current = _state.value
        if (current.isSaving) return
        _state.update { it.copy(isSaving = true, error = null) }

        val habit = Habit(
            id = current.habitId,
            name = current.name.trim(),
            identityId = current.identityId,
            routineBlock = current.routineBlock,
            inputType = current.inputType,
            targetMini = current.targetMini.toIntOrNull() ?: 0,
            targetIdeal = current.targetIdeal.toIntOrNull() ?: 0,
            unit = current.unit.trim().ifBlank { "kali" },
            activeDays = current.activeDays,
            reminderHour = if (current.reminderEnabled) current.reminderHour else null,
            reminderMinute = if (current.reminderEnabled) current.reminderMinute else null
        )

        viewModelScope.launch {
            when (val result = repository.saveHabit(habit)) {
                is ValidationResult.Error -> _state.update {
                    it.copy(isSaving = false, error = result.message)
                }
                ValidationResult.Success -> {
                    _state.update { it.copy(isSaving = false, saved = true) }
                    onSaved()
                }
            }
        }
    }
}
