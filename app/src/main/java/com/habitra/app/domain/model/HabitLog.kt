package com.habitra.app.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * Daily Habit completion record.
 *
 * @property id Unique record identifier.
 * @property habitId Associated habit ID.
 * @property effectiveDate Date string in ISO format YYYY-MM-DD (calculated according to custom reset hour).
 * @property completionLevel Completion tier (NONE, MINI, IDEAL).
 * @property counterValue Numerical value recorded.
 * @property loggedAtEpochMilli Exact timestamp of recording.
 */
@Serializable
data class HabitLog(
    val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val effectiveDate: String,
    val completionLevel: CompletionLevel,
    val counterValue: Int,
    val loggedAtEpochMilli: Long = System.currentTimeMillis()
)
