package com.gwahakbot.app.room

import java.time.LocalDate

// 아이템 자세한 설명 글. 팝업이 보여 준다.

private fun rarityLine(r: Rarity, sale: Sale): String = when {
    sale != Sale.Always -> "${r.label} 등급 · ${saleText(sale)} 파는 한정 소품이에요."
    r == Rarity.RARE -> "레어 등급 · 이번 주 특별 진열이에요. 몇 주 뒤에 다시 나와요."
    else -> "${r.label} 등급 · 언제나 살 수 있어요."
}

fun decorInfo(d: Decor, today: LocalDate): List<String> {
    val lines = mutableListOf<String>()
    lines += rarityLine(d.rarity, d.sale)
    itemStory(d.id)?.let { lines += it }
    lines += when {
        d.kind == DecorKind.MASCOT -> "마스코트의 ${d.place}에 쓰는 소품이에요. 마스코트 친구들에게 어울려 봐요."
        d.slot == null -> "방의 벽·창문·바닥을 꾸며요. 배경은 하나만 고를 수 있어요."
        else -> "${d.place} 위에 올려 두는 소품이에요. ${d.place} 하나에 ${MAX_PER_SLOT}개 올릴 수 있어요."
    }
    if (d.sale != Sale.Always && !isOnSale(d.sale, today)) lines += "지금은 판매 기간이 아니에요. ${saleText(d.sale)} 살 수 있어요."
    return lines
}

fun skinInfo(s: Skin, today: LocalDate): List<String> {
    val lines = mutableListOf<String>()
    lines += when {
        s.sale != Sale.Always -> "${s.rarity.label} 등급 · ${saleText(s.sale)} 파는 한정 가구 스킨이에요."
        s.rarity == Rarity.RARE -> "레어 등급 · 이번 주 특별 진열이에요. 몇 주 뒤에 다시 나와요."
        else -> "${s.rarity.label} 등급 · 언제나 살 수 있어요."
    }
    skinStory(s.id)?.let { lines += it }
    lines += "${placeName(s.furniture)}의 모습을 바꿔요. 산 스킨은 언제든 다시 고를 수 있고, 기본 모습으로도 돌아갈 수 있어요."
    if (s.sale != Sale.Always && !isOnSale(s.sale, today)) lines += "지금은 판매 기간이 아니에요."
    return lines
}
