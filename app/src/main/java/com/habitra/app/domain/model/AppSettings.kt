package com.habitra.app.domain.model

/**
 * App-wide preferences.
 *
 * @property dayResetHour Hour at which a new effective day starts.
 * @property dayResetMinute Minute at which a new effective day starts.
 * @property notificationEnabled Master switch for habit reminders.
 */
data class AppSettings(
    val dayResetHour: Int = 3,
    val dayResetMinute: Int = 0,
    val notificationEnabled: Boolean = true
)
