package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import com.gwahakbot.app.ui.EmojiText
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** 구름이 생기려면 수증기가 식으면서 달라붙을 작은 먼지 알갱이가 있어야 한다. */
fun cloudForms(dust: Boolean, cooled: Boolean): Boolean = dust && cooled

fun cloudResult(dust: Boolean): String =
    if (dust) "병 속에 하얀 구름이 생겼어요! 수증기가 먼지에 달라붙어 작은 물방울이 된 거예요. 이 물방울이 모여 커지면 비가 돼요."
    else "아무것도 안 보여요. 수증기는 눈에 보이지 않고, 달라붙을 먼지가 없어서 물방울이 생기지 않았어요."

// 구름 만들기: 따뜻한 물이 든 병에 먼지(연기)를 넣고 공기를 빼 차갑게 하면 구름이 생긴다.
@Composable
fun CloudSim() {
    var dust by remember { mutableStateOf(true) }
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < 1f) {
                withFrameNanos { now ->
                    if (last > 0) t = (t + (now - last) / 1_000_000_000f / 3f).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    Text("따뜻한 물이 든 병이에요. 병 속 공기를 빼서 차갑게 하면 구름이 생길까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = !dust, onClick = { dust = false; runs = 0; t = 0f }, label = { Text("수증기만") })
        FilterChip(selected = dust, onClick = { dust = true; runs = 0; t = 0f }, label = { Text("수증기 + 먼지(연기)") })
    }
    Spacer(Modifier.height(6.dp))
    SceneImage("sim_n78", if (runs == 0) 1 else if (!dust) 2 else (2 + (t * 4).toInt()).coerceAtMost(6))
    Spacer(Modifier.height(4.dp))
    Text(
        when { runs == 0 -> "버튼을 누르면 병 뚜껑을 위로 당겨 공기를 빼요."; t < 1f -> "병 속이 차가워지는 중…"; else -> cloudResult(dust) },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { EmojiText(if (runs == 0) "🫙 공기 빼기" else "다시 해보기") }
}
