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

fun filingsText(): String = "철가루가 자석의 양 끝(극)으로 모이고, 두 극 사이에 곡선 무늬를 만들었어요. 자석의 힘은 양 끝(극)에서 가장 세요."

// 막대자석 철가루 무늬: 종이를 덮고 철가루를 뿌리면 극 주위로 모이는 곡선이 보인다.
@Composable
fun FilingsSim() {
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
    Text("막대자석 위에 종이를 덮고 철가루를 뿌리면 어떤 모양이 될까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val cx = size.width / 2f; val cy = size.height / 2f
        val half = 60.dp.toPx()
        drawRect(Color(0xFFFFF8E1), Offset(0f, 0f), Size(size.width, size.height))
        drawRect(Color(0xFFE53935), Offset(cx - half, cy - 10.dp.toPx()), Size(half, 20.dp.toPx()))
        drawRect(Color(0xFF1E88E5), Offset(cx, cy - 10.dp.toPx()), Size(half, 20.dp.toPx()))
        if (runs > 0) {
            val rnd = Random(3)
            for (k in 0..6) {
                val h = (14 + k * 11).dp.toPx()
                val a = (t * 1.4f - k * 0.05f).coerceIn(0f, 1f)
                for (sgn in listOf(-1f, 1f)) {
                    val p = Path().apply { moveTo(cx - half, cy); cubicTo(cx - half - (10 + k * 6).dp.toPx(), cy + sgn * h, cx + half + (10 + k * 6).dp.toPx(), cy + sgn * h, cx + half, cy) }
                    drawPath(p, Color(0xFF424242).copy(alpha = a * 0.8f), style = Stroke(1.5.dp.toPx()))
                }
            }
            for (k in 0 until 60) drawCircle(Color(0xFF424242).copy(alpha = t), 1.5.dp.toPx(), Offset(cx - half - 6.dp.toPx() + rnd.nextFloat() * 14.dp.toPx(), cy - 12.dp.toPx() + rnd.nextFloat() * 24.dp.toPx()))
            for (k in 0 until 60) drawCircle(Color(0xFF424242).copy(alpha = t), 1.5.dp.toPx(), Offset(cx + half - 8.dp.toPx() + rnd.nextFloat() * 14.dp.toPx(), cy - 12.dp.toPx() + rnd.nextFloat() * 24.dp.toPx()))
        }
    }
    Text(if (runs == 0) "버튼을 눌러 철가루를 뿌려요." else if (t < 1f) "철가루가 움직여요…" else filingsText(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { com.gwahakbot.app.ui.EmojiText(if (runs == 0) "🧲 철가루 뿌리기" else "다시 해보기") }
}
