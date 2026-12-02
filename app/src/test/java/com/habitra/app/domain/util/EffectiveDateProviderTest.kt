package com.habitra.app.domain.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Verifies the custom day-reset rule from PRD §6.6.
 */
class EffectiveDateProviderTest {

    private val zone = ZoneId.of("Asia/Jakarta")
    private val provider = EffectiveDateProvider(zoneId = zone, resetProvider = { 3 to 0 })

    private fun instantAt(date: LocalDate, time: LocalTime) =
        ZonedDateTime.of(date, time, zone).toInstant()

    @Test
    fun `time before reset belongs to the previous day`() {
        val effective = provider.today(instantAt(LocalDate.of(2026, 11, 24), LocalTime.of(2, 59)))
        assertEquals(LocalDate.of(2026, 11, 23), effective)
    }

    @Test
    fun `time exactly at reset starts the new day`() {
        val effective = provider.today(instantAt(LocalDate.of(2026, 11, 24), LocalTime.of(3, 0)))
        assertEquals(LocalDate.of(2026, 11, 24), effective)
    }

    @Test
    fun `daytime stays on the same day`() {
        val effective = provider.today(instantAt(LocalDate.of(2026, 11, 24), LocalTime.of(21, 15)))
        assertEquals(LocalDate.of(2026, 11, 24), effective)
    }

    @Test
    fun `iso round trip is lossless`() {
        val date = LocalDate.of(2026, 11, 24)
        assertEquals(date, provider.fromIso(provider.toIso(date)))
    }
}
