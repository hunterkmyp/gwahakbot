package com.gwahakbot.app.sim

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 에너지가 바뀌는 기구/현상: 들어가는 에너지, 나오는 에너지, 작동할 때 보이는 모습 */
data class EnergyDevice(
    val label: String, val key: String, val icon: String,
    val input: String, val output: String, val outIcon: String, val action: String,
)

val ENERGY_DEVICES: List<EnergyDevice> = listOf(
    EnergyDevice("전구", "전구", "res:ic_u5_044", "전기 에너지", "빛 에너지(와 열 에너지)", "res:ic_u5_052", "전구가 환하게 빛나고 조금 따뜻해져요."),
    EnergyDevice("선풍기", "선풍기", "🌀", "전기 에너지", "운동 에너지", "💨", "날개가 빙글빙글 돌아요."),
    EnergyDevice("전기난로", "전기난로", "res:ic_u5_042", "전기 에너지", "열 에너지", "🌡️", "따뜻한 열이 나와요."),
    EnergyDevice("전기 주전자", "전기 주전자", "🫖", "전기 에너지", "열 에너지", "🌡️", "물이 뜨거워져요."),
    EnergyDevice("스피커", "스피커", "🔊", "전기 에너지", "소리 에너지", "🎵", "소리가 나와요."),
    EnergyDevice("태양 전지", "태양 전지", "res:ic_u5_047", "빛 에너지", "전기 에너지", "⚡", "햇빛을 받아 전기가 만들어져요."),
    EnergyDevice("건전지", "건전지", "🔋", "화학 에너지", "전기 에너지", "⚡", "건전지 속 화학 에너지가 전기가 돼요."),
    EnergyDevice("발전기", "발전기", "res:ic_u5_048", "운동 에너지", "전기 에너지", "⚡", "돌려서 전기를 만들어요."),
    EnergyDevice("식물의 잎", "식물의 잎", "res:ic_u5_049", "빛 에너지", "화학 에너지", "🍬", "햇빛으로 양분을 만들어요(광합성)."),
    EnergyDevice("미끄럼틀", "미끄럼틀", "res:ic_u5_050", "위치 에너지", "운동 에너지", "💨", "높은 곳에서 내려오며 빨라져요."),
    EnergyDevice("손 비비기", "손을 빠르게 비비", "res:ic_u5_051", "운동 에너지", "열 에너지", "🌡️", "손바닥이 따뜻해져요."),
)

/** 문제 글에 나온 기구를 찾는다. "다음 중 …" 문제는 고르는 문제라서 미리 고르지 않는다. */
fun findEnergyKey(text: String): String? {
    if (text.startsWith("다음 중")) return null
    return ENERGY_DEVICES.firstOrNull { text.contains(it.key) }?.key
}

// 에너지 전환: 기구를 골라 '작동'을 누르면 들어간 에너지가 어떤 에너지로 바뀌는지 보여 준다.
@Composable
fun EnergySim(preselect: String?) {
    var device by remember(preselect) { mutableStateOf(ENERGY_DEVICES.firstOrNull { it.key == preselect } ?: ENERGY_DEVICES[0]) }
    var on by remember { mutableStateOf(false) }
    Text("기구를 골라 작동시켜 봐요. 에너지는 모양이 바뀌어요.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(6.dp))
    ItemGrid(
        ENERGY_DEVICES.map { ConductorItem(it.label, it.key, false, it.icon) },
        ConductorItem(device.label, device.key, false, device.icon),
    ) { picked -> device = ENERGY_DEVICES.first { it.key == picked.key }; on = false }
    Spacer(Modifier.height(6.dp))
    val sp = rememberSceneProgress(on, 4f)
    SceneImage("sim_n29", if (!on) 1 else sceneFrame(sp).coerceAtLeast(2))
    val pulse = rememberInfiniteTransition(label = "pulse")
    val scale by pulse.animateFloat(
        initialValue = 1f, targetValue = 1.35f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "scale"
    )
    val s = if (on) scale else 1f
    Row(
        Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
    ) {
        EnergyBox("들어가는\n에너지", device.input, "🔌", 1f, Modifier.weight(1f))
        com.gwahakbot.app.ui.EmojiText("res:ic_u5_011", fontSize = 18.sp)
        EnergyBox("기구", device.label, device.icon, s, Modifier.weight(1f))
        com.gwahakbot.app.ui.EmojiText("res:ic_u5_011", fontSize = 18.sp)
        EnergyBox("나오는\n에너지", if (on) device.output else "?", if (on) device.outIcon else "❔", s, Modifier.weight(1f))
    }
    Spacer(Modifier.height(8.dp))
    Text(
        if (!on) "'작동!'을 눌러 봐요." else "${device.action}\n${device.input}가 ${device.output}로 바뀌었어요.",
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { on = !on }) { Text(if (!on) "▶ 작동!" else "처음으로") }
}

@Composable
private fun EnergyBox(title: String, value: String, icon: String, scale: Float, modifier: Modifier) {
    Card(modifier = modifier, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
        Column(Modifier.padding(6.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontSize = 10.sp, textAlign = TextAlign.Center)
            com.gwahakbot.app.ui.EmojiText(icon, fontSize = 28.sp, modifier = Modifier.graphicsLayer(scaleX = scale, scaleY = scale))
            Text(value, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}
