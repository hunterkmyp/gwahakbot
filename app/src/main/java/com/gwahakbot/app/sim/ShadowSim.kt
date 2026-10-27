package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/** 빛과 물체 사이가 [d]일 때(빛~스크린 거리 [screen]) 스크린에 생기는 그림자의 크기 배율. 물체가 빛에서 멀수록 작다. */
fun wallShadowScale(d: Float, screen: Float): Float = screen / d

/** 빛이 [elevationDeg]도 높이에서 비출 때 높이 [h]인 막대의 그림자 길이. 빛이 낮을수록 길다. */
fun groundShadowLength(h: Float, elevationDeg: Float): Float =
    h / tan(Math.toRadians(elevationDeg.toDouble())).toFloat()

// 그림자 실험 두 가지: 벽에 생기는 그림자(거리), 바닥에 생기는 그림자(빛의 높이)
@Composable
fun ShadowSim(mode: ShadowMode) {
    when (mode) {
        ShadowMode.WALL -> WallShadow()
        ShadowMode.ANGLE -> AngleShadow()
    }
}

@Composable
private fun WallShadow() {
    var step by remember { mutableIntStateOf(1) } // 1(빛에 가까움) ~ 4(멀리)
    val screen = 5f
    val d = step.toFloat() + 0.5f
    val scale = wallShadowScale(d, screen)
    Text("손전등과 물체 사이의 거리를 바꿔 보면서, 벽에 생기는 그림자를 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    Canvas(Modifier.fillMaxWidth().height(230.dp)) {
        val x0 = 28.dp.toPx()
        val unit = (size.width - 2 * x0) / screen
        val midY = size.height / 2f
        val objH = 38.dp.toPx()
        // 손전등(빛)
        drawCircle(Color(0xFFFFEE58), 16.dp.toPx(), Offset(x0, midY))
        // 벽(스크린)
        val wx = x0 + screen * unit
        drawRoundRect(Color(0xFFE0E0E0), Offset(wx, 8.dp.toPx()), Size(10.dp.toPx(), size.height - 16.dp.toPx()), CornerRadius(3.dp.toPx()))
        // 물체
        val ox = x0 + d * unit
        drawRoundRect(Color(0xFF42A5F5), Offset(ox - 6.dp.toPx(), midY - objH / 2), Size(12.dp.toPx(), objH), CornerRadius(3.dp.toPx()))
        // 빛줄기(물체 위/아래 끝을 지나 벽까지)
        val sh = (objH * scale).coerceAtMost(size.height - 24.dp.toPx())
        val rayColor = Color(0x88FFD54F)
        drawLine(rayColor, Offset(x0, midY), Offset(wx, midY - sh / 2), strokeWidth = 1.5f.dp.toPx())
        drawLine(rayColor, Offset(x0, midY), Offset(wx, midY + sh / 2), strokeWidth = 1.5f.dp.toPx())
        // 그림자
        drawRoundRect(Color(0xCC37474F), Offset(wx - 2.dp.toPx(), midY - sh / 2), Size(8.dp.toPx(), sh), CornerRadius(3.dp.toPx()))
    }
    Spacer(Modifier.height(8.dp))
    Text(
        when (step) {
            1 -> "물체가 손전등에 아주 가까워요. 그림자가 아주 커요!"
            2 -> "그림자가 커요."
            3 -> "그림자가 작아졌어요."
            else -> "물체가 손전등에서 멀어요. 그림자가 가장 작아요."
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { if (step > 1) step -= 1 }) { Text("물체를 손전등 쪽으로") }
        OutlinedButton(onClick = { if (step < 4) step += 1 }) { Text("물체를 벽 쪽으로") }
    }
}

@Composable
private fun AngleShadow() {
    var level by remember { mutableIntStateOf(1) } // 0 낮음, 1 중간, 2 높음
    val deg = floatArrayOf(22f, 48f, 80f)[level]
    val len = groundShadowLength(1f, deg) // 막대 높이 1 기준
    Text("빛이 비추는 높이를 바꿔 보면서, 막대의 그림자 길이를 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    Canvas(Modifier.fillMaxWidth().height(220.dp)) {
        val groundY = size.height - 24.dp.toPx()
        val stickX = size.width * 0.3f
        val stickH = 70.dp.toPx()
        // 땅
        drawRoundRect(Color(0xFFA5D6A7), Offset(0f, groundY), Size(size.width, 24.dp.toPx()), CornerRadius(4.dp.toPx()))
        // 막대
        drawRoundRect(Color(0xFF8D6E63), Offset(stickX - 4.dp.toPx(), groundY - stickH), Size(8.dp.toPx(), stickH), CornerRadius(3.dp.toPx()))
        // 빛(왼쪽 위 호 위의 점): 막대 꼭대기 기준으로 각도만큼 위에서 비춘다.
        val rad = Math.toRadians(deg.toDouble())
        val r = 150.dp.toPx()
        val lx = stickX - (r * cos(rad)).toFloat()
        val ly = groundY - stickH - (r * sin(rad)).toFloat()
        drawCircle(Color(0xFFFFEE58), 14.dp.toPx(), Offset(lx.coerceAtLeast(16.dp.toPx()), ly.coerceAtLeast(16.dp.toPx())))
        drawLine(Color(0x88FFD54F), Offset(lx.coerceAtLeast(16.dp.toPx()), ly.coerceAtLeast(16.dp.toPx())), Offset(stickX, groundY - stickH), strokeWidth = 1.5f.dp.toPx())
        // 그림자 (막대 오른쪽 땅 위)
        val shadow = (stickH * len).coerceAtMost(size.width - stickX - 12.dp.toPx())
        drawLine(Color(0xCC37474F), Offset(stickX, groundY - 3.dp.toPx()), Offset(stickX + shadow, groundY - 3.dp.toPx()), strokeWidth = 8.dp.toPx())
        drawLine(Color(0x88FFD54F), Offset(stickX, groundY - stickH), Offset(stickX + shadow, groundY - 3.dp.toPx()), strokeWidth = 1.5f.dp.toPx())
    }
    Spacer(Modifier.height(8.dp))
    Text(
        when (level) {
            0 -> "빛이 낮게 비춰요 (아침·저녁 해처럼). 그림자가 길어요!"
            1 -> "빛이 중간 높이에서 비춰요. 그림자가 보통이에요."
            else -> "빛이 높이 비춰요 (한낮의 해처럼). 그림자가 가장 짧아요."
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = level == 0, onClick = { level = 0 }, label = { Text("낮게") })
        FilterChip(selected = level == 1, onClick = { level = 1 }, label = { Text("중간") })
        FilterChip(selected = level == 2, onClick = { level = 2 }, label = { Text("높게") })
    }
}
