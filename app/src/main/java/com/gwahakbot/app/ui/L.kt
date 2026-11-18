package com.gwahakbot.app.ui

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.concurrent.ConcurrentHashMap

/**
 * 코드에 한글로 적힌 화면 글자를 다른 언어로 바꿔 주는 사전.
 *
 * 사전 파일은 data/<언어>/ui_strings.json 이고 {"한글 원문": "번역"} 모양이다.
 * 원문에 값이 끼어드는 자리는 {0}, {1} … 로 적는다(예: "싹이 튼 씨앗: {0}개").
 * 한국어일 때와 사전이 없을 때는 원문을 그대로 돌려준다.
 */
object L {
    private class Template(val regex: Regex, val out: String, val weight: Int)

    @Volatile private var exact: Map<String, String> = emptyMap()
    @Volatile private var templates: List<Template> = emptyList()
    @Volatile var active: Boolean = false
        private set
    private val cache = ConcurrentHashMap<String, String>()
    private val placeholder = Regex("\\{(\\d+)\\}")
    private val particles = listOf("이(가)", "은(는)", "을(를)", "와(과)", "으로", "에서", "에게", "이", "가", "은", "는", "을", "를", "와", "과", "의", "도", "로", "에")
    private val sentenceEnd = Regex("(?<=[.!?…])\\s+")

    fun load(jsonText: String?) = loadAll(listOf(jsonText))

    /** 여러 사전을 합친다. 뒤에 오는 사전이 같은 원문을 덮어쓴다. */
    fun loadAll(jsonTexts: List<String?>) {
        cache.clear()
        val ex = HashMap<String, String>()
        val tp = ArrayList<Template>()
        try {
            for (jsonText in jsonTexts) {
                if (jsonText.isNullOrBlank()) continue
                val obj = Json.parseToJsonElement(jsonText.trimStart('﻿')).jsonObject
                for ((k, v) in obj) {
                    val out = v.jsonPrimitive.content
                    if (out.isEmpty()) continue
                    if (placeholder.containsMatchIn(k)) tp.add(Template(toRegex(k), out, placeholder.replace(k, "").length))
                    else ex[k] = out
                }
            }
        } catch (e: Exception) {
            exact = emptyMap(); templates = emptyList(); active = false
            return
        }
        exact = ex
        templates = tp.sortedByDescending { it.weight }
        active = ex.isNotEmpty() || tp.isNotEmpty()
    }

    // 세트별 사전(q_E34, dex_animal …). 같은 한글 낱말이라도 화면마다 뜻이 다를 수 있어서
    // (예: 염소 = 동물 goat / 화학 chlorine, 배 = 과일 / 배(ship) / 배(belly)) 지금 화면의 세트를 먼저 찾는다.
    private val sets = ConcurrentHashMap<String, Map<String, String>>()
    @Volatile private var scopeList: List<String> = emptyList()

    /** 지금 화면이 쓰는 세트 이름들(앞쪽이 먼저). 화면을 떠날 때 비운다. */
    var scopes: List<String>
        get() = scopeList
        set(v) { scopeList = v }

    /** 큰 사전 하나를 세트 이름과 함께 더한다(전체 사전에도 합친다). */
    fun addSet(name: String, jsonText: String?) {
        if (jsonText.isNullOrBlank()) return
        try {
            val obj = Json.parseToJsonElement(jsonText.trimStart('﻿')).jsonObject
            val m = HashMap<String, String>(obj.size)
            for ((k, v) in obj) { val o = v.jsonPrimitive.content; if (o.isNotEmpty() && !placeholder.containsMatchIn(k)) m[k] = o }
            sets[name] = m
        } catch (e: Exception) { }
        addAll(listOf(jsonText))
    }

    /** 이미 불러온 사전에 큰 사전(문제·도감 등)을 뒤늦게 더한다. 백그라운드 스레드에서 불러도 된다. 기존 항목이 우선한다. */
    @Synchronized
    fun addAll(jsonTexts: List<String?>) {
        val ex = HashMap<String, String>()
        val tp = ArrayList<Template>()
        try {
            for (jsonText in jsonTexts) {
                if (jsonText.isNullOrBlank()) continue
                val obj = Json.parseToJsonElement(jsonText.trimStart('﻿')).jsonObject
                for ((k, v) in obj) {
                    val out = v.jsonPrimitive.content
                    if (out.isEmpty()) continue
                    if (placeholder.containsMatchIn(k)) tp.add(Template(toRegex(k), out, placeholder.replace(k, "").length))
                    else ex[k] = out
                }
            }
        } catch (e: Exception) { return }
        if (ex.isEmpty() && tp.isEmpty()) return
        val merged = HashMap<String, String>(ex.size + exact.size)
        merged.putAll(ex); merged.putAll(exact)
        val allTp = (templates + tp).sortedByDescending { it.weight }
        cache.clear()
        exact = merged
        templates = allTp
        active = true
    }

    private fun toRegex(key: String): Regex {
        val sb = StringBuilder("^")
        var last = 0
        for (m in placeholder.findAll(key)) {
            sb.append(Regex.escape(key.substring(last, m.range.first))).append("(.*?)")
            last = m.range.last + 1
        }
        sb.append(Regex.escape(key.substring(last))).append("$")
        return Regex(sb.toString(), RegexOption.DOT_MATCHES_ALL)
    }

    private fun hasHangul(s: String): Boolean {
        for (c in s) if (c in '가'..'힣') return true
        return false
    }

    /** 한글 원문을 현재 언어로 바꾼다. 사전에 없으면 원문 그대로. */
    fun t(s: String): String {
        if (!active || s.isEmpty() || !hasHangul(s)) return s
        val sc = scopeList
        val key = if (sc.isEmpty()) s else sc.joinToString(",") + "\u0001" + s
        cache[key]?.let { return it }
        val r = translate(s, 0)
        if (cache.size < 8000) cache[key] = r
        return r
    }

    private fun lookup(s: String, depth: Int): String? {
        for (name in scopeList) sets[name]?.get(s)?.let { return it }
        exact[s]?.let { return it }
        for (tpl in templates) {
            val m = tpl.regex.matchEntire(s) ?: continue
            // 글자가 거의 없는 틀("{0}도", "{0}개")은 숫자 같은 값에만 맞춘다. 낱말 끝과 헷갈리지 않게.
            if (tpl.weight <= 2 && m.groupValues.drop(1).any { hasHangul(it) }) continue
            return fixPlural(placeholder.replace(tpl.out) { ph ->
                val i = ph.groupValues[1].toInt() + 1
                if (i < m.groupValues.size) translate(m.groupValues[i], depth + 1) else ""
            })
        }
        return null
    }

    // 영어 틀에 숫자 1이 들어가면 "1 cookies" 가 되므로 단수로 고친다(자주 쓰는 낱말만).
    private val singular = mapOf(
        "cookies" to "cookie", "items" to "item", "days" to "day", "study days" to "study day", "questions" to "question",
        "experiments" to "experiment", "layers" to "layer", "batteries" to "battery", "weights" to "weight", "seeds" to "seed",
        "coil turns" to "coil turn", "clips" to "clip", "types" to "type", "kinds" to "kind", "times" to "time",
        "seconds" to "second", "minutes" to "minute", "hours" to "hour", "spoonfuls" to "spoonful", "stages" to "stage",
        "varieties" to "variety", "friends" to "friend", "points" to "point", "stages finished" to "stage finished", "more cookies" to "more cookie"
    )
    private val pluralAfterOne = Regex("(?<![\\d.,])1 (" + singular.keys.sortedByDescending { it.length }.joinToString("|") { Regex.escape(it) } + ")\\b")
    private fun fixPlural(s: String): String =
        if (!s.contains("1 ")) s else pluralAfterOne.replace(s) { "1 " + singular.getValue(it.groupValues[1]) }

    private fun translate(s: String, depth: Int): String {
        if (!hasHangul(s)) return s
        lookup(s, depth)?.let { return it }
        if (depth > 3) return s
        // 앞뒤 공백·기호(이모지 등)를 떼고 다시 찾는다.
        val start = s.indexOfFirst { it.isLetterOrDigit() }
        val end = s.indexOfLast { it.isLetterOrDigit() || it == '.' || it == '!' || it == '?' || it == ')' || it == '…' || it == '%' }
        if (start >= 0 && end >= start && (start > 0 || end < s.length - 1)) {
            val core = s.substring(start, end + 1)
            lookup(core, depth)?.let { return s.substring(0, start) + it + s.substring(end + 1) }
        }
        // 이름 뒤에 붙은 조사(이/가, 은/는 …)를 떼고 찾는다.
        for (p in particles) {
            if (s.length > p.length && s.endsWith(p)) {
                lookup(s.substring(0, s.length - p.length), depth)?.let { return it }
            }
        }
        // "열정 · 의욕 · 따뜻함" 처럼 가운뎃점으로 이은 목록은 하나씩 번역한다.
        if (s.contains(" · ")) return s.split(" · ").joinToString(" · ") { translate(it, depth + 1) }
        // "제목: 내용" 모양으로 이어 붙인 글자는 앞뒤를 따로 찾는다. 앞 열쇠는 "제목: "(콜론+공백 포함)과 "제목" 둘 다 본다.
        val ci = s.indexOf(": ")
        if (ci > 0 && ci < s.length - 2) {
            val head = lookup(s.substring(0, ci + 2), depth) ?: (translate(s.substring(0, ci), depth + 1) + ": ")
            return head + translate(s.substring(ci + 2), depth + 1)
        }
        // 줄·문장 단위로 나눠서 찾는다.
        if (s.contains('\n')) return s.split('\n').joinToString("\n") { translate(it, depth + 1) }
        val parts = s.split(sentenceEnd)
        if (parts.size > 1) return parts.joinToString(" ") { translate(it, depth + 1) }
        return s
    }
}
