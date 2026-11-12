package com.gwahakbot.app.sim

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// 촛불과 덮개 실험. 불꽃은 그림 애니메이션일 뿐이고, 아이가 실제로 불을 쓰지 않아도 결과를 볼 수 있다.
// 덮개를 덮으면 안의 공기(산소)가 줄어서 불꽃이 작아지다가 꺼진다. 작은 병은 더 빨리 꺼진다.
@Composable
fun CandleSim(mode: CandleMode) {
    var covered by remember(mode) { mutableStateOf(false) }
    val smallMs = 2500
    val bigMs = 5500
    val single = mode == CandleMode.SINGLE
    // 0 = 켜져 있음, 1 = 꺼짐
    val smallBurn by animateFloatAsState(
        targetValue = if (covered) 1f else 0f,
        animationSpec = tween(if (covered) (if (single) 3500 else smallMs) else 400, easing = LinearEasing),
        label = "smallBurn"
    )
    val bigBurn by animateFloatAsState(
        targetValue = if (covered) 1f else 0f,
        animationSpec = tween(if (covered) bigMs else 400, easing = LinearEasing),
        label = "bigBurn"
    )
    val coverDrop by animateFloatAsState(
        targetValue = if (covered) 1f else 0f,
        animationSpec = tween(700),
        label = "drop"
    )
    val flicker by rememberInfiniteTransition(label = "flicker").animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(260), RepeatMode.Reverse),
        label = "flickerValue"
    )

    Text(
        if (single) "덮개를 덮으면 촛불은 어떻게 될까요? 눌러서 확인해 봐요!"
        else "큰 병과 작은 병을 덮으면 어느 쪽 촛불이 먼저 꺼질까요? 눌러서 확인해 봐요!",
        style = MaterialTheme.typography.bodyLarge
    )
    Spacer(Modifier.height(12.dp))
    val sp = rememberSceneProgress(covered, 6f)
    SceneImage(if (mode == CandleMode.SINGLE) "sim_n45" else "sim_n46", if (!covered) 1 else (2 + (sp * 3.99f).toInt()).coerceAtMost(5))
    Canvas(modifier = Modifier.fillMaxWidth().height(260.dp)) {
        if (single) {
            drawCandleScene(size.width * 0.5f, smallBurn, flicker, coverDrop, 0.55f, 0.86f)
        } else {
            drawCandleScene(size.width * 0.28f, smallBurn, flicker, coverDrop, 0.45f, 0.64f)
            drawCandleScene(size.width * 0.72f, bigBurn, flicker, coverDrop, 0.78f, 0.95f)
        }
        // 탁자
        drawRoundRect(
            color = Color(0xFFD9B98C),
            topLeft = Offset(0f, size.height * 0.88f),
            size = Size(size.width, size.height * 0.12f),
            cornerRadius = CornerRadius(8f, 8f)
        )
    }
    Spacer(Modifier.height(8.dp))
    Text(
        statusLine(single, covered, smallBurn, bigBurn),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(onClick = { covered = !covered }) {
            Text(if (covered) "덮개 열기" else "덮개 덮기")
        }
    }
}

private fun statusLine(single: Boolean, covered: Boolean, a: Float, b: Float): String {
    if (!covered) return "촛불이 타고 있어요. 병 안에는 공기가 가득해요."
    return if (single) {
        if (a >= 1f) "공기(산소)가 모자라서 촛불이 꺼졌어요."
        else "덮개 안의 공기가 줄어들고 있어요…"
    } else {
        when {
            a >= 1f && b >= 1f -> "둘 다 꺼졌어요. 작은 병이 먼저 꺼졌어요!"
            a >= 1f -> "작은 병 속 촛불이 먼저 꺼졌어요. 공기가 적기 때문이에요."
            else -> "병 안의 공기가 줄어들고 있어요…"
        }
    }
}

private fun DrawScope.drawCandleScene(
    cx: Float,
    burn: Float,
    flicker: Float,
    drop: Float,
    coverW: Float,
    coverH: Float
) {
    val base = size.height * 0.88f
    val candleW = 34f
    val candleH = 90f
    val top = base - candleH
    drawRoundRect(
        color = Color(0xFFFFF3C4),
        topLeft = Offset(cx - candleW / 2, top),
        size = Size(candleW, candleH),
        cornerRadius = CornerRadius(6f, 6f)
    )
    // 심지
    drawLine(Color(0xFF444444), Offset(cx, top), Offset(cx, top - 14f), strokeWidth = 4f)
    // 불꽃: 타는 정도(burn)가 커질수록 작아진다. 거의 다 타면 사라지고 연기만 남는다.
    val flameScale = (1f - burn).coerceIn(0f, 1f)
    if (flameScale > 0.04f) {
        val h = 56f * flameScale * flicker
        val w = 26f * (0.4f + 0.6f * flameScale)
        drawOval(
            color = Color(0xFFFFA726),
            topLeft = Offset(cx - w / 2, top - 14f - h),
            size = Size(w, h)
        )
        drawOval(
            color = Color(0xFFFFF176),
            topLeft = Offset(cx - w / 4, top - 14f - h * 0.65f),
            size = Size(w / 2, h * 0.6f)
        )
    } else if (burn > 0f) {
        // 연기
        drawLine(Color(0xFF9CA3AF), Offset(cx, top - 16f), Offset(cx - 10f, top - 60f), strokeWidth = 5f)
        drawLine(Color(0xFF9CA3AF), Offset(cx - 10f, top - 60f), Offset(cx + 6f, top - 100f), strokeWidth = 4f)
    }
    // 덮개(유리병): 위에서 내려와 촛불을 덮는다.
    val cw = size.width * coverW * 0.5f
    val ch = size.height * coverH * 0.65f
    val fullTop = base - ch
    val y = (fullTop - 220f) + (220f * drop)
    drawRoundRect(
        color = Color(0xFF93C5FD).copy(alpha = 0.35f),
        topLeft = Offset(cx - cw / 2, y),
        size = Size(cw, ch),
        cornerRadius = CornerRadius(24f, 24f)
    )
    drawRoundRect(
        color = Color(0xFF3B82F6).copy(alpha = 0.8f),
        topLeft = Offset(cx - cw / 2, y),
        size = Size(cw, ch),
        cornerRadius = CornerRadius(24f, 24f),
        style = Stroke(width = 4f)
    )
}
