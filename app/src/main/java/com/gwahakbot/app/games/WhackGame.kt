package com.gwahakbot.app.games

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gwahakbot.app.ui.L
import kotlinx.coroutines.delay
import kotlin.random.Random

// 곤충만 잡아라(두더지 잡기): 3×3 구멍에서 도감 사진이 잠깐 올라온다. 정답 무리만 톡 누른다.
// 초급: 곤충 vs 포유류 / 중급: 곤충 vs 거미·지렁이·새·파충류 / 고급: 포유류만(고래·박쥐 같은 헷갈리는 포유류 포함)

private enum class WhackLevel(
    val label: String, val desc: String, val goal: String, val wrongTail: String,
    val spawnMs: Long, val lifeMs: Long, val targetRatio: Float,
) {
    EASY("초급", "곤충만 잡아요. 다른 동물은 포유류예요", "곤충만 잡아요!", "은(는) 곤충이 아니에요", 1100, 1900, 0.6f),
    NORMAL("중급", "거미·지렁이도 나와요. 다리 6개인 곤충만!", "곤충만 잡아요! (다리 6개)", "은(는) 곤충이 아니에요", 900, 1500, 0.55f),
    HARD("고급", "포유류만 잡아요. 고래·박쥐도 포유류예요", "포유류만 잡아요!", "은(는) 포유류가 아니에요", 750, 1150, 0.5f),
}

private data class Popup(val hole: Int, val creature: Creature, val target: Boolean, val until: Long)

private const val WHACK_SECONDS = 30

@Composable
fun WhackGame(onExit: () -> Unit, pay: (onPaid: () -> Unit) -> Unit) {
    val context = LocalContext.current
    var level by remember { mutableStateOf<WhackLevel?>(null) }
    var seed by remember { mutableIntStateOf(0) }
    val lv = level
    if (lv == null) {
        LevelPickerScreen(
            L.t("곤충만 잡아라"), L.t("구멍에서 나오는 동물 중 정답만 톡! 눌러요"),
            WhackLevel.entries.mapIndexed { i, l -> LevelOption(l.label, l.desc, LEVEL_COLORS[i]) },
            onPick = { i -> pay { level = WhackLevel.entries[i]; seed++ } }, onExit = onExit,
        )
        return
    }
    val (targets, others) = remember(seed) {
        when (lv) {
            WhackLevel.EASY -> GameSets.creatures(context, GameSets.INSECTS) to GameSets.creatures(context, GameSets.MAMMALS)
            WhackLevel.NORMAL -> GameSets.creatures(context, GameSets.INSECTS) to
                GameSets.creatures(context, GameSets.NOT_INSECT_BUGS + GameSets.NOT_INSECT_BUGS + GameSets.BIRDS.take(5) + GameSets.REPTILES_AMPHIBIANS.take(4))
            WhackLevel.HARD -> GameSets.creatures(context, GameSets.MAMMALS + GameSets.TRICKY_MAMMALS + GameSets.TRICKY_MAMMALS) to
                GameSets.creatures(context, GameSets.BIRDS + GameSets.FISH + GameSets.REPTILES_AMPHIBIANS)
        }
    }
    val pops = remember(seed) { mutableStateListOf<Popup>() }
    var score by remember(seed) { mutableIntStateOf(0) }
    var wrong by remember(seed) { mutableIntStateOf(0) }
    var left by remember(seed) { mutableIntStateOf(WHACK_SECONDS) }
    var msg by remember(seed) { mutableStateOf<String?>(null) }
    var hitFlash by remember(seed) { mutableStateOf<Int?>(null) }
    val over = left <= 0

    // 남은 시간
    LaunchedEffect(seed) { while (left > 0) { delay(1000); left-- } }
    // 동물 올리기·내리기
    LaunchedEffect(seed) {
        while (left > 0) {
            val now = System.currentTimeMillis()
            pops.removeAll { it.until < now }
            val free = (0 until 9).filter { h -> pops.none { it.hole == h } }
            if (free.isNotEmpty() && targets.isNotEmpty() && others.isNotEmpty()) {
                val isTarget = Random.nextFloat() < lv.targetRatio
                val c = if (isTarget) targets.random() else others.random()
                pops.add(Popup(free.random(), c, isTarget, now + lv.lifeMs))
            }
            delay(lv.spawnMs)
        }
        pops.clear()
    }
    LaunchedEffect(msg) { if (msg != null) { delay(1400); msg = null } }
    LaunchedEffect(hitFlash) { if (hitFlash != null) { delay(250); hitFlash = null } }

    Column(Modifier.fillMaxSize()) {
        GameHeader(L.t("곤충만 잡아라") + " · " + L.t(lv.label), "⏱ $left  ·  $score", onExit)
        if (over) {
            ResultPanel(
                L.t("시간 끝!"), L.t("맞게 잡은 수") + " $score  ·  " + L.t("잘못 잡은 수") + " $wrong",
                onAgain = { pay { seed++ } }, onExit = onExit,
            )
            return@Column
        }
        Text(
            msg ?: L.t(lv.goal), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
            color = if (msg != null) Color(0xFFE53935) else MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(12.dp),
        )
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (row in 0 until 3) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (col in 0 until 3) {
                        val hole = row * 3 + col
                        val p = pops.firstOrNull { it.hole == hole }
                        Box(
                            Modifier.weight(1f).aspectRatio(1f).clip(CircleShape)
                                .background(if (hitFlash == hole) Color(0xFF43A047) else Color(0xFFB98B63))
                                .clickable(enabled = p != null) {
                                    val q = p ?: return@clickable
                                    pops.remove(q)
                                    if (q.target) { score++; hitFlash = hole }
                                    else { wrong++; score = (score - 1).coerceAtLeast(0); msg = L.t(q.creature.name) + L.t(lv.wrongTail) }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (p != null) {
                                val bmp = rememberPhoto(p.creature.file, 240)
                                Box(Modifier.fillMaxSize().padding(6.dp).clip(CircleShape)) {
                                    bmp?.let { Image(it, contentDescription = L.t(p.creature.name), contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
                                    Text(
                                        L.t(p.creature.name), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center, maxLines = 1,
                                        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color(0x99000000)),
                                    )
                                }
                            } else {
                                Box(Modifier.fillMaxWidth(0.7f).aspectRatio(2.2f).clip(RoundedCornerShape(50)).background(Color(0xFF7A5238)))
                            }
                        }
                    }
                }
            }
        }
    }
}
