package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import com.gwahakbot.app.ui.EmojiText
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

/** 볼록 렌즈의 초점 거리(칸). */
const val LENS_FOCUS = 3f

/** 종이를 렌즈에서 [d]칸 떨어뜨렸을 때 햇빛 점의 크기(0=가장 작고 밝음). 초점에서 가장 작다. */
fun spotSize(d: Float): Float = abs(d - LENS_FOCUS) / LENS_FOCUS

/** 렌즈에서 [d]칸 떨어진 글자의 상 크기 배율. 초점 안쪽은 바로 선 확대, 바깥쪽은 뒤집힌 상. */
fun lensMagnification(d: Float): Float =
    if (d < LENS_FOCUS) LENS_FOCUS / (LENS_FOCUS - d) else LENS_FOCUS / (d - LENS_FOCUS)

fun lensInverted(d: Float): Boolean = d > LENS_FOCUS

@Composable
fun LensSim(mode: LensMode) {
    when (mode) {
        LensMode.FOCUS -> LensFocus()
        LensMode.MAGNIFY -> LensMagnify()
    }
}

// 햇빛 모으기: 종이를 렌즈에서 멀리/가까이 하면 빛 점의 크기가 변한다. (종이를 태우지는 않는다.)
@Composable
private fun LensFocus() {
    val dists = listOf(1f to "렌즈 가까이", 3f to "초점 거리", 6f to "더 멀리")
    var pick by remember { mutableIntStateOf(1) }
    val d = dists[pick].first
    Text("볼록 렌즈로 햇빛을 모아 종이에 비춰요. 종이를 렌즈에서 얼마나 떨어뜨리면 가장 작고 밝은 점이 생길까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    SceneImage("sim_n19", intArrayOf(3, 5, 4)[pick.coerceIn(0, 2)])
    Canvas(Modifier.fillMaxWidth().height(180.dp)) {
        val lx = size.width * 0.3f
        val cy = size.height / 2f
        val unit = size.width * 0.1f
        // 햇빛(평행한 빛 5줄)과 렌즈
        val ys = listOf(-40f, -20f, 0f, 20f, 40f).map { it.dp.toPx() }
        val px = lx + d * unit
        val spot = (spotSize(d) * 40.dp.toPx()).coerceAtLeast(3.dp.toPx())
        val focusX = lx + LENS_FOCUS * unit
        ys.forEach { y ->
            drawLine(Color(0xFFFFB300), Offset(6.dp.toPx(), cy + y), Offset(lx, cy + y), strokeWidth = 2.dp.toPx())
            // 렌즈를 지나면 초점으로 모였다가 다시 퍼진다.
            val ex = size.width - 10.dp.toPx()
            val slope = -y / (focusX - lx)
            drawLine(Color(0xFFFFB300), Offset(lx, cy + y), Offset(ex, cy + y + slope * (ex - lx)), strokeWidth = 1.5f.dp.toPx())
        }
        drawOval(Color(0xFF81D4FA), Offset(lx - 7.dp.toPx(), cy - 52.dp.toPx()), androidx.compose.ui.geometry.Size(14.dp.toPx(), 104.dp.toPx()))
        // 종이
        drawRect(Color(0xFFFFFDE7), Offset(px - 3.dp.toPx(), cy - 56.dp.toPx()), androidx.compose.ui.geometry.Size(6.dp.toPx(), 112.dp.toPx()))
        drawCircle(Color(0xFFFFE082), spot, Offset(px, cy))
        drawCircle(Color(0xFFFF6F00), spot * 0.5f, Offset(px, cy))
    }
    Spacer(Modifier.height(8.dp))
    Text(
        if (pick == 1) "초점 거리에서 빛이 한 점에 모여 가장 작고 밝은 점이 생겨요."
        else "초점보다 가깝거나 멀면 빛이 퍼져서 점이 더 크고 흐려요.",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    EmojiText("⚠ 돋보기로 해를 직접 보거나 사람·동물에게 햇빛을 모으면 위험해요.", style = MaterialTheme.typography.bodyMedium)
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        dists.forEachIndexed { i, (_, label) -> FilterChip(selected = pick == i, onClick = { pick = i }, label = { Text(label) }) }
    }
}

// 확대하기: 렌즈를 글자에 가까이 대면 크게, 멀리 하면 뒤집혀 보인다.
@Composable
private fun LensMagnify() {
    val dists = listOf(1.5f to "글자에 가까이", 4.5f to "조금 멀리", 9f to "아주 멀리")
    var pick by remember { mutableIntStateOf(0) }
    SceneImage("sim_n20", intArrayOf(3, 4, 5)[pick.coerceIn(0, 2)])
    val d = dists[pick].first
    val m = lensMagnification(d)
    val inv = lensInverted(d)
    Text("돋보기를 글자에서 점점 멀리 해 봐요. 글자는 어떻게 보일까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(false, true).forEach { through ->
            Box(
                Modifier.weight(1f).height(150.dp).clip(RoundedCornerShape(14.dp))
                    .background(if (through) Color(0xFFE1F5FE) else Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (through) "렌즈로 본 모습" else "그냥 본 모습",
                    fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155),
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp)
                )
                Text(
                    "가나",
                    fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A),
                    modifier = if (through) Modifier.graphicsLayer(
                        scaleX = m.coerceAtMost(2.5f) * (if (inv) -1f else 1f),
                        scaleY = m.coerceAtMost(2.5f) * (if (inv) -1f else 1f)
                    ) else Modifier
                )
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(
        when {
            !inv -> "렌즈가 가까우면 글자가 바로 선 채로 ${"%.1f".format(m)}배 크게 보여요."
            m >= 1f -> "렌즈를 초점보다 멀리 하면 글자가 거꾸로 뒤집혀 보여요."
            else -> "더 멀리 하면 뒤집힌 글자가 작아져요."
        },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        dists.forEachIndexed { i, (_, label) -> FilterChip(selected = pick == i, onClick = { pick = i }, label = { Text(label) }) }
    }
}
