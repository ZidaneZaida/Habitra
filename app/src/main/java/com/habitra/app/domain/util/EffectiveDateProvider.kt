package com.habitra.app.domain.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Resolves the "effective date" used for habit logging.
 *
 * A habit completed at 02:00 with a 03:00 day-reset still belongs to the previous day,
 * so late-night activity is not silently split across two dates (PRD §6.6).
 *
 * @param zoneId Timezone used to interpret wall-clock time.
 * @param resetProvider Supplies the current day-reset hour and minute. A provider is used
 *   instead of a fixed value so changing the setting takes effect without recreating callers.
 */
class EffectiveDateProvider(
    private val zoneId: ZoneId = ZoneId.systemDefault(),
    private val resetProvider: () -> Pair<Int, Int> = { 3 to 0 }
) {
    /** Current day-reset hour, 0-23. */
    val resetHour: Int get() = resetProvider().first

    /** Current day-reset minute, 0-59. */
    val resetMinute: Int get() = resetProvider().second

    /**
     * Returns the effective date for the given instant.
     *
     * @param now Instant to evaluate; defaults to the current system clock.
     * @return LocalDate representing the effective day.
     */
    fun today(now: Instant = Instant.now()): LocalDate {
        val zoned = now.atZone(zoneId)
        val resetTime = LocalTime.of(resetHour, resetMinute)
        return if (zoned.toLocalTime().isBefore(resetTime)) {
            zoned.toLocalDate().minusDays(1)
        } else {
            zoned.toLocalDate()
        }
    }

    /**
     * Formats a date as the ISO string stored in the database.
     *
     * @param date Date to format.
     */
    fun toIso(date: LocalDate): String = date.toString()

    /**
     * Parses an ISO date string from the database.
     *
     * @param value ISO date string (YYYY-MM-DD).
     */
    fun fromIso(value: String): LocalDate = LocalDate.parse(value)
}

