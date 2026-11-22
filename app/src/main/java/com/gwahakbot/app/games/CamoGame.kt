package com.gwahakbot.app.games

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gwahakbot.app.ui.L
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.random.Random

// 위장의 달인(숨은그림찾기): 풀·잎 사진 속에 곤충·동물 사진을 흐리게 섞어 숨긴다. 찾아서 누른다.
// 동물이 몸 색을 주변과 비슷하게 해서 숨는 것(보호색·위장)을 배운다.
// 초급: 3마리·크고 진하게 / 중급: 4마리 / 고급: 5마리·작고 흐리게

private enum class CamoLevel(val label: String, val desc: String, val count: Int, val sizeFrac: Float, val alpha: Float, val seconds: Int) {
    EASY("초급", "숨은 동물 3마리, 크고 잘 보여요", 3, 0.22f, 0.62f, 60),
    NORMAL("중급", "숨은 동물 4마리", 4, 0.17f, 0.48f, 60),
    HARD("고급", "숨은 동물 5마리, 작고 흐려요", 5, 0.13f, 0.36f, 60),
}

private data class Hider(val creature: Creature, val fx: Float, val fy: Float)

@Composable
fun CamoGame(onExit: () -> Unit, pay: (onPaid: () -> Unit) -> Unit) {
    val context = LocalContext.current
    var level by remember { mutableStateOf<CamoLevel?>(null) }
    var seed by remember { mutableIntStateOf(0) }
    val lv = level
    if (lv == null) {
        LevelPickerScreen(
            L.t("위장의 달인"), L.t("풀숲에 숨은 동물을 찾아 눌러요"),
            CamoLevel.entries.mapIndexed { i, l -> LevelOption(l.label, l.desc, LEVEL_COLORS[i]) },
            onPick = { i -> pay { level = CamoLevel.entries[i]; seed++ } }, onExit = onExit,
        )
        return
    }
    val background = remember(seed) { GameSets.creatures(context, GameSets.CAMO_BACKGROUNDS).randomOrNull() }
    val hiders = remember(seed) {
        val pool = GameSets.creatures(context, GameSets.CAMO_HIDERS).shuffled()
        val spots = ArrayList<Pair<Float, Float>>()
        val minGap = lv.sizeFrac * 1.2f
        var guard = 0
        while (spots.size < lv.count && guard++ < 500) {
            val x = Random.nextFloat() * (1f - lv.sizeFrac); val y = Random.nextFloat() * (1f - lv.sizeFrac)
            if (spots.all { hypot(it.first - x, it.second - y) > minGap }) spots += x to y
        }
        pool.take(spots.size).mapIndexed { i, c -> Hider(c, spots[i].first, spots[i].second) }
    }
    val found = remember(seed) { mutableStateListOf<Int>() }
    var misses by remember(seed) { mutableIntStateOf(0) }
    var left by remember(seed) { mutableIntStateOf(lv.seconds) }
    var msg by remember(seed) { mutableStateOf<String?>(null) }
    val won = hiders.isNotEmpty() && found.size == hiders.size
    val over = won || left <= 0

    LaunchedEffect(seed) { while (left > 0 && found.size < hiders.size) { delay(1000); left-- } }
    LaunchedEffect(msg) { if (msg != null) { delay(1300); msg = null } }

    Column(Modifier.fillMaxSize()) {
        GameHeader(L.t("위장의 달인") + " · " + L.t(lv.label), "⏱ $left  ·  ${found.size}/${hiders.size}", onExit)
        if (over) {
            ResultPanel(
                if (won) L.t("모두 찾았어요!") else L.t("시간 끝!"),
                L.t("동물들은 몸 색을 주변과 비슷하게 해서 적에게서 숨어요. 이것을 보호색이라고 해요."),
                onAgain = { pay { seed++ } }, onExit = onExit,
            )
            return@Column
        }
        Text(
            msg ?: L.t("사진 속에 숨은 동물을 찾아 눌러요"), style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            color = if (msg != null) Color(0xFF43A047) else MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth().padding(8.dp),
        )
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(12.dp), contentAlignment = Alignment.Center) {
            val side = minOf(maxWidth, maxHeight)
            val bg = background?.let { rememberPhoto(it.file, 900) }
            Box(
                Modifier.size(side).clip(RoundedCornerShape(14.dp)).background(Color(0xFF2E4D2E)).border(3.dp, com.gwahakbot.app.ui.clayColors().boardEdge, RoundedCornerShape(14.dp))
                    .pointerInput(seed, hiders) {
                        detectTapGestures { pos ->
                            val w = size.width.toFloat()
                            val hit = hiders.indices.firstOrNull { i ->
                                val h = hiders[i]
                                val cx = (h.fx + lv.sizeFrac / 2) * w; val cy = (h.fy + lv.sizeFrac / 2) * w
                                i !in found && hypot(pos.x - cx, pos.y - cy) < lv.sizeFrac * w * 0.65f
                            }
                            if (hit != null) { found.add(hit); msg = L.t("찾았다!") + " " + L.t(hiders[hit].creature.name) }
                            else misses++
                        }
                    },
            ) {
                bg?.let { Image(it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
                hiders.forEachIndexed { i, h ->
                    val bmp = rememberPhoto(h.creature.file, 300)
                    val s = side * lv.sizeFrac
                    Box(
                        Modifier.offset(side * h.fx, side * h.fy).size(s).clip(CircleShape)
                            .then(if (i in found) Modifier.border(3.dp, Color(0xFFFFEB3B), CircleShape) else Modifier),
                    ) {
                        bmp?.let {
                            Image(
                                it, contentDescription = null, contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().alpha(if (i in found) 1f else lv.alpha),
                            )
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(
                L.t("숨은 동물") + ": " + hiders.joinToString(", ") { if (hiders.indexOf(it) in found) L.t(it.creature.name) else "?" },
                style = MaterialTheme.typography.bodyLarge, fontSize = 16.sp,
            )
        }
    }
}
