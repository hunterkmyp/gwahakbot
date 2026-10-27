package com.gwahakbot.app.data

import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime

// 알림 시간 계산(작업 13). 안드로이드 의존성이 없는 순수 코드라서 JVM 단위 시험으로 확인한다.
// 규칙: 고를 수 있는 시간은 16:00~20:00, 밤 21:00~아침 08:00에는 알림을 보내지 않는다.

val QUIET_START: LocalTime = LocalTime.of(21, 0)
val QUIET_END: LocalTime = LocalTime.of(8, 0)
const val DEFAULT_REMINDER = "19:00"
val REMINDER_CHOICES = listOf("16:00", "17:00", "18:00", "19:00", "20:00")

/** "HH:mm" 글자를 시각으로. 형식이 틀리거나 고를 수 있는 범위(16:00~20:00)를 벗어나면 기본 시간(19:00). */
fun parseReminder(text: String?): LocalTime {
    val parsed = try {
        text?.let { LocalTime.parse(it) }
    } catch (e: Exception) {
        null
    }
    val min = LocalTime.of(16, 0)
    val max = LocalTime.of(20, 0)
    return if (parsed == null || parsed.isBefore(min) || parsed.isAfter(max)) LocalTime.parse(DEFAULT_REMINDER) else parsed
}

/** 조용한 시간(밤 9시~아침 8시)인지. 8시 정각은 조용한 시간이 아니고, 9시 정각부터 조용한 시간이다. */
fun isQuietHour(time: LocalTime): Boolean = !time.isBefore(QUIET_START) || time.isBefore(QUIET_END)

/** 지금부터 다음 알림 시각까지 기다릴 시간. 이미 지났으면 내일 같은 시각. */
fun delayUntilNext(now: LocalDateTime, at: LocalTime): Duration {
    var next = now.toLocalDate().atTime(at)
    if (!next.isAfter(now)) next = next.plusDays(1)
    return Duration.between(now, next)
}
