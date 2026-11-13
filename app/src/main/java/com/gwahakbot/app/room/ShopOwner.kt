package com.gwahakbot.app.room

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.gwahakbot.app.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalTime

/** 쿠키봉 상점 주인의 표정(expr)과 대사(text/textRes). expr는 cookiebong_<expr> 이미지 이름과 연결된다. */
class OwnerLine(val expr: String, val text: String = "", val textRes: Int = 0)

object OwnerLines {
    val greet = listOf(
        OwnerLine("wave", textRes = com.gwahakbot.app.R.string.owner_greet_1),
        OwnerLine("happy", textRes = com.gwahakbot.app.R.string.owner_greet_2),
        OwnerLine("proud", textRes = com.gwahakbot.app.R.string.owner_greet_3),
        OwnerLine("happy", textRes = com.gwahakbot.app.R.string.owner_greet_4),
        OwnerLine("default", textRes = com.gwahakbot.app.R.string.owner_greet_5),
    )
    val bought = listOf(
        OwnerLine("cheer", textRes = com.gwahakbot.app.R.string.owner_bought_1),
        OwnerLine("thanks", textRes = com.gwahakbot.app.R.string.owner_bought_2),
        OwnerLine("celebrate", textRes = com.gwahakbot.app.R.string.owner_bought_3),
        OwnerLine("happy", textRes = com.gwahakbot.app.R.string.owner_bought_4),
        OwnerLine("thinking", textRes = com.gwahakbot.app.R.string.owner_bought_5),
    )
    val short = listOf(
        OwnerLine("sad", textRes = com.gwahakbot.app.R.string.owner_short_1),
        OwnerLine("cheer", textRes = com.gwahakbot.app.R.string.owner_short_2),
        OwnerLine("thinking", textRes = com.gwahakbot.app.R.string.owner_short_3),
        OwnerLine("happy", textRes = com.gwahakbot.app.R.string.owner_short_4),
        OwnerLine("sorry", textRes = com.gwahakbot.app.R.string.owner_short_5),
    )
    val rare = listOf(
        OwnerLine("surprised", textRes = com.gwahakbot.app.R.string.owner_rare_1),
        OwnerLine("thinking", textRes = com.gwahakbot.app.R.string.owner_rare_2),
        OwnerLine("thinking", textRes = com.gwahakbot.app.R.string.owner_rare_3),
        OwnerLine("default", textRes = com.gwahakbot.app.R.string.owner_rare_4),
    )
    val event = listOf(
        OwnerLine("celebrate", textRes = com.gwahakbot.app.R.string.owner_event_1),
        OwnerLine("surprised", textRes = com.gwahakbot.app.R.string.owner_event_2),
        OwnerLine("thinking", textRes = com.gwahakbot.app.R.string.owner_event_3),
        OwnerLine("happy", textRes = com.gwahakbot.app.R.string.owner_event_4),
    )
    val info = listOf(
        OwnerLine("proud", textRes = com.gwahakbot.app.R.string.owner_info_1),
        OwnerLine("happy", textRes = com.gwahakbot.app.R.string.owner_info_2),
        OwnerLine("thinking", textRes = com.gwahakbot.app.R.string.owner_info_3),
        OwnerLine("cheer", textRes = com.gwahakbot.app.R.string.owner_info_4),
    )
    val idle = listOf(OwnerLine("sleepy", textRes = com.gwahakbot.app.R.string.owner_idle_1))
    val bye = listOf(OwnerLine("wave", textRes = com.gwahakbot.app.R.string.owner_bye_1))
    val owned = listOf(OwnerLine("surprised", textRes = com.gwahakbot.app.R.string.owner_owned_1))
    val closed = listOf(OwnerLine("sad", textRes = com.gwahakbot.app.R.string.owner_closed_1))
}

@Composable
fun ShopOwnerHeader(line: OwnerLine, overlayId: String?, onTapOwner: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(260.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Box(Modifier.align(Alignment.Center).size(260.dp)) {
          Box(Modifier.size(260.dp).graphicsLayer(scaleX = 1.4f, scaleY = 1.4f, translationY = 18f)) {
            val (sky, view) = when (LocalTime.now().hour) {
                in 6..16 -> Color(0xFF9ED8F5) to "☀️  ☁️"
                in 17..18 -> Color(0xFFF7B267) to "🌇"
                else -> Color(0xFF1E2A55) to "🌙 ✨"
            }
            Box(
                Modifier.offset(80.dp, 50.dp).size(100.dp, 64.dp).background(sky),
                contentAlignment = Alignment.Center,
            ) { com.gwahakbot.app.ui.EmojiText(view, fontSize = 30.sp) }
            DecorImage("shop_bg_window_cut_v2", Modifier.align(Alignment.Center), 260.dp, "shop")
          }
            if (overlayId != null) {
                DecorImage(overlayId, Modifier.align(Alignment.TopEnd).padding(6.dp), 110.dp, "holiday")
            }
        }
        Row(
            Modifier.align(Alignment.BottomCenter).width(260.dp).padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            DecorImage("cookiebong_" + line.expr, Modifier.clickable { onTapOwner() }, 88.dp, "shop")
            Surface(
                Modifier.weight(1f).padding(bottom = 24.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                val prefix = androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.shop_owner_prefix)
                val lineText = if (line.textRes != 0) androidx.compose.ui.res.stringResource(line.textRes) else line.text
                Text(prefix + lineText, Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
