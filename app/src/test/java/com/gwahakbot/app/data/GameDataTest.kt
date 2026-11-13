package com.gwahakbot.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

// 단위 시험 2: data 폴더의 JSON 파일이 앱 모델로 잘 읽히고 서로 맞는지 확인한다.
// 문항 수는 문항을 늘릴 때마다 바뀌므로, 바뀌면 아래 EXPECTED 표만 고친다(2026-10-25: 손 문항 513개 추가).
class GameDataTest {

    private val repo = GameDataRepository { lang, path ->
        try { File("../data/$lang/$path").readText(Charsets.UTF_8) } catch (e: Exception) { (File("../data/$path").takeIf { it.exists() } ?: File("src/main/assets/data/$path")).readText(Charsets.UTF_8) }
    }

    private val expected = mapOf(
        "K" to 665, "P12" to 694, "E34" to 1368, "E56" to 968,
        "M13" to 990, "H1" to 540, "H23" to 675, "AD" to 450
    )

    @Test
    fun config_has_eight_grades() {
        val codes = repo.config().grades.map { it.code }
        assertEquals(listOf("K", "P12", "E34", "E56", "M13", "H1", "H23", "AD"), codes)
    }

    @Test
    fun each_grade_has_expected_question_count() {
        for (g in repo.config().grades) {
            val n = repo.grade(g.file).questions.size
            assertEquals("${g.code} 문항 수", expected[g.code], n)
        }
    }

    @Test
    fun every_question_is_placed_exactly_once() {
        for (g in repo.config().grades) {
            val f = repo.grade(g.file)
            val placed = HashMap<String, Int>()
            for (c in f.chapters) {
                for (s in c.stages) for (id in s) placed[id] = (placed[id] ?: 0) + 1
                for (id in c.practice) placed[id] = (placed[id] ?: 0) + 1
            }
            for (id in f.questions.keys) assertEquals("${g.code} $id 배치 횟수", 1, placed[id] ?: 0)
            for (id in placed.keys) assertTrue("${g.code} $id 문항이 없음", id in f.questions)
        }
    }

    @Test
    fun stages_respect_stage_size_and_choice_rules() {
        for (g in repo.config().grades) {
            val f = repo.grade(g.file)
            for (c in f.chapters) {
                assertTrue("${c.id} 스테이지가 하나도 없음", c.stages.isNotEmpty())
                for (s in c.stages) {
                    assertTrue("${c.id} 빈 스테이지", s.isNotEmpty())
                    assertTrue("${c.id} 스테이지가 ${f.stageSize}문항을 넘음", s.size <= f.stageSize)
                }
            }
            for (q in f.questions.values) {
                assertTrue("${q.id} 보기 개수", q.choices.size in 3..4)
                assertEquals("${q.id} 보기 중복", q.choices.size, q.choices.toSet().size)
                assertTrue("${q.id} 정답 번호", q.answer in q.choices.indices)
            }
        }
    }

    @Test
    fun characters_match_dialogue_and_have_ten_members() {
        val ids = repo.characters().characters.map { it.id }
        assertEquals(10, ids.size)
        assertEquals(10, ids.toSet().size)
        assertEquals(ids.toSet(), repo.dialogue().characters.keys)
    }

    @Test
    fun dialogue_counts_match_categories() {
        val d = repo.dialogue()
        for ((cid, cats) in d.characters) {
            for ((cat, n) in d.categories) {
                assertEquals("$cid.$cat 대사 수", n, cats[cat]?.size ?: 0)
            }
        }
    }

    @Test
    fun reward_earn_rules_are_loaded() {
        val earn = repo.config().rewards.earn
        for (k in listOf("first_correct", "stage_clear", "review_correct", "attendance", "study_days_7", "study_days_30", "chapter_clear")) {
            assertTrue("$k 보상 규칙", (earn[k] ?: 0) > 0)
        }
    }
}
