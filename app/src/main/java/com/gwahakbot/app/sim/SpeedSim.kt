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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 문제 글에서 (거리 m, 시간 초)를 읽어 낸다. 속력이 주어지면 빠진 값을 계산한다.
 * 시속·km 문제나 읽을 수 없는 문제는 null.
 */
fun parseSpeedCase(text: String): Pair<Int, Int>? {
    if (text.contains("km") || text.contains("시속")) return null
    val speedMatch = Regex("""(?:속력|초속)\s*(\d+)\s*(?:m/s|m)""").find(text)
    val speed = speedMatch?.groupValues?.get(1)?.toIntOrNull()
    val rest = if (speedMatch != null) text.replace(speedMatch.value, " ") else text
    var meters = Regex("""(\d+)\s*m(?![/A-Za-z])""").find(rest)?.groupValues?.get(1)?.toIntOrNull()
    var seconds = Regex("""(\d+)\s*초""").find(rest)?.groupValues?.get(1)?.toIntOrNull()
    if (seconds == null) {
        Regex("""(\d+)\s*분""").find(rest)?.groupValues?.get(1)?.toIntOrNull()?.let { seconds = it * 60 }
    }
    if (speed != null && speed > 0) {
        val m = meters
        val s = seconds
        if (m != null && s == null && m % speed == 0) seconds = m / speed
        else if (s != null && m == null) meters = speed * s
    }
    val m = meters ?: return null
    val s = seconds ?: return null
    if (m <= 0 || s <= 0) return null
    return m to s
}

/** 속력(m/s)을 보기 좋은 글자로. 딱 떨어지면 정수, 아니면 소수 한 자리. */
fun speedText(meters: Int, seconds: Int): String {
    val v = meters.toDouble() / seconds
    return if (meters % seconds == 0) (meters / seconds).toString() else "%.1f".format(v)
}

private fun DrawScope.drawToyCar(x: Float, y: Float, w: Float, color: Color) {
    val h = w * 0.5f
    drawRoundRect(color, Offset(x, y - h), Size(w, h * 0.7f), CornerRadius(h * 0.2f))
    drawRoundRect(Color(0xFFB3E5FC), Offset(x + w * 0.25f, y - h * 1.0f - h * 0.05f), Size(w * 0.45f, h * 0.45f), CornerRadius(h * 0.1f))
    drawCircle(Color(0xFF37474F), h * 0.28f, Offset(x + w * 0.22f, y - h * 0.2f))
    drawCircle(Color(0xFF37474F), h * 0.28f, Offset(x + w * 0.78f, y - h * 0.2f))
}

// 속력: 장난감 자동차가 일정한 빠르기로 달리는 동안 거리와 시간을 읽고 속력 = 거리 ÷ 시간 을 확인한다.
@Composable
fun SpeedSim(meters: Int, seconds: Int) {
    var frac by remember(meters, seconds) { mutableFloatStateOf(0f) }
    var runs by remember(meters, seconds) { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    LaunchedEffect(runs) {
        if (runs > 0) {
            frac = 0f
            var last = -1L
            while (frac < 1f) {
                withFrameNanos { now ->
                    if (last > 0) frac = (frac + (now - last) / 1_000_000_000f / 5f).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    Text("자동차가 같은 빠르기로 $meters m를 달려요. 거리와 시간을 함께 읽어 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    SceneImage("sim_n25", if (runs == 0) 1 else sceneFrame(frac))
    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
        val pad = 20.dp.toPx()
        val y = size.height * 0.62f
        val trackW = size.width - pad * 2
        drawLine(Color(0xFF90A4AE), Offset(pad, y), Offset(pad + trackW, y), 6.dp.toPx())
        for (i in 0..4) {
            val tx = pad + trackW * i / 4f
            drawLine(Color(0xFF546E7A), Offset(tx, y), Offset(tx, y + 10.dp.toPx()), 2.dp.toPx())
            val label = measurer.measure(com.gwahakbot.app.ui.L.t("${meters * i / 4} m"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 11.sp))
            drawText(label, topLeft = Offset(tx - label.size.width / 2f, y + 12.dp.toPx()))
        }
        val carW = 44.dp.toPx()
        drawToyCar(pad + (trackW - carW) * frac, y - 2.dp.toPx(), carW, Color(0xFFE53935))
    }
    Spacer(Modifier.height(4.dp))
    val shownT = frac * seconds
    val shownD = frac * meters
    Text(
        if (runs == 0) "시작을 누르면 달려요." else "시간 %.1f초 · 거리 %.1f m".format(shownT, shownD),
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    if (frac >= 1f && runs > 0) {
        Spacer(Modifier.height(6.dp))
        Text(
            "속력 = 거리 ÷ 시간 = $meters m ÷ $seconds 초 = ${speedText(meters, seconds)} m/s\n" +
                "(1초에 ${speedText(meters, seconds)} m씩 가요. 거리 = 속력 × 시간, 시간 = 거리 ÷ 속력)",
            style = MaterialTheme.typography.bodyLarge
        )
    }
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { Text(if (runs == 0) "시작" else "다시 해보기") }
}

// 속력 비교: 같은 거리를 A는 5초, B는 10초에 가는 경주. 먼저 도착한 쪽(걸린 시간이 짧은 쪽)이 더 빠르다.
@Composable
fun SpeedRaceSim() {
    var frac by remember { mutableFloatStateOf(0f) }   // 0~1, 1 = B 도착(10초)
    var runs by remember { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    LaunchedEffect(runs) {
        if (runs > 0) {
            frac = 0f
            var last = -1L
            while (frac < 1f) {
                withFrameNanos { now ->
                    if (last > 0) frac = (frac + (now - last) / 1_000_000_000f / 6f).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    Text("같은 거리(100 m)를 A는 5초, B는 10초에 가요. 누가 더 빠를까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    val aFrac = (frac * 2f).coerceAtMost(1f)
    SceneImage("sim_n26", if (runs == 0) 1 else sceneFrame(frac))
    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        val pad = 20.dp.toPx()
        val trackW = size.width - pad * 2
        val carW = 40.dp.toPx()
        listOf("A" to aFrac, "B" to frac).forEachIndexed { i, (name, f) ->
            val y = size.height * (0.32f + 0.4f * i)
            drawLine(Color(0xFF90A4AE), Offset(pad, y), Offset(pad + trackW, y), 5.dp.toPx())
            drawLine(Color(0xFF2E7D32), Offset(pad + trackW, y - 22.dp.toPx()), Offset(pad + trackW, y + 4.dp.toPx()), 3.dp.toPx())
            drawToyCar(pad + (trackW - carW) * f, y - 2.dp.toPx(), carW, if (i == 0) Color(0xFFE53935) else Color(0xFF1E88E5))
            val label = measurer.measure(com.gwahakbot.app.ui.L.t(name), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 14.sp, fontWeight = FontWeight.Bold))
            drawText(label, topLeft = Offset(2.dp.toPx(), y - label.size.height / 2f))
        }
    }
    Spacer(Modifier.height(4.dp))
    Text(
        when {
            runs == 0 -> "시작을 누르면 두 자동차가 함께 출발해요."
            aFrac >= 1f && frac < 1f -> "A가 먼저 도착했어요! (5초)"
            frac >= 1f -> "A는 5초, B는 10초 → 같은 거리를 더 짧은 시간에 간 A의 속력이 더 빨라요. (A 20 m/s, B 10 m/s)"
            else -> "달리는 중…"
        },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { Text(if (runs == 0) "시작" else "다시 해보기") }
}
