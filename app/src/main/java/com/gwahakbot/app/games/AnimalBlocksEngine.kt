package com.gwahakbot.app.games

import java.util.Random

// 동물 블록 게임의 규칙(화면과 분리해서 테스트할 수 있게).
// 동물 블록 2개가 한 쌍으로 떨어진다. 같은 동물이 위아래·옆으로 3개 이상 붙으면 사라지고,
// 위에 있던 블록이 내려와 또 붙으면 연달아(콤보) 사라진다.
// 칸 값: -1 = 빈칸, 0.. = 동물 종류.

class AnimalBlocksEngine(
    val width: Int = 6,
    val height: Int = 12,
    private val random: Random = Random(),
) {
    data class Piece(val r: Int, val c: Int, val a: Int, val b: Int, val rot: Int) {
        // a를 중심으로 b가 아래(0) → 오른쪽(1) → 위(2) → 왼쪽(3)으로 돈다.
        val br get() = r + DR[rot]
        val bc get() = c + DC[rot]
    }

    val grid = IntArray(width * height) { -1 }
    var kinds = 4
        private set
    var piece: Piece? = null
        private set
    var next: Pair<Int, Int> = randomPair()
        private set
    var score = 0
        private set
    var cleared = 0
        private set
    var gameOver = false
        private set

    operator fun get(r: Int, c: Int): Int = grid[r * width + c]
    operator fun set(r: Int, c: Int, v: Int) { grid[r * width + c] = v }

    private fun randomPair() = random.nextInt(kinds) to random.nextInt(kinds)

    private fun free(r: Int, c: Int): Boolean =
        c in 0 until width && r < height && (r < 0 || this[r, c] == -1)

    fun fits(p: Piece): Boolean = free(p.r, p.c) && free(p.br, p.bc)

    /** 새 쌍을 위에 놓는다. 놓을 자리가 없으면 게임 끝. */
    fun spawn(): Boolean {
        val (a, b) = next
        next = randomPair()
        val p = Piece(0, width / 2 - 1, a, b, 0)
        if (!fits(p) || this[0, p.c] != -1) { gameOver = true; piece = null; return false }
        piece = p
        return true
    }

    fun move(dc: Int): Boolean {
        val p = piece ?: return false
        val q = p.copy(c = p.c + dc)
        if (fits(q)) { piece = q; return true }
        return false
    }

    fun rotate(): Boolean {
        val p = piece ?: return false
        val q = p.copy(rot = (p.rot + 1) % 4)
        for (shift in intArrayOf(0, -1, 1)) {
            val k = q.copy(c = q.c + shift)
            if (fits(k)) { piece = k; return true }
        }
        return false
    }

    /** 한 칸 내린다. 더 못 내려가면 false(그때 lock을 부른다). */
    fun stepDown(): Boolean {
        val p = piece ?: return false
        val q = p.copy(r = p.r + 1)
        if (fits(q)) { piece = q; return true }
        return false
    }

    /** 바닥까지 바로 내린다. */
    fun hardDrop() { while (stepDown()) Unit }

    /** 지금 쌍을 판에 고정한다. 판 위로 삐져나온 블록은 버린다. */
    fun lock() {
        val p = piece ?: return
        if (p.r >= 0) this[p.r, p.c] = p.a
        if (p.br >= 0) this[p.br, p.bc] = p.b
        piece = null
    }

    /** 빈칸 위에 떠 있는 블록을 아래로 내린다. 움직인 블록이 있으면 true. */
    fun applyGravity(): Boolean {
        var moved = false
        for (c in 0 until width) {
            var write = height - 1
            for (r in height - 1 downTo 0) {
                val v = this[r, c]
                if (v != -1) {
                    if (write != r) { this[write, c] = v; this[r, c] = -1; moved = true }
                    write--
                }
            }
        }
        return moved
    }

    /** 같은 동물 3개 이상이 붙어 있는 칸들(번호 = r*width+c). */
    fun findMatches(): Set<Int> {
        val seen = BooleanArray(grid.size)
        val out = HashSet<Int>()
        for (i in grid.indices) {
            if (seen[i] || grid[i] == -1) continue
            val kind = grid[i]
            val group = ArrayList<Int>()
            val stack = ArrayDeque<Int>().apply { add(i) }
            seen[i] = true
            while (stack.isNotEmpty()) {
                val j = stack.removeLast()
                group += j
                val r = j / width; val c = j % width
                for (d in 0 until 4) {
                    val nr = r + DR[d]; val nc = c + DC[d]
                    if (nr !in 0 until height || nc !in 0 until width) continue
                    val n = nr * width + nc
                    if (!seen[n] && grid[n] == kind) { seen[n] = true; stack.add(n) }
                }
            }
            if (group.size >= 3) out += group
        }
        return out
    }

    /** 찾은 칸을 지우고 점수를 더한다. combo는 1부터. */
    fun clear(cells: Set<Int>, combo: Int) {
        cells.forEach { grid[it] = -1 }
        cleared += cells.size
        score += cells.size * 10 * combo
        // 많이 지울수록 동물 종류가 늘어 조금 어려워진다(최대 5종).
        if (kinds < 5 && cleared >= 45) kinds = 5
    }

    /** 고정 → (지우기 → 내리기) 반복을 한 번에 끝낸다. 콤보 수를 돌려준다(테스트·간단 실행용). */
    fun settle(): Int {
        lock()
        applyGravity()
        var combo = 0
        while (true) {
            val m = findMatches()
            if (m.isEmpty()) break
            combo++
            clear(m, combo)
            applyGravity()
        }
        return combo
    }

    /** 이 블록 쌍이 바닥까지 떨어지면 놓일 자리(미리보기 그림자용). */
    fun ghost(): Piece? {
        var p = piece ?: return null
        while (true) { val q = p.copy(r = p.r + 1); if (fits(q)) p = q else return p }
    }

    companion object {
        val DR = intArrayOf(1, 0, -1, 0)
        val DC = intArrayOf(0, 1, 0, -1)
    }
}
