package com.gwahakbot.app.sim

import androidx.compose.foundation.Canvas
import com.gwahakbot.app.ui.EmojiText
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

val FOOD_CHAIN = listOf("🌿 풀", "🦗 메뚜기", "🐸 개구리", "🐍 뱀", "🦅 독수리")

fun foodRole(i: Int): String = when (i) {
    0 -> "생산자 (햇빛으로 스스로 양분을 만들어요)"
    FOOD_CHAIN.lastIndex -> "최종 소비자 (먹이 사슬의 맨 끝)"
    else -> "소비자 (다른 생물을 먹어요)"
}

/** i번 생물이 사라졌을 때: 그것을 먹던 쪽(위)은 먹이가 줄고, 그것이 먹던 쪽(아래)은 늘어난다. */
fun foodRemovedText(i: Int): String {
    val name = FOOD_CHAIN[i].substringAfter(' ')
    val up = if (i < FOOD_CHAIN.lastIndex) FOOD_CHAIN[i + 1].substringAfter(' ') else null
    val down = if (i > 0) FOOD_CHAIN[i - 1].substringAfter(' ') else null
    return buildString {
        append("${name}이(가) 사라졌어요. ")
        if (down != null) append("${down}은(는) 잡아먹히지 않아 처음엔 늘어나요. ")
        if (up != null) append("${up}은(는) 먹이가 없어 줄어들어요. ")
        append("한 생물이 변하면 다른 생물도 영향을 받아요.")
    }
}

// 먹이 사슬: 생물을 누르면 역할을 알려 주고, "사라지면?"으로 사슬이 어떻게 변하는지 본다.
@Composable
fun FoodChainSim() {
    var sel by remember { mutableIntStateOf(0) }
    var gone by remember { mutableStateOf(-1) }
    Text("화살표는 \"먹히는 쪽 → 먹는 쪽\"이에요. 생물을 눌러 역할을 알아봐요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        FOOD_CHAIN.forEachIndexed { i, n ->
            FilterChip(selected = sel == i, onClick = { sel = i; gone = -1 }, label = { EmojiText(if (gone == i) "❌" else n.substringBefore(' ')) })
            if (i < FOOD_CHAIN.lastIndex) Text("→")
        }
    }
    Spacer(Modifier.height(6.dp))
    Text(FOOD_CHAIN[sel] + " : " + foodRole(sel), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(6.dp))
    SceneImage("sim_n68", sel + 1)
    Spacer(Modifier.height(6.dp))
    Canvas(Modifier.fillMaxWidth().height(60.dp)) {
        val n = FOOD_CHAIN.size
        for (i in 0 until n) {
            val h = if (gone == -1) 30f else when {
                i == gone -> 0f
                i == gone - 1 -> 48f
                i == gone + 1 -> 12f
                else -> 30f
            }
            val w = size.width / n
            drawRect(if (i == 0) Color(0xFF66BB6A) else Color(0xFF8D6E63), Offset(i * w + w * 0.25f, size.height - h.dp.toPx()), Size(w * 0.5f, h.dp.toPx()))
        }
    }
    Text(if (gone == -1) "막대는 생물의 수예요." else foodRemovedText(gone), style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(8.dp))
    Button(onClick = { gone = sel }) { Text("선택한 생물이 사라지면?") }
}
