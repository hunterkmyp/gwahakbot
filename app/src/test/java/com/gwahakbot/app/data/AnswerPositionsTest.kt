package com.gwahakbot.app.data

import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random

// 정답 위치가 같은 번호로 3번 연속 나오지 않는지 확인한다.
class AnswerPositionsTest {
    private fun q(n: Int) = Question(
        id = "q", chapter = "c", subject = "s", unit = "u", format = "concept",
        question = "?", choices = (1..n).map { "c$it" }, answer = 0, explanation = "e", kind = "main"
    )

    @Test
    fun never_three_in_a_row() {
        for (n in listOf(2, 3, 4)) {
            AnswerPositions.reset()
            val rnd = Random(42)
            val pos = (1..3000).map { AnswerPositions.shuffle(q(n), rnd).correctIndex }
            val runs = pos.windowed(3).count { it[0] == it[1] && it[1] == it[2] }
            assertTrue("choices=$n runs=$runs", runs == 0)
        }
    }
}
