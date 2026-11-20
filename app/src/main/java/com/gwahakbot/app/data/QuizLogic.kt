package com.gwahakbot.app.data

import java.util.Random

// 문제를 낼 때 보기를 섞고, 섞은 순서에서 정답 위치를 다시 계산한다.
// 데이터의 answer는 '저장된 보기 순서' 기준 번호이므로, 화면에 보이는 순서와 다르다.
// 안드로이드 의존성이 없는 순수 코드라서 JVM 단위 시험으로 확인한다.
class ShuffledQuestion(val question: Question, val order: List<Int>) {

    /** 화면에 보여 줄 보기(섞인 순서). */
    val choices: List<String> = order.map { question.choices[it] }

    /** 섞인 보기 안에서 정답의 위치(0부터). */
    val correctIndex: Int = order.indexOf(question.answer)

    /** 사용자가 고른 보기(섞인 순서 기준 번호)가 정답인지. */
    fun isCorrect(selectedIndex: Int): Boolean = selectedIndex == correctIndex
}

fun shuffleChoices(question: Question, random: Random = Random()): ShuffledQuestion {
    val order = question.choices.indices.toMutableList()
    order.shuffle(random)
    return ShuffledQuestion(question, order)
}

// 정답 위치가 같은 번호로 3번 넘게 이어지지 않게 한다(순수 무작위라도 아이들이 "또 2번"이라고 느끼지 않도록).
// 최근 두 문제의 정답 위치가 같으면, 이번에는 그 위치를 피해서 섞는다.
object AnswerPositions {
    private val recent = ArrayDeque<Int>()
    fun reset() = recent.clear()
    fun shuffle(question: Question, random: Random = Random()): ShuffledQuestion {
        val avoid = if (recent.size >= 2 && recent[0] == recent[1]) recent[0] else -1
        var q = shuffleChoices(question, random)
        if (q.correctIndex == avoid && question.choices.size > 1) {
            // 정답을 피해야 할 자리에서 다른 아무 자리와 맞바꾼다.
            val order = q.order.toMutableList()
            var other = random.nextInt(order.size - 1)
            if (other >= avoid) other++
            order[avoid] = order[other].also { order[other] = order[avoid] }
            q = ShuffledQuestion(question, order)
        }
        recent.addFirst(q.correctIndex)
        while (recent.size > 2) recent.removeLast()
        return q
    }
}
