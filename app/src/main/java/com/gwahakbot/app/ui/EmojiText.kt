package com.gwahakbot.app.ui

import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalTextStyle
import com.gwahakbot.app.ui.Text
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
// 그림이 필요 없는 색 도형 이모지는 색 칩으로 그린다.
private val EMOJI_CHIP = mapOf(
    "🟣" to Color(0xFF9B59B6), "⬛" to Color(0xFF2B2B33), "🟫" to Color(0xFF8B5A2B),
    "🩵" to Color(0xFF9BD8F5), "🍦" to Color(0xFFFFE4C4), "🍓" to Color(0xFFFF8FA8),
)

private val EMOJI_ICON = mapOf(
    "🥛" to "ic_u8_001",
    "📏" to "ic_u8_002",
    "🎨" to "ic_u8_003",
    "🪴" to "ic_u8_004",
    "🥣" to "ic_u8_005",
    "📝" to "ic_u8_006",
    "🖍" to "ic_u8_007",
    "🖍️" to "ic_u8_007",
    "🧵" to "ic_u8_008",
    "✂" to "ic_u8_009",
    "✂️" to "ic_u8_009",
    "⚽" to "ic_u8_010",
    "📓" to "ic_u8_011",
    "🍊" to "ic_u8_012",
    "🔻" to "ic_u8_013",
    "🧶" to "ic_u8_014",
    "🐌" to "ic_u8_015",
    "🪡" to "ic_u8_016",
    "🎏" to "ic_u8_017",
    "🌲" to "ic_u8_018",
    "🏷" to "ic_u8_019",
    "🏷️" to "ic_u8_019",
    "🌰" to "ic_u8_020",
    "🧅" to "ic_u8_021",
    "🪥" to "ic_u8_022",
    "🧤" to "ic_u8_023",
    "🍱" to "ic_u8_024",
    "🐛" to "ic_u8_025",
    "🪱" to "ic_u8_026",
    "📚" to "ic_u8_027",
    "🪑" to "ic_u8_028",
    "🖊" to "ic_u8_029",
    "🖊️" to "ic_u8_029",
    "🌼" to "ic_u8_030",
    "➰" to "ic_u8_031",
    "🙌" to "ic_u8_032",
    "🌬️" to "ic_u5_053",
    "🌬" to "ic_u5_053",
    "📷" to "ic_btn_photo",
    "★" to "ic_stat_star",
    "✓" to "ic_mark_correct",
    "✗" to "ic_mark_wrong",
    "✕" to "ic_mark_wrong",
    "🌌" to "ic_u7_001",
    "🪐" to "ic_u7_002",
    "🚀" to "ic_u7_003",
    "🛰" to "ic_u7_004",
    "🛰️" to "ic_u7_004",
    "☄️" to "ic_u7_005",
    "☄" to "ic_u7_005",
    "✨" to "ic_u7_006",
    "🌞" to "ic_u7_007",
    "🌕" to "ic_u7_008",
    "🌑" to "ic_u7_009",
    "🔴" to "ic_u7_010",
    "🟠" to "ic_u7_011",
    "🔵" to "ic_u7_012",
    "⚫" to "ic_u7_009",
    "🕳️" to "ic_u7_013",
    "🕳" to "ic_u7_013",
    "💥" to "ic_u7_014",
    "🏹" to "ic_u7_015",
    "🐴" to "ic_u7_016",
    "🦁" to "ic_u7_017",
    "🦀" to "ic_u7_018",
    "🦂" to "ic_u7_019",
    "🐏" to "ic_u7_020",
    "🐐" to "ic_u7_021",
    "🐂" to "ic_u7_022",
    "🐕" to "ic_u7_023",
    "🦢" to "ic_u7_024",
    "👑" to "ic_u7_025",
    "🧸" to "ic_u7_026",
    "🛞" to "ic_u7_027",
    "🌠" to "ic_u7_028",
    "🧩" to "ic_u7_029",
    "🌒" to "ic_u7_030",
    "🌘" to "ic_u7_030",
    "💦" to "ic_u7_032",
    "🥔" to "ic_u7_033",
    "💎" to "ic_u7_034",
    "💍" to "ic_u7_035",
    "👁️" to "ic_u7_036",
    "👁" to "ic_u7_036",
    "🎩" to "ic_u7_037",
    "🛩️" to "ic_u7_038",
    "🛩" to "ic_u7_038",
    "🚁" to "ic_u7_039",
    "🚙" to "ic_u7_040",
    "🧑" to "ic_u7_041",
    "🤖" to "ic_u7_042",
    "👣" to "ic_u7_043",
    "🌏" to "ic_u7_044",
    "🏛️" to "ic_u7_045",
    "🏛" to "ic_u7_045",
    "💔" to "ic_u7_046",
    "💪" to "ic_u7_047",
    "👬" to "ic_u7_048",
    "👩" to "ic_u7_049",
    "🌫️" to "ic_u7_050",
    "🌫" to "ic_u7_050",
    "🔷" to "ic_u7_051",
    "📄" to "ic_u6_001",
    "🧻" to "ic_u6_002",
    "🥤" to "ic_u6_003",
    "🧴" to "ic_u6_004",
    "⚖️" to "ic_u6_005",
    "⚖" to "ic_u6_005",
    "🪨" to "ic_u6_006",
    "⛰️" to "ic_u6_007",
    "⛰" to "ic_u6_007",
    "🏔️" to "ic_u6_007",
    "🏔" to "ic_u6_007",
    "📣" to "ic_u6_008",
    "🔩" to "ic_u6_009",
    "📦" to "ic_u6_010",
    "🥬" to "ic_u6_011",
    "🐚" to "ic_u6_012",
    "⚪" to "ic_u6_013",
    "🟤" to "ic_u6_014",
    "🪙" to "ic_u6_015",
    "🔧" to "ic_u6_016",
    "📌" to "ic_u6_017",
    "✏️" to "ic_u6_018",
    "✏" to "ic_u6_018",
    "🍾" to "ic_u6_019",
    "🥢" to "ic_u6_020",
    "🍃" to "ic_u6_021",
    "🏓" to "ic_u6_022",
    "🔮" to "ic_u6_023",
    "🧽" to "ic_u6_024",
    "📃" to "ic_u6_025",
    "🍂" to "ic_u6_026",
    "🍁" to "ic_u6_027",
    "📎" to "ic_u6_028",
    "🫙" to "ic_u6_029",
    "🥫" to "ic_u6_030",
    "🍽" to "ic_u6_031",
    "🍽️" to "ic_u6_031",
    "🧈" to "ic_u6_032",
    "🌊" to "ic_u6_033",
    "🎸" to "ic_u6_034",
    "🪀" to "ic_u6_035",
    "🚗" to "ic_u6_036",
    "🛷" to "ic_u6_037",
    "🫘" to "ic_u6_038",
    "🛢️" to "ic_u6_039",
    "🛢" to "ic_u6_039",
    "🫗" to "ic_u6_040",
    "🫁" to "ic_u6_041",
    "🔗" to "ic_u6_042",
    "⛓️" to "ic_u6_042",
    "⛓" to "ic_u6_042",
    "👕" to "ic_u6_043",
    "🌤" to "ic_u6_044",
    "🌤️" to "ic_u6_044",
    "🏗️" to "ic_u6_045",
    "🏗" to "ic_u6_045",
    "🛏️" to "ic_u6_046",
    "🛏" to "ic_u6_046",
    "🏜️" to "ic_u6_047",
    "🏜" to "ic_u6_047",
    "🚫" to "ic_u6_048",
    "🏁" to "ic_u6_049",
    "👆" to "ic_u6_050",
    "⚗️" to "ic_u6_051",
    "⚗" to "ic_u6_051",
    "🙂" to "ic_u6_052",
    "🏃" to "ic_u6_053",
    "😌" to "ic_u6_054",
    "🌶" to "ic_u6_055",
    "🌶️" to "ic_u6_055",
    "🌃" to "ic_u6_056",
    "🌅" to "ic_u6_057",
    "🐾" to "ic_u6_058",
    "🧣" to "ic_u6_061",
    "☕" to "ic_u6_062",
    "🪟" to "ic_u6_063",
    "🛍️" to "ic_u6_064",
    "🛍" to "ic_u6_064",
    "🔎" to "ic_u5_072",
    "🍬" to "ic_u5_013", "🧂" to "ic_u5_014", "🫒" to "ic_u5_015", "🧃" to "ic_u5_024", "🏖️" to "ic_u5_017", "🏖" to "ic_u5_017",
    "🌾" to "ic_u5_018", "🍚" to "ic_u5_019", "🪵" to "ic_u5_020", "🍶" to "ic_u5_021", "🍋" to "ic_u5_022", "🧼" to "ic_u5_023",
    "🫧" to "ic_u5_027", "🥚" to "ic_u5_028", "🍞" to "ic_u5_029", "🧊" to "ic_u5_030", "☁️" to "ic_u5_031", "☁" to "ic_u5_031",
    "🔥" to "ic_u5_032", "🥄" to "ic_u5_033", "🌿" to "ic_u5_037", "❄️" to "ic_u5_038", "❄" to "ic_u5_038", "🌡️" to "ic_u5_040",
    "🌡" to "ic_u5_040", "🌀" to "ic_u5_041", "🔊" to "ic_u5_043", "🫖" to "ic_u5_045", "🔋" to "ic_u5_081", "💨" to "ic_u5_053",
    "🎵" to "ic_u5_055", "⚡" to "ic_u5_056", "💉" to "ic_u5_058", "🎈" to "ic_u5_059", "♨️" to "ic_u5_060", "♨" to "ic_u5_060",
    "🌈" to "ic_u5_063", "🦗" to "ic_u5_065", "🐸" to "ic_u5_066", "🐍" to "ic_u5_067", "🦅" to "ic_u5_068", "🪞" to "ic_u5_069",
    "🧲" to "ic_u5_070", "🧭" to "ic_u5_071", "🔺" to "ic_u5_062", "🧱" to "ic_u5_074", "🌋" to "ic_u5_079", "🌍" to "ic_u5_080",
    "🕯️" to "ic_u5_082", "🕯" to "ic_u5_082", "💧" to "ic_u5_084", "🔬" to "ic_u5_086", "🧪" to "ic_u5_087", "🔦" to "ic_u5_088",
    "🏀" to "ic_u5_089", "⬇️" to "ic_u5_090", "⬇" to "ic_u5_090", "🌱" to "ic_u5_092", "🥁" to "ic_u5_093", "🔔" to "ic_u5_094",
    "🦋" to "ic_u5_098", "🌸" to "ic_u5_099", "🐟" to "ic_u5_097", "🌧️" to "ic_u5_100", "🌧" to "ic_u5_100", "⭐" to "ic_u5_106",
    "🎁" to "ic_u5_107", "🔑" to "ic_u5_108", "🔌" to "ic_u5_010", "❔" to "ic_u5_009", "❓" to "ic_u5_009", "➡️" to "ic_u5_011",
    "➡" to "ic_u5_011", "✋" to "ic_u5_012", "❤️" to "ic_u5_001", "❤" to "ic_u5_001", "✔️" to "ic_u5_002", "✅" to "ic_u5_002",
    "🎉" to "ic_u5_005", "🔭" to "ic_u5_006", "🧰" to "ic_u5_008", "🍎" to "ic_u5_057", "👏" to "ic_u5_051", "🧲" to "ic_u5_070",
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
    text0: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    style: TextStyle = LocalTextStyle.current,
) {
    val text = L.t(text0)
    val context = LocalContext.current
    val space = text.indexOf(' ')
    val head = if (space > 0) text.substring(0, space) else text
    val chipColor = EMOJI_CHIP[head]
    if (chipColor != null) {
        val chipRest = if (space > 0) text.substring(space + 1).trimStart() else ""
        val chipSize = (if (fontSize == TextUnit.Unspecified) (if (style.fontSize == TextUnit.Unspecified) 16.sp else style.fontSize) else fontSize).value.dp * 1.1f
        Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(chipSize).clip(RoundedCornerShape(chipSize * 0.28f)).background(chipColor))
            if (chipRest.isNotEmpty()) {
                Spacer(Modifier.width(4.dp))
                Text(chipRest, color = color, fontSize = fontSize, fontWeight = fontWeight, style = style)
            }
        }
        return
    }
    val resName = if (head.startsWith("res:")) head.removePrefix("res:") else (CLAY_EMOJI[head.replace("\uFE0F", "")] ?: EMOJI_ICON[head])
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
