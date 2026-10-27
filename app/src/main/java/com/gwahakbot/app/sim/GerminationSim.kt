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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.ceil

/** 문제 글에서 (심은 씨앗 수, 싹이 튼 수)를 읽는다. 읽을 수 없거나 말이 안 되면 null. */
fun parseGermination(text: String): Pair<Int, Int>? {
    val planted = Regex("""씨앗\s*(\d+)\s*개""").find(text)?.groupValues?.get(1)?.toIntOrNull() ?: return null
    val sprouted = Regex("""(\d+)\s*개가\s*싹""").find(text)?.groupValues?.get(1)?.toIntOrNull() ?: return null
    if (planted <= 0 || sprouted < 0 || sprouted > planted || planted > 100) return null
    return planted to sprouted
}

/** 싹이 튼 비율(%)을 글자로. 딱 떨어지면 정수, 아니면 소수 한 자리. */
fun germinationPercentText(planted: Int, sprouted: Int): String {
    val v = sprouted * 100.0 / planted
    return if ((sprouted * 100) % planted == 0) (sprouted * 100 / planted).toString() else "%.1f".format(v)
}

// 발아율: 심은 씨앗 중 싹이 튼 씨앗을 세어 비율(%)을 구한다.
@Composable
fun GerminationSim(planted: Int, sprouted: Int) {
    var p by remember(planted, sprouted) { mutableFloatStateOf(0f) }
    var runs by remember(planted, sprouted) { mutableIntStateOf(0) }
    LaunchedEffect(runs) {
        if (runs > 0) {
            p = 0f
            var last = -1L
            while (p < 1f) {
                withFrameNanos { now ->
                    if (last > 0) p = (p + (now - last) / 1_000_000_000f / 3.5f).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    Text("씨앗 ${planted}개를 심고 며칠 기다렸어요. 싹이 튼 씨앗은 몇 개일까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    val cols = 10
    val rows = ceil(planted / cols.toFloat()).toInt()
    val shown = (sprouted * p).toInt()
    Canvas(Modifier.fillMaxWidth().height((rows * 28 + 12).dp)) {
        val cell = size.width / cols
        for (i in 0 until planted) {
            val cx = cell * (i % cols) + cell / 2f
            val cy = 6.dp.toPx() + 28.dp.toPx() * (i / cols) + 14.dp.toPx()
            drawCircle(Color(0xFF8D6E63), 8.dp.toPx(), Offset(cx, cy + 4.dp.toPx()))
            if (i < shown) {
                drawLine(Color(0xFF43A047), Offset(cx, cy + 2.dp.toPx()), Offset(cx, cy - 8.dp.toPx()), 3.dp.toPx())
                drawCircle(Color(0xFF66BB6A), 5.dp.toPx(), Offset(cx - 4.dp.toPx(), cy - 9.dp.toPx()))
                drawCircle(Color(0xFF66BB6A), 5.dp.toPx(), Offset(cx + 4.dp.toPx(), cy - 9.dp.toPx()))
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    Text(
        if (runs == 0) "시작을 누르면 씨앗이 싹을 틔워요."
        else "싹이 튼 씨앗: ${shown}개 / 심은 씨앗: ${planted}개",
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    if (p >= 1f && runs > 0) {
        Spacer(Modifier.height(6.dp))
        Text(
            "싹이 튼 비율(%) = 싹이 튼 씨앗 ÷ 심은 씨앗 × 100\n= $sprouted ÷ $planted × 100 = ${germinationPercentText(planted, sprouted)} %",
            style = MaterialTheme.typography.bodyLarge
        )
    }
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { Text(if (runs == 0) "며칠 기다리기" else "다시 해보기") }
}
