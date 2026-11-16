package com.gwahakbot.app.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// 문제 설명 그림 자리. assets/question_images/<문항 ID>.webp 가 있으면 보여 주고, 없으면 아무것도 그리지 않는다.
// 문항 ID는 바뀌지 않으므로, 그림 파일만 넣으면 코드와 데이터를 고치지 않아도 나타난다.
// 아이에게 보이지 않게 숨기는 문항 (그림 파일은 그대로 두고 화면에서만 가린다).
// kid_e_che_0082는 2026-10-27 어른이 실험하고 아이가 지켜보는 그림으로 다시 만들어 숨김을 풀었다.
private val HIDDEN_IMAGE_IDS = emptySet<String>()

@Composable
fun QuestionImage(questionId: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val image: ImageBitmap? = remember(questionId) {
        if (questionId in HIDDEN_IMAGE_IDS) return@remember null
        try {
            context.assets.open("question_images/$questionId.webp").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        } catch (e: Exception) {
            null
        }
    }
    if (image != null) {
        Image(
            bitmap = image,
            contentDescription = L.t("문제 그림"),
            contentScale = ContentScale.Fit,
            modifier = modifier
                .fillMaxWidth()
                .heightIn(max = 240.dp)
        )
    }
}
