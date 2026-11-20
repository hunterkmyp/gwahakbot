package com.gwahakbot.app.sim

import com.gwahakbot.app.ui.IconText

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.gwahakbot.app.ui.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gwahakbot.app.room.RoomStore
import com.gwahakbot.app.room.roomTopicOf

// 문제 화면에서 "실험해 보기"를 누르면 뜨는 전체 화면 창. 안에 실험 종류에 맞는 화면을 넣는다.
@Composable
fun ExperimentDialog(spec: SimSpec, onDismiss: () -> Unit) {
    val context = LocalContext.current
    // 실험 화면에 들어간 시각. 실험 화면을 잠깐이라도 해 보고 닫았을 때만 실험실에 ✓ 표시한다.
    var simStartedAt by remember(spec) { mutableStateOf(0L) }
    val close: () -> Unit = {
        // 처음 끝낸 실험이면 담당 마스코트가 방에 놀러 오도록 기억해 둔다(실험실 화면이 꺼내서 보여 준다).
        if (labShouldMarkDone(simStartedAt, System.currentTimeMillis()) && specKey(spec) !in LabProgress.done(context)) {
            LabProgress.markDone(context, specKey(spec))
            RoomStore.queueVisit(context, roomTopicOf(spec))
        }
        onDismiss()
    }
    val navBottom = com.gwahakbot.app.ui.rememberNavBottom()
    Dialog(
        onDismissRequest = close,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = navBottom + 19.dp)
            ) {
                IconText(
                    "🧪 " + titleOf(spec),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    val prediction = remember(spec) { predictionFor(spec) }
                    // 실험 창을 열 때마다 보기 순서를 새로 섞는다. 정답 판정은 원래 번호로 한다.
                    val order = remember(spec) { prediction.options.indices.shuffled() }
                    var picked by remember(spec) { mutableStateOf<Int?>(null) }
                    adultWarning(spec)?.let { warn ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE0B2)),
                        ) {
                            Text(
                                "선생님 당부: " + warn,
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF8C2F00),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    if (picked == null) {
                        Text(androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.exp_predict_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(prediction.question, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(12.dp))
                        order.forEach { i ->
                            com.gwahakbot.app.ui.ChoiceCard(
                                title = prediction.options[i],
                                modifier = Modifier.padding(vertical = 4.dp),
                                onClick = { picked = i; simStartedAt = System.currentTimeMillis() },
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        TextButton(onClick = { picked = -1; simStartedAt = System.currentTimeMillis() }) { Text(androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.exp_predict_skip)) }
                    } else {
                        val p = picked ?: -1
                        if (p >= 0) {
                            Text(
                                if (p == prediction.correctIndex) androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.exp_predict_result_correct, com.gwahakbot.app.ui.L.t(prediction.options[p]))
                                else androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.exp_predict_result_incorrect, com.gwahakbot.app.ui.L.t(prediction.options[p])),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        when (spec) {
                            is SimSpec.Circuit -> CircuitSim(spec.mode)
                            is SimSpec.Conductor -> ConductorSim(spec.preselect)
                            is SimSpec.Candle -> CandleSim(spec.mode)
                            is SimSpec.SunPaper -> SunPaperSim(spec.mode)
                            is SimSpec.Heat -> HeatSim(spec.mode)
                            SimSpec.Convection -> ConvectionSim()
                            is SimSpec.Magnet -> MagnetSim(spec.preselect)
                            is SimSpec.Floating -> FloatSim(spec.preselect)
                            is SimSpec.Sound -> SoundSim(spec.mode)
                            is SimSpec.SpringStretch -> SpringSim(spec.cmPerWeight)
                            is SimSpec.Shadow -> ShadowSim(spec.mode)
                            SimSpec.Evaporation -> EvaporationSim()
                            SimSpec.EvaporationWind -> EvaporationSim(windOnly = true)
                            SimSpec.Vinyl -> VinylSim()
                            SimSpec.Moon -> MoonSim()
                            is SimSpec.Mirror -> MirrorSim(spec.mode)
                            is SimSpec.Lens -> LensSim(spec.mode)
                            is SimSpec.Ice -> IceSim(spec.pair)
                            SimSpec.Season -> SeasonSim()
                            SimSpec.Condensation -> CondensationSim()
                            SimSpec.WaterCycle -> WaterCycleSim()
                            is SimSpec.Rotation -> RotationSim(spec.mode)
                            is SimSpec.Speed -> SpeedSim(spec.meters, spec.seconds)
                            SimSpec.SpeedRace -> SpeedRaceSim()
                            is SimSpec.Dissolve -> DissolveSim(spec.preselect)
                            is SimSpec.SolutionMass -> SolutionMassSim(spec.waterG, spec.sugarG)
                            is SimSpec.Indicator -> IndicatorSim(spec.kind, spec.liquid)
                            is SimSpec.Ramp -> RampSim(spec.mode)
                            is SimSpec.Germination -> GerminationSim(spec.planted, spec.sprouted)
                            is SimSpec.Energy -> EnergySim(spec.preselect)
                            is SimSpec.Separation -> SeparationSim(spec.mixKey)
                            SimSpec.Saturation -> SaturationSim()
                            SimSpec.Cloud -> CloudSim()
                            is SimSpec.Rocks -> RockSim(spec.preselect)
                            SimSpec.Dew -> DewSim()
                            SimSpec.Electromagnet -> ElectromagnetSim()
                            SimSpec.Prism -> PrismSim()
                            SimSpec.Pulse -> BreathSim(true)
                            SimSpec.Filings -> FilingsSim()
                            SimSpec.Celery -> CelerySim()
                            SimSpec.Freeze -> FreezeSim()
                            SimSpec.MeltMass -> MeltMassSim()
                            is SimSpec.WaterAbsorb -> WaterAbsorbSim(spec.left, spec.right)
                            is SimSpec.Fall -> FallSim(spec.bounce)
                            is SimSpec.Tilt -> TiltSim(spec.tilted)
                            SimSpec.State -> StateSim()
                            is SimSpec.Air -> AirSim(spec.mode)
                            SimSpec.Echo -> EchoSim()
                            SimSpec.Breath -> BreathSim()
                            SimSpec.FoodChain -> FoodChainSim()
                            SimSpec.Combustion -> CombustionSim()
                            SimSpec.Photosynthesis -> PhotosynthesisSim()
                            is SimSpec.Strata -> StrataSim(spec.fossil)
                            SimSpec.StrataPress -> StrataSim(false)
                            is SimSpec.Erosion -> ErosionSim(spec.askWhere)
                            SimSpec.Volcano -> VolcanoSim()
                            SimSpec.VolcanoModel -> VolcanoModelSim()
                            SimSpec.Quake -> QuakeSim()
                            is SimSpec.Thermometer -> ThermometerSim(spec.from, spec.to)
                            is SimSpec.MagnetPole -> MagnetPoleSim(spec.compass)
                            SimSpec.GermCond -> GerminationCondSim()
                            SimSpec.Seesaw -> SeesawSim()
                            SimSpec.Friction -> FrictionSim()
                        }
                        Spacer(Modifier.height(16.dp))
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Text("선생님 노트: ${prediction.noteTitle}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                Text(prediction.note, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = close,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF2FBF71), contentColor = Color.White),
                ) { Text("문제로 돌아가기", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

private fun titleOf(spec: SimSpec): String {
    val isEn = java.util.Locale.getDefault().language == "en"
    if (isEn) {
        return when (spec) {
            is SimSpec.Circuit -> when (spec.mode) {
                CircuitMode.SWITCH -> "Turn on the bulb"
                CircuitMode.SERIES -> "Connect two bulbs in series"
                CircuitMode.PARALLEL -> "Connect two bulbs in parallel"
            }
            is SimSpec.Conductor -> "Find conductive objects"
            is SimSpec.Candle -> "What happens if we cover it?"
            is SimSpec.SunPaper -> "Expose to sunlight"
            is SimSpec.Heat -> "How is heat transferred?"
            SimSpec.Convection -> "How does warm water move?"
            is SimSpec.Magnet -> "Find magnetic objects"
            is SimSpec.Floating -> "What happens when put in water?"
            is SimSpec.Sound -> "How is sound produced?"
            is SimSpec.SpringStretch -> "Hang weights on a spring"
            is SimSpec.Shadow -> "How does the shadow change?"
            SimSpec.Evaporation -> "Where does wet cloth dry faster?"
            SimSpec.EvaporationWind -> "Where does a wet towel dry faster?"
            SimSpec.Vinyl -> "How does vinyl change bottle temperature?"
            SimSpec.Moon -> "Why do moon phases change?"
            is SimSpec.Ice -> "Where does ice melt faster?"
            SimSpec.Season -> "How does the sun differ by season?"
            SimSpec.Condensation -> "Why do water drops form on cups?"
            SimSpec.WaterCycle -> "How does water circulate?"
            is SimSpec.Rotation -> if (spec.mode == RotationMode.ROTATE) "Why do day and night alternate?" else "How often does Earth orbit the Sun?"
            is SimSpec.Speed -> "How fast is the car?"
            SimSpec.SpeedRace -> "Who is faster?"
            is SimSpec.Dissolve -> "What happens when put in water?"
            is SimSpec.SolutionMass -> "What is the mass of sugar water?"
            is SimSpec.Indicator -> "Indicator color changes"
            is SimSpec.Ramp -> if (spec.mode == RampMode.ROLL) "Roll marble down ramp" else "Pull object up ramp"
            is SimSpec.Germination -> "Count germinated seeds"
            is SimSpec.Energy -> "How does energy transform?"
            is SimSpec.Separation -> "Separate the mixture"
            SimSpec.Saturation -> "How much will dissolve?"
            SimSpec.Cloud -> "Make a cloud"
            is SimSpec.Rocks -> "Examine rocks"
            SimSpec.Dew -> "Dew and frost at night"
            SimSpec.Electromagnet -> "Make an electromagnet"
            SimSpec.Prism -> "Light splits"
            SimSpec.Pulse -> "Count your pulse"
            SimSpec.Filings -> "Iron filings around magnet"
            SimSpec.Celery -> "Water travels up the stem"
            SimSpec.Freeze -> "What happens when water freezes?"
            SimSpec.MeltMass -> "Is mass the same after melting?"
            is SimSpec.WaterAbsorb -> "Will water absorb?"
            is SimSpec.Fall -> if (spec.bounce) "How high does the ball bounce?" else "Compare falling speeds"
            is SimSpec.Tilt -> if (spec.tilted) "Do seasons form if Earth tilts?" else "Untilted Earth"
            SimSpec.State -> "Three states of water"
            is SimSpec.Air -> "Observe air and gas"
            SimSpec.Echo -> "Where echoes happen"
            SimSpec.Breath -> "Count breathing rate"
            SimSpec.FoodChain -> "Examine the food chain"
            SimSpec.Combustion -> "Conditions for fire"
            SimSpec.Photosynthesis -> "How plants make food"
            is SimSpec.Strata -> if (spec.fossil) "Fossil formation process" else "Build rock strata"
            SimSpec.Volcano -> "Will volcano erupt as magma rises?"
            SimSpec.StrataPress -> "Press and harden sediment"
            is SimSpec.Erosion -> "Pour water on soil hill"
            SimSpec.VolcanoModel -> "Erupt a volcano model"
            SimSpec.Quake -> "What happens when ground shakes?"
            is SimSpec.Thermometer -> "Read thermometer temperature"
            is SimSpec.MagnetPole -> if (spec.compass) "Direction compass points" else "Attraction and repulsion of poles"
            SimSpec.GermCond -> "Conditions for seed germination"
            SimSpec.Seesaw -> "Balance the seesaw"
            SimSpec.Friction -> "Friction on different surfaces"
            is SimSpec.Lens -> if (spec.mode == LensMode.FOCUS) "Focus sunlight" else "Magnify with lens"
            is SimSpec.Mirror -> if (spec.mode == MirrorMode.WRITING) "View reflection in mirror" else "Shine light on mirror"
        }
    }
    return when (spec) {
    is SimSpec.Circuit -> when (spec.mode) {
        CircuitMode.SWITCH -> "전구를 켜 봐요"
        CircuitMode.SERIES -> "전구 두 개를 한 줄로 이어 봐요"
        CircuitMode.PARALLEL -> "전구 두 개를 나란히 이어 봐요"
    }
    is SimSpec.Conductor -> "전기가 통하는 물건을 찾아봐요"
    is SimSpec.Candle -> "덮개를 덮으면 어떻게 될까요?"
    is SimSpec.SunPaper -> "햇볕을 쬐어 봐요"
    is SimSpec.Heat -> "열은 어떻게 전해질까요?"
    SimSpec.Convection -> "데운 물은 어떻게 움직일까요?"
    is SimSpec.Magnet -> "자석에 붙는 물건을 찾아봐요"
    is SimSpec.Floating -> "물에 넣으면 어떻게 될까요?"
    is SimSpec.Sound -> "소리는 어떻게 날까요?"
    is SimSpec.SpringStretch -> "용수철에 추를 달아 봐요"
    is SimSpec.Shadow -> "그림자는 어떻게 변할까요?"
    SimSpec.Evaporation -> "젖은 천은 어디서 빨리 마를까요?"
    SimSpec.EvaporationWind -> "젖은 수건은 어디서 빨리 마를까요?"
    SimSpec.Vinyl -> "비닐은 병 속 온도를 어떻게 바꿀까요?"
    SimSpec.Moon -> "달의 모양은 왜 바뀔까요?"
    is SimSpec.Ice -> "얼음은 어디서 빨리 녹을까요?"
    SimSpec.Season -> "계절마다 해는 어떻게 다를까요?"
    SimSpec.Condensation -> "컵 겉면에 물방울이 왜 생길까요?"
    SimSpec.WaterCycle -> "물은 어떻게 돌고 돌까요?"
    is SimSpec.Rotation -> if (spec.mode == RotationMode.ROTATE) "낮과 밤은 왜 번갈아 올까요?" else "지구는 해 둘레를 얼마 만에 돌까요?"
    is SimSpec.Speed -> "자동차는 얼마나 빠를까요?"
    SimSpec.SpeedRace -> "누가 더 빠를까요?"
    is SimSpec.Dissolve -> "물에 넣으면 어떻게 될까요?"
    is SimSpec.SolutionMass -> "설탕물의 질량은 얼마일까요?"
    is SimSpec.Indicator -> "지시약의 색이 변해요"
    is SimSpec.Ramp -> if (spec.mode == RampMode.ROLL) "비탈에서 구슬을 굴려 봐요" else "비탈로 물체를 끌어올려 봐요"
    is SimSpec.Germination -> "싹이 튼 씨앗을 세어 봐요"
    is SimSpec.Energy -> "에너지는 어떻게 바뀔까요?"
    is SimSpec.Separation -> "섞인 것을 갈라 봐요"
    SimSpec.Saturation -> "얼마나 녹을까요?"
    SimSpec.Cloud -> "구름을 만들어 봐요"
    is SimSpec.Rocks -> "돌을 살펴봐요"
    SimSpec.Dew -> "이슬과 서리가 생기는 밤"
    SimSpec.Electromagnet -> "전자석을 만들어 봐요"
    SimSpec.Prism -> "빛이 나뉘어요"
    SimSpec.Pulse -> "맥박을 세어 봐요"
    SimSpec.Filings -> "자석 둘레의 철가루"
    SimSpec.Celery -> "물은 줄기를 타고 올라가요"
    SimSpec.Freeze -> "물이 얼면 어떻게 될까요?"
    SimSpec.MeltMass -> "녹아도 무게는 같을까요?"
    is SimSpec.WaterAbsorb -> "물이 스며들까요?"
    is SimSpec.Fall -> if (spec.bounce) "공은 얼마나 튈까요?" else "떨어지는 속도 비교"
    is SimSpec.Tilt -> if (spec.tilted) "지구가 기울면 계절이 생길까요?" else "기울이지 않은 지구"
    SimSpec.State -> "물의 세 가지 모습"
    is SimSpec.Air -> "공기와 기체 살펴보기"
    SimSpec.Echo -> "메아리가 생기는 곳"
    SimSpec.Breath -> "숨 쉬는 횟수를 세어 봐요"
    SimSpec.FoodChain -> "먹이 사슬을 살펴봐요"
    SimSpec.Combustion -> "불이 타려면?"
    SimSpec.Photosynthesis -> "식물은 어떻게 양분을 만들까요?"
    is SimSpec.Strata -> if (spec.fossil) "화석이 만들어지는 과정" else "지층을 쌓아 봐요"
    SimSpec.Volcano -> "마그마가 차오르면 화산이 터질까요?"
    SimSpec.StrataPress -> "퇴적물을 눌러 굳혀 봐요"
    is SimSpec.Erosion -> "흙 언덕에 물을 흘려 봐요"
    SimSpec.VolcanoModel -> "화산 모형을 터뜨려 봐요"
    SimSpec.Quake -> "땅이 흔들리면 어떻게 될까요?"
    is SimSpec.Thermometer -> "온도계로 온도를 읽어 봐요"
    is SimSpec.MagnetPole -> if (spec.compass) "나침반이 가리키는 쪽" else "자석의 같은 극과 다른 극"
    SimSpec.GermCond -> "씨앗이 싹 트는 조건"
    SimSpec.Seesaw -> "시소를 수평으로 만들어 봐요"
    SimSpec.Friction -> "바닥에 따라 달라지는 마찰"
    is SimSpec.Lens -> if (spec.mode == LensMode.FOCUS) "햇빛을 모아 봐요" else "돋보기로 확대해 봐요"
    is SimSpec.Mirror -> if (spec.mode == MirrorMode.WRITING) "거울 속 모습을 봐요" else "거울에 빛을 비춰 봐요"
    }
}
