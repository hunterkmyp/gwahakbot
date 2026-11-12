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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** 전자석에 붙는 클립 수: 전원이 꺼지면 0, 켜지면 (코일 감은 수 ÷ 10) × 전지 개수(최대 9). */
fun clipCount(coils: Int, batteries: Int, on: Boolean): Int = if (!on) 0 else ((coils / 10) * batteries).coerceAtMost(9)

fun electromagnetText(coils: Int, batteries: Int, on: Boolean): String =
    if (!on) "스위치가 꺼져서 자석의 힘이 없어졌어요. 클립이 모두 떨어져요."
    else "코일 ${coils}번, 전지 ${batteries}개 → 클립 ${clipCount(coils, batteries, true)}개가 붙었어요. 코일을 많이 감고 전류가 셀수록 힘이 세져요."

// 전자석: 코일 감은 수·전지 수·스위치를 바꿔 붙는 클립 수를 본다.
@Composable
fun ElectromagnetSim() {
    var coils by remember { mutableIntStateOf(10) }
    var batt by remember { mutableIntStateOf(1) }
    var on by remember { mutableStateOf(false) }
    Text("못에 전선을 감고 전지를 이으면 전자석이 돼요. 바꿔 가며 클립이 몇 개 붙는지 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(10, 30, 50).forEach { c -> FilterChip(selected = coils == c, onClick = { coils = c }, label = { Text("코일 ${c}번") }) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(1, 2, 3).forEach { b -> FilterChip(selected = batt == b, onClick = { batt = b }, label = { Text("전지 ${b}개") }) }
    }
    Spacer(Modifier.height(6.dp))
    val clips = clipCount(coils, batt, on)
    SceneImage("sim_n35", if (!on) 1 else if (batt > 1 || coils > 10) 5 else 4)
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val cx = size.width / 2f
        val top = 20.dp.toPx(); val nailH = 70.dp.toPx(); val nailW = 14.dp.toPx()
        drawRect(Color(0xFF9E9E9E), Offset(cx - nailW / 2, top), Size(nailW, nailH))
        val turns = coils / 5
        for (k in 0 until turns) {
            val y = top + 4.dp.toPx() + k * (nailH - 8.dp.toPx()) / turns
            drawRect(Color(0xFFD84315), Offset(cx - nailW / 2 - 4.dp.toPx(), y), Size(nailW + 8.dp.toPx(), 2.5.dp.toPx()))
        }
        val bx = size.width * 0.12f
        drawRect(if (on) Color(0xFF43A047) else Color(0xFF757575), Offset(bx, top + 10.dp.toPx()), Size(28.dp.toPx(), 40.dp.toPx() * batt / 2f + 20.dp.toPx()))
        drawLine(Color(0xFF424242), Offset(bx + 14.dp.toPx(), top + 10.dp.toPx()), Offset(cx - nailW, top + 14.dp.toPx()), 2.dp.toPx())
        for (k in 0 until clips) {
            val x = cx - 30.dp.toPx() + (k % 3) * 24.dp.toPx() - 6.dp.toPx()
            val y = top + nailH + 6.dp.toPx() + (k / 3) * 22.dp.toPx()
            drawRoundRect(Color(0xFF1E88E5), Offset(x + 6.dp.toPx(), y), Size(10.dp.toPx(), 18.dp.toPx()), androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()), style = Stroke(2.dp.toPx()))
        }
        if (!on) for (k in 0..2) drawRoundRect(Color(0xFF1E88E5).copy(alpha = 0.35f), Offset(cx - 40.dp.toPx() + k * 30.dp.toPx(), size.height - 24.dp.toPx()), Size(10.dp.toPx(), 18.dp.toPx()), androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()), style = Stroke(2.dp.toPx()))
    }
    Text(if (on) electromagnetText(coils, batt, true) else if (clips == 0) "스위치를 켜면 자석이 돼요." else "", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Button(onClick = { on = !on }) { EmojiText(if (on) "스위치 끄기" else "⚡ 스위치 켜기") }
    }
}
