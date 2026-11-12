package com.gwahakbot.app.sim

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// 뜨고 가라앉기 실험: 물건을 고르면 물 위에서 떨어져, 뜨는 물건은 수면에 머물고 가라앉는 물건은 바닥까지 내려간다.
@Composable
fun FloatSim(preselect: String?) {
    val items = remember { FLOAT_ITEMS }
    var chosen by remember(preselect) { mutableStateOf(items.firstOrNull { it.key == preselect }) }
    var trial by remember { mutableIntStateOf(0) }
    var dropped by remember { mutableStateOf(false) }

    LaunchedEffect(chosen, trial) {
        if (chosen != null) {
            dropped = false
            delay(250)
            dropped = true
        }
    }

    val item = chosen
    val floats = item != null && FLOAT_RESULT[item.key] == true
    SceneImage("sim_n11", if (item == null) 1 else if (!dropped) 2 else if (floats) 3 else 5)
    val sceneHeight = 200.dp
    val surface = 90.dp
    val target: Dp = when {
        !dropped || item == null -> 4.dp
        floats -> surface - 36.dp
        else -> sceneHeight - 56.dp
    }
    val spec: FiniteAnimationSpec<Dp> = if (dropped) tween(1000) else snap()
    val y by animateDpAsState(target, spec, label = "itemY")

    Text("물건을 골라 물에 넣어 봐요. 뜰까요, 가라앉을까요?", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(12.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(sceneHeight)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF1F5F9))
    ) {
        // 물
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(sceneHeight - surface)
                .background(Color(0xFF8CCBF2))
        )
        if (item != null) {
            com.gwahakbot.app.ui.EmojiText(item.icon, fontSize = 36.sp, modifier = Modifier.align(Alignment.TopCenter).offset(y = y))
        } else {
            Text("물건을 골라요", modifier = Modifier.align(Alignment.TopCenter).offset(y = 8.dp), style = MaterialTheme.typography.bodyMedium, color = Color(0xFF0F172A))
        }
    }
    Spacer(Modifier.height(12.dp))
    Text(
        when {
            item == null -> "아직 아무것도 고르지 않았어요."
            !dropped -> "${item.label}을(를) 물에 넣어요…"
            floats -> "${item.label}은(는) 물 위에 떠요!"
            else -> "${item.label}은(는) 물속으로 가라앉아요."
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(16.dp))
    ItemGrid(items, item) { chosen = it; trial += 1 }
}
