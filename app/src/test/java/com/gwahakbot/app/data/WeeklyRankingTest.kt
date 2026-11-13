package com.gwahakbot.app.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

// 단위 시험 10-a: 파이썬 도구(tools/weekly_rank.py)가 만든 기준 값과 Kotlin 계산이 같은지 확인한다.
class WeeklyRankingTest {

    private val json = Json { ignoreUnknownKeys = true }
    private val cfg: WeeklyRankingConfig = GameDataRepository { lang, path ->
        try { File("../data/$lang/$path").readText(Charsets.UTF_8) } catch (e: Exception) { (File("../data/$path").takeIf { it.exists() } ?: File("src/main/assets/data/$path")).readText(Charsets.UTF_8) }
    }.config().weeklyRanking!!

    @Test
    fun fnv1a_matches_known_values() {
        assertEquals(0x811C9DC5L, fnv1a(""))
        assertEquals(0xE40C292CL, fnv1a("a"))
        assertEquals(0xBF9CF968L, fnv1a("foobar"))
    }

    @Test
    fun matches_python_reference_vectors() {
        val root = json.parseToJsonElement(File("../tools/ranking_vectors.json").readText(Charsets.UTF_8)).jsonObject
        val cases = root.getValue("cases").jsonArray
        assertTrue(cases.size >= 12)
        for (c in cases) {
            val o = c.jsonObject
            val week = o.getValue("week").jsonPrimitive.content
            val my = o.getValue("my_score").jsonPrimitive.int
            val exp = o.getValue("expected").jsonObject
            val result = rank(my, week, cfg)
            val label = "week=$week my=$my"

            val expPlace = exp.getValue("place")
            if (expPlace is JsonNull) assertNull("$label place", result.place)
            else assertEquals("$label place", expPlace.jsonPrimitive.int, result.place)

            val expGap = exp.getValue("gap_to_above")
            if (expGap is JsonNull) assertNull("$label gap", result.gapToAbove)
            else assertEquals("$label gap", expGap.jsonPrimitive.int, result.gapToAbove)

            val order: JsonArray = exp.getValue("order").jsonArray
            assertEquals("$label order size", order.size, result.rows.size)
            for ((i, e) in order.withIndex()) {
                val pair = e.jsonArray
                assertEquals("$label row $i key", pair[0].jsonPrimitive.content, result.rows[i].key)
                assertEquals("$label row $i score", pair[1].jsonPrimitive.int, result.rows[i].score)
            }
        }
    }

    @Test
    fun week_starts_on_monday_in_seoul_time() {
        fun start(t: ZonedDateTime) = weekStartOf(t.toInstant().toEpochMilli())
        val seoul = ZoneId.of("Asia/Seoul")
        assertEquals(LocalDate.of(2026, 10, 19), start(ZonedDateTime.of(2026, 10, 25, 23, 59, 0, 0, seoul)))
        assertEquals(LocalDate.of(2026, 10, 26), start(ZonedDateTime.of(2026, 10, 26, 0, 0, 0, 0, seoul)))
        // UTC 2026-10-25 15:00 = 서울 10-26 0시
        assertEquals(LocalDate.of(2026, 10, 26), start(ZonedDateTime.of(2026, 10, 25, 15, 0, 0, 0, ZoneOffset.UTC)))
    }

    @Test
    fun week_range_covers_exactly_seven_days() {
        val (from, to) = weekRangeMillis(LocalDate.of(2026, 10, 19))
        assertEquals(7L * 24 * 3600 * 1000, to - from)
        assertEquals(LocalDate.of(2026, 10, 19), weekStartOf(from))
        assertEquals(LocalDate.of(2026, 10, 25), weekStartOf(to - 1).plusDays(6))
        assertEquals(LocalDate.of(2026, 10, 26), weekStartOf(to))
    }

    @Test
    fun zero_score_hides_the_place_and_ties_favor_the_child() {
        val week = "2026-10-19"
        assertNull(rank(0, week, cfg).place)
        val top = rank(0, week, cfg).rows.first().score
        val tie = rank(top, week, cfg)
        assertEquals(1, tie.place)
        assertEquals(0, tie.gapToAbove)
        assertEquals("me", tie.rows.first().key)
    }

    @Test
    fun friend_names_are_unique_stable_and_end_with_the_mascot_name() {
        val names = friendNames("abc12345", cfg)
        assertEquals(20, names.size)
        assertEquals(20, names.values.toSet().size)
        for (m in cfg.members) assertTrue(names.getValue(m.key).endsWith(m.nameKo))
        assertEquals(names, friendNames("abc12345", cfg))
        assertNotNull(friendNames("other-seed", cfg))
    }
}
