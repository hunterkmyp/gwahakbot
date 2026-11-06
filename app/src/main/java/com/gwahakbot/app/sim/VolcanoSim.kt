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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.sin

/** 땅을 이만큼 흔들면(마그마가 차올라) 화산이 터진다. */
const val SHAKES_TO_ERUPT = 3

fun magmaLevel(shakes: Int): Float = (shakes.coerceIn(0, SHAKES_TO_ERUPT) / SHAKES_TO_ERUPT.toFloat())

fun volcanoText(shakes: Int, erupted: Boolean, cool: Float): String = when {
    !erupted && shakes == 0 -> "땅속 마그마가 가만히 있어요. 마그마를 밀어 올려 볼까요?"
    !erupted -> "마그마가 위로 차오르면서 땅이 흔들려요… (${shakes}/$SHAKES_TO_ERUPT)"
    cool < 0.3f -> "펑! 뜨거운 마그마가 용암이 되어 화산재와 함께 분출해요!"
    cool < 1f -> "용암이 식어 가요…"
    else -> "용암이 식어 단단한 바위(화성암)가 됐어요. 마그마가 식어 굳은 암석이 화성암이에요."
}

// 화산: 땅을 흔들면 마그마가 올라와 분출하고, 식으면 화성암이 된다.
@Composable
fun VolcanoSim() {
    var shakes by remember { mutableIntStateOf(0) }
    var et by remember { mutableFloatStateOf(0f) }
    var cool by remember { mutableFloatStateOf(0f) }
    var shakeKey by remember { mutableIntStateOf(0) }
    var shakeT by remember { mutableFloatStateOf(1f) }
    var coolKey by remember { mutableIntStateOf(0) }
    val erupted = shakes >= SHAKES_TO_ERUPT
    LaunchedEffect(shakeKey) {
        if (shakeKey > 0) {
            shakeT = 0f
            var last = -1L
            while (shakeT < 1f) {
                withFrameNanos { now ->
                    if (last > 0) shakeT = (shakeT + (now - last) / 1_000_000_000f / 0.8f).coerceAtMost(1f)
                    last = now
                }
            }
            if (shakes >= SHAKES_TO_ERUPT) {
                et = 0f
                last = -1L
                while (et < 1f) {
                    withFrameNanos { now ->
                        if (last > 0) et = (et + (now - last) / 1_000_000_000f / 3f).coerceAtMost(1f)
                        last = now
                    }
                }
            }
        }
    }
    LaunchedEffect(coolKey) {
        if (coolKey > 0) {
            cool = 0f
            var last = -1L
            while (cool < 1f) {
                withFrameNanos { now ->
                    if (last > 0) cool = (cool + (now - last) / 1_000_000_000f / 3f).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    Text("화산 아래 땅속에는 뜨거운 마그마가 있어요. 마그마가 차오르면 어떻게 될까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Canvas(Modifier.fillMaxWidth().height(210.dp)) {
        val cx = size.width / 2f
        val baseY = size.height - 20.dp.toPx()
        val shakeX = if (shakeT < 1f) 5.dp.toPx() * sin(shakeT * 40f) * (1f - shakeT) else 0f
        drawRect(Color(0xFF6D4C41), Offset(0f, baseY), androidx.compose.ui.geometry.Size(size.width, 20.dp.toPx()))
        val topY = baseY - 120.dp.toPx()
        val halfBase = 110.dp.toPx(); val halfTop = 22.dp.toPx()
        val mountain = Path().apply {
            moveTo(cx - halfBase + shakeX, baseY); lineTo(cx - halfTop + shakeX, topY); lineTo(cx + halfTop + shakeX, topY); lineTo(cx + halfBase + shakeX, baseY); close()
        }
        drawPath(mountain, Color(0xFF8D6E63))
        // 땅속 마그마(관): 흔들수록 차오름
        val lvl = if (erupted) 1f else magmaLevel(shakes)
        val magmaColor = lerp(Color(0xFFFF7043), Color(0xFF455A64), cool)
        val pipeColor = lerp(Color(0xFFE64A19), Color(0xFF455A64), cool)
        val pipeTop = baseY - 105.dp.toPx() * (0.15f + 0.85f * lvl)
        drawRect(pipeColor, Offset(cx - 12.dp.toPx() + shakeX, pipeTop), androidx.compose.ui.geometry.Size(24.dp.toPx(), baseY - pipeTop))
        drawCircle(lerp(Color(0xFFBF360C), Color(0xFF455A64), cool), 24.dp.toPx(), Offset(cx + shakeX, baseY))
        if (erupted && et > 0f) {
            // 분출: 용암 덩어리가 포물선으로 튀고, 화산재 구름이 올라감
            for (k in 0 until 16) {
                val ang = (-90f + (((k * 37) % 61) - 30)) * (Math.PI.toFloat() / 180f)
                val sp = 70f + ((k * 53) % 40)
                val tt = (et * 1.6f).coerceAtMost(1.6f)
                val x = cx + (kotlin.math.cos(ang) * sp * tt).dp.toPx()
                val y = topY + (kotlin.math.sin(ang) * sp * tt + 60f * tt * tt).dp.toPx()
                if (y < baseY) drawCircle(magmaColor.copy(alpha = 1f - 0.3f * et), 5.dp.toPx(), Offset(x, y))
            }
            for (k in 0 until 6) {
                val gx = cx + (((k * 29) % 50) - 25).dp.toPx()
                val gy = topY - (20 + 90 * et).dp.toPx() - (k * 8).dp.toPx()
                drawCircle(Color(0xFF78909C).copy(alpha = 0.55f * (1f - 0.3f * et)), (14 + 6 * et).dp.toPx(), Offset(gx, gy))
            }
            // 흘러내리는 용암
            val flow = 100.dp.toPx() * et
            val left = Path().apply { moveTo(cx - halfTop, topY); lineTo(cx - halfTop - 12.dp.toPx(), topY); lineTo(cx - halfTop - 12.dp.toPx() - flow * 0.55f, topY + flow); lineTo(cx - halfTop - flow * 0.55f, topY + flow); close() }
            val right = Path().apply { moveTo(cx + halfTop, topY); lineTo(cx + halfTop + 12.dp.toPx(), topY); lineTo(cx + halfTop + 12.dp.toPx() + flow * 0.55f, topY + flow); lineTo(cx + halfTop + flow * 0.55f, topY + flow); close() }
            drawPath(left, magmaColor); drawPath(right, magmaColor)
        }
    }
    Spacer(Modifier.height(4.dp))
    Text(volcanoText(shakes, erupted && et > 0f, cool), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!erupted) Button(onClick = { shakes += 1; shakeKey += 1 }) { EmojiText("🌋 마그마 밀어 올리기") }
        else if (et >= 1f && cool == 0f) Button(onClick = { coolKey += 1 }) { EmojiText("❄️ 식히기") }
        Button(onClick = { shakes = 0; et = 0f; cool = 0f; shakeKey = 0; coolKey = 0; shakeT = 1f }) { Text("처음으로") }
    }
}

// 화산 모형: 밀가루 반죽 화산에 베이킹소다를 넣고 식초를 부으면 거품이 분출한다.
@Composable
fun VolcanoModelSim() {
    var step by remember { mutableIntStateOf(0) }
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(step) {
        if (step == 2) {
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
    Text("밀가루 반죽으로 화산 모양을 만들었어요. 베이킹소다를 넣고 식초를 부으면?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Canvas(Modifier.fillMaxWidth().height(190.dp)) {
        val cx = size.width / 2f
        val baseY = size.height - 15.dp.toPx()
        val topY = baseY - 80.dp.toPx()
        val cone = Path().apply { moveTo(cx - 80.dp.toPx(), baseY); lineTo(cx - 18.dp.toPx(), topY); lineTo(cx + 18.dp.toPx(), topY); lineTo(cx + 80.dp.toPx(), baseY); close() }
        drawPath(cone, Color(0xFFD7B377))
        if (step >= 1) drawCircle(Color.White, 9.dp.toPx(), Offset(cx, topY + 4.dp.toPx()))
        if (step >= 2) {
            for (k in 0 until 18) {
                val ang = (-90f + (((k * 41) % 71) - 35)) * (Math.PI.toFloat() / 180f)
                val sp = 40f + ((k * 29) % 40)
                val tt = (t * 1.5f).coerceAtMost(1.5f)
                val x = cx + (kotlin.math.cos(ang) * sp * tt).dp.toPx()
                val y = topY + (kotlin.math.sin(ang) * sp * tt + 45f * tt * tt).dp.toPx()
                if (y < baseY) drawCircle(Color(0xFFFFCDD2), 6.dp.toPx(), Offset(x, y))
            }
            drawCircle(Color(0xFFFFCDD2), (14 + 20 * t).dp.toPx(), Offset(cx, topY))
        }
    }
    Spacer(Modifier.height(4.dp))
    Text(
        when (step) { 0 -> "먼저 베이킹소다를 넣어요."; 1 -> "이제 식초를 부어요."; else -> if (t < 1f) "거품이 부글부글 솟아올라요!" else "베이킹소다와 식초가 만나 가스(이산화 탄소)가 생겨 거품이 분출했어요. 진짜 화산은 땅속 가스와 마그마가 분출해요." },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (step == 0) Button(onClick = { step = 1 }) { EmojiText("🥄 베이킹소다 넣기") }
        if (step == 1) Button(onClick = { step = 2 }) { EmojiText("🧴 식초 붓기") }
        if (step == 2) Button(onClick = { step = 0; t = 0f }) { Text("다시 해보기") }
    }
}
