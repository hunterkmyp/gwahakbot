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

fun celeryText(): String = "뿌리나 줄기 아랫부분으로 빨아들인 물이 줄기 속 관을 따라 올라가 잎까지 갔어요. 줄기는 물과 양분이 지나가는 통로예요."

// 물의 이동: 빨간 잉크 물에 꽂은 셀러리가 시간이 지나며 줄기와 잎까지 붉게 물든다.
@Composable
fun CelerySim() {
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < 1f) {
                withFrameNanos { now ->
                    if (last > 0) t = (t + (now - last) / 1_000_000_000f / 5f).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    Text("빨간 잉크를 푼 물에 셀러리를 꽂아 두면 시간이 지난 뒤 어떻게 될까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Canvas(Modifier.fillMaxWidth().height(180.dp)) {
        val cx = size.width / 2f; val base = size.height - 6.dp.toPx()
        drawRect(Color(0x66EF5350), Offset(cx - 40.dp.toPx(), base - 36.dp.toPx()), Size(80.dp.toPx(), 36.dp.toPx()))
        drawRect(Color(0xFF455A64), Offset(cx - 40.dp.toPx(), base - 52.dp.toPx()), Size(80.dp.toPx(), 52.dp.toPx()), style = Stroke(2.dp.toPx()))
        val stemTop = base - 140.dp.toPx(); val stemH = base - 10.dp.toPx() - stemTop
        drawRect(Color(0xFFAED581), Offset(cx - 5.dp.toPx(), stemTop), Size(10.dp.toPx(), stemH))
        val red = (stemH * t)
        drawRect(Color(0xFFE53935), Offset(cx - 5.dp.toPx(), base - 10.dp.toPx() - red), Size(10.dp.toPx(), red))
        val leafRed = ((t - 0.6f) / 0.4f).coerceIn(0f, 1f)
        for (sgn in listOf(-1f, 1f)) {
            val p = Path().apply { moveTo(cx, stemTop + 10.dp.toPx()); quadraticBezierTo(cx + sgn * 40.dp.toPx(), stemTop - 20.dp.toPx(), cx + sgn * 50.dp.toPx(), stemTop + 8.dp.toPx()); quadraticBezierTo(cx + sgn * 20.dp.toPx(), stemTop + 14.dp.toPx(), cx, stemTop + 10.dp.toPx()) }
            drawPath(p, Color(0xFF66BB6A)); drawPath(p, Color(0xFFE53935).copy(alpha = leafRed))
        }
    }
    Text(if (runs == 0) "버튼을 눌러 시간을 보내 봐요." else if (t < 1f) "시간이 지나요… 붉은 물이 올라가요." else celeryText(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { EmojiText(if (runs == 0) "⏳ 하룻밤 지나기" else "다시 해보기") }
}
