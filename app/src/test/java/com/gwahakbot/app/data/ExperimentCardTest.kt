package com.gwahakbot.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

// 단위 시험 5: 실험 카드와 '어른과 함께' 표시가 데이터대로 나오는지 확인한다.
class ExperimentCardTest {

    private val repo = GameDataRepository { lang, path ->
        try { File("../data/$lang/$path").readText(Charsets.UTF_8) } catch (e: Exception) { (File("../data/$path").takeIf { it.exists() } ?: File("src/main/assets/data/$path")).readText(Charsets.UTF_8) }
    }

    private fun allQuestions(): List<Question> =
        repo.config().grades.flatMap { repo.grade(it.file).questions.values }

    @Test
    fun every_adult_needed_question_shows_the_adult_badge() {
        val adult = allQuestions().filter { it.adultNeeded }
        assertTrue("보호자 동반 문항이 없음", adult.isNotEmpty())
        for (q in adult) {
            assertTrue("${q.id} 실험 카드가 안 나옴", hasExperimentCard(q))
            assertTrue("${q.id} 어른과 함께 표시가 안 나옴", needsAdult(q))
        }
    }

    @Test
    fun every_card_question_has_materials_steps_and_safety() {
        for (q in allQuestions().filter { it.format == "card" }) {
            val m = q.method
            assertTrue("${q.id} method 없음", m != null)
            assertTrue("${q.id} 준비물 없음", m!!.materials.isNotEmpty())
            assertTrue("${q.id} 방법 없음", m.steps.isNotEmpty())
            assertTrue("${q.id} 안전 문구 없음", m.safety.isNotBlank())
            assertTrue("${q.id} 실험 카드로 안 잡힘", hasExperimentCard(q))
        }
    }

    @Test
    fun concept_questions_have_no_card() {
        for (q in allQuestions().filter { it.format != "card" }) {
            assertFalse("${q.id} 개념 문항에 카드가 나옴", hasExperimentCard(q))
            assertFalse("${q.id} 개념 문항에 어른 표시가 나옴", needsAdult(q))
        }
    }
}
