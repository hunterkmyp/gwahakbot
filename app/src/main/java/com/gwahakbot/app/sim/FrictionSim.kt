package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import com.gwahakbot.app.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class FloorType(val label: String, val rough: Int, val color: Color)

/** 거칠기: 클수록 마찰이 크다. */
val FLOORS: List<FloorType> = listOf(
    FloorType("매끈한 판", 1, Color(0xFFB0BEC5)),
    FloorType("종이", 2, Color(0xFFEFEBE9)),
    FloorType("수건", 4, Color(0xFF80CBC4)),
    FloorType("사포(거친 바닥)", 6, Color(0xFFBCAAA4)),
)

/** 상자를 끄는 데 드는 힘(눈금): 바닥이 거칠수록, 상자가 무거울수록 크다. */
fun pullForce(rough: Int, loaded: Boolean): Int = rough * (if (loaded) 2 else 1) + (if (loaded) 1 else 0)

/** 같은 힘으로 민 공이 굴러가는 거리(눈금, 1~10): 바닥이 거칠수록 짧다. */
fun rollDistance(rough: Int): Int = (11 - rough * 1.5f).toInt().coerceIn(2, 10)

// 마찰: 바닥 종류와 상자 무게를 바꿔 가며 용수철저울로 끄는 힘을 재고, 공이 굴러가는 거리를 본다.
@Composable
fun FrictionSim() {
    var surface by remember { mutableStateOf(FLOORS[0]) }
    var loaded by remember { mutableStateOf(false) }
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < 1f) {
                withFrameNanos { now ->
                    if (last > 0) t = (t + (now - last) / 1_000_000_000f / 2.5f).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    Text("바닥을 바꿔 가며 상자를 끌어 보고, 공도 굴려 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FLOORS.take(2).forEach { s -> FilterChip(selected = surface == s, onClick = { surface = s; runs = 0; t = 0f }, label = { Text(s.label) }) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FLOORS.drop(2).forEach { s -> FilterChip(selected = surface == s, onClick = { surface = s; runs = 0; t = 0f }, label = { Text(s.label) }) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = !loaded, onClick = { loaded = false; runs = 0; t = 0f }, label = { Text("빈 상자") })
        FilterChip(selected = loaded, onClick = { loaded = true; runs = 0; t = 0f }, label = { Text("장난감이 든 상자") })
    }
    Spacer(Modifier.height(6.dp))
    val force = pullForce(surface.rough, loaded)
    val dist = rollDistance(surface.rough)
    SceneImage("sim_n31", intArrayOf(1, 5, 3)[FLOORS.indexOf(surface).coerceIn(0, 2)] + (if (runs > 0) 1 else 0))
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val pad = 16.dp.toPx()
        val trackW = size.width - pad * 2
        val y1 = 60.dp.toPx()
        val y2 = 130.dp.toPx()
        // 상자 줄(위): 바닥 + 상자 + 저울 눈금
        drawRect(surface.color, Offset(pad, y1), Size(trackW, 10.dp.toPx()))
        val boxW = if (loaded) 46.dp.toPx() else 38.dp.toPx()
        val boxH = if (loaded) 34.dp.toPx() else 26.dp.toPx()
        val bx = pad + 40.dp.toPx() + (trackW - boxW - 100.dp.toPx()) * 0.5f * t
        drawRect(Color(0xFF8D6E63), Offset(bx, y1 - boxH), Size(boxW, boxH))
        if (loaded) drawCircle(Color(0xFFFFCA28), 7.dp.toPx(), Offset(bx + boxW / 2f, y1 - boxH - 6.dp.toPx()))
        val reading = if (runs > 0) force else 0
        val sc = measurer.measure(com.gwahakbot.app.ui.L.t("끄는 힘: $reading"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 14.sp, fontWeight = FontWeight.Bold))
        drawText(sc, topLeft = Offset(pad, 6.dp.toPx()))
        drawLine(Color(0xFFE53935), Offset(bx + boxW, y1 - boxH / 2f), Offset(bx + boxW + 10.dp.toPx() + reading * 6.dp.toPx(), y1 - boxH / 2f), 3.dp.toPx())
        // 공 줄(아래): 같은 힘으로 민 공이 굴러간 거리
        drawRect(surface.color, Offset(pad, y2), Size(trackW, 10.dp.toPx()))
        val ballX = pad + 20.dp.toPx() + (trackW - 40.dp.toPx()) * (dist / 10f) * t
        drawCircle(Color(0xFF1E88E5), 9.dp.toPx(), Offset(ballX, y2 - 9.dp.toPx()))
        val rl = measurer.measure(com.gwahakbot.app.ui.L.t("공이 굴러간 거리: ${if (runs > 0) (dist * t).toInt() else 0}"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 12.sp))
        drawText(rl, topLeft = Offset(pad, y2 + 14.dp.toPx()))
    }
    Spacer(Modifier.height(4.dp))
    Text(
        when {
            runs == 0 -> "시작을 누르면 상자를 끌고 공을 굴려요."
            t < 1f -> "움직이는 중…"
            else -> "${surface.label}에서 ${if (loaded) "장난감이 든 상자" else "빈 상자"}를 끄는 데 힘 $force, 공은 거리 $dist 만큼 굴러갔어요. " +
                "바닥이 거칠수록·물체가 무거울수록 마찰이 커서 끄는 데 힘이 더 들고 공은 덜 굴러가요."
        },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { Text(if (runs == 0) "시작" else "다시 해보기") }
}
