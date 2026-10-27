package com.gwahakbot.app.sim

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** 달이 해 쪽(삭)에서 [deg]도 돌았을 때 밝게 보이는 비율(0~1). */
fun moonLitFraction(deg: Int): Float = ((1.0 - cos(deg * PI / 180.0)) / 2.0).toFloat()

/** 45도씩 8단계 달 이름. */
fun moonPhaseName(deg: Int): String = when (((deg % 360) + 360) % 360) {
    0 -> "삭 (달이 안 보여요)"
    45 -> "초승달"
    90 -> "반달 (상현달)"
    135 -> "보름달에 가까운 달"
    180 -> "보름달"
    225 -> "보름달이 줄어드는 달"
    270 -> "반달 (하현달)"
    else -> "그믐달"
}

// 달의 모양 실험: 달이 지구 둘레를 돌면 햇빛을 받는 부분이 다르게 보인다.
@Composable
fun MoonSim() {
    var step by remember { mutableIntStateOf(0) }
    val deg = step * 45
    Text("달을 지구 둘레로 돌려 보면서, 지구에서 보이는 달의 모양을 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    Canvas(Modifier.fillMaxWidth().height(200.dp)) {
        val half = size.width / 2f
        // 왼쪽: 위에서 본 해-지구-달
        val cx = half * 0.62f
        val cy = size.height / 2f
        val orbit = 62.dp.toPx()
        drawCircle(Color(0xFFFFEE58), 16.dp.toPx(), Offset(14.dp.toPx(), cy))
        // 해 쪽에서 오는 빛
        for (k in -2..2) {
            drawLine(Color(0x55FFD54F), Offset(32.dp.toPx(), cy + k * 22.dp.toPx()), Offset(cx - orbit - 14.dp.toPx(), cy + k * 22.dp.toPx()), strokeWidth = 1.5f.dp.toPx())
        }
        drawCircle(Color(0x33607D8B), orbit, Offset(cx, cy), style = Stroke(1.5f.dp.toPx()))
        drawCircle(Color(0xFF42A5F5), 14.dp.toPx(), Offset(cx, cy))
        // 달: deg=0이면 해와 지구 사이(왼쪽), 시계 반대 방향으로 돈다.
        val rad = deg * PI / 180.0
        val mx = cx - (orbit * cos(rad)).toFloat()
        val my = cy + (orbit * sin(rad)).toFloat()
        drawCircle(Color(0xFFB0BEC5), 8.dp.toPx(), Offset(mx, my))
        // 오른쪽: 지구에서 본 달
        val vx = half * 1.5f
        val r = 44.dp.toPx()
        val dark = Color(0xFF37474F)
        val lit = Color(0xFFFFF8E1)
        drawCircle(dark, r, Offset(vx, cy))
        val k = cos(rad).toFloat()
        val waxing = sin(rad) > 0.0
        val s = sin(rad)
        if (abs(s) < 1e-6) {
            if (k < 0f) drawCircle(lit, r, Offset(vx, cy)) // 보름달
        } else {
            // 밝은 반쪽: 차오를 때 오른쪽, 기울 때 왼쪽
            drawArc(lit, if (waxing) -90f else 90f, 180f, true, Offset(vx - r, cy - r), Size(2 * r, 2 * r))
            val rx = abs(k) * r
            if (rx > 0.5f) {
                // 초승 쪽은 어두운 타원으로 덮고, 보름 쪽은 밝은 타원을 더한다.
                drawOval(if (k > 0f) dark else lit, Offset(vx - rx, cy - r), Size(2 * rx, 2 * r))
            }
        }
        drawCircle(Color(0x66FFFFFF), r, Offset(vx, cy), style = Stroke(1.dp.toPx()))
    }
    Spacer(Modifier.height(8.dp))
    Text(
        "${moonPhaseName(deg)} — 밝게 보이는 부분 ${(moonLitFraction(deg) * 100).toInt()}%",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { step = (step + 1) % 8 }) { Text("달 돌리기 (며칠 뒤)") }
        OutlinedButton(onClick = { step = 0 }) { Text("처음으로") }
    }
}
