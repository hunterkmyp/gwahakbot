package com.gwahakbot.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime

// 단위 시험 13: 알림 시간 계산.
class ReminderTimeTest {

    @Test
    fun quiet_hours_are_9pm_to_8am() {
        assertTrue(isQuietHour(LocalTime.of(21, 0)))
        assertTrue(isQuietHour(LocalTime.of(23, 59)))
        assertTrue(isQuietHour(LocalTime.of(0, 0)))
        assertTrue(isQuietHour(LocalTime.of(7, 59)))
        assertFalse(isQuietHour(LocalTime.of(8, 0)))
        assertFalse(isQuietHour(LocalTime.of(19, 0)))
        assertFalse(isQuietHour(LocalTime.of(20, 59)))
    }

    @Test
    fun every_choosable_time_is_outside_quiet_hours() {
        for (t in REMINDER_CHOICES) assertFalse(t, isQuietHour(LocalTime.parse(t)))
    }

    @Test
    fun parse_falls_back_to_default_when_invalid_or_out_of_range() {
        assertEquals(LocalTime.of(17, 0), parseReminder("17:00"))
        assertEquals(LocalTime.of(19, 0), parseReminder(null))
        assertEquals(LocalTime.of(19, 0), parseReminder("abc"))
        assertEquals(LocalTime.of(19, 0), parseReminder("22:30"))
        assertEquals(LocalTime.of(19, 0), parseReminder("07:00"))
    }

    @Test
    fun delay_counts_to_today_or_tomorrow() {
        val at = LocalTime.of(19, 0)
        assertEquals(Duration.ofHours(2), delayUntilNext(LocalDateTime.of(2026, 3, 1, 17, 0), at))
        assertEquals(Duration.ofHours(24), delayUntilNext(LocalDateTime.of(2026, 3, 1, 19, 0), at))
        assertEquals(Duration.ofHours(23), delayUntilNext(LocalDateTime.of(2026, 3, 1, 20, 0), at))
        assertEquals(Duration.ofHours(19), delayUntilNext(LocalDateTime.of(2026, 3, 1, 0, 0), at))
    }
}
