package com.gwahakbot.app.data

import android.content.Context
import java.time.LocalDate

// 출석 도장: 앱에 접속한 날마다 하루에 한 번 도장을 찍는다.
// 공부한 날(daily_log)과 따로 센다. 기록은 기기의 SharedPreferences("attendance")에 "yyyy-MM-dd" 목록으로 남는다.
// 도장 찍기는 쿠키를 주지 않는다(쿠키 보상은 기존대로 하루 첫 공부 때 준다).
object AttendanceStore {
    private const val PREFS = "attendance"
    private const val KEY_DAYS = "days"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** 찍힌 도장 날짜 목록(yyyy-MM-dd). 저장이 깨져 있으면 빈 목록을 돌려준다. */
    fun days(context: Context): Set<String> = try {
        prefs(context).getStringSet(KEY_DAYS, emptySet())?.toSet() ?: emptySet()
    } catch (e: Exception) {
        emptySet()
    }

    /** 오늘 도장을 찍는다. 이미 찍혀 있으면 아무것도 하지 않는다. 새로 찍었으면 true. */
    fun checkIn(context: Context, today: LocalDate = LocalDate.now()): Boolean = try {
        val key = today.toString()
        val now = days(context)
        if (key in now) {
            false
        } else {
            prefs(context).edit().putStringSet(KEY_DAYS, now + key).apply()
            true
        }
    } catch (e: Exception) {
        false
    }
}
