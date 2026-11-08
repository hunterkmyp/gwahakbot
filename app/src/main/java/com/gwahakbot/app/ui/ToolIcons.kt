package com.gwahakbot.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.R

/** 실험 카드 준비물 이름 → 실험 도구 그림(ic_tool_NNN). 이름이 정확히 같을 때만 연결한다. */
private val TOOL_ICONS: Map<String, Int> = mapOf(
    "비커" to R.drawable.ic_tool_001,
    "삼각플라스크" to R.drawable.ic_tool_002,
    "시험관" to R.drawable.ic_tool_003,
    "시험관대" to R.drawable.ic_tool_004,
    "눈금실린더" to R.drawable.ic_tool_005,
    "실린더" to R.drawable.ic_tool_005,
    "스포이트" to R.drawable.ic_tool_006,
    "유리막대" to R.drawable.ic_tool_007,
    "온도계" to R.drawable.ic_tool_008,
    "저울" to R.drawable.ic_tool_009,
    "전자저울" to R.drawable.ic_tool_009,
    "주사기" to R.drawable.ic_tool_010,
    "돋보기" to R.drawable.ic_tool_011,
    "현미경" to R.drawable.ic_tool_012,
    "페트리 접시" to R.drawable.ic_tool_013,
    "페트리접시" to R.drawable.ic_tool_013,
    "깔때기" to R.drawable.ic_tool_014,
    "거름종이" to R.drawable.ic_tool_015,
    "핀셋" to R.drawable.ic_tool_016,
    "보안경" to R.drawable.ic_tool_017,
    "장갑" to R.drawable.ic_tool_018,
    "알코올램프" to R.drawable.ic_tool_019,
    "스탠드" to R.drawable.ic_tool_020,
    "건전지" to R.drawable.ic_tool_021,
    "전지" to R.drawable.ic_tool_021,
    "전구" to R.drawable.ic_tool_022,
    "전구 소켓" to R.drawable.ic_tool_023,
    "스위치" to R.drawable.ic_tool_024,
    "전선" to R.drawable.ic_tool_025,
    "집게 전선" to R.drawable.ic_tool_025,
    "막대자석" to R.drawable.ic_tool_026,
    "막대자석 2개" to R.drawable.ic_tool_026,
    "전등" to R.drawable.ic_tool_022,
    "자석" to R.drawable.ic_tool_027,
    "말굽자석" to R.drawable.ic_tool_027,
    "나침반" to R.drawable.ic_tool_028,
    "철가루" to R.drawable.ic_tool_029,
    "전자석" to R.drawable.ic_tool_030,
    "용수철" to R.drawable.ic_tool_031,
    "추" to R.drawable.ic_tool_032,
    "스톱워치" to R.drawable.ic_tool_033,
    "초시계" to R.drawable.ic_tool_033,
    "자" to R.drawable.ic_tool_034,
    "줄자" to R.drawable.ic_tool_035,
    "시소" to R.drawable.ic_tool_036,
    "손전등" to R.drawable.ic_tool_038,
    "거울" to R.drawable.ic_tool_039,
    "손거울" to R.drawable.ic_tool_039,
    "볼록렌즈" to R.drawable.ic_tool_040,
    "렌즈" to R.drawable.ic_tool_040,
    "프리즘" to R.drawable.ic_tool_041,
    "북" to R.drawable.ic_tool_042,
    "리트머스 종이" to R.drawable.ic_tool_046,
    "페놀프탈레인" to R.drawable.ic_tool_048,
    "화분" to R.drawable.ic_tool_049,
    "지구본" to R.drawable.ic_tool_050,
)

fun toolIconFor(name: String): Int? = TOOL_ICONS[name.trim()]

/** 실험 카드의 준비물: 도구 그림이 있는 것은 그림과 함께, 없는 것은 글자만 보여 준다. 줄이 차면 아래로 넘어간다. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MaterialChips(materials: List<String>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        materials.forEach { name ->
            val icon = toolIconFor(name)
            if (icon != null) {
                AssistChip(onClick = {}, label = { Text(name) }, leadingIcon = { IconChip(icon, 28.dp) })
            } else {
                AssistChip(onClick = {}, label = { Text(name) })
            }
        }
    }
}
