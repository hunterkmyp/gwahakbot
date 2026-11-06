package com.gwahakbot.app.room

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp

// 실험실 벽지 10종. 상점에서 팔지 않고, 실험실 화면에서 언제든 무료로 바꾼다.
// 그림 파일 없이 코드로 그려서 화면 크기가 달라도 깨지지 않는다.
// 무늬는 연하게 해서 가구·마스코트·말풍선이 잘 보이게 한다.

data class Wallpaper(val id: String, val name: String, val emoji: String)

const val DEFAULT_WALLPAPER = "wall_sky"

val WALLPAPERS: List<Wallpaper> = listOf(
    Wallpaper("wall_sky", "하늘색 기본 벽", "🩵"),
    Wallpaper("wall_stripe", "크림 줄무늬", "🍦"),
    Wallpaper("wall_dots", "민트 물방울", "🫧"),
    Wallpaper("wall_check", "딸기우유 체크", "🍓"),
    Wallpaper("wall_rainbow", "무지개 띠", "🌈"),
    Wallpaper("wall_cloud", "뭉게구름 하늘", "res:ic_u5_101"),
    Wallpaper("wall_forest", "초록 숲속", "res:ic_u5_102"),
    Wallpaper("wall_lemon", "레몬 지그재그", "res:ic_u5_103"),
    Wallpaper("wall_galaxy", "보랏빛 행성", "res:ic_u5_104"),
    Wallpaper("wall_night", "반짝 밤하늘", "res:ic_u5_105"),
)

fun wallpaperOf(id: String?): Wallpaper = WALLPAPERS.firstOrNull { it.id == id } ?: WALLPAPERS.first()

/** 벽 한 면을 고른 벽지로 칠한다. */
@Composable
fun WallpaperFill(id: String?, modifier: Modifier = Modifier) {
    val wp = wallpaperOf(id)
    Canvas(modifier) {
        when (wp.id) {
            "wall_stripe" -> stripes()
            "wall_dots" -> dots()
            "wall_check" -> check()
            "wall_rainbow" -> rainbow()
            "wall_cloud" -> clouds()
            "wall_forest" -> forest()
            "wall_lemon" -> zigzag()
            "wall_galaxy" -> galaxy()
            "wall_night" -> night()
            else -> drawRect(Color(0xFFE3F3FF))
        }
    }
}

private fun DrawScope.stripes() {
    drawRect(Color(0xFFFFF6E5))
    val w = 18.dp.toPx()
    var x = 0f
    while (x < size.width) {
        drawRect(Color(0xFFFFE4C4), topLeft = Offset(x, 0f), size = Size(w, size.height))
        x += w * 2
    }
}

private fun DrawScope.dots() {
    drawRect(Color(0xFFE6FAF3))
    val gap = 28.dp.toPx()
    val r = 4.dp.toPx()
    var row = 0
    var y = gap / 2
    while (y < size.height) {
        var x = if (row % 2 == 0) gap / 2 else gap
        while (x < size.width) {
            drawCircle(Color(0xFFB8EAD8), r, Offset(x, y))
            x += gap
        }
        y += gap * 0.8f
        row++
    }
}

private fun DrawScope.check() {
    drawRect(Color(0xFFFFF0F3))
    val c = 22.dp.toPx()
    val band = Color(0x33FF8FA8)
    var p = 0f
    while (p < size.width) { drawRect(band, Offset(p, 0f), Size(c, size.height)); p += c * 2 }
    p = 0f
    while (p < size.height) { drawRect(band, Offset(0f, p), Size(size.width, c)); p += c * 2 }
}

private fun DrawScope.rainbow() {
    val colors = listOf(
        Color(0xFFFFE3E3), Color(0xFFFFEED9), Color(0xFFFFF8D6),
        Color(0xFFE5F8DD), Color(0xFFDDEFFF), Color(0xFFE4E2FF), Color(0xFFF3E3FF),
    )
    val h = size.height / colors.size
    colors.forEachIndexed { i, c -> drawRect(c, Offset(0f, i * h), Size(size.width, h + 1f)) }
}

private fun DrawScope.clouds() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFB9E2FF), Color(0xFFE8F6FF))))
    val white = Color(0xCCFFFFFF)
    fun cloud(cx: Float, cy: Float, s: Float) {
        drawCircle(white, s, Offset(cx, cy))
        drawCircle(white, s * 0.8f, Offset(cx - s, cy + s * 0.2f))
        drawCircle(white, s * 0.8f, Offset(cx + s, cy + s * 0.2f))
    }
    val u = 1.dp.toPx()
    cloud(size.width * 0.55f, size.height * 0.22f, 16 * u)
    cloud(size.width * 0.85f, size.height * 0.48f, 12 * u)
    cloud(size.width * 0.25f, size.height * 0.62f, 13 * u)
    cloud(size.width * 0.70f, size.height * 0.80f, 10 * u)
}

private fun DrawScope.forest() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFE9F7E1), Color(0xFFD3EEC4))))
    val leaf = Color(0x4D6BBF59)
    val gap = 34.dp.toPx()
    var row = 0
    var y = gap / 2
    while (y < size.height) {
        var x = if (row % 2 == 0) gap / 2 else gap
        while (x < size.width) {
            drawOval(leaf, Offset(x - 5.dp.toPx(), y - 9.dp.toPx()), Size(10.dp.toPx(), 18.dp.toPx()))
            x += gap
        }
        y += gap
        row++
    }
}

private fun DrawScope.zigzag() {
    drawRect(Color(0xFFFFFBE0))
    val step = 14.dp.toPx()
    val amp = 6.dp.toPx()
    val gapY = 30.dp.toPx()
    var y = gapY / 2
    while (y < size.height) {
        val path = Path().apply {
            moveTo(0f, y)
            var x = 0f
            var up = true
            while (x < size.width) {
                x += step
                lineTo(x, if (up) y - amp else y)
                up = !up
            }
        }
        drawPath(path, Color(0xFFFFE27A), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx()))
        y += gapY
    }
}

private fun DrawScope.galaxy() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFE6DCFF), Color(0xFFF4EEFF))))
    val u = 1.dp.toPx()
    val planets = listOf(
        Triple(0.58f, 0.25f, Color(0x66B79CFF)),
        Triple(0.86f, 0.62f, Color(0x55FFB3D9)),
        Triple(0.30f, 0.70f, Color(0x5593D3FF)),
    )
    planets.forEachIndexed { i, (fx, fy, c) ->
        val center = Offset(size.width * fx, size.height * fy)
        val r = (10 + i * 3) * u
        drawCircle(c, r, center)
        drawOval(
            Color(0x55A08CE0),
            Offset(center.x - r * 1.7f, center.y - r * 0.35f),
            Size(r * 3.4f, r * 0.7f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2 * u),
        )
    }
}

private fun DrawScope.night() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF2B3A67), Color(0xFF46578C))))
    val u = 1.dp.toPx()
    // 고정된 자리의 별(매번 같은 모양)
    val stars = listOf(
        0.42f to 0.10f, 0.62f to 0.18f, 0.80f to 0.08f, 0.93f to 0.30f, 0.50f to 0.36f,
        0.70f to 0.45f, 0.36f to 0.55f, 0.88f to 0.62f, 0.58f to 0.70f, 0.26f to 0.82f,
        0.76f to 0.86f, 0.46f to 0.92f, 0.14f to 0.68f, 0.20f to 0.40f,
    )
    stars.forEachIndexed { i, (fx, fy) ->
        drawCircle(Color(0xCCFFF6C2), if (i % 3 == 0) 2.5f * u else 1.5f * u, Offset(size.width * fx, size.height * fy))
    }
}
