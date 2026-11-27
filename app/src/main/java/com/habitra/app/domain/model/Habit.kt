package com.habitra.app.domain.model

import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.util.UUID

/**
 * Core Habit domain model.
 *
 * @property id Unique identifier.
 * @property name Title of the habit.
 * @property identityId ID of the associated Identity that receives votes from this habit.
 * @property routineBlock Time of day grouping.
 * @property inputType Binary checkbox or numerical counter.
 * @property targetMini Minimum baseline threshold (2-minute rule).
 * @property targetIdeal Optimal ambition goal.
 * @property unit Measurement unit (e.g., "halaman", "menit", "gelas").
 * @property activeDays Days of week when this habit is scheduled.
 * @property reminderTime Optional daily local reminder time.
 * @property isArchived Soft-delete status.
 * @property createdAt Timestamp when the habit was created.
 */
@Serializable
data class Habit(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val identityId: String,
    val routineBlock: RoutineBlock,
    val inputType: InputType = InputType.BINARY,
    val targetMini: Int = 1,
    val targetIdeal: Int = 1,
    val unit: String = "kali",
    val activeDays: Set<Int> = (1..7).toSet(), // 1 = Monday .. 7 = Sunday
    val reminderHour: Int? = null,
    val reminderMinute: Int? = null,
    val isArchived: Boolean = false,
    val createdAtEpochMilli: Long = System.currentTimeMillis()
)
