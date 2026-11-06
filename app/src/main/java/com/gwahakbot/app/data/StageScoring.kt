package com.gwahakbot.app.data

// 스테이지 하나를 끝냈을 때 받는 쿠키 계산(app_config.json rewards.earn).
// 이번 작업에서 다루는 것: 처음 맞힌 문제, 스테이지 완료, 단원 완료.
// (복습 정답·출석·공부한 날 보너스는 작업 9, 10에서 붙인다.)
// 안드로이드 의존성이 없는 순수 코드라서 JVM 단위 시험으로 확인한다.

/** 쿠키 한 건. reason은 first_correct / stage_clear / chapter_clear, ref는 문항 ID·스테이지 키·단원 ID. */
data class CookieItem(val reason: String, val ref: String, val amount: Int)

data class StageAward(val items: List<CookieItem>) {
    val total: Int get() = items.sumOf { it.amount }

    fun amountOf(reason: String): Int = items.filter { it.reason == reason }.sumOf { it.amount }

    fun countOf(reason: String): Int = items.count { it.reason == reason }
}

/**
 * @param attempts 이번에 푼 기록 전부(다시 풀기 포함).
 * @param alreadyFirstCorrect 예전에 이미 한 번 맞힌 문항 ID(이런 문제는 쿠키가 다시 나오지 않는다).
 * @param firstCompletion 이 스테이지를 처음 끝낸 것인지(다시 풀기면 완료 쿠키가 없다).
 * @param chapterJustCleared 이번 완료로 단원의 모든 스테이지가 끝났는지.
 */
fun scoreStage(
    attempts: List<Attempt>,
    alreadyFirstCorrect: Set<String>,
    firstCompletion: Boolean,
    chapterJustCleared: Boolean,
    earn: Map<String, Int>,
    stageKey: String,
    chapterId: String
): StageAward {
    val items = mutableListOf<CookieItem>()

    val firstCorrectAmount = earn["first_correct"] ?: 0
    // "처음 맞힌 문제" = 이번 스테이지에서 문제마다 처음 고른 답이 맞은 것만. 틀렸다가 다시 맞힌 문제는 세지 않는다
    // (결과 화면의 정답 개수와 같은 기준). 예전에 이미 쿠키를 받은 문제도 다시 주지 않는다.
    val seenQuestions = LinkedHashSet<String>()
    for (a in attempts) {
        if (seenQuestions.add(a.questionId) && a.correct && a.questionId !in alreadyFirstCorrect) {
            items += CookieItem("first_correct", a.questionId, firstCorrectAmount)
        }
    }
    if (firstCompletion) items += CookieItem("stage_clear", stageKey, earn["stage_clear"] ?: 0)
    if (chapterJustCleared) items += CookieItem("chapter_clear", chapterId, earn["chapter_clear"] ?: 0)

    return StageAward(items.filter { it.amount > 0 })
}
