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
import androidx.compose.runtime.mutableStateOf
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

/** 직사각형 순환 길(0~1)에서 점의 위치(0~1, 0~1)를 구한다. 왼쪽 위로 올라가고, 위에서 오른쪽, 오른쪽 아래로, 아래에서 왼쪽. */
fun convectionPoint(u: Float): Pair<Float, Float> {
    val p = ((u % 1f) + 1f) % 1f
    return when {
        p < 0.25f -> 0f to (1f - p / 0.25f)               // 왼쪽: 아래 → 위
        p < 0.5f -> ((p - 0.25f) / 0.25f) to 0f           // 위: 왼 → 오
        p < 0.75f -> 1f to ((p - 0.5f) / 0.25f)           // 오른쪽: 위 → 아래
        else -> (1f - (p - 0.75f) / 0.25f) to 1f          // 아래: 오 → 왼
    }
}

// 대류 실험: 물 바닥 한쪽을 전기 가열판으로 데우면 잉크 방울이 한쪽으로 올라갔다가 반대쪽으로 내려오며 돈다.
@Composable
fun ConvectionSim() {
    var heating by remember { mutableStateOf(false) }
    var phase by remember { mutableStateOf(0f) }
    LaunchedEffect(heating) {
        if (heating) {
            var last = -1L
            while (true) {
                withFrameNanos { now ->
                    if (last > 0) phase += (now - last) / 1_000_000_000f * 0.12f
                    last = now
                }
            }
        }
    }
    val sp = rememberSceneProgress(heating, 8f)
    SceneImage("sim_n09", if (!heating) 1 else sceneFrame(sp).coerceAtLeast(2))
    Canvas(Modifier.fillMaxWidth().height(260.dp)) {
        val bx = size.width * 0.12f
        val by = 10.dp.toPx()
        val bw = size.width * 0.76f
        val bh = 190.dp.toPx()
        // 비커(물)
        drawRoundRect(Color(0xFFD6ECFF), Offset(bx, by), Size(bw, bh), CornerRadius(14.dp.toPx()))
        // 가열판(전기). 불꽃이 아니라 달궈진 판으로 그린다.
        val plateColor = if (heating) Color(0xFFFF7043) else Color(0xFF9E9E9E)
        drawRoundRect(plateColor, Offset(bx, by + bh + 6.dp.toPx()), Size(bw * 0.4f, 14.dp.toPx()), CornerRadius(6.dp.toPx()))
        if (heating) drawRoundRect(Color(0x55FF7043), Offset(bx, by + bh - 40.dp.toPx()), Size(bw * 0.4f, 46.dp.toPx()), CornerRadius(10.dp.toPx()))
        // 잉크 방울
        val inner = 24.dp.toPx()
        val count = 14
        for (k in 0 until count) {
            val x: Float
            val y: Float
            if (heating) {
                val (px, py) = convectionPoint(k / count.toFloat() + phase)
                x = bx + inner + (bw - 2 * inner) * px
                y = by + inner + (bh - 2 * inner) * py
            } else {
                x = bx + inner + k * 4.dp.toPx()
                y = by + bh - inner
            }
            drawCircle(Color(0xFF5E35B1), 7.dp.toPx(), Offset(x, y))
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(
        if (heating) "따뜻해진 물은 위로 올라가고, 차가운 물은 아래로 내려와서 빙글빙글 돌아요."
        else "물에 잉크를 떨어뜨렸어요. 왼쪽 바닥을 데워 볼까요?",
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { heating = !heating }) { Text(if (heating) "가열판 끄기" else "왼쪽 바닥 데우기") }
}
