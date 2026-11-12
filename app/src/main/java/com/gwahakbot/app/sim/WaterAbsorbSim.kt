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
import kotlin.random.Random
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** 물을 잘 스며들게 하는 재료. 종이·천은 스며들고, 비닐·알루미늄 호일은 물방울이 맺혀 있다. */
fun absorbs(material: String): Boolean = material == "종이" || material == "천"

/** 받침이 있으면 "과", 없으면 "와"를 붙인다. */
fun withGwa(w: String): String {
    val c = w.trimEnd().lastOrNull() ?: return w
    val hasJong = c in '\uAC00'..'\uD7A3' && (c - '\uAC00') % 28 != 0
    return w + if (hasJong) "과" else "와"
}

fun absorbText(left: String, right: String): String {
    val a = absorbs(left); val b = absorbs(right)
    return when {
        a && !b -> "${left}에는 물이 스며들었고, ${right}에는 물방울이 맺혀 굴러갔어요."
        !a && b -> "${right}에는 물이 스며들었고, ${left}에는 물방울이 맺혀 굴러갔어요."
        a && b -> "두 재료 모두 물이 스며들었어요."
        else -> "두 재료 모두 물방울이 맺혀 스며들지 않았어요."
    }
}

fun absorbAnswer(left: String, right: String): Int = when {
    absorbs(left) && !absorbs(right) -> 0
    !absorbs(left) && absorbs(right) -> 1
    else -> 2
}

// 물이 스며드는 정도: 두 재료에 물방울을 떨어뜨려 스며드는지, 맺혀 굴러가는지 본다.
@Composable
fun WaterAbsorbSim(left: String, right: String) {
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
    Text("${withGwa(left)} ${right}에 물을 한 방울씩 떨어뜨리면 어떻게 될까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    SceneImage("sim_n41", if (runs == 0) 1 else sceneFrame(t))
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val w = size.width / 2f
        listOf(left, right).forEachIndexed { i, m ->
            val x0 = i * w + 16.dp.toPx(); val wide = w - 32.dp.toPx(); val y = size.height - 40.dp.toPx()
            drawRect(if (m == "종이" || m == "천") Color(0xFFFFF8E1) else Color(0xFFCFD8DC), Offset(x0, y), Size(wide, 30.dp.toPx()))
            drawRect(Color(0xFF455A64), Offset(x0, y), Size(wide, 30.dp.toPx()), style = Stroke(1.dp.toPx()))
            val cx = x0 + wide / 2f
            if (runs == 0 || t < 0.3f) {
                drawCircle(Color(0xFF64B5F6), 9.dp.toPx(), Offset(cx, y - 14.dp.toPx() + (if (runs == 0) 0f else t * 40.dp.toPx())))
            } else if (absorbs(m)) {
                drawRect(Color(0x662196F3), Offset(x0 + 8.dp.toPx(), y + 4.dp.toPx()), Size(wide - 16.dp.toPx(), 22.dp.toPx() * t))
            } else {
                drawCircle(Color(0xFF64B5F6), 9.dp.toPx(), Offset(cx, y - 8.dp.toPx() + 4.dp.toPx() * t))
            }
            drawLine(Color.Transparent, Offset(x0, y), Offset(x0, y), 1f)
        }
    }
    Text(if (runs == 0) "버튼을 눌러 물방울을 떨어뜨려요." else if (t < 1f) "물방울이 움직여요…" else absorbText(left, right), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { EmojiText(if (runs == 0) "💧 물 떨어뜨리기" else "다시 해보기") }
}
