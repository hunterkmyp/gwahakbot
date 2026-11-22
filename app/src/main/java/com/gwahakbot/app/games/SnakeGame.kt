package com.gwahakbot.app.games

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gwahakbot.app.ui.L
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

// 먹이 찾기(뱀 게임): 동물을 움직여 그 동물이 먹는 것만 먹는다. 먹으면 줄이 길어진다.
// 엉뚱한 것을 먹으면 하트가 줄고, 벽이나 자기 몸에 부딪히면 끝(초급은 벽을 지나 반대편으로 나온다).
// 초급: 토끼(풀·채소) / 중급: 개구리(곤충) / 고급: 펭귄(물고기)

class SnakeEngine(val cols: Int, val rows: Int, private val wrap: Boolean, private val random: Random = Random.Default) {
    data class Cell(val x: Int, val y: Int)
    enum class Dir(val dx: Int, val dy: Int) { UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0) }
    enum class Result { MOVED, ATE_GOOD, ATE_BAD, CRASH }

    val body = ArrayDeque<Cell>().apply { add(Cell(cols / 2, rows / 2)); add(Cell(cols / 2, rows / 2 + 1)) }
    var dir = Dir.UP
        private set
    private var pending = Dir.UP
    /** 판 위 먹이: 칸 → (좋은 먹이인가, 먹이 번호) */
    val foods = LinkedHashMap<Cell, Pair<Boolean, Int>>()
    private var grow = 0

    fun turn(d: Dir) { if (d.dx != -dir.dx || d.dy != -dir.dy) pending = d }

    fun placeFoods(good: Int, bad: Int, goodPick: () -> Int, badPick: () -> Int) {
        foods.clear()
        val free = (0 until cols).flatMap { x -> (0 until rows).map { y -> Cell(x, y) } }
            .filter { it !in body && abs(it.x - body.first().x) + abs(it.y - body.first().y) > 2 }.shuffled(random)
        free.take(good).forEach { foods[it] = true to goodPick() }
        free.drop(good).take(bad).forEach { foods[it] = false to badPick() }
    }

    fun step(): Result {
        dir = pending
        val h = body.first()
        var nx = h.x + dir.dx; var ny = h.y + dir.dy
        if (wrap) { nx = (nx + cols) % cols; ny = (ny + rows) % rows }
        if (nx !in 0 until cols || ny !in 0 until rows) return Result.CRASH
        val head = Cell(nx, ny)
        // 꼬리는 이번에 빠지므로 꼬리 자리로는 갈 수 있다.
        if (head in body && !(grow == 0 && head == body.last())) return Result.CRASH
        body.addFirst(head)
        if (grow > 0) grow-- else body.removeLast()
        val f = foods.remove(head) ?: return Result.MOVED
        return if (f.first) { grow += 1; Result.ATE_GOOD } else Result.ATE_BAD
    }
}

private enum class SnakeLevel(val label: String, val desc: String, val player: String, val foodGroup: String, val stepMs: Long, val bad: Int, val wrap: Boolean) {
    EASY("초급", "토끼가 되어 풀과 채소를 먹어요. 벽을 지나가도 괜찮아요", "sp_rabbit", "풀·채소", 360, 1, true),
    NORMAL("중급", "개구리가 되어 곤충을 잡아먹어요", "sp_frog", "곤충", 280, 2, false),
    HARD("고급", "펭귄이 되어 물고기를 먹어요. 더 빨라요", "sp_penguin", "물고기", 210, 3, false),
}

@Composable
fun SnakeGame(onExit: () -> Unit, pay: (onPaid: () -> Unit) -> Unit) {
    val context = LocalContext.current
    var level by remember { mutableStateOf<SnakeLevel?>(null) }
    var seed by remember { mutableIntStateOf(0) }
    val lv = level
    if (lv == null) {
        LevelPickerScreen(
            L.t("먹이 찾기"), L.t("동물을 움직여 알맞은 먹이만 먹어요"),
            SnakeLevel.entries.mapIndexed { i, l -> LevelOption(l.label, l.desc, LEVEL_COLORS[i]) },
            onPick = { i -> pay { level = SnakeLevel.entries[i]; seed++ } }, onExit = onExit,
        )
        return
    }
    val player = remember(seed) { GameDex.all(context)[lv.player] }
    val (goods, bads) = remember(seed) {
        val plants = GameSets.creatures(context, GameSets.PLANTS_FOOD)
        val insects = GameSets.creatures(context, GameSets.INSECTS)
        val fish = GameSets.creatures(context, GameSets.FISH.filter { it != "sp_shark" })
        when (lv) {
            SnakeLevel.EASY -> plants to (insects + fish)
            SnakeLevel.NORMAL -> insects to (plants + fish)
            SnakeLevel.HARD -> fish to (plants + insects)
        }
    }
    val engine = remember(seed) {
        SnakeEngine(6, 8, lv.wrap).also { e ->
            e.placeFoods(1, lv.bad, { Random.nextInt(goods.size) }, { Random.nextInt(bads.size) })
        }
    }
    var tick by remember(seed) { mutableIntStateOf(0) }
    var hearts by remember(seed) { mutableIntStateOf(3) }
    var eaten by remember(seed) { mutableIntStateOf(0) }
    var over by remember(seed) { mutableStateOf(false) }
    var msg by remember(seed) { mutableStateOf<String?>(null) }

    LaunchedEffect(seed) {
        delay(600)
        while (!over) {
            val speedUp = (eaten * 6).coerceAtMost(90)
            delay(lv.stepMs - speedUp)
            val eatenFood = engine.foods[engine.body.first().let { SnakeEngine.Cell(it.x + engine.dir.dx, it.y + engine.dir.dy) }]
            when (engine.step()) {
                SnakeEngine.Result.CRASH -> { over = true; msg = L.t("쿵! 부딪혔어요") }
                SnakeEngine.Result.ATE_GOOD -> {
                    eaten++
                    engine.placeFoods(1, lv.bad, { Random.nextInt(goods.size) }, { Random.nextInt(bads.size) })
                }
                SnakeEngine.Result.ATE_BAD -> {
                    hearts--
                    val name = eatenFood?.let { bads.getOrNull(it.second)?.name } ?: ""
                    msg = L.t(name) + L.t("은(는) 먹이가 아니에요!")
                    if (hearts <= 0) over = true
                    else engine.placeFoods(1, lv.bad, { Random.nextInt(goods.size) }, { Random.nextInt(bads.size) })
                }
                SnakeEngine.Result.MOVED -> Unit
            }
            tick++
        }
    }
    LaunchedEffect(msg) { if (msg != null && !over) { delay(1400); msg = null } }

    Column(Modifier.fillMaxSize()) {
        if (tick < 0) return@Column
        GameHeader(L.t("먹이 찾기") + " · " + L.t(lv.label), "♥".repeat(hearts.coerceAtLeast(0)) + "  $eaten", onExit)
        if (over) {
            ResultPanel(
                msg ?: L.t("끝!"), L.t("먹은 먹이") + " $eaten",
                onAgain = { pay { seed++ } }, onExit = onExit,
            )
            return@Column
        }
        Text(
            msg ?: (L.t(player?.name ?: "") + L.t("의 먹이") + ": " + L.t(lv.foodGroup)),
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            color = if (msg != null) Color(0xFFE53935) else MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth().padding(8.dp),
        )
        BoxWithConstraints(
            Modifier.fillMaxWidth().weight(1f).padding(horizontal = 12.dp)
                .pointerInput(seed) {
                    var dx = 0f; var dy = 0f
                    detectDragGestures(
                        onDragStart = { dx = 0f; dy = 0f },
                        onDragEnd = {
                            if (abs(dx) > abs(dy)) engine.turn(if (dx > 0) SnakeEngine.Dir.RIGHT else SnakeEngine.Dir.LEFT)
                            else engine.turn(if (dy > 0) SnakeEngine.Dir.DOWN else SnakeEngine.Dir.UP)
                        },
                    ) { _, d -> dx += d.x; dy += d.y }
                },
            contentAlignment = Alignment.Center,
        ) {
            if (tick < 0) return@BoxWithConstraints
            val cell: Dp = minOf(maxWidth / engine.cols, maxHeight / engine.rows)
            Box(
                Modifier.width(cell * engine.cols).height(cell * engine.rows).clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1D3B2A)).border(2.dp, Color(0xFF66BB6A), RoundedCornerShape(10.dp)),
            ) {
                engine.foods.forEach { (c, f) ->
                    val creature = if (f.first) goods.getOrNull(f.second) else bads.getOrNull(f.second)
                    if (creature != null) SnakeTile(creature, Modifier.offset(cell * c.x, cell * c.y), cell, label = true)
                }
                engine.body.forEachIndexed { i, c ->
                    if (i == 0 && player != null) SnakeTile(player, Modifier.offset(cell * c.x, cell * c.y), cell, ring = Color(0xFFFFD54F))
                    else Box(Modifier.offset(cell * c.x, cell * c.y).size(cell).padding(3.dp).clip(CircleShape).background(Color(0xFFFFD54F)))
                }
            }
        }
        // 방향 버튼(밀어서 움직여도 된다)
        Column(Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            DirButton("▲") { engine.turn(SnakeEngine.Dir.UP) }
            Row {
                DirButton("◀") { engine.turn(SnakeEngine.Dir.LEFT) }
                Spacer(Modifier.width(76.dp))
                DirButton("▶") { engine.turn(SnakeEngine.Dir.RIGHT) }
            }
            DirButton("▼") { engine.turn(SnakeEngine.Dir.DOWN) }
        }
    }
}

@Composable
private fun SnakeTile(c: Creature, modifier: Modifier, size: Dp, ring: Color = Color.White, label: Boolean = false) {
    val bmp = rememberPhoto(c.file, 240)
    Box(modifier.size(size).padding(2.dp).clip(RoundedCornerShape(14.dp)).background(ring).padding(3.dp).clip(RoundedCornerShape(11.dp))) {
        bmp?.let { Image(it, contentDescription = L.t(c.name), contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
        if (label) Text(
            L.t(c.name), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color(0x99000000)),
        )
    }
}

@Composable
private fun DirButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick, modifier = Modifier.size(width = 76.dp, height = 52.dp), shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B4C8C), contentColor = Color.White),
    ) { Text(label, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
}
