package com.gwahakbot.app.room

import java.time.LocalDate
import java.time.temporal.ChronoUnit

// 한정 판매와 국기 게양일 규칙. 화면 코드와 떨어진 순수 함수라서 단위 시험으로 확인한다.

/** 판매 기간. Always는 언제나, Month는 그 달 한 달 동안, Day는 그 날 하루만. */
sealed class Sale {
    object Always : Sale()
    data class Month(val month: Int) : Sale()
    data class Day(val month: Int, val day: Int) : Sale()
}

fun isOnSale(sale: Sale, today: LocalDate): Boolean = when (sale) {
    Sale.Always -> true
    is Sale.Month -> today.monthValue == sale.month
    is Sale.Day -> today.monthValue == sale.month && today.dayOfMonth == sale.day
}

/** 판매 기간을 아이에게 보여 줄 말. */
fun saleText(sale: Sale): String = when (sale) {
    Sale.Always -> "언제나"
    is Sale.Month -> "${sale.month}월 한 달 동안만"
    is Sale.Day -> "${sale.month}월 ${sale.day}일 하루만"
}

/** 태극기를 다는 날: 국경일(3/1, 7/17, 8/15, 10/3, 10/9), 현충일(6/6), 국군의 날(10/1). */
private val FLAG_DAYS: Set<Pair<Int, Int>> = setOf(
    3 to 1, 7 to 17, 8 to 15, 10 to 3, 10 to 9, 6 to 6, 10 to 1,
)

fun isFlagDay(date: LocalDate): Boolean = (date.monthValue to date.dayOfMonth) in FLAG_DAYS

/** 태극기 날에 방에 보여 줄 한 줄 설명 (제미나이 제안). 태극기 날이 아니면 null. */
fun flagMessage(date: LocalDate): String? = when (date.monthValue to date.dayOfMonth) {
    6 to 6 -> "오늘은 나라를 위해 숭고하게 희생하신 분들을 기억하는 날이에요. 태극기를 반쯤 내려 경건한 마음으로 함께 묵념해요."
    10 to 1 -> "오늘은 우리나라를 든든하게 지켜주는 국군장병들에게 고마움을 전하는 날이에요."
    else -> if (isFlagDay(date)) "오늘은 우리나라의 기쁜 날! 실험실 벽에 태극기가 멋지게 걸려 있어요." else null
}

// ── 레어 주간 순환 (2026-11-01 시작, 매주 일요일 0시 교체) ──
// 순번표(rare_order.json)에서 한 주에 slots칸씩 보여 주고, 끝까지 가면 처음으로 돌아간다.
val ROTATION_START: LocalDate = LocalDate.of(2026, 11, 1)

/** 시작일부터 몇 번째 주인지(0부터). 시작일 전이면 음수. */
fun rotationWeek(today: LocalDate): Long =
    Math.floorDiv(ChronoUnit.DAYS.between(ROTATION_START, today), 7L)

/** 다음 교체(일요일)까지 남은 날. 일요일 당일이면 7. */
fun daysUntilRotation(today: LocalDate): Int =
    7 - Math.floorMod(ChronoUnit.DAYS.between(ROTATION_START, today), 7L).toInt()

/** 이번 주 진열 칸. 순번표 전체에서 주 번호에 맞는 slots칸을 고른다. */
fun weeklyPicks(order: List<String>, slots: Int, week: Long): List<String> {
    if (order.isEmpty() || slots <= 0) return emptyList()
    val weeksPerCycle = (order.size + slots - 1) / slots
    val idx = Math.floorMod(week, weeksPerCycle.toLong()).toInt()
    return order.drop(idx * slots).take(slots)
}

// ── 기념일 장식 겹침 그림 (assets/room/holiday/<id>.webp) ──
// 음력 기념일은 해마다 날짜가 달라서 연도별 표를 둔다. 표에 없는 해는 보통 달로 보여 준다.
private val LUNAR_SEOLLAL = mapOf(2026 to (2 to 17), 2027 to (2 to 6), 2028 to (1 to 26), 2029 to (2 to 13), 2030 to (2 to 3))
private val LUNAR_BUDDHA = mapOf(2026 to (5 to 24), 2027 to (5 to 13), 2028 to (5 to 2), 2029 to (5 to 20), 2030 to (5 to 9))
private val LUNAR_CHUSEOK = mapOf(2026 to (9 to 25), 2027 to (9 to 15), 2028 to (10 to 3), 2029 to (9 to 22), 2030 to (9 to 12))

/** 그 해 기념일 목록: (장식 그림 id, 날짜). */
fun holidaysOf(year: Int): List<Pair<String, LocalDate>> {
    fun d(m: Int, day: Int) = LocalDate.of(year, m, day)
    fun lunar(t: Map<Int, Pair<Int, Int>>, defM: Int, defD: Int) = t[year]?.let { d(it.first, it.second) } ?: d(defM, defD)
    return listOf(
        "ov_newyear" to d(1, 1),
        "ov_seollal" to lunar(LUNAR_SEOLLAL, 2, 10),
        "ov_samiljeol" to d(3, 1),
        "ov_childrens" to d(5, 5),
        "ov_buddha" to lunar(LUNAR_BUDDHA, 5, 15),
        "ov_hyeonchung" to d(6, 6),
        "ov_jeheonjeol" to d(7, 17),
        "ov_gwangbokjeol" to d(8, 15),
        "ov_chuseok" to lunar(LUNAR_CHUSEOK, 9, 20),
        "ov_armedforces" to d(10, 1),
        "ov_gaecheonjeol" to d(10, 3),
        "ov_hangeulnal" to d(10, 9),
        "ov_halloween" to d(10, 31),
        "ov_christmas" to d(12, 25),
    )
}

/** 이번 달에 보여 줄 기념일 장식. 이번 달 기념일이 여럿이면 오늘과 가장 가까운 날. 없으면 null. */
fun holidayOverlayId(today: LocalDate): String? =
    holidaysOf(today.year)
        .filter { it.second.monthValue == today.monthValue }
        .minByOrNull { Math.abs(ChronoUnit.DAYS.between(it.second, today)) }
        ?.first
