package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import com.gwahakbot.app.ui.EmojiText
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 문제 글에서 "처음 ○ ℃ → 나중 ○ ℃" 두 온도를 읽는다. 두 개가 없으면 null. */
fun parseTempChange(text: String): Pair<Int, Int>? {
    val m = Regex("(\\d+)\\s*℃").findAll(text).map { it.groupValues[1].toInt() }.toList()
    return if (m.size >= 2) m[0] to m[1] else null
}

fun tempRiseText(from: Int, to: Int): String =
    if (to >= from) "오른 온도 = 나중 온도 − 처음 온도 = $to − $from = ${to - from} ℃"
    else "내려간 온도 = 처음 온도 − 나중 온도 = $from − $to = ${from - to} ℃"

// 온도계: 처음 온도에서 시작해 햇볕에 두면 빨간 액이 올라가며 나중 온도를 가리킨다.
@Composable
fun ThermometerSim(from: Int, to: Int) {
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < 1f) {
                withFrameNanos { now ->
                    if (last > 0) t = (t + (now - last) / 1_000_000_000f / 4f).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    val cur = if (runs == 0) from.toFloat() else from + (to - from) * t
    Text("처음 물의 온도는 $from ℃예요. 햇볕에 두면 어떻게 될까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    SceneImage("sim_n32", if (runs == 0) 1 else sceneFrame(t))
    Canvas(Modifier.fillMaxWidth().height(200.dp)) {
        val tubeX = size.width * 0.35f
        val top = 10.dp.toPx()
        val bottom = size.height - 30.dp.toPx()
        val maxC = 50f
        val tubeW = 18.dp.toPx()
        drawRoundRect(Color(0xFFECEFF1), Offset(tubeX - tubeW / 2f, top), Size(tubeW, bottom - top), CornerRadius(9.dp.toPx()))
        drawRoundRect(Color(0xFF546E7A), Offset(tubeX - tubeW / 2f, top), Size(tubeW, bottom - top), CornerRadius(9.dp.toPx()), style = Stroke(2.dp.toPx()))
        for (c in 0..50 step 10) {
            val y = bottom - (bottom - top - 10.dp.toPx()) * c / maxC
            drawLine(Color(0xFF546E7A), Offset(tubeX + tubeW / 2f, y), Offset(tubeX + tubeW / 2f + 10.dp.toPx(), y), 2.dp.toPx())
            val tl = measurer.measure(com.gwahakbot.app.ui.L.t("$c"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 11.sp))
            drawText(tl, topLeft = Offset(tubeX + tubeW / 2f + 14.dp.toPx(), y - tl.size.height / 2f))
        }
        val level = bottom - (bottom - top - 10.dp.toPx()) * cur / maxC
        drawRoundRect(Color(0xFFE53935), Offset(tubeX - 4.dp.toPx(), level), Size(8.dp.toPx(), bottom - level), CornerRadius(4.dp.toPx()))
        drawCircle(Color(0xFFE53935), 14.dp.toPx(), Offset(tubeX, bottom + 6.dp.toPx()))
        // 해
        val sx = size.width * 0.78f
        drawCircle(Color(0xFFFFC107), 26.dp.toPx(), Offset(sx, top + 40.dp.toPx()))
        for (k in 0 until 8) {
            val a = k * Math.PI / 4
            drawLine(Color(0xFFFFB300), Offset(sx + (32 * Math.cos(a)).toFloat().dp.toPx(), top + 40.dp.toPx() + (32 * Math.sin(a)).toFloat().dp.toPx()),
                Offset(sx + (42 * Math.cos(a)).toFloat().dp.toPx(), top + 40.dp.toPx() + (42 * Math.sin(a)).toFloat().dp.toPx()), 3.dp.toPx())
        }
        val rd = measurer.measure(com.gwahakbot.app.ui.L.t("${cur.toInt()} ℃"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 22.sp, fontWeight = FontWeight.Bold))
        drawText(rd, topLeft = Offset(sx - rd.size.width / 2f, top + 100.dp.toPx()))
    }
    Spacer(Modifier.height(4.dp))
    Text(
        when {
            runs == 0 -> "버튼을 누르면 햇볕에 두어요."
            t < 1f -> "온도계의 빨간 액이 올라가요…"
            else -> "${tempRiseText(from, to)}. 온도계 눈금은 액체 끝이 닿은 곳을 눈높이에서 읽어요."
        },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { EmojiText(if (runs == 0) "☀️ 햇볕에 두기" else "다시 해보기") }
}
