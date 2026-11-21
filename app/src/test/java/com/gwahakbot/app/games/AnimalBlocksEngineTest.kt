package com.gwahakbot.app.games

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random

class AnimalBlocksEngineTest {

    @Test
    fun three_in_a_row_clears_and_scores() {
        val e = AnimalBlocksEngine(6, 12, Random(1))
        e[11, 0] = 2; e[11, 1] = 2; e[11, 2] = 2; e[11, 3] = 1
        val m = e.findMatches()
        assertEquals(3, m.size)
        e.clear(m, 1)
        assertEquals(-1, e[11, 0]); assertEquals(1, e[11, 3])
        assertEquals(30, e.score)
    }

    @Test
    fun two_same_do_not_clear() {
        val e = AnimalBlocksEngine(6, 12, Random(1))
        e[11, 0] = 2; e[11, 1] = 2; e[10, 3] = 2
        assertTrue(e.findMatches().isEmpty())
    }

    @Test
    fun gravity_then_combo() {
        val e = AnimalBlocksEngine(6, 12, Random(1))
        // 아래 줄 0 0 0 이 사라지면, 위에 떠 있던 1 1 이 내려와 옆의 1과 이어져 한 번 더 사라진다.
        e[11, 0] = 0; e[11, 1] = 0; e[11, 2] = 0; e[11, 3] = 1
        e[10, 1] = 1; e[10, 2] = 1; e[11, 4] = 3
        var combo = 0
        while (true) {
            val m = e.findMatches(); if (m.isEmpty()) break
            combo++; e.clear(m, combo); e.applyGravity()
        }
        assertEquals(2, combo)
        assertEquals(-1, e[11, 3])
        assertEquals(3, e[11, 4])
    }

    @Test
    fun piece_stays_inside_and_locks() {
        val e = AnimalBlocksEngine(6, 12, Random(3))
        assertTrue(e.spawn())
        repeat(10) { e.move(-1) }
        assertEquals(0, e.piece!!.c)
        e.rotate()
        assertTrue(e.piece!!.bc in 0 until 6)
        e.hardDrop()
        val p = e.piece!!
        e.lock()
        assertTrue(e[p.r, p.c] != -1 && e[p.br, p.bc] != -1)
    }

    @Test
    fun different_photos_of_same_animal_still_match() {
        // 중급 이상: 같은 '개'라도 진돗개·시바견처럼 사진(look)이 달라도 붙으면 사라진다.
        val e = AnimalBlocksEngine(6, 12, Random(7), looksOf = { 5 })
        e[11, 0] = 0; e[11, 1] = 0; e[11, 2] = 0
        e.look[11 * 6 + 0] = 0; e.look[11 * 6 + 1] = 3; e.look[11 * 6 + 2] = 4
        assertEquals(3, e.findMatches().size)
    }

    @Test
    fun looks_stay_within_range_and_follow_gravity() {
        val e = AnimalBlocksEngine(6, 12, Random(9), looksOf = { k -> k + 1 })
        repeat(30) {
            if (!e.spawn()) return
            val p = e.piece!!
            assertTrue(p.aLook < p.a + 1 && p.bLook < p.b + 1)
            e.hardDrop(); e.lock()
            while (true) { val m = e.findMatches(); if (m.isEmpty()) break; e.clear(m, 1); e.applyGravity() }
        }
        for (i in e.grid.indices) if (e.grid[i] >= 0) assertTrue(e.look[i] < e.grid[i] + 1)
    }

    @Test
    fun full_column_ends_game() {
        val e = AnimalBlocksEngine(6, 12, Random(5))
        val c = 6 / 2 - 1
        for (r in 0 until 12) e[r, c] = r % 4
        assertFalse(e.spawn())
        assertTrue(e.gameOver)
    }
}
