package com.gwahakbot.app.room

import android.content.Context
import org.json.JSONObject
import java.time.LocalDate

// 레어 주간 순환. 순번표는 assets/data/rare_order.json (방 소품·마스코트 소품·가구 스킨 세 줄).
// 순번표에 없는 레어는 언제나 보인다. 새 아이템은 순번표 맨 뒤에 붙인다.
object RareRotation {
    class Pool(val slots: Int, val order: List<String>)

    @Volatile private var cache: Map<String, Pool>? = null

    private fun load(context: Context): Map<String, Pool> {
        cache?.let { return it }
        val result = HashMap<String, Pool>()
        try {
            val text = context.assets.open("data/rare_order.json").bufferedReader().use { it.readText() }
            val pools = JSONObject(text).getJSONObject("pools")
            pools.keys().forEach { key ->
                val p = pools.getJSONObject(key)
                val versions = p.getJSONArray("versions")
                val v = versions.getJSONObject(versions.length() - 1)
                val arr = v.getJSONArray("order")
                result[key] = Pool(p.getInt("slots"), List(arr.length()) { arr.getString(it) })
            }
        } catch (e: Exception) {
            // 순번표를 못 읽으면 레어를 모두 보여 준다.
        }
        cache = result
        return result
    }

    /** pool: "room", "mascot", "skin". 이번 주에 파는 레어인지(순번표에 없으면 항상 true). */
    fun isAvailable(context: Context, pool: String, id: String, today: LocalDate): Boolean {
        val p = load(context)[pool] ?: return true
        if (id !in p.order) return true
        return id in weeklyPicks(p.order, p.slots, rotationWeek(today))
    }
}
