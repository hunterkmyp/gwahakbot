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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** 광합성에 필요한 것: 빛·물·이산화 탄소. 없는 것의 이름들. */
fun photoMissing(light: Boolean, water: Boolean, co2: Boolean): List<String> =
    buildList { if (!light) add("빛"); if (!water) add("물"); if (!co2) add("이산화 탄소") }

fun photoText(light: Boolean, water: Boolean, co2: Boolean): String {
    val m = photoMissing(light, water, co2)
    return if (m.isEmpty()) "광합성이 일어났어요! 양분(녹말)이 만들어지고 산소가 나와요."
    else "광합성이 일어나지 않았어요. ${m.joinToString(", ")}이(가) 없었어요."
}

// 광합성: 빛·물·이산화 탄소를 켜고 꺼서 잎이 산소(기포)와 양분을 만드는지 본다.
@Composable
fun PhotosynthesisSim() {
    var light by remember { mutableStateOf(true) }
    var water by remember { mutableStateOf(true) }
    var co2 by remember { mutableStateOf(true) }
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
    val ok = light && water && co2
    Text("식물의 잎은 무엇으로 양분을 만들까요? 세 가지를 켜고 꺼 보며 확인해요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = light, onClick = { light = !light; runs = 0; t = 0f }, label = { EmojiText("☀️ 빛") })
        FilterChip(selected = water, onClick = { water = !water; runs = 0; t = 0f }, label = { EmojiText("💧 물") })
        FilterChip(selected = co2, onClick = { co2 = !co2; runs = 0; t = 0f }, label = { EmojiText("🫧 이산화 탄소") })
    }
    Spacer(Modifier.height(6.dp))
    Canvas(Modifier.fillMaxWidth().height(160.dp)) {
        drawRect(if (light) Color(0xFFFFF9C4) else Color(0xFF455A64), Offset(0f, 0f), Size(size.width, size.height))
        val cx = size.width / 2f
        drawRect(Color(0xFF6D4C41), Offset(cx - 3.dp.toPx(), size.height - 70.dp.toPx()), Size(6.dp.toPx(), 70.dp.toPx()))
        val leaf = Path().apply { moveTo(cx, size.height - 60.dp.toPx()); quadraticBezierTo(cx + 70.dp.toPx(), size.height - 120.dp.toPx(), cx + 80.dp.toPx(), size.height - 70.dp.toPx()); quadraticBezierTo(cx + 30.dp.toPx(), size.height - 50.dp.toPx(), cx, size.height - 60.dp.toPx()) }
        drawPath(leaf, if (runs > 0 && ok) Color(0xFF2E7D32) else Color(0xFF8BC34A))
        if (runs > 0 && ok) for (k in 0 until 6) drawCircle(Color(0xFFE3F2FD), 5.dp.toPx(), Offset(cx + 30.dp.toPx() + (k % 3) * 14.dp.toPx(), size.height - 90.dp.toPx() - t * (30 + k * 12).dp.toPx()))
    }
    Text(if (runs == 0) "버튼을 눌러 잎을 관찰해요." else if (t < 1f) "잎을 관찰하는 중…" else photoText(light, water, co2), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { EmojiText(if (runs == 0) "🔍 관찰하기" else "다시 보기") }
}
