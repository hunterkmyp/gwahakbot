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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min

/** 물 100 mL에 더 이상 녹지 않기 전까지 녹는 스푼 수. 소금은 온도에 별로 영향이 없고, 설탕은 따뜻할수록 더 많이 녹는다. */
fun saturationLimit(sugar: Boolean, warm: Boolean): Int = if (!sugar) 6 else if (warm) 12 else 8

/** [spoons]번 넣었을 때 (녹은 스푼 수, 남은(가라앉은) 스푼 수). */
fun dissolvedSpoons(spoons: Int, limit: Int): Pair<Int, Int> = min(spoons, limit) to max(0, spoons - limit)

// 포화: 물 100 mL에 스푼으로 계속 넣으면 어느 순간부터 더 이상 녹지 않고 가라앉는다.
@Composable
fun SaturationSim() {
    var sugar by remember { mutableStateOf(false) }
    var warm by remember { mutableStateOf(false) }
    var spoons by remember { mutableIntStateOf(0) }
    val limit = saturationLimit(sugar, warm)
    val (dissolved, leftover) = dissolvedSpoons(spoons, limit)
    Text("물 100 mL에 ${if (sugar) "설탕" else "소금"}을 한 스푼씩 넣고 저어 봐요. 계속 녹을까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = !sugar, onClick = { sugar = false; spoons = 0 }, label = { EmojiText("🧂 소금") })
        FilterChip(selected = sugar, onClick = { sugar = true; spoons = 0 }, label = { EmojiText("🍬 설탕") })
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = !warm, onClick = { warm = false; spoons = 0 }, label = { EmojiText("🧊 찬물") })
        FilterChip(selected = warm, onClick = { warm = true; spoons = 0 }, label = { EmojiText("♨️ 따뜻한 물") })
    }
    Spacer(Modifier.height(6.dp))
    SceneImage("sim_n56", (1 + spoons).coerceAtMost(6))
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val cx = size.width / 2f
        val w = 120.dp.toPx()
        val top = 10.dp.toPx()
        val h = 140.dp.toPx()
        val alpha = 0.35f + 0.04f * dissolved
        drawRect(Color(0xFF81D4FA).copy(alpha = min(alpha, 0.8f)), Offset(cx - w / 2f, top + 30.dp.toPx()), Size(w, h - 30.dp.toPx()))
        // 가라앉은 가루
        val pile = (min(leftover, 6) * 8 + 4).dp.toPx()
        if (leftover > 0) drawRect(Color(0xFFFFF8E1), Offset(cx - w / 2f + 4.dp.toPx(), top + h - pile - 2.dp.toPx()), Size(w - 8.dp.toPx(), pile))
        if (leftover > 0) drawRect(Color(0xAA000000), Offset(cx - w / 2f + 4.dp.toPx(), top + h - pile - 2.dp.toPx()), Size(w - 8.dp.toPx(), pile), style = Stroke(1f))
        drawRoundRect(Color(0xFF546E7A), Offset(cx - w / 2f, top), Size(w, h), CornerRadius(8.dp.toPx()), style = Stroke(3.dp.toPx()))
    }
    Spacer(Modifier.height(4.dp))
    Text(
        when {
            spoons == 0 -> "버튼을 눌러 한 스푼씩 넣어 봐요."
            leftover == 0 -> "${spoons}스푼째: 모두 녹았어요."
            else -> "${spoons}스푼째: 더 이상 녹지 않고 바닥에 가라앉아요! 이런 상태를 '포화 상태'라고 해요. (이 물에는 약 ${limit}스푼까지 녹았어요)"
        },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { if (spoons < limit + 4) spoons += 1 }) { EmojiText("🥄 한 스푼 넣기") }
        Button(onClick = { spoons = 0 }) { Text("처음으로") }
    }
}
