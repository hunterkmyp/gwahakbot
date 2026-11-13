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
import com.gwahakbot.app.ui.Text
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 두 자석의 마주 보는 극이 같으면 서로 밀어내고(true), 다르면 끌어당긴다(false). */
fun poleRepels(sameFacing: Boolean): Boolean = sameFacing

fun poleResult(sameFacing: Boolean): String =
    if (sameFacing) "같은 극끼리는 서로 밀어내요!" else "다른 극끼리는 서로 끌어당겨요!"

// 자석의 극: 두 막대자석을 가까이 하면 같은 극은 밀고 다른 극은 당긴다. 나침반 N극 바늘은 북쪽을 가리킨다.
@Composable
fun MagnetPoleSim(compass: Boolean) {
    var same by remember { mutableStateOf(true) }
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < 1f) {
                withFrameNanos { now ->
                    if (last > 0) t = (t + (now - last) / 1_000_000_000f / 2f).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    if (compass) {
        Text("나침반 바늘은 막대자석이에요. 빨간 쪽(N극)은 어디를 가리킬까요?", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(6.dp))
        SceneImage("sim_n34", if (runs == 0) 1 else sceneFrame(t).coerceIn(2, 5))
        Canvas(Modifier.fillMaxWidth().height(200.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = 80.dp.toPx()
            drawCircle(Color(0xFFECEFF1), r, c)
            drawCircle(Color(0xFF546E7A), r, c, style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()))
            listOf("북" to Offset(0f, -r - 14.dp.toPx()), "남" to Offset(0f, r + 14.dp.toPx()), "동" to Offset(r + 14.dp.toPx(), 0f), "서" to Offset(-r - 14.dp.toPx(), 0f)).forEach { (s, o) ->
                val tl = measurer.measure(com.gwahakbot.app.ui.L.t(s), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 14.sp, fontWeight = FontWeight.Bold))
                drawText(tl, topLeft = Offset(c.x + o.x - tl.size.width / 2f, c.y + o.y - tl.size.height / 2f))
            }
            // 바늘: 시작은 60도 틀어져 있다가 흔들리며 북쪽(위)으로 돌아옴
            val angle = if (runs == 0) 60f else 60f * (1f - t) + (if (t < 1f) 12f * kotlin.math.sin(t * 18f) * (1f - t) else 0f)
            rotate(angle, pivot = c) {
                val n = Path().apply { moveTo(c.x, c.y - r + 10.dp.toPx()); lineTo(c.x - 9.dp.toPx(), c.y); lineTo(c.x + 9.dp.toPx(), c.y); close() }
                val s = Path().apply { moveTo(c.x, c.y + r - 10.dp.toPx()); lineTo(c.x - 9.dp.toPx(), c.y); lineTo(c.x + 9.dp.toPx(), c.y); close() }
                drawPath(n, Color(0xFFE53935)); drawPath(s, Color(0xFF1E88E5))
            }
            drawCircle(Color(0xFF37474F), 4.dp.toPx(), c)
        }
        Text(
            when { runs == 0 -> "바늘을 가만히 놓아 봐요."; t < 1f -> "바늘이 흔들려요…"; else -> "빨간 N극은 지구의 북쪽을 가리키고 멈춰요. 그래서 방향을 알 수 있어요." },
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = { runs += 1 }) { Text(if (runs == 0) "바늘 놓기" else "다시 해보기") }
        return
    }
    Text("막대자석 두 개를 마주 보게 놓고 가까이 해 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = same, onClick = { same = true; runs = 0; t = 0f }, label = { Text("같은 극끼리 (N·N)") })
        FilterChip(selected = !same, onClick = { same = false; runs = 0; t = 0f }, label = { Text("다른 극끼리 (N·S)") })
    }
    Spacer(Modifier.height(6.dp))
    if (!compass) SceneImage("sim_n33", if (runs == 0) 1 else if (same) (if (t < 1f) 2 else 3) else (if (t < 1f) 4 else 6))
    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
        val mw = 90.dp.toPx(); val mh = 34.dp.toPx(); val y = 40.dp.toPx()
        val leftX = 20.dp.toPx()
        // 시작 간격 40dp. 같은 극이면 오른쪽이 밀려 간격이 늘고, 다른 극이면 붙는다.
        val gap = if (runs == 0) 40.dp.toPx() else if (same) 40.dp.toPx() + 60.dp.toPx() * t else 40.dp.toPx() * (1f - t)
        val rightX = leftX + mw + gap
        fun magnet(x: Float, leftPole: String, rightPole: String) {
            // N극은 빨강, S극은 파랑. 글자(극)에 맞춰 색을 칠한다(항상 왼쪽이 빨강이면 극과 색이 어긋남).
            fun poleColor(p: String) = if (p == "N") Color(0xFFE53935) else Color(0xFF1E88E5)
            drawRect(poleColor(leftPole), Offset(x, y), Size(mw / 2f, mh)); drawRect(poleColor(rightPole), Offset(x + mw / 2f, y), Size(mw / 2f, mh))
            val a = measurer.measure(com.gwahakbot.app.ui.L.t(leftPole), TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White))
            val b = measurer.measure(com.gwahakbot.app.ui.L.t(rightPole), TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White))
            drawText(a, topLeft = Offset(x + mw / 4f - a.size.width / 2f, y + mh / 2f - a.size.height / 2f))
            drawText(b, topLeft = Offset(x + 3 * mw / 4f - b.size.width / 2f, y + mh / 2f - b.size.height / 2f))
        }
        // 왼쪽은 N|S 고정(마주 보는 쪽은 S). 오른쪽은 마주 보는 쪽이 S면 같은 극, N이면 다른 극.
        magnet(leftX, "N", "S")
        if (same) magnet(rightX, "S", "N") else magnet(rightX, "N", "S")
    }
    Text(
        when { runs == 0 -> "버튼을 누르면 오른쪽 자석을 가까이 가져가요."; t < 1f -> "가까이 가져가는 중…"; else -> poleResult(same) },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { Text(if (runs == 0) "가까이 하기" else "다시 해보기") }
}
