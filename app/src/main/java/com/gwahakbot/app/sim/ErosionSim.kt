package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import com.gwahakbot.app.ui.EmojiText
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 흙이 깎이는 비율(0~1). 같은 물을 흘려도 경사가 가파를수록 흙을 많이 깎는다. */
fun erosionLoss(steep: Boolean): Float = if (steep) 0.45f else 0.12f

/** 같은 높이 비율로 본 언덕 높이: 완만한 언덕은 가파른 언덕의 절반쯤 높이다. */
fun hillHeightRatio(steep: Boolean): Float = if (steep) 1f else 0.45f

private val SOIL = Color(0xFF8D6E63)
private val SOIL_DARK = Color(0xFF5D4037)
private val WATER_FLOW = Color(0xFF29B6F6)

/**
 * 흙 언덕 실험: 가파른 언덕(왼쪽)과 완만한 언덕(오른쪽)에 같은 양의 물을 흘려 흙이 얼마나 깎이는지 본다.
 * [askWhere]가 true면 "가장 많이 깎이는 곳"을, false면 "쓸려 가는 쪽"을 묻는 문항과 함께 쓰인다.
 * 두 문항 모두 같은 화면으로 보여 준다.
 */
@Composable
fun ErosionSim(askWhere: Boolean) {
    var t by remember(askWhere) { mutableFloatStateOf(0f) }
    var runs by remember(askWhere) { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < 1f) {
                withFrameNanos { now ->
                    if (last > 0) t = (t + (now - last) / 2_000_000_000f).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    Text(
        if (askWhere) "같은 양의 물을 가파른 언덕과 완만한 언덕에 흘려서 어디가 더 깎이는지 봐요."
        else "경사가 큰 흙 언덕(왼쪽)과 작은 흙 언덕(오른쪽)에 같은 양의 물을 흘려 봐요.",
        style = MaterialTheme.typography.bodyLarge
    )
    Spacer(Modifier.height(8.dp))
    Canvas(Modifier.fillMaxWidth().height(180.dp)) {
        val panelW = size.width * 0.44f
        val ground = size.height - 30.dp.toPx()
        val topY = 18.dp.toPx()
        val fullH = ground - topY

        // 한 언덕을 그린다. x0: 왼쪽 끝, steep: 가파른지 여부
        fun drawHill(x0: Float, steep: Boolean) {
            val h = fullH * hillHeightRatio(steep)
            val startY = ground - h
            val loss = erosionLoss(steep)
            // 깎여 나간 만큼 언덕 표면이 아래로 내려온다(발끝일수록 많이).
            val maxDrop = loss * h * 0.8f
            val steps = 24
            val surface = Path()
            surface.moveTo(x0, startY)
            for (i in 1..steps) {
                val f = i / steps.toFloat()
                surface.lineTo(x0 + panelW * f, startY + h * f + maxDrop * t * f)
            }
            surface.lineTo(x0 + panelW, ground)
            surface.lineTo(x0, ground)
            surface.close()
            drawPath(surface, SOIL)
            drawPath(surface, SOIL_DARK, style = Stroke(1.5f))

            // 물이 언덕 표면을 따라 흐른다.
            if (t > 0f) {
                val endF = t
                var px = x0
                var py = startY
                val wp = Path()
                wp.moveTo(x0 + panelW * 0.02f, startY - 4.dp.toPx())
                for (i in 1..steps) {
                    val f = i / steps.toFloat()
                    if (f > endF) break
                    wp.lineTo(x0 + panelW * f, startY + h * f + maxDrop * t * f - 4.dp.toPx())
                    px = x0 + panelW * f
                    py = startY + h * f + maxDrop * t * f - 4.dp.toPx()
                }
                drawPath(wp, WATER_FLOW, style = Stroke(4.dp.toPx()))
                drawCircle(WATER_FLOW, 4.dp.toPx(), Offset(px, py))
            }

            // 쓸려 내려온 흙 알갱이가 발끝에 쌓인다.
            val pile = (loss * 40f * t).toInt()
            for (k in 0 until pile) {
                val cx = x0 + panelW + 6.dp.toPx() + (k % 8) * 7.dp.toPx()
                val cy = ground - 4.dp.toPx() - (k / 8) * 6.dp.toPx()
                drawCircle(SOIL, 3.dp.toPx(), Offset(cx, cy))
            }

            val label = measurer.measure(
                if (steep) "가파른 언덕" else "완만한 언덕",
                TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold)
            )
            drawText(label, topLeft = Offset(x0 + panelW / 2f - label.size.width / 2f, ground + 6.dp.toPx()))
        }

        drawHill(size.width * 0.02f, steep = true)
        drawHill(size.width * 0.54f, steep = false)
    }
    Spacer(Modifier.height(4.dp))
    Text(
        when {
            runs > 0 && t >= 1f -> if (askWhere)
                "가파른 언덕에서 흙이 훨씬 많이 깎였어요. 비탈이 가파른 곳은 물의 힘이 커서 흙을 많이 깎아요."
            else
                "가파른 쪽에서 흙이 훨씬 많이 쓸려 내려갔어요. 경사가 클수록 물이 빨리 흘러 흙을 많이 깎아요."
            runs > 0 -> "물이 흐르고 있어요…"
            else -> "아래 버튼을 눌러 물을 흘려 봐요."
        },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(enabled = runs == 0 || t >= 1f, onClick = { runs += 1 }) { EmojiText("💧 물 흘려보내기") }
}
