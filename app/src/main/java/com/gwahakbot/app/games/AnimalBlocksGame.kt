package com.gwahakbot.app.games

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gwahakbot.app.ui.L
import kotlinx.coroutines.delay

// 동물 블록: 동물 2개가 한 쌍으로 떨어진다. 같은 동물 3개 이상을 붙이면 사라진다.
// 조작: ◀ ▶ 옮기기, ↻ 돌리기, ⬇ 바로 내리기. 판이 꽉 차면 끝.

private val ANIMALS = listOf("🐶", "🐱", "🐰", "🐸", "🐼") // 강아지 고양이 토끼 개구리 판다
private val ANIMAL_BG = listOf(Color(0xFFF6B26B), Color(0xFF9FC5E8), Color(0xFFF4CCCC), Color(0xFFB6D7A8), Color(0xFFD9D2E9))
private val ANIMAL_NAMES = listOf("강아지", "고양이", "토끼", "개구리", "판다")

@Composable
fun AnimalBlocksGame(onExit: () -> Unit) {
    var seed by remember { mutableIntStateOf(0) }
    val engine = remember(seed) { AnimalBlocksEngine().also { it.spawn() } }
    var tick by remember(seed) { mutableIntStateOf(0) }      // 바뀔 때마다 판을 다시 그린다
    var busy by remember(seed) { mutableStateOf(false) }     // 터지는 중에는 조작을 막는다
    var flash by remember(seed) { mutableStateOf<Set<Int>>(emptySet()) }
    var comboText by remember(seed) { mutableStateOf<String?>(null) }
    var best by remember { mutableIntStateOf(0) }

    fun redraw() { tick++ }

    // 고정 → 지우기·내리기를 눈에 보이게 천천히 한다.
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

    // 떨어지는 속도: 처음 0.8초마다 한 칸, 지운 블록이 많을수록 빨라진다(최소 0.3초).
    LaunchedEffect(seed) {
        while (!engine.gameOver) {
            val interval = (800 - engine.cleared * 6).coerceAtLeast(300).toLong()
            delay(interval)
            if (busy || engine.gameOver) continue
            if (!engine.stepDown()) settleAnimated() else redraw()
        }
    }
    LaunchedEffect(comboText) { if (comboText != null) { delay(1000); comboText = null } }

    var dropRequest by remember(seed) { mutableIntStateOf(0) }
    LaunchedEffect(dropRequest) {
        if (dropRequest > 0 && !busy && !engine.gameOver) { engine.hardDrop(); redraw(); settleAnimated() }
    }

    Column(Modifier.fillMaxSize()) {
        // 엔진 값은 Compose 상태가 아니므로, tick을 읽어 바뀔 때마다 화면 전체를 다시 그린다.
        if (tick < 0) return@Column
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onExit) { Text(L.t("← 놀이터")) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(L.t("동물 블록"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(L.t("점수") + " ${engine.score}  ·  " + L.t("최고") + " $best", style = MaterialTheme.typography.bodyMedium)
            }
            // 다음 쌍 미리보기
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(L.t("다음"), fontSize = 12.sp)
                Cell(engine.next.first, 26.dp)
                Cell(engine.next.second, 26.dp)
            }
        }

        if (engine.gameOver) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("🎉", fontSize = 64.sp)
                Text(L.t("판이 꽉 찼어요!"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(L.t("점수") + " ${engine.score}  ·  " + L.t("지운 블록") + " ${engine.cleared}", style = MaterialTheme.typography.titleMedium)
                Button(onClick = { seed++ }, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text(L.t("한 번 더"), fontSize = 18.sp) }
                OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth()) { Text(L.t("놀이터로 돌아가기")) }
            }
            return@Column
        }

        Text(
            L.t("같은 동물 3마리를 붙이면 사라져요!"),
            style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 16.dp),
        )
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 12.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
            if (tick < 0) return@BoxWithConstraints // 판 다시 그리기용
            val cell = minOf(maxWidth / engine.width, maxHeight / engine.height)
            val p = engine.piece
            val ghost = engine.ghost()
            Column(
                Modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFF14213A))
                    .border(2.dp, Color(0xFF5B8DEF), RoundedCornerShape(12.dp)),
            ) {
                for (r in 0 until engine.height) {
                    Row {
                        for (c in 0 until engine.width) {
                            val i = r * engine.width + c
                            val v = when {
                                p != null && p.r == r && p.c == c -> p.a
                                p != null && p.br == r && p.bc == c -> p.b
                                else -> engine[r, c]
                            }
                            val isGhost = v == -1 && ghost != null &&
                                ((ghost.r == r && ghost.c == c) || (ghost.br == r && ghost.bc == c))
                            Box(Modifier.size(cell), contentAlignment = Alignment.Center) {
                                when {
                                    i in flash -> Text("✨", fontSize = (cell.value * 0.6f).sp)
                                    v >= 0 -> Cell(v, cell - 2.dp)
                                    isGhost -> Box(Modifier.size(cell - 6.dp).clip(RoundedCornerShape(8.dp)).border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(8.dp)))
                                }
                            }
                        }
                    }
                }
            }
            comboText?.let {
                Text(
                    it, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xCCF4511E)).padding(horizontal = 18.dp, vertical = 8.dp),
                )
            }
        }
        // 조작 버튼(아이 손가락에 맞게 크게)
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CtrlButton("◀", Modifier.weight(1f)) { if (!busy && engine.move(-1)) redraw() }
            CtrlButton("↻", Modifier.weight(1f)) { if (!busy && engine.rotate()) redraw() }
            CtrlButton("⬇", Modifier.weight(1f)) { if (!busy) dropRequest++ }
            CtrlButton("▶", Modifier.weight(1f)) { if (!busy && engine.move(1)) redraw() }
        }
    }
}

@Composable
private fun Cell(kind: Int, size: Dp) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(8.dp)).background(ANIMAL_BG[kind % ANIMAL_BG.size]),
        contentAlignment = Alignment.Center,
    ) {
        Text(ANIMALS[kind % ANIMALS.size], fontSize = (size.value * 0.62f).sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun CtrlButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B4C8C), contentColor = Color.White),
    ) { Text(label, fontSize = 28.sp, fontWeight = FontWeight.Bold) }
}
