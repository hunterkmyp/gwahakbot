package com.gwahakbot.app.data

import com.gwahakbot.app.data.db.CookieLedger
import com.gwahakbot.app.data.db.DailyLog
import com.gwahakbot.app.data.db.QuestionProgress
import com.gwahakbot.app.data.db.Report
import com.gwahakbot.app.data.db.StageProgress
import com.gwahakbot.app.data.db.WrongBox
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

// 단위 시험 15: 내보낸 기록 파일을 다시 읽으면 똑같은지, 엉뚱한 파일은 막는지 확인한다.
class BackupTest {

    private fun sample() = BackupFile(
        exportedAt = 1_700_000_000_000,
        profile = ProfileBackup("E34", "하늘", "19:00", "0a1b2c3d", true),
        stageProgress = listOf(StageProgress("E34", "c1", 0, 1000, 5, 6)),
        questionProgress = listOf(QuestionProgress("q1", 2, 1, 1, 500L, 900L), QuestionProgress("q2", 1, 0, 1, null, 900L)),
        wrongBox = listOf(WrongBox("q2", 2, "2026-03-04", 800L, 1, false, null), WrongBox("q3", 5, "2026-05-01", null, 2, true, "2026-05-01")),
        dailyLog = listOf(DailyLog("2026-03-01", 1, 0, 6, 9, true)),
        cookieLedger = listOf(CookieLedger(7, 1000L, 5, "stage_clear", "c1#0"), CookieLedger(8, 1000L, 3, "attendance", null)),
        reports = listOf(Report(1, "q2", "정답이 이상해요", "", 1200L))
    )

    @Test
    fun round_trip_keeps_everything() {
        val original = sample()
        val back = decodeBackup(encodeBackup(original))
        assertEquals(original, back)
    }

    @Test
    fun summary_counts_days_cookies_and_stages() {
        assertEquals("공부한 날 1일, 쿠키 8개, 끝낸 스테이지 1개", summarize(sample()))
    }

    @Test
    fun rejects_files_that_are_not_ours() {
        for (bad in listOf("", "hello", "{}", """{"app":"other","exportedAt":1,"profile":{}}""")) {
            try {
                decodeBackup(bad)
                fail("받아들이면 안 됨: $bad")
            } catch (e: IllegalArgumentException) {
                assertTrue(e.message!!.contains("과학봇"))
            }
        }
    }

    @Test
    fun rejects_newer_versions() {
        val text = encodeBackup(sample()).replace("\"version\": 1", "\"version\": 99")
        try {
            decodeBackup(text)
            fail("새 버전은 막아야 함")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("새 버전"))
        }
    }

    @Test
    fun reports_file_contains_the_reports() {
        val text = encodeReports(sample().reports, 5L)
        assertTrue(text.contains("정답이 이상해요"))
        assertTrue(text.contains("gwahakbot"))
    }
}
