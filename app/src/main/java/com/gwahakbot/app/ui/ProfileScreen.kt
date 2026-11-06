package com.gwahakbot.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.SoundManager
import com.gwahakbot.app.data.GradeInfo
import java.time.LocalDate
import java.time.YearMonth

// 프로필 탭: 내 정보, 학년 바꾸기, 알림 시간, 기록 내보내기/불러오기, 문제 신고 내보내기.
@Composable
fun ProfileScreen(
    nickname: String,
    grades: List<GradeInfo>,
    currentCode: String?,
    studyDays: Int,
    stamps: Set<String> = emptySet(),
    cookies: Int,
    message: String?,
    pendingImportSummary: String?,
    onChangeGrade: (String) -> Unit,
    onNicknameChange: (String) -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onImportConfirm: () -> Unit,
    onImportCancel: () -> Unit,
    onExportReports: () -> Unit
) {
    var gradeDialog by remember { mutableStateOf(false) }
    var pendingGrade by remember { mutableStateOf<GradeInfo?>(null) }
    var nameDialog by remember { mutableStateOf(false) }
    val currentName = grades.firstOrNull { it.code == currentCode }?.name ?: ""

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("프로필", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(16.dp)
        ) {
            Text(
                nickname.ifBlank { "이름 없는 탐험가" },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(currentName, style = MaterialTheme.typography.bodyLarge)
            TextButton(onClick = { nameDialog = true }) { Text("이름 바꾸기") }
            Spacer(Modifier.height(6.dp))
            StatRow(studyDays, cookies)
        }

        Spacer(Modifier.height(20.dp))
        SectionTitle("출석")
        val today = remember { LocalDate.now() }
        var month by remember { mutableStateOf(YearMonth.from(today)) }
        AttendanceCalendar(stamps = stamps, today = today, month = month, onMonthChange = { month = it })
        Spacer(Modifier.height(12.dp))
        SectionTitle("공부 설정")
        OutlinedButton(onClick = { gradeDialog = true }, modifier = Modifier.fillMaxWidth()) {
            Text("학년 바꾸기 (지금: $currentName)")
        }

        Spacer(Modifier.height(20.dp))
        SectionTitle("소리 설정")
        var sfxOn by remember { mutableStateOf(SoundManager.sfxOn) }
        var bgmOn by remember { mutableStateOf(SoundManager.bgmOn) }
        var bgmVolume by remember { mutableStateOf(SoundManager.volume) }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("효과음", modifier = Modifier.weight(1f))
            Switch(checked = sfxOn, onCheckedChange = {
                sfxOn = it
                SoundManager.sfxOn = it
            })
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("배경음", modifier = Modifier.weight(1f))
            Switch(checked = bgmOn, onCheckedChange = {
                bgmOn = it
                SoundManager.bgmOn = it
            })
        }
        Spacer(Modifier.height(4.dp))
        Text("배경음 크기", style = MaterialTheme.typography.bodyMedium)
        Slider(
            value = bgmVolume,
            onValueChange = {
                bgmVolume = it
                SoundManager.volume = it
            },
            valueRange = 0f..1f,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))
        SectionTitle("기록 옮기기")
        Text(
            "이 앱은 인터넷에 기록을 보내지 않아요. 기록은 이 휴대폰 안에만 있어요. " +
                "휴대폰을 바꿀 때는 파일로 내보내서 새 휴대폰에서 불러오세요.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = onExport, modifier = Modifier.fillMaxWidth()) { Text("기록 내보내기") }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onImport, modifier = Modifier.fillMaxWidth()) { Text("기록 불러오기") }

        Spacer(Modifier.height(20.dp))
        SectionTitle("문제 신고")
        Text(
            "문제나 정답이 이상하면 문제 화면의 '문제 신고'를 눌러 알려 주세요. 모은 신고는 파일로 내보낼 수 있어요.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onExportReports, modifier = Modifier.fillMaxWidth()) { Text("신고 목록 내보내기") }

        if (message != null) {
            Spacer(Modifier.height(16.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))
        SectionTitle("정보")
        var photoCredits by remember { mutableStateOf(false) }
        OutlinedButton(onClick = { photoCredits = true }, modifier = Modifier.fillMaxWidth()) { Text("사진 출처") }
        if (photoCredits) PhotoAttributionDialog { photoCredits = false }
        Spacer(Modifier.height(24.dp))
        Text("실험콩 0.1.0", style = MaterialTheme.typography.bodySmall)
    }

    if (gradeDialog) {
        AlertDialog(
            onDismissRequest = { gradeDialog = false },
            title = { Text("어느 학년으로 바꿀까요?") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    grades.forEach { g ->
                        OutlinedButton(
                            onClick = {
                                gradeDialog = false
                                if (g.code != currentCode) pendingGrade = g
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (g.code == currentCode) "${g.name} (지금)" else g.name) }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { gradeDialog = false }) { Text("닫기") } }
        )
    }
    pendingGrade?.let { g ->
        AlertDialog(
            onDismissRequest = { pendingGrade = null },
            title = { Text("${g.name}(으)로 바꿀까요?") },
            text = {
                Text(
                    "푼 기록과 쿠키는 그대로 남아요. 학년마다 진도가 따로 저장돼서, 다시 돌아오면 이어서 할 수 있어요. " +
                        "이미 맞힌 문제와 같은 문제는 건너뛰어요."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingGrade = null
                    onChangeGrade(g.code)
                }) { Text("바꿀래요") }
            },
            dismissButton = { TextButton(onClick = { pendingGrade = null }) { Text("그만둘래요") } }
        )
    }
    if (nameDialog) {
        var text by remember { mutableStateOf(nickname) }
        val ideas = listOf("호기심 탐험가", "실험왕", "과학 박사", "별똥별", "번개 연구원", "꼬마 과학자")
        AlertDialog(
            onDismissRequest = { nameDialog = false },
            title = { Text("이름을 바꿔요") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { if (it.length <= 12) text = it },
                        singleLine = true,
                        label = { Text("이름 (12자까지)") }
                    )
                    Text("이런 이름은 어때요?", style = MaterialTheme.typography.bodySmall)
                    ideas.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { n ->
                                OutlinedButton(onClick = { text = n }, modifier = Modifier.weight(1f)) {
                                    Text(n, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    nameDialog = false
                    onNicknameChange(text.trim())
                }) { Text("저장") }
            },
            dismissButton = { TextButton(onClick = { nameDialog = false }) { Text("닫기") } }
        )
    }
    if (pendingImportSummary != null) {
        AlertDialog(
            onDismissRequest = onImportCancel,
            title = { Text("이 기록으로 바꿀까요?") },
            text = {
                Text(
                    "파일 안의 기록: $pendingImportSummary\n\n" +
                        "불러오면 지금 이 휴대폰의 기록이 모두 파일의 기록으로 바뀌어요."
                )
            },
            confirmButton = { TextButton(onClick = onImportConfirm) { Text("불러올래요") } },
            dismissButton = { TextButton(onClick = onImportCancel) { Text("그만둘래요") } }
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(6.dp))
}
