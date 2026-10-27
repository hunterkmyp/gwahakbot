package com.gwahakbot.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.data.Chapter
import com.gwahakbot.app.data.Character
import com.gwahakbot.app.data.StageStatus
import com.gwahakbot.app.data.stageKey

// 학습 탭의 단원 지도: 세로로 이어지는 길. 단원마다 마스코트 머리말, 그 아래 스테이지 동그라미가
// 지그재그로 이어진다. 잠김(회색)·열림(강조)·완료(체크).
private val zigzagOffsets = listOf(0.dp, 48.dp, 96.dp, 48.dp)

@Composable
fun StageMapScreen(
    gradeName: String,
    cookies: Int,
    studyDays: Int,
    rank: RankView?,
    chapters: List<Chapter>,
    characters: Map<String, Character>,
    statuses: Map<String, StageStatus>,
    onStageClick: (chapterId: String, stageIndex: Int) -> Unit,
    onPracticeClick: (chapterId: String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp)
    ) {
        item(key = "title") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    gradeName,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "📅 ${studyDays}일  🍪 $cookies",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(12.dp))
            if (rank != null) {
                WeeklyRankCard(rank)
                Spacer(Modifier.height(16.dp))
            }
        }
        chapters.forEach { chapter ->
            item(key = "${chapter.id}_header") {
                val done = chapter.stages.indices.count {
                    statuses[stageKey(chapter.id, it)] == StageStatus.DONE
                }
                ChapterHeader(
                    chapter = chapter,
                    mascot = characters[chapter.mascot],
                    doneCount = done
                )
                Spacer(Modifier.height(12.dp))
            }
            itemsIndexed(
                items = chapter.stages,
                key = { index, _ -> stageKey(chapter.id, index) }
            ) { index, _ ->
                val status = statuses[stageKey(chapter.id, index)] ?: StageStatus.LOCKED
                StageCircle(
                    number = index + 1,
                    status = status,
                    modifier = Modifier.padding(
                        start = zigzagOffsets[index % zigzagOffsets.size],
                        top = 6.dp,
                        bottom = 6.dp
                    ),
                    onClick = { onStageClick(chapter.id, index) }
                )
            }
            // 스테이지를 하나라도 끝낸 단원에는 '더 풀기'(연습 문제)가 열린다. 본 경로를 막지 않는다.
            val anyDone = chapter.stages.indices.any { statuses[stageKey(chapter.id, it)] == StageStatus.DONE }
            if (chapter.practice.isNotEmpty() && anyDone) {
                item(key = "${chapter.id}_practice") {
                    OutlinedButton(
                        onClick = { onPracticeClick(chapter.id) },
                        modifier = Modifier.padding(top = 8.dp)
                    ) { Text("🎯 더 풀기 (연습 문제 5개)") }
                }
            }
            item(key = "${chapter.id}_gap") { Spacer(Modifier.height(28.dp)) }
        }
    }
}

@Composable
private fun ChapterHeader(chapter: Chapter, mascot: Character?, doneCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MascotAvatar(
            mascotId = chapter.mascot,
            nameKo = mascot?.nameKo ?: chapter.mascot,
            size = 56.dp
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                chapter.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "${doneCount}/${chapter.stages.size} 스테이지 완료",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun StageCircle(
    number: Int,
    status: StageStatus,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val background = when (status) {
        StageStatus.DONE -> colors.primary
        StageStatus.OPEN -> colors.tertiary
        StageStatus.LOCKED -> colors.surfaceVariant
    }
    val textColor = when (status) {
        StageStatus.DONE -> colors.onPrimary
        StageStatus.OPEN -> colors.onTertiary
        StageStatus.LOCKED -> colors.onSurfaceVariant
    }
    val label = when (status) {
        StageStatus.DONE -> "완료"
        StageStatus.OPEN -> "열림"
        StageStatus.LOCKED -> "잠김"
    }
    Box(
        modifier = modifier
            .size(if (status == StageStatus.OPEN) 64.dp else 56.dp)
            .clip(CircleShape)
            .background(background)
            .clickable(enabled = status != StageStatus.LOCKED, onClick = onClick)
            .semantics { contentDescription = "스테이지 $number, $label" },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = when (status) {
                StageStatus.DONE -> "✓"
                StageStatus.OPEN -> number.toString()
                StageStatus.LOCKED -> "🔒"
            },
            color = textColor,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )
    }
}
