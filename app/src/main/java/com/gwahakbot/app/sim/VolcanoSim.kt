package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import com.gwahakbot.app.ui.EmojiText
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.draw.clip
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
    // 제미나이로 그린 장면 6장: 평온 → 마그마 상승 → 분출 시작 → 대분출 → 식는 중 → 굳은 화성암
    val frame = when {
        !erupted -> if (shakes == 0) 1 else 2
        et <= 0f -> 2
        cool >= 1f -> 6
        cool > 0f -> 5
        et < 0.25f -> 3
        else -> 4
    }
    val shakeX = if (shakeT < 1f) (5f * sin(shakeT * 40f) * (1f - shakeT)).dp else 0.dp
    androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth(), contentAlignment = androidx.compose.ui.Alignment.Center) {
    androidx.compose.animation.Crossfade(targetState = frame, animationSpec = androidx.compose.animation.core.tween(450), label = "volcano") { f ->
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(
                when (f) { 1 -> com.gwahakbot.app.R.drawable.sim_volcano_1; 2 -> com.gwahakbot.app.R.drawable.sim_volcano_2; 3 -> com.gwahakbot.app.R.drawable.sim_volcano_3; 4 -> com.gwahakbot.app.R.drawable.sim_volcano_4; 5 -> com.gwahakbot.app.R.drawable.sim_volcano_5; else -> com.gwahakbot.app.R.drawable.sim_volcano_6 }
            ),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            modifier = Modifier.height(280.dp).aspectRatio(1f).clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp)).offset(x = shakeX)
        )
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
    // 제미나이로 그린 장면 6장: 빈 화산 → 베이킹소다 → 식초 붓기 → 거품 → 큰 분출 → 흘러내림
    val frame = when {
        step == 0 -> 1
        step == 1 -> 2
        t < 0.12f -> 3
        t < 0.4f -> 4
        t < 1f -> 5
        else -> 6
    }
    androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth(), contentAlignment = androidx.compose.ui.Alignment.Center) {
    androidx.compose.animation.Crossfade(targetState = frame, animationSpec = androidx.compose.animation.core.tween(400), label = "volcmodel") { f ->
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(
                when (f) { 1 -> com.gwahakbot.app.R.drawable.sim_volcmodel_1; 2 -> com.gwahakbot.app.R.drawable.sim_volcmodel_2; 3 -> com.gwahakbot.app.R.drawable.sim_volcmodel_3; 4 -> com.gwahakbot.app.R.drawable.sim_volcmodel_4; 5 -> com.gwahakbot.app.R.drawable.sim_volcmodel_5; else -> com.gwahakbot.app.R.drawable.sim_volcmodel_6 }
            ),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            modifier = Modifier.height(280.dp).aspectRatio(1f).clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
        )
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
