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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import com.gwahakbot.app.ui.Text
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
private val zigzagOffsets = listOf(0.dp, (-56).dp, 0.dp, 56.dp)   // 가운데 기준 좌우로 굽이치는 길

@Composable
fun StageMapScreen(
    gradeName: String,
    hearts: String = "",
    cookies: Int,
    studyDays: Int,
    rank: RankView?,
    chapters: List<Chapter>,
    characters: Map<String, Character>,
    statuses: Map<String, StageStatus>,
    onStageClick: (chapterId: String, stageIndex: Int) -> Unit,
    onPracticeClick: (chapterId: String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) androidx.activity.compose.BackHandler(onBack = onBack)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp)
    ) {
        item(key = "title") {
            if (onBack != null) {
                androidx.compose.material3.TextButton(onClick = onBack) { EmojiText(androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.stage_map_back)) }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    gradeName,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f)
                )
                StatRow(studyDays, cookies)
            }
            if (hearts.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                StatPill(com.gwahakbot.app.R.drawable.ic_stat_heart, hearts.dropWhile { !it.isLetterOrDigit() })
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
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    StageCircle(
                        number = index + 1,
                        status = status,
                        modifier = Modifier
                            .offset(x = zigzagOffsets[index % zigzagOffsets.size])
                            .padding(top = 6.dp, bottom = 6.dp),
                        onClick = { onStageClick(chapter.id, index) }
                    )
                }
            }
            // 스테이지를 하나라도 끝낸 단원에는 '더 풀기'(연습 문제)가 열린다. 본 경로를 막지 않는다.
            val anyDone = chapter.stages.indices.any { statuses[stageKey(chapter.id, it)] == StageStatus.DONE }
            if (chapter.practice.isNotEmpty() && anyDone) {
                item(key = "${chapter.id}_practice") {
                    OutlinedButton(
                        onClick = { onPracticeClick(chapter.id) },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) { Text(androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.stage_map_more_practice), fontWeight = FontWeight.Bold) }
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
            .padding(14.dp),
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
                androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.stage_map_stages_completed, doneCount, chapter.stages.size),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// 스테이지 버튼: 아래에 진한 그림자 띠를 깐 '눌리는 버튼' 모양(듀오링고식 입체감).
// 완료=초록+체크, 열림=파랑+번호(조금 크게), 잠김=회색+자물쇠 그림.
@Composable
private fun StageCircle(
    number: Int,
    status: StageStatus,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val face = when (status) {
        StageStatus.DONE -> androidx.compose.ui.graphics.Color(0xFF2FBF71)
        StageStatus.OPEN -> colors.primary
        StageStatus.LOCKED -> colors.surfaceVariant
    }
    val rim = when (status) {
        StageStatus.DONE -> androidx.compose.ui.graphics.Color(0xFF1E8A50)
        StageStatus.OPEN -> androidx.compose.ui.graphics.Color(0xFF0A4FB3)
        StageStatus.LOCKED -> colors.outline
    }
    val label = when (status) {
        StageStatus.DONE -> androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.quiz_finish) // "완료" -> "Finish" / "Done"
        StageStatus.OPEN -> androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.stage_status_open)
        StageStatus.LOCKED -> androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.stage_status_locked)
    }
    val desc = androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.stage_status_desc, number, label)
    val d = if (status == StageStatus.OPEN) 70.dp else 60.dp
    Box(
        modifier = modifier
            .size(width = d, height = d + 6.dp)
            .clickable(enabled = status != StageStatus.LOCKED, onClick = onClick)
            .semantics { contentDescription = desc }
    ) {
        Box(Modifier.align(Alignment.BottomCenter).size(d).clip(CircleShape).background(rim))
        Box(
            Modifier.align(Alignment.TopCenter).size(d).clip(CircleShape).background(face),
            contentAlignment = Alignment.Center
        ) {
            when (status) {
                StageStatus.DONE -> Text(
                    "✓", color = androidx.compose.ui.graphics.Color.White,
                    fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall
                )
                StageStatus.OPEN -> Text(
                    number.toString(), color = androidx.compose.ui.graphics.Color.White,
                    fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall
                )
                StageStatus.LOCKED -> androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(com.gwahakbot.app.R.drawable.ic_icon_lock),
                    contentDescription = null,
                    modifier = Modifier.size(d * 0.5f)
                )
            }
        }
    }
}
