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
import kotlin.math.sin

/** 물에 넣었을 때 알갱이가 놓이는 곳. */
enum class DissolvePlace { BOTTOM, SURFACE, LAYER, CLOUD }

data class DissolveItem(val label: String, val key: String, val icon: String, val dissolves: Boolean, val place: DissolvePlace, val color: Color)

val DISSOLVE_ITEMS: List<DissolveItem> = listOf(
    DissolveItem("설탕", "설탕", "🍬", true, DissolvePlace.BOTTOM, Color(0xFFFFFFFF)),
    DissolveItem("소금", "소금", "🧂", true, DissolvePlace.BOTTOM, Color(0xFFF5F5F5)),
    DissolveItem("베이킹소다", "베이킹소다", "🥄", true, DissolvePlace.BOTTOM, Color(0xFFEEEEEE)),
    DissolveItem("분말 주스", "분말 주스", "🧃", true, DissolvePlace.BOTTOM, Color(0xFFFFA726)),
    DissolveItem("모래", "모래", "🏖️", false, DissolvePlace.BOTTOM, Color(0xFFD7B377)),
    DissolveItem("밀가루", "밀가루", "🌾", false, DissolvePlace.CLOUD, Color(0xFFFFF8E1)),
    DissolveItem("쌀", "쌀", "🍚", false, DissolvePlace.BOTTOM, Color(0xFFFFFDE7)),
    DissolveItem("톱밥", "톱밥", "🪵", false, DissolvePlace.SURFACE, Color(0xFFBCAAA4)),
    DissolveItem("식용유", "식용유", "🫒", false, DissolvePlace.LAYER, Color(0xFFFFEE58)),
    DissolveItem("철가루", "철가루", "⛓", false, DissolvePlace.BOTTOM, Color(0xFF455A64)),
)

/** 설탕·소금처럼 녹는 물질이 다 녹는 데 걸리는 시간(실험 속 초). 따뜻할수록, 가루일수록 빨리 녹는다. */
fun dissolveSeconds(warm: Boolean, fine: Boolean): Float = (if (warm) 5f else 10f) * (if (fine) 0.5f else 1f)

/** 문제 글이 "○○을/를 물에 넣고 저으면"으로 시작할 때 그 물질을 찾는다. */
fun findDissolveKey(text: String): String? = DISSOLVE_ITEMS.firstOrNull { text.startsWith(it.key) }?.key

// 용해: 여러 가지 물질을 물에 넣고 저어서 녹는지, 가라앉는지, 뜨는지 본다. 물 온도·알갱이 크기에 따른 빠르기도 비교한다.
@Composable
fun DissolveSim(preselect: String?) {
    var item by remember(preselect) { mutableStateOf(DISSOLVE_ITEMS.firstOrNull { it.key == preselect } ?: DISSOLVE_ITEMS[0]) }
    var warm by remember { mutableStateOf(false) }
    var fine by remember { mutableStateOf(true) }
    var t by remember { mutableFloatStateOf(0f) }
    var runs by remember { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    val total = dissolveSeconds(warm, fine)
    LaunchedEffect(runs) {
        if (runs > 0) {
            t = 0f
            var last = -1L
            while (t < 14f) {
                withFrameNanos { now ->
                    if (last > 0) t += (now - last) / 1_000_000_000f * 1.5f
                    last = now
                }
            }
        }
    }
    Text("물질을 하나 골라 물에 넣고 저어 봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    ItemGrid(
        DISSOLVE_ITEMS.map { ConductorItem(it.label, it.key, it.dissolves, it.icon) },
        ConductorItem(item.label, item.key, item.dissolves, item.icon),
    ) { picked -> item = DISSOLVE_ITEMS.first { it.key == picked.key }; runs = 0; t = 0f }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = !warm, onClick = { warm = false; runs = 0; t = 0f }, label = { EmojiText("🧊 찬물") })
        FilterChip(selected = warm, onClick = { warm = true; runs = 0; t = 0f }, label = { EmojiText("♨️ 따뜻한 물") })
    }
    if (item.dissolves) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = fine, onClick = { fine = true; runs = 0; t = 0f }, label = { Text("가루") })
            FilterChip(selected = !fine, onClick = { fine = false; runs = 0; t = 0f }, label = { Text("굵은 알갱이") })
        }
    }
    Spacer(Modifier.height(6.dp))
    val started = runs > 0
    val left = if (!started) 1f else if (item.dissolves) (1f - t / total).coerceIn(0f, 1f) else 1f
    SceneImage("sim_n47", if (runs == 0) 1 else sceneFrame(t / 14f))
    Canvas(Modifier.fillMaxWidth().height(190.dp)) {
        val cx = size.width / 2f
        val cupW = 130.dp.toPx()
        val cupTop = 16.dp.toPx()
        val cupH = 150.dp.toPx()
        val waterTop = cupTop + 34.dp.toPx()
        val bottom = cupTop + cupH
        // 물
        val tint = Color(0xFFFFB74D).copy(alpha = 0.55f * (1f - left))
        drawRect(Color(0xFF81D4FA).copy(alpha = 0.45f), Offset(cx - cupW / 2f, waterTop), Size(cupW, bottom - waterTop))
        if (item.key == "분말 주스") drawRect(tint, Offset(cx - cupW / 2f, waterTop), Size(cupW, bottom - waterTop))
        // 알갱이
        val n = 26
        for (i in 0 until n) {
            val ax = ((i * 0.618f) % 1f)
            val ay = ((i * 0.381f + 0.2f) % 1f)
            val px = cx - cupW / 2f + 10.dp.toPx() + ax * (cupW - 20.dp.toPx())
            val show = if (item.dissolves) i < (n * left).toInt() + (if (left > 0f) 1 else 0) else true
            if (!show) continue
            val r = (if (item.dissolves) 3.5f * (0.4f + 0.6f * left) else 3.5f).dp.toPx()
            val py = when (item.place) {
                DissolvePlace.BOTTOM -> bottom - 6.dp.toPx() - ay * 12.dp.toPx()
                DissolvePlace.SURFACE -> waterTop + 2.dp.toPx() + ay * 5.dp.toPx()
                DissolvePlace.LAYER -> waterTop
                DissolvePlace.CLOUD -> {
                    val settle = if (started) (t / 12f).coerceIn(0f, 1f) else 1f
                    val cloudY = waterTop + 10.dp.toPx() + ay * (bottom - waterTop - 20.dp.toPx())
                    val floorY = bottom - 6.dp.toPx() - ay * 10.dp.toPx()
                    cloudY + (floorY - cloudY) * settle
                }
            }
            if (item.place == DissolvePlace.LAYER) continue
            // 젓는 동안 알갱이가 살짝 흔들린다
            val wob = if (started && t < 5f) sin(t * 6f + i) * 3.dp.toPx() else 0f
            drawCircle(item.color, r, Offset(px + wob, py))
            drawCircle(Color(0x33000000), r, Offset(px + wob, py), style = Stroke(1f))
        }
        if (item.place == DissolvePlace.LAYER) {
            drawRect(item.color.copy(alpha = 0.9f), Offset(cx - cupW / 2f, waterTop), Size(cupW, 12.dp.toPx()))
        }
        // 컵
        drawRoundRect(Color(0xFF546E7A), Offset(cx - cupW / 2f, cupTop), Size(cupW, cupH), CornerRadius(8.dp.toPx()), style = Stroke(3.dp.toPx()))
        // 숟가락(젓는 중)
        if (started && t < 5f) {
            val sx = cx + sin(t * 6f) * 24.dp.toPx()
            drawLine(Color(0xFF8D6E63), Offset(sx + 20.dp.toPx(), cupTop - 10.dp.toPx()), Offset(sx, bottom - 24.dp.toPx()), 5.dp.toPx())
        }
        val tr = measurer.measure(com.gwahakbot.app.ui.L.t("물 ${if (warm) "(따뜻한 물)" else "(찬물)"} + ${item.label}"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 12.sp))
        drawText(tr, topLeft = Offset(cx - tr.size.width / 2f, size.height - tr.size.height.toFloat()))
    }
    Spacer(Modifier.height(4.dp))
    val msg = when {
        !started -> "물질을 고르고 '넣고 젓기'를 눌러 봐요."
        item.dissolves && left > 0f -> "저으면 알갱이가 점점 작아지며 물에 퍼져요…"
        item.dissolves -> "${item.label}이(가) 물에 녹아서 보이지 않아요! 없어진 게 아니라 물속에 골고루 퍼진 거예요 (용해). " +
            "${if (warm) "따뜻한 물" else "찬물"}에서 ${if (fine) "가루" else "굵은 알갱이"}는 약 ${total.toInt()}초 걸렸어요."
        item.place == DissolvePlace.CLOUD -> "물이 뿌옇게 됐다가 시간이 지나면 가라앉아요. 녹은 게 아니에요."
        item.place == DissolvePlace.SURFACE -> "${item.label}은(는) 녹지 않고 물 위에 떠요."
        item.place == DissolvePlace.LAYER -> "${item.label}는 녹지 않고 물 위에 따로 뜨는 층을 만들어요."
        else -> "${item.label}은(는) 녹지 않고 바닥에 가라앉아요."
    }
    Text(msg, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Button(onClick = { runs += 1 }) { Text(if (runs == 0) "넣고 젓기" else "다시 해보기") }
}


/** 문제 글에서 (물 g, 설탕 g)을 읽는다. 없으면 null. */
fun parseSolutionMass(text: String): Pair<Int, Int>? {
    val w = Regex("""물\s*(\d+)\s*g""").find(text)?.groupValues?.get(1)?.toIntOrNull() ?: return null
    val s = Regex("""설탕\s*(\d+)\s*g""").find(text)?.groupValues?.get(1)?.toIntOrNull() ?: return null
    return w to s
}

// 설탕물의 질량: 설탕이 물에 녹아 보이지 않아도 전체 질량은 물 + 설탕이다.
@Composable
fun SolutionMassSim(waterG: Int, sugarG: Int) {
    var mixed by remember(waterG, sugarG) { mutableStateOf(false) }
    val measurer = rememberTextMeasurer()
    Text("물 $waterG g에 설탕 $sugarG g을 넣고 저어서 모두 녹여요. 전체 질량은 어떻게 될까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    val sp = rememberSceneProgress(mixed, 4f)
    SceneImage("sim_n48", if (!mixed) 1 else sceneFrame(sp).coerceAtLeast(2))
    Canvas(Modifier.fillMaxWidth().height(200.dp)) {
        val colW = size.width / 2f
        val boxW = 96.dp.toPx()
        for (i in 0..1) {
            val cx = colW * i + colW / 2f
            val top = 24.dp.toPx()
            val h = 110.dp.toPx()
            drawRoundRect(Color(0xFF546E7A), Offset(cx - boxW / 2f, top), Size(boxW, h), CornerRadius(8.dp.toPx()), style = Stroke(3.dp.toPx()))
            val waterTop = top + 36.dp.toPx()
            drawRect(Color(0xFF81D4FA).copy(alpha = 0.5f), Offset(cx - boxW / 2f + 2.dp.toPx(), waterTop), Size(boxW - 4.dp.toPx(), h - 38.dp.toPx()))
            if (i == 0 && !mixed) {
                // 바닥에 쌓인 설탕
                drawRect(Color.White, Offset(cx - 28.dp.toPx(), top + h - 14.dp.toPx()), Size(56.dp.toPx(), 12.dp.toPx()))
                drawRect(Color(0x33000000), Offset(cx - 28.dp.toPx(), top + h - 14.dp.toPx()), Size(56.dp.toPx(), 12.dp.toPx()), style = Stroke(1f))
            }
        }
        val l1 = measurer.measure(com.gwahakbot.app.ui.L.t(if (mixed) "섞기 전" else "넣기 전"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 13.sp, fontWeight = FontWeight.Bold))
        drawText(l1, topLeft = Offset(colW / 2f - l1.size.width / 2f, 4.dp.toPx() - 2.dp.toPx()))
        val l2 = measurer.measure(com.gwahakbot.app.ui.L.t("녹인 뒤"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 13.sp, fontWeight = FontWeight.Bold))
        drawText(l2, topLeft = Offset(colW * 1.5f - l2.size.width / 2f, 4.dp.toPx() - 2.dp.toPx()))
        val beforeTxt = measurer.measure(com.gwahakbot.app.ui.L.t("물 $waterG g + 설탕 $sugarG g"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 13.sp))
        drawText(beforeTxt, topLeft = Offset(colW / 2f - beforeTxt.size.width / 2f, 142.dp.toPx()))
        val afterTxt = measurer.measure(com.gwahakbot.app.ui.L.t(if (mixed) "설탕물 ${waterG + sugarG} g" else "? g"), TextStyle(color = androidx.compose.ui.graphics.Color(0xFFE2E8F0), fontSize = 16.sp, fontWeight = FontWeight.Bold))
        drawText(afterTxt, topLeft = Offset(colW * 1.5f - afterTxt.size.width / 2f, 142.dp.toPx()))
    }
    Spacer(Modifier.height(4.dp))
    Text(
        if (!mixed) "버튼을 누르면 설탕을 녹여요."
        else "설탕이 눈에 안 보여도 사라진 게 아니에요. 설탕물의 질량 = 물 $waterG g + 설탕 $sugarG g = ${waterG + sugarG} g",
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { mixed = !mixed }) { Text(if (!mixed) "저어서 녹이기" else "처음으로") }
}
