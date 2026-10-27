package com.gwahakbot.app.data

// 스테이지 한 번을 푸는 흐름: 문제를 차례로 풀고, 틀린 문제는 끝에서 한 번 더 낸다.
// (app_config.json feedback.wrong_retry_at_stage_end) 다시 푼 문제를 또 틀려도 더 내지 않는다.
// 안드로이드 의존성이 없는 순수 코드라서 JVM 단위 시험으로 확인한다.

/** 문제 한 번 풀어 본 기록. 같은 문제가 다시 풀기에서 또 나오면 기록도 하나 더 생긴다. */
data class Attempt(val questionId: String, val correct: Boolean)

data class StageFlow(
    /** 스테이지에 들어 있는 문제(순서대로). */
    val mainIds: List<String>,
    /** 지금까지 정해진 출제 순서. 처음에는 mainIds이고, 본 문제가 끝나면 틀린 문제가 뒤에 붙는다. */
    val queue: List<String> = mainIds,
    val position: Int = 0,
    val attempts: List<Attempt> = emptyList()
) {
    val isDone: Boolean get() = position >= queue.size

    val currentId: String get() = queue[position]

    /** 지금이 '틀린 문제 다시 풀기' 단계인지. */
    val inRetry: Boolean get() = position >= mainIds.size

    /** 지금 단계의 전체 문제 수(본 문제 단계면 본 문제 수, 다시 풀기 단계면 다시 풀 문제 수). */
    val phaseTotal: Int get() = if (inRetry) queue.size - mainIds.size else mainIds.size

    /** 지금 단계에서 풀고 있는 문제의 번호(0부터). */
    val phaseIndex: Int get() = if (inRetry) position - mainIds.size else position

    /** 지금 문제를 푼 결과를 기록한다. */
    fun record(correct: Boolean): StageFlow = copy(attempts = attempts + Attempt(currentId, correct))

    /** 다음 문제로 간다. 본 문제를 다 풀었는데 틀린 문제가 있으면 그것들을 한 번만 뒤에 붙인다. */
    fun next(): StageFlow {
        val moved = copy(position = position + 1)
        val mainJustFinished = moved.position == mainIds.size && queue.size == mainIds.size
        if (!mainJustFinished) return moved
        val wrong = mainIds.filter { id -> attempts.any { it.questionId == id && !it.correct } }
        return moved.copy(queue = queue + wrong)
    }
}
