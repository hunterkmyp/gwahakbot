package com.gwahakbot.app.games

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gwahakbot.app.ui.L

// 동물 스도쿠: 가로줄·세로줄·굵은 상자마다 같은 동물이 한 번씩만 들어가요.
// 칸을 누르고 아래 동물을 고르면 들어간다. 겹치면 빨갛게 보인다.
// 초급: 4×4, 빈칸 6 / 중급: 4×4, 빈칸 가장 많이 / 고급: 6×6

private enum class SudokuLevel(val label: String, val desc: String, val n: Int, val remove: Int) {
    EASY("초급", "4×4, 동물 4마리, 빈칸이 적어요", 4, 6),
    NORMAL("중급", "4×4, 빈칸이 많아요", 4, 11),
    HARD("고급", "6×6, 동물 6마리", 6, 22),
}

private val SUDOKU_ANIMALS = listOf("sp_dog", "sp_cat", "sp_rabbit", "sp_panda", "sp_frog", "sp_penguin")

@Composable
fun SudokuGame(onExit: () -> Unit, pay: (onPaid: () -> Unit) -> Unit) {
    val context = LocalContext.current
    var level by remember { mutableStateOf<SudokuLevel?>(null) }
    var seed by remember { mutableIntStateOf(0) }
    val lv = level
    if (lv == null) {
        LevelPickerScreen(
            L.t("동물 스도쿠"), L.t("가로줄·세로줄·굵은 상자마다 같은 동물이 한 번씩만!"),
            SudokuLevel.entries.mapIndexed { i, l -> LevelOption(l.label, l.desc, LEVEL_COLORS[i]) },
            onPick = { i -> pay { level = SudokuLevel.entries[i]; seed++ } }, onExit = onExit,
        )
        return
    }
    val animals = remember(seed) { GameSets.creatures(context, SUDOKU_ANIMALS.shuffled().take(lv.n)) }
    val engine = remember(seed) { SudokuEngine(lv.n).also { it.generate(lv.remove) } }
    var tick by remember(seed) { mutableIntStateOf(0) }
    var selected by remember(seed) { mutableStateOf<Int?>(null) }
    var moves by remember(seed) { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        if (tick < 0) return@Column
        GameHeader(L.t("동물 스도쿠") + " · " + L.t(lv.label), L.t("시도") + " $moves", onExit)
        if (animals.size < lv.n) { Text("…"); return@Column }
        if (engine.solved()) {
            ResultPanel(L.t("스도쿠 완성!"), L.t("시도") + " $moves", onAgain = { pay { seed++ } }, onExit = onExit)
            return@Column
        }
        Text(
            L.t("칸을 누르고 아래에서 동물을 골라요"), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(8.dp),
        )
        val bad = engine.conflicts()
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(12.dp), contentAlignment = Alignment.Center) {
            if (tick < 0) return@BoxWithConstraints
            val cell = minOf(maxWidth, maxHeight) / engine.n
            Column(Modifier.border(3.dp, com.gwahakbot.app.ui.clayColors().boardEdge, RoundedCornerShape(8.dp)).clip(RoundedCornerShape(8.dp))) {
                for (r in 0 until engine.n) {
                    Row {
                        for (c in 0 until engine.n) {
                            val i = engine.idx(r, c)
                            val v = engine.board[i]
                            // 상자 경계는 굵게
                            val boxShade = ((r / engine.boxH) + (c / engine.boxW)) % 2 == 0
                            Box(
                                Modifier.size(cell)
                                    .background(
                                        when {
                                            selected == i -> com.gwahakbot.app.ui.clayColors().tile(com.gwahakbot.app.ui.ClayPalette.Butter)
                                            i in bad -> com.gwahakbot.app.ui.clayColors().tile(com.gwahakbot.app.ui.ClayPalette.Coral)
                                            boxShade -> com.gwahakbot.app.ui.clayColors().board
                                            else -> com.gwahakbot.app.ui.clayColors().boardCell
                                        },
                                    )
                                    .border(0.5.dp, com.gwahakbot.app.ui.clayColors().boardEdge)
                                    .clickable(enabled = !engine.given[i]) { selected = i; tick++ },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (v > 0) AnimalChip(animals[v - 1], cell - 8.dp, faded = !engine.given[i] && false)
                                if (engine.given[i]) Box(Modifier.align(Alignment.TopEnd).padding(3.dp).size(6.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFFFFD54F)))
                            }
                        }
                    }
                }
            }
        }
        // 동물 고르기
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            animals.forEachIndexed { k, a ->
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(com.gwahakbot.app.ui.clayColors().tile(com.gwahakbot.app.ui.ClayPalette.Sky))
                        .clickable {
                            val s = selected ?: return@clickable
                            engine.board[s] = k + 1; moves++; tick++
                        }.padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AnimalChip(a, 48.dp)
                    Text(L.t(a.name), color = com.gwahakbot.app.ui.clayColors().ink, fontSize = 11.sp, maxLines = 1, textAlign = TextAlign.Center)
                }
            }
            Column(
                Modifier.weight(1f).aspectRatio(0.8f).clip(RoundedCornerShape(12.dp)).background(com.gwahakbot.app.ui.clayColors().tile(com.gwahakbot.app.ui.ClayPalette.Clay))
                    .clickable { val s = selected ?: return@clickable; engine.board[s] = 0; tick++ },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
            ) { Text("⌫", fontSize = 26.sp, color = com.gwahakbot.app.ui.clayColors().accent(com.gwahakbot.app.ui.ClayPalette.Clay), fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun AnimalChip(c: Creature, size: Dp, faded: Boolean = false) {
    val bmp = rememberPhoto(c.file, 160)
    Box(Modifier.size(size).clip(RoundedCornerShape(10.dp)).background(com.gwahakbot.app.ui.clayColors().boardCell).alpha(if (faded) 0.6f else 1f)) {
        bmp?.let { Image(it, contentDescription = L.t(c.name), contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
    }
}
