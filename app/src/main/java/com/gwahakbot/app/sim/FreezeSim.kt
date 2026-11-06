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
import kotlin.math.PI
import kotlin.random.Random
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

fun freezeText(): String = "물이 얼면 부피가 늘어나요. 같은 질량인데 부피가 커져서 얼음은 물보다 가벼워서 물에 떠요."

// 물이 얼 때: 컵 눈금이 올라가고(부피 증가) 얼음이 물 위에 뜬다.
@Composable
fun FreezeSim() {
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < 1f) {
                withFrameNanos { now ->
                    if (last > 0) t = (t + (now - last) / 1_000_000_000f / 4f).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    Text("물을 얼리면 부피는 어떻게 될까요? 얼음은 물에 뜰까요, 가라앉을까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val cx = size.width / 2f; val base = size.height - 8.dp.toPx(); val w = 70.dp.toPx(); val h = 110.dp.toPx()
        val a = if (runs == 0) 0f else t
        val level = 60.dp.toPx() * (1f + 0.09f * a)
        drawRect(if (a >= 1f) Color(0xFFB3E5FC) else Color(0xAA4FC3F7), Offset(cx - w / 2, base - level), Size(w, level))
        drawRect(Color(0xFF455A64), Offset(cx - w / 2, base - h), Size(w, h), style = Stroke(2.dp.toPx()))
        drawLine(Color(0xFFE53935), Offset(cx - w / 2 - 8.dp.toPx(), base - 60.dp.toPx()), Offset(cx + w / 2 + 8.dp.toPx(), base - 60.dp.toPx()), 1.5.dp.toPx())
        if (a >= 1f) drawRect(Color.White.copy(alpha = 0.9f), Offset(cx - 24.dp.toPx(), base - level - 8.dp.toPx()), Size(48.dp.toPx(), 18.dp.toPx()))
    }
    Text(if (runs == 0) "빨간 선은 처음 물의 높이예요." else if (t < 1f) "얼고 있어요…" else freezeText(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { EmojiText(if (runs == 0) "🧊 냉동실에 넣기" else "다시 해보기") }
}
