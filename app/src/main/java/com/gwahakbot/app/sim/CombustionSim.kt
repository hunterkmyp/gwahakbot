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

/** 불이 붙으려면 탈 물질·산소·발화점 이상의 온도 세 가지가 모두 있어야 한다. 없는 것의 이름을 돌려준다. */
fun burnMissing(fuel: Boolean, oxygen: Boolean, heat: Boolean): List<String> =
    buildList { if (!fuel) add("탈 물질"); if (!oxygen) add("산소"); if (!heat) add("발화점 이상의 온도") }

fun burnText(fuel: Boolean, oxygen: Boolean, heat: Boolean): String {
    val m = burnMissing(fuel, oxygen, heat)
    return if (m.isEmpty()) "불이 탔어요! 탈 물질·산소·발화점 이상의 온도가 모두 있었어요(연소)."
    else "불이 붙지 않아요(또는 꺼져요). ${m.joinToString(", ")}이(가) 없어요. 불을 끄려면 이 중 하나를 없애면 돼요."
}

fun extinguishHint(fuel: Boolean, oxygen: Boolean, heat: Boolean): String = when {
    !fuel && oxygen && heat -> "탈 물질을 치웠어요."
    fuel && !oxygen && heat -> "담요로 덮어 산소를 막았어요."
    fuel && oxygen && !heat -> "물을 뿌려 온도를 낮췄어요."
    else -> ""
}

// 연소의 조건: 세 가지를 켜고 꺼 가며 촛불이 타는지 본다. 하나라도 없으면 꺼진다.
@Composable
fun CombustionSim() {
    var fuel by remember { mutableStateOf(true) }
    var oxygen by remember { mutableStateOf(true) }
    var heat by remember { mutableStateOf(true) }
    var shown by remember { mutableStateOf(false) }
    val burning = fuel && oxygen && heat
    Text("불이 타려면 무엇이 필요할까요? 세 가지를 켜고 꺼 보며 \"불 붙이기\"를 눌러 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = fuel, onClick = { fuel = !fuel; shown = false }, label = { EmojiText("🕯️ 탈 물질") })
        FilterChip(selected = oxygen, onClick = { oxygen = !oxygen; shown = false }, label = { EmojiText("💨 산소") })
        FilterChip(selected = heat, onClick = { heat = !heat; shown = false }, label = { EmojiText("🌶 높은 온도") })
    }
    Spacer(Modifier.height(6.dp))
    SceneImage("sim_n60", if (!shown) 1 else if (fuel && oxygen && heat) 6 else if (!oxygen) 3 else 4)
    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        val cx = size.width / 2f
        val base = size.height - 10.dp.toPx()
        if (fuel) drawRect(Color(0xFFFFF3E0), Offset(cx - 12.dp.toPx(), base - 60.dp.toPx()), Size(24.dp.toPx(), 60.dp.toPx()))
        if (fuel) drawLine(Color(0xFF424242), Offset(cx, base - 60.dp.toPx()), Offset(cx, base - 68.dp.toPx()), 2.dp.toPx())
        if (!oxygen) drawRoundRect(Color(0x44607D8B), Offset(cx - 34.dp.toPx(), base - 100.dp.toPx()), Size(68.dp.toPx(), 100.dp.toPx()), androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()))
        if (shown && burning) {
            val fy = base - 70.dp.toPx()
            val p = Path().apply { moveTo(cx, fy - 34.dp.toPx()); quadraticBezierTo(cx + 16.dp.toPx(), fy - 6.dp.toPx(), cx, fy); quadraticBezierTo(cx - 16.dp.toPx(), fy - 6.dp.toPx(), cx, fy - 34.dp.toPx()) }
            drawPath(p, Color(0xFFFF9800)); drawCircle(Color(0xFFFFEB3B), 6.dp.toPx(), Offset(cx, fy - 8.dp.toPx()))
        }
        drawLine(Color(0xFF8D6E63), Offset(cx - 50.dp.toPx(), base), Offset(cx + 50.dp.toPx(), base), 3.dp.toPx())
    }
    Text(if (!shown) "버튼을 눌러 불을 붙여 봐요." else burnText(fuel, oxygen, heat), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    if (shown && !burning) { val h = extinguishHint(fuel, oxygen, heat); if (h.isNotEmpty()) Text(h, style = MaterialTheme.typography.bodyMedium) }
    Spacer(Modifier.height(8.dp))
    Button(onClick = { shown = true }) { EmojiText("🔥 불 붙이기") }
}
