package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import com.gwahakbot.app.ui.EmojiText
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.random.Random
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** 주사기에서 공기는 눌리지만 조금만 들어가고, 물은 거의 눌리지 않는다(교육용 단순화). 피스톤이 들어가는 비율. */
fun pistonTravel(air: Boolean): Float = if (air) 0.4f else 0.05f

/** 병 속 공기가 데워지면 부피가 커져 풍선이 부풀고, 식으면 쪼그라든다. 풍선 크기 0..1. */
fun balloonSize(warm: Boolean): Float = if (warm) 0.9f else 0.2f

fun airText(mode: String): String = when (mode) {
    "syringe" -> "공기는 눌려서 조금 들어가지만 눌러도 밀어내는 힘이 느껴져요. 물은 거의 눌리지 않아요."
    "bottle" -> "병 속 공기가 데워지면 부피가 커져서 풍선이 부풀어요. 식으면 다시 줄어요."
    "yeast" -> "이스트가 설탕을 먹고 이산화 탄소 기체를 천천히 내보내서 풍선이 조금씩 부풀어요."
    else -> "식초와 베이킹소다가 만나면 이산화 탄소 기체가 생겨서 풍선이 부풀어요."
}

// 공기와 기체: ① 주사기 누르기 ② 병+풍선(따뜻/차가움) ③ 베이킹소다+식초 풍선.
@Composable
fun AirSim(mode0: String) {
    var mode by remember { mutableStateOf(mode0) }
    var air by remember { mutableStateOf(true) }
    var warm by remember { mutableStateOf(true) }
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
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
    fun reset() { runs = 0; t = 0f }
    Text("공기와 기체는 어떻게 움직일까요?", style = MaterialTheme.typography.bodyLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        FilterChip(selected = mode == "syringe", onClick = { mode = "syringe"; reset() }, label = { EmojiText("💉 주사기") })
        FilterChip(selected = mode == "bottle", onClick = { mode = "bottle"; reset() }, label = { EmojiText("🎈 병+풍선") })
        FilterChip(selected = mode == "soda", onClick = { mode = "soda"; reset() }, label = { EmojiText("🧪 식초+소다") })
        FilterChip(selected = mode == "yeast", onClick = { mode = "yeast"; reset() }, label = { EmojiText("🍞 이스트") })
    }
    if (mode == "syringe") Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = air, onClick = { air = true; reset() }, label = { Text("공기 채움") })
        FilterChip(selected = !air, onClick = { air = false; reset() }, label = { Text("물 채움") })
    }
    if (mode == "bottle") Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = warm, onClick = { warm = true; reset() }, label = { EmojiText("♨️ 따뜻한 물에") })
        FilterChip(selected = !warm, onClick = { warm = false; reset() }, label = { EmojiText("🧊 차가운 물에") })
    }
    Spacer(Modifier.height(6.dp))
    SceneImage(when (mode) { "syringe" -> "sim_n57"; "bottle" -> "sim_n58"; else -> "sim_n59" }, if (runs == 0) 1 else sceneFrame(t))
    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        val a = if (runs == 0) 0f else t
        val cx = size.width / 2f
        when (mode) {
            "syringe" -> {
                val x0 = cx - 70.dp.toPx(); val len = 140.dp.toPx(); val y = size.height / 2f
                drawRect(if (air) Color(0xFFE3F2FD) else Color(0xFF81D4FA), Offset(x0, y - 22.dp.toPx()), Size(len, 44.dp.toPx()))
                val pushed = pistonTravel(air) * a * len
                drawRect(Color(0xFF616161), Offset(x0 + len - 30.dp.toPx() + pushed - 0f, y - 22.dp.toPx()), Size(8.dp.toPx(), 44.dp.toPx()))
                drawRect(Color(0xFF9E9E9E), Offset(x0 + len - 22.dp.toPx() + pushed, y - 4.dp.toPx()), Size(60.dp.toPx(), 8.dp.toPx()))
                drawRect(Color(0xFF424242), Offset(x0, y - 22.dp.toPx()), Size(len, 44.dp.toPx()), style = Stroke(2.dp.toPx()))
            }
            "bottle" -> {
                val by = size.height - 10.dp.toPx()
                drawRect(if (warm) Color(0x66EF5350) else Color(0x6642A5F5), Offset(cx - 60.dp.toPx(), by - 40.dp.toPx()), Size(120.dp.toPx(), 40.dp.toPx()))
                drawRect(Color(0xFFB3E5FC), Offset(cx - 18.dp.toPx(), by - 90.dp.toPx()), Size(36.dp.toPx(), 70.dp.toPx()))
                val r = (10 + 28 * (0.2f + (balloonSize(warm) - 0.2f) * a)).dp.toPx()
                drawCircle(Color(0xFFF06292), r, Offset(cx, by - 90.dp.toPx() - r))
            }
            "yeast" -> {
                val by = size.height - 10.dp.toPx()
                drawRect(Color(0x66FFE0B2), Offset(cx - 60.dp.toPx(), by - 40.dp.toPx()), Size(120.dp.toPx(), 40.dp.toPx()))
                drawRect(Color(0xFFB3E5FC), Offset(cx - 18.dp.toPx(), by - 90.dp.toPx()), Size(36.dp.toPx(), 70.dp.toPx()))
                val r = (10 + 22 * a).dp.toPx()
                drawCircle(Color(0xFFF06292), r, Offset(cx, by - 90.dp.toPx() - r))
            }
            else -> {
                val by = size.height - 10.dp.toPx()
                drawRect(Color(0xFFB3E5FC), Offset(cx - 18.dp.toPx(), by - 80.dp.toPx()), Size(36.dp.toPx(), 80.dp.toPx()))
                for (k in 0 until 8) drawCircle(Color.White, 4.dp.toPx(), Offset(cx - 10.dp.toPx() + (k % 4) * 7.dp.toPx(), by - 6.dp.toPx() - a * (10 + k * 7).dp.toPx() % 70.dp.toPx()))
                val r = (10 + 28 * a).dp.toPx()
                drawCircle(Color(0xFFF06292), r, Offset(cx, by - 80.dp.toPx() - r))
            }
        }
    }
    Text(if (runs == 0) "버튼을 눌러 봐요." else if (t < 1f) "…" else airText(mode), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { EmojiText(when (mode) { "syringe" -> "👆 피스톤 누르기"; "bottle" -> "🌡️ 담가 보기"; "yeast" -> "⏳ 기다리기"; else -> "⚗️ 섞어 보기" }) }
}
