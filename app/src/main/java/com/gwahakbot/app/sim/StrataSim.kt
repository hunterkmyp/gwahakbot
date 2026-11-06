package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import com.gwahakbot.app.ui.EmojiText
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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

/** 쌓는 재료: 이름, 굳으면 되는 암석, 색 */
data class Sediment(val label: String, val rock: String, val color: Color)

val SEDIMENTS = listOf(
    Sediment("자갈", "역암", Color(0xFF9E9E9E)),
    Sediment("모래", "사암", Color(0xFFE6C98F)),
    Sediment("진흙", "이암", Color(0xFF6D4C41)),
)

const val MAX_LAYERS = 6

/** 지층에서는 아래층이 먼저(오래됨), 위층이 나중(새로움)에 쌓인다. 쌓은 차례(0부터)로 순서를 알려 준다. */
fun layerOrderText(count: Int): String = when {
    count == 0 -> "버튼을 눌러 퇴적물을 한 층씩 쌓아 봐요."
    count == 1 -> "첫 번째 층이에요. 가장 먼저 쌓인 층이라 가장 아래에 있어요."
    else -> "아래층이 먼저(오래전), 위층이 나중(최근)에 쌓였어요. 지금은 ${count}층이에요."
}

fun hardenText(types: List<Int>, fossils: Int): String {
    val rocks = types.distinct().joinToString("·") { SEDIMENTS[it].rock }
    return "눌려서 단단해졌어요! ${rocks}(퇴적암)이 됐어요." + if (fossils > 0) " 묻힌 생물은 돌 속에 화석으로 남아요." else ""
}

// 지층: 자갈·모래·진흙을 층층이 쌓고 생물을 묻은 뒤 눌러 굳히면 퇴적암·화석이 생긴다.
@Composable
fun StrataSim(fossilFocus: Boolean) {
    val layers = remember { mutableStateListOf<Int>() }
    val fossilAt = remember { mutableStateListOf<Int>() }
    var press by remember { mutableFloatStateOf(0f) }
    var pressKey by remember { mutableIntStateOf(0) }
    var hardened by remember { mutableStateOf(false) }
    val measurer = rememberTextMeasurer()
    LaunchedEffect(pressKey) {
        if (pressKey > 0) {
            press = 0f
            var last = -1L
            while (press < 1f) {
                withFrameNanos { now ->
                    if (last > 0) press = (press + (now - last) / 1_000_000_000f / 2f).coerceAtMost(1f)
                    last = now
                }
            }
            hardened = true
        }
    }
    Text(
        if (fossilFocus) "물속에 가라앉은 퇴적물 속에 죽은 생물이 묻히면 어떻게 될까요? 층을 쌓고 생물을 묻어 봐요."
        else "강이 나르던 자갈·모래·진흙이 바닥에 쌓여요. 한 층씩 쌓아 지층을 만들어 봐요.",
        style = MaterialTheme.typography.bodyLarge
    )
    Spacer(Modifier.height(6.dp))
    Canvas(Modifier.fillMaxWidth().height(190.dp)) {
        val boxW = size.width * 0.6f
        val left = (size.width - boxW) / 2f
        val bottom = size.height - 6.dp.toPx()
        val lh = (28f - 10f * press).dp.toPx()
        drawRect(Color(0xFFECEFF1), Offset(left, bottom - MAX_LAYERS * 28.dp.toPx()), Size(boxW, MAX_LAYERS * 28.dp.toPx()))
        layers.forEachIndexed { i, tp ->
            val y = bottom - lh * (i + 1)
            val s = SEDIMENTS[tp]
            drawRect(s.color, Offset(left, y), Size(boxW, lh))
            if (tp == 0) for (k in 0 until 6) drawCircle(Color(0xFF616161), 5.dp.toPx(), Offset(left + 18.dp.toPx() + k * (boxW - 36.dp.toPx()) / 5f, y + lh / 2f), style = Stroke(1.5f))
            if (tp == 1) for (k in 0 until 24) drawCircle(Color(0xFFD1A85F), 1.4.dp.toPx(), Offset(left + 6.dp.toPx() + (k * 37 % 100) / 100f * (boxW - 12.dp.toPx()), y + 4.dp.toPx() + (k * 53 % 100) / 100f * (lh - 8.dp.toPx())))
            if (i in fossilAt) {
                val c = Offset(left + boxW * 0.5f, y + lh / 2f)
                drawCircle(Color.White, 7.dp.toPx(), c); drawCircle(Color(0xFF455A64), 7.dp.toPx(), c, style = Stroke(1.5f)); drawCircle(Color(0xFF455A64), 3.dp.toPx(), c, style = Stroke(1.5f))
            }
            drawRect(Color(0x44000000), Offset(left, y), Size(boxW, lh), style = Stroke(1f))
        }
        val up = measurer.measure("나중에 쌓인 층(위)", TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 11.sp))
        drawText(up, topLeft = Offset(left + boxW + 8.dp.toPx(), bottom - MAX_LAYERS * 28.dp.toPx()))
        val dn = measurer.measure("먼저 쌓인 층(아래)", TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 11.sp))
        drawText(dn, topLeft = Offset(left + boxW + 8.dp.toPx(), bottom - 16.dp.toPx()))
    }
    Spacer(Modifier.height(4.dp))
    Text(
        when {
            hardened -> hardenText(layers.toList(), fossilAt.size)
            press > 0f -> "위에서 눌러요…"
            else -> layerOrderText(layers.size)
        },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    val canAdd = layers.size < MAX_LAYERS && pressKey == 0
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        SEDIMENTS.forEachIndexed { idx, s -> Button(enabled = canAdd, onClick = { layers.add(idx) }) { Text(s.label) } }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Button(enabled = layers.isNotEmpty() && pressKey == 0, onClick = { val top = layers.size - 1; if (top !in fossilAt) fossilAt.add(top) }) { EmojiText("🐚 생물 묻기") }
        Button(enabled = layers.size >= 2 && pressKey == 0, onClick = { pressKey += 1 }) { EmojiText("⬇️ 눌러 굳히기") }
        Button(onClick = { layers.clear(); fossilAt.clear(); press = 0f; pressKey = 0; hardened = false }) { Text("처음으로") }
    }
}
