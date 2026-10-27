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
