package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.sin

/** 물의 순환 한 바퀴(16초)를 4단계로 나눈다: 0 증발, 1 구름(응결), 2 비(강수), 3 강으로 흘러감. */
const val WATER_CYCLE_SECONDS = 16f

fun waterCycleStage(t: Float): Int = ((t / (WATER_CYCLE_SECONDS / 4f)).toInt()).coerceIn(0, 3)

fun waterCycleStageName(stage: Int): String = when (stage) {
    0 -> "① 증발: 햇볕을 받은 바닷물이 수증기가 되어 올라가요."
    1 -> "② 구름: 수증기가 높은 하늘에서 식어 작은 물방울이 되어 모여요 (응결)."
    2 -> "③ 비: 구름 속 물방울이 커져 비가 되어 내려요 (강수)."
    else -> "④ 강: 빗물이 강을 따라 흘러 다시 바다로 가요. 그러면 또 증발해요!"
}

// 물의 순환: 바다 → 증발 → 구름 → 비 → 강 → 바다
@Composable
fun WaterCycleSim() {
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < WATER_CYCLE_SECONDS) {
                withFrameNanos { now ->
                    if (last > 0) t += (now - last) / 1_000_000_000f
                    last = now
                }
            }
        }
    }
    Text("바다의 물은 어디로 갈까요? 한 바퀴 돌아 보며 물이 어떻게 여행하는지 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    val running = runs > 0
    val stage = if (running) waterCycleStage(t) else -1
    SceneImage("sim_n74", when (stage) { -1 -> 1; 0 -> 2; 1 -> 3; 2 -> 4; else -> 6 })
    Spacer(Modifier.height(8.dp))
    Text(
        if (!running) "시작을 누르면 물이 한 바퀴 돌아요." else waterCycleStageName(stage),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { Text(if (runs == 0) "시작" else "다시 해보기") }
}
