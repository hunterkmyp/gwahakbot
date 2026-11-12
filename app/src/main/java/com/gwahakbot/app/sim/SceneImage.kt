package com.gwahakbot.app.sim

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** 제미나이로 그린 장면 이미지(sim_nXX_1..6)를 frame(1..6)에 맞춰 부드럽게 바꿔 보여 준다. */
@Composable
fun SceneImage(prefix: String, frame: Int, count: Int = 6) {
    val ctx = LocalContext.current
    val f = frame.coerceIn(1, count)
    Box(Modifier.fillMaxWidth().padding(bottom = 6.dp), contentAlignment = Alignment.Center) {
        Crossfade(targetState = f, label = "scene") { n ->
            val id = ctx.resources.getIdentifier("${prefix}_$n", "drawable", ctx.packageName)
            if (id != 0) {
                Image(
                    painter = painterResource(id),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1.3f).clip(RoundedCornerShape(20.dp)),
                )
            }
        }
    }
}

/** 시간 진행(0..1)을 장면 번호(1..count)로 바꾼다. */
fun sceneFrame(progress: Float, count: Int = 6): Int = (1 + (progress.coerceIn(0f, 1f) * count).toInt()).coerceIn(1, count)
/** active가 켜지면 seconds초 동안 0→1로 자라는 진행률. 꺼지면 0으로 돌아간다. */
@Composable
fun rememberSceneProgress(active: Boolean, seconds: Float = 4f): Float {
    var p by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(active) {
        p = 0f
        if (active) {
            var last = -1L
            while (p < 1f) {
                withFrameNanos { now ->
                    if (last > 0) p = (p + (now - last) / 1_000_000_000f / seconds).coerceAtMost(1f)
                    last = now
                }
            }
        }
    }
    return p
}
