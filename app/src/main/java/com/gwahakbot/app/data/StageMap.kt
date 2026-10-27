package com.gwahakbot.app.data

// 학습 지도의 스테이지 상태 계산. 안드로이드 의존성이 없는 순수 코드라서 JVM 단위 시험으로 확인한다.
// 규칙: 지도 위 순서(단원 순서 → 단원 안 스테이지 순서)대로 한 줄로 이어지고,
// 끝낸 스테이지는 DONE, 끝내지 않은 첫 스테이지만 OPEN, 그 뒤는 모두 LOCKED.
enum class StageStatus { LOCKED, OPEN, DONE }

/** 스테이지를 가리키는 키. 진도 저장(작업 8)에서도 같은 키를 쓴다. stageIndex는 0부터. */
fun stageKey(chapterId: String, stageIndex: Int): String = "$chapterId#$stageIndex"

fun stageStatuses(chapters: List<Chapter>, completed: Set<String>): Map<String, StageStatus> {
    val result = LinkedHashMap<String, StageStatus>()
    var openGiven = false
    for (chapter in chapters) {
        for (index in chapter.stages.indices) {
            val key = stageKey(chapter.id, index)
            result[key] = when {
                key in completed -> StageStatus.DONE
                !openGiven -> {
                    openGiven = true
                    StageStatus.OPEN
                }
                else -> StageStatus.LOCKED
            }
        }
    }
    return result
}
