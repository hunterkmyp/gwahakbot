package com.gwahakbot.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

// 단위 시험 12: 같은 질문을 이미 맞혔으면 건너뛴다. 진짜 데이터의 same_as도 확인한다.
class KnownQuestionsTest {

    private fun q(id: String, sameAs: String? = null) = Question(
        id = id, chapter = "c", subject = "s", unit = "u", format = "ox",
        question = "?", choices = listOf("a", "b"), answer = 0, explanation = "e", kind = "fact", sameAs = sameAs
    )

    @Test
    fun a_p12_question_is_skipped_when_its_upper_twin_is_known() {
        val stage = listOf(q("p1", "e1"), q("p2", "e2"))
        assertEquals(setOf("p1"), skippableIds(stage, setOf("e1"), emptySet()))
    }

    @Test
    fun an_upper_grade_question_is_skipped_when_its_p12_twin_is_known() {
        val p12 = listOf(q("p1", "e1"), q("p2", "e2"))
        val twins = equivalentKnown(setOf("p1"), p12)
        assertEquals(setOf("e1"), twins)
        val stage = listOf(q("e1"), q("e2"))
        assertEquals(setOf("e1"), skippableIds(stage, setOf("p1"), twins))
    }

    @Test
    fun a_question_already_known_itself_is_skipped_and_unknown_ones_are_kept() {
        val stage = listOf(q("x"), q("y"))
        assertEquals(setOf("x"), skippableIds(stage, setOf("x"), emptySet()))
        assertTrue(skippableIds(stage, emptySet(), emptySet()).isEmpty())
    }

    @Test
    fun real_data_same_as_targets_exist_in_upper_grades() {
        val repo = GameDataRepository { lang, path ->
        try { File("../data/$lang/$path").readText(Charsets.UTF_8) } catch (e: Exception) { (File("../data/$path").takeIf { it.exists() } ?: File("src/main/assets/data/$path")).readText(Charsets.UTF_8) }
    }
        val config = repo.config()
        val p12 = repo.grade(config.grades.first { it.code == "P12" }.file).questions.values
        val upper = listOf("E34", "E56").flatMap { code ->
            repo.grade(config.grades.first { it.code == code }.file).questions.keys
        }.toSet()
        val withTwin = p12.mapNotNull { it.sameAs }
        assertTrue(withTwin.isNotEmpty())
        assertTrue("same_as 대상이 위 학년에 없음", withTwin.all { it in upper })
    }
}
