package com.gwahakbot.app.sim

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.width
import com.gwahakbot.app.R
import com.gwahakbot.app.ui.IconChip
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import com.gwahakbot.app.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.data.ProgressRepository
import com.gwahakbot.app.data.db.GwahakDatabase
import com.gwahakbot.app.room.RoomScreen
import com.gwahakbot.app.room.RoomStore
import com.gwahakbot.app.room.Visit
import com.gwahakbot.app.room.VisitCard

/** 실험실 과목 분류. 전체 보기 또는 과목 하나만 골라 본다. */
// 과목별 그림 아이콘 (res/drawable-nodpi/ic_subject_*.png)
fun LabSubject.iconRes(): Int = when (this) {
    LabSubject.PHYSICS -> R.drawable.ic_subject_physics
    LabSubject.CHEMISTRY -> R.drawable.ic_subject_chemistry
    LabSubject.BIOLOGY -> R.drawable.ic_subject_biology
    LabSubject.EARTH -> R.drawable.ic_subject_earth
}

enum class LabSubject(val titleRes: Int) {
    PHYSICS(R.string.lab_physics), CHEMISTRY(R.string.lab_chemistry), BIOLOGY(R.string.lab_biology), EARTH(R.string.lab_earth)
}

private val LAB_GROUPS: List<Pair<LabSubject, List<Pair<String, SimSpec>>>> = listOf(
    LabSubject.PHYSICS to listOf(
        "💡 스위치와 전구" to SimSpec.Circuit(CircuitMode.SWITCH),
        "💡 전구 직렬연결" to SimSpec.Circuit(CircuitMode.SERIES),
        "💡 전구 병렬연결" to SimSpec.Circuit(CircuitMode.PARALLEL),
        "🔩 전기가 통하는 물체" to SimSpec.Conductor(null),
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
        "🪞 거울 속 모습 (좌우)" to SimSpec.Mirror(MirrorMode.WRITING),
        "🔦 거울과 빛의 반사" to SimSpec.Mirror(MirrorMode.LIGHT),
        "🔍 돋보기로 햇빛 모으기" to SimSpec.Lens(LensMode.FOCUS),
        "🔎 돋보기로 확대하기" to SimSpec.Lens(LensMode.MAGNIFY),
        "🧊 얼음 녹이기 (햇볕과 그늘)" to SimSpec.Ice(IcePair.SUN_SHADE),
        "🧊 얼음 녹이기 (금속 컵과 종이컵)" to SimSpec.Ice(IcePair.METAL_PAPER),
        "🧊 얼음 녹이기 (소금)" to SimSpec.Ice(IcePair.SALT),
        "🧊 얼음 녹이기 (손 위와 접시 위)" to SimSpec.Ice(IcePair.HAND_PLATE),
        "🚗 속력 (거리와 시간)" to SimSpec.Speed(60, 6),
        "🏁 속력 비교 (경주)" to SimSpec.SpeedRace,
        "⛰️ 비탈에서 구슬 굴리기" to SimSpec.Ramp(RampMode.ROLL),
        "📦 비탈로 물체 끌어올리기" to SimSpec.Ramp(RampMode.LIFT),
        "⚡ 에너지는 어떻게 바뀔까요?" to SimSpec.Energy(null),
        "⚖️ 시소 (지레)" to SimSpec.Seesaw,
        "🛷 마찰" to SimSpec.Friction,
        "🌡️ 온도계 읽기 (햇볕에 둔 물)" to SimSpec.Thermometer(18, 34),
        "🧲 자석의 극 (밀고 당기기)" to SimSpec.MagnetPole(false),
        "🧭 나침반" to SimSpec.MagnetPole(true),
        "⚡ 전자석" to SimSpec.Electromagnet,
        "🌈 빛의 분산 (프리즘·무지개)" to SimSpec.Prism,
        "📣 메아리" to SimSpec.Echo,
        "🧲 자석 철가루 무늬" to SimSpec.Filings,
        "🧊 물이 얼 때" to SimSpec.Freeze,
        "⚖️ 얼음이 녹을 때 무게" to SimSpec.MeltMass,
        "💧 물이 스며드는 재료" to SimSpec.WaterAbsorb("종이", "비닐"),
        "🧊 물의 상태 변화" to SimSpec.State,
        "📄 종이 떨어뜨리기 (펼침·구김)" to SimSpec.Fall(false),
        "🏀 공 튀어 오르기 (공기 양)" to SimSpec.Fall(true),
    ),
    LabSubject.CHEMISTRY to listOf(
        "🕯️ 촛불과 공기" to SimSpec.Candle(CandleMode.SINGLE),
        "🕯️ 작은 초와 큰 초" to SimSpec.Candle(CandleMode.SMALL_AND_BIG),
        "🧂 물에 녹는 물질 (용해)" to SimSpec.Dissolve(null),
        "⚖️ 설탕물의 질량" to SimSpec.SolutionMass(100, 20),
        "🥬 양배추 지시약 (산성·염기성)" to SimSpec.Indicator(IndicatorKind.CABBAGE, null),
        "📄 리트머스 종이" to SimSpec.Indicator(IndicatorKind.LITMUS, null),
        "🧪 페놀프탈레인 용액" to SimSpec.Indicator(IndicatorKind.PHENOL, null),
        "🧲 혼합물 분리 (철가루+모래)" to SimSpec.Separation("철가루와 모래"),
        "🧂 혼합물 분리 (소금+모래)" to SimSpec.Separation("소금과 모래"),
        "🫘 혼합물 분리 (체로 거르기)" to SimSpec.Separation("콩과 좁쌀"),
        "🛢️ 물과 기름 분리" to SimSpec.Separation("물과 기름"),
        "🥄 얼마나 녹을까요? (포화)" to SimSpec.Saturation,
        "🎈 공기와 기체 (주사기)" to SimSpec.Air("syringe"),
        "🎈 공기와 온도 (병+풍선)" to SimSpec.Air("bottle"),
        "🧪 기체가 생기는 반응" to SimSpec.Air("soda"),
        "🔥 불이 타는 조건" to SimSpec.Combustion,
        "🧪 화산 모형 (베이킹소다+식초)" to SimSpec.VolcanoModel,
        "🫗 모래와 물 거르기" to SimSpec.Separation("모래와 물"),
    ),
    LabSubject.BIOLOGY to listOf(
        "🌱 씨앗이 싹 트는 비율" to SimSpec.Germination(40, 30),
        "🌱 씨앗이 싹 트는 조건" to SimSpec.GermCond,
        "🫁 호흡 횟수 비교" to SimSpec.Breath,
        "❤️ 맥박 세기" to SimSpec.Pulse,
        "🥬 셀러리 물 이동" to SimSpec.Celery,
        "🔗 먹이 사슬" to SimSpec.FoodChain,
        "🌿 광합성" to SimSpec.Photosynthesis,
    ),
    LabSubject.EARTH to listOf(
        "👕 젖은 빨래 말리기 (증발)" to SimSpec.Evaporation,
        "🌙 달의 모양 변화" to SimSpec.Moon,
        "🌤 계절과 해의 높이" to SimSpec.Season,
        "💧 컵 겉면 물방울 (응결)" to SimSpec.Condensation,
        "🌧 물의 순환" to SimSpec.WaterCycle,
        "🌍 지구의 자전 (낮과 밤)" to SimSpec.Rotation(RotationMode.ROTATE),
        "🪐 지구의 공전 (1년)" to SimSpec.Rotation(RotationMode.REVOLVE),
        "🏔️ 흙 언덕에 물 흘리기" to SimSpec.Erosion(true),
        "☁️ 구름 만들기" to SimSpec.Cloud,
        "🪨 암석 살펴보기" to SimSpec.Rocks(null),
        "💧 이슬과 서리" to SimSpec.Dew,
        "🏔️ 지층 쌓기" to SimSpec.Strata(false),
        "🐚 화석 만들기" to SimSpec.Strata(true),
        "🌋 화산 폭발" to SimSpec.Volcano,
        "🏗️ 지진 흔들기" to SimSpec.Quake,
        "🌍 지구본 자전축 기울기 (계절)" to SimSpec.Tilt(true),
        "🌍 기울이지 않은 지구 (계절 없음)" to SimSpec.Tilt(false),
    ),
)

private val LAB_ITEMS: List<Pair<String, SimSpec>> = LAB_GROUPS.flatMap { it.second }

// ?ㅽ뿕 紐⑸줉 洹몃┝: LAB_ITEMS ?쒖꽌?濡?ic_exp_eNN 踰덊샇 (媛숈? 洹몃┝???щ윭 ?ㅽ뿕??媛숈씠 ?곌린???쒕떎)
private val LAB_ICON_NUMS = intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 6, 6, 6, 6, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 81, 42, 43, 44, 45, 46, 47, 49, 48, 50, 51, 52, 53, 54, 55, 56, 49, 57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80)

@Composable
private fun expIconRes(label: String): Int {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val idx = LAB_ITEMS.indexOfFirst { it.first == label }
    if (idx < 0 || idx >= LAB_ICON_NUMS.size) return 0
    return ctx.resources.getIdentifier("ic_exp_e%02d".format(LAB_ICON_NUMS[idx]), "drawable", ctx.packageName)
}

/** 과목별 버튼 색 (물리·화학·생물·지구과학) */
private fun LabSubject.color(): Color = when (this) {
    LabSubject.PHYSICS -> Color(0xFF1E63C6)
    LabSubject.CHEMISTRY -> Color(0xFFD9541E)
    LabSubject.BIOLOGY -> Color(0xFF2E8B57)
    LabSubject.EARTH -> Color(0xFF138A8A)
}

/** 실험실 탭: 처음에는 과목을 고르고, 과목을 고르면 그 과목의 실험이 나열된다. */
@Composable
fun LabScreen() {
    val context = LocalContext.current
    val repo = remember { ProgressRepository(GwahakDatabase.get(context)) }
    var open by remember { mutableStateOf<SimSpec?>(null) }
    var done by remember { mutableStateOf(LabProgress.done(context)) }
    var showRoom by remember { mutableStateOf(false) }
    var showPlay by remember { mutableStateOf(false) }
    var visit by remember { mutableStateOf<Visit?>(null) }
    // null이면 과목 고르기 화면, 과목을 고르면 그 과목의 실험 목록을 보여 준다.
    var subject by remember { mutableStateOf<LabSubject?>(null) }
    // 과목 실험 목록에서 뒤로가기를 누르면 실험실의 과목 고르기 화면으로 돌아간다(학습 탭으로 가지 않는다).
    BackHandler(enabled = subject != null && open == null) { subject = null }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.lab_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        visit?.let { v -> VisitCard(visit = v, repo = repo, onClose = { visit = null }) }

        val current = subject
        if (current == null) {
            // 1단계: 과목 고르기 (학습 탭의 마스코트 고르기처럼 큰 카드)
            Text(androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.lab_subtitle), style = MaterialTheme.typography.bodyLarge)
            LAB_GROUPS.forEach { (s, items) ->
                val doneCount = items.count { specKey(it.second) in done }
                Button(
                    onClick = { subject = s },
                    modifier = Modifier.fillMaxWidth().height(96.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = s.color(), contentColor = Color.White),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        IconChip(s.iconRes(), 68.dp)
                        Spacer(Modifier.width(16.dp))
                        Column(horizontalAlignment = Alignment.Start, modifier = Modifier.weight(1f)) {
                            // 제목 앞의 이모지는 그림 아이콘으로 바꿨으므로 글자만 쓴다.
                            Text(androidx.compose.ui.res.stringResource(s.titleRes), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text("실험 ${items.size}개 · 완료 $doneCount", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { showRoom = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B4FD0), contentColor = Color.White),
            ) { Text(androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.lab_decorate_my_lab), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            // 놀이터: 머리를 쓰는 짧은 게임(서식지 찾기·먹이사슬 잇기·짝 맞추기)
            Button(
                onClick = { showPlay = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4511E), contentColor = Color.White),
            ) { Text("🎮 " + com.gwahakbot.app.ui.L.t("놀이터"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        } else {
            // 2단계: 고른 과목의 실험 목록
            val items = LAB_GROUPS.firstOrNull { it.first == current }?.second.orEmpty()
            OutlinedButton(onClick = { subject = null }, modifier = Modifier.fillMaxWidth()) { Text("← 과목 다시 고르기") }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconChip(current.iconRes(), 44.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    "${androidx.compose.ui.res.stringResource(current.titleRes)}  ${items.count { specKey(it.second) in done }}/${items.size}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text("궁금한 실험을 골라서 먼저 예상하고, 직접 확인해 봐요!", style = MaterialTheme.typography.bodyMedium)
            items.forEach { (label, spec) ->
                ExperimentRow(label = label, tint = current.color(), done = specKey(spec) in done) { open = spec }
            }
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
    if (showPlay) com.gwahakbot.app.games.PlaygroundScreen(onClose = { showPlay = false })
}

// 실험 목록 한 줄: 왼쪽 동그라미 안 그림(이모지), 가운데 실험 이름, 오른쪽 완료 체크 또는 시작 표시.
@Composable
private fun ExperimentRow(label: String, tint: Color, done: Boolean, onClick: () -> Unit) {
    val emoji = label.substringBefore(' ', "")
    val name = if (emoji.isNotEmpty() && emoji.none { it.isLetterOrDigit() }) label.substringAfter(' ') else label
    val mark = if (emoji.isNotEmpty() && emoji.none { it.isLetterOrDigit() }) emoji else ""
    androidx.compose.material3.Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            if (done) 2.dp else 1.dp,
            if (done) Color(0xFF2FBF71) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.foundation.layout.Box(
                Modifier.size(44.dp).clip(androidx.compose.foundation.shape.CircleShape).background(tint.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) { val expRes = expIconRes(label); if (expRes != 0) IconChip(expRes, 36.dp) else com.gwahakbot.app.ui.EmojiText(mark.ifEmpty { "🔬" }, fontSize = 22.sp) }
            Spacer(Modifier.width(12.dp))
            Text(name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(
                    if (done) com.gwahakbot.app.R.drawable.ic_mark_correct else com.gwahakbot.app.R.drawable.ic_nav_play
                ),
                contentDescription = com.gwahakbot.app.ui.L.t(if (done) "완료" else "시작"),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

