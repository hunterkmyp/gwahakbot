package com.gwahakbot.app.data

import java.util.Random

// 마스코트 대사를 고르되, 최근에 쓴 N개(기본 10개)는 다시 고르지 않는다.
// 규칙(dialogue.json no_repeat): 캐릭터·항목별로 최근 10개 번호를 기억하고 그 밖에서 무작위로 고른다.
// 대사를 다 쓰면(대사 수 ≤ 기억 수) 목록을 비우고 새로 시작한다.
// 안드로이드 의존성이 없는 순수 코드라서 JVM 단위 시험으로 확인한다.

/** 최근 목록에 없는 번호 중 하나를 무작위로 고른다. 고를 것이 없으면 직전 것만 피해서 고른다. */
fun pickLineIndex(size: Int, recent: List<Int>, random: Random): Int {
    require(size > 0) { "대사가 없음" }
    val candidates = (0 until size).filter { it !in recent }
    if (candidates.isNotEmpty()) return candidates[random.nextInt(candidates.size)]
    val last = recent.lastOrNull()
    val others = (0 until size).filter { it != last }
    return if (others.isEmpty()) 0 else others[random.nextInt(others.size)]
}

/** 고른 번호를 최근 목록에 넣는다. 대사를 다 썼으면 비우고 다시 시작한다. */
fun updateRecent(recent: List<Int>, picked: Int, keep: Int, size: Int): List<Int> {
    val base = if (recent.size >= size) emptyList() else recent
    return (base + picked).takeLast(keep)
}

/**
 * @param initial 저장해 둔 최근 번호(키는 "마스코트id/대사종류"). 앱을 껐다 켜도 이어지게 한다.
 * @param onChange 최근 번호가 바뀔 때마다 불린다. 바깥에서 데이터베이스에 저장한다.
 */
class DialogueHistory(
    private val keep: Int = 10,
    private val random: Random = Random(),
    initial: Map<String, List<Int>> = emptyMap(),
    private val onChange: (key: String, recent: List<Int>) -> Unit = { _, _ -> }
) {
    private val recentByKey = HashMap<String, List<Int>>(initial)

    /** 마스코트 [characterId]의 [category] 대사 중 하나를 고른다. 대사가 없으면 null. */
    fun pick(characterId: String, category: String, lines: List<String>): String? {
        if (lines.isEmpty()) return null
        val key = "$characterId/$category"
        val recent = recentByKey[key].orEmpty()
        val index = pickLineIndex(lines.size, recent, random)
        val updated = updateRecent(recent, index, keep, lines.size)
        recentByKey[key] = updated
        onChange(key, updated)
        return lines[index]
    }
}
