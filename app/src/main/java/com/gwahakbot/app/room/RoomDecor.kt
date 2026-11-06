package com.gwahakbot.app.room

// 방 소품과 마스코트 소품 목록. 그림은 목요일부터 만든다.
// 방 소품은 상단이 넓은 가구(책상, 선반, 실험대) 위에 올린다. 가구 하나에 최대 3개(MAX_PER_SLOT).
// 벽·바닥·창문·천장에 붙는 것은 배경(slot = null)으로, 방 배경을 하나만 고른다.
// 마스코트 소품은 머리·목·얼굴 위치만 쓴다. 옷, 유리 소품, 글자 소품, 손에 든 소품은 넣지 않는다.
// 1차(firstStage = true)는 방 소품 3개, 마스코트 소품 3개.

enum class DecorKind { ROOM, MASCOT }

/** 등급과 가격(2026-10-31 사용자 결정). 일반 100, 레어 300, 유니크 1000(한정 판매). */
enum class Rarity(val label: String, val price: Int) {
    COMMON("일반", 100),
    RARE("레어", 300),
    UNIQUE("유니크", 1000),
}

/**
 * 소품 하나.
 * place는 보여 줄 자리 이름(책상·선반·실험대·배경, 또는 머리·목·얼굴).
 * slot은 방 소품이 올라가는 가구이고, null이면 배경이다.
 */
data class Decor(
    val id: String,
    val kind: DecorKind,
    val name: String,
    val place: String,
    val rarity: Rarity,
    val slot: Furniture? = null,
    val firstStage: Boolean = false,
    val sale: Sale = Sale.Always,
) {
    val price: Int get() = rarity.price
}

/** 가구 위 한 칸에 올릴 수 있는 소품 수(제미나이 제안). */
const val MAX_PER_SLOT = 1

fun placeName(slot: Furniture?): String = when (slot) {
    Furniture.DESK -> "책상"
    Furniture.SHELF -> "선반"
    Furniture.LAB_TABLE -> "실험대"
    Furniture.STUDY -> "책상"
    null -> "배경"
}

private val C = Rarity.COMMON
private val R = Rarity.RARE
private val U = Rarity.UNIQUE

private fun room(
    id: String,
    name: String,
    slot: Furniture?,
    rarity: Rarity,
    firstStage: Boolean = false,
    sale: Sale = Sale.Always,
) = Decor(id, DecorKind.ROOM, name, placeName(slot), rarity, slot, firstStage, sale)

private fun mascot(
    id: String,
    name: String,
    place: String,
    rarity: Rarity,
    firstStage: Boolean = false,
    sale: Sale = Sale.Always,
) = Decor(id, DecorKind.MASCOT, name, place, rarity, null, firstStage, sale)

val DECOR_ITEMS: List<Decor> = listOf(
    // ── 방 소품 (상시 판매) ──
    room("room_moon_lamp", "달 모양 무드등", Furniture.DESK, C, firstStage = true),
    room("room_plant", "초록 새싹 화분", Furniture.SHELF, C, firstStage = true),
    room("room_space_window", "창밖 신비한 우주", null, C, firstStage = true),
    room("room_thermo", "큰 막대 온도계", Furniture.SHELF, C),
    room("room_rug", "나침반 모양 러그", null, C),
    room("room_globe", "빙글빙글 지구본", Furniture.DESK, R),
    room("room_star_frame", "반짝 별자리 액자", Furniture.SHELF, R),
    room("room_planet_mobile", "태양계 행성 모빌", Furniture.SHELF, R),
    room("room_telescope", "천체 망원경", Furniture.DESK, R),
    room("room_sea_window", "창밖 푸른 바닷속", null, R),
    room("room_gravel_mat", "동글동글 자갈 매트", null, C),
    room("room_rainbow_arch", "무지개 아치 장식", null, R),
    room("room_cloud_mobile", "뭉게구름 빗방울 모빌", null, R),
    room("room_mushroom_pot", "통통 버섯 화분", Furniture.SHELF, C),
    room("room_magnet_wall", "말굽자석 벽걸이", null, C),
    room("room_cup_phone", "종이컵 전화기 줄", null, C),
    room("room_volcano_model", "꼬마 화산 모형", Furniture.LAB_TABLE, R),
    room("room_rainbow_window", "창밖 맑은 무지개 동산", null, R),
    room("room_dino_window", "창밖 공룡 시대 숲", null, R),
    room("room_dino_footprint", "공룡 발자국 바위", Furniture.SHELF, R),
    room("room_rocket_lamp", "로켓 모양 스탠드", Furniture.DESK, C),
    room("room_bubble_lamp", "물방울 무드등", Furniture.LAB_TABLE, C),
    room("room_sun_cushion", "해 모양 방석", Furniture.DESK, C),
    room("room_crystal", "반짝 수정 장식", Furniture.DESK, R),
    room("room_robot_toy", "미니 로봇 장난감", Furniture.LAB_TABLE, R),
    room("room_rainbow_thermo", "무지개 온도계", Furniture.SHELF, R),
    room("room_starfish_planter", "불가사리 산호 화분", Furniture.LAB_TABLE, R),
    room("room_sundew_pot", "끈끈이주머니 화분", Furniture.LAB_TABLE, R),
    room("room_leaf_curtain", "나뭇잎 무늬 커튼", null, C),
    room("room_star_ceiling", "별빛 천장 조명", null, R),

    // ── 방 소품 2차 15개 (2026-11-01 그림 완료) ──
    room("room_pencil_cup", "연필 꽂이 컵", Furniture.DESK, C),
    room("room_magnifier", "돋보기", Furniture.DESK, C),
    room("room_compass", "나침반", Furniture.DESK, C),
    room("room_lava_lamp", "용암 무드등", Furniture.DESK, R),
    room("room_pendulum", "진자 장난감", Furniture.DESK, R),
    room("room_book_stack", "과학책 쌓기", Furniture.SHELF, C),
    room("room_crystal_jar", "광물 병", Furniture.SHELF, C),
    room("room_plant_hanger", "식물 행잉 화분", Furniture.SHELF, R),
    room("room_dino_egg", "공룡 알 장식", Furniture.SHELF, R),
    room("room_paper_plane", "종이비행기", Furniture.SHELF, C),
    room("room_wind_chime", "바람 종", Furniture.SHELF, C),
    room("room_test_tube_rack", "시험관 꽂이", Furniture.LAB_TABLE, C),
    room("room_beaker_bubble", "비커 방울", Furniture.LAB_TABLE, C),
    room("room_solar_panel", "미니 태양광 패널", Furniture.LAB_TABLE, R),
    room("room_snail_terrarium", "달팽이 테라리움", Furniture.LAB_TABLE, R),

    // ── 한정 판매 (유니크 1000쿠키). 월별: 그 달 한 달 동안만 판매 ──
    room("lim_01", "새해 별자리 지구본", Furniture.DESK, U, sale = Sale.Month(1)),
    room("lim_02", "보글보글 핫팩 머그컵", Furniture.DESK, U, sale = Sale.Month(2)),
    room("lim_03", "몽글몽글 돋아난 새싹 화분", Furniture.SHELF, U, sale = Sale.Month(3)),
    room("lim_04", "알록달록 과학 상자 씨앗 주머니", Furniture.LAB_TABLE, U, sale = Sale.Month(4)),
    room("lim_05", "씽씽 바람개비 액자", null, U, sale = Sale.Month(5)),
    room("lim_06", "맑은 물방울 항아리", Furniture.LAB_TABLE, U, sale = Sale.Month(6)),
    room("lim_07", "반짝반짝 꼬마 별 전등", Furniture.DESK, U, sale = Sale.Month(7)),
    room("lim_08", "시원한 물방울 모형", Furniture.LAB_TABLE, U, sale = Sale.Month(8)),
    room("lim_09", "황금빛 벼 이슬 방울", Furniture.SHELF, U, sale = Sale.Month(9)),
    room("lim_10", "빨갛게 익은 도토리 바구니", Furniture.SHELF, U, sale = Sale.Month(10)),
    room("lim_11", "폭신한 목도리 눈사람 인형", Furniture.SHELF, U, sale = Sale.Month(11)),
    room("lim_12", "반짝이는 크리스마스 트리 모형", Furniture.SHELF, U, sale = Sale.Month(12)),
    // ── 특별한 날 한정 (그날 하루만 판매, 유니크 1000쿠키) ──
    room("day_0815", "무궁화 한 송이 장식", Furniture.SHELF, U, sale = Sale.Day(8, 15)),
    room("day_1001", "멋진 파일럿 헬멧 장식", Furniture.SHELF, U, sale = Sale.Day(10, 1)),
    room("day_1031", "싱긋 호박 주머니 전등", Furniture.DESK, U, sale = Sale.Day(10, 31)),

    // ── 마스코트 소품 (1차 3개: 머리 위 새싹 핀, 노란 헬멧, 전구 머리띠) ──
    mascot("mascot_sprout_pin", "머리 위 새싹 핀", "머리", C, firstStage = true),
    mascot("mascot_helmet", "안전 제일 노란 헬멧", "머리", C, firstStage = true),
    mascot("mascot_bulb_band", "반짝 전구 머리띠", "머리", C, firstStage = true),
    mascot("mascot_bow_tie", "빨간 나비넥타이", "목", C),
    mascot("mascot_glasses", "동글동글 박사님 안경", "얼굴", R),
    mascot("mascot_goggles", "과학 실험 보안경", "얼굴", R),
    mascot("mascot_star_hat", "꼬마 마법사 별 모자", "머리", R),
    mascot("mascot_grad_cap", "꼬마 박사 학위모", "머리", R),
    mascot("mascot_leaf_hat", "탐험가 나뭇잎 모자", "머리", C),
    mascot("mascot_space_helmet", "동그란 우주 헬멧", "머리", R),
    mascot("mascot_stethoscope", "하트 청진기 목걸이", "목", R),
    mascot("mascot_water_crown", "물방울 왕관", "머리", R),
    mascot("mascot_spark_clip", "번개 찌릿 머리핀", "머리", C),
    mascot("mascot_pinwheel_hat", "빙글빙글 바람개비 모자", "머리", C),
    mascot("mascot_sunflower_necklace", "해바라기 꽃 목걸이", "목", C),
    mascot("mascot_saturn_band", "토성 고리 머리띠", "머리", R),
    mascot("mascot_note_band", "음표 통통 머리띠", "머리", C),
    mascot("mascot_cloud_hat", "뭉게구름 모자", "머리", C),
    mascot("mascot_dino_horn_hat", "공룡 뿔 모자", "머리", C),
    mascot("mascot_rainbow_scarf", "무지개 목도리", "목", R),
    mascot("mascot_sun_visor", "해 모양 모자", "머리", C),
    mascot("mascot_leaf_scarf", "풀잎 목도리", "목", C),
    mascot("mascot_foam_crown", "하얀 거품 왕관", "머리", R),
    mascot("mascot_magnet_brooch", "말굽 자석 브로치", "목", C),
    mascot("mascot_ufo_hat", "꼬마 우주선 모자", "머리", R),
    mascot("mascot_bee_band", "꿀벌 더듬이 머리띠", "머리", C),
    mascot("mascot_rocket_locket", "로켓 뱃지 목걸이", "목", C),
    mascot("mascot_ice_crown", "얼음 결정 왕관", "머리", R),
    mascot("mascot_flame_hat", "작은 불꽃 모자", "머리", R),
    mascot("mascot_fossil_necklace", "화석 목걸이", "목", C),

    // ── 유니크 마스코트 소품 12개 (월별 한정, 1000쿠키, 머리·목만). 그림 파일 이름이 id ──
    mascot("mascot_uniq_01_sunrise_cap", "해돋이 금빛 모자", "머리", U, sale = Sale.Month(1)),
    mascot("mascot_uniq_02_snow_band", "눈꽃 머리띠", "머리", U, sale = Sale.Month(2)),
    mascot("mascot_uniq_03_sprout_wreath", "새싹 화관", "머리", U, sale = Sale.Month(3)),
    mascot("mascot_uniq_04_blossom_necklace", "벚꽃 목걸이", "목", U, sale = Sale.Month(4)),
    mascot("mascot_uniq_05_rose_wreath", "장미 머리핀 화관", "머리", U, sale = Sale.Month(5)),
    mascot("mascot_uniq_06_water_drop", "물방울 펜던트 목걸이", "목", U, sale = Sale.Month(6)),
    mascot("mascot_uniq_07_firefly_cap", "반딧불 별 모자", "머리", U, sale = Sale.Month(7)),
    mascot("mascot_uniq_08_sunflower_crown", "해바라기 왕관", "머리", U, sale = Sale.Month(8)),
    mascot("mascot_uniq_09_moon_necklace", "하얀 달 목걸이", "목", U, sale = Sale.Month(9)),
    mascot("mascot_uniq_10_maple_crown", "단풍 잎 왕관", "머리", U, sale = Sale.Month(10)),
    mascot("mascot_uniq_11_knit_hat", "폭신 털모자", "머리", U, sale = Sale.Month(11)),
    mascot("mascot_uniq_12_santa_bell_hat", "산타 방울 모자", "머리", U, sale = Sale.Month(12)),
)
