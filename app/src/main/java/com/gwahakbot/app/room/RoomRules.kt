package com.gwahakbot.app.room

// 내 실험실(꾸미기 방)의 규칙: 마스코트 방문 결정과 가구 스킨 구매.
// 화면 코드에 의존하지 않는 순수 함수라서 단위 시험으로 확인할 수 있다.
// 1차 범위: 기본 가구 3개, 가구마다 스킨 2개, 쿠키로 구매(확률 없음), 실험 끝나면 담당 마스코트 1명 방문.

/** 실험 주제 4가지. 마스코트 한 명이 하나씩 맡는다. */
enum class RoomTopic { LIGHT_SPACE, ELECTRIC_SOUND, HEAT_MATTER, LIFE_EARTH }

/** 방에 놀러 오는 마스코트. id는 mascots 그림 파일 이름(예: photy_default)과 같다. */
data class RoomMascot(val id: String, val name: String, val topics: Set<RoomTopic>)

val ROOM_MASCOTS: List<RoomMascot> = listOf(
    RoomMascot("photy", "포티", setOf(RoomTopic.LIGHT_SPACE)),
    RoomMascot("elec", "일렉", setOf(RoomTopic.ELECTRIC_SOUND)),
    RoomMascot("boyle", "보일", setOf(RoomTopic.HEAT_MATTER)),
    RoomMascot("celly", "셀리", setOf(RoomTopic.LIFE_EARTH)),
)

/** 실험 주제를 맡은 담당 마스코트. */
fun ownerOf(topic: RoomTopic): RoomMascot = ROOM_MASCOTS.first { topic in it.topics }

/**
 * 실험을 끝냈을 때 방문할 마스코트.
 * 담당 마스코트가 직전 방문 마스코트와 다르면 담당이 온다.
 * 같으면 같은 마스코트가 연속으로 오지 않게 나머지 중에서 [pick]이 고른 마스코트가 대신 온다.
 */
fun pickVisitor(topic: RoomTopic, lastVisitorId: String?, pick: (List<RoomMascot>) -> RoomMascot): RoomMascot {
    val owner = ownerOf(topic)
    if (owner.id != lastVisitorId) return owner
    return pick(ROOM_MASCOTS.filter { it.id != owner.id })
}

/** 방의 가구. STUDY(벽 가운데 공부 책상)는 책상용 소품을 올린다. */
enum class Furniture { DESK, SHELF, LAB_TABLE, STUDY }

/** 이 가구 위에 올릴 수 있는 소품의 자리. 공부 책상은 책상 소품을 같이 쓴다. */
val Furniture.decorSlot: Furniture
    get() = if (this == Furniture.STUDY) Furniture.DESK else this

/** 가구 스킨. 가격은 쿠키. 기본 모습은 무료로 처음부터 있다. */
data class Skin(
    val id: String,
    val furniture: Furniture,
    val name: String,
    val price: Int,
    val rarity: Rarity = Rarity.COMMON,
    val sale: Sale = Sale.Always,
) {
    /** 월별 한정 스킨은 assets/room/skins/skin_<id>.webp, 기본 스킨은 assets/room/items/furn_<id>.webp. */
    val imageFolder: String get() = if (sale is Sale.Month) "skins" else "items"
    val imageId: String get() = if (sale is Sale.Month) "skin_$id" else "furn_$id"
}

/** 월별 한정 유니크 스킨 36개(12개월 x 가구 3). 그 달 한 달 동안 1000쿠키로 판다. */
private val MONTH_THEMES = listOf(
    "별빛 밤하늘", "눈꽃 겨울", "새싹 봄", "벚꽃 분홍", "초록 덩굴", "푸른 물결",
    "무지개 장마", "해바라기 여름", "한가위 보름달", "단풍 가을", "따뜻한 차 향기", "크리스마스",
)

val MONTHLY_SKINS: List<Skin> = (1..12).flatMap { m ->
    val key = "m" + m.toString().padStart(2, '0')
    listOf(
        Skin("desk_$key", Furniture.DESK, MONTH_THEMES[m - 1] + " 책상", Rarity.UNIQUE.price, Rarity.UNIQUE, Sale.Month(m)),
        Skin("shelf_$key", Furniture.SHELF, MONTH_THEMES[m - 1] + " 선반", Rarity.UNIQUE.price, Rarity.UNIQUE, Sale.Month(m)),
        Skin("lab_$key", Furniture.LAB_TABLE, MONTH_THEMES[m - 1] + " 실험대", Rarity.UNIQUE.price, Rarity.UNIQUE, Sale.Month(m)),
    )
}

/** 1차 스킨: 가구마다 2개. 첫 번째 100쿠키(일반), 두 번째 300쿠키(레어). (2026-10-31 사용자 결정) */
val ROOM_SKINS: List<Skin> = listOf(
    Skin("desk_wood", Furniture.DESK, "나무 책상", 100),
    Skin("desk_space", Furniture.DESK, "우주 책상", 300, Rarity.RARE),
    Skin("shelf_white", Furniture.SHELF, "하얀 선반", 100),
    Skin("shelf_forest", Furniture.SHELF, "숲속 선반", 300, Rarity.RARE),
    Skin("lab_blue", Furniture.LAB_TABLE, "파란 실험대", 100),
    Skin("lab_rainbow", Furniture.LAB_TABLE, "무지개 실험대", 300, Rarity.RARE),
) + MONTHLY_SKINS

/** 방문 말풍선 복습 문장. 마스코트마다 2개씩, 아이 눈높이로. */
val VISIT_LINES: Map<String, List<String>> = mapOf(
    "photy" to listOf("빛이 물체에 막히면 뒤쪽에 검은 그림자가 생기는 거, 정말 신기하지?", "지구가 빙글빙글 돌아서 낮과 밤이 바뀌는 걸 잘 봤구나!"),
    "elec" to listOf("소리가 날 때 물체가 부르르 떨리는 걸 찾다니, 대단한 걸!", "자석은 쇠로 된 물건만 철썩 끌어당긴다는 걸 완벽하게 알게 됐네!"),
    "boyle" to listOf("병을 덮으면 안에 있던 공기가 다 타서 촛불이 꺼지는 거 봤지?", "따뜻한 물이나 공기는 위로 올라간다는 걸 오늘 확실히 배웠네!"),
    "celly" to listOf("물이 졸졸 흐르면서 흙 언덕 모양이 어떻게 바뀌는지 잘 관찰했어!", "운동을 하고 나면 우리 몸이 숨도 더 빠르게 쉬는 걸 알게 됐구나!"),
)

/** 방문 한 번의 내용: 어떤 주제를 끝냈고 누가 왔는지. */
data class Visit(val topic: RoomTopic, val visitor: RoomMascot)

/** 이름 뒤에 붙는 주격 조사(이/가). 마지막 글자에 받침이 있으면 "이". */
fun subjectOf(name: String): String {
    val code = name.last().code - 0xAC00
    return if (code >= 0 && code % 28 != 0) name + "이" else name + "가"
}

/** 방문 인사말. 담당이 오면 "~가 놀러 왔어요", 대신 오면 "~가 바빠서 ~가 대신 구경 왔어!". */
fun greetingOf(topic: RoomTopic, visitor: RoomMascot): String {
    val owner = ownerOf(topic)
    return if (owner.id == visitor.id) "${subjectOf(visitor.name)} 놀러 왔어요!"
    else "${subjectOf(owner.name)} 바빠서 ${subjectOf(visitor.name)} 대신 구경 왔어!"
}

/** 말풍선 복습 문장 하나를 고른다. */
fun visitLine(visitor: RoomMascot): String = VISIT_LINES[visitor.id]?.random() ?: "놀러 왔어요!"

sealed class BuyResult {
    object Bought : BuyResult()
    object AlreadyOwned : BuyResult()
    object NotEnoughCookies : BuyResult()
}

/** 스킨을 살 수 있는지 판단한다. 이미 가진 스킨은 다시 사지 않는다. 확률 뽑기는 없다. */
fun buySkin(skin: Skin, owned: Set<String>, cookies: Int): BuyResult = buyItem(skin.id, skin.price, owned, cookies)

/** 스킨과 소품 공통 구매 규칙. 이미 가진 것은 다시 사지 않고, 쿠키가 모자라면 못 산다. */
fun buyItem(id: String, price: Int, owned: Set<String>, cookies: Int): BuyResult = when {
    id in owned -> BuyResult.AlreadyOwned
    cookies < price -> BuyResult.NotEnoughCookies
    else -> BuyResult.Bought
}
