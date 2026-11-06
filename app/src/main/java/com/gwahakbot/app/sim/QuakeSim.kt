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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.sin

/** 흔들림 세기: 0 약함, 1 보통, 2 강함. 강하면 블록 탑이 무너진다. */
fun towerCollapses(strength: Int): Boolean = strength >= 2

fun quakeText(strength: Int): String = when {
    towerCollapses(strength) -> "강하게 흔들리자 탑이 무너졌어요! 흔들림이 위로 전달되어 높은 곳일수록 크게 흔들려요. 지진이 나면 튼튼한 탁자 아래에서 머리를 보호해요."
    strength == 1 -> "탑이 많이 흔들리지만 아직 서 있어요."
    else -> "탑이 살짝 흔들려요."
}

// 지진: 블록 탑이 올려진 판을 흔들면 흔들림이 탑에 전달되어 세기에 따라 흔들리거나 무너진다.
@Composable
fun QuakeSim() {
    var strength by remember { mutableIntStateOf(1) }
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
    Text("블록 탑을 쌓은 판을 흔들어 봐요. 세게 흔들면 어떻게 될까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(0 to "약하게", 1 to "보통", 2 to "세게").forEach { (v, n) ->
            FilterChip(selected = strength == v, onClick = { strength = v; runs = 0; t = 0f }, label = { Text(n) })
        }
    }
    Spacer(Modifier.height(6.dp))
    Canvas(Modifier.fillMaxWidth().height(200.dp)) {
        val cx = size.width / 2f
        val groundY = size.height - 24.dp.toPx()
        val amp = listOf(2f, 6f, 10f)[strength].dp.toPx()
        val running = runs > 0 && t < 1f
        val plateX = if (running) amp * sin(t * 90f) * (1f - t * 0.5f) else 0f
        drawRect(Color(0xFF6D4C41), Offset(cx - 90.dp.toPx() + plateX, groundY), Size(180.dp.toPx(), 12.dp.toPx()))
        val bw = 44.dp.toPx(); val bh = 24.dp.toPx()
        val collapsed = runs > 0 && towerCollapses(strength) && t > 0.45f
        val fall = if (collapsed) ((t - 0.45f) / 0.55f).coerceIn(0f, 1f) else 0f
        for (i in 0 until 6) {
            val sway = if (running) plateX * (1f + i * 0.35f) else 0f
            val color = listOf(Color(0xFFE53935), Color(0xFFFB8C00), Color(0xFFFDD835), Color(0xFF43A047), Color(0xFF1E88E5), Color(0xFF8E24AA))[i]
            val dir = if (i % 2 == 0) 1f else -1f
            val dx = if (collapsed) dir * (20 + 14 * i) * fall.dp.toPx() / 1f else 0f
            val x = cx - bw / 2f + sway + dx
            val y0 = groundY - bh * (i + 1)
            val y = if (collapsed) y0 + (groundY - bh - y0) * fall else y0
            rotate(if (collapsed) dir * 40f * fall else 0f, pivot = Offset(x + bw / 2f, y + bh / 2f)) {
                drawRect(color, Offset(x, y), Size(bw, bh))
                drawRect(Color(0x55000000), Offset(x, y), Size(bw, bh), style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f))
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    Text(
        when { runs == 0 -> "버튼을 누르면 판이 흔들려요."; t < 1f -> "흔들려요…"; else -> quakeText(strength) },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { EmojiText(if (runs == 0) "🌍 흔들기" else "다시 해보기") }
}
