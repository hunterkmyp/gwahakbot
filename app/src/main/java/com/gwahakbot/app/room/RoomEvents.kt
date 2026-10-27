package com.gwahakbot.app.room

import java.time.LocalDate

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
