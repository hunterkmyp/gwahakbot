package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import com.gwahakbot.app.ui.EmojiText
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** 씨앗이 싹 트려면 물·알맞은 온도·공기가 모두 있어야 한다. 빠진 조건 이름들을 돌려준다(없으면 빈 목록). */
fun missingConditions(water: Boolean, warm: Boolean, air: Boolean): List<String> =
    buildList { if (!water) add("물"); if (!warm) add("알맞은 온도"); if (!air) add("공기") }

fun germinationResult(water: Boolean, warm: Boolean, air: Boolean): String {
    val miss = missingConditions(water, warm, air)
    return if (miss.isEmpty()) "싹이 텄어요! 물·알맞은 온도·공기가 모두 있었어요."
    else "싹이 트지 않았어요. ${miss.joinToString(", ")}이(가) 없었어요."
}

// 씨앗 발아 조건: 물·온도·공기를 켜고 꺼 가며 며칠 기다려 싹이 트는지 본다.
@Composable
fun GerminationCondSim() {
    var water by remember { mutableStateOf(true) }
    var warm by remember { mutableStateOf(true) }
    var air by remember { mutableStateOf(true) }
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < 1f) {
                withFrameNanos { now ->
                    if (last > 0) t = (t + (now - last) / 1_000_000_000f / 3f).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    val ok = water && warm && air
    Text("강낭콩을 컵에 심었어요. 조건을 바꿔 가며 싹이 트는지 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = water, onClick = { water = !water; runs = 0; t = 0f }, label = { EmojiText(if (water) "💧 물 있음" else "🏜️ 물 없음") })
        FilterChip(selected = warm, onClick = { warm = !warm; runs = 0; t = 0f }, label = { EmojiText(if (warm) "☀️ 따뜻함" else "🧊 너무 추움") })
        FilterChip(selected = air, onClick = { air = !air; runs = 0; t = 0f }, label = { EmojiText(if (air) "🌬️ 공기 있음" else "🚫 공기 막음") })
    }
    Spacer(Modifier.height(6.dp))
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val cx = size.width / 2f
        val w = 110.dp.toPx(); val top = 40.dp.toPx(); val h = 100.dp.toPx()
        drawRect(Color(0xFF8D6E63), Offset(cx - w / 2f, top + 20.dp.toPx()), Size(w, h - 20.dp.toPx()))
        if (water) drawRect(Color(0x5581D4FA), Offset(cx - w / 2f, top + 20.dp.toPx()), Size(w, h - 20.dp.toPx()))
        drawRect(Color(0xFF546E7A), Offset(cx - w / 2f, top), Size(w, h), style = Stroke(3.dp.toPx()))
        // 씨앗
        drawCircle(Color(0xFFA1887F), 8.dp.toPx(), Offset(cx, top + 60.dp.toPx()))
        // 싹
        if (runs > 0 && ok) {
            val g = 50.dp.toPx() * t
            drawLine(Color(0xFF43A047), Offset(cx, top + 52.dp.toPx()), Offset(cx, top + 52.dp.toPx() - g), 5.dp.toPx())
            if (t > 0.5f) {
                drawCircle(Color(0xFF66BB6A), 9.dp.toPx() * (t - 0.5f) * 2f, Offset(cx - 8.dp.toPx(), top + 52.dp.toPx() - g))
                drawCircle(Color(0xFF66BB6A), 9.dp.toPx() * (t - 0.5f) * 2f, Offset(cx + 8.dp.toPx(), top + 52.dp.toPx() - g))
            }
        }
        if (!air) drawRect(Color(0x88607D8B), Offset(cx - w / 2f - 4.dp.toPx(), top - 8.dp.toPx()), Size(w + 8.dp.toPx(), 10.dp.toPx()))
    }
    Spacer(Modifier.height(4.dp))
    Text(
        when { runs == 0 -> "조건을 고르고 '며칠 기다리기'를 눌러요."; t < 1f -> "기다리는 중…"; else -> germinationResult(water, warm, air) },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { EmojiText(if (runs == 0) "⏳ 며칠 기다리기" else "다시 기다리기") }
}
