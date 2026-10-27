package com.gwahakbot.app.space

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SpaceQuizTest {
    private val all = parseSpaceQuiz(File("src/main/assets/space_quiz.json").readText(Charsets.UTF_8))

    @Test
    fun dataIsValid() {
        assertTrue(all.size >= 30)
        assertEquals(all.size, all.map { it.id }.toSet().size)
        val cardKeys = SPACE_CARDS.map { it.key }.toSet() + CONSTELLATIONS.map { it.key }.toSet()
        all.forEach { q ->
            assertTrue(q.id, q.answer in q.choices.indices)
            assertTrue(q.id, q.choices.size >= 2 && q.choices.toSet().size == q.choices.size)
            assertTrue(q.id, q.question.isNotBlank() && q.explanation.isNotBlank())
            assertTrue(q.id, q.topic in SPACE_QUIZ_TOPICS)
            assertTrue(q.id, q.card.isEmpty() || q.card in cardKeys)
        }
        SPACE_QUIZ_TOPICS.forEach { t -> assertTrue(t, all.count { it.topic == t } >= SPACE_ROUND_SIZE) }
    }

    @Test
    fun roundKeepsCorrectAnswerAfterShuffle() {
        for (seed in 1L..40L) {
            val r = buildSpaceRound(all, null, SPACE_ROUND_SIZE, seed)
            assertEquals(SPACE_ROUND_SIZE, r.size)
            assertEquals(r.size, r.map { it.q.id }.toSet().size)
            r.forEach { rq ->
                assertEquals(rq.q.choices[rq.q.answer], rq.choices[rq.answer])
                assertEquals(rq.q.choices.toSet(), rq.choices.toSet())
            }
        }
    }

    @Test
    fun roundIsFilteredAndDeterministic() {
        val a = buildSpaceRound(all, "블랙홀", 5, 7L)
        assertTrue(a.all { it.q.topic == "블랙홀" })
        assertEquals(a.map { it.q.id }, buildSpaceRound(all, "블랙홀", 5, 7L).map { it.q.id })
        assertEquals(3, buildSpaceRound(all.take(3), null, 5, 1L).size)
    }
}
