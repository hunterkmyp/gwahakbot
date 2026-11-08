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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 컵 겉면에 맺힌 물방울의 양(0~1). 찬 컵([cold])은 빨리 많이 맺히고, 미지근한 컵은 거의 맺히지 않는다. */
fun dropAmount(t: Float, cold: Boolean): Float = if (cold) (t * 0.09f).coerceIn(0f, 1f) else (t * 0.004f).coerceIn(0f, 0.05f)

/** 컵 겉면 물방울 위치(0~1 좌표). 고정된 값이라 다시 그려도 같은 자리에 맺힌다. */
private val DROP_SPOTS: List<Triple<Float, Float, Float>> = List(26) { i ->
    val a = (i * 0.6180339f) % 1f
    val b = (i * 0.7548776f + 0.13f) % 1f
    Triple(a, b, (i / 26f))
}

// 응결: 얼음물 컵과 미지근한 물 컵을 나란히 두고 컵 겉면에 물방울이 맺히는 것을 본다.
@Composable
fun CondensationSim() {
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < 12f) {
                withFrameNanos { now ->
                    if (last > 0) t += (now - last) / 1_000_000_000f * 1.5f
                    last = now
                }
            }
        }
    }
    Text("공기 속에는 눈에 보이지 않는 수증기가 있어요. 얼음물 컵과 미지근한 물 컵 겉면은 어떻게 될까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    val coldAmt = if (runs == 0) 0f else dropAmount(t, true)
    val warmAmt = if (runs == 0) 0f else dropAmount(t, false)
    SceneImage("sim_n73", if (runs == 0) 2 else (2 + (coldAmt * 4).toInt()).coerceAtMost(6))
    Spacer(Modifier.height(8.dp))
    Text(
        when {
            runs == 0 -> "시작을 누르면 시간이 흘러요."
            coldAmt >= 0.8f -> "얼음물 컵에 물방울이 많이 맺혔어요! 공기 속 수증기가 찬 컵에 닿아 물로 변한 거예요 (응결). 컵 속의 물이 샌 게 아니에요."
            else -> "얼음물 컵 겉면에 물방울이 생기기 시작해요…"
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { Text(if (runs == 0) "시작" else "다시 해보기") }
}
