package com.habitra.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.habitra.app.data.local.entity.AppSettingsEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the single app settings row.
 */
@Dao
interface AppSettingsDao {

    /**
     * Observes the settings row. Emits null before the first write, letting callers fall back to defaults.
     */
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observe(): Flow<AppSettingsEntity?>

    /**
     * Reads the settings row once.
     */
    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun get(): AppSettingsEntity?

    /**
     * Inserts or replaces the singleton settings row.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: AppSettingsEntity)
}
