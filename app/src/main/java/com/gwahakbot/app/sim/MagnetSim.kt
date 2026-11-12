package com.gwahakbot.app.sim

import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// 자석 실험: 물건을 고르면 자석이 내려가 가까이 갔다가 올라온다. 철로 된 물건은 붙어서 같이 올라온다.
@Composable
fun MagnetSim(preselect: String?) {
    var chosen by remember(preselect) { mutableStateOf(CONDUCTOR_ITEMS.firstOrNull { it.key == preselect }) }
    var trial by remember { mutableIntStateOf(0) }
    // 0 = 쉬는 중, 1 = 자석이 내려가는 중, 2 = 자석이 올라오는 중(끝)
    var phase by remember { mutableIntStateOf(0) }

    LaunchedEffect(chosen, trial) {
        if (chosen != null) {
            phase = 0
            delay(250)
            phase = 1
            delay(900)
            phase = 2
        }
    }

    val item = chosen
    val magnetic = item != null && item.key in MAGNETIC_KEYS
    SceneImage("sim_n10", if (item == null) 1 else if (phase < 2) 2 else if (magnetic) 3 else 5)
    val magnetY by animateDpAsState(if (phase == 1) 100.dp else 0.dp, tween(700), label = "magnetY")
    val itemY by animateDpAsState(if (magnetic && phase == 2) (-92).dp else 0.dp, tween(700), label = "itemY")

    Text("물건을 골라 자석을 가까이 가져가 봐요. 붙을까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(12.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF1F5F9))
    ) {
        com.gwahakbot.app.ui.EmojiText("🧲", fontSize = 48.sp, modifier = Modifier.align(Alignment.TopCenter).offset(y = magnetY))
        if (item != null) {
            com.gwahakbot.app.ui.EmojiText(item.icon, fontSize = 40.sp, modifier = Modifier.align(Alignment.BottomCenter).offset(y = itemY))
        } else {
            Text("물건을 골라요", modifier = Modifier.align(Alignment.BottomCenter), style = MaterialTheme.typography.bodyMedium, color = Color(0xFF0F172A))
        }
    }
    Spacer(Modifier.height(12.dp))
    Text(
        when {
            item == null -> "아직 아무것도 고르지 않았어요."
            phase < 2 -> "${item.label}에 자석을 가까이 가져가요…"
            magnetic -> "${item.label}은(는) 철로 되어 있어서 자석에 붙어요!"
            else -> "${item.label}은(는) 자석에 붙지 않아요."
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(16.dp))
    ItemGrid(CONDUCTOR_ITEMS, item) { chosen = it; trial += 1 }
}
