package com.gwahakbot.app.data

import java.time.LocalDate

// 오답 상자의 날짜 계산(작업 9). 안드로이드 의존성이 없는 순수 코드라서 날짜를 바꿔 가며 JVM 단위 시험으로 확인한다.
// 규칙(app_config.json의 review): 1·3·7·14·30일 간격, 30일 단계를 통과하면 졸업, 60일 뒤 한 번 더 확인,
// 틀리면 1단계로, 하루 최대 5문항.

data class ReviewRules(
    val days: List<Int> = listOf(1, 3, 7, 14, 30),
    val recheckDays: Int = 60,
    val dailyCap: Int = 5
)

/** 오답 상자의 한 문항. boxStage는 1부터(days의 위치 + 1). */
data class BoxEntry(
    val questionId: String,
    val boxStage: Int,
    val nextReview: LocalDate,
    val wrongCount: Int,
    val graduated: Boolean,
    val recheckAt: LocalDate?
)

/** 문제를 틀렸을 때(스테이지에서든 복습에서든): 1단계로 돌아가고 내일 다시 낸다. 졸업했던 문제도 다시 상자로 들어온다. */
fun afterWrong(old: BoxEntry?, questionId: String, today: LocalDate, rules: ReviewRules = ReviewRules()): BoxEntry =
    BoxEntry(
        questionId = questionId,
        boxStage = 1,
        nextReview = today.plusDays(rules.days.first().toLong()),
        wrongCount = (old?.wrongCount ?: 0) + 1,
        graduated = false,
        recheckAt = null
    )

/** 복습 결과를 반영한다. 맞히면 다음 단계(간격이 길어짐), 마지막 단계를 맞히면 졸업, 졸업 뒤 확인을 맞히면 끝. */
fun afterReview(entry: BoxEntry, correct: Boolean, today: LocalDate, rules: ReviewRules = ReviewRules()): BoxEntry {
    if (!correct) return afterWrong(entry, entry.questionId, today, rules)
    if (entry.graduated) return entry.copy(recheckAt = null)
    return if (entry.boxStage >= rules.days.size) {
        val recheck = today.plusDays(rules.recheckDays.toLong())
        entry.copy(graduated = true, recheckAt = recheck, nextReview = recheck)
    } else {
        entry.copy(
            boxStage = entry.boxStage + 1,
            nextReview = today.plusDays(rules.days[entry.boxStage].toLong())
        )
    }
}

/** 오늘 복습할 차례인지. 졸업한 문제는 재확인 날짜가 되었을 때만(재확인을 마치면 더 나오지 않는다). */
fun isDue(entry: BoxEntry, today: LocalDate): Boolean =
    if (entry.graduated) {
        entry.recheckAt != null && !entry.recheckAt.isAfter(today)
    } else {
        !entry.nextReview.isAfter(today)
    }

/** 오늘 낼 복습 문제: 밀린 것부터(날짜가 오래된 순, 같으면 많이 틀린 순), 최대 limit개. */
fun pickDue(entries: List<BoxEntry>, today: LocalDate, limit: Int): List<BoxEntry> {
    if (limit <= 0) return emptyList()
    return entries
        .filter { isDue(it, today) }
        .sortedWith(
            compareBy<BoxEntry> { it.recheckAt ?: it.nextReview }
                .thenByDescending { it.wrongCount }
                .thenBy { it.questionId }
        )
        .take(limit)
}
