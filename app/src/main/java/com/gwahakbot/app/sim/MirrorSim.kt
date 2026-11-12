package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** 거울에서 빛이 되튕겨 나가는 각(반사각)은 들어오는 각(입사각)과 같다. */
fun reflectedAngle(incident: Int): Int = incident

@Composable
fun MirrorSim(mode: MirrorMode) {
    when (mode) {
        MirrorMode.WRITING -> MirrorWriting()
        MirrorMode.LIGHT -> MirrorLight()
    }
}

// 거울 속 모습: 좌우가 바뀌어 보인다.
@Composable
private fun MirrorWriting() {
    val words = listOf("과학", "R", "12", "ㄹ")
    var picked by remember { mutableIntStateOf(0) }
    SceneImage("sim_n17", 1 + picked % 6)
    Text("글씨와 오른손을 거울에 비춰 봐요. 거울 속에서는 어떻게 보일까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(false, true).forEach { mirrored ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (mirrored) "거울 속" else "나", style = MaterialTheme.typography.labelLarge)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (mirrored) Color(0xFFE3F2FD) else Color(0xFFF1F5F9)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        Modifier.graphicsLayer(scaleX = if (mirrored) -1f else 1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(words[picked], fontSize = 44.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Spacer(Modifier.height(10.dp))
                        // 나의 오른손(내 몸 기준으로 오른쪽)에 손이 올라가 있다.
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            com.gwahakbot.app.ui.EmojiText("🙂", fontSize = 30.sp)
                            com.gwahakbot.app.ui.EmojiText("✋", fontSize = 30.sp)
                        }
                        Text("오른손", fontSize = 13.sp, color = Color(0xFF334155))
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(
        "거울 속에서는 글씨의 왼쪽과 오른쪽이 바뀌어 보여요. 내 오른손은 거울 속 사람의 왼손처럼 보여요.",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        words.forEachIndexed { i, w -> FilterChip(selected = picked == i, onClick = { picked = i }, label = { Text(w) }) }
    }
}

// 빛의 반사: 손전등 빛이 거울에 부딪혀 같은 각도로 튕겨 나간다.
@Composable
private fun MirrorLight() {
    var angle by remember { mutableIntStateOf(45) }
    Text("손전등 빛을 거울에 비스듬히 비춰 봐요. 빛은 어디로 튕겨 나갈까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    SceneImage("sim_n18", when (angle) { 30 -> 4; 45 -> 3; else -> 5 })
    Canvas(Modifier.fillMaxWidth().height(200.dp)) {
        val cx = size.width / 2f
        val my = size.height - 30.dp.toPx()
        // 거울
        drawRoundRect(Color(0xFF90CAF9), Offset(cx - 80.dp.toPx(), my), Size(160.dp.toPx(), 8.dp.toPx()), androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()))
        // 법선(점선 느낌의 얇은 선)
        drawLine(Color(0x66607D8B), Offset(cx, my), Offset(cx, 12.dp.toPx()), strokeWidth = 1.dp.toPx())
        val len = 150.dp.toPx()
        val a = angle * PI / 180.0
        val ix = cx - (len * sin(a)).toFloat()
        val iy = my - (len * cos(a)).toFloat()
        val ra = reflectedAngle(angle) * PI / 180.0
        val rx = cx + (len * sin(ra)).toFloat()
        val ry = my - (len * cos(ra)).toFloat()
        drawLine(Color(0xFFFFB300), Offset(ix, iy), Offset(cx, my), strokeWidth = 3.dp.toPx())
        drawLine(Color(0xFFE53935), Offset(cx, my), Offset(rx, ry), strokeWidth = 3.dp.toPx())
        drawCircle(Color(0xFFFFEE58), 12.dp.toPx(), Offset(ix, iy))
    }
    Spacer(Modifier.height(8.dp))
    Text(
        "빛이 거울에 부딪혀 같은 각도로 반대쪽으로 튕겨 나가요. (들어오는 각 ${angle}°, 나가는 각 ${reflectedAngle(angle)}°)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(30, 45, 60).forEach { d ->
            FilterChip(selected = angle == d, onClick = { angle = d }, label = { Text("${d}도") })
        }
    }
}
