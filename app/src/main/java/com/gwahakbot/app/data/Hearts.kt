package com.gwahakbot.app.data

import android.content.Context

// 하트(에너지): 스테이지를 시작할 때 하트 1개를 쓴다. 최대 5개, 10분마다 1개씩 다시 찬다.
// 하트가 다 차 있으면 시간을 세지 않는다. 틀린 문제는 하트를 쓰지 않는다.
// 설정값은 app_config.json의 hearts 항목과 맞춘다.
object Hearts {
    const val MAX = 5
    const val REGEN_MINUTES = 10L
    private const val PREFS = "hearts"
    private const val KEY_COUNT = "count"
    private const val KEY_AT = "at"

    private val intervalMs get() = REGEN_MINUTES * 60_000L

    /** 지금 시각 기준으로 하트 수를 계산하고, 채워진 만큼 기록을 갱신한다. */
    fun current(context: Context, now: Long = System.currentTimeMillis()): Int {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        var count = p.getInt(KEY_COUNT, MAX)
        var at = p.getLong(KEY_AT, now)
        if (count >= MAX) {
            at = now
        } else {
            val gained = ((now - at) / intervalMs).toInt()
            if (gained > 0) {
                count = minOf(MAX, count + gained)
                at = if (count >= MAX) now else at + gained * intervalMs
            }
        }
        p.edit().putInt(KEY_COUNT, count).putLong(KEY_AT, at).apply()
        return count
    }

    /** 다음 하트가 찰 때까지 남은 분(하트가 가득 차 있으면 0). */
    fun minutesToNext(context: Context, now: Long = System.currentTimeMillis()): Long {
        if (current(context, now) >= MAX) return 0
        val at = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_AT, now)
        val left = intervalMs - (now - at) % intervalMs
        return (left + 59_999L) / 60_000L
    }

    /** 하트 1개를 쓴다. 쓸 수 있으면 true. */
    fun consume(context: Context, now: Long = System.currentTimeMillis()): Boolean {
        val count = current(context, now)
        if (count <= 0) return false
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val at = if (count == MAX) now else p.getLong(KEY_AT, now)
        p.edit().putInt(KEY_COUNT, count - 1).putLong(KEY_AT, at).apply()
        return true
    }

    fun label(context: Context): String {
        val c = current(context)
        return if (c >= MAX) "❤️ $c/$MAX" else "❤️ $c/$MAX · ${minutesToNext(context)}분 뒤 +1"
    }
}
