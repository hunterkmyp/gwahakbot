package com.gwahakbot.app.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gwahakbot.app.ui.L
import com.gwahakbot.app.ui.ClayButton
import com.gwahakbot.app.ui.ClayCard
import com.gwahakbot.app.ui.ClayIcon
import com.gwahakbot.app.ui.ClayListCard
import com.gwahakbot.app.ui.ClayPalette
import com.gwahakbot.app.ui.ClayTopBar
import com.gwahakbot.app.ui.ClayText
import com.gwahakbot.app.ui.Pastel
import com.gwahakbot.app.ui.clayColors
import com.gwahakbot.app.ui.RealPhotos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

// 놀이터: 머리를 쓰는 짧은 게임 3가지 (서식지 찾기, 먹이사슬 잇기, 도감 짝 맞추기).
// 실험실 화면의 버튼으로 연다. 쿠키는 쓰지도 주지도 않는다(문제 풀기가 중심).

private enum class Game { BLOCKS, WHACK, MERGE, SNAKE, HABITAT, MEMORY, SUDOKU, FOSSIL, CAMO, LIGHT }

/** 게임 한 판에 드는 쿠키. */
const val GAME_COST = 5

@Composable
fun PlaygroundScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val repo = remember { com.gwahakbot.app.data.ProgressRepository(com.gwahakbot.app.data.db.GwahakDatabase.get(context)) }
    val balance by repo.totalCookies().collectAsState(initial = 0)
    val scope = rememberCoroutineScope()
    var noCookie by remember { mutableStateOf(false) }
    var game by remember { mutableStateOf<Game?>(null) }
    // 한 판 할 때마다 쿠키를 낸다. 모자라면 안내만 띄운다.
    // 개발용(디버그) 빌드에서는 시험하기 쉽게 쿠키를 내지 않는다. 스토어용 빌드는 늘 낸다.
    val freeForDev = (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
    fun pay(ref: String, onPaid: () -> Unit) {
        if (freeForDev) onPaid()
        else if (balance >= GAME_COST) scope.launch { repo.spendCookies(GAME_COST, reason = "game", ref = ref); onPaid() }
        else noCookie = true
    }
    // 게임 속 동물 이름은 도감 사전으로 번역한다.
    L.scopes = listOf("dex_animal", "dex_insect", "dex_plant", "dex_extra")
    DisposableEffect(Unit) { onDispose { L.scopes = emptyList() } }

    // 게임 버튼이 아래 시스템 버튼(홈·뒤로) 뒤로 숨지 않게, 앱 화면의 시스템 막대 높이를 재서 그만큼 띄운다.
    // (대화창 안에서는 막대 높이가 전달되지 않아 바깥 화면에서 미리 잰다.)
    val outerView = androidx.compose.ui.platform.LocalView.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val bars = remember {
        androidx.core.view.ViewCompat.getRootWindowInsets(outerView)
            ?.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
    }
    val topPad = with(density) { (bars?.top ?: 0).toDp() }
    val bottomPad = with(density) { (bars?.bottom ?: 0).toDp() }
    // 대화창은 상태 표시줄 아래에서 시작하지만 아래쪽은 시스템 버튼 막대 뒤까지 내려가므로 아래만 띄운다.
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)) {
        Surface(Modifier.fillMaxSize(), color = clayColors().bg) {
          // S23 실제 플레이에서 0.5cm쯤 겹쳐서 그만큼(약 32dp) 더 올렸다.
          Box(Modifier.fillMaxSize().padding(bottom = bottomPad + 40.dp)) {
            BackHandler(enabled = game != null) { game = null }
            when (game) {
                null -> PlaygroundMenu(
                    balance = balance,
                    // 동물 블록은 난이도를 고를 때 낸다. 나머지는 들어갈 때 낸다.
                    onPick = { g -> game = g }, // 쿠키는 각 게임에서 난이도를 고를 때 낸다
                    onClose = onClose,
                )
                Game.BLOCKS -> AnimalBlocksGame(onExit = { game = null }, pay = { ok -> pay("BLOCKS", ok) })
                Game.HABITAT -> HabitatGame(onExit = { game = null }, pay = { ok -> pay("HABITAT", ok) })
                Game.WHACK -> WhackGame(onExit = { game = null }, pay = { ok -> pay("WHACK", ok) })
                Game.MERGE -> MergeGame(onExit = { game = null }, pay = { ok -> pay("MERGE", ok) })
                Game.SNAKE -> SnakeGame(onExit = { game = null }, pay = { ok -> pay("SNAKE", ok) })
                Game.SUDOKU -> SudokuGame(onExit = { game = null }, pay = { ok -> pay("SUDOKU", ok) })
                Game.FOSSIL -> FossilGame(onExit = { game = null }, pay = { ok -> pay("FOSSIL", ok) })
                Game.CAMO -> CamoGame(onExit = { game = null }, pay = { ok -> pay("CAMO", ok) })
                Game.LIGHT -> LightGame(onExit = { game = null }, pay = { ok -> pay("LIGHT", ok) })
                Game.MEMORY -> MemoryGame(onExit = { game = null }, pay = { ok -> pay("MEMORY", ok) })
            }
            if (noCookie) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { noCookie = false },
                    confirmButton = { androidx.compose.material3.TextButton(onClick = { noCookie = false }) { Text(L.t("확인")) } },
                    title = { Text(L.t("쿠키가 모자라요")) },
                    text = { Text(L.t("게임 한 판에 쿠키가 필요해요. 문제를 풀어서 쿠키를 모아 와요!") + "\n\uD83C\uDF6A " + balance + " / " + GAME_COST) },
                )
            }
          }
        }
    }
}

@Composable
private fun PlaygroundMenu(balance: Int, onPick: (Game) -> Unit, onClose: () -> Unit) {
    val c = clayColors()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(L.t("놀이터"), color = c.ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(L.t("머리를 쓰는 짧은 게임이에요. 도감 친구들과 함께 놀아요!"), color = c.inkSoft, fontSize = 14.sp, lineHeight = 19.sp)
            }
            Spacer(Modifier.width(10.dp))
            // 내 쿠키
            Column(
                Modifier.clip(RoundedCornerShape(18.dp)).background(c.tile(ClayPalette.Butter)).padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ClayText("🍪 $balance", color = c.accent(ClayPalette.Butter), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(L.t("한 판에") + " $GAME_COST", color = c.accent(ClayPalette.Butter), fontSize = 11.sp)
            }
        }
        val badge = "🍪 $GAME_COST"
        GAME_MENU.forEach { m ->
            ClayListCard(m.emoji, L.t(m.title), L.t(m.sub), m.pastel, drawableName = m.icon, badge = badge) { onPick(m.game) }
        }
        Spacer(Modifier.height(4.dp))
        ClayButton(L.t("닫기"), onClose, Modifier.fillMaxWidth(), pastel = ClayPalette.Clay)
    }
}

/** 놀이터 메뉴 한 칸. icon은 점토 아이콘 그림 이름(res/drawable). 그림이 아직 없으면 emoji를 쓴다. */
private data class GameMenuItem(val game: Game, val emoji: String, val title: String, val sub: String, val pastel: Pastel, val icon: String)

private val GAME_MENU = listOf(
    GameMenuItem(Game.BLOCKS, "🐾", "동물 블록", "같은 동물 3마리를 붙여서 없애요", ClayPalette.Lavender, "clay_game_blocks"),
    GameMenuItem(Game.WHACK, "🐛", "곤충만 잡아라", "구멍에서 나오는 동물 중 정답만 톡! 눌러요", ClayPalette.Sage, "clay_game_whack"),
    GameMenuItem(Game.MERGE, "💧", "합치기", "같은 카드를 합쳐 다음 단계를 만들어요", ClayPalette.Sky, "clay_game_merge"),
    GameMenuItem(Game.SNAKE, "🥕", "먹이 찾기", "동물을 움직여 알맞은 먹이만 먹어요", ClayPalette.Peach, "clay_game_snake"),
    GameMenuItem(Game.HABITAT, "🌍", "서식지 찾기", "떨어지는 동물을 사는 곳에 넣어 줘요", ClayPalette.Mint, "clay_game_habitat"),
    GameMenuItem(Game.MEMORY, "🃏", "도감 짝 맞추기", "사진과 이름 카드의 짝을 찾아요", ClayPalette.Coral, "clay_game_memory"),
    GameMenuItem(Game.SUDOKU, "🧩", "동물 스도쿠", "가로·세로·상자마다 같은 동물이 한 번씩만!", ClayPalette.Butter, "clay_game_sudoku"),
    GameMenuItem(Game.FOSSIL, "🦴", "화석 발굴", "숫자를 보고 화석이 묻힌 곳을 찾아요", ClayPalette.Clay, "clay_game_fossil"),
    GameMenuItem(Game.CAMO, "🦎", "위장의 달인", "풀숲에 숨은 동물을 찾아요", ClayPalette.Sage, "clay_game_camo"),
    GameMenuItem(Game.LIGHT, "🔦", "빛 반사", "거울로 빛을 튕겨 구름을 걷어 내요", ClayPalette.Sky, "clay_game_light"),
)

/** 도감 사진을 작게 불러온다. */
@Composable
internal fun rememberPhoto(file: String, maxPx: Int = 320): ImageBitmap? {
    val context = LocalContext.current
    val bmp by produceState<ImageBitmap?>(null, file) {
        value = withContext(Dispatchers.IO) { RealPhotos.load(context, file, maxPx)?.asImageBitmap() }
    }
    return bmp
}

@Composable
internal fun PhotoCard(c: Creature, modifier: Modifier = Modifier, showName: Boolean = true) {
    val bmp = rememberPhoto(c.file)
    Column(
        modifier.clip(RoundedCornerShape(18.dp)).background(clayColors().card).border(1.dp, clayColors().cardBorder, RoundedCornerShape(18.dp)).padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(14.dp)).background(clayColors().cardBorder)) {
            bmp?.let { Image(it, contentDescription = L.t(c.name), contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
        }
        if (showName) {
            Spacer(Modifier.height(4.dp))
            Text(L.t(c.name), color = clayColors().ink, fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}

@Composable
internal fun GameHeader(title: String, status: String, onExit: () -> Unit) {
    ClayTopBar(title, L.t("놀이터"), onExit, trailing = status)
}

@Composable
internal fun ResultPanel(title: String, line: String, onAgain: () -> Unit, onExit: () -> Unit) {
    val c = clayColors()
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ClayCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ClayIcon("🎉", ClayPalette.Butter, 84.dp, "clay_ui_party")
                Text(title, color = c.ink, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(line, color = c.inkSoft, fontSize = 17.sp, lineHeight = 24.sp, textAlign = TextAlign.Center)
            }
        }
        Spacer(Modifier.height(20.dp))
        ClayButton(L.t("한 번 더") + "  🍪 " + GAME_COST, onAgain, Modifier.fillMaxWidth(), height = 60.dp)
        Spacer(Modifier.height(10.dp))
        ClayButton(L.t("놀이터로 돌아가기"), onExit, Modifier.fillMaxWidth(), pastel = ClayPalette.Clay)
    }
}

// ───────────── 공통: 난이도 고르기 ─────────────

internal data class LevelOption(val label: String, val desc: String, val color: Color)

internal val LEVEL_COLORS = listOf(Color(0xFF43A047), Color(0xFF1E88E5), Color(0xFFE53935))
private val LEVEL_PASTELS = listOf(ClayPalette.Easy, ClayPalette.Normal, ClayPalette.Hard)
private val LEVEL_EMOJI = listOf("🌱", "🌿", "🌳") // 새싹 · 잎 · 나무

@Composable
internal fun LevelPickerScreen(title: String, intro: String, options: List<LevelOption>, onPick: (Int) -> Unit, onExit: () -> Unit) {
    val c = clayColors()
    Column(Modifier.fillMaxSize()) {
        ClayTopBar(title, L.t("놀이터"), onExit)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(intro, color = c.inkSoft, fontSize = 16.sp, lineHeight = 22.sp)
            Text(L.t("난이도를 골라요"), color = c.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            options.forEachIndexed { i, o ->
                val p = LEVEL_PASTELS[i % LEVEL_PASTELS.size]
                ClayListCard(LEVEL_EMOJI[i % 3], L.t(o.label), L.t(o.desc), p, drawableName = "clay_lv_" + (i % 3 + 1), badge = "🍪 $GAME_COST") { onPick(i) }
            }
        }
    }
}

// ───────────── 1. 서식지 찾기 ─────────────
// 도감 사진 카드가 위에서 천천히 내려온다. 바닥에 닿기 전에 아래 서식지 칸 중 맞는 곳을 누른다.
// 초급: 서식지 3곳·8마리·느림 / 중급: 4곳·12마리 / 고급: 4곳·16마리·빠름·하트 2개, 이름 없이 사진만 보고 맞힌다.

private enum class HabitatLevel(val label: String, val desc: String, val habitats: List<Habitat>, val count: Int, val hearts: Int, val slowSec: Float, val fastSec: Float, val showName: Boolean) {
    EASY("초급", "서식지 3곳, 천천히 내려와요", listOf(Habitat.SEA, Habitat.FOREST, Habitat.SAVANNA), 8, 3, 11f, 8f, true),
    NORMAL("중급", "서식지 4곳, 동물이 더 많아요", Habitat.entries, 12, 3, 9f, 5f, true),
    HARD("고급", "이름 없이 사진만 보고 맞혀요. 더 빨라요", Habitat.entries, 16, 2, 7f, 3.5f, false),
}

@Composable
private fun HabitatGame(onExit: () -> Unit, pay: (onPaid: () -> Unit) -> Unit) {
    val context = LocalContext.current
    var level by remember { mutableStateOf<HabitatLevel?>(null) }
    var seed by remember { mutableIntStateOf(0) }
    val lv = level
    if (lv == null) {
        LevelPickerScreen(
            L.t("서식지 찾기"), L.t("떨어지는 동물을 사는 곳에 넣어 줘요"),
            HabitatLevel.entries.mapIndexed { i, l -> LevelOption(l.label, l.desc, LEVEL_COLORS[i]) },
            onPick = { i -> pay { level = HabitatLevel.entries[i]; seed++ } }, onExit = onExit,
        )
        return
    }
    val deck = remember(seed) {
        val pool = GameDex.habitatAnimals(context).filter { it.second in lv.habitats }.shuffled()
        // 동물 수보다 많이 필요하면 한 번 더 섞어 이어 붙인다.
        (pool + pool.shuffled()).take(lv.count)
    }
    var index by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var hearts by remember(seed) { mutableIntStateOf(lv.hearts) }
    var fall by remember(seed) { mutableFloatStateOf(0f) } // 0(위) ~ 1(바닥)
    var feedback by remember(seed) { mutableStateOf<String?>(null) }
    val over = index >= deck.size || hearts <= 0

    fun next(correct: Boolean, msg: String) {
        if (correct) score++ else hearts--
        feedback = msg
        index++
        fall = 0f
    }

    // 떨어지는 움직임. 맞힐수록 slowSec에서 fastSec까지 빨라진다.
    LaunchedEffect(seed, index, over) {
        if (over || deck.isEmpty()) return@LaunchedEffect
        var last = 0L
        while (fall < 1f) {
            withFrameNanos { t ->
                if (last != 0L) {
                    val progress = (score.toFloat() / lv.count).coerceIn(0f, 1f)
                    val sec = lv.slowSec - (lv.slowSec - lv.fastSec) * progress
                    fall += ((t - last) / 1e9f) / sec
                }
                last = t
            }
        }
        val (c, h) = deck[index]
        next(false, L.t("앗, 놓쳤어요!") + " " + L.t(c.name) + " → " + h.emoji + " " + L.t(h.label))
    }
    LaunchedEffect(feedback) { if (feedback != null) { delay(1600); feedback = null } }

    Column(Modifier.fillMaxSize()) {
        GameHeader(L.t("서식지 찾기") + " · " + L.t(lv.label), "♥".repeat(hearts.coerceAtLeast(0)) + "  " + score, onExit)
        if (over) {
            ResultPanel(
                L.t(if (hearts > 0) "다 찾았어요!" else "다음엔 더 잘할 수 있어요!"),
                L.t("맞힌 동물") + " " + score + " / " + deck.size,
                onAgain = { pay { seed++ } }, onExit = onExit,
            )
            return@Column
        }
        val (creature, habitat) = deck[index]
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp)) {
            val cardW = if (lv.showName) 150.dp else 170.dp
            val travel = maxHeight - cardW - 30.dp
            PhotoCard(
                creature,
                Modifier.width(cardW).align(Alignment.TopCenter).offset(y = travel * fall),
                showName = lv.showName,
            )
            feedback?.let {
                Text(
                    it, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)).background(Color(0xCC000000)).padding(10.dp),
                )
            }
        }
        Text(
            "${index + 1} / ${deck.size}  ·  " + L.t("이 동물은 어디에 살까요?"),
            style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 16.dp),
        )
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            lv.habitats.forEach { h ->
                com.gwahakbot.app.ui.ClayButton(
                    "",
                    onClick = {
                        if (h == habitat) next(true, L.t("딩동댕!") + " " + L.t(creature.name) + " → " + h.emoji + " " + L.t(h.label))
                        else next(false, L.t("아쉬워요.") + " " + L.t(creature.name) + " → " + habitat.emoji + " " + L.t(habitat.label))
                    },
                    modifier = Modifier.weight(1f),
                    pastel = h.pastel(),
                    height = 96.dp,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        com.gwahakbot.app.ui.ClayGlyph("clay_hab_" + h.name.lowercase(), h.emoji, 44.dp)
                        Text(L.t(h.label), color = clayColors().accent(h.pastel()), fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2)
                    }
                }
            }
        }
    }
}

private fun Habitat.pastel(): Pastel = when (this) {
    Habitat.SEA -> ClayPalette.Sky
    Habitat.WATER -> ClayPalette.Mint
    Habitat.FOREST -> ClayPalette.Sage
    Habitat.SAVANNA -> ClayPalette.Butter
}

// ───────────── 3. 도감 짝 맞추기 ─────────────
// 카드를 뒤집어 같은 생물끼리 짝 짓는다.
// 초급: 4쌍(사진 ↔ 이름) / 중급: 6쌍(사진 ↔ 이름) / 고급: 6쌍(같은 동물의 서로 다른 품종 사진 ↔ 사진, 예: 진돗개 ↔ 시바견).

private enum class MemoryLevel(val label: String, val desc: String, val pairs: Int, val cols: Int, val breeds: Boolean) {
    EASY("초급", "사진과 이름 4쌍을 찾아요", 4, 2, false),
    NORMAL("중급", "사진과 이름 6쌍을 찾아요", 6, 3, false),
    HARD("고급", "같은 동물의 다른 품종 사진끼리 6쌍을 찾아요", 6, 3, true),
}

/** isPhoto=false면 이름 카드. photo는 이 카드에 보일 사진 파일. */
private data class MemCard(val key: Int, val creature: Creature, val isPhoto: Boolean, val photo: String)

@Composable
private fun MemoryGame(onExit: () -> Unit, pay: (onPaid: () -> Unit) -> Unit) {
    val context = LocalContext.current
    var level by remember { mutableStateOf<MemoryLevel?>(null) }
    var seed by remember { mutableIntStateOf(0) }
    val lv = level
    if (lv == null) {
        LevelPickerScreen(
            L.t("도감 짝 맞추기"), L.t("사진과 이름 카드의 짝을 찾아요"),
            MemoryLevel.entries.mapIndexed { i, l -> LevelOption(l.label, l.desc, LEVEL_COLORS[i]) },
            onPick = { i -> pay { level = MemoryLevel.entries[i]; seed++ } }, onExit = onExit,
        )
        return
    }
    val cards = remember(seed) {
        if (lv.breeds) {
            GameDex.breedGroups(context).shuffled().take(lv.pairs).flatMapIndexed { i, g ->
                val (p1, p2) = g.photos.shuffled().take(2)
                listOf(MemCard(i * 2, g.creature, true, p1), MemCard(i * 2 + 1, g.creature, true, p2))
            }.shuffled()
        } else {
            GameDex.memoryPool(context).shuffled().take(lv.pairs).flatMapIndexed { i, c ->
                listOf(MemCard(i * 2, c, true, c.file), MemCard(i * 2 + 1, c, false, c.file))
            }.shuffled()
        }
    }
    val matched = remember(seed) { mutableStateListOf<String>() }
    val open = remember(seed) { mutableStateListOf<Int>() }
    var tries by remember(seed) { mutableIntStateOf(0) }
    var lastMatch by remember(seed) { mutableStateOf<String?>(null) }
    val over = cards.isNotEmpty() && matched.size * 2 == cards.size

    LaunchedEffect(open.toList()) {
        if (open.size == 2) {
            val a = cards.first { it.key == open[0] }
            val b = cards.first { it.key == open[1] }
            tries++
            if (a.creature.id == b.creature.id) {
                delay(350); matched.add(a.creature.id)
                lastMatch = L.t("짝!") + " " + L.t(a.creature.name) + if (lv.breeds) " · " + L.t("품종은 달라도 같은 동물이에요") else ""
            } else delay(900)
            open.clear()
        }
    }
    LaunchedEffect(lastMatch) { if (lastMatch != null) { delay(1500); lastMatch = null } }

    Column(Modifier.fillMaxSize()) {
        GameHeader(L.t("도감 짝 맞추기") + " · " + L.t(lv.label), L.t("시도") + " " + tries, onExit)
        if (over) {
            ResultPanel(L.t("짝을 모두 찾았어요!"), L.t("시도") + " " + tries, onAgain = { pay { seed++ } }, onExit = onExit)
            return@Column
        }
        Text(
            lastMatch ?: if (lv.breeds) L.t("같은 동물이면 품종이 달라도 짝이에요!") else L.t("사진과 이름을 짝 지어요."),
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
            color = if (lastMatch != null) Color(0xFF43A047) else MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )
        Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            cards.chunked(lv.cols).forEach { row ->
                Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { card ->
                        val isMatched = card.creature.id in matched
                        val faceUp = card.key in open || isMatched
                        Box(
                            Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(14.dp))
                                .background(if (faceUp) clayColors().boardCell else clayColors().tile(ClayPalette.Lavender))
                                .border(2.dp, if (faceUp) clayColors().boardEdge else clayColors().accent(ClayPalette.Lavender).copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                .alpha(if (isMatched) 0.45f else 1f)
                                .clickable(enabled = !faceUp && open.size < 2) { open.add(card.key) },
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                !faceUp -> Text("?", fontSize = 36.sp, color = clayColors().accent(ClayPalette.Lavender), fontWeight = FontWeight.Bold)
                                card.isPhoto -> {
                                    val bmp = rememberPhoto(card.photo)
                                    bmp?.let { Image(it, contentDescription = L.t(card.creature.name), contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
                                    // 고급은 짝을 찾은 뒤에 이름을 보여 준다.
                                    if (lv.breeds && isMatched) Text(
                                        L.t(card.creature.name), color = Color.White, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color(0xAA000000)).padding(4.dp),
                                        textAlign = TextAlign.Center,
                                    )
                                }
                                else -> Text(
                                    L.t(card.creature.name), color = clayColors().ink, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center, modifier = Modifier.padding(6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
