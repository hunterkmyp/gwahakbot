package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.random.Random
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

fun filingsText(): String = "철가루가 자석의 양 끝(극)으로 모이고, 두 극 사이에 곡선 무늬를 만들었어요. 자석의 힘은 양 끝(극)에서 가장 세요."

// 막대자석 철가루 무늬: 종이를 덮고 철가루를 뿌리면 극 주위로 모이는 곡선이 보인다.
@Composable
fun FilingsSim() {
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < 1f) {
                withFrameNanos { now ->
                    if (last > 0) t = (t + (now - last) / 1_000_000_000f / 2.5f).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    Text("막대자석 위에 종이를 덮고 철가루를 뿌리면 어떤 모양이 될까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    SceneImage("sim_n38", if (runs == 0) 1 else sceneFrame(t))
    Text(if (runs == 0) "버튼을 눌러 철가루를 뿌려요." else if (t < 1f) "철가루가 움직여요…" else filingsText(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { com.gwahakbot.app.ui.EmojiText(if (runs == 0) "🧲 철가루 뿌리기" else "다시 해보기") }
}
