package com.gwahakbot.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Random

// 단위 시험 4: 보기를 섞어도 채점(정답 위치)이 맞는지 확인한다.
class QuizLogicTest {

    private fun question(choices: List<String>, answer: Int) = Question(
        id = "q",
        chapter = "c",
        subject = "시험",
        unit = "시험",
        format = "concept",
        question = "문제",
        choices = choices,
        answer = answer,
        explanation = "해설",
        kind = "main"
    )

    @Test
    fun known_order_moves_the_correct_position() {
        // 저장 순서 a, b, c / 정답 b(번호 1). 섞은 순서 [2, 0, 1] → 화면에는 c, a, b.
        val shuffled = ShuffledQuestion(question(listOf("a", "b", "c"), 1), listOf(2, 0, 1))
        assertEquals(listOf("c", "a", "b"), shuffled.choices)
        assertEquals(2, shuffled.correctIndex)
        assertTrue(shuffled.isCorrect(2))
        assertFalse(shuffled.isCorrect(0))
        assertFalse(shuffled.isCorrect(1))
    }

    @Test
    fun same_seed_gives_same_order() {
        val q = question(listOf("a", "b", "c", "d"), 2)
        assertEquals(shuffleChoices(q, Random(7)).order, shuffleChoices(q, Random(7)).order)
    }

    @Test
    fun shuffle_really_changes_the_order_sometimes() {
        val q = question(listOf("a", "b", "c", "d"), 0)
        val orders = (0L until 20L).map { shuffleChoices(q, Random(it)).order }.toSet()
        assertTrue("20번 섞었는데 순서가 한 가지뿐", orders.size > 1)
    }

    @Test
    fun every_real_question_keeps_its_correct_answer_after_shuffle() {
        val repo = GameDataRepository { lang, path ->
        try { File("../data/$lang/$path").readText(Charsets.UTF_8) } catch (e: Exception) { (File("../data/$path").takeIf { it.exists() } ?: File("src/main/assets/data/$path")).readText(Charsets.UTF_8) }
    }
        for (info in repo.config().grades) {
            val grade = repo.grade(info.file)
            for (q in grade.questions.values) {
                for (seed in 0L until 5L) {
                    val s = shuffleChoices(q, Random(seed * 1000 + q.id.hashCode()))
                    assertEquals("${q.id} 보기 구성", q.choices.sorted(), s.choices.sorted())
                    assertEquals("${q.id} 정답 글", q.choices[q.answer], s.choices[s.correctIndex])
                    assertEquals(
                        "${q.id} 정답으로 채점되는 보기 수",
                        1,
                        s.choices.indices.count { s.isCorrect(it) }
                    )
                }
            }
        }
    }
}
