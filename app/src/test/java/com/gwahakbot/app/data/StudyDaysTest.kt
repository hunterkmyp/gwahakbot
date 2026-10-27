package com.gwahakbot.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// 단위 시험 10-b: 출석과 공부한 날 보너스.
class StudyDaysTest {

    private val earn = mapOf("attendance" to 3, "study_days_7" to 10, "study_days_30" to 50)

    @Test
    fun first_study_of_the_day_gives_attendance() {
        val items = attendanceItems(true, 1, earn, "2026-03-01")
        assertEquals(listOf("attendance"), items.map { it.reason })
        assertEquals(3, items.sumOf { it.amount })
    }

    @Test
    fun second_study_on_the_same_day_gives_nothing() {
        assertTrue(attendanceItems(false, 7, earn, "2026-03-01").isEmpty())
    }

    @Test
    fun seventh_and_thirtieth_study_days_add_bonuses() {
        assertEquals(13, attendanceItems(true, 7, earn, "d").sumOf { it.amount })
        assertEquals(53, attendanceItems(true, 30, earn, "d").sumOf { it.amount })
        assertEquals(3, attendanceItems(true, 8, earn, "d").sumOf { it.amount })
        assertEquals(3, attendanceItems(true, 6, earn, "d").sumOf { it.amount })
    }

    @Test
    fun missing_rules_give_no_cookies() {
        assertTrue(attendanceItems(true, 7, emptyMap(), "d").isEmpty())
    }
}
