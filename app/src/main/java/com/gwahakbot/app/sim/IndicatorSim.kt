package com.gwahakbot.app.sim

import androidx.compose.animation.animateColorAsState
import com.gwahakbot.app.ui.EmojiText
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class IndicatorKind { CABBAGE, LITMUS, PHENOL }
enum class Acidity { ACID, NEUTRAL, BASE }

data class TestLiquid(val label: String, val key: String, val icon: String, val acidity: Acidity, val cabbage: Color)

val TEST_LIQUIDS: List<TestLiquid> = listOf(
    TestLiquid("식초", "식초", "🍶", Acidity.ACID, Color(0xFFE8508A)),
    TestLiquid("레몬즙", "레몬즙", "🍋", Acidity.ACID, Color(0xFFEC407A)),
    TestLiquid("탄산수", "탄산수", "🫧", Acidity.ACID, Color(0xFFB96AC9)),
    TestLiquid("물", "물", "💧", Acidity.NEUTRAL, Color(0xFF7E57C2)),
    TestLiquid("비눗물", "비눗물", "🧼", Acidity.BASE, Color(0xFF3F7FD6)),
    TestLiquid("베이킹소다 물", "베이킹소다", "🥄", Acidity.BASE, Color(0xFF2FA3B8)),
    TestLiquid("유리 세정제", "유리 세정제", "🧴", Acidity.BASE, Color(0xFF26A68A)),
)

fun acidityName(a: Acidity): String = when (a) { Acidity.ACID -> "산성"; Acidity.NEUTRAL -> "중성"; Acidity.BASE -> "염기성" }

/** 문제 글에 나온 용액 이름(없으면 null). */
fun findLiquidKey(text: String): String? = TEST_LIQUIDS.firstOrNull { text.contains(it.key) && it.key != "물" }?.key

/** 지시약별 결과 설명 (순수 글). */
fun indicatorResult(kind: IndicatorKind, liquid: TestLiquid): String {
    val n = acidityName(liquid.acidity)
    return when (kind) {
        IndicatorKind.CABBAGE -> when (liquid.acidity) {
            Acidity.ACID -> "${liquid.label}은(는) ${n}이에요. 붉은 양배추 지시약이 붉은색 계열로 변했어요."
            Acidity.NEUTRAL -> "${liquid.label}은(는) ${n}이에요. 지시약이 처음 보라색 그대로예요."
            Acidity.BASE -> "${liquid.label}은(는) ${n}이에요. 지시약이 푸른색이나 초록색 계열로 변했어요."
        }
        IndicatorKind.LITMUS -> when (liquid.acidity) {
            Acidity.ACID -> "${liquid.label}은(는) ${n}이에요. 푸른 리트머스 종이가 붉게 변해요. 붉은 종이는 그대로예요."
            Acidity.NEUTRAL -> "${liquid.label}은(는) ${n}이에요. 두 종이 모두 색이 변하지 않아요."
            Acidity.BASE -> "${liquid.label}은(는) ${n}이에요. 붉은 리트머스 종이가 푸르게 변해요. 푸른 종이는 그대로예요."
        }
        IndicatorKind.PHENOL -> when (liquid.acidity) {
            Acidity.BASE -> "${liquid.label}은(는) ${n}이에요. 페놀프탈레인 용액이 붉은 분홍색으로 변해요."
            else -> "${liquid.label}은(는) ${n}이에요. 페놀프탈레인 용액은 색이 변하지 않아요(투명)."
        }
    }
}

fun indicatorName(k: IndicatorKind): String = when (k) {
    IndicatorKind.CABBAGE -> "붉은 양배추 지시약"
    IndicatorKind.LITMUS -> "리트머스 종이"
    IndicatorKind.PHENOL -> "페놀프탈레인 용액"
}

// 산성·염기성: 용액을 골라 지시약(양배추 물, 리트머스 종이, 페놀프탈레인)에 떨어뜨려 색이 변하는 것을 본다.
@Composable
fun IndicatorSim(initialKind: IndicatorKind, preselect: String?) {
    var kind by remember(initialKind) { mutableStateOf(initialKind) }
    var liquid by remember(preselect) { mutableStateOf(TEST_LIQUIDS.firstOrNull { it.key == preselect } ?: TEST_LIQUIDS[0]) }
    var added by remember { mutableStateOf(false) }
    val measurer = rememberTextMeasurer()
    Text("용액을 골라 지시약에 떨어뜨려 봐요. 지시약은 성질에 따라 색이 변하는 물질이에요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        IndicatorKind.values().forEach { k ->
            FilterChip(selected = kind == k, onClick = { kind = k; added = false }, label = { Text(when (k) { IndicatorKind.CABBAGE -> "양배추"; IndicatorKind.LITMUS -> "리트머스"; IndicatorKind.PHENOL -> "페놀프탈레인" }) })
        }
    }
    Spacer(Modifier.height(4.dp))
    ItemGrid(
        TEST_LIQUIDS.map { ConductorItem(it.label, it.key, it.acidity == Acidity.BASE, it.icon) },
        ConductorItem(liquid.label, liquid.key, liquid.acidity == Acidity.BASE, liquid.icon),
    ) { picked -> liquid = TEST_LIQUIDS.first { it.key == picked.key }; added = false }
    Spacer(Modifier.height(6.dp))
    val cabbageTarget = if (added) liquid.cabbage else Color(0xFF7E57C2)
    val cabbageColor by animateColorAsState(cabbageTarget, label = "cabbage")
    val phenolTarget = if (added && liquid.acidity == Acidity.BASE) Color(0xFFE91E63) else Color(0xFFF1F8FF)
    val phenolColor by animateColorAsState(phenolTarget, label = "phenol")
    val blueStripTarget = if (added && liquid.acidity == Acidity.ACID) Color(0xFFE53935) else Color(0xFF3F6FD6)
    val redStripTarget = if (added && liquid.acidity == Acidity.BASE) Color(0xFF3F6FD6) else Color(0xFFE53935)
    val blueStrip by animateColorAsState(blueStripTarget, label = "blue")
    val redStrip by animateColorAsState(redStripTarget, label = "red")
    val sp = rememberSceneProgress(added, 3f)
    SceneImage(when (kind) { IndicatorKind.CABBAGE -> "sim_n49"; IndicatorKind.LITMUS -> "sim_n50"; else -> "sim_n51" }, if (!added) 1 else sceneFrame(sp).coerceAtLeast(2))
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val cx = size.width / 2f
        val w = 120.dp.toPx()
        val top = 12.dp.toPx()
        val h = 120.dp.toPx()
        when (kind) {
            IndicatorKind.CABBAGE, IndicatorKind.PHENOL -> {
                val c = if (kind == IndicatorKind.CABBAGE) cabbageColor else phenolColor
                drawRect(c.copy(alpha = 0.85f), Offset(cx - w / 2f, top + 40.dp.toPx()), Size(w, h - 40.dp.toPx()))
                drawRoundRect(Color(0xFF546E7A), Offset(cx - w / 2f, top), Size(w, h), CornerRadius(8.dp.toPx()), style = Stroke(3.dp.toPx()))
                if (added) {
                    drawCircle(liquid.cabbage.copy(alpha = 0.0f), 1f, Offset(cx, top))
                }
            }
            IndicatorKind.LITMUS -> {
                val sw = 44.dp.toPx()
                val sh = 100.dp.toPx()
                drawRect(blueStrip, Offset(cx - sw - 14.dp.toPx(), top + 10.dp.toPx()), Size(sw, sh))
                drawRect(redStrip, Offset(cx + 14.dp.toPx(), top + 10.dp.toPx()), Size(sw, sh))
                val l1 = measurer.measure(com.gwahakbot.app.ui.L.t("푸른 종이"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 12.sp))
                drawText(l1, topLeft = Offset(cx - sw / 2f - 14.dp.toPx() - l1.size.width / 2f, top + sh + 14.dp.toPx()))
                val l2 = measurer.measure(com.gwahakbot.app.ui.L.t("붉은 종이"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 12.sp))
                drawText(l2, topLeft = Offset(cx + sw / 2f + 14.dp.toPx() - l2.size.width / 2f, top + sh + 14.dp.toPx()))
            }
        }
        val cap = measurer.measure(com.gwahakbot.app.ui.L.t(indicatorName(kind) + if (added) " + ${liquid.label}" else ""), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 12.sp))
        drawText(cap, topLeft = Offset(cx - cap.size.width / 2f, size.height - cap.size.height.toFloat()))
    }
    Spacer(Modifier.height(4.dp))
    Text(
        if (!added) "용액을 고른 뒤 '떨어뜨리기'를 눌러 봐요." else indicatorResult(kind, liquid),
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { added = !added }) { EmojiText(if (!added) "💧 떨어뜨리기" else "처음으로") }
}
