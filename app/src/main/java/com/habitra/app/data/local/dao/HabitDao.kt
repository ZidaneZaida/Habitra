package com.habitra.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.habitra.app.data.local.entity.HabitEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Habit database operations.
 */
@Dao
interface HabitDao {

    /**
     * Observes all active (unarchived) habits.
     */
    @Query("SELECT * FROM habits WHERE isArchived = 0 ORDER BY createdAtEpochMilli ASC")
    fun getActiveHabits(): Flow<List<HabitEntity>>

    /**
     * Observes all archived habits, for the Settings archive screen.
     */
    @Query("SELECT * FROM habits WHERE isArchived = 1 ORDER BY createdAtEpochMilli ASC")
    fun getArchivedHabits(): Flow<List<HabitEntity>>

    /**
     * Soft-deletes or restores a habit without touching its completion history (HAB-04).
     */
    @Query("UPDATE habits SET isArchived = :archived WHERE id = :id")
    suspend fun setArchived(id: String, archived: Boolean)

    /**
     * Retrieves a single habit by ID.
     */
    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    suspend fun getHabitById(id: String): HabitEntity?

    /**
     * Inserts or replaces a habit.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity)

    /**
     * Updates an existing habit.
     */
    @Update
    suspend fun updateHabit(habit: HabitEntity)

    /**
     * Deletes a habit permanently.
     */
    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabit(id: String)
}
