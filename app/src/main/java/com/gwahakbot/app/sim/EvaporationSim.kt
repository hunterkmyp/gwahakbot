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
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 젖은 천이 마르는 속도(1초에 마르는 비율). 햇볕과 바람이 있을수록 빠르다. */
fun evapRate(sun: Boolean, wind: Boolean): Float =
    0.08f + (if (sun) 0.12f else 0f) + (if (wind) 0.08f else 0f) + (if (sun && wind) 0.08f else 0f)

/** t초 뒤에 천에 남은 물기(1=흠뻑 젖음, 0=다 마름). */
fun wetness(t: Float, rate: Float): Float = (1f - rate * t).coerceIn(0f, 1f)

private val EVAP_WIND_CASES = listOf(
    Triple("방 안\n바람 없음", false, false),
    Triple("빨래 건조대\n바람 있음", false, true),
)

private val EVAP_CASES = listOf(
    Triple("그늘\n바람 없음", false, false),
    Triple("그늘\n바람 있음", false, true),
    Triple("햇볕\n바람 없음", true, false),
    Triple("햇볕\n바람 있음", true, true),
)

// 증발 실험: 똑같이 젖은 천 네 장을 서로 다른 곳에 널어 어느 것이 먼저 마르는지 본다.
@Composable
fun EvaporationSim(windOnly: Boolean = false) {
    val cases = if (windOnly) EVAP_WIND_CASES else EVAP_CASES
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < 13f) {
                withFrameNanos { now ->
                    if (last > 0) t += (now - last) / 1_000_000_000f * 1.6f
                    last = now
                }
            }
        }
    }
    Text(if (windOnly) "똑같이 젖은 수건 두 장을 빨래 건조대와 방 안에 널었어요. 어느 수건이 먼저 마를까요?" else "똑같이 젖은 천 네 장을 서로 다른 곳에 널어 놓았어요. 어느 천이 가장 먼저 마를까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    SceneImage("sim_n70", if (runs == 0) 1 else sceneFrame(1f - cases.minOf { wetness(t, evapRate(it.second, it.third)) }))
    Spacer(Modifier.height(8.dp))
    Canvas(Modifier.fillMaxWidth().height(240.dp)) {
        val colW = size.width / cases.size
        // 빨랫줄
        drawLine(Color(0xFF6D4C41), Offset(8.dp.toPx(), 56.dp.toPx()), Offset(size.width - 8.dp.toPx(), 56.dp.toPx()), strokeWidth = 3.dp.toPx())
        cases.forEachIndexed { i, (label, sun, wind) ->
            val cx = colW * i + colW / 2f
            val w = if (runs == 0) 1f else wetness(t, evapRate(sun, wind))
            // 날씨 표시
            val icon = (if (sun) "☀" else "☁") + (if (wind) "≋" else "")
            val lr = measurer.measure(com.gwahakbot.app.ui.L.t(icon), androidx.compose.ui.text.TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 22.sp))
            drawText(lr, topLeft = Offset(cx - lr.size.width / 2f, 8.dp.toPx()))
            // 천: 물기가 많을수록 푸르고 진하다
            val clothW = colW * 0.7f
            val clothH = 110.dp.toPx()
            val top = 58.dp.toPx()
            val dry = Color(0xFFFFF3E0)
            val wet = Color(0xFF64B5F6)
            val c = Color(
                red = dry.red + (wet.red - dry.red) * w,
                green = dry.green + (wet.green - dry.green) * w,
                blue = dry.blue + (wet.blue - dry.blue) * w,
            )
            drawRoundRect(c, Offset(cx - clothW / 2f, top), Size(clothW, clothH), CornerRadius(6.dp.toPx()))
            // 물방울
            val drops = (w * 4f + 0.99f).toInt().coerceIn(0, 4)
            for (k in 0 until drops) {
                drawCircle(Color(0xFF1E88E5), 4.dp.toPx(), Offset(cx - clothW / 4f + (k % 2) * clothW / 2f, top + clothH + 10.dp.toPx() + (k / 2) * 12.dp.toPx()))
            }
            val tr = measurer.measure(com.gwahakbot.app.ui.L.t(label), androidx.compose.ui.text.TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 12.sp))
            drawText(tr, topLeft = Offset(cx - tr.size.width / 2f, size.height - tr.size.height.toFloat()))
        }
    }
    Spacer(Modifier.height(8.dp))
    val allDry = runs > 0 && cases.all { wetness(t, evapRate(it.second, it.third)) <= 0f }
    val firstDry = runs > 0 && cases.any { wetness(t, evapRate(it.second, it.third)) <= 0f }
    Text(
        when {
            runs == 0 -> "시작을 누르면 시간이 흘러요."
            allDry && windOnly -> "바람이 통하는 빨래 건조대의 수건이 먼저 말랐어요. 방 안은 바람이 없어서 늦게 말랐어요."
            allDry -> "햇볕이 있고 바람이 부는 곳의 천이 가장 먼저 말랐어요. 그늘에 바람이 없는 곳이 가장 늦게 말랐어요."
            firstDry -> "벌써 마른 천이 있어요! 나머지도 지켜봐요."
            else -> "물이 조금씩 공기 속으로 날아가요 (증발)…"
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { Text(if (runs == 0) "시작" else "다시 해보기") }
}
