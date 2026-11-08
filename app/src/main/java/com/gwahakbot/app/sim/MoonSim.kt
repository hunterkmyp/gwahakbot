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
    SceneImage("sim_n71", intArrayOf(1, 2, 3, 4, 5, 6, 6, 1)[step])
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
