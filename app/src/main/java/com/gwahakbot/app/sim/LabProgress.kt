package com.gwahakbot.app.sim

import android.content.Context

/** 해 본 실험을 기억해 실험실 목록에 ✓ 표시를 한다. */
object LabProgress {
    private const val PREFS = "lab_progress"
    private const val KEY = "done"

    fun done(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet(KEY, emptySet()) ?: emptySet()

    fun markDone(context: Context, key: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = HashSet(prefs.getStringSet(KEY, emptySet()) ?: emptySet())
        if (now.add(key)) prefs.edit().putStringSet(KEY, now).apply()
    }

    // 우주 퀴즈 진도: 주제(없으면 전체)별 가장 높은 점수를 기기에만 저장(data/*.json과 무관).
    private const val QUIZ_PREFS = "space_quiz_progress"

    private fun quizKey(topic: String?): String = topic ?: "전체"

    // 별: 같은 주제에서 이전 최고 점수보다 더 맞힌 만큼만 적립한다(같은 판을 반복해 별을 모으지 못하게).
    private const val STAR_KEY = "stars"

    fun stars(context: Context): Int =
        context.getSharedPreferences(QUIZ_PREFS, Context.MODE_PRIVATE).getInt(STAR_KEY, 0)

    fun quizRecord(context: Context, topic: String?, score: Int, total: Int): Int {
        val p = context.getSharedPreferences(QUIZ_PREFS, Context.MODE_PRIVATE)
        val k = quizKey(topic)
        val has = p.contains(k)
        val prev = if (has) p.getInt(k, 0) else 0
        val earned = if (score > prev) score - prev else 0
        val editor = p.edit()
        if (!has || score > prev) editor.putInt(k, score).putInt(k + "#total", total)
        if (earned > 0) editor.putInt(STAR_KEY, stars(context) + earned)
        editor.apply()
        return earned
    }

    /** 버튼 옆 표시(예: "  · 최고 4/5"). 기록이 없으면 빈 문자열. */
    fun quizSuffix(context: Context, topic: String?): String {
        val p = context.getSharedPreferences(QUIZ_PREFS, Context.MODE_PRIVATE)
        val k = quizKey(topic)
        if (!p.contains(k)) return ""
        return "  · 최고 ${p.getInt(k, 0)}/${p.getInt(k + "#total", 0)}"
    }
}
