package com.gwahakbot.app.sim

import com.gwahakbot.app.data.Question

// "실험해 보기" 미니 실험의 종류와, 문항 ID에 어떤 실험을 붙일지 정하는 곳.
// 문항 데이터(data/*.json)는 고치지 않는다. 문항 ID가 바뀌지 않으므로 이 표만 늘리면 실험이 늘어난다.
// 안드로이드 화면 코드에 의존하지 않아서 단위 시험으로 확인할 수 있다.

enum class CircuitMode { SWITCH, SERIES, PARALLEL }
enum class CandleMode { SINGLE, SMALL_AND_BIG }
enum class SunMode { TEMPERATURE, ICE }
enum class SoundMode { DRUM, STRING }
enum class ShadowMode { WALL, ANGLE }
enum class MirrorMode { WRITING, LIGHT }
enum class LensMode { FOCUS, MAGNIFY }
enum class RotationMode { ROTATE, REVOLVE }
enum class IcePair { SUN_SHADE, METAL_PAPER, SALT, HAND_PLATE }

sealed class SimSpec {
    data class Circuit(val mode: CircuitMode) : SimSpec()
    // preselect: 문제에 나온 물건 이름(없으면 첫 물건)
    data class Conductor(val preselect: String?) : SimSpec()
    data class Candle(val mode: CandleMode) : SimSpec()
    data class SunPaper(val mode: SunMode) : SimSpec()
    data class Heat(val mode: HeatMode) : SimSpec()
    object Convection : SimSpec()
    // preselect: 문제에 나온 물건 이름(없으면 첫 물건)
    data class Magnet(val preselect: String?) : SimSpec()
    data class Floating(val preselect: String?) : SimSpec()
    data class Sound(val mode: SoundMode) : SimSpec()
    // cmPerWeight: 문제 글에 나온 "추 1개에 늘어나는 cm"(없으면 기본값)
    data class SpringStretch(val cmPerWeight: Int?) : SimSpec()
    data class Shadow(val mode: ShadowMode) : SimSpec()
    object Evaporation : SimSpec()
    // 젖은 수건: 빨래 건조대(바람 통함) vs 방 안(바람 없음)
    object EvaporationWind : SimSpec()
    // 비닐 덮개: 비닐로 덮은 병이 햇볕에서 더 따뜻해진다.
    object Vinyl : SimSpec()
    object Moon : SimSpec()
    data class Mirror(val mode: MirrorMode) : SimSpec()
    data class Lens(val mode: LensMode) : SimSpec()
    data class Ice(val pair: IcePair) : SimSpec()
    object Season : SimSpec()
    object Condensation : SimSpec()
    object WaterCycle : SimSpec()
    data class Rotation(val mode: RotationMode) : SimSpec()
    // 속력: 문제 글에서 읽은 거리(m)와 시간(초)
    data class Speed(val meters: Int, val seconds: Int) : SimSpec()
    object SpeedRace : SimSpec()
    // preselect: 문제에 나온 물질 이름(없으면 첫 물질)
    data class Dissolve(val preselect: String?) : SimSpec()
    data class SolutionMass(val waterG: Int, val sugarG: Int) : SimSpec()
    data class Indicator(val kind: IndicatorKind, val liquid: String?) : SimSpec()
    data class Ramp(val mode: RampMode) : SimSpec()
    data class Germination(val planted: Int, val sprouted: Int) : SimSpec()
    data class Energy(val preselect: String?) : SimSpec()
    data class Separation(val mixKey: String?) : SimSpec()
    object Saturation : SimSpec()
    object Seesaw : SimSpec()
    object Friction : SimSpec()
    data class Thermometer(val from: Int, val to: Int) : SimSpec()
    data class MagnetPole(val compass: Boolean) : SimSpec()
    object GermCond : SimSpec()
    object Cloud : SimSpec()
    object Volcano : SimSpec()
    object VolcanoModel : SimSpec()
    object Quake : SimSpec()
    data class Rocks(val preselect: String?) : SimSpec()
    object Dew : SimSpec()
    data class Strata(val fossil: Boolean) : SimSpec()
    // 젖은 모래(퇴적물)를 눌러 굳히기: 지층 실험의 "눌러 굳히기" 단계로 확인한다.
    object StrataPress : SimSpec()
    // 흙 언덕 실험: askWhere면 "가장 많이 깎이는 곳", 아니면 "경사가 클수록 쓸려 가는 쪽"을 묻는다.
    data class Erosion(val askWhere: Boolean) : SimSpec()
    object Electromagnet : SimSpec()
    object FoodChain : SimSpec()
    object Combustion : SimSpec()
    object Photosynthesis : SimSpec()
    object Prism : SimSpec()
    object Echo : SimSpec()
    object Breath : SimSpec()
    object Pulse : SimSpec()
    object State : SimSpec()
    object Filings : SimSpec()
    object Celery : SimSpec()
    object Freeze : SimSpec()
    object MeltMass : SimSpec()
    data class WaterAbsorb(val left: String, val right: String) : SimSpec()
    data class Fall(val bounce: Boolean) : SimSpec()
    data class Tilt(val tilted: Boolean) : SimSpec()
    data class Air(val mode: String) : SimSpec()
}

// 자석에 붙는 물건(철로 된 것). 나머지 물건은 붙지 않는다. 문항 데이터의 정답과 같다.
val MAGNETIC_KEYS: Set<String> = setOf("철못", "클립", "볼트", "압정")

// 물에 넣었을 때 결과가 분명한 물건: true면 뜨고 false면 가라앉는다. 문항 데이터의 정답과 같다.
val FLOAT_RESULT: Map<String, Boolean> = mapOf(
    "스티로폼" to true, "코르크" to true, "나무 젓가락" to true, "페트병" to true,
    "나뭇잎" to true, "탁구공" to true, "양초" to true, "빨대" to true,
    "철못" to false, "클립" to false, "볼트" to false, "압정" to false,
    "돌멩이" to false, "유리구슬" to false, "구리선" to false
)
val FLOAT_ITEMS: List<ConductorItem> get() = CONDUCTOR_ITEMS.filter { it.key in FLOAT_RESULT }

// 전도체 시험에 쓰는 물건: 표시 이름, 문제 글에서 찾을 말, 전기가 통하는지
data class ConductorItem(val label: String, val key: String, val conducts: Boolean, val icon: String)

val CONDUCTOR_ITEMS: List<ConductorItem> = listOf(
    ConductorItem("철못", "철못", true, "🔩"),
    ConductorItem("클립", "클립", true, "📎"),
    ConductorItem("구리선", "구리선", true, "🟤"),
    ConductorItem("알루미늄 포일", "포일", true, "🪙"),
    ConductorItem("볼트", "볼트", true, "🔧"),
    ConductorItem("압정", "압정", true, "📌"),
    ConductorItem("연필심(흑연)", "연필심", true, "✏️"),
    ConductorItem("스티로폼 공", "스티로폼", false, "⚪"),
    ConductorItem("코르크 마개", "코르크", false, "🍾"),
    ConductorItem("나무 젓가락", "나무 젓가락", false, "🥢"),
    ConductorItem("빈 페트병", "페트병", false, "🧴"),
    ConductorItem("나뭇잎", "나뭇잎", false, "🍃"),
    ConductorItem("탁구공", "탁구공", false, "🏓"),
    ConductorItem("양초", "양초", false, "🕯️"),
    ConductorItem("돌멩이", "돌멩이", false, "🪨"),
    ConductorItem("유리구슬", "유리구슬", false, "🔮"),
    ConductorItem("고무 지우개", "지우개", false, "🧽"),
    ConductorItem("플라스틱 빨대", "빨대", false, "🥤"),
    ConductorItem("마른 헝겊", "헝겊", false, "🧣"),
    ConductorItem("도자기 컵", "도자기", false, "☕"),
    ConductorItem("유리판", "유리판", false, "🪟"),
    ConductorItem("투명 비닐", "비닐", false, "🛍️"),
    ConductorItem("기름종이", "기름종이", false, "📄"),
    ConductorItem("한지", "한지", false, "📃"),
    ConductorItem("두꺼운 판지", "판지", false, "📦")
)

object SimRegistry {
    private val circuitById: Map<String, CircuitMode> = mapOf(
        "kid_e_phy_0016" to CircuitMode.SWITCH,
        "kid_e_phy_0017" to CircuitMode.SWITCH,
        "kid_e_phy_0040" to CircuitMode.SWITCH,
        "kid_e_phy_0075" to CircuitMode.SWITCH,
        "kid_e56_n0145" to CircuitMode.SWITCH,
        "kid_e56_n0150" to CircuitMode.SWITCH,
        "kid_e56_n0177" to CircuitMode.SWITCH,
        "kid_e34_n0090" to CircuitMode.SWITCH,
        "kid_e56_n0146" to CircuitMode.SERIES,
        "kid_l_phy_0003" to CircuitMode.SERIES,
        "kid_l_phy_0068" to CircuitMode.SERIES,
        "kid_e56_n0147" to CircuitMode.PARALLEL,
        "kid_l_phy_0004" to CircuitMode.PARALLEL,
        "kid_l_phy_0069" to CircuitMode.PARALLEL
    )

    // 전도체 시험: 문제에 나온 물건이 미리 골라져 있다.
    private val conductorById: Map<String, String?> = mapOf(
        "kid_e_phy_0074" to "연필심",
        "kid_l_phy_0026" to "연필심",
        "kid_e56_n0178" to "클립"
    )

    private val candleById: Map<String, CandleMode> = mapOf(
        "kid_e56_n0023" to CandleMode.SINGLE,
        "kid_e56_n0190" to CandleMode.SINGLE,
        "kid_e_che_0013" to CandleMode.SINGLE,
        "kid_e_che_0069" to CandleMode.SINGLE,
        "kid_l_che_0023" to CandleMode.SMALL_AND_BIG
    )

    private val sunById: Map<String, SunMode> = mapOf(
        "kid_e56_n0175" to SunMode.TEMPERATURE,
        "kid_e_ear_0089" to SunMode.ICE
    )

    private val heatById: Map<String, HeatMode> = mapOf(
        "kid_l_phy_0009" to HeatMode.RODS,
        "kid_l_phy_0091" to HeatMode.RODS,
        "kid_e56_n0167" to HeatMode.SPOONS
    )

    private val convectionIds: Set<String> = setOf("kid_l_phy_0085", "kid_e56_n0168")

    // 그림자: 손전등과 물체 사이 거리(벽), 빛의 높이(해가 낮을수록 길다)
    private val shadowById: Map<String, ShadowMode> = mapOf(
        "kid_e_phy_0001" to ShadowMode.WALL, "kid_e_phy_0033" to ShadowMode.WALL, "kid_e_phy_0050" to ShadowMode.WALL,
        "fact_e_phy_0125" to ShadowMode.WALL, "fact_k_phy_0058" to ShadowMode.WALL,
        "kid_e_phy_0034" to ShadowMode.ANGLE, "kid_e_ear_0028" to ShadowMode.ANGLE, "kid_e_ear_0066" to ShadowMode.ANGLE,
        "kid_l_phy_0046" to ShadowMode.ANGLE, "kid_e56_n0173" to ShadowMode.ANGLE, "kid_l_ear_0087" to ShadowMode.ANGLE,
        "kid_l_ear_0119" to ShadowMode.ANGLE, "kid_l_ear_0077" to ShadowMode.ANGLE
    )

    // 용수철: 추를 달수록 늘어나는 길이
    private val springIds: Set<String> = setOf("kid_e_phy_0012", "kid_e34_n0006", "kid_e34_n0007", "kid_e34_n0011")

    // 소리는 떨림: 북을 세게/살살 치기, 줄의 굵기·팽팽함에 따른 높낮이
    private val soundById: Map<String, SoundMode> = mapOf(
        "kid_e34_n0101" to SoundMode.DRUM, "kid_e_phy_0025" to SoundMode.DRUM, "kid_e_phy_0031" to SoundMode.DRUM,
        "kid_e_phy_0088" to SoundMode.DRUM, "kid_k_phy_0004" to SoundMode.DRUM, "kid_p_phy_0011" to SoundMode.DRUM,
        "kid_k_n0079" to SoundMode.DRUM, "kid_l_phy_0079" to SoundMode.DRUM, "kid_e_phy_0004" to SoundMode.DRUM,
        "kid_e34_n0182" to SoundMode.DRUM, "kid_k_n0070" to SoundMode.DRUM, "kid_k_phy_0022" to SoundMode.DRUM,
        "kid_p_phy_0008" to SoundMode.DRUM, "fact_e_phy_0124" to SoundMode.DRUM,
        "kid_e_phy_0030" to SoundMode.STRING, "kid_e34_n0185" to SoundMode.STRING, "kid_e_phy_0087" to SoundMode.STRING,
        "kid_k_n0077" to SoundMode.STRING, "kid_p_phy_0007" to SoundMode.STRING, "kid_l_phy_0032" to SoundMode.STRING
    )

    // "어떤 물체가 자석에 붙을까요?" 종류 문항
    private val magnetIds: Set<String> = setOf(
        "fact_e_phy_0107", "fact_e_phy_0108", "kid_e34_n0067", "kid_e_che_0021",
        "kid_l_che_0036", "kid_e_phy_0007", "kid_e_inq_0010"
    )

    // "어떤 물체가 물에 뜰까요?" 종류 문항
    private val floatingIds: Set<String> = setOf(
        "fact_e_phy_0105", "fact_e_phy_0106", "kid_e_phy_0022", "kid_e_che_0022"
    )

    // 증발: 젖은 빨래가 햇볕·바람에 따라 마르는 속도
    private val evaporationIds: Set<String> = setOf(
        "kid_e34_n0106", "kid_e_che_0004", "kid_e_che_0042", "kid_e_ear_0032", "kid_l_ear_0052",
        "fact_e_che_0042", "kid_k_che_0013", "kid_k_ear_0033", "kid_p_ear_0046", "kid_p_che_0022"
    )

    private val evaporationWindIds: Set<String> = setOf("kid_e_ear_0058")
    private val vinylIds: Set<String> = setOf("kid_e_ear_0073")

    // 달의 모양: 달이 지구 둘레를 돌며 햇빛을 받는 부분이 달라 보인다.
    private val moonIds: Set<String> = setOf("kid_l_ear_0075", "fact_e_ear_0039", "kid_e56_n0120")

    // 거울: 좌우가 바뀌어 보이는 모습 / 빛의 반사
    private val mirrorById: Map<String, MirrorMode> = mapOf(
        "kid_e_phy_0048" to MirrorMode.WRITING, "kid_e_phy_0049" to MirrorMode.WRITING, "kid_e56_n0191" to MirrorMode.WRITING,
        "kid_e34_n0110" to MirrorMode.LIGHT, "kid_e_phy_0003" to MirrorMode.LIGHT,
        "kid_k_phy_0010" to MirrorMode.LIGHT, "kid_p_phy_0016" to MirrorMode.LIGHT
    )

    // 렌즈: 햇빛 모으기(초점) / 확대해서 보기
    private val lensById: Map<String, LensMode> = mapOf(
        "kid_e_phy_0027" to LensMode.FOCUS, "kid_e_phy_0068" to LensMode.FOCUS, "kid_l_phy_0002" to LensMode.FOCUS,
        "kid_l_phy_0022" to LensMode.MAGNIFY, "kid_e56_n0005" to LensMode.MAGNIFY, "kid_l_phy_0043" to LensMode.MAGNIFY
    )

    // 얼음 녹이기: 어디에 두었는지에 따라 녹는 빠르기
    private val iceById: Map<String, IcePair> = mapOf(
        "kid_e_che_0029" to IcePair.SUN_SHADE, "kid_p_che_0018" to IcePair.SUN_SHADE, "kid_e_ear_0089" to IcePair.SUN_SHADE,
        "kid_e_phy_0081" to IcePair.METAL_PAPER,
        "kid_k_che_0043" to IcePair.SALT,
        "kid_e_che_0062" to IcePair.HAND_PLATE, "kid_k_che_0001" to IcePair.HAND_PLATE,
        "kid_p_che_0017" to IcePair.HAND_PLATE, "kid_e_che_0002" to IcePair.HAND_PLATE,
        "kid_e34_n0092" to IcePair.HAND_PLATE, "kid_p12_n0039" to IcePair.HAND_PLATE
    )

    // 계절: 해의 높이와 낮의 길이
    private val seasonIds: Set<String> = setOf(
        "kid_e56_n0130", "kid_l_ear_0088", "kid_l_ear_0113", "kid_e56_n0134", "kid_l_ear_0112",
        "kid_e_ear_0018", "kid_e56_n0128", "fact_l_ear_0001", "fact_l_ear_0002", "kid_p_ear_0021", "kid_p_ear_0022"
    )

    // 응결: 차가운 컵 겉면에 물방울이 맺히는 문항
    private val condensationIds: Set<String> = setOf(
        "kid_e_che_0003", "fact_e_che_0043", "kid_e_ear_0059", "kid_l_ear_0007", "kid_e56_n0192"
    )

    // 물의 순환: 증발 → 구름 → 비 → 강
    private val waterCycleIds: Set<String> = setOf(
        "kid_e_ear_0015", "kid_e_ear_0055", "kid_e_ear_0016", "kid_e_ear_0054", "kid_l_ear_0026",
        "kid_e_ear_0031", "kid_p_ear_0051"
    )

    // 지구의 자전(낮과 밤)·공전(1년)
    private val rotationById: Map<String, RotationMode> = mapOf(
        "kid_l_ear_0015" to RotationMode.ROTATE, "kid_l_ear_0035" to RotationMode.ROTATE,
        "kid_l_ear_0074" to RotationMode.ROTATE, "kid_l_ear_0094" to RotationMode.ROTATE,
        "kid_l_ear_0002" to RotationMode.ROTATE, "kid_e56_n0115" to RotationMode.ROTATE,
        "kid_e56_n0117" to RotationMode.ROTATE, "kid_e56_n0118" to RotationMode.ROTATE,
        "kid_e56_n0121" to RotationMode.ROTATE, "kid_e56_n0124" to RotationMode.ROTATE,
        "kid_e56_n0125" to RotationMode.ROTATE, "kid_e56_n0183" to RotationMode.ROTATE,
        "fact_e_ear_0038" to RotationMode.ROTATE, "kid_e_ear_0037" to RotationMode.ROTATE,
        "kid_p_ear_0005" to RotationMode.ROTATE, "kid_p_ear_0007" to RotationMode.ROTATE,
        "kid_e56_n0116" to RotationMode.REVOLVE, "kid_e56_n0123" to RotationMode.REVOLVE,
        "kid_e56_n0126" to RotationMode.REVOLVE
    )

    // 속력: 거리·시간·속력 문제 (숫자는 문제 글에서 읽는다)
    private val speedIds: Set<String> = setOf("kid_l_phy_0041", "kid_e56_n0054", "kid_e56_n0055", "kid_e56_n0065", "kid_e56_n0071")
    private val speedPrefixes: List<String> = listOf("gen_phy_speed_", "gen_phy_time_from_speed_", "gen_phy_distance_from_speed_")
    private val speedRaceIds: Set<String> = setOf("kid_l_phy_0042", "kid_e56_n0053", "kid_e56_n0062", "kid_e56_n0070")

    // 용해: 물에 녹는 것·녹지 않는 것, 온도·알갱이 크기
    private val dissolveIds: Set<String> = setOf(
        "kid_e_che_0010", "kid_e_che_0035", "kid_e_che_0036", "kid_e_che_0049", "kid_e_che_0050",
        "kid_e_che_0063", "kid_e_che_0064", "kid_e_che_0065", "kid_l_che_0001", "kid_l_che_0004",
        "kid_l_che_0007", "kid_l_che_0063", "kid_e56_n0087", "kid_e56_n0089", "kid_e56_n0090"
    )
    private val dissolveFactIds: Set<String> =
        (1..12).map { "fact_e_che_%04d".format(it) }.toSet() + (1..11).map { "fact_p_che_%04d".format(it) }.toSet()
    private val solutionMassIds: Set<String> = setOf("kid_l_che_0005", "kid_l_che_0065")

    // 산성·염기성 (지시약)
    private val indicatorById: Map<String, IndicatorKind> = mapOf(
        "kid_l_che_0002" to IndicatorKind.CABBAGE, "kid_l_che_0003" to IndicatorKind.CABBAGE,
        "kid_l_che_0011" to IndicatorKind.CABBAGE, "kid_l_che_0026" to IndicatorKind.CABBAGE,
        "kid_l_che_0009" to IndicatorKind.CABBAGE, "kid_l_che_0010" to IndicatorKind.CABBAGE,
        "kid_e56_n0018" to IndicatorKind.CABBAGE, "kid_e56_n0107" to IndicatorKind.CABBAGE,
        "kid_e56_n0108" to IndicatorKind.CABBAGE,
        "kid_l_che_0027" to IndicatorKind.LITMUS, "kid_l_che_0087" to IndicatorKind.LITMUS,
        "kid_l_che_0085" to IndicatorKind.PHENOL, "kid_l_che_0086" to IndicatorKind.PHENOL
    )

    // 경사면
    private val rampById: Map<String, RampMode> = mapOf(
        "kid_e_phy_0076" to RampMode.ROLL, "kid_l_phy_0016" to RampMode.ROLL, "kid_e56_n0185" to RampMode.ROLL,
        "kid_k_n0059" to RampMode.ROLL, "kid_p_phy_0020" to RampMode.ROLL,
        "kid_l_phy_0052" to RampMode.LIFT, "fact_e_phy_0133" to RampMode.LIFT
    )

    // 에너지 전환: 문제에 기구 이름이 없으면 값(기구)을 미리 골라 준다. null이면 고르는 문제.
    private val energyDefaults: Map<String, String?> = mapOf(
        "kid_l_phy_0007" to "선풍기", "kid_l_phy_0008" to "태양 전지",
        "kid_e56_n0030" to "선풍기", "kid_e56_n0031" to "전구", "kid_e56_n0032" to "태양 전지",
        "kid_e56_n0042" to "미끄럼틀", "kid_e56_n0047" to "전기 주전자", "kid_e56_n0048" to "스피커",
        "kid_e56_n0188" to "발전기", "kid_e56_n0189" to "손을 빠르게 비비",
        "fact_e_phy_0111" to null, "fact_e_phy_0112" to null, "fact_e_phy_0113" to null, "fact_e_phy_0114" to null,
        "fact_e_phy_0115" to null, "fact_e_phy_0116" to null, "fact_e_phy_0117" to null, "fact_e_phy_0118" to null,
        "fact_e_phy_0119" to null, "fact_e_phy_0120" to null, "fact_e_phy_0121" to null, "fact_e_phy_0122" to null,
        "fact_l_phy_0001" to null, "fact_l_phy_0002" to null, "fact_l_phy_0003" to null, "fact_l_phy_0004" to null
    )

    // 혼합물 분리: 문제 번호 → 섞여 있는 물질
    private val separationById: Map<String, String> = mapOf(
        "kid_e_che_0008" to "철가루와 모래", "kid_e56_n0092" to "철가루와 모래", "kid_l_che_0076" to "철가루와 모래", "kid_l_che_0082" to "철가루와 모래",
        "kid_e56_n0091" to "모래와 물",
        "kid_e56_n0098" to "소금과 모래",
        "kid_e_che_0009" to "콩과 좁쌀", "kid_e_che_0067" to "콩과 좁쌀", "kid_e56_n0093" to "콩과 좁쌀", "kid_e56_n0095" to "콩과 좁쌀",
        "kid_e_che_0007" to "소금과 모래", "kid_l_che_0031" to "소금과 모래", "kid_l_che_0044" to "소금과 모래",
        "kid_l_che_0073" to "철가루, 모래, 소금",
        "kid_e_che_0023" to "소금물", "kid_e_che_0024" to "소금물", "kid_l_che_0078" to "소금물", "kid_l_che_0083" to "소금물", "kid_e56_n0027" to "소금물",
        "kid_e_che_0032" to "물과 기름", "kid_e_che_0068" to "물과 기름", "kid_l_che_0032" to "물과 기름",
        "kid_e_che_0034" to "쌀과 돌", "kid_l_che_0077" to "쌀과 돌",
        "kid_e56_n0097" to "나뭇조각과 모래",
        "kid_l_che_0075" to "흙탕물", "kid_l_che_0079" to "흙탕물", "kid_l_che_0080" to "소금물", "kid_l_che_0084" to "흙탕물",
        "kid_l_che_0043" to "모래, 톱밥, 쇠못",
        "kid_e_che_0033" to "철가루와 모래", "kid_e56_n0096" to "철가루와 모래", "kid_l_che_0081" to "철가루와 모래"
    )
    private val thermometerIds = setOf("kid_e_inq_0019", "fact_e_inq_0006", "fact_e_inq_0024", "fact_k_inq_0007", "fact_k_inq_0097")
    private val poleIds = setOf("kid_e_phy_0009", "kid_e34_n0126", "kid_e34_n0127", "kid_p_phy_0003")
    private val compassIds = setOf("kid_l_phy_0028", "kid_e34_n0129")
    private val germCondIds = setOf("kid_e34_n0025", "kid_e34_n0027", "kid_e_bio_0002", "kid_k_n0036")
    private val cloudIds = setOf("kid_l_ear_0029", "kid_e56_n0166", "kid_l_ear_0071", "kid_p_ear_0052", "kid_e_ear_0034", "kid_e56_n0026")
    private val volcanoIds = setOf("kid_e_ear_0007", "kid_e_ear_0041", "kid_l_ear_0023", "kid_l_ear_0044", "kid_e56_n0081", "kid_l_ear_0065")
    private val volcanoModelIds = setOf("kid_l_ear_0064", "kid_l_ear_0082")
    private val quakeIds = setOf("kid_e_ear_0068", "kid_e_ear_0008", "kid_p_inq_0017", "kid_k_ear_0040", "kid_l_ear_0067")
    private val rockById: Map<String, String?> = mapOf(
        "kid_e_ear_0010" to "현무암", "fact_l_ear_0005" to "화강암", "fact_l_ear_0006" to "현무암", "fact_l_ear_0014" to "화강암", "kid_l_ear_0043" to "화강암",
        "kid_l_ear_0022" to "사암", "kid_l_ear_0104" to "역암", "kid_l_ear_0105" to "사암", "kid_l_ear_0106" to "이암",
        "fact_l_ear_0007" to "사암", "fact_l_ear_0008" to "역암", "fact_l_ear_0009" to "석회암", "fact_l_ear_0010" to "셰일", "fact_l_ear_0015" to "사암",
        "kid_e56_n0080" to "사암"
    )
    private val dewIds = setOf("fact_l_che_0003", "kid_l_ear_0048", "kid_e56_n0102", "kid_p_ear_0014")
    private val strataIds = setOf("kid_e_ear_0022", "kid_l_ear_0061", "kid_l_ear_0103", "kid_e56_n0075", "kid_e56_n0076", "kid_e56_n0082", "kid_e56_n0085", "kid_e56_n0086")
    private val strataPressIds = setOf("kid_l_ear_0060")
    // 흙 언덕 실험(경사에 따라 흙이 깎이는 정도). 가장 많이 깎이는 곳을 묻는 문항과 쓸려 가는 쪽을 묻는 문항.
    private val erosionWhereIds = setOf("kid_e_ear_0001")
    private val erosionSlopeIds = setOf("kid_e_ear_0020")
    private val fossilIds = setOf("kid_e_ear_0005", "kid_l_ear_0062", "kid_l_ear_0107", "kid_l_ear_0108", "kid_l_ear_0111", "kid_e56_n0077", "kid_e56_n0078", "kid_e56_n0079", "kid_e56_n0083", "kid_e56_n0084", "kid_e56_n0182", "kid_p_ear_0066", "kid_p_ear_0080")
    private val electromagnetIds = setOf("kid_l_phy_0006", "kid_l_phy_0070", "kid_l_phy_0071")
    private val foodChainIds = setOf("kid_l_bio_0004", "kid_l_bio_0005", "kid_l_bio_0017", "kid_l_bio_0043", "kid_l_bio_0055", "kid_e34_n0157", "kid_e34_n0158")
    private val combustionIds = setOf("kid_l_che_0016", "kid_l_che_0059", "kid_e56_n0138", "kid_e56_n0140", "kid_e56_n0142", "kid_e_che_0075", "kid_e_che_0076")
    private val photoIds = setOf("kid_l_bio_0007", "kid_l_bio_0008")
    private val prismIds = setOf("kid_e_phy_0026", "kid_l_phy_0031", "fact_e_phy_0123", "kid_e34_n0100", "kid_k_ear_0004")
    private val echoIds = setOf("kid_l_phy_0062", "kid_k_n0080")
    private val breathIds = setOf("kid_l_bio_0062", "kid_l_bio_0076", "kid_e_bio_0028")
    private val pulseIds = setOf("kid_e_bio_0019", "kid_e_bio_0075", "kid_l_bio_0024", "kid_k_bio_0015", "kid_p_bio_0053")
    private val stateIds = setOf("kid_e_che_0001", "kid_e_che_0005", "kid_e_che_0006", "kid_e_che_0030", "kid_e_che_0031")
    private val airModeById = mapOf(
        "kid_e_phy_0066" to "syringe", "kid_e_phy_0083" to "syringe",
        "kid_e_phy_0082" to "bottle", "kid_e_che_0053" to "bottle", "kid_e_bio_0101" to "yeast",
        "kid_e_che_0025" to "soda", "kid_l_che_0068" to "soda",
    )
    private val filingsIds = setOf("kid_l_phy_0027", "kid_e34_n0135")
    private val celeryIds = setOf("kid_e34_n0028", "kid_e34_n0018", "kid_e34_n0019", "kid_e_bio_0006")
    private val freezeIds = setOf("kid_e_che_0048", "kid_e34_n0194")
    private val meltMassIds = setOf("kid_e_che_0044")
    private val saturationIds = setOf("kid_l_che_0001", "kid_l_che_0004", "kid_l_che_0007")
    private val seesawIds = setOf("kid_l_phy_0053", "fact_e_phy_0128", "kid_e34_n0004", "kid_e56_n0020", "kid_p_phy_0023")
    private val frictionIds = setOf("kid_e_phy_0014", "kid_l_phy_0017", "kid_k_phy_0050", "kid_k_n0058", "kid_e56_n0186")
    private val fallById: Map<String, Boolean> = mapOf("kid_e_phy_0059" to false, "kid_e_phy_0077" to true)
    private val tiltById: Map<String, Boolean> = mapOf("kid_l_ear_0014" to true, "kid_l_ear_0055" to true, "kid_l_ear_0091" to false)
    private val waterAbsorbById: Map<String, Pair<String, String>> = mapOf(
        "kid_e34_n0062" to ("알루미늄 호일" to "종이"),
        "kid_e34_n0066" to ("종이" to "알루미늄 호일"),
        "kid_e_che_0055" to ("비닐" to "천"),
    )

    fun specFor(q: Question): SimSpec? = specFor(q.id, q.question)

    fun specFor(id: String, questionText: String): SimSpec? {
        circuitById[id]?.let { return SimSpec.Circuit(it) }
        if (conductorById.containsKey(id)) return SimSpec.Conductor(conductorById[id])
        candleById[id]?.let { return SimSpec.Candle(it) }
        sunById[id]?.let { return SimSpec.SunPaper(it) }
        heatById[id]?.let { return SimSpec.Heat(it) }
        if (id in convectionIds) return SimSpec.Convection
        if (id in evaporationIds) return SimSpec.Evaporation
        if (id in evaporationWindIds) return SimSpec.EvaporationWind
        if (id in vinylIds) return SimSpec.Vinyl
        if (id in moonIds) return SimSpec.Moon
        iceById[id]?.let { return SimSpec.Ice(it) }
        if (id in seasonIds) return SimSpec.Season
        if (id in condensationIds) return SimSpec.Condensation
        if (id in waterCycleIds) return SimSpec.WaterCycle
        rotationById[id]?.let { return SimSpec.Rotation(it) }
        if (id.startsWith("gen_inq_temp_change_")) {
            parseTempChange(questionText)?.let { return SimSpec.Thermometer(it.first, it.second) }
        }
        if (id in thermometerIds) return SimSpec.Thermometer(20, 30)
        if (id in poleIds) return SimSpec.MagnetPole(false)
        if (id in compassIds) return SimSpec.MagnetPole(true)
        if (id in germCondIds) return SimSpec.GermCond
        if (rockById.containsKey(id)) return SimSpec.Rocks(rockById[id])
        if (id in filingsIds) return SimSpec.Filings
        if (id in celeryIds) return SimSpec.Celery
        if (id in freezeIds) return SimSpec.Freeze
        if (id in meltMassIds) return SimSpec.MeltMass
        if (id in pulseIds) return SimSpec.Pulse
        if (id in stateIds) return SimSpec.State
        airModeById[id]?.let { return SimSpec.Air(it) }
        waterAbsorbById[id]?.let { return SimSpec.WaterAbsorb(it.first, it.second) }
        fallById[id]?.let { return SimSpec.Fall(it) }
        tiltById[id]?.let { return SimSpec.Tilt(it) }
        if (id in prismIds) return SimSpec.Prism
        if (id in echoIds) return SimSpec.Echo
        if (id in breathIds) return SimSpec.Breath
        if (id in electromagnetIds) return SimSpec.Electromagnet
        if (id in foodChainIds) return SimSpec.FoodChain
        if (id in combustionIds) return SimSpec.Combustion
        if (id in photoIds) return SimSpec.Photosynthesis
        if (id in dewIds) return SimSpec.Dew
        if (id in strataPressIds) return SimSpec.StrataPress
        if (id in erosionWhereIds) return SimSpec.Erosion(true)
        if (id in erosionSlopeIds) return SimSpec.Erosion(false)
        if (id in strataIds) return SimSpec.Strata(false)
        if (id in fossilIds) return SimSpec.Strata(true)
        if (id in cloudIds) return SimSpec.Cloud
        if (id in volcanoIds) return SimSpec.Volcano
        if (id in volcanoModelIds) return SimSpec.VolcanoModel
        if (id in quakeIds) return SimSpec.Quake
        if (id in saturationIds) return SimSpec.Saturation
        if (id in seesawIds) return SimSpec.Seesaw
        if (id in frictionIds) return SimSpec.Friction
        separationById[id]?.let { return SimSpec.Separation(it) }
        if (id in speedRaceIds) return SimSpec.SpeedRace
        if (id in speedIds || speedPrefixes.any { id.startsWith(it) }) {
            parseSpeedCase(questionText)?.let { return SimSpec.Speed(it.first, it.second) }
        }
        if (id in solutionMassIds || id.startsWith("gen_che_sugar_solution_mass_")) {
            val (w, g) = parseSolutionMass(questionText) ?: (100 to 20)
            return SimSpec.SolutionMass(w, g)
        }
        if (id in dissolveIds || id in dissolveFactIds) {
            return SimSpec.Dissolve(findDissolveKey(questionText))
        }
        indicatorById[id]?.let { return SimSpec.Indicator(it, findLiquidKey(questionText)) }
        rampById[id]?.let { return SimSpec.Ramp(it) }
        if (id.startsWith("gen_bio_germination_rate_")) {
            parseGermination(questionText)?.let { return SimSpec.Germination(it.first, it.second) }
        }
        if (energyDefaults.containsKey(id)) return SimSpec.Energy(findEnergyKey(questionText) ?: energyDefaults[id])
        lensById[id]?.let { return SimSpec.Lens(it) }
        mirrorById[id]?.let { return SimSpec.Mirror(it) }
        soundById[id]?.let { return SimSpec.Sound(it) }
        shadowById[id]?.let { return SimSpec.Shadow(it) }
        if (id in springIds || id.startsWith("gen_phy_spring_stretch_")) return SimSpec.SpringStretch(parseCmPerWeight(questionText))
        if (id in magnetIds) return SimSpec.Magnet(null)
        if (id in floatingIds) return SimSpec.Floating(null)
        // "○○을 자석에 가까이 가져가면", "○○을 물에 넣으면" 문항은 물건이 미리 골라진 실험으로 연결한다.
        if (id.startsWith("fact_e_phy_")) {
            if (questionText.contains("자석에 가까이")) return SimSpec.Magnet(findItemKey(questionText))
            if (questionText.contains("물에 넣으면")) {
                return SimSpec.Floating(findItemKey(questionText)?.takeIf { it in FLOAT_RESULT })
            }
        }
        // "전지와 전구가 연결된 회로의 중간에 ○○을 끼우면" 문항 25개는 한 실험으로 모두 다룬다.
        if (id.startsWith("fact_e_phy_") && questionText.contains("회로의 중간에")) {
            return SimSpec.Conductor(findItemKey(questionText))
        }
        return null
    }

    fun findItemKey(text: String): String? =
        CONDUCTOR_ITEMS.firstOrNull { text.contains(it.key) }?.key
}
