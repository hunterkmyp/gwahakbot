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
import kotlin.math.cos
import kotlin.math.sin

/** 떨어지는 시간 비율: 구겨진 종이는 공기 저항을 덜 받아 더 빨리 떨어진다. */
fun fallDuration(bounce: Boolean, crumpled: Boolean): Float = if (bounce) 0.5f else if (crumpled) 0.5f else 1f

/** 튀어 오르는 높이 비율: 공기를 많이 넣은 공이 더 높이 튄다. */
fun bounceHeight(moreAir: Boolean): Float = if (moreAir) 1f else 0.45f

fun fallText(bounce: Boolean): String =
    if (bounce) "공기를 많이 넣은 공이 더 높이 튀었어요. 공기가 많을수록 바닥에 부딪힌 힘을 더 많이 되돌려 줘요."
    else "구겨진 종이가 먼저 떨어졌어요. 펼친 종이는 공기의 저항을 많이 받아 천천히 떨어져요."

// 낙하·튀어 오름 비교: 종이(펼침/구김)를 떨어뜨리거나, 공기 양이 다른 공을 튀긴다.
@Composable
fun FallSim(bounce: Boolean) {
    var crumpled by remember { mutableStateOf(false) }
    var moreAir by remember { mutableStateOf(true) }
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
    Text(if (bounce) "공기가 많은 공과 적은 공을 같은 높이에서 떨어뜨려 봐요." else "같은 종이를 펼친 것과 구긴 것, 같은 높이에서 떨어뜨리면 어떻게 될까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    if (!bounce) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = !crumpled, onClick = { crumpled = false; runs = 0; t = 0f }, label = { EmojiText("📄 펼친 종이") })
        FilterChip(selected = crumpled, onClick = { crumpled = true; runs = 0; t = 0f }, label = { EmojiText("🧻 구긴 종이") })
    }
    SceneImage(if (bounce) "sim_n44" else "sim_n43", if (runs == 0) 1 else sceneFrame(t))
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val top = 10.dp.toPx(); val floor = size.height - 14.dp.toPx()
        drawRect(Color(0xFF8D6E63), Offset(0f, size.height - 10.dp.toPx()), Size(size.width, 10.dp.toPx()))
        if (!bounce) {
            val dur = fallDuration(false, crumpled)
            val f = if (runs == 0) 0f else (t / dur).coerceAtMost(1f)
            val y = top + (floor - top - 30.dp.toPx()) * f * f
            val x = size.width * 0.5f
            if (crumpled) drawCircle(Color(0xFFEEEEEE), 14.dp.toPx(), Offset(x, y))
            else drawRect(Color.White, Offset(x - 26.dp.toPx(), y - 4.dp.toPx()), Size(52.dp.toPx(), 36.dp.toPx()))
            if (crumpled) drawCircle(Color(0xFF9E9E9E), 14.dp.toPx(), Offset(x, y), style = Stroke(1.dp.toPx()))
        } else {
            val dropEnd = 0.5f
            val peak = bounceHeight(moreAir) * (floor - top) * 0.8f
            val drop = if (runs == 0) 0f else (t / dropEnd).coerceAtMost(1f)
            val u = if (t <= dropEnd) 0f else ((t - dropEnd) / (1f - dropEnd)).coerceIn(0f, 1f)
            val y = if (runs == 0) top else if (t <= dropEnd) top + (floor - 14.dp.toPx() - top) * drop * drop else floor - 14.dp.toPx() - peak * 4f * u * (1f - u)
            drawCircle(if (moreAir) Color(0xFFEF5350) else Color(0xFF90A4AE), 14.dp.toPx(), Offset(size.width * 0.5f, y))
        }
    }
    Text(if (runs == 0) "버튼을 눌러 떨어뜨려요." else if (t < 1f) "떨어지는 중…" else fallText(bounce), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    if (bounce) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = moreAir, onClick = { moreAir = true; runs = 0; t = 0f }, label = { EmojiText("🏀 공기 많이") })
        FilterChip(selected = !moreAir, onClick = { moreAir = false; runs = 0; t = 0f }, label = { EmojiText("🏀 공기 적게") })
    }
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { EmojiText(if (runs == 0) "⬇️ 떨어뜨리기" else "다시 떨어뜨리기") }
}
