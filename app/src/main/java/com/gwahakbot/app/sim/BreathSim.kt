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

/** 1분 동안의 호흡 횟수(어린이 기준 교육용 값): 쉴 때 20번, 제자리 뛰기 후 40번. */
fun breathsPerMinute(afterExercise: Boolean): Int = if (afterExercise) 40 else 20

/** 맥박(심장 박동) 1분 횟수(어린이 기준 교육용 값): 쉴 때 90번, 운동 후 140번. */
fun pulsePerMinute(afterExercise: Boolean): Int = if (afterExercise) 140 else 90

fun pulseText(afterExercise: Boolean): String =
    if (afterExercise) "운동 후에는 심장이 피를 더 빨리 보내서 맥박이 빨라져요(1분에 약 140번)."
    else "가만히 쉴 때는 맥박이 천천히 뛰어요(1분에 약 90번). 어른은 이보다 조금 느려요."

fun breathText(afterExercise: Boolean): String =
    if (afterExercise) "운동 후에는 몸이 산소를 더 많이 필요로 해서 호흡이 빨라지고 횟수가 늘어요(1분에 약 40번)."
    else "가만히 쉴 때는 천천히 숨 쉬어요(1분에 약 20번). 숨을 들이쉬면 가슴 둘레가 커져요."

// 호흡: 쉴 때와 운동 후의 호흡 속도를 비교한다. 숨을 들이쉬면 가슴이 커진다.
@Composable
fun BreathSim(pulse: Boolean = false) {
    var active by remember { mutableStateOf(false) }
    var time by remember { mutableFloatStateOf(0f) }
    var running by remember { mutableIntStateOf(0) }
    LaunchedEffect(running) {
        if (running > 0) {
            time = 0f
            var last = -1L
            while (time < 12f) {
                withFrameNanos { now ->
                    if (last > 0) time += (now - last) / 1_000_000_000f
                    last = now
                }
            }
        }
    }
    val bpm = if (pulse) pulsePerMinute(active) else breathsPerMinute(active)
    val perSec = bpm / 60f
    val phase = (time * perSec) % 1f
    val size01 = if (running == 0) 0.5f else (0.5f + 0.5f * sin(2 * PI * phase).toFloat()) * 0.7f + 0.3f
    val counted = if (running == 0) 0 else (time * perSec).toInt()
    Text(if (pulse) "가만히 있을 때와 제자리 뛰기를 한 뒤, 심장이 뛰는 횟수(맥박)를 12초 동안 세어 봐요." else "가만히 있을 때와 제자리 뛰기를 한 뒤, 숨 쉬는 횟수를 12초 동안 세어 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = !active, onClick = { active = false; running = 0; time = 0f }, label = { com.gwahakbot.app.ui.EmojiText("😌 가만히 쉬기") })
        FilterChip(selected = active, onClick = { active = true; running = 0; time = 0f }, label = { com.gwahakbot.app.ui.EmojiText("🏃 제자리 뛰기 후") })
    }
    Spacer(Modifier.height(6.dp))
    Canvas(Modifier.fillMaxWidth().height(130.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        if (pulse) drawCircle(Color(0xFFE53935), (20 + 30 * size01).dp.toPx(), c) else {
            drawCircle(Color(0xFFFFCC80), (28 + 26 * size01).dp.toPx(), c)
            drawCircle(Color(0xFFEF9A9A), (14 + 14 * size01).dp.toPx(), c)
        }
    }
    Text(if (running == 0) "버튼을 눌러 12초 동안 세어 봐요." else (if (pulse) "맥박: " else "호흡 횟수: ") + "${counted}번" + if (time >= 12f) " (12초). " + (if (pulse) pulseText(active) else breathText(active)) else "", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Button(onClick = { running += 1 }) { Text(if (running == 0) "⏱️ 세기 시작" else "다시 세기") }
}
