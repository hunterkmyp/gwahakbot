package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import com.gwahakbot.app.ui.EmojiText
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import kotlin.random.Random

/** kind: "화성암" 또는 "퇴적암". grain: 알갱이 크기 순위(1 아주 고움 ~ 5 가장 큼). */
data class Rock(val key: String, val label: String, val kind: String, val grain: Int, val how: String, val look: String)

val ROCKS: List<Rock> = listOf(
    Rock("화강암", "화강암", "화성암", 4, "마그마가 땅속 깊은 곳에서 천천히 식어 굳었어요.", "알갱이가 크고 반짝여요. 흰색·분홍색·검은색 알갱이가 섞여 있어요."),
    Rock("현무암", "현무암", "화성암", 2, "용암이 땅 위에서 빨리 식어 굳었어요.", "검은색이고 구멍이 많아요."),
    Rock("사암", "사암", "퇴적암", 3, "모래가 쌓여 단단하게 굳었어요.", "모래 알갱이가 보여요."),
    Rock("역암", "역암", "퇴적암", 5, "자갈이 모래·진흙과 함께 쌓여 굳었어요.", "둥근 자갈이 박혀 있어서 알갱이가 가장 커요."),
    Rock("이암", "이암", "퇴적암", 1, "고운 진흙이 쌓여 단단하게 굳었어요.", "알갱이가 아주 고와서 매끈해요."),
    Rock("석회암", "석회암", "퇴적암", 2, "조개껍데기·산호 같은 것이 쌓여 굳었어요.", "연한 회색이고 조개 같은 무늬가 있어요."),
    Rock("셰일", "셰일", "퇴적암", 1, "진흙이 얇게 겹겹이 쌓여 굳었어요.", "얇은 층이 보이고 잘 쪼개져요."),
)

fun rockFor(key: String?): Rock = ROCKS.firstOrNull { it.key == key } ?: ROCKS[0]

fun rockExplain(r: Rock): String = "${r.label}은(는) ${r.kind}이에요. ${r.how} ${r.look}"

// 암석: 돌 7가지를 골라 모양·알갱이를 보고(돋보기로 확대), 화성암인지 퇴적암인지와 만들어진 까닭을 알아본다.
@Composable
fun RockSim(preselect: String?) {
    var key by remember { mutableStateOf(rockFor(preselect).key) }
    var zoom by remember { mutableStateOf(false) }
    val rock = rockFor(key)
    Text("돌을 골라 서 보고, 돋보기로 알갱이를 살펴봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ROCKS.take(4).forEach { r -> FilterChip(selected = key == r.key, onClick = { key = r.key }, label = { Text(r.label) }) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ROCKS.drop(4).forEach { r -> FilterChip(selected = key == r.key, onClick = { key = r.key }, label = { Text(r.label) }) }
        FilterChip(selected = zoom, onClick = { zoom = !zoom }, label = { EmojiText("🔍 돋보기") })
    }
    Spacer(Modifier.height(6.dp))
    SceneImage("sim_n79", when (rock.key) { "화강암" -> 1; "현무암" -> 2; "사암" -> 3; "역암" -> 5; "석회암" -> 6; else -> 4 })
    Spacer(Modifier.height(6.dp))
    if (zoom) Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        val pad = 14.dp.toPx()
        val w = size.width - pad * 2
        val h = size.height - pad * 2
        val m = if (zoom) 2.2f else 1f
        val rnd = Random(rock.key.hashCode())
        val base = when (rock.key) {
            "화강암" -> Color(0xFFE0D6D0); "현무암" -> Color(0xFF4E5457); "사암" -> Color(0xFFE6C98F); "역암" -> Color(0xFFB59A7F)
            "이암" -> Color(0xFF6D6A66); "석회암" -> Color(0xFFCFD8DC); else -> Color(0xFF78909C)
        }
        drawRoundRect(base, Offset(pad, pad), Size(w, h), CornerRadius(28.dp.toPx()))
        fun px(): Float = pad + 8.dp.toPx() + rnd.nextFloat() * (w - 16.dp.toPx())
        fun py(): Float = pad + 8.dp.toPx() + rnd.nextFloat() * (h - 16.dp.toPx())
        when (rock.key) {
            "화강암" -> repeat((60 / m).toInt()) {
                val c = listOf(Color.White, Color(0xFFE8A9A0), Color(0xFF37474F))[rnd.nextInt(3)]
                drawCircle(c, 3.5.dp.toPx() * m, Offset(px(), py()))
            }
            "현무암" -> repeat((34 / m).toInt()) {
                val o = Offset(px(), py()); val r = (2 + rnd.nextFloat() * 2.5f).dp.toPx() * m
                drawCircle(Color(0xFF1C2427), r, o); drawCircle(Color(0xFF90A4AE), r, o, style = Stroke(1f))
            }
            "사암" -> repeat((140 / m).toInt()) {
                drawCircle(listOf(Color(0xFFD1A85F), Color(0xFFF3E2B8))[rnd.nextInt(2)], 1.6.dp.toPx() * m, Offset(px(), py()))
            }
            "역암" -> repeat((11 / (if (zoom) 1.6f else 1f)).toInt()) {
                val o = Offset(px(), py()); val r = (7 + rnd.nextFloat() * 5).dp.toPx() * (if (zoom) 1.4f else 1f)
                drawCircle(listOf(Color(0xFF8D8D8D), Color(0xFF6D4C41), Color(0xFFBDBDBD))[rnd.nextInt(3)], r, o)
                drawCircle(Color(0x66000000), r, o, style = Stroke(1.5f))
            }
            "이암" -> repeat((40 / m).toInt()) { drawCircle(Color(0xFF5B5855), 0.8.dp.toPx() * m, Offset(px(), py())) }
            "석회암" -> repeat((8 / m).toInt()) {
                val o = Offset(px(), py()); val r = 6.dp.toPx() * m
                drawCircle(Color.White, r, o); drawCircle(Color(0xFF90A4AE), r, o, style = Stroke(1.5f))
                drawCircle(Color(0xFF90A4AE), r * 0.55f, o, style = Stroke(1f))
            }
            else -> {
                var y = pad + 10.dp.toPx(); var dark = false
                while (y < pad + h - 6.dp.toPx()) {
                    drawLine(if (dark) Color(0xFF546E7A) else Color(0xFF90A4AE), Offset(pad + 6.dp.toPx(), y), Offset(pad + w - 6.dp.toPx(), y), 2.dp.toPx() * m)
                    y += 7.dp.toPx() * m; dark = !dark
                }
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    EmojiText((if (zoom) "🔍 확대해서 본 모습. " else "") + rockExplain(rock), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}
