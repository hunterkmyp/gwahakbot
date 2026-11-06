package com.gwahakbot.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.data.ReviewResult

// 복습 화면 두 개: 앱을 열면 먼저 나오는 안내(시작 / 쉬어 가기), 복습을 마친 뒤의 결과.
private val dark = Color(0xFF202020)

@Composable
private fun SpeechBubble(line: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(line, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
    }
}

@Composable
fun ReviewIntroScreen(
    mascotId: String,
    mascotName: String,
    line: String?,
    count: Int,
    onStart: () -> Unit,
    onSkip: () -> Unit
) {
    // 뒤로 가기는 '쉬어 가기'와 같다(벌칙 없음).
    BackHandler(onBack = onSkip)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconChip(com.gwahakbot.app.R.drawable.ic_icon_replay, 72.dp)
        Spacer(Modifier.height(8.dp))
        Text("복습 시간!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text("전에 헷갈렸던 문제 ${count}개를 다시 만나요", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(20.dp))
        MascotAvatar(mascotId = mascotId, nameKo = mascotName, size = 120.dp, expression = "default")
        Spacer(Modifier.height(8.dp))
        Text(mascotName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        if (line != null) {
            Spacer(Modifier.height(6.dp))
            SpeechBubble(line)
        }
        Spacer(Modifier.height(28.dp))
        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF2FBF71), contentColor = Color.White)
        ) { Text("복습 시작", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onSkip, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) { Text("쉬어 가기") }
        Spacer(Modifier.height(6.dp))
        Text(
            "쉬어도 괜찮아요. 오늘은 다시 묻지 않을게요.",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ReviewDoneScreen(
    mascotId: String,
    mascotName: String,
    line: String?,
    result: ReviewResult,
    onDone: () -> Unit
) {
    BackHandler(onBack = onDone)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconChip(com.gwahakbot.app.R.drawable.ic_icon_trophy, 72.dp)
        Spacer(Modifier.height(8.dp))
        Text("복습 끝!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        MascotAvatar(mascotId = mascotId, nameKo = mascotName, size = 120.dp, expression = "happy")
        Spacer(Modifier.height(8.dp))
        Text(mascotName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        if (line != null) {
            Spacer(Modifier.height(6.dp))
            SpeechBubble(line)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "처음 푼 결과: ${result.firstTryCorrect}/${result.total} 맞혔어요",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFFFF1CC))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconChip(com.gwahakbot.app.R.drawable.ic_stat_cookie, 36.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    "쿠키 +${result.cookies}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = dark
                )
            }
            result.extra.forEach { item ->
                val label = when (item.reason) {
                    "attendance" -> "오늘 출석"
                    "study_days_7" -> "공부한 날 7일째 보너스"
                    "study_days_30" -> "공부한 날 30일째 보너스"
                    else -> item.reason
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, style = MaterialTheme.typography.bodyLarge, color = dark)
                    Text("+${item.amount}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = dark)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                if (result.firstTryCorrect < result.total) {
                    "틀린 문제는 내일 다시 만나요. 괜찮아요, 반복하면 기억나요!"
                } else {
                    "모두 기억하고 있었네요!"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = dark
            )
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF2FBF71), contentColor = Color.White)
        ) { Text("지도로 가기", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold) }
    }
}
