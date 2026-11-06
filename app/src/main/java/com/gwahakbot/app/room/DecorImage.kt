package com.gwahakbot.app.room

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// 소품·가구·스킨 그림. assets/room/<폴더>/<id>.webp 가 있으면 그 그림을, 없으면 같은 크기의 빈 자리를 보여 준다.
// 그림 파일만 넣으면 코드 수정 없이 바뀐다(마스코트 그림 MascotAvatar와 같은 방식).
// 폴더: items(방·마스코트 소품, 가구 9개, 태극기 액자), skins(월별 가구 스킨), holiday(기념일 장식), shop(상점 배경·주인).
// trim: 그림 둘레의 투명 여백을 잘라 낸다. 가구 그림은 아래에 여백이 있어 바닥에서 떠 보이므로 방 장면에서 잘라 쓴다.

/** 그림을 읽어 기억해 둔다. trim이면 투명 여백을 잘라 낸 그림을 준다. 없으면 null. */
@Composable
fun rememberDecorBitmap(id: String, folder: String = "items", trim: Boolean = false): ImageBitmap? {
    val context = LocalContext.current
    return remember(folder, id, trim) {
        try {
            context.assets.open("room/$folder/$id.webp").use { BitmapFactory.decodeStream(it) }
                ?.let { if (trim) trimTransparent(it) else it }
                ?.asImageBitmap()
        } catch (e: Exception) {
            null
        }
    }
}

/** 둘레의 거의 투명한 줄(알파 16 이하)을 잘라 낸다. 전부 투명하면 그대로 둔다. */
internal fun trimTransparent(b: Bitmap): Bitmap {
    val w = b.width
    val h = b.height
    val px = IntArray(w * h)
    b.getPixels(px, 0, w, 0, 0, w, h)
    var top = h
    var bottom = -1
    var left = w
    var right = -1
    for (y in 0 until h) {
        val row = y * w
        for (x in 0 until w) {
            if ((px[row + x] ushr 24) > 16) {
                if (y < top) top = y
                if (y > bottom) bottom = y
                if (x < left) left = x
                if (x > right) right = x
            }
        }
    }
    if (bottom < 0) return b
    return Bitmap.createBitmap(b, left, top, right - left + 1, bottom - top + 1)
}

@Composable
fun DecorImage(
    id: String,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    folder: String = "items",
    alignment: Alignment = Alignment.Center,
    trim: Boolean = false,
) {
    val image = rememberDecorBitmap(id, folder, trim)
    if (image != null) {
        Image(
            bitmap = image,
            contentDescription = null,
            modifier = modifier.size(size),
            contentScale = ContentScale.Fit,
            alignment = alignment,
        )
    } else {
        Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {}
    }
}
