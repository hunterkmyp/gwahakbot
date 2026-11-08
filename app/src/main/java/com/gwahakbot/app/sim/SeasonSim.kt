package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val SEASONS = listOf("봄", "여름", "가을", "겨울")

/** 우리나라 한낮 해의 높이(남중 고도, 도). 여름이 가장 높고 겨울이 가장 낮다. */
fun noonAltitude(season: Int): Int = intArrayOf(52, 76, 52, 29)[season]

/** 낮의 길이(시간). 여름이 가장 길고 겨울이 가장 짧다. */
fun dayHours(season: Int): Float = floatArrayOf(12.5f, 14.5f, 11.5f, 9.5f)[season]

// 계절과 해: 여름엔 해가 높고 낮이 길어 더워요.
@Composable
fun SeasonSim() {
    var s by remember { mutableIntStateOf(1) }
    val measurer = rememberTextMeasurer()
    Text("계절을 바꿔 가며 한낮의 해의 높이와 낮의 길이를 비교해 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    SceneImage("sim_n72", intArrayOf(4, 6, 4, 2)[s])
    Spacer(Modifier.height(8.dp))
    Text(
        "${SEASONS[s]}: 한낮 해의 높이 ${noonAltitude(s)}°, 낮의 길이 ${dayHours(s)}시간. " + when (s) {
            1 -> "해가 높고 낮이 길어서 가장 더워요."
            3 -> "해가 낮고 낮이 짧아서 가장 추워요."
            else -> "여름과 겨울의 중간이에요."
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SEASONS.forEachIndexed { i, n -> FilterChip(selected = s == i, onClick = { s = i }, label = { Text(n) }) }
    }
}
