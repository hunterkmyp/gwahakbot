package com.gwahakbot.app.ui

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp

// 마스코트 그림 자리. assets/mascots/<id>_<표정>.webp 가 있으면 그 그림을(표정 그림이 없으면 default),
// 그것도 없으면 색 동그라미 + 이름 첫 글자를 보여 준다. 그림 파일만 넣으면 코드 수정 없이 바뀐다.
// 표정: default, happy, cheer, sad, surprised
private val placeholderColors = mapOf(
    "photy" to Color(0xFFFFC83D),
    "elec" to Color(0xFF3B82F6),
    "celly" to Color(0xFFF8B4C8),
    "vault" to Color(0xFF8B5CF6),
    "boyle" to Color(0xFFFF7F6B),
    "luna" to Color(0xFFA79BC4),
    "clou" to Color(0xFFBFE3F5),
    "pi" to Color(0xFF9C6B3F),
    "force" to Color(0xFFFF9330),
    "echo" to Color(0xFF7ED9C0)
)

private fun loadMascotImage(context: Context, mascotId: String, expression: String): ImageBitmap? {
    fun load(name: String): ImageBitmap? = try {
        context.assets.open("mascots/$name.webp").use { stream ->
            BitmapFactory.decodeStream(stream)?.asImageBitmap()
        }
    } catch (e: Exception) {
        null
    }
    return load("${mascotId}_$expression") ?: load("${mascotId}_default")
}

@Composable
fun MascotAvatar(
    mascotId: String,
    nameKo: String,
    size: Dp,
    modifier: Modifier = Modifier,
    expression: String = "default"
) {
    val context = LocalContext.current
    val image: ImageBitmap? = remember(mascotId, expression) {
        loadMascotImage(context, mascotId, expression)
    }
    if (image != null) {
        Image(bitmap = image, contentDescription = nameKo, modifier = modifier.size(size))
    } else {
        val color = placeholderColors[mascotId] ?: Color(0xFFB0B0B0)
        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = nameKo.take(1),
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.45f).sp,
                color = if (color.luminance() > 0.5f) Color(0xFF202020) else Color.White
            )
        }
    }
}
