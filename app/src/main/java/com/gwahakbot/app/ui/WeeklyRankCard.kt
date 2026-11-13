package com.gwahakbot.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import com.gwahakbot.app.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.data.RankResult

// 지도 위쪽의 '이번 주 탐험대' 카드. 가상 친구와의 순위를 보여 준다(친구는 앱이 만든 마스코트 친구).
// 0점이면 등수를 숨기고 격려 문구만 보여 준다. 누르면 전체 순서가 펼쳐진다.
class RankView(
    val labelRes: Int = com.gwahakbot.app.R.string.weekly_expedition_label,
    val disclaimerRes: Int = com.gwahakbot.app.R.string.weekly_expedition_disclaimer,
    val zeroMessageRes: Int = com.gwahakbot.app.R.string.weekly_expedition_zero,
    val result: RankResult,
    /** 가상 친구 key → 이름표(앞말 + 마스코트 이름). */
    val names: Map<String, String>
)

@Composable
fun WeeklyRankCard(rank: RankView, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    val result = rank.result
    val place = result.place
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .clickable(enabled = place != null) { open = !open }
            .padding(14.dp)
    ) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            IconChip(com.gwahakbot.app.R.drawable.ic_icon_trophy, 28.dp)
            androidx.compose.foundation.layout.Spacer(Modifier.padding(start = 8.dp))
            Text(androidx.compose.ui.res.stringResource(rank.labelRes), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        if (place == null) {
            Text(androidx.compose.ui.res.stringResource(rank.zeroMessageRes), style = MaterialTheme.typography.bodyLarge)
        } else {
            Text(
                "${result.rows.size}명 중 ${place}번째",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            val gap = result.gapToAbove ?: 0
            Text(
                if (place == 1) "지금 1등이에요!" else "바로 위 친구까지 쿠키 ${gap}개",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        if (open && place != null) {
            Spacer(Modifier.height(8.dp))
            result.rows.forEachIndexed { index, row ->
                val me = !row.virtual
                val meColor = if (me) MaterialTheme.colorScheme.onPrimary else androidx.compose.ui.graphics.Color.Unspecified
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .then(if (me) Modifier.clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primary).padding(horizontal = 10.dp, vertical = 6.dp) else Modifier.padding(horizontal = 10.dp)),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${index + 1}. " + if (me) "나 ★" else rank.names[row.key].orEmpty(),
                        style = if (me) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                        fontWeight = if (me) FontWeight.ExtraBold else FontWeight.Normal,
                        color = meColor,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "쿠키 ${row.score}개",
                        style = if (me) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                        fontWeight = if (me) FontWeight.ExtraBold else FontWeight.Normal,
                        color = meColor
                    )
                }
            }
        }
        if (rank.disclaimerRes != 0) {
            Spacer(Modifier.height(6.dp))
            Text(androidx.compose.ui.res.stringResource(rank.disclaimerRes), style = MaterialTheme.typography.bodySmall)
        }
    }
}
