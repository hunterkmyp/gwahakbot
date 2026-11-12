package com.gwahakbot.app.sim

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

const val SPRING_MAX_WEIGHTS = 6
const val SPRING_DEFAULT_CM = 2

/** 용수철이 추 [weights]개에 늘어나는 길이(cm). 추 하나에 [cmPerWeight] cm씩 늘어난다. */
fun springStretch(cmPerWeight: Int, weights: Int): Int = cmPerWeight * weights

/** 문제 글에서 "추 1개를 달면 4 cm씩"의 숫자를 찾는다. 없으면 null. */
fun parseCmPerWeight(text: String): Int? =
    Regex("추 1개를 달면\\s*(\\d+)\\s*cm").find(text)?.groupValues?.get(1)?.toIntOrNull()

// 용수철 실험: 추를 하나씩 달면 늘어나는 길이가 똑같이 커진다. 눈금자로 길이를 읽는다.
@Composable
fun SpringSim(cmPerWeight: Int?) {
    val cm = cmPerWeight ?: SPRING_DEFAULT_CM
    var weights by remember(cm) { mutableIntStateOf(0) }
    val stretchCm by animateFloatAsState(
        springStretch(cm, weights).toFloat(),
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "stretch"
    )
    Text("추를 하나씩 달아 보면서 용수철이 얼마나 늘어나는지 눈금자로 읽어 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    val dpPerCm = minOf(10f, 170f / (cm * SPRING_MAX_WEIGHTS))
    SceneImage("sim_n14", (1 + weights).coerceAtMost(5))
    Canvas(Modifier.fillMaxWidth().height(380.dp)) {
        val cx = size.width * 0.4f
        val top = 14.dp.toPx()
        val natural = 36.dp.toPx()
        val ext = stretchCm * dpPerCm.dp.toPx()
        val bottom = top + natural + ext
        // 천장
        drawRoundRect(Color(0xFF8D6E63), Offset(cx - 50.dp.toPx(), 0f), Size(100.dp.toPx(), 10.dp.toPx()), CornerRadius(4.dp.toPx()))
        // 용수철(지그재그)
        val path = Path()
        val coils = 14
        path.moveTo(cx, top)
        for (k in 1..coils) {
            val y = top + (bottom - top) * k / coils
            val x = cx + (if (k % 2 == 0) -18.dp.toPx() else 18.dp.toPx())
            path.lineTo(if (k == coils) cx else x, y)
        }
        drawPath(path, Color(0xFF546E7A), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        // 추
        for (i in 0 until weights) {
            drawRoundRect(
                Color(0xFFFFB300),
                Offset(cx - 22.dp.toPx(), bottom + 4.dp.toPx() + i * 24.dp.toPx()),
                Size(44.dp.toPx(), 20.dp.toPx()),
                CornerRadius(5.dp.toPx())
            )
        }
        // 눈금자: 용수철 끝(자연 길이)이 0 cm
        val rx = size.width * 0.78f
        val zero = top + natural
        val maxCm = cm * SPRING_MAX_WEIGHTS
        drawLine(Color(0xFF455A64), Offset(rx, zero), Offset(rx, zero + maxCm * dpPerCm.dp.toPx()), strokeWidth = 2.dp.toPx())
        for (c in 0..maxCm) {
            val y = zero + c * dpPerCm.dp.toPx()
            val len = if (c % 5 == 0) 14.dp.toPx() else 7.dp.toPx()
            drawLine(Color(0xFF455A64), Offset(rx, y), Offset(rx + len, y), strokeWidth = 1.5f.dp.toPx())
        }
        // 현재 길이 표시선
        drawLine(Color(0xFFE53935), Offset(cx + 24.dp.toPx(), bottom), Offset(rx + 18.dp.toPx(), bottom), strokeWidth = 2.dp.toPx())
    }
    Spacer(Modifier.height(8.dp))
    Text(
        if (weights == 0) "추가 없을 때는 늘어나지 않아요 (0 cm)."
        else "추 ${weights}개 → ${springStretch(cm, weights)} cm 늘어났어요. (추 1개에 $cm cm씩)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { if (weights < SPRING_MAX_WEIGHTS) weights += 1 }) { Text("추 달기") }
        OutlinedButton(onClick = { if (weights > 0) weights -= 1 }) { Text("추 빼기") }
    }
}
