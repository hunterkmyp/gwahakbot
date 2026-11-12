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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

val RAINBOW_COLORS = listOf(0xFFE53935, 0xFFFB8C00, 0xFFFDD835, 0xFF43A047, 0xFF1E88E5, 0xFF3949AB, 0xFF8E24AA).map { Color(it) }
val RAINBOW_NAMES = listOf("빨강", "주황", "노랑", "초록", "파랑", "남색", "보라")

fun prismText(rainbow: Boolean): String =
    if (rainbow) "햇빛이 공기 속 물방울을 지나며 여러 색으로 나뉘어서 무지개가 보여요. 비가 그치고 해가 날 때 볼 수 있어요."
    else "흰 햇빛이 프리즘을 지나며 빨·주·노·초·파·남·보 일곱 색으로 나뉘었어요. 이것을 빛의 분산이라고 해요."

// 빛의 분산: 프리즘과 무지개 두 가지 모드. 시작하면 빛이 나뉘며 색이 퍼진다.
@Composable
fun PrismSim() {
    var rainbow by remember { mutableStateOf(false) }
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
    Text("햇빛은 하얗게 보이지만 여러 색이 섞여 있어요. 어떻게 나뉠까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = !rainbow, onClick = { rainbow = false; runs = 0; t = 0f }, label = { EmojiText("🔺 프리즘") })
        FilterChip(selected = rainbow, onClick = { rainbow = true; runs = 0; t = 0f }, label = { EmojiText("🌈 무지개") })
    }
    Spacer(Modifier.height(6.dp))
    SceneImage("sim_n36", if (runs == 0) 1 else sceneFrame(t))
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val a = if (runs == 0) 0f else t
        if (!rainbow) {
            drawRect(Color(0xFF263238), Offset(0f, 0f), Size(size.width, size.height))
            val px = size.width * 0.45f; val py = size.height / 2f
            drawLine(Color.White, Offset(0f, py + 10.dp.toPx()), Offset(px - 18.dp.toPx(), py + 4.dp.toPx()), 4.dp.toPx())
            val tri = Path().apply { moveTo(px, py - 40.dp.toPx()); lineTo(px - 36.dp.toPx(), py + 30.dp.toPx()); lineTo(px + 36.dp.toPx(), py + 30.dp.toPx()); close() }
            drawPath(tri, Color(0x99B3E5FC)); drawPath(tri, Color.White, style = Stroke(2.dp.toPx()))
            RAINBOW_COLORS.forEachIndexed { i, c ->
                val dy = (i - 3) * 14.dp.toPx() * a
                drawLine(c.copy(alpha = a), Offset(px + 22.dp.toPx(), py + 8.dp.toPx()), Offset(size.width, py + 8.dp.toPx() + dy * 2.2f), 3.dp.toPx())
            }
        } else {
            drawRect(Color(0xFF90CAF9), Offset(0f, 0f), Size(size.width, size.height))
            drawCircle(Color(0xFFFFEB3B), 16.dp.toPx(), Offset(size.width * 0.12f, 24.dp.toPx()))
            drawRect(Color(0xFF66BB6A), Offset(0f, size.height - 14.dp.toPx()), Size(size.width, 14.dp.toPx()))
            val cx = size.width * 0.62f; val base = size.height - 14.dp.toPx()
            RAINBOW_COLORS.forEachIndexed { i, c ->
                val r = (size.height * 0.85f - i * 7.dp.toPx())
                drawArc(c.copy(alpha = a), 180f, 180f * a, false, Offset(cx - r, base - r), Size(2 * r, 2 * r), style = Stroke(6.dp.toPx()))
            }
            for (k in 0 until 14) drawCircle(Color(0xFFE3F2FD), 3.dp.toPx(), Offset(size.width * 0.35f + (k * 29 % 100) / 100f * size.width * 0.55f, 30.dp.toPx() + (k * 47 % 100) / 100f * (size.height - 70.dp.toPx())))
        }
    }
    Text(if (runs == 0) "버튼을 눌러 봐요." else if (t < 1f) "빛이 나뉘어요…" else prismText(rainbow), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    if (runs > 0 && t >= 1f && !rainbow) Text(RAINBOW_NAMES.joinToString(" · "), style = MaterialTheme.typography.bodyMedium)
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { EmojiText(if (runs == 0) "☀️ 햇빛 비추기" else "다시 해보기") }
}
