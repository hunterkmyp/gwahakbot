package com.gwahakbot.app.games

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gwahakbot.app.ui.L

// 화석 발굴(지뢰 찾기 방식): 숫자는 "주변 8칸에 묻힌 화석 수". 화석 칸은 파지 말고 붓으로 표시한다.
// 초급: 7×7·화석 5개·하트 3 / 중급: 8×8·화석 9개·하트 2 / 고급: 9×9·화석 14개·하트 1

private enum class FossilLevel(val label: String, val desc: String, val size: Int, val fossils: Int, val hearts: Int) {
    EASY("초급", "작은 발굴지, 화석 5개, 하트 3개", 7, 5, 3),
    NORMAL("중급", "화석 9개, 하트 2개", 8, 9, 2),
    HARD("고급", "넓은 발굴지, 화석 14개, 하트 1개", 9, 14, 1),
}

private val FOSSIL_KINDS = listOf("🦴", "🐚", "🦕", "🦖", "🪸", "🦐") // 뼈 조개(암모나이트) 공룡 산호 새우(삼엽충 대신)
private val FOSSIL_ICONS = listOf("clay_fossil_bone", "clay_fossil_ammonite", "clay_fossil_sauropod", "clay_fossil_trex", "clay_fossil_coral", "clay_fossil_trilobite")
private val NUMBER_COLORS = listOf(Color.Transparent, Color(0xFF1565C0), Color(0xFF2E7D32), Color(0xFFC62828), Color(0xFF6A1B9A), Color(0xFF8D6E63), Color(0xFF00838F), Color.Black, Color.Gray)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FossilGame(onExit: () -> Unit, pay: (onPaid: () -> Unit) -> Unit) {
    var level by remember { mutableStateOf<FossilLevel?>(null) }
    var seed by remember { mutableIntStateOf(0) }
    val lv = level
    if (lv == null) {
        LevelPickerScreen(
            L.t("화석 발굴"), L.t("숫자를 보고 화석이 묻힌 곳을 찾아 붓으로 표시해요"),
            FossilLevel.entries.mapIndexed { i, l -> LevelOption(l.label, l.desc, LEVEL_COLORS[i]) },
            onPick = { i -> pay { level = FossilLevel.entries[i]; seed++ } }, onExit = onExit,
        )
        return
    }
    val engine = remember(seed) { FossilEngine(lv.size, lv.size, lv.fossils) }
    var tick by remember(seed) { mutableIntStateOf(0) }
    var hearts by remember(seed) { mutableIntStateOf(lv.hearts) }
    var brushMode by remember(seed) { mutableStateOf(false) }
    var msg by remember(seed) { mutableStateOf<String?>(null) }
    val won = engine.cleared()
    val lost = hearts <= 0

    fun tap(i: Int) {
        if (won || lost) return
        if (brushMode) engine.toggleMark(i)
        else when (engine.dig(i)) {
            FossilEngine.Dig.BROKE -> { hearts--; msg = L.t("앗! 화석이 깨졌어요. 숫자를 잘 보세요") }
            FossilEngine.Dig.SAFE -> msg = null
            FossilEngine.Dig.IGNORED -> Unit
        }
        tick++
    }

    Column(Modifier.fillMaxSize()) {
        if (tick < 0) return@Column
        val markedCount = engine.marked.count { it }
        GameHeader(L.t("화석 발굴") + " · " + L.t(lv.label), "♥".repeat(hearts.coerceAtLeast(0)) + "  🖌 $markedCount/${lv.fossils}", onExit)
        if (won || lost) {
            ResultPanel(
                if (won) L.t("발굴 성공! 화석을 모두 지켰어요") else L.t("화석이 다 깨졌어요"),
                L.t("화석은 아주 오래전 생물의 흔적이 돌 속에 남은 거예요."),
                onAgain = { pay { seed++ } }, onExit = onExit,
            )
            return@Column
        }
        Text(
            msg ?: L.t("숫자 = 둘레 8칸에 묻힌 화석 수. 화석 같으면 붓으로 표시!"),
            style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            color = if (msg != null) Color(0xFFE53935) else MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth().padding(8.dp),
        )
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(12.dp), contentAlignment = Alignment.Center) {
            if (tick < 0) return@BoxWithConstraints
            val cell = minOf(maxWidth / engine.cols, maxHeight / engine.rows)
            Column(Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xFF5D4037))) {
                for (r in 0 until engine.rows) {
                    Row {
                        for (c in 0 until engine.cols) {
                            val i = engine.idx(r, c)
                            val isOpen = engine.open[i]
                            Box(
                                Modifier.size(cell).padding(1.5.dp).clip(RoundedCornerShape(6.dp))
                                    .background(
                                        when {
                                            engine.broken[i] -> Color(0xFFE57373)
                                            isOpen -> Color(0xFFF3E5C8)
                                            else -> Color(0xFF8D6E63)
                                        },
                                    )
                                    // 길게 누르면 붓 표시(버튼 대신 써도 된다)
                                    .combinedClickable(onClick = { tap(i) }, onLongClick = { engine.toggleMark(i); tick++ }),
                                contentAlignment = Alignment.Center,
                            ) {
                                val fs = (cell.value * 0.5f).sp
                                when {
                                    engine.broken[i] -> com.gwahakbot.app.ui.ClayGlyph("clay_tool_crack", "💥", cell * 0.8f)
                                    engine.marked[i] -> com.gwahakbot.app.ui.ClayGlyph("clay_tool_brush", "🖌", cell * 0.8f)
                                    isOpen -> {
                                        val n = engine.count(i)
                                        if (n > 0) Text("$n", fontSize = fs, fontWeight = FontWeight.ExtraBold, color = NUMBER_COLORS[n])
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        // 삽/붓 바꾸기
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ModeButton("⛏ " + L.t("파기"), !brushMode, Modifier.weight(1f)) { brushMode = false }
            ModeButton("🖌 " + L.t("붓으로 표시"), brushMode, Modifier.weight(1f)) { brushMode = true }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text(L.t("발굴할 화석") + ": ", style = MaterialTheme.typography.bodySmall)
            FOSSIL_ICONS.take(4).forEach { com.gwahakbot.app.ui.ClayGlyph(it, "", 28.dp) }
        }
    }
}

@Composable
private fun ModeButton(label: String, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick, modifier = modifier.height(56.dp), shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (on) Color(0xFFF4511E) else Color(0xFF455A64), contentColor = Color.White,
        ),
    ) { com.gwahakbot.app.ui.ClayText(label, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
}
