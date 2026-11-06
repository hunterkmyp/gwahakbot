package com.gwahakbot.app.data

// 학습 지도의 스테이지 상태 계산. 안드로이드 의존성이 없는 순수 코드라서 JVM 단위 시험으로 확인한다.
// 규칙: 단원을 고르면 바로 풀 수 있다. 끝낸 스테이지는 DONE, 나머지는 OPEN.
enum class StageStatus { LOCKED, OPEN, DONE }

/** 스테이지를 가리키는 키. 진도 저장(작업 8)에서도 같은 키를 쓴다. stageIndex는 0부터. */
fun stageKey(chapterId: String, stageIndex: Int): String = "$chapterId#$stageIndex"

fun stageStatuses(chapters: List<Chapter>, completed: Set<String>): Map<String, StageStatus> {
    // 단원마다 독립: 단원 안의 모든 스테이지를 바로 풀 수 있다(잠금 없음). 끝낸 것만 DONE.
    val result = LinkedHashMap<String, StageStatus>()
    for (chapter in chapters) {
        for (index in chapter.stages.indices) {
            val key = stageKey(chapter.id, index)
            result[key] = if (key in completed) StageStatus.DONE else StageStatus.OPEN
        }
    }
    return result
}
