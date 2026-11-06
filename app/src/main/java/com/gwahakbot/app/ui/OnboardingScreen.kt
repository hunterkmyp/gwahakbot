package com.gwahakbot.app.ui

import androidx.compose.runtime.DisposableEffect

import com.gwahakbot.app.SoundManager

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.data.GradeInfo

// 첫 실행 화면: 학년 고르기, 이름(선택), 알림 시간.
// 알림은 밤 21:00~08:00에는 보내지 않으므로, 고를 수 있는 시간은 16:00~20:00로 제한한다.
private val reminderChoices = listOf("16:00", "17:00", "18:00", "19:00", "20:00")

@Composable
fun OnboardingScreen(
    grades: List<GradeInfo>,
    onFinished: (gradeCode: String, nickname: String, reminderTime: String) -> Unit
) {
    DisposableEffect(Unit) {
        SoundManager.playBgm(SoundManager.Bgm.ONBOARDING)
        onDispose { SoundManager.playBgm(SoundManager.Bgm.MAIN) }
    }

    var selectedGrade by remember { mutableStateOf<String?>(null) }
    var nickname by remember { mutableStateOf("") }
    var reminder by remember { mutableStateOf("19:00") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        IconChip(com.gwahakbot.app.R.drawable.ic_icon_idea, 72.dp)
        Spacer(Modifier.height(12.dp))
        Text("실험콩에 오신 걸 환영해요", style = MaterialTheme.typography.headlineSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Spacer(Modifier.height(24.dp))

        Text("공부할 학년을 골라 주세요", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        grades.forEach { grade ->
            ChoiceCard(
                title = grade.name,
                subtitle = grade.ages.ifEmpty { null },
                checked = selectedGrade == grade.code,
                modifier = Modifier.padding(vertical = 4.dp),
                onClick = { selectedGrade = grade.code }
            )
        }

        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = nickname,
            onValueChange = { if (it.length <= 8) nickname = it },
            label = { Text("이름 (선택, 8글자까지)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))
        Text("알림 시간 (복습할 것이 있을 때만 알려 줘요)", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            reminderChoices.forEach { time ->
                FilterChip(
                    selected = reminder == time,
                    onClick = { reminder = time },
                    label = { Text(time) }
                )
            }
        }

        Spacer(Modifier.height(32.dp))
        Button(
            onClick = { selectedGrade?.let { onFinished(it, nickname.trim(), reminder) } },
            enabled = selectedGrade != null,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF2FBF71), contentColor = androidx.compose.ui.graphics.Color.White)
        ) {
            Text("시작하기", style = MaterialTheme.typography.labelLarge)
        }
    }
}
