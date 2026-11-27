package com.habitra.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habitra.app.domain.model.Habit
import com.habitra.app.domain.model.InputType
import com.habitra.app.domain.model.RoutineBlock

/**
 * Room Database entity representing a Habit.
 */
@Entity(
    tableName = "habits",
    foreignKeys = [
        ForeignKey(
            entity = IdentityEntity::class,
            parentColumns = ["id"],
            childColumns = ["identityId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["identityId"])]
)
data class HabitEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val identityId: String,
    val routineBlock: String,
    val inputType: String,
    val targetMini: Int,
    val targetIdeal: Int,
    val unit: String,
    val activeDaysCsv: String,
    val reminderHour: Int?,
    val reminderMinute: Int?,
    val isArchived: Boolean,
    val createdAtEpochMilli: Long
) {
    /**
     * Converts Database entity to Domain model.
     */
    fun toDomain(): Habit = Habit(
        id = id,
        name = name,
        identityId = identityId,
        routineBlock = RoutineBlock.valueOf(routineBlock),
        inputType = InputType.valueOf(inputType),
        targetMini = targetMini,
        targetIdeal = targetIdeal,
        unit = unit,
        activeDays = if (activeDaysCsv.isBlank()) emptySet() else activeDaysCsv.split(",").map { it.toInt() }.toSet(),
        reminderHour = reminderHour,
        reminderMinute = reminderMinute,
        isArchived = isArchived,
        createdAtEpochMilli = createdAtEpochMilli
    )

    companion object {
        /**
         * Creates Database entity from Domain model.
         */
        fun fromDomain(habit: Habit): HabitEntity = HabitEntity(
            id = habit.id,
            name = habit.name,
            identityId = habit.identityId,
            routineBlock = habit.routineBlock.name,
            inputType = habit.inputType.name,
            targetMini = habit.targetMini,
            targetIdeal = habit.targetIdeal,
            unit = habit.unit,
            activeDaysCsv = habit.activeDays.joinToString(","),
            reminderHour = habit.reminderHour,
            reminderMinute = habit.reminderMinute,
            isArchived = habit.isArchived,
            createdAtEpochMilli = habit.createdAtEpochMilli
        )
    }
}
