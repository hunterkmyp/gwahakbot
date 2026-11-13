package com.gwahakbot.app.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// 단위 시험 8: 스테이지 쿠키 계산(처음 맞힌 문제, 스테이지 완료, 단원 완료) 확인.
class StageScoringTest {

    private val earn = mapOf("first_correct" to 1, "stage_clear" to 5, "chapter_clear" to 20)

    private fun score(
        attempts: List<Attempt>,
        already: Set<String> = emptySet(),
        firstCompletion: Boolean = true,
        chapterCleared: Boolean = false
    ) = scoreStage(attempts, already, firstCompletion, chapterCleared, earn, "C1#0", "C1")

    @Test
    fun perfect_new_stage_gives_one_per_question_plus_stage_clear() {
        val a = listOf(Attempt("a", true), Attempt("b", true), Attempt("c", true))
        val award = score(a)
        assertEquals(3, award.amountOf("first_correct"))
        assertEquals(5, award.amountOf("stage_clear"))
        assertEquals(8, award.total)
    }

    // 결과 화면의 정답 개수와 같은 기준: 처음 고른 답이 맞은 문제만 센다. 틀렸다가 다시 맞힌 문제는 쿠키가 없다.
    @Test
    fun a_question_fixed_in_the_retry_gives_no_cookie() {
        val a = listOf(Attempt("a", false), Attempt("b", true), Attempt("a", true))
        val award = score(a)
        assertEquals(1, award.countOf("first_correct"))
        assertEquals(6, award.total)
    }

    @Test
    fun wrong_answers_give_no_question_cookie() {
        val a = listOf(Attempt("a", false), Attempt("a", false))
        val award = score(a)
        assertEquals(0, award.countOf("first_correct"))
        assertEquals(5, award.total)
    }

    @Test
    fun already_known_questions_give_no_cookie_again() {
        val a = listOf(Attempt("a", true), Attempt("b", true))
        val award = score(a, already = setOf("a"))
        assertEquals(1, award.countOf("first_correct"))
        assertEquals(6, award.total)
    }

    @Test
    fun replaying_a_finished_stage_gives_no_clear_cookie() {
        val a = listOf(Attempt("a", true))
        val award = score(a, already = setOf("a"), firstCompletion = false)
        assertEquals(0, award.total)
        assertTrue(award.items.isEmpty())
    }

    @Test
    fun finishing_the_last_stage_of_a_chapter_adds_the_chapter_bonus() {
        val award = score(listOf(Attempt("a", true)), chapterCleared = true)
        assertEquals(20, award.amountOf("chapter_clear"))
        assertEquals(26, award.total)
    }

    @Test
    fun zero_valued_or_missing_rewards_are_left_out() {
        val award = scoreStage(listOf(Attempt("a", true)), emptySet(), true, true, emptyMap(), "k", "c")
        assertTrue(award.items.isEmpty())
    }

    @Test
    fun cookie_amounts_come_from_the_real_config() {
        val repo = GameDataRepository { lang, path ->
        try { File("../data/$lang/$path").readText(Charsets.UTF_8) } catch (e: Exception) { (File("../data/$path").takeIf { it.exists() } ?: File("src/main/assets/data/$path")).readText(Charsets.UTF_8) }
    }
        val realEarn = repo.config().rewards.earn
        val award = scoreStage(
            listOf(Attempt("a", true), Attempt("b", true)),
            emptySet(), true, false, realEarn, "k", "c"
        )
        assertEquals(2 * realEarn.getValue("first_correct") + realEarn.getValue("stage_clear"), award.total)
    }
}
