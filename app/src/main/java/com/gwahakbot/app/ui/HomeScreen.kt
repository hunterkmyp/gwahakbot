package com.gwahakbot.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.data.Chapter
import com.gwahakbot.app.data.Character
import com.gwahakbot.app.data.GradeInfo
import com.gwahakbot.app.data.StageStatus
import com.gwahakbot.app.data.stageKey

// 홈 화면(2단 구조): 위에 학년 탭, 아래에 마스코트 카드 10장(2열×5줄).
// 카드를 누르면 그 마스코트의 단원 길로 간다. 진행도는 학년마다 따로 센다.
@Composable
fun HomeScreen(
    grades: List<GradeInfo>,
    currentGrade: String,
    cookies: Int,
    studyDays: Int,
    rank: RankView?,
    chapters: List<Chapter>,
    characters: List<Character>,
    statuses: Map<String, StageStatus>,
    onGradeClick: (String) -> Unit,
    onMascotClick: (String) -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("과학 탐험", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            StatRow(studyDays, cookies)
        }
        Spacer(Modifier.height(12.dp))
        // 학년이 8개(유치~성인)라 한 줄에 다 못 들어간다. 옆으로 밀어서 고르게 한다.
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            grades.forEach { g ->
                val sel = g.code == currentGrade
                Surface(
                    modifier = Modifier.clickable { onGradeClick(g.code) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                ) {
                    Text(
                        g.name, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), maxLines = 1,
                        textAlign = TextAlign.Center, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (rank != null) {
            WeeklyRankCard(rank)
            Spacer(Modifier.height(12.dp))
        }
        characters.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { c ->
                    val mine = chapters.filter { it.mascot == c.id }
                    val total = mine.sumOf { it.stages.size }
                    val done = mine.sumOf { ch -> ch.stages.indices.count { statuses[stageKey(ch.id, it)] == StageStatus.DONE } }
                    MascotCard(c, total, done, Modifier.weight(1f)) { onMascotClick(c.id) }
                }
                if (pair.size == 1) Box(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MascotCard(c: Character, total: Int, done: Int, modifier: Modifier, onClick: () -> Unit) {
    val ready = total > 0
    Surface(
        modifier = modifier.clickable(enabled = ready, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            MascotAvatar(mascotId = c.id, nameKo = c.nameKo, size = 84.dp)
            Text(c.nameKo, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(
                c.field, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            if (ready) {
                LinearProgressIndicator(progress = { done / total.toFloat() }, modifier = Modifier.fillMaxWidth())
                Text("$done/$total", style = MaterialTheme.typography.labelSmall)
            } else {
                Text("준비 중", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
