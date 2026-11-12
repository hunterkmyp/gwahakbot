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
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class EchoPlace(val label: String, val hard: Boolean, val far: Boolean)

val ECHO_PLACES = listOf(
    EchoPlace("⛰️ 멀리 있는 산", true, true),
    EchoPlace("🧱 가까운 벽", true, false),
    EchoPlace("🛏️ 이불", false, true),
)

/** 소리가 단단한 면에 부딪혀 되돌아오고, 어느 정도 멀어야 따로 들려서 메아리가 된다. */
fun echoHeard(p: EchoPlace): Boolean = p.hard && p.far

fun echoText(p: EchoPlace): String = when {
    echoHeard(p) -> "소리가 단단하고 먼 곳에 부딪혀 되돌아왔어요(반사). 따로 들려서 메아리가 돼요!"
    p.hard -> "벽이 너무 가까워서 되돌아온 소리가 바로 섞여 따로 들리지 않아요."
    else -> "푹신한 이불은 소리를 흡수해서 되돌아오는 소리가 거의 없어요."
}

// 메아리: 소리를 질러 장소에 부딪혀 되돌아오는지 본다.
@Composable
fun EchoSim() {
    var sel by remember { mutableIntStateOf(0) }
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
    val p = ECHO_PLACES[sel]
    Text("\"야호!\" 소리를 지르면 어디서 메아리가 들릴까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ECHO_PLACES.forEachIndexed { i, e -> FilterChip(selected = sel == i, onClick = { sel = i; runs = 0; t = 0f }, label = { Text(e.label) }) }
    }
    Spacer(Modifier.height(6.dp))
    SceneImage("sim_n37", if (runs == 0) 1 else sceneFrame(t))
    Canvas(Modifier.fillMaxWidth().height(130.dp)) {
        val kidX = 30.dp.toPx(); val y = size.height / 2f
        val wallX = if (p.far) size.width - 24.dp.toPx() else size.width * 0.45f
        drawCircle(Color(0xFFFFCC80), 12.dp.toPx(), Offset(kidX, y))
        drawRect(if (p.hard) Color(0xFF757575) else Color(0xFFF8BBD0), Offset(wallX, 10.dp.toPx()), Size(14.dp.toPx(), size.height - 20.dp.toPx()))
        if (runs > 0) {
            val go = (t * 2f).coerceAtMost(1f)
            val back = ((t - 0.5f) * 2f).coerceIn(0f, 1f)
            val x1 = kidX + 14.dp.toPx() + (wallX - kidX - 14.dp.toPx()) * go
            for (k in 0..2) drawArc(Color(0xFF1E88E5).copy(alpha = 1f - go * 0.4f), -50f, 100f, false, Offset(x1 - (10 + k * 8).dp.toPx(), y - (10 + k * 8).dp.toPx()), Size((20 + k * 16).dp.toPx(), (20 + k * 16).dp.toPx()), style = Stroke(2.dp.toPx()))
            if (back > 0f && p.hard) {
                val x2 = wallX - (wallX - kidX - 14.dp.toPx()) * back
                val al = if (p.far) 0.9f else 0.4f
                for (k in 0..2) drawArc(Color(0xFFE53935).copy(alpha = al), 130f, 100f, false, Offset(x2 - (10 + k * 8).dp.toPx(), y - (10 + k * 8).dp.toPx()), Size((20 + k * 16).dp.toPx(), (20 + k * 16).dp.toPx()), style = Stroke(2.dp.toPx()))
            }
        }
    }
    Text(if (runs == 0) "버튼을 눌러 소리쳐 봐요." else if (t < 1f) "소리가 퍼져 나가요…" else echoText(p), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { com.gwahakbot.app.ui.EmojiText(if (runs == 0) "📣 야호!" else "다시 외치기") }
}
