package com.habitra.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.habitra.app.domain.model.AppSettings

/**
 * Room entity holding the single row of app-wide preferences (PRD §6.3 Tabel 4).
 *
 * Only one record exists, always with [id] = 1.
 */
@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey
    val id: Int = SINGLETON_ID,
    val dayResetHour: Int,
    val dayResetMinute: Int,
    val notificationEnabled: Boolean,
    val updatedAtEpochMilli: Long
) {
    /** Converts the entity to the domain model. */
    fun toDomain(): AppSettings = AppSettings(
        dayResetHour = dayResetHour,
        dayResetMinute = dayResetMinute,
        notificationEnabled = notificationEnabled
    )

    companion object {
        const val SINGLETON_ID = 1

        /** Creates an entity from the domain model, always pinned to the singleton row. */
        fun fromDomain(settings: AppSettings): AppSettingsEntity = AppSettingsEntity(
            id = SINGLETON_ID,
            dayResetHour = settings.dayResetHour,
            dayResetMinute = settings.dayResetMinute,
            notificationEnabled = settings.notificationEnabled,
            updatedAtEpochMilli = System.currentTimeMillis()
        )
    }
}
