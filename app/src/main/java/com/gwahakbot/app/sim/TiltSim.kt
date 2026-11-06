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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

val SEASON_NAMES = listOf("🌸 봄", "☀️ 여름", "🍂 가을", "❄️ 겨울")

/** 공전 위치(0..4)에서 가장 가까운 계절 번호(0..3). */
fun seasonAt(f: Float): Int = Math.floorMod(Math.round(f), 4)

fun tiltText(tilted: Boolean, season: Int): String = when {
    !tilted -> "자전축이 기울어 있지 않으면 북반구와 남반구가 해를 똑같이 받아서 계절 변화가 생기지 않아요."
    season == 1 -> "북반구가 해를 더 똑바로 향해서 여름이에요. 낮이 길고 따뜻해요."
    season == 3 -> "북반구가 해 반대쪽으로 기울어서 햇빛을 비스듬히 받아 겨울이에요. 낮이 짧고 추워요."
    else -> "봄이나 가을이에요. 북반구도 남반구도 해를 비슷하게 받아요."
}

// 지구본 자전축 기울기: 기울어진 채 공전하면 계절이 생기고, 기울이지 않으면 생기지 않는다.
@Composable
fun TiltSim(tilted: Boolean) {
    var f by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    LaunchedEffect(runs) {
        if (runs > 0) {
            val from = f
            val to = from + 4f
            var last = -1L
            var p = 0f
            while (p < 1f) {
                withFrameNanos { now ->
                    if (last > 0) p = (p + (now - last) / 1_000_000_000f / 4f).coerceAtMost(1f)
                    last = now
                    f = from + (to - from) * p
                }
            }
        }
    }
    val season = seasonAt(f)
    Text("해 둘레를 도는 지구의 자전축이 기울어 있다면 어떻게 될까요? 공전시켜 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Canvas(Modifier.fillMaxWidth().height(190.dp)) {
        val sx = size.width * 0.3f; val sy = size.height / 2f; val r = 70.dp.toPx()
        drawCircle(Color(0xFFFFCA28), 16.dp.toPx(), Offset(sx, sy))
        drawCircle(Color(0xFF9E9E9E), r, Offset(sx, sy), style = Stroke(1.dp.toPx()))
        val angle = (-90.0 + 90.0 * f) * Math.PI / 180.0
        val ex = sx + (r * cos(angle)).toFloat(); val ey = sy + (r * sin(angle)).toFloat()
        val er = 12.dp.toPx()
        drawCircle(Color(0xFF42A5F5), er, Offset(ex, ey))
        // 자전축: 공간에서 고정되어 왼쪽 위로 23도 기울어 있다
        val axisLen = 24.dp.toPx()
        val tilt = if (tilted) 23.0 * Math.PI / 180.0 else 0.0
        val ax = (-sin(tilt) * axisLen).toFloat(); val ay = (-cos(tilt) * axisLen).toFloat()
        drawLine(Color(0xFFE53935), Offset(ex - ax, ey - ay), Offset(ex + ax, ey + ay), 2.dp.toPx())
        drawCircle(Color(0x33E53935), er + 6.dp.toPx(), Offset(ex, ey), style = Stroke(1.dp.toPx()))
    }
    Text(SEASON_NAMES[season] + if (runs == 0) "" else " 위치", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Text(if (runs == 0) "버튼을 눌러 지구를 한 바퀴 돌려요." else tiltText(tilted, season), style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { com.gwahakbot.app.ui.EmojiText(if (runs == 0) "🌍 공전시키기" else "한 바퀴 더") }
}
