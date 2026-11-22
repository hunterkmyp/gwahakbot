package com.gwahakbot.app.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gwahakbot.app.ui.L
import kotlin.math.abs

// 합치기(2048 방식): 화면을 밀면 모든 카드가 그쪽으로 움직이고, 같은 카드 두 장이 만나면 다음 단계가 된다.
// 초급: 물의 여행(바다까지) / 중급: 식물의 한살이(열매까지) / 고급: 우주(은하단까지)
// 새 단계를 처음 만들 때마다 짧은 과학 설명이 나온다.

internal data class Stage(val emoji: String, val name: String, val fact: String, val icon: String? = null)

private enum class MergeLevel(val label: String, val desc: String, val title: String, val goal: Int, val stages: List<Stage>) {
    EASY(
        "초급", "물방울을 합쳐 바다까지 가 봐요", "물의 여행", 7,
        listOf(
            Stage("💧", "물방울", "작은 물방울에서 시작해요.", "clay_water_1"),
            Stage("♨️", "수증기", "물이 데워지면 눈에 안 보이는 수증기가 돼요.", "clay_water_2"),
            Stage("☁️", "구름", "수증기가 하늘 높이 올라가 식으면 구름이 돼요.", "clay_water_3"),
            Stage("🌧️", "비", "구름 속 물방울이 무거워지면 비가 되어 내려요.", "clay_water_4"),
            Stage("🏞️", "시냇물", "빗물이 모여 시냇물이 돼요.", "clay_water_5"),
            Stage("🌊", "강", "시냇물이 모여 큰 강이 돼요.", "clay_water_6"),
            Stage("🐳", "바다", "강물은 바다로 흘러가요. 그리고 다시 수증기가 되어 하늘로 가요!", "clay_water_7"),
        ),
    ),
    NORMAL(
        "중급", "씨앗을 합쳐 열매까지 키워요", "식물의 한살이", 7,
        listOf(
            Stage("🌰", "씨앗", "씨앗 속에는 어린 식물이 잠자고 있어요.", "clay_plant_1"),
            Stage("🌱", "싹", "물과 알맞은 온도가 있으면 싹이 터요.", "clay_plant_2"),
            Stage("🌿", "떡잎", "처음 나오는 잎을 떡잎이라고 해요.", "clay_plant_3"),
            Stage("🪴", "본잎", "떡잎 다음에 본잎이 나와 햇빛으로 양분을 만들어요.", "clay_plant_4"),
            Stage("🌷", "꽃봉오리", "줄기가 자라면 꽃봉오리가 맺혀요.", "clay_plant_5"),
            Stage("🌸", "꽃", "꽃가루받이가 되면 열매가 생겨요.", "clay_plant_6"),
            Stage("🍎", "열매", "열매 속에는 다시 씨앗이 들어 있어요. 한살이가 이어져요!", "clay_plant_7"),
            Stage("🌳", "나무", "열매를 맺는 나무로 자랐어요.", "clay_plant_8"),
        ),
    ),
    HARD(
        "고급", "우주 먼지를 합쳐 은하단까지 만들어요", "우주", 9,
        listOf(
            Stage("✨", "우주 먼지", "우주에는 아주 작은 먼지와 가스가 떠다녀요.", "clay_space_1"),
            Stage("🪨", "돌멩이", "먼지가 뭉치면 돌멩이가 돼요.", "clay_space_2"),
            Stage("☄️", "소행성", "돌덩이가 더 커지면 소행성이 돼요.", "clay_space_3"),
            Stage("🌙", "위성", "행성 둘레를 도는 천체를 위성이라고 해요. 달도 위성이에요.", "clay_space_4"),
            Stage("🪐", "행성", "별 둘레를 도는 큰 천체가 행성이에요.", "clay_space_5"),
            Stage("⭐", "별", "스스로 빛을 내는 천체가 별이에요. 태양도 별이에요.", "clay_space_6"),
            Stage("💫", "성단", "별이 무리 지어 모인 것을 성단이라고 해요.", "clay_space_7"),
            Stage("🌌", "은하", "수천억 개의 별이 모인 것이 은하예요. 우리는 우리은하에 살아요.", "clay_space_8"),
            Stage("🔭", "은하단", "은하가 수백, 수천 개 모이면 은하단이 돼요!", "clay_space_9"),
        ),
    ),
}

private val STAGE_COLORS = listOf(
    Color(0xFFE3F2FD), Color(0xFFBBDEFB), Color(0xFF90CAF9), Color(0xFFFFF59D), Color(0xFFFFCC80),
    Color(0xFFFFAB91), Color(0xFFCE93D8), Color(0xFFA5D6A7), Color(0xFF80CBC4), Color(0xFFFFD54F),
)

@Composable
fun MergeGame(onExit: () -> Unit, pay: (onPaid: () -> Unit) -> Unit) {
    var level by remember { mutableStateOf<MergeLevel?>(null) }
    var seed by remember { mutableIntStateOf(0) }
    val lv = level
    if (lv == null) {
        LevelPickerScreen(
            L.t("합치기"), L.t("화면을 밀어서 같은 카드를 합쳐 다음 단계를 만들어요"),
            MergeLevel.entries.mapIndexed { i, l -> LevelOption(l.label, l.desc, LEVEL_COLORS[i]) },
            onPick = { i -> pay { level = MergeLevel.entries[i]; seed++ } }, onExit = onExit,
        )
        return
    }
    val engine = remember(seed) { MergeEngine().also { it.spawn(); it.spawn() } }
    var tick by remember(seed) { mutableIntStateOf(0) }
    var fact by remember(seed) { mutableStateOf(lv.stages.first().let { it.emoji + " " + L.t(it.name) + ": " + L.t(it.fact) }) }
    var seen by remember(seed) { mutableIntStateOf(1) }
    var won by remember(seed) { mutableStateOf(false) }
    var stuck by remember(seed) { mutableStateOf(false) }

    fun play(d: MergeEngine.Dir) {
        if (won || stuck) return
        if (engine.move(d)) {
            engine.spawn()
            val top = engine.best.coerceAtMost(lv.stages.size)
            if (top > seen) {
                seen = top
                val s = lv.stages[top - 1]
                fact = s.emoji + " " + L.t(s.name) + ": " + L.t(s.fact)
            }
            if (engine.best >= lv.goal) won = true
            else if (!engine.canMove()) stuck = true
            tick++
        }
    }

    Column(Modifier.fillMaxSize()) {
        if (tick < 0) return@Column
        GameHeader(L.t(lv.title) + " · " + L.t(lv.label), L.t("점수") + " ${engine.score}", onExit)
        if (won || stuck) {
            val goal = lv.stages[lv.goal - 1]
            ResultPanel(
                if (won) L.t("목표 완성!") + " " + goal.emoji + " " + L.t(goal.name) else L.t("더 움직일 수 없어요"),
                L.t("가장 높은 단계") + ": " + lv.stages[(engine.best - 1).coerceIn(0, lv.stages.size - 1)].let { it.emoji + " " + L.t(it.name) },
                onAgain = { pay { seed++ } }, onExit = onExit,
            )
            return@Column
        }
        // 목표 안내
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(L.t("목표") + ": " + lv.stages[lv.goal - 1].emoji + " " + L.t(lv.stages[lv.goal - 1].name), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        // 단계 사다리
        Text(
            lv.stages.take(lv.goal).joinToString(" → ") { it.emoji },
            fontSize = 20.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(6.dp),
        )
        Box(
            Modifier.fillMaxWidth().padding(12.dp).aspectRatio(1f).clip(RoundedCornerShape(16.dp)).background(com.gwahakbot.app.ui.clayColors().board).border(2.dp, com.gwahakbot.app.ui.clayColors().boardEdge, RoundedCornerShape(16.dp)).padding(8.dp)
                .pointerInput(seed) {
                    var dx = 0f; var dy = 0f
                    detectDragGestures(
                        onDragStart = { dx = 0f; dy = 0f },
                        onDragEnd = {
                            if (maxOf(abs(dx), abs(dy)) < 30f) return@detectDragGestures
                            if (abs(dx) > abs(dy)) play(if (dx > 0) MergeEngine.Dir.RIGHT else MergeEngine.Dir.LEFT)
                            else play(if (dy > 0) MergeEngine.Dir.DOWN else MergeEngine.Dir.UP)
                        },
                    ) { _, d -> dx += d.x; dy += d.y }
                },
        ) {
            if (tick < 0) return@Box
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (r in 0 until engine.size) {
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (c in 0 until engine.size) {
                            val v = engine[r, c]
                            Box(
                                Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(12.dp))
                                    .background(if (v == 0) com.gwahakbot.app.ui.clayColors().boardCell else STAGE_COLORS[(v - 1) % STAGE_COLORS.size]),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (v > 0) {
                                    val s = lv.stages[(v - 1).coerceAtMost(lv.stages.size - 1)]
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        com.gwahakbot.app.ui.ClayGlyph(s.icon, s.emoji, 44.dp)
                                        Text(L.t(s.name), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3B2F2A), maxLines = 1, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Text(
            fact, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        )
        Text(L.t("화면을 위아래·옆으로 밀어요"), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}
