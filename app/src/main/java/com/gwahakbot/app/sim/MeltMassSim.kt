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

fun meltMassText(): String = "얼음이 녹아도 물질의 양은 그대로라서 질량은 거의 같아요. 상태만 고체에서 액체로 바뀐 거예요."

// 얼음이 녹기 전·후 질량: 저울 위 봉지 안에서 얼음이 녹아도 무게는 거의 그대로다.
@Composable
fun MeltMassSim() {
    var melted by remember { mutableStateOf(false) }
    Text("얼음이 녹기 전과 후에 저울로 재면 무게는 어떻게 될까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    val sp = rememberSceneProgress(melted, 4f)
    SceneImage("sim_n40", if (!melted) 1 else sceneFrame(sp).coerceAtLeast(2))
    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        val cx = size.width / 2f; val base = size.height - 16.dp.toPx()
        drawRect(Color(0xFF9E9E9E), Offset(cx - 60.dp.toPx(), base), Size(120.dp.toPx(), 12.dp.toPx()))
        drawRect(Color.White.copy(alpha = 0.6f), Offset(cx - 44.dp.toPx(), base - 60.dp.toPx()), Size(88.dp.toPx(), 60.dp.toPx()), style = Stroke(2.dp.toPx()))
        if (!melted) drawRect(Color(0xFFB3E5FC), Offset(cx - 24.dp.toPx(), base - 40.dp.toPx()), Size(48.dp.toPx(), 40.dp.toPx()))
        else drawRect(Color(0xFF4FC3F7), Offset(cx - 40.dp.toPx(), base - 24.dp.toPx()), Size(80.dp.toPx(), 24.dp.toPx()))
    }
    Text("무게: 100 g (변하지 않음)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    if (melted) Text(meltMassText(), style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    Button(onClick = { melted = !melted }) { EmojiText(if (melted) "다시 얼리기" else "🧊 녹이기") }
}
