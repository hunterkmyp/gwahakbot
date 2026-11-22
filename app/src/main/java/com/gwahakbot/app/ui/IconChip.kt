package com.gwahakbot.app.ui

import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxSize

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// 아이콘을 연한 둥근 칸 위에 올려 보여 준다.
// 아이콘의 어두운 테두리가 다크 모드의 어두운 배경에서도 묻히지 않도록 항상 밝은 칸을 깐다.
@Composable
fun IconChip(@DrawableRes res: Int, size: Dp = 56.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size / 3.5f))
            .background(Color(0xFFFFF4E6)),
        contentAlignment = Alignment.Center
    ) {
        Image(painter = painterResource(res), contentDescription = null, modifier = Modifier.size(size * 0.82f))
    }
}

// 쿠키·공부한 날·하트 같은 숫자를 이모지 대신 그림 아이콘 + 굵은 숫자로 보여 주는 알약 모양 칩.
@Composable
fun StatPill(@DrawableRes icon: Int, value: String, modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
            .border(1.dp, androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50))
            .padding(start = 6.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(22.dp))
        androidx.compose.foundation.layout.Spacer(Modifier.width(4.dp))
        com.gwahakbot.app.ui.Text(
            value,
            style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
    }
}

// 공부한 날(불꽃)과 쿠키를 나란히. 여러 화면 머리줄에서 같이 쓴다.
@Composable
fun StatRow(studyDays: Int, cookies: Int, modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        StatPill(com.gwahakbot.app.R.drawable.ic_stat_streak, androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.stat_days_format, studyDays))
        androidx.compose.foundation.layout.Spacer(Modifier.width(6.dp))
        StatPill(com.gwahakbot.app.R.drawable.ic_stat_cookie, "$cookies")
    }
}

// 목록 한 줄(상점·방 꾸미기 공용): 왼쪽 그림, 가운데 이름과 작은 설명, 오른쪽 쿠키 가격 또는 체크.
// 가진/사용 중이면 초록 테두리, 지금 못 사는 한정품(warn)은 빨간 테두리.
@Composable
fun ChoiceCard(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    price: Int? = null,
    checked: Boolean = false,
    warn: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val cs = androidx.compose.material3.MaterialTheme.colorScheme
    val line = when {
        checked -> androidx.compose.ui.graphics.Color(0xFF3FA877)
        warn -> cs.error
        else -> cs.outlineVariant
    }
    androidx.compose.material3.Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = cs.surface,
        border = androidx.compose.foundation.BorderStroke(if (checked || warn) 2.dp else 1.dp, line)
    ) {
        androidx.compose.foundation.layout.Row(
            Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leading != null) {
                leading()
                androidx.compose.foundation.layout.Spacer(Modifier.width(12.dp))
            }
            androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                com.gwahakbot.app.ui.Text(
                    title,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = if (warn) cs.error else cs.onSurface
                )
                if (subtitle != null) {
                    com.gwahakbot.app.ui.Text(
                        subtitle,
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        color = if (warn) cs.error else cs.onSurfaceVariant
                    )
                }
            }
            if (checked) {
                Image(painterResource(com.gwahakbot.app.R.drawable.ic_mark_correct), L.t("가짐"), Modifier.size(28.dp))
            } else if (price != null) {
                StatPill(com.gwahakbot.app.R.drawable.ic_stat_cookie, "$price")
            }
        }
    }
}

// 글 속에 [cookie] 같은 표시를 쓰면 그 자리에 그림 아이콘이 들어간다. 이모지 대신 쓴다.
private val ICON_TOKENS: Map<String, Int> = mapOf(
    "cookie" to com.gwahakbot.app.R.drawable.ic_stat_cookie,
    "heart" to com.gwahakbot.app.R.drawable.ic_stat_heart,
    "star" to com.gwahakbot.app.R.drawable.ic_stat_star,
    "ok" to com.gwahakbot.app.R.drawable.ic_mark_correct,
    "no" to com.gwahakbot.app.R.drawable.ic_mark_wrong,
    "report" to com.gwahakbot.app.R.drawable.ic_ui_report,
    "warn" to com.gwahakbot.app.R.drawable.ic_ui_warning,
    "paw" to com.gwahakbot.app.R.drawable.ic_ui_paw,
    "today" to com.gwahakbot.app.R.drawable.ic_ui_today,
    "prep" to com.gwahakbot.app.R.drawable.ic_ui_prep,
    "chat" to com.gwahakbot.app.R.drawable.ic_ui_chat,
    "exp" to com.gwahakbot.app.R.drawable.ic_btn_experiment,
    "photo" to com.gwahakbot.app.R.drawable.ic_btn_photo,
    "replay" to com.gwahakbot.app.R.drawable.ic_icon_replay,
    "space" to com.gwahakbot.app.R.drawable.ic_subject_space
)

private val ICON_TOKEN_REGEX = Regex("\\[(" + ICON_TOKENS.keys.joinToString("|") + ")]")

@Composable
fun IconText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: androidx.compose.ui.text.font.FontWeight? = null,
    style: androidx.compose.ui.text.TextStyle = androidx.compose.material3.LocalTextStyle.current,
    maxLines: Int = Int.MAX_VALUE,
    textAlign: androidx.compose.ui.text.style.TextAlign? = null
) {
    @Suppress("NAME_SHADOWING")
    val text = L.t(text) // 번역 모드에서는 글자를 먼저 번역한다([cookie] 같은 그림 표시는 그대로 남는다).
    val base = if (fontSize != TextUnit.Unspecified) fontSize else if (style.fontSize != TextUnit.Unspecified) style.fontSize else 16.sp
    val box = base * 1.3f
    val used = LinkedHashMap<String, Int>()
    val clayUsed = HashMap<String, Int>()
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val annotated = buildAnnotatedString {
        var last = 0
        for (m in ICON_TOKEN_REGEX.findAll(text)) {
            appendClay(text.substring(last, m.range.first), ctx, clayUsed)
            val key = m.groupValues[1]
            used[key] = ICON_TOKENS.getValue(key)
            appendInlineContent(key, " ")
            last = m.range.last + 1
        }
        appendClay(text.substring(last), ctx, clayUsed)
    }
    val inline = used.mapValues { (_, res) ->
        InlineTextContent(Placeholder(box, box, PlaceholderVerticalAlign.TextCenter)) {
            Image(painterResource(res), null, Modifier.fillMaxSize())
        }
    } + clayInline(clayUsed, box)
    com.gwahakbot.app.ui.Text(
        annotated,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        style = style,
        maxLines = maxLines,
        textAlign = textAlign,
        inlineContent = inline
    )
}
