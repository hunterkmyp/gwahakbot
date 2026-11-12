package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val wireColor = Color(0xFF555B66)
private val wireOn = Color(0xFFE8A317)

// 회로의 밝기를 계산하는 순수 함수(시험하기 쉽게 따로 뺐다).
// 스위치가 열렸거나, 직렬에서 전구를 하나 빼면 모두 꺼진다. 병렬에서는 남은 전구가 그대로 켜진다.
fun bulbBrightness(mode: CircuitMode, switchClosed: Boolean, bulb2Removed: Boolean): Pair<Float, Float> {
    return when (mode) {
        CircuitMode.SWITCH -> (if (switchClosed) 1f else 0f) to 0f
        CircuitMode.SERIES -> if (bulb2Removed) 0f to 0f else 0.5f to 0.5f
        CircuitMode.PARALLEL -> 1f to (if (bulb2Removed) 0f else 1f)
    }
}

@Composable
fun CircuitSim(mode: CircuitMode) {
    var switchClosed by remember(mode) { mutableStateOf(false) }
    var bulb2Removed by remember(mode) { mutableStateOf(false) }
    val (b1, b2) = bulbBrightness(mode, switchClosed, bulb2Removed)
    val twoBulbs = mode != CircuitMode.SWITCH

    Text(
        "먼저 어떻게 될지 생각해 보고, 눌러서 확인해 봐요!",
        style = MaterialTheme.typography.bodyLarge
    )
    Spacer(Modifier.height(12.dp))
    SceneImage(when (mode) { CircuitMode.SWITCH -> "sim_n01"; CircuitMode.SERIES -> "sim_n02"; else -> "sim_n03" }, if (mode == CircuitMode.SWITCH) (if (switchClosed) 4 else 1) else if (!switchClosed) (if (bulb2Removed) 4 else 1) else if (!bulb2Removed) 3 else if (mode == CircuitMode.SERIES) 5 else 6)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
    ) {
        when (mode) {
            CircuitMode.SWITCH -> drawSwitchCircuit(switchClosed, b1)
            CircuitMode.SERIES -> drawSeriesCircuit(!bulb2Removed, b1, b2)
            CircuitMode.PARALLEL -> drawParallelCircuit(b1, b2, bulb2Removed)
        }
    }
    Spacer(Modifier.height(12.dp))
    Text(
        statusText(mode, switchClosed, bulb2Removed, b1),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (mode == CircuitMode.SWITCH) {
            Button(onClick = { switchClosed = !switchClosed }) {
                Text(if (switchClosed) "스위치 열기" else "스위치 닫기")
            }
        } else {
            OutlinedButton(onClick = { bulb2Removed = !bulb2Removed }) {
                Text(if (bulb2Removed) "전구 다시 끼우기" else "전구 하나 빼기")
            }
        }
    }
    if (twoBulbs) {
        Spacer(Modifier.height(4.dp))
    }
}

private fun statusText(mode: CircuitMode, closed: Boolean, removed: Boolean, b1: Float): String = when (mode) {
    CircuitMode.SWITCH ->
        if (closed) "길이 이어져서 전기가 흘러요. 전구가 켜졌어요!"
        else "스위치가 열려서 길이 끊겼어요. 전구가 꺼져 있어요."
    CircuitMode.SERIES ->
        if (removed) "한 줄이라 길이 끊겼어요. 전구가 모두 꺼졌어요."
        else "전구 두 개가 한 줄로 이어져서, 하나일 때보다 어두워요."
    CircuitMode.PARALLEL ->
        if (removed) "나란히 이어서 남은 전구는 그대로 켜져 있어요."
        else "전구 두 개가 나란히 이어져서 둘 다 밝아요."
}

private fun DrawScope.wire(a: Offset, b: Offset, live: Boolean) {
    drawLine(
        color = if (live) wireOn else wireColor,
        start = a,
        end = b,
        strokeWidth = 8f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.battery(center: Offset, vertical: Boolean) {
    val w = if (vertical) 56f else 110f
    val h = if (vertical) 110f else 56f
    drawRoundRect(
        color = Color(0xFF3B82F6),
        topLeft = Offset(center.x - w / 2, center.y - h / 2),
        size = Size(w, h),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
    )
    // 위쪽 (+) 표시: 작은 마디
    drawRect(
        color = Color(0xFFB0B7C3),
        topLeft = Offset(center.x - 14f, center.y - h / 2 - 12f),
        size = Size(28f, 14f)
    )
    drawRect(
        color = Color(0xFFEF4444),
        topLeft = Offset(center.x - w / 2, center.y - h / 2 + 4f),
        size = Size(w, h * 0.28f)
    )
}

private fun DrawScope.bulb(center: Offset, brightness: Float, removed: Boolean = false) {
    if (removed) {
        // 빠진 전구: 빈 소켓만 그린다.
        drawRoundRect(
            color = Color(0xFFC9B79C),
            topLeft = Offset(center.x - 22f, center.y - 8f),
            size = Size(44f, 26f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
        )
        return
    }
    if (brightness > 0f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFE066).copy(alpha = 0.85f * brightness), Color.Transparent),
                center = center,
                radius = 110f
            ),
            radius = 110f,
            center = center
        )
    }
    drawCircle(
        color = if (brightness > 0f) Color(0xFFFFF176) else Color(0xFFE5E7EB),
        radius = 38f,
        center = center
    )
    drawCircle(
        color = wireColor,
        radius = 38f,
        center = center,
        style = Stroke(width = 5f)
    )
    drawRoundRect(
        color = Color(0xFFC9B79C),
        topLeft = Offset(center.x - 22f, center.y + 34f),
        size = Size(44f, 26f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
    )
}

private fun DrawScope.drawSwitchCircuit(closed: Boolean, brightness: Float) {
    val l = size.width * 0.12f
    val r = size.width * 0.88f
    val t = size.height * 0.18f
    val b = size.height * 0.82f
    val live = closed
    // 위쪽 줄 + 스위치(왼쪽 위 가까이), 오른쪽에 전구, 아래쪽 줄, 왼쪽에 건전지
    val swL = Offset(size.width * 0.36f, t)
    val swR = Offset(size.width * 0.58f, t)
    wire(Offset(l, t), swL, live)
    wire(swR, Offset(r, t), live)
    // 스위치 날: 닫히면 수평, 열리면 위로 들림
    val tip = if (closed) swR else Offset(swR.x - 10f, t - 56f)
    drawLine(Color(0xFF9CA3AF), swL, tip, strokeWidth = 10f, cap = StrokeCap.Round)
    drawCircle(Color(0xFF555B66), 9f, swL)
    drawCircle(Color(0xFF555B66), 9f, swR)
    wire(Offset(r, t), Offset(r, size.height * 0.42f), live)
    wire(Offset(r, size.height * 0.62f), Offset(r, b), live)
    wire(Offset(r, b), Offset(l, b), live)
    wire(Offset(l, b), Offset(l, size.height * 0.60f), live)
    wire(Offset(l, size.height * 0.40f), Offset(l, t), live)
    battery(Offset(l, size.height * 0.5f), vertical = true)
    bulb(Offset(r, size.height * 0.5f), brightness)
}

private fun DrawScope.drawSeriesCircuit(closed: Boolean, b1: Float, b2: Float) {
    val l = size.width * 0.12f
    val r = size.width * 0.88f
    val t = size.height * 0.30f
    val b = size.height * 0.82f
    val live = closed
    val x1 = size.width * 0.38f
    val x2 = size.width * 0.68f
    wire(Offset(l, t), Offset(x1 - 40f, t), live)
    wire(Offset(x1 + 40f, t), Offset(x2 - 40f, t), live)
    if (closed) {
        wire(Offset(x2 + 40f, t), Offset(r, t), live)
    } else {
        // 빠진 전구 자리: 길이 끊겨 있다.
        wire(Offset(x2 + 40f, t), Offset(r, t), false)
    }
    wire(Offset(r, t), Offset(r, b), live)
    wire(Offset(r, b), Offset(l, b), live)
    wire(Offset(l, b), Offset(l, size.height * 0.62f), live)
    wire(Offset(l, size.height * 0.40f), Offset(l, t), live)
    battery(Offset(l, size.height * 0.52f), vertical = true)
    bulb(Offset(x1, t), b1)
    bulb(Offset(x2, t), b2, removed = !closed)
}

private fun DrawScope.drawParallelCircuit(b1: Float, b2: Float, removed2: Boolean) {
    // 왼쪽 세로줄 중간에 건전지, 위·아래 가지에 전구 하나씩, 오른쪽 세로줄로 다시 모인다.
    val l = size.width * 0.14f
    val r = size.width * 0.86f
    val t = size.height * 0.20f
    val b = size.height * 0.80f
    val xm = size.width * 0.50f
    wire(Offset(l, t), Offset(xm - 40f, t), true)
    wire(Offset(xm + 40f, t), Offset(r, t), true)
    wire(Offset(l, b), Offset(xm - 40f, b), true)
    wire(Offset(xm + 40f, b), Offset(r, b), !removed2)
    wire(Offset(r, t), Offset(r, b), true)
    wire(Offset(l, t), Offset(l, size.height * 0.36f), true)
    wire(Offset(l, size.height * 0.64f), Offset(l, b), true)
    battery(Offset(l, size.height * 0.5f), vertical = true)
    bulb(Offset(xm, t - 8f), b1)
    bulb(Offset(xm, b - 8f), b2, removed = removed2)
}
