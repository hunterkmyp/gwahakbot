package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import com.gwahakbot.app.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 시소가 기우는 정도: 양수면 오른쪽이 내려가고, 음수면 왼쪽이 내려가며, 0이면 수평이다. (무게 × 받침점에서의 거리) */
fun seesawTorque(leftWeight: Int, leftDist: Int, rightWeight: Int, rightDist: Int): Int =
    rightWeight * rightDist - leftWeight * leftDist

fun seesawDescription(torque: Int): String = when {
    torque == 0 -> "수평이에요! 양쪽의 (무게 × 받침점에서의 거리)가 같아요."
    torque > 0 -> "오른쪽이 내려가요."
    else -> "왼쪽이 내려가요."
}

// 시소(지레): 양쪽의 무게와 받침점에서의 거리를 바꿔 수평이 되는 때를 찾는다.
@Composable
fun SeesawSim() {
    var lw by remember { mutableIntStateOf(2) }   // 왼쪽 무게(1 가벼움 ~ 3 무거움)
    var ld by remember { mutableIntStateOf(2) }   // 왼쪽 거리(1~3)
    var rw by remember { mutableIntStateOf(1) }
    var rd by remember { mutableIntStateOf(2) }
    val measurer = rememberTextMeasurer()
    val torque = seesawTorque(lw, ld, rw, rd)
    val angle = (torque * 4f).coerceIn(-16f, 16f)
    Text("시소 양쪽에 아이가 앉아요. 무게와 앉는 자리를 바꿔서 수평을 만들어 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Text("왼쪽 아이", fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(1 to "가벼워요", 2 to "보통", 3 to "무거워요").forEach { (v, n) -> FilterChip(selected = lw == v, onClick = { lw = v }, label = { Text(n) }) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(1 to "가운데 가까이", 2 to "중간", 3 to "끝").forEach { (v, n) -> FilterChip(selected = ld == v, onClick = { ld = v }, label = { Text(n) }) }
    }
    Text("오른쪽 아이", fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(1 to "가벼워요", 2 to "보통", 3 to "무거워요").forEach { (v, n) -> FilterChip(selected = rw == v, onClick = { rw = v }, label = { Text(n) }) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(1 to "가운데 가까이", 2 to "중간", 3 to "끝").forEach { (v, n) -> FilterChip(selected = rd == v, onClick = { rd = v }, label = { Text(n) }) }
    }
    Spacer(Modifier.height(6.dp))
    SceneImage("sim_n30", if (lw * ld > rw * rd) 2 else if (lw * ld == rw * rd) 6 else 1)
    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        val cx = size.width / 2f
        val pivotY = size.height - 34.dp.toPx()
        val half = size.width * 0.44f
        // 받침점(삼각형)
        val tri = Path().apply {
            moveTo(cx, pivotY); lineTo(cx - 18.dp.toPx(), pivotY + 30.dp.toPx()); lineTo(cx + 18.dp.toPx(), pivotY + 30.dp.toPx()); close()
        }
        drawPath(tri, Color(0xFF6D4C41))
        rotate(angle, pivot = Offset(cx, pivotY)) {
            drawLine(Color(0xFF8D6E63), Offset(cx - half, pivotY), Offset(cx + half, pivotY), 8.dp.toPx())
            fun kid(dist: Int, weight: Int, left: Boolean, color: Color) {
                val x = cx + (if (left) -1 else 1) * half * dist / 3.2f
                val r = (9 + weight * 3).dp.toPx()
                drawCircle(color, r, Offset(x, pivotY - 4.dp.toPx() - r))
                val t = measurer.measure(com.gwahakbot.app.ui.L.t("${weight}"), TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White))
                drawText(t, topLeft = Offset(x - t.size.width / 2f, pivotY - 4.dp.toPx() - r - t.size.height / 2f))
            }
            kid(ld, lw, true, Color(0xFFE53935))
            kid(rd, rw, false, Color(0xFF1E88E5))
        }
    }
    Text(seesawDescription(torque), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Text("왼쪽: 무게 $lw × 거리 $ld = ${lw * ld}   오른쪽: 무게 $rw × 거리 $rd = ${rw * rd}", style = MaterialTheme.typography.bodyMedium)
}
