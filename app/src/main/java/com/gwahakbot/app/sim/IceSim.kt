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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 얼음이 1초에 녹는 비율. 열을 많이 받는 쪽([fast])이 빨리 녹는다. */
fun iceRate(pair: IcePair, fast: Boolean): Float = when (pair) {
    IcePair.SUN_SHADE -> if (fast) 0.11f else 0.05f
    IcePair.METAL_PAPER -> if (fast) 0.12f else 0.05f
    IcePair.SALT -> if (fast) 0.13f else 0.06f
    IcePair.HAND_PLATE -> if (fast) 0.12f else 0.06f
}

/** t초 뒤 남은 얼음의 크기(1=처음, 0=다 녹음). */
fun iceLeft(t: Float, rate: Float): Float = (1f - rate * t).coerceIn(0f, 1f)

fun icePairLabels(pair: IcePair): Pair<String, String> = when (pair) {
    IcePair.SUN_SHADE -> "☀ 햇볕" to "☁ 그늘"
    IcePair.METAL_PAPER -> "🥫 알루미늄 컵" to "🥤 종이컵"
    IcePair.SALT -> "🧂 소금 뿌림" to "그냥 얼음"
    IcePair.HAND_PLATE -> "✋ 손 위" to "🍽 접시 위"
}

// 얼음 녹이기: 똑같은 얼음 두 개를 서로 다른 곳에 두고 어느 쪽이 먼저 녹는지 본다.
@Composable
fun IceSim(pair: IcePair) {
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    val labels = icePairLabels(pair)
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < 18f) {
                withFrameNanos { now ->
                    if (last > 0) t += (now - last) / 1_000_000_000f * 1.8f
                    last = now
                }
            }
        }
    }
    Text("똑같은 얼음 두 개를 서로 다른 곳에 두었어요. 어느 얼음이 더 빨리 녹을까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    val leftLeft = if (runs == 0) 1f else iceLeft(t, iceRate(pair, true))
    val rightLeft = if (runs == 0) 1f else iceLeft(t, iceRate(pair, false))
    Canvas(Modifier.fillMaxWidth().height(190.dp)) {
        val colW = size.width / 2f
        listOf(leftLeft to labels.first, rightLeft to labels.second).forEachIndexed { i, (left, label) ->
            val cx = colW * i + colW / 2f
            val floorY = size.height - 44.dp.toPx()
            drawRoundRect(Color(0xFFB0BEC5), Offset(cx - 60.dp.toPx(), floorY), Size(120.dp.toPx(), 8.dp.toPx()), CornerRadius(3.dp.toPx()))
            // 녹은 물
            val puddle = (1f - left) * 54.dp.toPx()
            if (puddle > 0.5f) drawOval(Color(0xFF81D4FA), Offset(cx - puddle, floorY - 6.dp.toPx()), Size(puddle * 2, 12.dp.toPx()))
            // 얼음
            val side = 60.dp.toPx() * left
            if (left > 0f) drawRoundRect(Color(0xCCB3E5FC), Offset(cx - side / 2f, floorY - side), Size(side, side), CornerRadius(6.dp.toPx()))
            val tr = measurer.measure(label, TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 13.sp))
            drawText(tr, topLeft = Offset(cx - tr.size.width / 2f, size.height - tr.size.height.toFloat()))
        }
    }
    Spacer(Modifier.height(8.dp))
    val firstDone = runs > 0 && leftLeft <= 0f
    Text(
        when {
            runs == 0 -> "시작을 누르면 시간이 흘러요."
            firstDone -> "${labels.first}의 얼음이 먼저 다 녹았어요. 열을 더 많이 받을수록 얼음이 빨리 녹아요."
            else -> "얼음이 열을 받아 점점 물로 변해요 (융해)…"
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { Text(if (runs == 0) "시작" else "다시 해보기") }
}
