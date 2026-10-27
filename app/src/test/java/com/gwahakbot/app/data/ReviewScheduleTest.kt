package com.gwahakbot.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

// 단위 시험 9: 오답 상자 날짜 계산. 오늘 날짜를 직접 정해서 며칠이 지난 것처럼 시험한다.
class ReviewScheduleTest {

    private val d0 = LocalDate.of(2026, 3, 1)

    @Test
    fun wrong_answer_enters_box_at_stage_one_due_tomorrow() {
        val e = afterWrong(null, "q1", d0)
        assertEquals(1, e.boxStage)
        assertEquals(d0.plusDays(1), e.nextReview)
        assertEquals(1, e.wrongCount)
        assertFalse(e.graduated)
        assertFalse(isDue(e, d0))            // 오늘은 아직
        assertTrue(isDue(e, d0.plusDays(1))) // 내일부터
    }

    @Test
    fun correct_reviews_follow_1_3_7_14_30_day_intervals_then_graduate() {
        var today = d0
        var e = afterWrong(null, "q1", today)
        val expectedGaps = listOf(3, 7, 14, 30)   // 1단계를 맞히면 3일 뒤, 2단계 → 7일 …
        for ((i, gap) in expectedGaps.withIndex()) {
            today = e.nextReview
            e = afterReview(e, true, today)
            assertEquals(i + 2, e.boxStage)
            assertEquals(today.plusDays(gap.toLong()), e.nextReview)
            assertFalse(e.graduated)
        }
        // 5단계(30일) 복습을 맞히면 졸업, 60일 뒤 재확인.
        today = e.nextReview
        e = afterReview(e, true, today)
        assertTrue(e.graduated)
        assertEquals(today.plusDays(60), e.recheckAt)
        assertFalse(isDue(e, today.plusDays(59)))
        assertTrue(isDue(e, today.plusDays(60)))
    }

    @Test
    fun wrong_review_resets_to_stage_one_and_counts() {
        var e = afterWrong(null, "q1", d0)
        e = afterReview(e, true, d0.plusDays(1))
        e = afterReview(e, true, e.nextReview)
        assertEquals(3, e.boxStage)
        val day = e.nextReview
        e = afterReview(e, false, day)
        assertEquals(1, e.boxStage)
        assertEquals(day.plusDays(1), e.nextReview)
        assertEquals(2, e.wrongCount)
    }

    @Test
    fun recheck_after_graduation_passes_or_returns_to_box() {
        var e = BoxEntry("q", 5, d0, 1, false, null)
        e = afterReview(e, true, d0)
        val recheckDay = e.recheckAt!!
        // 재확인을 맞히면 끝: 더 이상 나오지 않는다.
        val passed = afterReview(e, true, recheckDay)
        assertNull(passed.recheckAt)
        assertTrue(passed.graduated)
        assertFalse(isDue(passed, recheckDay.plusDays(400)))
        // 재확인을 틀리면 1단계로 돌아간다.
        val failed = afterReview(e, false, recheckDay)
        assertFalse(failed.graduated)
        assertEquals(1, failed.boxStage)
        assertTrue(isDue(failed, recheckDay.plusDays(1)))
    }

    @Test
    fun missing_the_wrong_answer_again_in_a_stage_resets_a_graduated_question() {
        val grad = BoxEntry("q", 5, d0, 1, true, d0.plusDays(60))
        val again = afterWrong(grad, "q", d0.plusDays(10))
        assertFalse(again.graduated)
        assertNull(again.recheckAt)
        assertEquals(2, again.wrongCount)
    }

    @Test
    fun overdue_questions_stay_due_even_after_a_long_break() {
        val e = afterWrong(null, "q1", d0)
        assertTrue(isDue(e, d0.plusDays(100)))   // 오래 쉬어도 사라지지 않는다(벌칙 없음)
    }

    @Test
    fun pick_due_is_capped_and_oldest_first() {
        val today = d0.plusDays(20)
        val entries = (1..8).map { i ->
            BoxEntry("q$i", 1, d0.plusDays(i.toLong()), 1, false, null)
        } + BoxEntry("future", 1, today.plusDays(1), 1, false, null)
        val picked = pickDue(entries, today, 5)
        assertEquals(listOf("q1", "q2", "q3", "q4", "q5"), picked.map { it.questionId })
        assertEquals(2, pickDue(entries, today, 2).size)
        assertTrue(pickDue(entries, today, 0).isEmpty())
        assertTrue("내일 차례는 제외", picked.none { it.questionId == "future" })
    }

    @Test
    fun ties_prefer_more_wrong_answers() {
        val today = d0.plusDays(5)
        val a = BoxEntry("a", 1, d0.plusDays(1), 1, false, null)
        val b = BoxEntry("b", 1, d0.plusDays(1), 3, false, null)
        assertEquals(listOf("b", "a"), pickDue(listOf(a, b), today, 5).map { it.questionId })
    }
}
