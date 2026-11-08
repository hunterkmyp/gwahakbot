package com.gwahakbot.app.space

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.gwahakbot.app.sim.LabProgress
import com.gwahakbot.app.ui.ChoiceCard
import com.gwahakbot.app.data.ProgressRepository
import com.gwahakbot.app.data.db.GwahakDatabase
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.random.Random

// 우주 퀴즈: 별자리·은하수·블랙홀·오로라 문제. 학습 단계(data/*.json)와 따로 assets/space_quiz.json 에서 읽는다.

@Serializable
data class SpaceQuestion(
    val id: String,
    val topic: String,
    val card: String = "",
    val question: String,
    val choices: List<String>,
    val answer: Int,
    val explanation: String
)

@Serializable
data class SpaceQuizFile(val version: Int = 1, val questions: List<SpaceQuestion> = emptyList())

val SPACE_QUIZ_TOPICS = listOf("별자리", "은하수", "블랙홀", "오로라", "행성", "태양과 달", "우주 탐사", "별과 은하")

const val SPACE_ROUND_SIZE = 5

private val quizJson = Json { ignoreUnknownKeys = true }

fun parseSpaceQuiz(text: String): List<SpaceQuestion> = quizJson.decodeFromString<SpaceQuizFile>(text).questions

/** 한 판에 나오는 문제: 보기 순서를 섞은 뒤의 보기와 정답 위치. */
data class SpaceRoundQuestion(val q: SpaceQuestion, val choices: List<String>, val answer: Int)

/** [topic]이 null이면 전체에서, 아니면 그 주제에서 [n]개를 [seed]로 섞어 고른다. 보기 순서도 섞는다. */
fun buildSpaceRound(all: List<SpaceQuestion>, topic: String?, n: Int, seed: Long): List<SpaceRoundQuestion> {
    val rnd = Random(seed)
    val pool = all.filter { topic == null || it.topic == topic }
    return pool.shuffled(rnd).take(n).map { q ->
        val order = q.choices.indices.shuffled(rnd)
        SpaceRoundQuestion(q, order.map { q.choices[it] }, order.indexOf(q.answer))
    }
}

@Composable
fun SpaceQuizDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { ProgressRepository(GwahakDatabase.get(context)) }
    val cookies by repo.totalCookies().collectAsState(initial = 0)
    val all = remember {
        try {
            context.assets.open("space_quiz.json").bufferedReader().use { parseSpaceQuiz(it.readText()) }
        } catch (e: Exception) {
            emptyList()
        }
    }
    var round by remember { mutableStateOf<List<SpaceRoundQuestion>>(emptyList()) }
    var lastTopic by remember { mutableStateOf<String?>(null) }
    var index by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var photoKey by remember { mutableStateOf<String?>(null) }

    fun start(topic: String?) {
        lastTopic = topic
        round = buildSpaceRound(all, topic, SPACE_ROUND_SIZE, System.nanoTime())
        index = 0; picked = null; score = 0
    }

    val navBottom = com.gwahakbot.app.ui.rememberNavBottom()
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().systemBarsPadding().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = navBottom + 19.dp)) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    when {
                        round.isEmpty() -> {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) { com.gwahakbot.app.ui.IconChip(com.gwahakbot.app.R.drawable.ic_quiz_puzzle, 44.dp); Spacer(Modifier.width(10.dp)); Text("우주 퀴즈", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) { com.gwahakbot.app.ui.IconChip(com.gwahakbot.app.R.drawable.ic_stat_cookie, 28.dp); Spacer(Modifier.width(8.dp)); Text("내 쿠키 ${cookies}개", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold) }
                            Spacer(Modifier.height(8.dp))
                            Text("무엇에 대한 퀴즈를 풀어 볼까요? 한 판에 ${SPACE_ROUND_SIZE}문제예요.", style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(16.dp))
                            if (all.isEmpty()) Text("문제를 불러오지 못했어요.")
                            Button(onClick = { start(null) }, modifier = Modifier.fillMaxWidth(), enabled = all.isNotEmpty()) { com.gwahakbot.app.ui.IconChip(com.gwahakbot.app.R.drawable.ic_quiz_mix, 32.dp); Spacer(Modifier.width(8.dp)); Text("전부 섞어서" + LabProgress.quizSuffix(context, null)) }
                            SPACE_QUIZ_TOPICS.forEach { t ->
                                Spacer(Modifier.height(8.dp))
                                val n = all.count { it.topic == t }
                                OutlinedButton(onClick = { start(t) }, modifier = Modifier.fillMaxWidth(), enabled = n > 0) {
                                    val ic = topicIcon(t)
                                    if (ic != null) { com.gwahakbot.app.ui.IconChip(ic, 32.dp); Spacer(Modifier.width(8.dp)) }
                                    Text((if (ic == null) topicEmoji(t) + " " else "") + t + LabProgress.quizSuffix(context, t))
                                }
                            }
                        }
                        index >= round.size -> {
                            Text("🎉 끝! ${score} / ${round.size} 맞았어요", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                if (score == round.size) "모두 맞혔어요! 우주 박사님이에요 🔭" else "틀린 문제는 도감의 사진과 설명으로 다시 알아봐요.",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = { start(lastTopic) }, modifier = Modifier.fillMaxWidth()) { Text("다시 풀기") }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = { round = emptyList() }, modifier = Modifier.fillMaxWidth()) { Text("다른 주제 고르기") }
                        }
                        else -> {
                            val rq = round[index]
                            Text("${index + 1} / ${round.size}   ·   ${rq.q.topic}", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(8.dp))
                            Text(rq.q.question, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(16.dp))
                            rq.choices.forEachIndexed { i, text ->
                                val done = picked != null
                                val bg = when {
                                    !done -> MaterialTheme.colorScheme.surfaceVariant
                                    i == rq.answer -> Color(0xFFC8E6C9)
                                    i == picked -> Color(0xFFFFCDD2)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                                ChoiceCard(
                                    title = text,
                                    checked = done && i == rq.answer,
                                    warn = done && i == picked && i != rq.answer,
                                    onClick = {
                                        if (!done) {
                                            picked = i
                                            if (i == rq.answer) score += 1
                                        }
                                    }
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            if (picked != null) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    if (picked == rq.answer) "⭕ 맞았어요!" else "❌ 아쉬워요. 정답은 \"${rq.choices[rq.answer]}\"예요.",
                                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(rq.q.explanation, style = MaterialTheme.typography.bodyLarge)
                                Spacer(Modifier.height(12.dp))
                                if (rq.q.card.isNotBlank()) {
                                    OutlinedButton(onClick = { photoKey = rq.q.card }, modifier = Modifier.fillMaxWidth()) { Text("🔭 사진·그림 보기") }
                                    Spacer(Modifier.height(8.dp))
                                }
                                Button(onClick = {
                                    index += 1
                                    picked = null
                                    if (index >= round.size) {
                                        val earned = LabProgress.quizRecord(context, lastTopic, score, round.size)
                                        if (earned > 0) scope.launch { repo.recordQuizCookies(earned, lastTopic) }
                                    }
                                }, modifier = Modifier.fillMaxWidth()) {
                                    Text(if (index == round.size - 1) "결과 보기" else "다음 문제")
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("닫기") }
            }
        }
    }
    photoKey?.let { SpaceCardDialog(key = it, onDismiss = { photoKey = null }) }
}

private fun topicIcon(topic: String): Int? = when (topic) {
    "별자리" -> com.gwahakbot.app.R.drawable.ic_quiz_constellation
    "은하수" -> com.gwahakbot.app.R.drawable.ic_quiz_milkyway
    "블랙홀" -> com.gwahakbot.app.R.drawable.ic_quiz_blackhole
    "오로라" -> com.gwahakbot.app.R.drawable.ic_quiz_aurora
    "행성" -> com.gwahakbot.app.R.drawable.ic_quiz_planet
    "태양과 달" -> com.gwahakbot.app.R.drawable.ic_quiz_sunmoon
    "우주 탐사" -> com.gwahakbot.app.R.drawable.ic_quiz_rocket
    "별과 은하" -> com.gwahakbot.app.R.drawable.ic_quiz_stargalaxy
    else -> null
}

private fun topicEmoji(topic: String): String = when (topic) {
    "별자리" -> "⭐"
    "은하수" -> "🌌"
    "블랙홀" -> "🕳️"
    "오로라" -> "🌈"
    "행성" -> "🪐"
    "태양과 달" -> "🌞"
    "우주 탐사" -> "🚀"
    "별과 은하" -> "✨"
    else -> "🔭"
}
