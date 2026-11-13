package com.gwahakbot.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

// 이번 주 탐험대(가상 순위). tools/weekly_rank.py와 같은 계산을 Kotlin으로 옮긴 것이다.
// 같은 입력이면 항상 같은 결과가 나와야 하며, tools/ranking_vectors.json으로 단위 시험한다.
// 서버·계정·연락처가 없고 모든 계산은 휴대폰 안에서 한다.

@Serializable
data class RankMember(
    val key: String,
    val id: String,
    @SerialName("name_ko") val nameKo: String,
    val base: Int
) {
    val displayName: String
        get() = if (java.util.Locale.getDefault().language == "en") {
            when (id) {
                "photy" -> "Photy"
                "elec" -> "Elec"
                "celly" -> "Celly"
                "volt" -> "Volt"
                "boyle" -> "Boyle"
                "luna" -> "Luna"
                "king" -> "Experiment King"
                else -> nameKo
            }
        } else nameKo
}

@Serializable
data class WeeklyRankingConfig(
    val enabled: Boolean = true,
    val label: String = "이번 주 탐험대",
    val disclaimer: String = "",
    val spread: List<Double>,
    val members: List<RankMember>,
    @SerialName("zero_message") val zeroMessage: String = "",
    @SerialName("name_pool") val namePool: List<String>
)

data class RankRow(val key: String, val id: String, val virtual: Boolean, val score: Int)

data class RankResult(
    val week: String,
    val rows: List<RankRow>,
    /** 아이의 등수. 점수가 0이면 null(등수를 숨긴다). */
    val place: Int?,
    /** 바로 위 친구와의 점수 차. 1등이면 0, 등수가 없으면 null. */
    val gapToAbove: Int?
)

val SEOUL: ZoneId = ZoneId.of("Asia/Seoul")

/** FNV-1a 32비트 해시(언어와 상관없이 같은 값). 파이썬 도구와 같은 식이다. */
fun fnv1a(text: String): Long {
    var h = 0x811C9DC5L
    for (b in text.toByteArray(Charsets.UTF_8)) {
        h = ((h xor (b.toLong() and 0xFF)) * 0x01000193L) and 0xFFFFFFFFL
    }
    return h
}

/** 서울 시간 기준으로 그 순간이 속한 주의 월요일. */
fun weekStartOf(epochMillis: Long, zone: ZoneId = SEOUL): LocalDate {
    val day = Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()
    return day.minusDays((day.dayOfWeek.value - 1).toLong())
}

/** 주의 시작(월요일 0시)과 다음 주 시작의 밀리초. 이번 주 쿠키를 셀 때 쓴다. */
fun weekRangeMillis(weekStart: LocalDate, zone: ZoneId = SEOUL): Pair<Long, Long> =
    weekStart.atStartOfDay(zone).toInstant().toEpochMilli() to
        weekStart.plusDays(7).atStartOfDay(zone).toInstant().toEpochMilli()

/** 가상 친구 이름표: 기기마다 한 번 정한 seed로 앞말을 섞어, 같은 기기에서는 항상 같은 이름. */
fun friendNames(seed: String, cfg: WeeklyRankingConfig): Map<String, String> {
    val pool = cfg.namePool.sortedWith(compareBy<String>({ fnv1a("$seed|$it") }, { it }))
    return cfg.members.withIndex().associate { (i, m) -> m.key to "${pool[i]} ${m.displayName}" }
}

/** 가상 친구의 이번 주 점수: 기준값에 주마다 다른 흔들림. 반올림은 파이썬 round와 같게 짝수 쪽으로. */
fun virtualScore(member: RankMember, week: String, spread: List<Double>): Int {
    val u = (fnv1a("$week|${member.key}") % 1000).toDouble() / 999.0
    val lo = spread[0]
    val hi = spread[1]
    return Math.rint(member.base * (lo + (hi - lo) * u)).toInt()
}

/** 아이 점수를 넣으면 전체 순서와 등수를 돌려준다. 같은 점수면 아이가 앞, 0점이면 등수를 숨긴다. */
fun rank(myScore: Int, week: String, cfg: WeeklyRankingConfig): RankResult {
    val rows = (cfg.members.map { RankRow(it.key, it.id, true, virtualScore(it, week, cfg.spread)) } +
        RankRow("me", "me", false, myScore))
        .sortedWith(compareBy<RankRow>({ -it.score }, { it.virtual }, { it.key }))
    if (myScore <= 0) return RankResult(week, rows, null, null)
    val index = rows.indexOfFirst { !it.virtual }
    val gap = if (index > 0) rows[index - 1].score - myScore else 0
    return RankResult(week, rows, index + 1, gap)
}
