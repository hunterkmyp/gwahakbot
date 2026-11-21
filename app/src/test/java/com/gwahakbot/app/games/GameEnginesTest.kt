package com.gwahakbot.app.games

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEnginesTest {

    // ── 스도쿠 ──
    @Test
    fun sudoku_solution_is_valid_and_puzzle_unique() {
        for ((n, remove) in listOf(4 to 6, 4 to 11, 6 to 22)) {
            repeat(5) { s ->
                val e = SudokuEngine(n, Random(s))
                e.generate(remove)
                val sol = e.solution.copyOf()
                for (i in sol.indices) assertTrue("n=$n", e.canPlace(sol, i, sol[i]))
                assertEquals(1, e.countSolutions(e.board.copyOf(), 2))
                assertTrue(e.board.count { it == 0 } >= 1)
            }
        }
    }

    @Test
    fun sudoku_detects_conflict_and_solved() {
        val e = SudokuEngine(4, Random(1)); e.generate(4)
        val blank = e.board.indexOfFirst { it == 0 }
        e.solution.copyInto(e.board)
        assertTrue(e.solved())
        val r = blank / 4
        val other = (0 until 4).map { r * 4 + it }.first { it != blank }
        e.board[blank] = e.board[other]
        assertFalse(e.solved())
        assertTrue(blank in e.conflicts())
    }

    // ── 합치기 ──
    @Test
    fun merge_combines_pairs_once() {
        val m = MergeEngine(4, Random(1))
        m[0, 0] = 1; m[0, 1] = 1; m[0, 2] = 1; m[0, 3] = 1
        assertTrue(m.move(MergeEngine.Dir.LEFT))
        assertEquals(listOf(2, 2, 0, 0), (0 until 4).map { m[0, it] })
        assertTrue(m.move(MergeEngine.Dir.LEFT))
        assertEquals(3, m[0, 0])
        assertEquals(3, m.best)
    }

    @Test
    fun merge_detects_stuck() {
        val m = MergeEngine(2, Random(1))
        m[0, 0] = 1; m[0, 1] = 2; m[1, 0] = 2; m[1, 1] = 1
        assertFalse(m.canMove())
        assertFalse(m.move(MergeEngine.Dir.LEFT))
    }

    // ── 화석 발굴 ──
    @Test
    fun fossil_first_dig_is_safe_and_counts_match() {
        val f = FossilEngine(8, 8, 9, Random(3))
        val first = f.idx(4, 4)
        assertEquals(FossilEngine.Dig.SAFE, f.dig(first))
        assertEquals(9, f.fossil.count { it })
        assertFalse(f.fossil[first])
        assertEquals(0, f.count(first))
        // 화석이 아닌 칸을 모두 파면 성공
        for (i in f.fossil.indices) if (!f.fossil[i]) f.dig(i)
        assertTrue(f.cleared())
    }

    @Test
    fun fossil_dig_on_fossil_breaks_it() {
        val f = FossilEngine(7, 7, 5, Random(5))
        f.dig(0)
        val fossilAt = f.fossil.indexOfFirst { it }
        assertEquals(FossilEngine.Dig.BROKE, f.dig(fossilAt))
        assertTrue(f.broken[fossilAt])
        // 표시한 칸은 파지 않는다
        val other = f.fossil.indices.first { f.fossil[it] && it != fossilAt }
        f.toggleMark(other)
        assertEquals(FossilEngine.Dig.IGNORED, f.dig(other))
    }

    // ── 먹이 찾기 ──
    @Test
    fun snake_eats_grows_and_crashes_into_wall() {
        val s = SnakeEngine(6, 6, wrap = false, random = Random(1))
        val head = s.body.first()
        s.foods.clear()
        s.foods[SnakeEngine.Cell(head.x, head.y - 1)] = true to 0
        assertEquals(SnakeEngine.Result.ATE_GOOD, s.step())
        val len = s.body.size
        s.step()
        assertEquals(len + 1, s.body.size)
        var r = SnakeEngine.Result.MOVED
        repeat(10) { if (r != SnakeEngine.Result.CRASH) r = s.step() }
        assertEquals(SnakeEngine.Result.CRASH, r)
    }

    @Test
    fun snake_wraps_on_easy() {
        val s = SnakeEngine(6, 6, wrap = true, random = Random(1))
        s.foods.clear()
        repeat(12) { assertTrue(s.step() != SnakeEngine.Result.CRASH) }
    }
}
