package com.gwahakbot.app.space

/** 문제 ID → 우주 도감 카드 키. 문제를 푼 뒤 "실제 사진 보기"로 해당 NASA 사진을 보여 준다. */
internal val SPACE_LINKS: Map<String, String> = buildMap {
    // 행성 설명 문제 (설명 → 행성 / 행성 → 설명)
    listOf("fact_e_ear_0024", "fact_e_ear_0025", "kid_l_ear_0004").forEach { put(it, "mercury") }
    listOf("fact_e_ear_0026", "fact_e_ear_0027").forEach { put(it, "venus") }
    listOf(
        "fact_e_ear_0028", "fact_e_ear_0029", "kid_p_ear_0054", "kid_p_ear_0106", "kid_k_ear_0016",
        "kid_k_n0043", "kid_k_n0044", "kid_p_ear_0055", "kid_l_ear_0038"
    ).forEach { put(it, "earth") }
    listOf("fact_e_ear_0030", "fact_e_ear_0031", "kid_l_ear_0019").forEach { put(it, "mars") }
    listOf("fact_e_ear_0032", "fact_e_ear_0033", "kid_l_ear_0005", "kid_e34_n0192").forEach { put(it, "jupiter") }
    listOf("fact_e_ear_0034", "fact_e_ear_0035", "kid_l_ear_0020").forEach { put(it, "saturn") }
    listOf("fact_e_ear_0036", "fact_e_ear_0037").forEach { put(it, "neptune") }
    // 태양
    listOf("kid_l_ear_0006", "kid_e34_n0193", "kid_e_ear_0047", "kid_k_n0046").forEach { put(it, "sun") }
    // 달
    listOf("kid_l_ear_0036", "kid_l_ear_0037", "kid_l_ear_0078", "kid_e56_n0127", "kid_l_ear_0039", "kid_k_ear_0036").forEach { put(it, "moon") }
    // 우주 탐사
    listOf("kid_p_ear_0076", "kid_p_ear_0107").forEach { put(it, "spacewalk") }
    put("kid_p_ear_0078", "launch")
    // 망원경 (도구 문제) → 허블 우주 망원경
    listOf("fact_e_inq_0020", "fact_e_inq_0021", "fact_p_inq_0003", "fact_p_inq_0004").forEach { put(it, "hubble") }
    // 별자리 문제 → 별자리 카드
    listOf("kid_e_ear_0019", "kid_e_ear_0048", "kid_e34_n0191").forEach { put(it, "bigdipper") }
    put("kid_l_ear_0097", "cygnus")
    put("kid_l_ear_0098", "orion")
}

fun spaceCardKeyFor(questionId: String): String? = SPACE_LINKS[questionId]
