package com.gwahakbot.app.sim

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.data.ProgressRepository
import com.gwahakbot.app.data.db.GwahakDatabase
import com.gwahakbot.app.room.RoomScreen
import com.gwahakbot.app.room.RoomStore
import com.gwahakbot.app.room.Visit
import com.gwahakbot.app.room.VisitCard

private val LAB_ITEMS: List<Pair<String, SimSpec>> = listOf(
    "💡 스위치와 전구" to SimSpec.Circuit(CircuitMode.SWITCH),
    "💡 전구 직렬연결" to SimSpec.Circuit(CircuitMode.SERIES),
    "💡 전구 병렬연결" to SimSpec.Circuit(CircuitMode.PARALLEL),
    "🔩 전기가 통하는 물체" to SimSpec.Conductor(null),
    "🕯️ 촛불과 공기" to SimSpec.Candle(CandleMode.SINGLE),
    "🕯️ 작은 초와 큰 초" to SimSpec.Candle(CandleMode.SMALL_AND_BIG),
    "☀️ 햇빛 아래 종이 온도" to SimSpec.SunPaper(SunMode.TEMPERATURE),
    "🧊 햇빛 아래 얼음" to SimSpec.SunPaper(SunMode.ICE),
    "🧈 열이 전해지는 막대" to SimSpec.Heat(HeatMode.RODS),
    "🥄 쇠 숟가락과 플라스틱 숟가락" to SimSpec.Heat(HeatMode.SPOONS),
    "🌊 데운 물의 움직임" to SimSpec.Convection,
    "🧲 자석에 붙는 물건" to SimSpec.Magnet(null),
    "💧 물에 뜨는 물건" to SimSpec.Floating(null),
    "🥁 북과 쌀알 (소리의 크기)" to SimSpec.Sound(SoundMode.DRUM),
    "🎸 줄 튕기기 (소리의 높낮이)" to SimSpec.Sound(SoundMode.STRING),
    "🪀 용수철에 추 달기" to SimSpec.SpringStretch(null),
    "🔦 손전등과 그림자 (거리)" to SimSpec.Shadow(ShadowMode.WALL),
    "🌅 해의 높이와 그림자" to SimSpec.Shadow(ShadowMode.ANGLE),
    "👕 젖은 빨래 말리기 (증발)" to SimSpec.Evaporation,
    "🌙 달의 모양 변화" to SimSpec.Moon,
    "🪞 거울 속 모습 (좌우)" to SimSpec.Mirror(MirrorMode.WRITING),
    "🔦 거울과 빛의 반사" to SimSpec.Mirror(MirrorMode.LIGHT),
    "🔍 돋보기로 햇빛 모으기" to SimSpec.Lens(LensMode.FOCUS),
    "🔎 돋보기로 확대하기" to SimSpec.Lens(LensMode.MAGNIFY),
    "🧊 얼음 녹이기 (햇볕과 그늘)" to SimSpec.Ice(IcePair.SUN_SHADE),
    "🧊 얼음 녹이기 (금속 컵과 종이컵)" to SimSpec.Ice(IcePair.METAL_PAPER),
    "🧊 얼음 녹이기 (소금)" to SimSpec.Ice(IcePair.SALT),
    "🧊 얼음 녹이기 (손 위와 접시 위)" to SimSpec.Ice(IcePair.HAND_PLATE),
    "🌤 계절과 해의 높이" to SimSpec.Season,
    "💧 컵 겉면 물방울 (응결)" to SimSpec.Condensation,
    "🌧 물의 순환" to SimSpec.WaterCycle,
    "🌍 지구의 자전 (낮과 밤)" to SimSpec.Rotation(RotationMode.ROTATE),
    "🪐 지구의 공전 (1년)" to SimSpec.Rotation(RotationMode.REVOLVE),
    "🚗 속력 (거리와 시간)" to SimSpec.Speed(60, 6),
    "🏁 속력 비교 (경주)" to SimSpec.SpeedRace,
    "🧂 물에 녹는 물질 (용해)" to SimSpec.Dissolve(null),
    "⚖️ 설탕물의 질량" to SimSpec.SolutionMass(100, 20),
    "🥬 양배추 지시약 (산성·염기성)" to SimSpec.Indicator(IndicatorKind.CABBAGE, null),
    "📄 리트머스 종이" to SimSpec.Indicator(IndicatorKind.LITMUS, null),
    "🧪 페놀프탈레인 용액" to SimSpec.Indicator(IndicatorKind.PHENOL, null),
    "⛰️ 비탈에서 구슬 굴리기" to SimSpec.Ramp(RampMode.ROLL),
    "📦 비탈로 물체 끌어올리기" to SimSpec.Ramp(RampMode.LIFT),
    "🏔️ 흙 언덕에 물 흘리기" to SimSpec.Erosion(true),
    "🌱 씨앗이 싹 트는 비율" to SimSpec.Germination(40, 30),
    "⚡ 에너지는 어떻게 바뀔까요?" to SimSpec.Energy(null),
    "🧲 혼합물 분리 (철가루+모래)" to SimSpec.Separation("철가루와 모래"),
    "🧂 혼합물 분리 (소금+모래)" to SimSpec.Separation("소금과 모래"),
    "🫘 혼합물 분리 (체로 거르기)" to SimSpec.Separation("콩과 좁쌀"),
    "🛢️ 물과 기름 분리" to SimSpec.Separation("물과 기름"),
    "🥄 얼마나 녹을까요? (포화)" to SimSpec.Saturation,
    "⚖️ 시소 (지레)" to SimSpec.Seesaw,
    "🛷 마찰" to SimSpec.Friction,
    "🌡️ 온도계 읽기 (햇볕에 둔 물)" to SimSpec.Thermometer(18, 34),
    "🧲 자석의 극 (밀고 당기기)" to SimSpec.MagnetPole(false),
    "🧭 나침반" to SimSpec.MagnetPole(true),
    "🌱 씨앗이 싹 트는 조건" to SimSpec.GermCond,
    "☁️ 구름 만들기" to SimSpec.Cloud,
    "🪨 암석 살펴보기" to SimSpec.Rocks(null),
    "💧 이슬과 서리" to SimSpec.Dew,
    "🏔️ 지층 쌓기" to SimSpec.Strata(false),
    "🐚 화석 만들기" to SimSpec.Strata(true),
    "⚡ 전자석" to SimSpec.Electromagnet,
    "🌈 빛의 분산 (프리즘·무지개)" to SimSpec.Prism,
    "📣 메아리" to SimSpec.Echo,
    "🫁 호흡 횟수 비교" to SimSpec.Breath,
    "❤️ 맥박 세기" to SimSpec.Pulse,
    "🧲 자석 철가루 무늬" to SimSpec.Filings,
    "🥬 셀러리 물 이동" to SimSpec.Celery,
    "🧊 물이 얼 때" to SimSpec.Freeze,
    "⚖️ 얼음이 녹을 때 무게" to SimSpec.MeltMass,
    "💧 물이 스며드는 재료" to SimSpec.WaterAbsorb("종이", "비닐"),
    "🧊 물의 상태 변화" to SimSpec.State,
    "🎈 공기와 기체 (주사기)" to SimSpec.Air("syringe"),
    "🎈 공기와 온도 (병+풍선)" to SimSpec.Air("bottle"),
    "🧪 기체가 생기는 반응" to SimSpec.Air("soda"),
    "🔗 먹이 사슬" to SimSpec.FoodChain,
    "🔥 불이 타는 조건" to SimSpec.Combustion,
    "🌿 광합성" to SimSpec.Photosynthesis,
    "🌋 화산 폭발" to SimSpec.Volcano,
    "🧪 화산 모형 (베이킹소다+식초)" to SimSpec.VolcanoModel,
    "🏗️ 지진 흔들기" to SimSpec.Quake,
    "📄 종이 떨어뜨리기 (펼침·구김)" to SimSpec.Fall(false),
    "🏀 공 튀어 오르기 (공기 양)" to SimSpec.Fall(true),
    "🌍 지구본 자전축 기울기 (계절)" to SimSpec.Tilt(true),
    "🌍 기울이지 않은 지구 (계절 없음)" to SimSpec.Tilt(false),
    "🫗 모래와 물 거르기" to SimSpec.Separation("모래와 물"),
)

/** 실험실 탭: 문제와 상관없이 모든 미니 실험을 직접 해볼 수 있다. */
@Composable
fun LabScreen() {
    val context = LocalContext.current
    val repo = remember { ProgressRepository(GwahakDatabase.get(context)) }
    var open by remember { mutableStateOf<SimSpec?>(null) }
    var done by remember { mutableStateOf(LabProgress.done(context)) }
    var showRoom by remember { mutableStateOf(false) }
    var visit by remember { mutableStateOf<Visit?>(null) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("🧪 실험실", style = MaterialTheme.typography.headlineSmall)
        visit?.let { v -> VisitCard(visit = v, repo = repo, onClose = { visit = null }) }
        OutlinedButton(onClick = { showRoom = true }, modifier = Modifier.fillMaxWidth()) { Text("🏠 내 실험실 꾸미기") }
        Text("궁금한 실험을 골라서 먼저 예상하고, 직접 확인해 봐요! (${LAB_ITEMS.count { specKey(it.second) in done }}/${LAB_ITEMS.size})", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(4.dp))
        LAB_ITEMS.forEach { (label, spec) ->
            OutlinedButton(onClick = { open = spec }, modifier = Modifier.fillMaxWidth()) { Text(if (specKey(spec) in done) "✓ $label" else label) }
        }
    }
    open?.let {
        ExperimentDialog(spec = it, onDismiss = {
            open = null
            done = LabProgress.done(context)
            // 처음 끝낸 실험이 있었다면 담당 마스코트가 방문한다.
            RoomStore.takeVisit(context)?.let { v -> visit = v }
        })
    }
    if (showRoom) RoomScreen(onClose = { showRoom = false })
}
