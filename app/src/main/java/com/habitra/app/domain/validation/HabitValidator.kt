package com.habitra.app.domain.validation

import com.habitra.app.domain.model.Habit

/**
 * Result representation of domain validation.
 */
sealed interface ValidationResult {
    data object Success : ValidationResult
    data class Error(val message: String) : ValidationResult
}

/**
 * Habit validation service implementing Rule 4 of rules.md (Gunakan tooltips dan validasi).
 */
object HabitValidator {

    /**
     * Validates habit fields prior to database persistence.
     *
     * @param habit The Habit entity to validate.
     * @return [ValidationResult.Success] if all rules pass, or [ValidationResult.Error] with user-friendly error message.
     */
    fun validate(habit: Habit): ValidationResult {
        if (habit.name.isBlank()) {
            return ValidationResult.Error("Nama kebiasaan tidak boleh kosong.")
        }
        if (habit.name.length > 60) {
            return ValidationResult.Error("Nama kebiasaan maksimal 60 karakter.")
        }
        if (habit.identityId.isBlank()) {
            return ValidationResult.Error("Identitas yang ingin dibangun wajib dipilih.")
        }
        if (habit.targetMini <= 0) {
            return ValidationResult.Error("Target Mini harus lebih besar dari 0.")
        }
        if (habit.targetIdeal < habit.targetMini) {
            return ValidationResult.Error("Target Ideal (${habit.targetIdeal}) tidak boleh lebih kecil dari Target Mini (${habit.targetMini}).")
        }
        if (habit.activeDays.isEmpty()) {
            return ValidationResult.Error("Pilih minimal satu hari aktif dalam seminggu.")
        }
        return ValidationResult.Success
    }
}
