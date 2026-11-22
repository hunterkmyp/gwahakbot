package com.gwahakbot.app.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.ui.L
import kotlin.math.abs
import kotlin.math.hypot

// 빛 반사(벽돌깨기 방식): 손가락으로 거울을 옮겨 빛을 튕겨 올려 구름을 걷어 낸다.
// 빛은 벽·구름에 부딪히면 "들어온 각도 = 나가는 각도"로 튕긴다(반사의 법칙). 지나온 빛길이 점선으로 남는다.
// 초급: 구름 3줄·느림·넓은 거울 / 중급: 4줄 / 고급: 5줄·빠름·좁은 거울

private enum class LightLevel(val label: String, val desc: String, val rows: Int, val speed: Float, val paddle: Float) {
    EASY("초급", "구름 3줄, 빛이 느리고 거울이 넓어요", 3, 0.55f, 0.32f),
    NORMAL("중급", "구름 4줄", 4, 0.7f, 0.26f),
    HARD("고급", "구름 5줄, 빛이 빠르고 거울이 좁아요", 5, 0.88f, 0.2f),
}

/** 화면과 분리한 공 상태(좌표는 판 너비 1 기준, 높이 aspect). */
private class LightState(val rows: Int, val cols: Int, val speed: Float, val paddleW: Float, val aspect: Float) {
    var px = 0.5f
    var bx = 0.5f; var by = aspect - 0.12f
    var vx = 0.35f; var vy = -1f
    var launched = false
    var lives = 3
    val bricks = BooleanArray(rows * cols) { true }
    val trail = ArrayDeque<Offset>()
    val brickH = 0.06f
    val top = 0.08f
    val radius = 0.018f

    fun norm() { val l = hypot(vx, vy); vx /= l; vy /= l }

    /** dt초 진행. 공을 놓치면 false. */
    fun step(dt: Float): Boolean {
        if (!launched) { bx = px; by = aspect - 0.12f; return true }
        norm()
        bx += vx * speed * dt; by += vy * speed * dt
        if (bx < radius) { bx = radius; vx = abs(vx) }
        if (bx > 1 - radius) { bx = 1 - radius; vx = -abs(vx) }
        if (by < radius) { by = radius; vy = abs(vy) }
        // 거울(판 아래)
        val py = aspect - 0.08f
        if (vy > 0 && by + radius >= py && by < py + 0.02f && abs(bx - px) <= paddleW / 2 + radius) {
            by = py - radius
            // 거울 가운데서 멀수록 옆으로 더 기울어진다(겨냥할 수 있게).
            val off = ((bx - px) / (paddleW / 2)).coerceIn(-1f, 1f)
            vx = off * 0.9f; vy = -1f
        }
        // 구름
        val bw = 1f / cols
        for (i in bricks.indices) {
            if (!bricks[i]) continue
            val r = i / cols; val c = i % cols
            val x0 = c * bw; val y0 = top + r * brickH
            if (bx + radius > x0 && bx - radius < x0 + bw && by + radius > y0 && by - radius < y0 + brickH) {
                bricks[i] = false
                // 어느 면에 부딪혔는지에 따라 반사
                val overlapX = minOf(bx + radius - x0, x0 + bw - (bx - radius))
                val overlapY = minOf(by + radius - y0, y0 + brickH - (by - radius))
                if (overlapX < overlapY) vx = -vx else vy = -vy
                break
            }
        }
        trail.addLast(Offset(bx, by)); while (trail.size > 40) trail.removeFirst()
        if (by > aspect + radius) { lives--; launched = false; trail.clear(); return false }
        return true
    }

    fun cleared() = bricks.none { it }
}

@Composable
fun LightGame(onExit: () -> Unit, pay: (onPaid: () -> Unit) -> Unit) {
    var level by remember { mutableStateOf<LightLevel?>(null) }
    var seed by remember { mutableIntStateOf(0) }
    val lv = level
    if (lv == null) {
        LevelPickerScreen(
            L.t("빛 반사"), L.t("거울을 옮겨 빛을 튕겨 구름을 걷어 내요"),
            LightLevel.entries.mapIndexed { i, l -> LevelOption(l.label, l.desc, LEVEL_COLORS[i]) },
            onPick = { i -> pay { level = LightLevel.entries[i]; seed++ } }, onExit = onExit,
        )
        return
    }
    val aspect = 1.45f
    val st = remember(seed) { LightState(lv.rows, 6, lv.speed, lv.paddle, aspect) }
    var frame by remember(seed) { mutableIntStateOf(0) }
    var over by remember(seed) { mutableStateOf(false) }

    LaunchedEffect(seed) {
        var last = 0L
        while (!over) {
            withFrameNanos { t ->
                val dt = if (last == 0L) 0f else ((t - last) / 1e9f).coerceAtMost(0.05f)
                last = t
                st.step(dt)
                if (st.lives <= 0 || st.cleared()) over = true
                frame++
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        // 하트·안내 문구는 공이 놓칠 때만 바뀌므로, 놓친 횟수와 발사 여부를 읽어 다시 그린다.
        if (frame < 0) return@Column
        GameHeader(L.t("빛 반사") + " · " + L.t(lv.label), "♥".repeat(st.lives.coerceAtLeast(0)), onExit)
        if (over) {
            ResultPanel(
                if (st.cleared()) L.t("구름을 모두 걷어 냈어요!") else L.t("빛을 놓쳤어요"),
                L.t("빛은 거울이나 벽에 부딪히면 들어온 각도와 같은 각도로 튕겨 나가요. 이것을 반사라고 해요."),
                onAgain = { pay { seed++ } }, onExit = onExit,
            )
            return@Column
        }
        Text(
            if (!st.launched) L.t("화면을 눌러 빛을 쏘아요. 거울은 손가락으로 옮겨요") else L.t("들어온 각도 = 나가는 각도"),
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(8.dp),
        )
        Box(
            Modifier.fillMaxWidth().weight(1f).padding(12.dp).clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF4A6FA8), Color(0xFF8DB4E2))))
                .pointerInput(seed) {
                    detectDragGestures { change, _ -> st.px = (change.position.x / size.width).coerceIn(st.paddleW / 2, 1 - st.paddleW / 2) }
                }
                .pointerInput(seed) {
                    detectTapGestures { pos ->
                        st.px = (pos.x / size.width).coerceIn(st.paddleW / 2, 1 - st.paddleW / 2)
                        if (!st.launched) { st.launched = true; st.vx = 0.35f; st.vy = -1f }
                    }
                },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                if (frame < 0) return@Canvas
                val w = size.width
                val scale = minOf(w, size.height / aspect)
                val ox = (w - scale) / 2
                fun X(v: Float) = ox + v * scale
                fun Y(v: Float) = v * scale
                // 구름
                val bw = 1f / st.cols
                for (i in st.bricks.indices) {
                    if (!st.bricks[i]) continue
                    val r = i / st.cols; val c = i % st.cols
                    drawRoundRect(
                        color = listOf(Color(0xFFECEFF1), Color(0xFFCFD8DC), Color(0xFFB0BEC5), Color(0xFF90A4AE), Color(0xFF78909C))[r % 5],
                        topLeft = Offset(X(c * bw) + 3, Y(st.top + r * st.brickH) + 3),
                        size = Size(bw * scale - 6, st.brickH * scale - 6),
                        cornerRadius = CornerRadius(18f, 18f),
                    )
                }
                // 빛길(점선)
                val pts = st.trail.toList()
                for (k in 1 until pts.size) {
                    drawLine(
                        Color(0x88FFF59D), Offset(X(pts[k - 1].x), Y(pts[k - 1].y)), Offset(X(pts[k].x), Y(pts[k].y)),
                        strokeWidth = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                    )
                }
                // 빛
                drawCircle(Color(0x55FFEB3B), radius = st.radius * scale * 2.4f, center = Offset(X(st.bx), Y(st.by)))
                drawCircle(Color(0xFFFFF176), radius = st.radius * scale, center = Offset(X(st.bx), Y(st.by)))
                // 거울
                val py = aspect - 0.08f
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFFB0BEC5), Color.White, Color(0xFFB0BEC5))),
                    topLeft = Offset(X(st.px - st.paddleW / 2), Y(py)),
                    size = Size(st.paddleW * scale, 0.022f * scale),
                    cornerRadius = CornerRadius(10f, 10f),
                )
            }
        }
    }
}
