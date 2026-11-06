package com.gwahakbot.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

// "처음 맞힌 문제" 쿠키는 문제마다 처음 고른 답이 맞은 경우에만 준다(결과 화면의 정답 개수와 같은 기준).
class StageScoringFirstTryTest {
    private val earn = mapOf("first_correct" to 1, "stage_clear" to 5, "chapter_clear" to 10)

    private fun award(attempts: List<Attempt>, already: Set<String> = emptySet()) =
        scoreStage(attempts, already, false, false, earn, "s", "c")

    @Test fun 틀렸다가_다시_맞힌_문제는_쿠키가_없다() {
        val a = award(listOf(Attempt("q1", false), Attempt("q1", true), Attempt("q2", true)))
        assertEquals(1, a.countOf("first_correct"))
        assertEquals(1, a.total)
    }

    @Test fun 처음부터_맞힌_문제는_모두_센다() {
        val a = award(listOf(Attempt("q1", true), Attempt("q2", true), Attempt("q3", true)))
        assertEquals(3, a.countOf("first_correct"))
    }

    @Test fun 예전에_받은_문제는_다시_주지_않는다() {
        val a = award(listOf(Attempt("q1", true), Attempt("q2", true)), already = setOf("q1"))
        assertEquals(1, a.countOf("first_correct"))
    }

    @Test fun 같은_문제를_두_번_맞혀도_한_번만_센다() {
        val a = award(listOf(Attempt("q1", true), Attempt("q1", true)))
        assertEquals(1, a.countOf("first_correct"))
    }
}
