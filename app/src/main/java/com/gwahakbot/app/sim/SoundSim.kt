package com.gwahakbot.app.sim

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** 줄의 떨림 빠르기(Hz). 가늘수록, 팽팽할수록 빨라서 높은 소리가 난다. */
fun stringFreq(thin: Boolean, tight: Boolean): Float =
    200f * (if (thin) 1.6f else 1f) * (if (tight) 1.5f else 1f)

/** 북을 친 세기(0~1)에 따른 쌀알의 최대 높이(0~1). 세게 칠수록 크게 떨려서 높이 튄다. */
fun grainHeight(strength: Float): Float = (strength * strength).coerceIn(0f, 1f)

/** 쌀알이 튀어 오른 높이(0~1): t초 뒤. 올라갔다가 내려오며, 한 번 튀고 나면 0. */
fun grainOffset(strength: Float, t: Float, delay: Float): Float {
    val local = t - delay
    if (local <= 0f) return 0f
    val duration = 0.5f + 0.4f * strength
    if (local >= duration) return 0f
    val x = local / duration
    return grainHeight(strength) * 4f * x * (1f - x)
}

fun pitchLabel(freq: Float): String = when {
    freq >= 400f -> "높은 소리"
    freq <= 250f -> "낮은 소리"
    else -> "중간 높이의 소리"
}

// 짧은 사인파 음을 낸다. 소리를 낼 수 없는 기기에서는 조용히 넘어간다.
private fun playTone(freqHz: Int, volume: Float, ms: Int = 600) {
    Thread {
        try {
            val sampleRate = 22050
            val n = sampleRate * ms / 1000
            val buf = ShortArray(n) { i ->
                val env = min(1f, min(i / 300f, (n - i) / 3000f))
                (sin(2.0 * PI * freqHz * i / sampleRate) * env * volume * 0.5 * Short.MAX_VALUE).toInt().toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(n * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buf, 0, n)
            track.play()
            Thread.sleep(ms + 150L)
            track.release()
        } catch (e: Throwable) {
            // 소리가 안 나도 실험 그림은 그대로 보인다.
        }
    }.start()
}

@Composable
fun SoundSim(mode: SoundMode) {
    when (mode) {
        SoundMode.DRUM -> DrumSim()
        SoundMode.STRING -> StringSim()
    }
}

// 북 실험: 세게 치면 쌀알이 높이 튀고 소리도 크다.
@Composable
private fun DrumSim() {
    var strength by remember { mutableFloatStateOf(0f) }
    var t by remember { mutableFloatStateOf(10f) }
    var hits by remember { mutableIntStateOf(0) }
    LaunchedEffect(hits) {
        if (hits > 0) {
            t = 0f
            var last = -1L
            while (t < 1.6f) {
                withFrameNanos { now ->
                    if (last > 0) t += (now - last) / 1_000_000_000f
                    last = now
                }
            }
        }
    }
    val delays = remember { floatArrayOf(0f, 0.04f, 0.02f, 0.07f, 0.01f, 0.05f, 0.03f) }
    SceneImage("sim_n12", if (hits == 0) 1 else if (t < 2.5f) (if (strength > 0.5f) 4 else 3) else 6)
    Canvas(Modifier.fillMaxWidth().height(220.dp)) {
        val bw = size.width * 0.6f
        val left = (size.width - bw) / 2f
        val skinY = size.height * 0.7f
        val maxJump = size.height * 0.55f
        // 북통과 북 가죽
        drawRoundRect(Color(0xFFC96B3C), Offset(left, skinY), Size(bw, size.height * 0.28f), CornerRadius(10.dp.toPx()))
        drawRoundRect(Color(0xFFF6E7C8), Offset(left - 4.dp.toPx(), skinY - 8.dp.toPx()), Size(bw + 8.dp.toPx(), 12.dp.toPx()), CornerRadius(6.dp.toPx()))
        // 쌀알
        delays.forEachIndexed { i, d ->
            val x = left + bw * (0.12f + 0.76f * i / (delays.size - 1))
            val up = grainOffset(strength, t, d) * maxJump
            drawCircle(Color(0xFFFFFDF5), 6.dp.toPx(), Offset(x, skinY - 14.dp.toPx() - up))
            drawCircle(Color(0xFFBDBDBD), 6.dp.toPx(), Offset(x, skinY - 14.dp.toPx() - up), style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
        }
        // 소리 물결: 세기에 따라 커진다.
        if (t < 1.2f && strength > 0f) {
            val r = (24 + 70 * strength) * (0.4f + t)
            drawCircle(Color(0x558E24AA), r.dp.toPx(), Offset(size.width - 40.dp.toPx(), 40.dp.toPx()), style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()))
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(
        when {
            hits == 0 -> "북 위에 쌀알을 올려 놓았어요. 북을 쳐 볼까요?"
            strength > 0.6f -> "세게 쳤어요! 북이 크게 떨려서 쌀알이 높이 튀고, 큰 소리가 나요."
            else -> "살살 쳤어요. 북이 조금 떨려서 쌀알이 조금만 튀고, 작은 소리가 나요."
        },
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { strength = 0.35f; hits += 1; playTone(160, 0.25f) }) { Text("살살 치기") }
        Button(onClick = { strength = 1f; hits += 1; playTone(160, 1f) }) { Text("세게 치기") }
    }
}

// 줄 실험: 가늘고 팽팽할수록 빨리 떨려서 높은 소리가 난다. 떨림이 느리게 보이도록 천천히 그린다.
@Composable
private fun StringSim() {
    var thin by remember { mutableStateOf(false) }
    var tight by remember { mutableStateOf(false) }
    var t by remember { mutableFloatStateOf(10f) }
    var plucks by remember { mutableIntStateOf(0) }
    val freq = stringFreq(thin, tight)
    LaunchedEffect(plucks) {
        if (plucks > 0) {
            t = 0f
            var last = -1L
            while (t < 2.5f) {
                withFrameNanos { now ->
                    if (last > 0) t += (now - last) / 1_000_000_000f
                    last = now
                }
            }
        }
    }
    val vis = freq / 50f // 눈에 보이게 천천히
    SceneImage("sim_n13", if (plucks == 0) 1 else if (thin || tight) (if (t < 2.5f) 4 else 5) else (if (t < 2.5f) 2 else 3))
    Canvas(Modifier.fillMaxWidth().height(160.dp)) {
        val x0 = 24.dp.toPx()
        val x1 = size.width - 24.dp.toPx()
        val midY = size.height / 2f
        // 기둥
        drawRoundRect(Color(0xFF8D6E63), Offset(x0 - 10.dp.toPx(), midY - 40.dp.toPx()), Size(10.dp.toPx(), 80.dp.toPx()), CornerRadius(4.dp.toPx()))
        drawRoundRect(Color(0xFF8D6E63), Offset(x1, midY - 40.dp.toPx()), Size(10.dp.toPx(), 80.dp.toPx()), CornerRadius(4.dp.toPx()))
        // 줄: 느슨하면 아래로 처진다.
        val sag = if (tight) 0f else 14.dp.toPx()
        val amp = if (t < 2.5f) 26.dp.toPx() * max(0f, 1f - t / 2.5f) else 0f
        val width = if (thin) 3.dp.toPx() else 9.dp.toPx()
        val steps = 40
        var prev = Offset(x0, midY)
        for (k in 1..steps) {
            val u = k / steps.toFloat()
            val x = x0 + (x1 - x0) * u
            val y = midY + sag * sin(PI.toFloat() * u) + amp * sin(PI.toFloat() * u) * sin(2f * PI.toFloat() * vis * t)
            val p = Offset(x, y)
            drawLine(Color(0xFFE53935), prev, p, strokeWidth = width, cap = StrokeCap.Round)
            prev = p
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(
        if (plucks == 0) "줄을 튕겨서 소리를 들어 봐요."
        else "${if (thin) "가는" else "굵은"} 줄을 ${if (tight) "팽팽하게" else "느슨하게"} 튕겼어요. 떨림이 ${if (freq >= 320f) "빨라서" else "느려서"} ${pitchLabel(freq)}가 나요.",
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = thin, onClick = { thin = true }, label = { Text("가는 줄") })
        FilterChip(selected = !thin, onClick = { thin = false }, label = { Text("굵은 줄") })
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = tight, onClick = { tight = true }, label = { Text("팽팽하게") })
        FilterChip(selected = !tight, onClick = { tight = false }, label = { Text("느슨하게") })
    }
    Spacer(Modifier.height(8.dp))
    Button(onClick = { plucks += 1; playTone(freq.toInt(), 0.8f) }) { Text("줄 튕기기") }
}
