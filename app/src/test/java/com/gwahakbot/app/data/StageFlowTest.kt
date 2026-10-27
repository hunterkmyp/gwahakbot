package com.gwahakbot.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// 단위 시험 7: 스테이지 흐름(틀린 문제는 끝에서 한 번만 다시) 확인.
class StageFlowTest {

    private fun answer(flow: StageFlow, correct: Boolean): StageFlow = flow.record(correct).next()

    @Test
    fun all_correct_finishes_without_retry() {
        var f = StageFlow(listOf("a", "b", "c"))
        f = answer(f, true)
        f = answer(f, true)
        assertFalse(f.isDone)
        f = answer(f, true)
        assertTrue(f.isDone)
        assertEquals(listOf("a", "b", "c"), f.queue)
        assertEquals(3, f.attempts.size)
    }

    @Test
    fun wrong_questions_come_back_once_at_the_end_in_order() {
        var f = StageFlow(listOf("a", "b", "c", "d"))
        f = answer(f, false) // a 오답
        f = answer(f, true)  // b
        f = answer(f, false) // c 오답
        assertFalse(f.inRetry)
        f = answer(f, true)  // d → 본 문제 끝, 다시 풀기 시작
        assertFalse(f.isDone)
        assertTrue(f.inRetry)
        assertEquals(listOf("a", "b", "c", "d", "a", "c"), f.queue)
        assertEquals("a", f.currentId)
        assertEquals(2, f.phaseTotal)
        assertEquals(0, f.phaseIndex)
        f = answer(f, true)  // a 정답
        assertEquals("c", f.currentId)
        assertEquals(1, f.phaseIndex)
        f = answer(f, true)  // c 정답
        assertTrue(f.isDone)
    }

    @Test
    fun a_question_wrong_again_in_retry_is_not_asked_a_third_time() {
        var f = StageFlow(listOf("a", "b"))
        f = answer(f, false) // a 오답
        f = answer(f, true)  // b
        assertEquals(listOf("a", "b", "a"), f.queue)
        f = answer(f, false) // a 다시 풀기에서도 오답
        assertTrue(f.isDone)
        assertEquals(listOf("a", "b", "a"), f.queue)
        assertEquals(3, f.attempts.size)
    }

    @Test
    fun phase_numbers_during_the_main_pass() {
        var f = StageFlow(listOf("a", "b", "c"))
        assertEquals(3, f.phaseTotal)
        assertEquals(0, f.phaseIndex)
        f = answer(f, true)
        assertEquals(1, f.phaseIndex)
        assertFalse(f.inRetry)
    }

    @Test
    fun attempts_remember_every_try_including_the_retry() {
        var f = StageFlow(listOf("a", "b"))
        f = answer(f, false)
        f = answer(f, true)
        f = answer(f, true) // a 다시 풀기 정답
        assertTrue(f.isDone)
        assertEquals(
            listOf(Attempt("a", false), Attempt("b", true), Attempt("a", true)),
            f.attempts
        )
    }
}
