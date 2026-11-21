package com.gwahakbot.app.games

import kotlin.random.Random

// 합치기(2048 방식) 규칙. 칸 값 0 = 빈칸, 1.. = 단계. 같은 단계 두 개가 부딪히면 한 단계 올라간다.
class MergeEngine(val size: Int = 4, private val random: Random = Random.Default) {
    enum class Dir { UP, DOWN, LEFT, RIGHT }

    val grid = IntArray(size * size)
    var score = 0
        private set
    /** 지금까지 만든 가장 높은 단계. */
    var best = 0
        private set

    operator fun get(r: Int, c: Int) = grid[r * size + c]
    operator fun set(r: Int, c: Int, v: Int) { grid[r * size + c] = v; if (v > best) best = v }

    fun spawn(): Boolean {
        val free = grid.indices.filter { grid[it] == 0 }
        if (free.isEmpty()) return false
        val i = free[random.nextInt(free.size)]
        grid[i] = if (random.nextInt(10) == 0) 2 else 1
        if (grid[i] > best) best = grid[i]
        return true
    }

    /** 한 줄(앞쪽으로 미는 순서)을 밀고 합친다. */
    private fun slideLine(line: IntArray): IntArray {
        val vals = line.filter { it != 0 }
        val out = ArrayList<Int>()
        var i = 0
        while (i < vals.size) {
            if (i + 1 < vals.size && vals[i] == vals[i + 1]) {
                val v = vals[i] + 1
                out += v; score += 1 shl v; i += 2
            } else { out += vals[i]; i++ }
        }
        while (out.size < line.size) out += 0
        return out.toIntArray()
    }

    /** 밀기. 하나라도 움직였으면 true. */
    fun move(d: Dir): Boolean {
        var moved = false
        for (k in 0 until size) {
            val idx = IntArray(size) { j ->
                when (d) {
                    Dir.LEFT -> k * size + j
                    Dir.RIGHT -> k * size + (size - 1 - j)
                    Dir.UP -> j * size + k
                    Dir.DOWN -> (size - 1 - j) * size + k
                }
            }
            val before = IntArray(size) { grid[idx[it]] }
            val after = slideLine(before)
            for (j in 0 until size) {
                if (grid[idx[j]] != after[j]) moved = true
                grid[idx[j]] = after[j]
                if (after[j] > best) best = after[j]
            }
        }
        return moved
    }

    fun canMove(): Boolean {
        if (grid.any { it == 0 }) return true
        for (r in 0 until size) for (c in 0 until size) {
            val v = this[r, c]
            if (c + 1 < size && this[r, c + 1] == v) return true
            if (r + 1 < size && this[r + 1, c] == v) return true
        }
        return false
    }
}
