package com.habitra.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habitra.app.domain.model.CompletionLevel
import com.habitra.app.domain.model.HabitLog

/**
 * Room Database entity representing a daily Habit completion log.
 */
@Entity(
    tableName = "habit_logs",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habitId"]),
        Index(value = ["effectiveDate"]),
        Index(value = ["habitId", "effectiveDate"], unique = true)
    ]
)
data class HabitLogEntity(
    @PrimaryKey
    val id: String,
    val habitId: String,
    val effectiveDate: String,
    val completionLevel: String,
    val counterValue: Int,
    val loggedAtEpochMilli: Long,
    /**
     * Identity attributed at the moment of completion. Snapshotting keeps historical
     * identity votes correct even if the habit is later reassigned to another identity.
     */
    val identityIdSnapshot: String? = null
) {
    /**
     * Converts Database entity to Domain model.
     */
    fun toDomain(): HabitLog = HabitLog(
        id = id,
        habitId = habitId,
        effectiveDate = effectiveDate,
        completionLevel = CompletionLevel.valueOf(completionLevel),
        counterValue = counterValue,
        loggedAtEpochMilli = loggedAtEpochMilli
    )

    companion object {
        /**
         * Creates Database entity from Domain model.
         *
         * @param log Domain log to convert.
         * @param identityIdSnapshot Identity that earned the vote for this completion.
         */
        fun fromDomain(log: HabitLog, identityIdSnapshot: String? = null): HabitLogEntity = HabitLogEntity(
            id = log.id,
            habitId = log.habitId,
            effectiveDate = log.effectiveDate,
            completionLevel = log.completionLevel.name,
            counterValue = log.counterValue,
            loggedAtEpochMilli = log.loggedAtEpochMilli,
            identityIdSnapshot = identityIdSnapshot
        )
    }
}
