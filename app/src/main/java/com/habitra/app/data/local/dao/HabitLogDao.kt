package com.habitra.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.habitra.app.data.local.entity.HabitLogEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for daily Habit Log database operations.
 */
@Dao
interface HabitLogDao {

    /**
     * Observes logs for a specific effective date.
     */
    @Query("SELECT * FROM habit_logs WHERE effectiveDate = :date")
    fun getLogsByDate(date: String): Flow<List<HabitLogEntity>>

    /**
     * Observes all historical logs for a given habit.
     */
    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId ORDER BY effectiveDate ASC")
    fun getLogsForHabit(habitId: String): Flow<List<HabitLogEntity>>

    /**
     * Inserts or updates a daily completion log.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateLog(log: HabitLogEntity)

    /**
     * Deletes a log for a specific date.
     */
    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND effectiveDate = :date")
    suspend fun deleteLog(habitId: String, date: String)
}
