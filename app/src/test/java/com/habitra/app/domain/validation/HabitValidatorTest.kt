package com.habitra.app.domain.validation

import com.habitra.app.domain.model.Habit
import com.habitra.app.domain.model.RoutineBlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies the habit validation rules required by rules.md Rule 4 and HAB-01.
 */
class HabitValidatorTest {

    private fun habit(
        name: String = "Membaca buku",
        identityId: String = "id_pembaca",
        targetMini: Int = 2,
        targetIdeal: Int = 20,
        activeDays: Set<Int> = setOf(1, 3, 5)
    ) = Habit(
        name = name,
        identityId = identityId,
        routineBlock = RoutineBlock.PAGI,
        targetMini = targetMini,
        targetIdeal = targetIdeal,
        activeDays = activeDays
    )

    @Test
    fun `valid habit passes`() {
        assertTrue(HabitValidator.validate(habit()) is ValidationResult.Success)
    }

    @Test
    fun `blank name is rejected`() {
        val result = HabitValidator.validate(habit(name = "   "))
        assertEquals("Nama kebiasaan tidak boleh kosong.", (result as ValidationResult.Error).message)
    }

    @Test
    fun `name longer than sixty characters is rejected`() {
        val result = HabitValidator.validate(habit(name = "a".repeat(61)))
        assertEquals("Nama kebiasaan maksimal 60 karakter.", (result as ValidationResult.Error).message)
    }

    @Test
    fun `ideal target below mini target is rejected`() {
        val result = HabitValidator.validate(habit(targetMini = 10, targetIdeal = 5))
        assertTrue((result as ValidationResult.Error).message.startsWith("Target Ideal"))
    }

    @Test
    fun `zero mini target is rejected`() {
        val result = HabitValidator.validate(habit(targetMini = 0, targetIdeal = 5))
        assertEquals("Target Mini harus lebih besar dari 0.", (result as ValidationResult.Error).message)
    }

    @Test
    fun `empty active days is rejected`() {
        val result = HabitValidator.validate(habit(activeDays = emptySet()))
        assertEquals("Pilih minimal satu hari aktif dalam seminggu.", (result as ValidationResult.Error).message)
    }
}
