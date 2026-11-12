package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import com.gwahakbot.app.ui.EmojiText
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// 햇볕 아래 검은 종이와 흰 종이. 시간을 늘리면 검은 종이 위의 온도(또는 얼음)가 더 빨리 변한다.
// 숫자는 쉬운 모형이다(실제 값은 날씨에 따라 다르다).
fun paperTemperature(minutes: Float, black: Boolean): Float =
    20f + minutes * (if (black) 0.95f else 0.40f)

// 얼음이 남은 비율(1 = 그대로, 0 = 다 녹음)
fun iceLeft(minutes: Float, black: Boolean): Float =
    (1f - minutes / (if (black) 20f else 38f)).coerceIn(0f, 1f)

@Composable
fun SunPaperSim(mode: SunMode) {
    var minutes by remember(mode) { mutableFloatStateOf(0f) }
    val ice = mode == SunMode.ICE

    Text(
        if (ice) "시간을 늘려서 어느 쪽 얼음이 먼저 녹는지 봐요!"
        else "시간을 늘려서 어느 쪽이 더 따뜻해지는지 봐요!",
        style = MaterialTheme.typography.bodyLarge
    )
    Spacer(Modifier.height(8.dp))
    EmojiText("☀️ 햇볕을 쬔 시간: ${minutes.toInt()}분", style = MaterialTheme.typography.titleMedium)
    SceneImage(if (mode == SunMode.ICE) "sim_n06" else "sim_n05", if (minutes < 1f) 1 else (2 + (minutes / 30f * 4.99f).toInt()).coerceAtMost(6))
    Slider(value = minutes, onValueChange = { minutes = it }, valueRange = 0f..30f)
    Spacer(Modifier.height(8.dp))

    val blackV = if (ice) iceLeft(minutes, true) else (paperTemperature(minutes, true) - 20f) / 30f
    val whiteV = if (ice) iceLeft(minutes, false) else (paperTemperature(minutes, false) - 20f) / 30f

    Row(modifier = Modifier.fillMaxWidth()) {
        PaperColumn(
            title = "검은 종이",
            paper = Color(0xFF2B2B2B),
            level = blackV,
            ice = ice,
            valueText = if (ice) iceText(blackV) else "${paperTemperature(minutes, true).toInt()}℃",
            modifier = Modifier.weight(1f)
        )
        PaperColumn(
            title = "흰 종이",
            paper = Color(0xFFF5F5F5),
            level = whiteV,
            ice = ice,
            valueText = if (ice) iceText(whiteV) else "${paperTemperature(minutes, false).toInt()}℃",
            modifier = Modifier.weight(1f)
        )
    }
    Spacer(Modifier.height(12.dp))
    Text(
        when {
            minutes < 3f -> "시간이 지나는 걸 지켜봐요."
            ice -> "검은 종이 위의 얼음이 더 빨리 녹아요. 검은색은 햇빛을 더 많이 흡수해요."
            else -> "검은 종이가 더 따뜻해요. 검은색은 햇빛을 더 많이 흡수해요."
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
}

private fun iceText(left: Float): String = when {
    left <= 0f -> "다 녹았어요"
    left < 0.5f -> "많이 녹았어요"
    left < 1f -> "조금 녹았어요"
    else -> "그대로예요"
}

@Composable
private fun PaperColumn(
    title: String,
    paper: Color,
    level: Float,
    ice: Boolean,
    valueText: String,
    modifier: Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, fontWeight = FontWeight.Bold)
        Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
            val pw = size.width * 0.7f
            val ph = size.height * 0.28f
            val px = (size.width - pw) / 2f
            val py = size.height * 0.68f
            drawRoundRect(
                color = paper,
                topLeft = Offset(px, py),
                size = Size(pw, ph),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = Color(0xFF9CA3AF),
                topLeft = Offset(px, py),
                size = Size(pw, ph),
                cornerRadius = CornerRadius(6f, 6f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
            )
            if (ice) {
                val side = size.height * 0.46f * level.coerceAtLeast(0f)
                if (side > 2f) {
                    drawRoundRect(
                        color = Color(0xFFBFE7FF),
                        topLeft = Offset(size.width / 2 - side / 2, py - side),
                        size = Size(side, side),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }
                if (level < 1f) {
                    // 녹은 물웅덩이
                    val pool = pw * 0.7f * (1f - level)
                    drawOval(
                        color = Color(0xFF7DD3FC).copy(alpha = 0.7f),
                        topLeft = Offset(size.width / 2 - pool / 2, py - 6f),
                        size = Size(pool, 14f)
                    )
                }
            } else {
                // 온도계: 종이 위에 세운 막대, 빨간 눈금이 차오른다.
                val tw = 26f
                val th = size.height * 0.62f
                val tx = size.width / 2 - tw / 2
                val ty = py - th
                drawRoundRect(
                    color = Color(0xFFE5E7EB),
                    topLeft = Offset(tx, ty),
                    size = Size(tw, th),
                    cornerRadius = CornerRadius(13f, 13f)
                )
                val fill = th * (0.1f + 0.9f * level.coerceIn(0f, 1f))
                drawRoundRect(
                    color = Color(0xFFEF4444),
                    topLeft = Offset(tx + 6f, ty + th - fill),
                    size = Size(tw - 12f, fill),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }
        }
        Text(valueText, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
}
