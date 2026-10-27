package com.gwahakbot.app.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.data.Attempt
import com.gwahakbot.app.data.DialogueHistory
import com.gwahakbot.app.data.Question
import com.gwahakbot.app.data.ShuffledQuestion
import com.gwahakbot.app.data.StageFlow
import com.gwahakbot.app.data.Voice
import com.gwahakbot.app.data.hasExperimentCard
import com.gwahakbot.app.data.isLookOnly
import com.gwahakbot.app.data.needsAdult
import com.gwahakbot.app.data.shuffleChoices
import com.gwahakbot.app.sim.ExperimentDialog
import com.gwahakbot.app.sim.SimRegistry
import com.gwahakbot.app.space.SpaceCardDialog
import com.gwahakbot.app.space.spaceCardKeyFor

// 문제 화면: 진행 막대, (실험 카드면 먼저 카드), 문제, 보기(문제를 낼 때마다 섞음), 확인 버튼, 읽어 주기 버튼.
// 확인을 누르면 아래에 정답/오답 시트(마스코트 표정 + 대사 + 해설)가 나온다. 스테이지 끝 처리는 작업 8에서 붙인다.
private val correctFill = Color(0xFFD7F5DD)
private val correctLine = Color(0xFF2E9E4F)
private val wrongFill = Color(0xFFFADBD8)
private val wrongLine = Color(0xFFD64545)
private val adultFill = Color(0xFFFFE9A8)
private val safetyFill = Color(0xFFFFF4D6)

@Composable
fun QuizScreen(
    stageKey: String,
    questions: List<Question>,
    voice: Voice,
    showReadAloud: Boolean,
    mascotId: String,
    mascotName: String,
    dialogue: Map<String, List<String>>,
    history: DialogueHistory,
    adultNoticeSeen: Boolean,
    onAdultNoticeSeen: () -> Unit,
    onFinished: (attempts: List<Attempt>) -> Unit,
    onClose: () -> Unit,
    onReport: (questionId: String, reason: String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val byId = remember(stageKey) { questions.associateBy { it.id } }
    // 스테이지 흐름: 문제를 차례로 풀고, 틀린 문제는 끝에서 한 번 더 낸다.
    var flow by remember(stageKey) { mutableStateOf(StageFlow(questions.map { it.id })) }
    var selected by remember(stageKey, flow.position) { mutableStateOf<Int?>(null) }
    var checked by remember(stageKey, flow.position) { mutableStateOf(false) }
    var cardDone by remember(stageKey, flow.position) { mutableStateOf(false) }
    var line by remember(stageKey, flow.position) { mutableStateOf<String?>(null) }
    var noticeDismissed by remember { mutableStateOf(false) }

    val speaker = remember { Speaker(context) }
    DisposableEffect(speaker) { onDispose { speaker.shutdown() } }
    LaunchedEffect(flow.position, cardDone) { speaker.stop() }
    BackHandler(onBack = onClose)

    if (questions.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            Text("이 스테이지에는 문제가 없어요")
            Button(onClick = onClose) { Text("돌아가기") }
        }
        return
    }

    // 문제를 낼 때마다 보기를 새로 섞는다(다시 풀기에서도 다시 섞는다).
    val current: ShuffledQuestion = remember(stageKey, flow.position) {
        shuffleChoices(byId.getValue(flow.currentId))
    }
    val phaseDone = flow.phaseIndex + if (checked) 1 else 0
    val progress = phaseDone.toFloat() / flow.phaseTotal
    // 다시 풀기에서는 실험 카드를 또 보여 주지 않는다.
    val onCardPage = hasExperimentCard(current.question) && !cardDone && !flow.inRetry
    val canRead = showReadAloud || current.question.readAloud

    fun speak(text: String) {
        if (!speaker.speak(text, voice.pitch, voice.speed)) {
            Toast.makeText(context, "이 기기에서는 읽어 주기를 쓸 수 없어요", Toast.LENGTH_SHORT).show()
        }
    }

    // 처음 '어른과 함께' 카드를 볼 때 보호자 안내를 한 번만 띄운다.
    if (onCardPage && needsAdult(current.question) && !adultNoticeSeen && !noticeDismissed) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("어른과 함께 해요") },
            text = {
                Text(
                    "'어른과 함께' 표시가 있는 실험은 보호자와 함께 해 주세요. " +
                        "손전등, 물, 가위처럼 조심해서 써야 하는 물건이 나올 수 있어요."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    noticeDismissed = true
                    onAdultNoticeSeen()
                }) { Text("알겠어요") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onClose) { Text("✕") }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                "${flow.phaseIndex + 1}/${flow.phaseTotal}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            if (onCardPage) {
                ExperimentCardPage(
                    q = current.question,
                    showRead = canRead,
                    onRead = { speak(cardReadAloudText(current.question)) }
                )
            } else {
                if (flow.inRetry) {
                    Text(
                        "🔁 틀린 문제를 한 번 더 풀어 봐요",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = wrongLine
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Text(
                    current.question.question,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (canRead) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = { speak(readAloudText(current)) }) { Text("🔊 읽어 주기") }
                }
                Spacer(Modifier.height(16.dp))
                QuestionImage(current.question.id)
                PrepItemsPanel(current.question.id)
                // 이 문제에 맞는 미니 실험이 있으면 "실험해 보기" 버튼을 보여 준다.
                val simSpec = remember(current.question.id) { SimRegistry.specFor(current.question) }
                if (simSpec != null) {
                    var showSim by remember(stageKey, flow.position) { mutableStateOf(false) }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showSim = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("🔬 실험해 보기") }
                    if (showSim) ExperimentDialog(spec = simSpec, onDismiss = { showSim = false })
                }
                // 정답을 확인한 뒤에만 보여 준다 (사진 제목이 정답을 알려 주지 않도록).
                val spaceKey = remember(current.question.id) { spaceCardKeyFor(current.question.id) }
                if (spaceKey != null && checked) {
                    var showPhoto by remember(stageKey, flow.position) { mutableStateOf(false) }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showPhoto = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("🔭 실제 사진 보기") }
                    if (showPhoto) SpaceCardDialog(key = spaceKey, onDismiss = { showPhoto = false })
                }
                Spacer(Modifier.height(16.dp))

                current.choices.forEachIndexed { i, text ->
                    ChoiceRow(
                        text = text,
                        isSelected = selected == i,
                        checked = checked,
                        isCorrectChoice = i == current.correctIndex,
                        onClick = { if (!checked) selected = i }
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        if (checked) {
            val right = selected?.let { current.isCorrect(it) } == true
            ResultPanel(
                right = right,
                mascotId = mascotId,
                mascotName = mascotName,
                expression = if (right) "happy" else "cheer",
                line = line,
                answerText = current.choices[current.correctIndex],
                explanation = current.question.explanation,
                isLast = flow.next().isDone,
                onReport = { reason ->
                    onReport(current.question.id, reason)
                    Toast.makeText(context, "신고했어요. 알려 줘서 고마워요!", Toast.LENGTH_SHORT).show()
                },
                onNext = {
                    val moved = flow.next()
                    if (moved.isDone) onFinished(moved.attempts) else flow = moved
                }
            )
        } else {
            Button(
                onClick = {
                    if (onCardPage) {
                        cardDone = true
                    } else {
                        val right = selected?.let { current.isCorrect(it) } == true
                        val category = if (right) "correct" else "wrong"
                        line = history.pick(mascotId, category, dialogue[category].orEmpty())
                        flow = flow.record(right)
                        checked = true
                    }
                },
                enabled = onCardPage || selected != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (onCardPage) "문제 풀기" else "확인")
            }
        }
    }
}

// 정답/오답 시트: 초록/빨강 바탕, 안내 마스코트의 표정과 대사, 정답과 해설, 다음 버튼.
@Composable
private fun ResultPanel(
    right: Boolean,
    mascotId: String,
    mascotName: String,
    expression: String,
    line: String?,
    answerText: String,
    explanation: String,
    isLast: Boolean,
    onReport: (reason: String) -> Unit,
    onNext: () -> Unit
) {
    var reportOpen by remember { mutableStateOf(false) }
    var reported by remember { mutableStateOf(false) }
    val fill = if (right) correctFill else wrongFill
    val accent = if (right) correctLine else wrongLine
    val dark = Color(0xFF202020)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(fill)
            .padding(16.dp)
    ) {
        Text(
            if (right) "정답이에요!" else "아쉬워요",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Top) {
            MascotAvatar(
                mascotId = mascotId,
                nameKo = mascotName,
                size = 56.dp,
                expression = expression
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    mascotName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = dark
                )
                if (line != null) {
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(line, style = MaterialTheme.typography.bodyLarge, color = dark)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Column(
            modifier = Modifier
                .heightIn(max = 160.dp)
                .verticalScroll(rememberScrollState())
        ) {
            if (!right) {
                Text(
                    "정답: $answerText",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = dark
                )
                Spacer(Modifier.height(4.dp))
            }
            Text(explanation, style = MaterialTheme.typography.bodyLarge, color = dark)
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { reportOpen = true }, enabled = !reported) {
            Text(if (reported) "🚩 신고했어요" else "🚩 문제 신고", color = dark)
        }
        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = accent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isLast) "끝내기" else "다음")
        }
        if (reportOpen) {
            val reasons = listOf("정답이 틀린 것 같아요", "문제가 이상해요", "해설이 이상해요", "그림이나 글자가 이상해요", "그 밖의 문제")
            AlertDialog(
                onDismissRequest = { reportOpen = false },
                title = { Text("어떤 문제가 있나요?") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        reasons.forEach { reason ->
                            OutlinedButton(
                                onClick = {
                                    reportOpen = false
                                    reported = true
                                    onReport(reason)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(reason) }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = { TextButton(onClick = { reportOpen = false }) { Text("닫기") } }
            )
        }
    }
}

// 실험 카드: 준비물, 방법, 안전. 직접 하는 실험이 아니면 "눈으로 보는 실험"으로 표시한다.
@Composable
private fun ExperimentCardPage(q: Question, showRead: Boolean, onRead: () -> Unit) {
    val method = q.method ?: return
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            if (isLookOnly(q)) "👀 눈으로 보는 실험" else "🔬 실험 카드",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        if (needsAdult(q)) {
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(adultFill)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    "어른과 함께",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF202020)
                )
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(q.question, style = MaterialTheme.typography.bodyLarge)
    if (showRead) {
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onRead) { Text("🔊 읽어 주기") }
    }
    Spacer(Modifier.height(12.dp))
    QuestionImage(q.id)
    PrepItemsPanel(q.id)
    Spacer(Modifier.height(16.dp))

    Text("준비물", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(4.dp))
    Text(method.materials.joinToString(" · "), style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(16.dp))

    Text("방법", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(4.dp))
    method.steps.forEachIndexed { i, step ->
        Text("${i + 1}. $step", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(4.dp))
    }

    if (method.safety.isNotBlank()) {
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(safetyFill)
                .padding(12.dp)
        ) {
            Text("⚠ 안전", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF202020))
            Spacer(Modifier.height(2.dp))
            Text(method.safety, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF202020))
        }
    }
}

@Composable
private fun ChoiceRow(
    text: String,
    isSelected: Boolean,
    checked: Boolean,
    isCorrectChoice: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val (fill, line) = when {
        checked && isCorrectChoice -> correctFill to correctLine
        checked && isSelected -> wrongFill to wrongLine
        isSelected -> colors.primaryContainer to colors.primary
        else -> colors.surfaceVariant to colors.surfaceVariant
    }
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(fill)
            .border(2.dp, line, shape)
            .clickable(enabled = !checked, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

// 문제와 보기를 소리 내어 읽을 글: "문제. ... 보기. 1번 ... 2번 ..."
private fun readAloudText(q: ShuffledQuestion): String {
    val options = q.choices.mapIndexed { i, c -> "${i + 1}번. $c" }.joinToString(" ")
    return "${q.question.question} 보기. $options"
}

// 실험 카드를 소리 내어 읽을 글: "질문. 준비물은 ... 방법. 1번 ... 안전. ..."
private fun cardReadAloudText(q: Question): String {
    val m = q.method ?: return q.question
    val steps = m.steps.mapIndexed { i, s -> "${i + 1}번. $s" }.joinToString(" ")
    val safety = if (m.safety.isNotBlank()) " 안전. ${m.safety}" else ""
    return "${q.question} 준비물은 ${m.materials.joinToString(", ")}. 방법. $steps$safety"
}
