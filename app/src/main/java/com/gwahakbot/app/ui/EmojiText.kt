package com.gwahakbot.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 글자 맨 앞의 이모지 하나를 우리 그림 아이콘으로 바꿔 보여 준다.
// 아이콘이 아직 없는 이모지는 그대로 글자로 보인다(없는 그림 때문에 앱이 멈추지 않게).
// 맨 앞에 "res:이름 " 을 쓰면 그 이름의 그림을 직접 쓴다.
private val EMOJI_ICON = mapOf(
    "☀️" to "ic_time_day",
    "☀" to "ic_time_day",
    "🌇" to "ic_time_sunset",
    "🌙" to "ic_time_night",
    "🍪" to "ic_stat_cookie",
    "⭕" to "ic_mark_correct",
    "❌" to "ic_mark_wrong",
    "🔍" to "ic_icon_search",
    "⚠" to "ic_ui_warning",
    "⚠️" to "ic_ui_warning",
    "💡" to "ic_icon_idea",
)

@Composable
fun EmojiText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    style: TextStyle = LocalTextStyle.current,
) {
    val context = LocalContext.current
    val space = text.indexOf(' ')
    val head = if (space > 0) text.substring(0, space) else text
    val resName = if (head.startsWith("res:")) head.removePrefix("res:") else EMOJI_ICON[head]
    val resId = remember(resName) {
        if (resName == null) 0 else context.resources.getIdentifier(resName, "drawable", context.packageName)
    }
    if (resId == 0) {
        Text(text, modifier, color = color, fontSize = fontSize, fontWeight = fontWeight, style = style)
        return
    }
    val rest = if (space > 0) text.substring(space + 1).trimStart() else ""
    val iconSize = (if (fontSize == TextUnit.Unspecified) (if (style.fontSize == TextUnit.Unspecified) 16.sp else style.fontSize) else fontSize).value.dp * 1.35f
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(resId), contentDescription = null, modifier = Modifier.size(iconSize))
        if (rest.isNotEmpty()) {
            Spacer(Modifier.width(4.dp))
            Text(rest, color = color, fontSize = fontSize, fontWeight = fontWeight, style = style)
        }
    }
}
