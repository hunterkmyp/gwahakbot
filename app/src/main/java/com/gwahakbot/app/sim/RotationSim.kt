package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** 해는 화면 왼쪽(180도)에 있다. 지구에 선 아이의 위치 각도[deg]가 해를 향하면 낮. */
fun isDaytime(angleDeg: Float): Boolean = cos((angleDeg - 180f) * PI.toFloat() / 180f) > 0f

/** 아이의 위치 각도로 시각(0~24시)을 구한다. 해를 정면으로 볼 때(180도)가 낮 12시. */
fun clockHour(angleDeg: Float): Float {
    val h = (angleDeg - 180f) / 15f + 12f
    return ((h % 24f) + 24f) % 24f
}

/** 공전한 각도로 지난 날짜(한 바퀴 = 365일). */
fun orbitDays(angleDeg: Float): Int = (angleDeg.coerceIn(0f, 360f) / 360f * 365f).toInt()

private fun hourText(h: Float): String {
    val hh = h.toInt() % 24
    val ampm = if (hh < 12) "오전" else "오후"
    val n = if (hh % 12 == 0) 12 else hh % 12
    return "$ampm ${n}시"
}

// 자전·공전: 위에서 내려다본 지구. 자전은 낮과 밤, 공전은 1년 한 바퀴.
@Composable
fun RotationSim(mode: RotationMode) {
    var angle by remember { mutableFloatStateOf(if (mode == RotationMode.ROTATE) 180f else 0f) }
    var running by remember { mutableIntStateOf(0) }
    LaunchedEffect(running, mode) {
        if (running > 0) {
            var last = -1L
            if (running % 2 == 0) return@LaunchedEffect
            if (mode == RotationMode.REVOLVE) angle = 0f
            while (running % 2 == 1 && (mode == RotationMode.ROTATE || angle < 360f)) {
                withFrameNanos { now ->
                    if (last > 0) {
                        val dt = (now - last) / 1_000_000_000f
                        angle += dt * if (mode == RotationMode.ROTATE) 45f else 30f
                    }
                    last = now
                }
            }
            if (mode == RotationMode.REVOLVE) { angle = angle.coerceAtMost(360f); running = 2 }
        }
    }
    val going = running % 2 == 1
    Text(
        if (mode == RotationMode.ROTATE) "지구가 스스로 돌면 해를 향한 쪽과 반대쪽은 어떻게 될까요? 지구 위에 서 있는 아이를 따라가 봐요."
        else "지구가 해 둘레를 한 바퀴 돌면 얼마나 걸릴까요? 시작을 눌러 봐요.",
        style = MaterialTheme.typography.bodyLarge
    )
    Spacer(Modifier.height(8.dp))
    SceneImage(if (mode == RotationMode.ROTATE) "sim_n75" else "sim_n76", if (mode == RotationMode.ROTATE) sceneFrame((((angle - 180f) % 360f) + 360f) % 360f / 360f) else sceneFrame(angle / 360f))
    Spacer(Modifier.height(8.dp))
    val text = if (mode == RotationMode.ROTATE) {
        val day = isDaytime(angle)
        (if (day) "☀ 낮이에요! 아이가 해를 보고 있어요." else "🌙 밤이에요. 아이가 해의 반대쪽에 있어요.") +
            " (${hourText(clockHour(angle))})\n지구는 서쪽에서 동쪽으로 하루에 한 바퀴 돌아요 (자전)."
    } else {
        when {
            running == 0 -> "시작을 누르면 지구가 해 둘레를 돌아요."
            angle >= 360f -> "한 바퀴 돌았어요! 약 365일, 1년이 걸려요 (공전)."
            else -> "지구가 해 둘레를 돌고 있어요… ${orbitDays(angle)}일째"
        }
    }
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    if (mode == RotationMode.ROTATE) {
        Button(onClick = { running += 1 }) { Text(if (going) "멈추기" else "지구 돌리기") }
    } else {
        Button(onClick = { if (running % 2 == 0) running += 1 }, enabled = !going) {
            Text(if (running == 0) "시작" else "다시 해보기")
        }
    }
}
