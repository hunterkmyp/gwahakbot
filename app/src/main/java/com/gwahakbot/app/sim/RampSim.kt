package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import com.gwahakbot.app.ui.Text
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class RampMode { ROLL, LIFT }

/** 같은 높이에서 구슬이 비탈 끝까지 내려오는 데 걸리는 시간(초). 길수록(완만할수록) 오래 걸린다. */
fun rampRollSeconds(steep: Boolean): Float = if (steep) 2.0f else 3.4f

/** 무거운 물체를 끌어올리는 데 드는 힘(눈금). 같은 높이라면 경사가 완만할수록 힘이 적게 든다. */
fun rampPullForce(steep: Boolean): Int = if (steep) 6 else 3

// 경사면: 같은 높이의 가파른 비탈과 완만한 비탈을 나란히 놓고 구슬 굴리기 / 물체 끌어올리기를 비교한다.
@Composable
fun RampSim(mode: RampMode) {
    var t by remember(mode) { mutableFloatStateOf(0f) }
    var runs by remember(mode) { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    val total = 4f
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < total) {
                withFrameNanos { now ->
                    if (last > 0) t += (now - last) / 1_000_000_000f
                    last = now
                }
            }
        }
    }
    Text(
        if (mode == RampMode.ROLL) "높이가 같은 가파른 비탈과 완만한 비탈에서 구슬을 동시에 굴려요."
        else "높이가 같은 두 비탈에서 무거운 상자를 끌어올려요. 용수철저울의 눈금을 봐요.",
        style = MaterialTheme.typography.bodyLarge
    )
    Spacer(Modifier.height(8.dp))
    SceneImage(if (mode == RampMode.LIFT) "sim_n28" else "sim_n27", if (runs == 0) 1 else sceneFrame(t / total))
    Canvas(Modifier.fillMaxWidth().height(210.dp)) {
        val colW = size.width / 2f
        val ground = size.height - 36.dp.toPx()
        val rampH = 110.dp.toPx()
        listOf(true, false).forEachIndexed { i, steep ->
            val left = colW * i + 14.dp.toPx()
            val w = if (steep) colW * 0.45f else colW * 0.85f
            // 비탈: 왼쪽 위에서 오른쪽 아래로 내려오는 삼각형
            val p = Path().apply {
                moveTo(left, ground - rampH)
                lineTo(left, ground)
                lineTo(left + w, ground)
                close()
            }
            drawPath(p, Color(0xFFBCAAA4))
            val r = 9.dp.toPx()
            // 비탈 위의 위치(0=위, 1=아래)
            val f: Float
            if (mode == RampMode.ROLL) {
                val x = (t / rampRollSeconds(steep)).coerceIn(0f, 1f)
                f = x * x
            } else {
                // 끌어올리기: 아래(1)에서 위(0)로 같은 시간 동안
                f = 1f - (t / total).coerceIn(0f, 1f)
            }
            val px = left + w * f
            val py = ground - rampH + rampH * f
            if (mode == RampMode.ROLL) {
                drawCircle(Color(0xFF1E88E5), r, Offset(px + 2.dp.toPx(), py - r))
            } else {
                drawRect(Color(0xFF6D4C41), Offset(px - r, py - r * 2f), Size(r * 2f, r * 2f))
            }
            val lbl = measurer.measure(com.gwahakbot.app.ui.L.t(if (steep) "가파른 비탈" else "완만한 비탈"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 12.sp, fontWeight = FontWeight.Bold))
            drawText(lbl, topLeft = Offset(left + w / 2f - lbl.size.width / 2f, ground + 6.dp.toPx()))
            if (mode == RampMode.LIFT) {
                val force = measurer.measure(com.gwahakbot.app.ui.L.t("힘 ${rampPullForce(steep)}"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 16.sp, fontWeight = FontWeight.Bold))
                drawText(force, topLeft = Offset(left + w - force.size.width.toFloat(), ground - rampH - 4.dp.toPx() - force.size.height.toFloat()))
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    val started = runs > 0
    val steepDone = started && t >= rampRollSeconds(true)
    val allDone = started && t >= total
    Text(
        when {
            !started -> "시작을 누르면 움직여요."
            mode == RampMode.ROLL && t >= rampRollSeconds(false) ->
                "가파른 비탈의 구슬이 먼저 도착했어요 (${rampRollSeconds(true)}초 vs ${rampRollSeconds(false)}초). 비탈이 가파를수록 빨리 내려와요."
            mode == RampMode.ROLL && steepDone -> "가파른 비탈의 구슬이 먼저 도착했어요!"
            mode == RampMode.LIFT && allDone ->
                "완만한 비탈은 힘이 ${rampPullForce(false)}, 가파른 비탈은 힘이 ${rampPullForce(true)}. 완만할수록 힘이 적게 들지만 더 길게 올라가야 해요."
            else -> "움직이는 중…"
        },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { Text(if (runs == 0) "시작" else "다시 해보기") }
}
