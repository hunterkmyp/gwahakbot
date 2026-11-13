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
import com.gwahakbot.app.ui.Text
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.R
import com.gwahakbot.app.data.GradeInfo
import com.gwahakbot.app.SoundManager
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
    currentLanguage: String = "system",
    onChangeLanguage: (String) -> Unit = {},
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
        Text(stringResource(R.string.profile_tab_title), style = MaterialTheme.typography.headlineSmall)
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
            TextButton(onClick = { nameDialog = true }) { Text(stringResource(R.string.profile_change_name)) }
            Spacer(Modifier.height(6.dp))
            StatRow(studyDays, cookies)
        }

        Spacer(Modifier.height(20.dp))
        SectionTitle(stringResource(R.string.profile_attendance))
        val today = remember { LocalDate.now() }
        var month by remember { mutableStateOf(YearMonth.from(today)) }
        AttendanceCalendar(stamps = stamps, today = today, month = month, onMonthChange = { month = it })
        Spacer(Modifier.height(12.dp))
        SectionTitle(stringResource(R.string.profile_study_settings))
        OutlinedButton(onClick = { gradeDialog = true }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.profile_change_grade, currentName))
        }

        Spacer(Modifier.height(20.dp))
        SectionTitle(stringResource(R.string.profile_sound_title))
        var sfxOn by remember { mutableStateOf(SoundManager.sfxOn) }
        var bgmOn by remember { mutableStateOf(SoundManager.bgmOn) }
        var bgmVolume by remember { mutableStateOf(SoundManager.volume) }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.profile_sfx), modifier = Modifier.weight(1f))
            Switch(checked = sfxOn, onCheckedChange = {
                sfxOn = it
                SoundManager.sfxOn = it
            })
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.profile_bgm_label), modifier = Modifier.weight(1f))
            Switch(checked = bgmOn, onCheckedChange = {
                bgmOn = it
                SoundManager.bgmOn = it
            })
        }
        Spacer(Modifier.height(4.dp))
        Text(stringResource(R.string.profile_bgm_volume), style = MaterialTheme.typography.bodyMedium)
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
        SectionTitle(stringResource(R.string.profile_language_settings))
        Text(
            stringResource(R.string.profile_language_desc),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        var langExpanded by remember { mutableStateOf(false) }
        val langNames = mapOf(
            "system" to stringResource(R.string.profile_lang_system),
            "ko" to "한국어",
            "en" to "English",
            "ja" to "日本語",
            "es" to "Español",
            "fr" to "Français",
            "de" to "Deutsch",
            "zh" to "中文",
            "vi" to "Tiếng Việt",
            "hi" to "हिन्दी"
        )
        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { langExpanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(langNames[currentLanguage] ?: stringResource(R.string.profile_lang_system))
            }
            androidx.compose.material3.DropdownMenu(
                expanded = langExpanded,
                onDismissRequest = { langExpanded = false },
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                langNames.forEach { (code, name) ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(name) },
                        onClick = {
                            langExpanded = false
                            if (code != currentLanguage) onChangeLanguage(code)
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionTitle(stringResource(R.string.profile_data_transfer))
        Text(
            stringResource(R.string.profile_data_transfer_desc),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = onExport, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.profile_export_data)) }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onImport, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.profile_import_data)) }

        Spacer(Modifier.height(20.dp))
        SectionTitle(stringResource(R.string.profile_report))
        Text(
            stringResource(R.string.profile_report_desc),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onExportReports, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.profile_export_reports)) }

        if (message != null) {
            Spacer(Modifier.height(16.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))
        SectionTitle(stringResource(R.string.profile_info))
        var photoCredits by remember { mutableStateOf(false) }
        OutlinedButton(onClick = { photoCredits = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.profile_photo_attribution)) }
        if (photoCredits) PhotoAttributionDialog { photoCredits = false }
        Spacer(Modifier.height(24.dp))
        Text(stringResource(R.string.profile_app_version, "0.1.0"), style = MaterialTheme.typography.bodySmall)
    }

    if (gradeDialog) {
        AlertDialog(
            onDismissRequest = { gradeDialog = false },
            title = { Text(stringResource(R.string.profile_grade_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    grades.forEach { g ->
                        OutlinedButton(
                            onClick = {
                                gradeDialog = false
                                if (g.code != currentCode) pendingGrade = g
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (g.code == currentCode) stringResource(R.string.profile_grade_now, g.name) else g.name) }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { gradeDialog = false }) { Text(stringResource(R.string.profile_cancel)) } }
        )
    }
    pendingGrade?.let { g ->
        AlertDialog(
            onDismissRequest = { pendingGrade = null },
            title = { Text(stringResource(R.string.profile_grade_confirm_title, g.name)) },
            text = {
                Text(
                    stringResource(R.string.profile_grade_confirm_desc)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingGrade = null
                    onChangeGrade(g.code)
                }) { Text(stringResource(R.string.profile_change)) }
            },
            dismissButton = { TextButton(onClick = { pendingGrade = null }) { Text(stringResource(R.string.profile_cancel)) } }
        )
    }
    if (nameDialog) {
        var text by remember { mutableStateOf(nickname) }
        val ideas = if (java.util.Locale.getDefault().language == "en") {
            listOf("Curious Explorer", "Experiment King", "Science Dr.", "Shooting Star", "Lightning Researcher", "Little Scientist")
        } else {
            listOf("호기심 탐험가", "실험왕", "과학 박사", "별똥별", "번개 연구원", "꼬마 과학자")
        }
        AlertDialog(
            onDismissRequest = { nameDialog = false },
            title = { Text(stringResource(R.string.profile_name_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { if (it.length <= 12) text = it },
                        singleLine = true,
                        label = { Text(stringResource(R.string.profile_name_dialog_label)) }
                    )
                    Text(stringResource(R.string.profile_name_dialog_ideas), style = MaterialTheme.typography.bodySmall)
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
                }) { Text(stringResource(R.string.profile_save)) }
            },
            dismissButton = { TextButton(onClick = { nameDialog = false }) { Text(stringResource(R.string.profile_cancel)) } }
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
