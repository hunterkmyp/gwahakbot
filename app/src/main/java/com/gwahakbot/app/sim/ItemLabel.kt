package com.gwahakbot.app.sim

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 물건 버튼 안의 그림 + 이름. 그림은 ic_cond_c01.. (CONDUCTOR_ITEMS 순서)를 쓰고, 없으면 이모지로 대신한다.
@Composable
fun ItemLabel(item: ConductorItem) {
    val context = LocalContext.current
    val resId = remember(item.key) {
        val n = CONDUCTOR_ITEMS.indexOfFirst { it.key == item.key } + 1
        if (n <= 0) 0 else context.resources.getIdentifier("ic_cond_c%02d".format(n), "drawable", context.packageName)
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (resId != 0) {
            Image(painterResource(resId), contentDescription = null, modifier = Modifier.size(44.dp))
        } else {
            com.gwahakbot.app.ui.EmojiText(item.icon, fontSize = 32.sp)
        }
        Text(item.label, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
    }
}
