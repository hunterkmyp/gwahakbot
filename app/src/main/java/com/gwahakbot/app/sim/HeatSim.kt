package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp

enum class HeatMode { RODS, SPOONS }

data class HeatItem(val label: String, val speed: Float, val base: Color)

fun heatItems(mode: HeatMode): List<HeatItem> = when (mode) {
    HeatMode.RODS -> listOf(
        HeatItem("구리", 1.0f, Color(0xFFB87333)),
        HeatItem("유리", 0.25f, Color(0xFFB7D9E8)),
        HeatItem("나무", 0.12f, Color(0xFFC49A6C)),
    )
    HeatMode.SPOONS -> listOf(
        HeatItem("쇠 숟가락", 1.0f, Color(0xFF9AA5B1)),
        HeatItem("플라스틱 숟가락", 0.15f, Color(0xFFE57373)),
    )
}

/** 따뜻한 물에 담근 지 [seconds]초가 지났을 때 막대 끝까지 열이 전해진 정도(0~1). */
fun heatLevel(speed: Float, seconds: Float): Float = ((seconds / 6f) * speed * 2.5f).coerceIn(0f, 1f)

fun butterMelted(level: Float): Boolean = level >= 0.9f

// 열의 전도 실험: 따뜻한 물에 막대를 담그면 열이 막대를 따라 움직인다. 버터가 녹으면 열이 끝까지 전해진 것.
@Composable
fun HeatSim(mode: HeatMode) {
    val items = remember(mode) { heatItems(mode) }
    var running by remember(mode) { mutableStateOf(false) }
    var seconds by remember(mode) { mutableStateOf(0f) }
    LaunchedEffect(running) {
        if (running) {
            var last = -1L
            while (seconds < 6f) {
                androidx.compose.runtime.withFrameNanos { now ->
                    if (last > 0) seconds = (seconds + (now - last) / 1_000_000_000f).coerceAtMost(6f)
                    last = now
                }
            }
        }
    }
    val measurer = rememberTextMeasurer()
    SceneImage(if (mode == HeatMode.SPOONS) "sim_n08" else "sim_n07", if (!running) 1 else (2 + (seconds / 6f * 3.99f).toInt()).coerceAtMost(5))
    Canvas(Modifier.fillMaxWidth().height((70 + items.size * 54).dp)) {
        val w = size.width
        val rodH = 26.dp.toPx()
        val gap = 54.dp.toPx()
        val waterW = w * 0.28f
        // 따뜻한 물 그릇(왼쪽)
        drawRoundRect(Color(0xFFFFCCBC), Offset(0f, 8.dp.toPx()), Size(waterW, size.height - 16.dp.toPx()), CornerRadius(14.dp.toPx()))
        items.forEachIndexed { i, item ->
            val y = 24.dp.toPx() + i * gap
            val level = if (running) heatLevel(item.speed, seconds) else 0f
            val startX = waterW * 0.55f
            drawText(measurer, item.label, Offset(startX, y - 18.dp.toPx()), TextStyle(fontSize = 12.sp, color = Color(0xFF444444)))
            val endX = w - 56.dp.toPx()
            // 막대 본체
            drawRoundRect(item.base, Offset(startX, y), Size(endX - startX, rodH), CornerRadius(8.dp.toPx()))
            // 열이 퍼진 부분을 따뜻한 색으로
            val heatedX = startX + (endX - startX) * level
            if (level > 0f) drawRoundRect(Color(0xCCFF7043), Offset(startX, y), Size(heatedX - startX, rodH), CornerRadius(8.dp.toPx()))
            // 버터
            val bx = endX + 4.dp.toPx()
            if (butterMelted(level)) {
                drawCircle(Color(0xFFFFE082), 9.dp.toPx(), Offset(bx + 10.dp.toPx(), y + rodH + 8.dp.toPx()))
                drawRoundRect(Color(0xFFFFE082), Offset(bx, y + rodH * 0.4f), Size(22.dp.toPx(), 9.dp.toPx()), CornerRadius(5.dp.toPx()))
            } else {
                drawRoundRect(Color(0xFFFFF176), Offset(bx, y + 2.dp.toPx()), Size(22.dp.toPx(), rodH - 4.dp.toPx()), CornerRadius(4.dp.toPx()))
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(
        when {
            !running -> "막대 끝에 버터를 붙였어요. 따뜻한 물에 담가 봐요."
            seconds >= 6f -> {
                val order = items.filter { butterMelted(heatLevel(it.speed, seconds)) }.joinToString(", ") { it.label }
                if (order.isEmpty()) "아직 아무 버터도 녹지 않았어요." else "버터가 녹은 것: $order. 열이 빨리 전해지는 물질일수록 버터가 먼저 녹아요."
            }
            else -> "열이 막대를 따라 천천히 움직이고 있어요…"
        },
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(8.dp))
    Row {
        Button(onClick = { seconds = 0f; running = true }) { Text(if (running) "다시 해보기" else "따뜻한 물에 담그기") }
        if (running) {
            Spacer(Modifier.height(0.dp))
            OutlinedButton(onClick = { running = false; seconds = 0f }, modifier = Modifier.padding(start = 8.dp)) { Text("처음으로") }
        }
    }
}
