package com.gwahakbot.app.data

// '이미 아는 문제' 건너뛰기(작업 12). 초1~2(P12) 문항의 same_as는 초3~4/5~6에 있는 같은 질문의 ID다.
// 둘 중 하나를 처음 맞혔으면 다른 하나는 이미 아는 문제로 보고, 처음 푸는 스테이지에서는 내지 않는다.
// 순수 코드라서 JVM 단위 시험으로 확인한다.

/** 초1~2 문항 중 이미 아는 것(known)의 same_as 목록: 위 학년에서 같은 질문이 이미 아는 문제가 된다. */
fun equivalentKnown(known: Set<String>, p12Questions: Collection<Question>): Set<String> =
    p12Questions.filter { it.id in known }.mapNotNull { it.sameAs }.toSet()

/**
 * 이 스테이지에서 건너뛸 문항 ID.
 * @param known 처음 맞힌 적이 있는 문항 ID.
 * @param twinsKnown equivalentKnown 결과(초3~4/5~6에서 쓴다. 초1~2에서는 빈 집합).
 */
fun skippableIds(questions: List<Question>, known: Set<String>, twinsKnown: Set<String>): Set<String> =
    questions.filter { q ->
        q.id in known || q.id in twinsKnown || (q.sameAs != null && q.sameAs in known)
    }.map { it.id }.toSet()
