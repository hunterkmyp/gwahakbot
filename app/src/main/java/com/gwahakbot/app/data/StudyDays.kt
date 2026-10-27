package com.gwahakbot.app.data

// 출석과 '공부한 날' 보너스(작업 10). 스테이지나 복습을 하나라도 끝낸 날이 공부한 날이다.
// '연속'이 아니라 날짜를 모두 더해 세므로 쉬어도 줄지 않는다. 순수 코드라서 JVM 단위 시험으로 확인한다.

/**
 * 오늘 처음 공부를 끝냈을 때만 출석 쿠키를 주고, 공부한 날 수가 7일·30일째가 되는 날에는 보너스를 더한다.
 *
 * @param firstToday 오늘 공부한 기록이 아직 없었는지.
 * @param studyDaysIncludingToday 오늘을 포함한 공부한 날 수.
 */
fun attendanceItems(
    firstToday: Boolean,
    studyDaysIncludingToday: Int,
    earn: Map<String, Int>,
    todayText: String
): List<CookieItem> {
    if (!firstToday) return emptyList()
    val items = mutableListOf<CookieItem>()
    fun add(reason: String) {
        val amount = earn[reason] ?: 0
        if (amount > 0) items += CookieItem(reason, todayText, amount)
    }
    add("attendance")
    if (studyDaysIncludingToday == 7) add("study_days_7")
    if (studyDaysIncludingToday == 30) add("study_days_30")
    return items
}
