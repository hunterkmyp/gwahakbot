package com.gwahakbot.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

// 단위 시험 3: 학습 지도에서 스테이지의 잠김·열림·완료가 규칙대로 계산되는지 확인한다.
class StageMapTest {

    private fun chapter(id: String, stageCount: Int) = Chapter(
        id = id,
        title = id,
        area = "시험",
        mascot = "photy",
        stages = List(stageCount) { listOf("q$it") },
        practice = emptyList()
    )

    private val chapters = listOf(chapter("A", 3), chapter("B", 2))

    @Test
    fun only_first_stage_is_open_at_start() {
        val s = stageStatuses(chapters, emptySet())
        assertEquals(5, s.size)
        assertEquals(StageStatus.OPEN, s[stageKey("A", 0)])
        assertEquals(StageStatus.LOCKED, s[stageKey("A", 1)])
        assertEquals(StageStatus.LOCKED, s[stageKey("A", 2)])
        assertEquals(StageStatus.LOCKED, s[stageKey("B", 0)])
        assertEquals(StageStatus.LOCKED, s[stageKey("B", 1)])
    }

    @Test
    fun finishing_a_stage_opens_the_next_one() {
        val s = stageStatuses(chapters, setOf(stageKey("A", 0)))
        assertEquals(StageStatus.DONE, s[stageKey("A", 0)])
        assertEquals(StageStatus.OPEN, s[stageKey("A", 1)])
        assertEquals(StageStatus.LOCKED, s[stageKey("A", 2)])
    }

    @Test
    fun last_stage_of_a_chapter_opens_the_next_chapter() {
        val done = setOf(stageKey("A", 0), stageKey("A", 1), stageKey("A", 2))
        val s = stageStatuses(chapters, done)
        assertEquals(StageStatus.OPEN, s[stageKey("B", 0)])
        assertEquals(StageStatus.LOCKED, s[stageKey("B", 1)])
    }

    @Test
    fun everything_done_means_nothing_open() {
        val all = chapters.flatMap { c -> c.stages.indices.map { stageKey(c.id, it) } }.toSet()
        val s = stageStatuses(chapters, all)
        assertTrue(s.values.all { it == StageStatus.DONE })
    }

    @Test
    fun real_data_has_exactly_one_open_stage_and_it_is_the_first() {
        val repo = GameDataRepository { lang, path ->
        try { File("../data/$lang/$path").readText(Charsets.UTF_8) } catch (e: Exception) { File("../data/$path").readText(Charsets.UTF_8) }
    }
        for (info in repo.config().grades) {
            val grade = repo.grade(info.file)
            val s = stageStatuses(grade.chapters, emptySet())
            assertEquals("${info.code} 스테이지 수", grade.chapters.sumOf { it.stages.size }, s.size)
            assertEquals("${info.code} 열린 스테이지 수", 1, s.values.count { it == StageStatus.OPEN })
            assertEquals(
                "${info.code} 첫 스테이지",
                StageStatus.OPEN,
                s[stageKey(grade.chapters.first().id, 0)]
            )
        }
    }
}
