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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 밤새 풀잎 온도: 맑고 바람이 약하면 많이 식고, 흐리거나 바람이 세면 덜 식는다. 겨울은 전체가 더 춥다. */
fun leafNightTemp(clearCalm: Boolean, winter: Boolean): Int = (if (winter) -4 else 12) - (if (clearCalm) 6 else 0) + (if (!clearCalm && !winter) 2 else 0) + (if (!clearCalm && winter) 4 else 0)

/** "none", "dew"(이슬), "frost"(서리). 이슬점은 8 ℃로 단순화. */
fun dewKind(clearCalm: Boolean, winter: Boolean): String {
    val t = leafNightTemp(clearCalm, winter)
    return when {
        t > 8 -> "none"
        t <= 0 -> "frost"
        else -> "dew"
    }
}

fun dewText(clearCalm: Boolean, winter: Boolean): String = when (dewKind(clearCalm, winter)) {
    "dew" -> "풀잎이 차갑게 식어서 공기 속 수증기가 물방울로 변했어요. 이게 이슬이에요(응결)."
    "frost" -> "풀잎이 0 ℃ 아래로 식어서 수증기가 바로 하얀 얼음 알갱이가 됐어요. 이게 서리예요."
    else -> "풀잎이 충분히 식지 않아서 물방울이 거의 맺히지 않았어요. 이슬은 맑고 바람이 약한 밤에 잘 생겨요."
}

// 이슬·서리: 밤새 풀잎이 식으면 공기 속 수증기가 물방울(이슬)이나 얼음(서리)으로 변한다.
@Composable
fun DewSim() {
    var clear by remember { mutableStateOf(true) }
    var winter by remember { mutableStateOf(false) }
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < 1f) {
                withFrameNanos { now ->
                    if (last > 0) t = (t + (now - last) / 1_000_000_000f / 4f).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    val kind = dewKind(clear, winter)
    val target = leafNightTemp(clear, winter)
    val startT = if (winter) 5 else 18
    val cur = if (runs == 0) startT else (startT + (target - startT) * t).toInt()
    Text("풀잎 위에서 밤새 무슨 일이 생길까요? 날씨와 계절을 골라 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = clear, onClick = { clear = true; runs = 0; t = 0f }, label = { EmojiText("🌙 맑고 바람 약한 밤") })
        FilterChip(selected = !clear, onClick = { clear = false; runs = 0; t = 0f }, label = { EmojiText("🌃 흐리거나 바람 센 밤") })
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = !winter, onClick = { winter = false; runs = 0; t = 0f }, label = { EmojiText("🌿 봄·가을") })
        FilterChip(selected = winter, onClick = { winter = true; runs = 0; t = 0f }, label = { EmojiText("❄️ 추운 겨울") })
    }
    Spacer(Modifier.height(6.dp))
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val night = if (runs == 0) 0f else t
        drawRect(Color(0xFF263238).copy(alpha = 0.2f + 0.6f * night), Offset(0f, 0f), androidx.compose.ui.geometry.Size(size.width, size.height))
        if (clear) drawCircle(Color(0xFFFFF59D), 12.dp.toPx(), Offset(size.width * 0.8f, 30.dp.toPx()))
        else { drawCircle(Color(0xFFB0BEC5), 16.dp.toPx(), Offset(size.width * 0.72f, 30.dp.toPx())); drawCircle(Color(0xFFB0BEC5), 20.dp.toPx(), Offset(size.width * 0.82f, 34.dp.toPx())) }
        // 풀잎
        val bx = size.width * 0.3f; val by = size.height - 20.dp.toPx()
        val leaf = Path().apply { moveTo(bx, by); quadraticBezierTo(bx + size.width * 0.2f, by - 110.dp.toPx(), bx + size.width * 0.4f, by - 30.dp.toPx()); quadraticBezierTo(bx + size.width * 0.2f, by - 70.dp.toPx(), bx, by) }
        drawPath(leaf, Color(0xFF43A047))
        if (runs > 0 && kind != "none") {
            for (k in 0 until 14) {
                val f = 0.08f + k * 0.065f
                val x = bx + size.width * 0.4f * f + 2.dp.toPx()
                val y = by - (110.dp.toPx() * 2f * f * (1f - f)) - 6.dp.toPx()
                val a = (t * 1.5f - f * 0.4f).coerceIn(0f, 1f)
                if (kind == "dew") drawCircle(Color(0xFFB3E5FC).copy(alpha = a), 4.dp.toPx(), Offset(x, y))
                else drawCircle(Color.White.copy(alpha = a), 3.5.dp.toPx(), Offset(x, y))
            }
        }
        val tl = measurer.measure("풀잎 온도 $cur ℃", TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White))
        drawText(tl, topLeft = Offset(10.dp.toPx(), 10.dp.toPx()))
    }
    Spacer(Modifier.height(4.dp))
    Text(
        when { runs == 0 -> "버튼을 누르면 밤이 지나가요."; t < 1f -> "밤이 깊어 가요… 풀잎이 식어요."; else -> dewText(clear, winter) },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { EmojiText(if (runs == 0) "🌙 밤 보내기" else "다시 해보기") }
}
