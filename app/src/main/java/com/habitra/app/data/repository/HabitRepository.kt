package com.habitra.app.data.repository

import androidx.room.withTransaction
import com.habitra.app.data.local.HabitraDatabase
import com.habitra.app.data.local.entity.AppSettingsEntity
import com.habitra.app.data.local.entity.HabitEntity
import com.habitra.app.data.local.entity.HabitLogEntity
import com.habitra.app.data.local.entity.IdentityEntity
import com.habitra.app.domain.model.AppSettings
import com.habitra.app.domain.model.CompletionLevel
import com.habitra.app.domain.model.Habit
import com.habitra.app.domain.model.HabitLog
import com.habitra.app.domain.model.Identity
import com.habitra.app.domain.model.InputType
import com.habitra.app.domain.validation.HabitValidator
import com.habitra.app.domain.validation.ValidationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.util.UUID

/**
 * Single entry point for habit, completion, and identity persistence.
 *
 * Writes that touch more than one row run inside a Room transaction so a counter change,
 * its completion level, and its identity snapshot always commit together (PRD §6.9).
 *
 * @param db The Room database backing every operation.
 */
class HabitRepository(private val db: HabitraDatabase) {

    private val habitDao = db.habitDao()
    private val habitLogDao = db.habitLogDao()
    private val identityDao = db.identityDao()

    /** All identities, ordered by accumulated votes from most to least. */
    val identities: Flow<List<Identity>> = identityDao.getAllIdentities()
        .map { rows -> rows.map(IdentityEntity::toDomain) }

    /** Active (non-archived) habits ordered by creation time. */
    fun activeHabits(): Flow<List<Habit>> = habitDao.getActiveHabits()
        .map { rows -> rows.map(HabitEntity::toDomain) }

    /** Archived habits, used by the Settings archive screen. */
    fun archivedHabits(): Flow<List<Habit>> = habitDao.getArchivedHabits()
        .map { rows -> rows.map(HabitEntity::toDomain) }

    /**
     * Observes completion logs inside an inclusive effective-date range.
     *
     * @param startDate First date included.
     * @param endDate Last date included.
     */
    fun logsBetween(startDate: LocalDate, endDate: LocalDate): Flow<List<HabitLogEntity>> =
        habitLogDao.getLogsBetween(startDate.toString(), endDate.toString())

    /**
     * Observes all completion logs for one effective date.
     *
     * @param date Effective date.
     */
    fun logsOn(date: LocalDate): Flow<List<HabitLog>> =
        habitLogDao.getLogsByDate(date.toString()).map { rows -> rows.map(HabitLogEntity::toDomain) }

    /**
     * Observes all completion logs for one habit.
     *
     * @param habitId Habit identifier.
     */
    fun logsForHabit(habitId: String): Flow<List<HabitLog>> =
        habitLogDao.getLogsForHabit(habitId).map { rows -> rows.map(HabitLogEntity::toDomain) }

    /**
     * Loads a habit by identifier.
     *
     * @param id Habit identifier.
     * @return The habit, or null when it no longer exists.
     */
    suspend fun habit(id: String): Habit? = habitDao.getHabitById(id)?.toDomain()

    /**
     * Validates and persists a habit. Editing keeps the original creation timestamp so
     * ordering inside a routine block stays stable (HAB-03).
     *
     * @param habit Habit to create or update.
     * @return Validation outcome; nothing is written when validation fails.
     */
    suspend fun saveHabit(habit: Habit): ValidationResult {
        val result = HabitValidator.validate(habit)
        if (result is ValidationResult.Error) return result

        val existing = habitDao.getHabitById(habit.id)
        val entity = HabitEntity.fromDomain(
            if (existing == null) habit else habit.copy(createdAtEpochMilli = existing.createdAtEpochMilli)
        )
        if (existing == null) habitDao.insertHabit(entity) else habitDao.updateHabit(entity)
        return ValidationResult.Success
    }

    /**
     * Archives or restores a habit without deleting its history.
     *
     * @param habitId Habit identifier.
     * @param archived True to archive, false to restore.
     */
    suspend fun setArchived(habitId: String, archived: Boolean) {
        habitDao.setArchived(habitId, archived)
    }

    /**
     * Permanently deletes a habit and its completion logs.
     *
     * @param habitId Habit identifier.
     */
    suspend fun deleteHabit(habitId: String) {
        habitDao.deleteHabit(habitId)
    }


    /**
     * Observes app-wide preferences, falling back to defaults before the first write.
     */
    val settings: Flow<AppSettings> = db.appSettingsDao().observe()
        .map { it?.toDomain() ?: AppSettings() }

    /**
     * Persists the custom day-reset time.
     *
     * @param hour Hour at which a new effective day starts.
     * @param minute Minute at which a new effective day starts.
     */
    suspend fun updateDayReset(hour: Int, minute: Int) {
        val current = db.appSettingsDao().get()?.toDomain() ?: AppSettings()
        db.appSettingsDao().upsert(
            AppSettingsEntity.fromDomain(current.copy(dayResetHour = hour, dayResetMinute = minute))
        )
    }

    /**
     * Persists the master reminder switch.
     *
     * @param enabled Whether habit reminders are enabled.
     */
    suspend fun updateNotificationEnabled(enabled: Boolean) {
        val current = db.appSettingsDao().get()?.toDomain() ?: AppSettings()
        db.appSettingsDao().upsert(
            AppSettingsEntity.fromDomain(current.copy(notificationEnabled = enabled))
        )
    }

    /**
     * Sets the completion level for a habit on a date.
     *
     * Passing [CompletionLevel.NONE] removes the record, which keeps the heatmap honest
     * instead of storing rows that mean "nothing happened".
     *
     * @param habit Habit being completed.
     * @param date Effective date.
     * @param level Completion tier to record.
     */
    suspend fun setCompletion(habit: Habit, date: LocalDate, level: CompletionLevel) {
        db.withTransaction {
            val dateIso = date.toString()
            if (level == CompletionLevel.NONE) {
                habitLogDao.deleteLog(habit.id, dateIso)
                return@withTransaction
            }
            val counterValue = when (habit.inputType) {
                InputType.BINARY -> if (level == CompletionLevel.IDEAL) habit.targetIdeal else habit.targetMini
                InputType.COUNTER -> maxOf(habit.targetMini, habit.targetIdeal)
            }
            upsertLog(habit, dateIso, level, counterValue)
        }
    }

    /**
     * Adjusts a counter habit by [delta] and recalculates its completion level.
     *
     * @param habit Counter habit being adjusted.
     * @param date Effective date.
     * @param delta Increment, usually +1 or -1.
     */
    suspend fun adjustCounter(habit: Habit, date: LocalDate, delta: Int) {
        db.withTransaction {
            val dateIso = date.toString()
            val existing = habitLogDao.getLogForDate(habit.id, dateIso)
            val newValue = ((existing?.counterValue ?: 0) + delta).coerceAtLeast(0)
            val level = when {
                newValue >= habit.targetIdeal -> CompletionLevel.IDEAL
                newValue >= habit.targetMini -> CompletionLevel.MINI
                else -> CompletionLevel.NONE
            }
            if (newValue == 0) {
                habitLogDao.deleteLog(habit.id, dateIso)
            } else {
                upsertLog(habit, dateIso, level, newValue)
            }
        }
    }

    /**
     * Loads every log once for offline strength recalculation.
     */
    suspend fun allLogsOnce(): List<HabitLog> =
        habitLogDao.getAllLogsOnce().map(HabitLogEntity::toDomain)

    /**
     * Loads one habit's logs once for the detail screen.
     *
     * @param habitId Habit identifier.
     */
    suspend fun logsForHabitOnce(habitId: String): List<HabitLog> =
        habitLogDao.getLogsForHabitOnce(habitId).map(HabitLogEntity::toDomain)

    /**
     * Writes a completion row, reusing the existing row id so the unique
     * (habitId, effectiveDate) constraint is never violated.
     */
    private suspend fun upsertLog(
        habit: Habit,
        dateIso: String,
        level: CompletionLevel,
        counterValue: Int
    ) {
        val existing = habitLogDao.getLogForDate(habit.id, dateIso)
        val log = HabitLog(
            id = existing?.id ?: UUID.randomUUID().toString(),
            habitId = habit.id,
            effectiveDate = dateIso,
            completionLevel = level,
            counterValue = counterValue
        )
        habitLogDao.insertOrUpdateLog(
            HabitLogEntity.fromDomain(
                log = log,
                identityIdSnapshot = existing?.identityIdSnapshot ?: habit.identityId
            )
        )
    }
}
