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
    Canvas(Modifier.fillMaxWidth().height(230.dp)) {
        val w = size.width
        val h = size.height
        drawRect(Color(0xFFE3F2FD))
        // 해
        drawCircle(Color(0xFFFFC107), 18.dp.toPx(), Offset(34.dp.toPx(), 34.dp.toPx()))
        // 땅과 산
        val land = Path().apply {
            moveTo(w * 0.5f, h); lineTo(w * 0.5f, h * 0.72f); lineTo(w * 0.72f, h * 0.5f)
            lineTo(w * 0.85f, h * 0.62f); lineTo(w, h * 0.46f); lineTo(w, h); close()
        }
        drawPath(land, Color(0xFF8D6E63))
        // 바다
        drawRect(Color(0xFF4FC3F7), Offset(0f, h * 0.78f), androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.22f))
        // 강 (산에서 바다로)
        val river = Path().apply {
            moveTo(w * 0.72f, h * 0.55f); lineTo(w * 0.66f, h * 0.7f); lineTo(w * 0.58f, h * 0.76f); lineTo(w * 0.5f, h * 0.84f)
        }
        drawPath(river, Color(0xFF29B6F6), style = Stroke(5.dp.toPx()))
        val tt = if (running) t else 0f
        // 증발: 바다에서 올라가는 수증기
        if (stage >= 0) {
            val vis = if (stage == 0) 1f else if (stage == 1) 0.6f else 0.2f
            for (i in 0 until 7) {
                val p = ((tt * 0.35f + i / 7f) % 1f)
                val x = w * (0.06f + i * 0.065f) + sin(p * 9f + i) * 6.dp.toPx()
                val y = h * 0.78f - p * h * 0.5f
                drawCircle(Color(0xFFB0BEC5).copy(alpha = vis * (1f - p * 0.5f)), 4.dp.toPx(), Offset(x, y))
            }
        }
        // 구름
        val cloudA = when (stage) { -1, 0 -> 0.15f; 1 -> 0.7f; else -> 1f }
        val cloudColor = if (stage >= 2) Color(0xFF90A4AE) else Color(0xFFFFFFFF)
        val cx = w * 0.3f
        val cy = h * 0.2f
        listOf(Offset(-30f, 6f) to 20f, Offset(0f, -6f) to 26f, Offset(32f, 6f) to 20f, Offset(8f, 12f) to 22f).forEach { (o, r) ->
            drawCircle(cloudColor.copy(alpha = cloudA), r.dp.toPx(), Offset(cx + o.x.dp.toPx(), cy + o.y.dp.toPx()))
        }
        // 비
        if (stage == 2) {
            for (i in 0 until 8) {
                val p = ((tt * 1.4f + i / 8f) % 1f)
                val x = cx - 30.dp.toPx() + i * 9.dp.toPx()
                val y = cy + 28.dp.toPx() + p * (h * 0.78f - cy - 28.dp.toPx()) * 0.95f
                drawLine(Color(0xFF0288D1), Offset(x, y), Offset(x - 2.dp.toPx(), y + 8.dp.toPx()), 2.dp.toPx())
            }
        }
        // 강물 흐름
        if (stage == 3) {
            for (i in 0 until 5) {
                val p = ((tt * 0.8f + i / 5f) % 1f)
                val x = w * (0.72f - 0.22f * p)
                val y = h * (0.55f + 0.29f * p)
                drawCircle(Color.White, 3.dp.toPx(), Offset(x, y))
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(
        if (!running) "시작을 누르면 물이 한 바퀴 돌아요." else waterCycleStageName(stage),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { Text(if (runs == 0) "시작" else "다시 해보기") }
}
