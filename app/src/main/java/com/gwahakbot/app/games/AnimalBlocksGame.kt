package com.gwahakbot.app.games

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import com.gwahakbot.app.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gwahakbot.app.ui.L
import com.gwahakbot.app.ui.ClayButton
import com.gwahakbot.app.ui.ClayCard
import com.gwahakbot.app.ui.ClayListCard
import com.gwahakbot.app.ui.ClayPalette
import com.gwahakbot.app.ui.ClayTopBar
import com.gwahakbot.app.ui.clayColors
import com.gwahakbot.app.ui.RealPhotos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

// 동물 블록: 도감 사진 블록 2개가 한 쌍으로 떨어진다. 같은 동물 3개 이상을 붙이면 사라진다.
// 초급: 동물마다 대표 사진 1장만 나온다(개 = 늘 같은 개 사진).
// 중급·고급: 같은 동물의 다른 품종 사진도 나온다(진돗개·시바견도 모두 '개'라서 서로 붙는다).
// 조작: ◀ ▶ 옮기기, ↻ 돌리기, ⬇ 바로 내리기. 판이 꽉 차면 끝.

enum class BlockLevel(val label: String, val desc: String, val kinds: Int, val maxKinds: Int, val photos: Int, val startMs: Int, val minMs: Int) {
    EASY("초급", "동물마다 사진이 한 장이에요", 4, 4, 1, 900, 450),
    NORMAL("중급", "같은 동물의 다른 품종도 나와요", 4, 5, 4, 800, 350),
    HARD("고급", "품종이 더 많고 더 빨라요", 5, 5, 99, 650, 280),
}

private const val BOARD_W = 4
private const val BOARD_H = 7

private val KIND_BORDER = listOf(Color(0xFFF6B26B), Color(0xFF6FA8DC), Color(0xFFE06666), Color(0xFF93C47D), Color(0xFFB4A7D6))

@Composable
fun AnimalBlocksGame(onExit: () -> Unit, pay: (onPaid: () -> Unit) -> Unit) {
    val context = LocalContext.current
    val kindsAll = remember { GameDex.blockKinds(context) }
    var level by remember { mutableStateOf<BlockLevel?>(null) }
    var round by remember { mutableIntStateOf(0) }

    val lv = level
    if (lv == null || kindsAll.size < 4) {
        LevelPicker(kindsAll, onPick = { l -> pay { level = l; round++ } }, onExit = onExit)
        return
    }
    BlocksBoard(
        level = lv, round = round, kindsAll = kindsAll, onExit = onExit,
        onAgain = { pay { round++ } }, onLevels = { level = null },
    )
}

@Composable
private fun LevelPicker(kinds: List<GameDex.BlockKind>, onPick: (BlockLevel) -> Unit, onExit: () -> Unit) {
    val c = clayColors()
    Column(Modifier.fillMaxSize()) {
        ClayTopBar(L.t("동물 블록"), L.t("놀이터"), onExit)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(L.t("같은 동물 3마리를 붙이면 사라져요!"), color = c.inkSoft, fontSize = 16.sp)
            ClayCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    kinds.forEachIndexed { i, k ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            PhotoBlock(k.photos.first(), i, 52.dp)
                            Text(L.t(k.creature.name), color = c.ink, fontSize = 13.sp, textAlign = TextAlign.Center, maxLines = 1)
                        }
                    }
                }
            }
            Text(L.t("난이도를 골라요"), color = c.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            val pastels = listOf(ClayPalette.Easy, ClayPalette.Normal, ClayPalette.Hard)
            val emoji = listOf("\uD83C\uDF31", "\uD83C\uDF3F", "\uD83C\uDF33")
            BlockLevel.entries.forEachIndexed { i, l ->
                ClayListCard(emoji[i], L.t(l.label), L.t(l.desc), pastels[i], drawableName = "clay_lv_" + (i + 1), badge = "\uD83C\uDF6A $GAME_COST") { onPick(l) }
            }
        }
    }
}

/** 블록 사진을 작게 미리 불러 둔다(같은 파일은 한 번만). */
private val photoCache = HashMap<String, ImageBitmap>()

@Composable
private fun PhotoBlock(file: String, kind: Int, size: Dp) {
    val context = LocalContext.current
    // 같은 칸에서 사진 파일이 바뀌면(블록이 한 칸 내려올 때) 앞의 사진이 남지 않게, 파일마다 상태를 새로 만든다.
    val bmp by androidx.compose.runtime.key(file) {
        produceState(photoCache[file], file) {
            if (value == null) value = withContext(Dispatchers.IO) {
                RealPhotos.load(context, file, 256)?.asImageBitmap()?.also { synchronized(photoCache) { photoCache[file] = it } }
            }
        }
    }
    Box(
        Modifier.size(size).clip(RoundedCornerShape(8.dp)).background(KIND_BORDER[kind % KIND_BORDER.size]).padding(2.dp)
            .clip(RoundedCornerShape(6.dp)).background(com.gwahakbot.app.ui.clayColors().boardCell),
    ) {
        bmp?.let { Image(it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
    }
}

@Composable
private fun BlocksBoard(
    level: BlockLevel, round: Int, kindsAll: List<GameDex.BlockKind>,
    onExit: () -> Unit, onAgain: () -> Unit, onLevels: () -> Unit,
) {
    // 이번 판에 쓸 동물과 사진 (중급은 품종 사진을 무작위로 몇 장만 고른다)
    val kinds = remember(round) {
        kindsAll.take(level.maxKinds).map { k ->
            val extra = k.photos.drop(1).shuffled().take(level.photos - 1)
            k.copy(photos = listOf(k.photos.first()) + extra)
        }
    }
    val engine = remember(round) {
        // 판은 4칸 x 7줄. (예전 6x12보다 블록이 약 2배 커서 어떤 동물인지 잘 보인다.)
        AnimalBlocksEngine(width = BOARD_W, height = BOARD_H, startKinds = level.kinds, maxKinds = level.maxKinds, looksOf = { kinds[it].photos.size }).also { it.spawn() }
    }
    var tick by remember(round) { mutableIntStateOf(0) }
    var busy by remember(round) { mutableStateOf(false) }
    var flash by remember(round) { mutableStateOf<Set<Int>>(emptySet()) }
    var comboText by remember(round) { mutableStateOf<String?>(null) }
    var best by remember { mutableIntStateOf(0) }
    var dropRequest by remember(round) { mutableIntStateOf(0) }

    fun redraw() { tick++ }
    fun photo(kind: Int, look: Int): String = kinds[kind].photos.let { it[look.coerceIn(0, it.size - 1)] }

    suspend fun settleAnimated() {
        busy = true
        engine.lock(); engine.applyGravity(); redraw()
        var combo = 0
        while (true) {
            val m = engine.findMatches()
            if (m.isEmpty()) break
            combo++
            flash = m; redraw(); delay(280)
            engine.clear(m, combo); flash = emptySet(); redraw(); delay(120)
            if (engine.applyGravity()) { redraw(); delay(160) }
        }
        if (combo >= 2) comboText = L.t("콤보") + " x$combo!"
        engine.spawn()
        if (engine.score > best) best = engine.score
        busy = false
        redraw()
    }

    LaunchedEffect(round) {
        while (!engine.gameOver) {
            // 줄 수가 줄어든 만큼 한 칸 내려오는 시간을 늘려서, 생각할 시간은 예전과 비슷하게 둔다.
            val interval = (level.startMs - engine.cleared * 6).coerceAtLeast(level.minMs).toLong() * 3 / 2
            delay(interval)
            if (busy || engine.gameOver) continue
            if (!engine.stepDown()) settleAnimated() else redraw()
        }
    }
    LaunchedEffect(comboText) { if (comboText != null) { delay(1000); comboText = null } }
    LaunchedEffect(dropRequest) {
        if (dropRequest > 0 && !busy && !engine.gameOver) { engine.hardDrop(); redraw(); settleAnimated() }
    }

    Column(Modifier.fillMaxSize()) {
        // 엔진 값은 Compose 상태가 아니므로, tick을 읽어 바뀔 때마다 다시 그린다.
        if (tick < 0) return@Column
        val cc = clayColors()
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                ClayTopBar(L.t("동물 블록") + " · " + L.t(level.label), L.t("놀이터"), onExit, trailing = engine.score.toString())
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(end = 12.dp)) {
                Text(L.t("다음"), color = cc.inkSoft, fontSize = 12.sp)
                // 위아래로 쌓으면 판이 작아지므로 옆으로 나란히 둔다.
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PhotoBlock(photo(engine.next.first.kind, engine.next.first.look), engine.next.first.kind, 44.dp)
                    PhotoBlock(photo(engine.next.second.kind, engine.next.second.look), engine.next.second.kind, 44.dp)
                }
            }
        }
        Text(L.t("최고") + " $best", color = cc.inkSoft, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp))

        if (engine.gameOver) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("🎉", fontSize = 64.sp)
                Text(L.t("판이 꽉 찼어요!"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(L.t("점수") + " ${engine.score}  ·  " + L.t("지운 블록") + " ${engine.cleared}", style = MaterialTheme.typography.titleMedium)
                com.gwahakbot.app.ui.ClayButton(L.t("한 번 더") + "  🍪 $GAME_COST", onAgain, Modifier.fillMaxWidth())
                ClayButton(L.t("난이도 다시 고르기"), onLevels, Modifier.fillMaxWidth(), pastel = ClayPalette.Sky)
                ClayButton(L.t("놀이터로 돌아가기"), onExit, Modifier.fillMaxWidth(), pastel = ClayPalette.Clay)
            }
            return@Column
        }

        Text(
            if (level == BlockLevel.EASY) L.t("같은 동물 3마리를 붙이면 사라져요!")
            else L.t("품종이 달라도 같은 동물이면 붙어요! (테두리 색이 같아요)"),
            style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 16.dp),
        )
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 12.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
            if (tick < 0) return@BoxWithConstraints
            val cell = minOf(maxWidth / engine.width, maxHeight / engine.height)
            val p = engine.piece
            val ghost = engine.ghost()
            Column(
                Modifier.clip(RoundedCornerShape(20.dp)).background(clayColors().card)
                    .border(2.dp, clayColors().cardBorder, RoundedCornerShape(20.dp)),
            ) {
                for (r in 0 until engine.height) {
                    Row {
                        for (c in 0 until engine.width) {
                            val i = r * engine.width + c
                            var kind = engine[r, c]; var look = engine.lookAt(r, c)
                            if (p != null && p.r == r && p.c == c) { kind = p.a; look = p.aLook }
                            if (p != null && p.br == r && p.bc == c) { kind = p.b; look = p.bLook }
                            val isGhost = kind == -1 && ghost != null &&
                                ((ghost.r == r && ghost.c == c) || (ghost.br == r && ghost.bc == c))
                            Box(Modifier.size(cell), contentAlignment = Alignment.Center) {
                                when {
                                    i in flash -> Text("✨", fontSize = (cell.value * 0.6f).sp)
                                    kind >= 0 -> PhotoBlock(photo(kind, look), kind, cell - 2.dp)
                                    isGhost -> Box(Modifier.size(cell - 6.dp).clip(RoundedCornerShape(8.dp)).border(1.dp, clayColors().inkSoft.copy(alpha = 0.5f), RoundedCornerShape(8.dp)))
                                }
                            }
                        }
                    }
                }
            }
            comboText?.let {
                Text(
                    it, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(com.gwahakbot.app.ui.clayColors().primary.copy(alpha = 0.9f)).padding(horizontal = 18.dp, vertical = 8.dp),
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CtrlButton("◀", Modifier.weight(1f)) { if (!busy && engine.move(-1)) redraw() }
            CtrlButton("↻", Modifier.weight(1f)) { if (!busy && engine.rotate()) redraw() }
            CtrlButton("⬇", Modifier.weight(1f)) { if (!busy) dropRequest++ }
            CtrlButton("▶", Modifier.weight(1f)) { if (!busy && engine.move(1)) redraw() }
        }
    }
}

@Composable
private fun CtrlButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    ClayButton(label, onClick, modifier, pastel = ClayPalette.Sky, height = 60.dp) {
        Text(label, color = clayColors().accent(ClayPalette.Sky), fontSize = 28.sp, fontWeight = FontWeight.Bold)
    }
}
