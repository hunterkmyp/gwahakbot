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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 컵 겉면에 맺힌 물방울의 양(0~1). 찬 컵([cold])은 빨리 많이 맺히고, 미지근한 컵은 거의 맺히지 않는다. */
fun dropAmount(t: Float, cold: Boolean): Float = if (cold) (t * 0.09f).coerceIn(0f, 1f) else (t * 0.004f).coerceIn(0f, 0.05f)

/** 컵 겉면 물방울 위치(0~1 좌표). 고정된 값이라 다시 그려도 같은 자리에 맺힌다. */
private val DROP_SPOTS: List<Triple<Float, Float, Float>> = List(26) { i ->
    val a = (i * 0.6180339f) % 1f
    val b = (i * 0.7548776f + 0.13f) % 1f
    Triple(a, b, (i / 26f))
}

// 응결: 얼음물 컵과 미지근한 물 컵을 나란히 두고 컵 겉면에 물방울이 맺히는 것을 본다.
@Composable
fun CondensationSim() {
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < 12f) {
                withFrameNanos { now ->
                    if (last > 0) t += (now - last) / 1_000_000_000f * 1.5f
                    last = now
                }
            }
        }
    }
    Text("공기 속에는 눈에 보이지 않는 수증기가 있어요. 얼음물 컵과 미지근한 물 컵 겉면은 어떻게 될까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    val coldAmt = if (runs == 0) 0f else dropAmount(t, true)
    val warmAmt = if (runs == 0) 0f else dropAmount(t, false)
    Canvas(Modifier.fillMaxWidth().height(210.dp)) {
        val colW = size.width / 2f
        val cupW = 80.dp.toPx()
        val cupH = 110.dp.toPx()
        val top = 24.dp.toPx()
        listOf(coldAmt to true, warmAmt to false).forEachIndexed { i, (amt, cold) ->
            val cx = colW * i + colW / 2f
            val left = cx - cupW / 2f
            // 컵 (아래가 조금 좁은 모양)
            val cup = Path().apply {
                moveTo(left, top); lineTo(left + cupW, top)
                lineTo(left + cupW * 0.88f, top + cupH); lineTo(left + cupW * 0.12f, top + cupH); close()
            }
            drawPath(cup, Color(0x33B3E5FC))
            drawPath(cup, Color(0xFF90A4AE), style = Stroke(3.dp.toPx()))
            // 물
            val waterTop = top + cupH * 0.2f
            val water = Path().apply {
                moveTo(left + cupW * 0.015f, waterTop); lineTo(left + cupW * 0.985f, waterTop)
                lineTo(left + cupW * 0.88f, top + cupH); lineTo(left + cupW * 0.12f, top + cupH); close()
            }
            drawPath(water, if (cold) Color(0xFF81D4FA) else Color(0xFFFFCC80))
            if (cold) {
                drawRoundRect(Color(0xCCE1F5FE), Offset(left + cupW * 0.25f, waterTop + 4.dp.toPx()), androidx.compose.ui.geometry.Size(18.dp.toPx(), 18.dp.toPx()), androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()))
                drawRoundRect(Color(0xCCE1F5FE), Offset(left + cupW * 0.55f, waterTop + 14.dp.toPx()), androidx.compose.ui.geometry.Size(16.dp.toPx(), 16.dp.toPx()), androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()))
            }
            // 겉면 물방울
            val shown = (DROP_SPOTS.size * amt).toInt()
            for (k in 0 until shown) {
                val (a, b, _) = DROP_SPOTS[k]
                val y = top + 8.dp.toPx() + b * (cupH - 16.dp.toPx())
                val half = cupW / 2f - (y - top) / cupH * cupW * 0.06f
                val x = cx - half + 6.dp.toPx() + a * (half * 2 - 12.dp.toPx())
                val r = (2.5f + 2.5f * amt).dp.toPx()
                drawCircle(Color(0xFF29B6F6), r, Offset(x, y))
                drawCircle(Color(0xAAFFFFFF), r * 0.35f, Offset(x - r * 0.3f, y - r * 0.3f))
            }
            val label = if (cold) "🧊 얼음물" else "🥤 미지근한 물"
            val tr = measurer.measure(label, TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 13.sp))
            drawText(tr, topLeft = Offset(cx - tr.size.width / 2f, size.height - tr.size.height.toFloat()))
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(
        when {
            runs == 0 -> "시작을 누르면 시간이 흘러요."
            coldAmt >= 0.8f -> "얼음물 컵에 물방울이 많이 맺혔어요! 공기 속 수증기가 찬 컵에 닿아 물로 변한 거예요 (응결). 컵 속의 물이 샌 게 아니에요."
            else -> "얼음물 컵 겉면에 물방울이 생기기 시작해요…"
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { Text(if (runs == 0) "시작" else "다시 해보기") }
}
