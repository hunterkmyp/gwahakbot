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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.random.Random
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

val STATE_NAMES = listOf("🧊 얼음(고체)", "💧 물(액체)", "☁️ 수증기(기체)")

fun stateChangeName(from: Int, to: Int): String = when {
    from == 0 && to == 1 -> "융해 (얼음이 녹아 물이 돼요)"
    from == 1 && to == 2 -> "증발·끓음 (물이 수증기가 돼요)"
    from == 2 && to == 1 -> "응결 (수증기가 물이 돼요)"
    from == 1 && to == 0 -> "응고 (물이 얼어 얼음이 돼요)"
    else -> ""
}

fun stateFeature(s: Int): String = when (s) {
    0 -> "고체: 모양이 일정하고, 알갱이가 꼭 붙어 있어요."
    1 -> "액체: 담긴 그릇 모양이 되고, 알갱이가 미끄러져 움직여요."
    else -> "기체: 눈에 안 보이고 사방으로 퍼져요. 알갱이가 아주 빨리 움직여요."
}

// 물의 세 가지 상태: 가열·냉각 버튼으로 상태를 바꾸며 변화 이름과 알갱이 모습을 본다.
@Composable
fun StateSim() {
    var s by remember { mutableIntStateOf(0) }
    var change by remember { mutableStateOf("") }
    var clock by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { while (true) withFrameNanos { clock = it / 1_000_000_000f } }
    Text("물은 온도에 따라 얼음·물·수증기로 바뀌어요. 가열하거나 식혀 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    SceneImage("sim_n42", when (s) { 0 -> 1; 1 -> 3; else -> 5 })
    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        drawRect(Color(0xFFECEFF1), Offset(0f, 0f), Size(size.width, size.height))
        val rnd = Random(7)
        val cols = 8; val rows = 5
        for (k in 0 until 40) {
            val bx = rnd.nextFloat(); val by = rnd.nextFloat(); val ph = rnd.nextFloat() * 6.28f
            val gx = (k % cols) / (cols - 1f); val gy = (k / cols) / (rows - 1f)
            val (px, py, amp) = when (s) {
                0 -> Triple(0.3f + gx * 0.4f, 0.3f + gy * 0.4f, 0.004f)
                1 -> Triple(0.2f + bx * 0.6f, 0.5f + by * 0.4f, 0.03f)
                else -> Triple(0.05f + bx * 0.9f, 0.05f + by * 0.9f, 0.08f)
            }
            val x = (px + amp * sin(clock * 3f + ph)) * size.width
            val y = (py + amp * cos(clock * 3.3f + ph)) * size.height
            drawCircle(if (s == 0) Color(0xFF4FC3F7) else if (s == 1) Color(0xFF1E88E5) else Color(0xFF90A4AE), 6.dp.toPx(), Offset(x, y))
        }
    }
    Text(STATE_NAMES[s], style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Text(stateFeature(s), style = MaterialTheme.typography.bodyLarge)
    if (change.isNotEmpty()) Text("방금 일어난 변화: $change", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Button(enabled = s < 2, onClick = { change = stateChangeName(s, s + 1); s += 1 }) { com.gwahakbot.app.ui.EmojiText("🔥 가열") }
        Button(enabled = s > 0, onClick = { change = stateChangeName(s, s - 1); s -= 1 }) { com.gwahakbot.app.ui.EmojiText("❄️ 냉각") }
    }
}
