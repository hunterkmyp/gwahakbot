package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import com.gwahakbot.app.ui.Text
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 섞여 있는 한 가지 물질: 이름, 점 색, 점 크기(dp), 점 개수 */
data class MixPart(val name: String, val color: Color, val radiusDp: Float, val count: Int)

/**
 * 분리 단계 하나. [takes]는 이 단계에서 따로 얻어지는 물질(오른쪽 그릇으로 옮겨짐),
 * [vanishes]는 눈에 안 보이게 사라지는 물질(증발한 물).
 */
data class SepStep(val label: String, val text: String, val takes: List<Int> = emptyList(), val vanishes: List<Int> = emptyList())

data class Mixture(val key: String, val label: String, val parts: List<MixPart>, val steps: List<SepStep>)

private val IRON = Color(0xFF455A64)
private val SAND = Color(0xFFD7B377)
private val SALT = Color(0xFFF1F3F4)
private val WATER = Color(0xFF81D4FA)

val MIXTURES: List<Mixture> = listOf(
    Mixture("철가루와 모래", "철가루 + 모래", listOf(MixPart("철가루", IRON, 3f, 12), MixPart("모래", SAND, 3f, 14)), listOf(
        SepStep("자석 대기", "자석을 가까이 대면 철가루만 붙어 올라와요. 모래는 그대로 남아요.", takes = listOf(0)),
    )),
    Mixture("콩과 좁쌀", "콩 + 좁쌀", listOf(MixPart("콩", Color(0xFF8D6E63), 6f, 6), MixPart("좁쌀", Color(0xFFFDD835), 2.5f, 16)), listOf(
        SepStep("체로 걸러요", "체를 흔들면 작은 좁쌀은 구멍으로 빠지고, 큰 콩은 체에 남아요.", takes = listOf(1)),
    )),
    Mixture("소금과 모래", "소금 + 모래", listOf(MixPart("소금", SALT, 3f, 12), MixPart("모래", SAND, 3f, 12)), listOf(
        SepStep("물에 넣고 저어요", "소금은 물에 녹아 보이지 않게 되고, 모래는 녹지 않고 가라앉아요."),
        SepStep("거름종이로 걸러요", "거름종이 위에 모래만 남아요. 소금물은 종이를 통과해요.", takes = listOf(1)),
        SepStep("소금물을 증발시켜요", "물이 수증기가 되어 날아가고 하얀 소금 결정이 남아요.", takes = listOf(0)),
    )),
    Mixture("철가루, 모래, 소금", "철가루 + 모래 + 소금", listOf(MixPart("철가루", IRON, 3f, 10), MixPart("모래", SAND, 3f, 10), MixPart("소금", SALT, 3f, 10)), listOf(
        SepStep("자석 대기", "자석으로 철가루를 먼저 끌어내요.", takes = listOf(0)),
        SepStep("물에 녹이고 거르기", "남은 것을 물에 넣고 걸러요. 거름종이 위에 모래가 남아요.", takes = listOf(1)),
        SepStep("증발시키기", "소금물의 물을 증발시키면 소금이 남아요.", takes = listOf(2)),
    )),
    Mixture("소금물", "소금물", listOf(MixPart("소금", SALT, 3f, 12), MixPart("물", WATER, 3f, 14)), listOf(
        SepStep("거름종이로 걸러 봐요", "소금은 물에 녹아 있어서 소금물이 거름종이를 그대로 통과해요. 거르기로는 소금을 갈라낼 수 없어요."),
        SepStep("햇볕에서 증발시켜요", "물은 수증기가 되어 날아가고, 소금은 접시에 남아요.", takes = listOf(0), vanishes = listOf(1)),
    )),
    Mixture("물과 기름", "물 + 기름", listOf(MixPart("물", WATER, 3f, 14), MixPart("기름", Color(0xFFFFEE58), 3f, 10)), listOf(
        SepStep("가만히 두어요", "기름은 물보다 가벼워서 위로 떠올라요. 위층을 스포이트로 옮기면 분리돼요.", takes = listOf(1)),
    )),
    Mixture("쌀과 돌", "쌀 + 돌", listOf(MixPart("쌀", Color(0xFFFFFDE7), 2.5f, 14), MixPart("돌", Color(0xFF78909C), 4f, 6)), listOf(
        SepStep("물에 넣어요", "무거운 돌은 아래로 가라앉아요. 물을 따라 내면 돌을 골라낼 수 있어요.", takes = listOf(1)),
    )),
    Mixture("나뭇조각과 모래", "나뭇조각 + 모래", listOf(MixPart("나뭇조각", Color(0xFFA1887F), 4f, 8), MixPart("모래", SAND, 3f, 14)), listOf(
        SepStep("물에 넣어요", "나뭇조각은 물 위에 뜨고 모래는 가라앉아요. 뜬 나뭇조각을 건져요.", takes = listOf(0)),
    )),
    Mixture("모래와 물", "모래 + 물", listOf(MixPart("모래", SAND, 3f, 14), MixPart("물", WATER, 3f, 14)), listOf(
        SepStep("거름종이로 걸러요", "거름종이 위에 모래만 남고, 물은 종이를 지나 아래로 내려와요.", takes = listOf(0)),
    )),
    Mixture("흙탕물", "흙탕물", listOf(MixPart("흙", Color(0xFF8D6E63), 3f, 12), MixPart("물", WATER, 3f, 12)), listOf(
        SepStep("거름종이로 걸러요", "거름종이 위에 흙 알갱이가 남고 맑은 물이 내려와요.", takes = listOf(0)),
    )),
    Mixture("모래, 톱밥, 쇠못", "모래 + 톱밥 + 쇠못", listOf(MixPart("모래", SAND, 3f, 10), MixPart("톱밥", Color(0xFFBCAAA4), 3f, 10), MixPart("쇠못", IRON, 4f, 6)), listOf(
        SepStep("자석 대기", "자석에는 쇠못만 붙어요.", takes = listOf(2)),
        SepStep("물에 넣어요", "톱밥은 물 위에 뜨고 모래는 가라앉아요.", takes = listOf(1)),
    )),
)

fun mixtureFor(key: String?): Mixture = MIXTURES.firstOrNull { it.key == key } ?: MIXTURES[0]

// 혼합물 분리: 단계마다 알맞은 방법(자석·체·거르기·증발·물에 넣기)으로 하나씩 갈라낸다.
@Composable
fun SeparationSim(mixKey: String?) {
    val mix = mixtureFor(mixKey)
    var step by remember(mix.key) { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    val taken = mix.steps.take(step).flatMap { it.takes }.toSet()
    val gone = mix.steps.take(step).flatMap { it.vanishes }.toSet()
    Text("${mix.label}이(가) 섞여 있어요. 알맞은 방법으로 하나씩 갈라 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    SceneImage(when (mix.key) { "철가루와 모래" -> "sim_n52"; "소금과 모래" -> "sim_n53"; "콩과 좁쌀" -> "sim_n54"; "물과 기름" -> "sim_n55"; else -> "sim_n62" }, if (step == 0) 1 else if (step >= mix.steps.size) 6 else (1 + step * 5 / mix.steps.size).coerceIn(2, 5))
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val boxW = size.width * 0.46f
        val boxH = 120.dp.toPx()
        val top = 24.dp.toPx()
        val leftX = size.width * 0.02f
        val rightX = size.width * 0.52f
        drawRoundRect(Color(0xFF546E7A), Offset(leftX, top), Size(boxW, boxH), CornerRadius(8.dp.toPx()), style = Stroke(3.dp.toPx()))
        drawRoundRect(Color(0xFF2E7D32), Offset(rightX, top), Size(boxW, boxH), CornerRadius(8.dp.toPx()), style = Stroke(3.dp.toPx()))
        val l = measurer.measure(com.gwahakbot.app.ui.L.t("섞여 있는 것"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 12.sp, fontWeight = FontWeight.Bold))
        drawText(l, topLeft = Offset(leftX + boxW / 2f - l.size.width / 2f, 4.dp.toPx()))
        val r = measurer.measure(com.gwahakbot.app.ui.L.t("갈라낸 것"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 12.sp, fontWeight = FontWeight.Bold))
        drawText(r, topLeft = Offset(rightX + boxW / 2f - r.size.width / 2f, 4.dp.toPx()))
        var seed = 0
        mix.parts.forEachIndexed { pi, part ->
            for (k in 0 until part.count) {
                seed += 1
                val ax = (seed * 0.6180339f) % 1f
                val ay = (seed * 0.7548776f + 0.13f) % 1f
                val inLeft = pi !in taken && pi !in gone
                val inRight = pi in taken
                if (!inLeft && !inRight) continue
                val x0 = if (inLeft) leftX else rightX
                val px = x0 + 10.dp.toPx() + ax * (boxW - 20.dp.toPx())
                val py = top + 10.dp.toPx() + ay * (boxH - 20.dp.toPx())
                drawCircle(part.color, part.radiusDp.dp.toPx(), Offset(px, py))
                drawCircle(Color(0x44000000), part.radiusDp.dp.toPx(), Offset(px, py), style = Stroke(1f))
            }
        }
        val legend = mix.parts.joinToString("  ") { "● ${it.name}" }
        val lg = measurer.measure(com.gwahakbot.app.ui.L.t(legend), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 11.sp))
        drawText(lg, topLeft = Offset(leftX, top + boxH + 8.dp.toPx()))
    }
    Spacer(Modifier.height(4.dp))
    val cur = if (step == 0) null else mix.steps[step - 1]
    Text(
        when {
            cur == null -> "아래 버튼으로 첫 번째 방법을 써 봐요."
            else -> "${cur.label}: ${cur.text}"
        },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    if (step < mix.steps.size) {
        Button(onClick = { step += 1 }) { Text("▶ ${mix.steps[step].label}") }
    } else {
        Text("모두 갈랐어요! 섞여 있어도 각 물질은 자기 성질을 그대로 가지고 있어서 성질 차이로 분리할 수 있어요.", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        Button(onClick = { step = 0 }) { Text("처음으로") }
    }
}
