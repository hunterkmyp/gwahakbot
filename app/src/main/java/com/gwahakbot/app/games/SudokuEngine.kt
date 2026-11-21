package com.gwahakbot.app.games

import kotlin.random.Random

// 동물 스도쿠 규칙. n×n 판(4×4는 2×2 상자, 6×6은 가로 3 × 세로 2 상자).
// 가로줄·세로줄·상자마다 같은 동물이 한 번씩만 들어간다. 값 0 = 빈칸, 1..n = 동물.
class SudokuEngine(val n: Int, private val random: Random = Random.Default) {
    val boxW = if (n == 6) 3 else 2
    val boxH = 2

    val solution = IntArray(n * n)
    val board = IntArray(n * n)
    val given = BooleanArray(n * n)

    fun idx(r: Int, c: Int) = r * n + c

    /** 완성된 답을 만들고, 답이 하나뿐인 동안 칸을 지운다(remove개까지). */
    fun generate(remove: Int) {
        // 기본 패턴 → 줄·묶음·숫자를 섞는다.
        val base = Array(n) { r -> IntArray(n) { c -> (boxW * (r % boxH) + r / boxH + c) % n + 1 } }
        val bands = (0 until n / boxH).shuffled(random)
        val rows = bands.flatMap { b -> (0 until boxH).shuffled(random).map { b * boxH + it } }
        val stacks = (0 until n / boxW).shuffled(random)
        val cols = stacks.flatMap { s -> (0 until boxW).shuffled(random).map { s * boxW + it } }
        val sym = (1..n).shuffled(random)
        for (r in 0 until n) for (c in 0 until n) solution[idx(r, c)] = sym[base[rows[r]][cols[c]] - 1]
        solution.copyInto(board)
        var removed = 0
        for (i in (0 until n * n).shuffled(random)) {
            if (removed >= remove) break
            val keep = board[i]
            board[i] = 0
            if (countSolutions(board.copyOf(), 2) == 1) removed++ else board[i] = keep
        }
        for (i in board.indices) given[i] = board[i] != 0
    }

    fun canPlace(b: IntArray, i: Int, v: Int): Boolean {
        val r = i / n; val c = i % n
        for (k in 0 until n) {
            if (k != c && b[idx(r, k)] == v) return false
            if (k != r && b[idx(k, c)] == v) return false
        }
        val br = r / boxH * boxH; val bc = c / boxW * boxW
        for (rr in br until br + boxH) for (cc in bc until bc + boxW) {
            val j = idx(rr, cc)
            if (j != i && b[j] == v) return false
        }
        return true
    }

    /** 답의 개수를 limit까지만 센다. */
    fun countSolutions(b: IntArray, limit: Int): Int {
        val i = b.indexOfFirst { it == 0 }
        if (i < 0) return 1
        var total = 0
        for (v in 1..n) {
            if (canPlace(b, i, v)) {
                b[i] = v
                total += countSolutions(b, limit - total)
                b[i] = 0
                if (total >= limit) return total
            }
        }
        return total
    }

    /** 지금 놓인 값이 규칙과 부딪히는 칸들. */
    fun conflicts(): Set<Int> = board.indices.filter { board[it] != 0 && !canPlace(board, it, board[it]) }.toSet()

    fun solved(): Boolean = board.all { it != 0 } && conflicts().isEmpty()
}
