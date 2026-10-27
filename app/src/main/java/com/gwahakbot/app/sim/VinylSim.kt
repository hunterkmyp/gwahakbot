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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Column

/** 햇볕에 둔 뒤 20분 동안의 온도 변화 (교육용 단순화 값). 비닐로 덮은 병이 더 높이 오른다. */
fun vinylTemp(covered: Boolean, f: Float): Float {
    val end = if (covered) 38f else 30f
    return 20f + (end - 20f) * f.coerceIn(0f, 1f)
}

fun vinylText(covered: Boolean, f: Float): String = when {
    f <= 0f -> "두 병의 온도는 처음에 20 ℃로 같아요."
    f < 1f -> "햇볕이 비추는 중이에요…"
    covered -> "비닐로 덮은 병은 38 ℃, 덮지 않은 병은 30 ℃예요. 비닐이 열이 빠져나가는 것을 막아요."
    else -> "두 병 모두 온도가 올라가요."
}

// 비닐 덮개 실험: 온도계를 넣은 두 병 중 한쪽만 비닐로 덮고 햇볕에 둔다.
@Composable
fun VinylSim() {
    var f by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    LaunchedEffect(runs) {
        if (runs > 0) {
            f = 0f
            var last = -1L
            while (f < 1f) {
                withFrameNanos { now ->
                    if (last > 0) f = (f + (now - last) / 1_000_000_000f / 4f).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    Column {
        Text("온도계를 넣은 두 병 중 한쪽만 비닐로 덮어 햇볕에 두었어요. 어느 쪽 온도가 더 높아질까요?", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(8.dp))
        Canvas(Modifier.fillMaxWidth().height(200.dp)) {
            val w = size.width
            listOf(false, true).forEachIndexed { i, covered ->
                val cx = w * (0.3f + 0.4f * i)
                val bottleTop = 40.dp.toPx()
                val bottleH = 120.dp.toPx()
                val bw = 60.dp.toPx()
                drawRoundRect(Color(0xFFB3E5FC).copy(alpha = 0.6f), Offset(cx - bw / 2, bottleTop), Size(bw, bottleH), CornerRadius(12.dp.toPx()))
                if (covered) {
                    drawRoundRect(Color(0xFFE0F7FA).copy(alpha = 0.8f), Offset(cx - bw / 2 - 6.dp.toPx(), bottleTop - 8.dp.toPx()), Size(bw + 12.dp.toPx(), bottleH + 16.dp.toPx()), CornerRadius(16.dp.toPx()), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()))
                }
                // 온도계 눈금: 20 ℃~40 ℃를 막대 높이로 표시
                val temp = vinylTemp(covered, f)
                val level = ((temp - 20f) / 20f).coerceIn(0f, 1f)
                val barH = bottleH * (0.2f + 0.7f * level)
                drawRoundRect(Color(0xFFE53935), Offset(cx - 4.dp.toPx(), bottleTop + bottleH - barH), Size(8.dp.toPx(), barH), CornerRadius(4.dp.toPx()))
            }
        }
        Spacer(Modifier.height(8.dp))
        val covered38 = vinylTemp(true, f)
        val plain30 = vinylTemp(false, f)
        Text("비닐 덮은 병 ${covered38.toInt()} ℃ · 덮지 않은 병 ${plain30.toInt()} ℃", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(vinylText(true, f), style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        Button(onClick = { runs += 1 }) { Text(if (runs == 0) "햇볕에 두기" else "다시 해보기") }
    }
}
