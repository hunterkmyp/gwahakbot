package com.gwahakbot.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Random

// 단위 시험 6: 같은 대사가 10번 안에 다시 나오지 않는지 확인한다.
class DialogueHistoryTest {

    private val keep = 10

    @Test
    fun thirty_lines_never_repeat_within_ten_picks() {
        val lines = List(30) { "대사$it" }
        val history = DialogueHistory(keep, Random(1))
        val picked = (1..3000).map { history.pick("photy", "correct", lines)!! }
        for (i in picked.indices) {
            val from = maxOf(0, i - keep)
            val window = picked.subList(from, i)
            assertTrue("${i}번째 '${picked[i]}'가 최근 10번 안에 또 나옴", picked[i] !in window)
        }
    }

    @Test
    fun ten_lines_use_all_before_repeating() {
        // 대사가 10개뿐인 항목(예: 스테이지 완료): 10개를 다 쓴 다음에야 다시 나온다.
        val lines = List(10) { "완료$it" }
        val history = DialogueHistory(keep, Random(2))
        repeat(20) {
            val round = (1..10).map { history.pick("luna", "stage_clear", lines)!! }
            assertEquals("한 바퀴에 10개가 모두 나와야 함", 10, round.toSet().size)
        }
    }

    @Test
    fun the_same_line_is_never_picked_twice_in_a_row() {
        val lines = List(10) { "x$it" }
        val history = DialogueHistory(keep, Random(3))
        val picked = (1..500).map { history.pick("pi", "stage_clear", lines)!! }
        for (i in 1 until picked.size) {
            assertTrue("연속으로 같은 대사: ${picked[i]}", picked[i] != picked[i - 1])
        }
    }

    @Test
    fun histories_are_kept_separately_per_character_and_category() {
        val lines = List(12) { "대사$it" }
        val history = DialogueHistory(keep, Random(4))
        // 정답 대사를 많이 골라도 오답 대사의 기억에는 영향이 없다.
        repeat(5) { history.pick("echo", "correct", lines) }
        val firstWrong = (1..11).map { history.pick("echo", "wrong", lines)!! }
        assertEquals(11, firstWrong.toSet().size)
    }

    @Test
    fun saved_recent_numbers_are_respected_and_changes_are_reported() {
        val lines = List(12) { "대사$it" }
        val saved = mapOf("luna/correct" to listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9))
        val changes = mutableListOf<Pair<String, List<Int>>>()
        val history = DialogueHistory(keep, Random(5), saved) { key, recent -> changes += key to recent }
        // 앱을 껐다 켠 뒤에도 저장해 둔 최근 10개(0~9)는 피한다: 남은 것은 10, 11뿐.
        val first = history.pick("luna", "correct", lines)!!
        assertTrue(first == "대사10" || first == "대사11")
        assertEquals(1, changes.size)
        assertEquals("luna/correct", changes[0].first)
        assertEquals(keep, changes[0].second.size)
        assertEquals(lines.indexOf(first), changes[0].second.last())
    }

    @Test
    fun empty_lines_give_null() {
        assertNull(DialogueHistory().pick("photy", "correct", emptyList()))
        assertNotNull(DialogueHistory().pick("photy", "correct", listOf("하나")))
    }

    @Test
    fun real_data_has_enough_correct_and_wrong_lines_for_every_mascot() {
        val repo = GameDataRepository { lang, path ->
        try {
            File("../data/$lang/$path").readText(Charsets.UTF_8)
        } catch (e: Exception) {
            (File("../data/$path").takeIf { it.exists() } ?: File("src/main/assets/data/$path")).readText(Charsets.UTF_8)
        }
    }
        val dialogue = repo.dialogue()
        val characters = repo.characters().characters
        assertEquals(10, characters.size)
        for (c in characters) {
            val byCategory = dialogue.characters[c.id]
            assertNotNull("${c.id} 대사 없음", byCategory)
            for (category in listOf("correct", "wrong")) {
                val lines = byCategory!![category].orEmpty()
                assertTrue("${c.id}/$category 대사가 ${keep + 1}개 미만", lines.size > keep)
                assertEquals("${c.id}/$category 같은 대사가 겹침", lines.size, lines.toSet().size)
            }
        }
    }
}
