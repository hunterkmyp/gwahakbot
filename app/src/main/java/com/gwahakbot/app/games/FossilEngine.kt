package com.gwahakbot.app.games

import kotlin.random.Random

// 화석 발굴(지뢰 찾기 방식) 규칙.
// 흙 칸을 파면 주변 8칸에 묻힌 화석 수가 숫자로 나온다. 화석이 있는 칸을 그냥 파면 화석이 깨진다(하트 -1).
// 화석이라고 생각되는 칸은 붓(표시)으로 표시한다. 화석이 없는 칸을 모두 파면 발굴 성공.
class FossilEngine(val cols: Int, val rows: Int, val fossils: Int, private val random: Random = Random.Default) {
    enum class Dig { SAFE, BROKE, IGNORED }

    val fossil = BooleanArray(cols * rows)
    val open = BooleanArray(cols * rows)
    val marked = BooleanArray(cols * rows)
    val broken = BooleanArray(cols * rows)
    var placed = false
        private set

    fun idx(r: Int, c: Int) = r * cols + c

    private fun neighbors(i: Int): List<Int> {
        val r = i / cols; val c = i % cols
        val out = ArrayList<Int>(8)
        for (dr in -1..1) for (dc in -1..1) {
            if (dr == 0 && dc == 0) continue
            val nr = r + dr; val nc = c + dc
            if (nr in 0 until rows && nc in 0 until cols) out += idx(nr, nc)
        }
        return out
    }

    fun count(i: Int): Int = neighbors(i).count { fossil[it] }

    /** 첫 칸과 그 주변에는 화석을 두지 않는다(첫 삽은 늘 안전하고 넓게 열리게). */
    fun place(firstTap: Int) {
        val keepOut = neighbors(firstTap).toSet() + firstTap
        val spots = fossil.indices.filter { it !in keepOut }.shuffled(random).take(fossils)
        spots.forEach { fossil[it] = true }
        placed = true
    }

    fun toggleMark(i: Int) { if (!open[i]) marked[i] = !marked[i] }

    fun dig(i: Int): Dig {
        if (open[i] || marked[i]) return Dig.IGNORED
        if (!placed) place(i)
        if (fossil[i]) { open[i] = true; broken[i] = true; return Dig.BROKE }
        // 0이면 주변을 한꺼번에 연다.
        val stack = ArrayDeque<Int>().apply { add(i) }
        while (stack.isNotEmpty()) {
            val j = stack.removeLast()
            if (open[j] || fossil[j]) continue
            open[j] = true; marked[j] = false
            if (count(j) == 0) neighbors(j).forEach { if (!open[it]) stack.add(it) }
        }
        return Dig.SAFE
    }

    fun cleared(): Boolean = placed && fossil.indices.all { fossil[it] || open[it] }
}
