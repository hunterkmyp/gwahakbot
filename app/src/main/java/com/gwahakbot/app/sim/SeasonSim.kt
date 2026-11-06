package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val SEASONS = listOf("봄", "여름", "가을", "겨울")

/** 우리나라 한낮 해의 높이(남중 고도, 도). 여름이 가장 높고 겨울이 가장 낮다. */
fun noonAltitude(season: Int): Int = intArrayOf(52, 76, 52, 29)[season]

/** 낮의 길이(시간). 여름이 가장 길고 겨울이 가장 짧다. */
fun dayHours(season: Int): Float = floatArrayOf(12.5f, 14.5f, 11.5f, 9.5f)[season]

// 계절과 해: 여름엔 해가 높고 낮이 길어 더워요.
@Composable
fun SeasonSim() {
    var s by remember { mutableIntStateOf(1) }
    val measurer = rememberTextMeasurer()
    Text("계절을 바꿔 가며 한낮의 해의 높이와 낮의 길이를 비교해 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    Canvas(Modifier.fillMaxWidth().height(200.dp)) {
        val gy = size.height - 30.dp.toPx()
        val cx = size.width / 2f
        val r = size.width * 0.42f
        drawLine(Color(0xFF66BB6A), Offset(0f, gy), Offset(size.width, gy), strokeWidth = 4.dp.toPx())
        // 해가 지나가는 길: 낮이 길수록 길이 길고, 높을수록 높이 솟는다.
        val alt = noonAltitude(s)
        val half = (dayHours(s) / 24f) * PI.toFloat() * 1.0f // 반원의 절반 각도 느낌
        val span = (dayHours(s) / 15f) * r
        val peak = (sin(alt * PI / 180.0)).toFloat() * (gy - 24.dp.toPx())
        val steps = 40
        var prev: Offset? = null
        for (k in 0..steps) {
            val u = k / steps.toFloat() * 2f - 1f
            val p = Offset(cx + u * span, gy - (1f - u * u) * peak)
            prev?.let { drawLine(Color(0x88FFB300), it, p, strokeWidth = 2.dp.toPx()) }
            prev = p
        }
        // 한낮의 해와 햇빛 각도
        drawCircle(Color(0xFFFFEE58), 14.dp.toPx(), Offset(cx, gy - peak))
        drawLine(Color(0xFFFFB300), Offset(cx, gy - peak), Offset(cx - peak / 3f * cos(alt * PI / 180.0).toFloat().coerceAtLeast(0.1f) * 2f, gy), strokeWidth = 1.5f.dp.toPx())
        val tr = measurer.measure("한낮 해 높이 ${alt}°", TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 13.sp))
        drawText(tr, topLeft = Offset(8.dp.toPx(), 6.dp.toPx()))
        // 낮의 길이 막대
        val bw = size.width - 16.dp.toPx()
        drawRect(Color(0xFF263238), Offset(8.dp.toPx(), gy + 10.dp.toPx()), Size(bw, 10.dp.toPx()))
        drawRect(Color(0xFFFFCA28), Offset(8.dp.toPx(), gy + 10.dp.toPx()), Size(bw * dayHours(s) / 24f, 10.dp.toPx()))
    }
    Spacer(Modifier.height(8.dp))
    Text(
        "${SEASONS[s]}: 한낮 해의 높이 ${noonAltitude(s)}°, 낮의 길이 ${dayHours(s)}시간. " + when (s) {
            1 -> "해가 높고 낮이 길어서 가장 더워요."
            3 -> "해가 낮고 낮이 짧아서 가장 추워요."
            else -> "여름과 겨울의 중간이에요."
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SEASONS.forEachIndexed { i, n -> FilterChip(selected = s == i, onClick = { s = i }, label = { Text(n) }) }
    }
}
