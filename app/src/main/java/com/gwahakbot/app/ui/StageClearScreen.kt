package com.gwahakbot.app.ui

import androidx.compose.runtime.LaunchedEffect

import com.gwahakbot.app.SoundManager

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.data.StageResult

// 스테이지 완료 화면: 기뻐하는 마스코트, 완료 대사, 처음 푼 결과, 받은 쿠키.
// 다시 푼 스테이지는 "다시 풀기 완료"로 보여 주고, 쿠키가 없는 까닭을 알려 준다.
private val dark = Color(0xFF202020)

@Composable
fun StageClearScreen(
    mascotId: String,
    mascotName: String,
    line: String?,
    chapterTitle: String,
    result: StageResult,
    onDone: () -> Unit,
    practice: Boolean = false
) {
    LaunchedEffect(Unit) { SoundManager.play(SoundManager.Sfx.CLEAR) }

    BackHandler(onBack = onDone)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconChip(com.gwahakbot.app.R.drawable.ic_icon_trophy, 80.dp)
        Spacer(Modifier.height(8.dp))
        Text(
            if (practice) "연습 완료!" else if (result.chapterCleared) "단원 완료!" else if (result.firstCompletion) "스테이지 완료!" else "다시 풀기 완료!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(chapterTitle, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(20.dp))

        MascotAvatar(mascotId = mascotId, nameKo = mascotName, size = 120.dp, expression = "celebrate")
        Spacer(Modifier.height(8.dp))
        Text(mascotName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        if (line != null) {
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(line, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            "처음 푼 결과: ${result.firstTryCorrect}/${result.total} 맞혔어요",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(16.dp))
        CookieBox(result)

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF2FBF71), contentColor = Color.White)
        ) { Text("지도로 가기", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun CookieBox(result: StageResult) {
    val award = result.award
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFFF1CC))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconChip(com.gwahakbot.app.R.drawable.ic_stat_cookie, 36.dp)
            androidx.compose.foundation.layout.Spacer(Modifier.width(10.dp))
            Text(
                "쿠키 +${award.total}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = dark
            )
        }
        if (award.items.isEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(
                "이미 받은 쿠키라서 이번에는 없어요. 새 문제를 풀면 또 받을 수 있어요!",
                style = MaterialTheme.typography.bodyMedium,
                color = dark
            )
        } else {
            Spacer(Modifier.height(8.dp))
            cookieLine("처음 맞힌 문제 ${award.countOf("first_correct")}개", award.amountOf("first_correct"))
            cookieLine("스테이지 완료", award.amountOf("stage_clear"))
            cookieLine("단원 완료", award.amountOf("chapter_clear"))
            cookieLine("오늘 출석", award.amountOf("attendance"))
            cookieLine("공부한 날 7일째 보너스", award.amountOf("study_days_7"))
            cookieLine("공부한 날 30일째 보너스", award.amountOf("study_days_30"))
        }
    }
}

@Composable
private fun cookieLine(label: String, amount: Int) {
    if (amount <= 0) return
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = dark)
        Text("+$amount", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = dark)
    }
}
