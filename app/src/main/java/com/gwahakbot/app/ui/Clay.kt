package com.gwahakbot.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 점토 디자인 규칙(2026-11-22): 마스코트 점토 그림과 어울리도록 따뜻한 크림 바탕 + 파스텔 + 말랑한 둥근 카드.
// 원색을 판 전체에 칠하지 않고, 색은 아이콘 타일·테두리·작은 띠에만 쓴다.
// 새 화면은 Color(0xFF…)를 직접 쓰지 말고 ClayColors와 아래 부품을 쓴다.

/** 파스텔 한 쌍: 연한 바탕(tile)과 진한 글씨·테두리(ink). */
data class Pastel(val tile: Color, val ink: Color)

object ClayPalette {
    val Peach = Pastel(Color(0xFFFFE0CC), Color(0xFFC2622D))
    val Mint = Pastel(Color(0xFFD5F2E4), Color(0xFF2E8B62))
    val Sky = Pastel(Color(0xFFDCEBFF), Color(0xFF2F6FC8))
    val Lavender = Pastel(Color(0xFFE9E1FB), Color(0xFF6B4FB8))
    val Butter = Pastel(Color(0xFFFFF0C2), Color(0xFFA87A00))
    val Coral = Pastel(Color(0xFFFFD9D6), Color(0xFFC8473F))
    val Sage = Pastel(Color(0xFFE2EED6), Color(0xFF5E7F35))
    val Clay = Pastel(Color(0xFFF1E1D3), Color(0xFF8A5A3C))
    val all = listOf(Peach, Mint, Sky, Lavender, Butter, Coral, Sage, Clay)

    // 쉬움·보통·어려움: 신호등처럼 강하지 않게
    val Easy = Mint
    val Normal = Sky
    val Hard = Coral
}

/** 밝은/어두운 모드별 기본 색. */
class ClayColors(
    val bg: Color, val card: Color, val cardBorder: Color, val ink: Color, val inkSoft: Color,
    val primary: Color, val primaryEdge: Color, val onPrimary: Color, val dark: Boolean,
) {
    /** 게임판: 따뜻한 모래색 판 + 크림 칸 + 테두리 */
    val board: Color get() = if (dark) Color(0xFF2B241F) else Color(0xFFF3E6D6)
    val boardCell: Color get() = if (dark) Color(0xFF3A312A) else Color(0xFFFFFDF8)
    val boardEdge: Color get() = if (dark) Color(0xFF4A3F36) else Color(0xFFE2CFBA)

    /** 어두운 모드에서는 파스텔 타일을 살짝 눌러 눈부시지 않게. */
    fun tile(p: Pastel): Color = if (dark) p.ink.copy(alpha = 0.28f) else p.tile
    fun accent(p: Pastel): Color = if (dark) p.tile else p.ink
}

@Composable
fun clayColors(): ClayColors = if (isSystemInDarkTheme()) ClayColors(
    bg = Color(0xFF1C1916), card = Color(0xFF27221E), cardBorder = Color(0xFF3A332D),
    ink = Color(0xFFF6EFE7), inkSoft = Color(0xFFBFB3A6),
    primary = Color(0xFFFF9F68), primaryEdge = Color(0xFFC9703F), onPrimary = Color(0xFF2A1A10), dark = true,
) else ClayColors(
    bg = Color(0xFFFFF8EE), card = Color.White, cardBorder = Color(0xFFF0E4D6),
    ink = Color(0xFF3B2F2A), inkSoft = Color(0xFF8A7B70),
    primary = Color(0xFFFF8A4C), primaryEdge = Color(0xFFD9652A), onPrimary = Color.White, dark = false,
)

/**
 * 아이콘 자리. 점토 아이콘 그림(res/drawable 의 이름)이 있으면 그림을, 아직 없으면 이모지를 보여 준다.
 * 서버컴 제미나이 점토 아이콘이 도착하면 그림 이름만 넣으면 화면 코드는 그대로 둔다.
 */
@Composable
fun ClayIcon(emoji: String, pastel: Pastel, size: Dp = 56.dp, drawableName: String? = null) {
    val c = clayColors()
    val context = LocalContext.current
    val res = remember(drawableName) {
        drawableName?.let { context.resources.getIdentifier(it, "drawable", context.packageName) } ?: 0
    }
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size * 0.3f)).background(c.tile(pastel)),
        contentAlignment = Alignment.Center,
    ) {
        if (res != 0) Image(painterResource(res), contentDescription = null, modifier = Modifier.fillMaxSize().padding(size * 0.08f))
        else Text(emoji, fontSize = (size.value * 0.5f).sp)
    }
}

/** 점토 아이콘 그림만(타일 없이). 그림이 없으면 이모지. */
@Composable
fun ClayGlyph(drawableName: String?, emoji: String, size: Dp) {
    val context = LocalContext.current
    val res = remember(drawableName) {
        drawableName?.let { context.resources.getIdentifier(it, "drawable", context.packageName) } ?: 0
    }
    if (res != 0) Image(painterResource(res), contentDescription = null, modifier = Modifier.size(size))
    else Text(emoji, fontSize = (size.value * 0.75f).sp)
}

/** 글자 속 이모지를 점토 아이콘 그림으로 바꿔 줄 표. */
val CLAY_INLINE = linkedMapOf(
    "❤️" to "clay_ui_heart", "❤" to "clay_ui_heart", "♥" to "clay_ui_heart",
    "⏱️" to "clay_ui_timer", "⏱" to "clay_ui_timer",
    "\uD83C\uDF6A" to "clay_menu_cookie", "✨" to "clay_ui_sparkle", "✅" to "clay_ui_check",
    "\uD83D\uDC3E" to "clay_ui_paw", "\uD83C\uDF89" to "clay_ui_party",
    "\uD83D\uDCC5" to "clay_ui_calendar", "\uD83D\uDCAC" to "clay_ui_speech",
    "\uD83D\uDD8C\uFE0F" to "clay_tool_brush", "\uD83D\uDD8C" to "clay_tool_brush",
    "⛏️" to "clay_tool_pick", "⛏" to "clay_tool_pick", "\uD83D\uDCA5" to "clay_tool_crack",
)

/** 글자 속 이모지(CLAY_INLINE)를 점토 그림으로 바꿔 그린다. 표에 없는 글자는 그대로. */
@Composable
fun ClayText(
    text: String, color: Color, fontSize: TextUnit, fontWeight: FontWeight? = null,
    modifier: Modifier = Modifier, textAlign: TextAlign? = null,
) {
    val context = LocalContext.current
    val used = mutableMapOf<String, Int>()
    val ann: AnnotatedString = buildAnnotatedString {
        var i = 0
        outer@ while (i < text.length) {
            for ((e, name) in CLAY_INLINE) {
                if (text.startsWith(e, i)) {
                    val res = context.resources.getIdentifier(name, "drawable", context.packageName)
                    if (res != 0) { used[name] = res; appendInlineContent(name, e); i += e.length; continue@outer }
                }
            }
            append(text[i]); i++
        }
    }
    val inline = used.mapValues { (_, res) ->
        InlineTextContent(Placeholder(fontSize * 1.3f, fontSize * 1.3f, PlaceholderVerticalAlign.TextCenter)) {
            Image(painterResource(res), contentDescription = null, modifier = Modifier.fillMaxSize())
        }
    }
    Text(ann, color = color, fontSize = fontSize, fontWeight = fontWeight, modifier = modifier, textAlign = textAlign, inlineContent = inline)
}

/** 말랑한 카드: 흰(어두우면 짙은) 바탕, 얇은 테두리, 낮은 그림자. 누르면 살짝 내려간다. */
@Composable
fun ClayCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val c = clayColors()
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Box(
        modifier
            .offset(y = if (pressed) 2.dp else 0.dp)
            .shadow(if (pressed) 1.dp else 4.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x33A0704A), spotColor = Color(0x33A0704A))
            .clip(RoundedCornerShape(24.dp))
            .background(c.card)
            .border(1.dp, c.cardBorder, RoundedCornerShape(24.dp))
            .then(if (onClick != null) Modifier.clickable(interactionSource = source, indication = null, onClick = onClick) else Modifier),
    ) { content() }
}

/** 목록 한 줄 카드: 왼쪽 점토 아이콘, 제목, 작은 설명, 오른쪽 작은 꼬리표. */
@Composable
fun ClayListCard(
    emoji: String, title: String, sub: String, pastel: Pastel,
    modifier: Modifier = Modifier, drawableName: String? = null, badge: String? = null, onClick: () -> Unit,
) {
    val c = clayColors()
    ClayCard(modifier.fillMaxWidth(), onClick = onClick) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            ClayIcon(emoji, pastel, 60.dp, drawableName)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = c.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(sub, color = c.inkSoft, fontSize = 14.sp, lineHeight = 19.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (badge != null) {
                Spacer(Modifier.width(8.dp))
                ClayChip(badge, pastel)
            }
        }
    }
}

/** 작은 꼬리표(난이도·쿠키 값 등). */
@Composable
fun ClayChip(text: String, pastel: Pastel) {
    val c = clayColors()
    ClayText(
        text, color = c.accent(pastel), fontSize = 13.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(c.tile(pastel)).padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

/** 큰 버튼: 장난감 블록처럼 아래 두께(진한 띠)가 있고, 누르면 쑥 들어간다. */
@Composable
fun ClayButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    pastel: Pastel? = null, height: Dp = 56.dp, enabled: Boolean = true,
    content: (@Composable RowScope.() -> Unit)? = null,
) {
    val c = clayColors()
    val face = when {
        !enabled -> c.cardBorder
        pastel == null -> c.primary
        else -> c.tile(pastel)
    }
    val edge = when {
        !enabled -> c.cardBorder
        pastel == null -> c.primaryEdge
        else -> c.accent(pastel).copy(alpha = 0.55f)
    }
    val textColor = if (pastel == null) c.onPrimary else c.accent(pastel)
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val depth = 5.dp
    Box(modifier.height(height + depth)) {
        // 아래 두께
        Box(Modifier.fillMaxWidth().height(height).offset(y = depth).clip(RoundedCornerShape(18.dp)).background(edge))
        // 윗면
        Row(
            Modifier.fillMaxWidth().height(height).offset(y = if (pressed) depth else 0.dp)
                .clip(RoundedCornerShape(18.dp)).background(face)
                .clickable(enabled = enabled, interactionSource = source, indication = null, onClick = onClick)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
        ) {
            if (content != null) content()
            else ClayText(text, color = textColor, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

/** 화면 위 제목줄: 둥근 ← 버튼 + 제목 + 오른쪽 정보. */
@Composable
fun ClayTopBar(title: String, back: String, onBack: () -> Unit, trailing: String? = null) {
    val c = clayColors()
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "← $back", color = c.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.clip(RoundedCornerShape(50)).background(c.card).border(1.dp, c.cardBorder, RoundedCornerShape(50))
                .clickable(onClick = onBack).padding(horizontal = 14.dp, vertical = 8.dp),
        )
        Spacer(Modifier.width(12.dp))
        Text(title, color = c.ink, fontSize = 17.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (trailing != null) ClayText(trailing, color = c.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}
