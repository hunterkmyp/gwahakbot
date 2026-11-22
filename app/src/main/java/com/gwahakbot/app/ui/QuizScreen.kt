package com.gwahakbot.app.ui

import com.gwahakbot.app.R
import com.gwahakbot.app.SoundManager

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import com.gwahakbot.app.ui.Text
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
private val correctFill = Color(0xFFD5F2E4)
private val correctLine = Color(0xFF2E8B62)
private val wrongFill = Color(0xFFFFD9D6)
private val wrongLine = Color(0xFFC8473F)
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
    // 문제 풀이 중에는 해당 마스코트의 테마곡을 튼다. 나갈 때 배경음은 MainActivity가 다시 튼다.
    DisposableEffect(stageKey) {
        SoundManager.playTheme(mascotId)
        onDispose { }
    }
    LaunchedEffect(flow.position, cardDone) { speaker.stop() }
    BackHandler(onBack = onClose)

    if (questions.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            Text(stringResource(R.string.quiz_no_questions))
            Button(onClick = onClose) { Text(stringResource(R.string.quiz_go_back)) }
        }
        return
    }

    // 문제를 낼 때마다 보기를 새로 섞는다(다시 풀기에서도 다시 섞는다).
    val current: ShuffledQuestion = remember(stageKey, flow.position) {
        com.gwahakbot.app.data.AnswerPositions.shuffle(byId.getValue(flow.currentId))
    }
    // 번역: 이 문제의 학년 사전(q_E34 등)을 먼저 찾는다. 같은 낱말이 다른 화면에서 다른 뜻으로 번역된 것과 섞이지 않게.
    L.scopes = listOf("q_" + current.question.chapter.substringBefore('_'))
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { L.scopes = emptyList() } }
    val phaseDone = flow.phaseIndex + if (checked) 1 else 0
    val progress = phaseDone.toFloat() / flow.phaseTotal
    // 다시 풀기에서는 실험 카드를 또 보여 주지 않는다.
    // 사용자 의견: 실험 카드 단계가 직관적이지 않아 문제만 이어서 풀게 한다(카드 단계 끔). 다시 켜려면 true.
    val showCardPage = false
    val onCardPage = showCardPage && hasExperimentCard(current.question) && !cardDone && !flow.inRetry
    // 마스코트 목소리: 모든 학년에서 읽어 주기 버튼을 보여 준다.
    val canRead = true

    fun speak(text: String) {
        if (!speaker.speak(text, voice.pitch, voice.speed)) {
            val msg = context.getString(R.string.quiz_tts_not_supported)
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    // 처음 '어른과 함께' 카드를 볼 때 보호자 안내를 한 번만 띄운다.
    if ((onCardPage || !showCardPage) && needsAdult(current.question) && !adultNoticeSeen && !noticeDismissed) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.quiz_adult_notice_title)) },
            text = { Text(stringResource(R.string.quiz_adult_notice_desc)) },
            confirmButton = {
                TextButton(onClick = {
                    noticeDismissed = true
                    onAdultNoticeSeen()
                }) { Text(stringResource(R.string.quiz_got_it)) }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.IconButton(onClick = onClose) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(com.gwahakbot.app.R.drawable.ic_nav_close),
                    contentDescription = L.t("닫기"), modifier = Modifier.size(28.dp)
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.weight(1f).height(14.dp).clip(RoundedCornerShape(50)),
                color = Color(0xFF2E8B62),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            Spacer(Modifier.width(12.dp))
            Text(
                "$phaseDone/${flow.phaseTotal}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(16.dp))

        // 실험·실사 버튼은 문제 본문 안이 아니라 본문 아래 고정 줄에 둔다.
        // 정답 결과 시트가 올라오면 본문이 줄어들어 본문 안의 버튼이 가려지기 때문이다.
        val simSpec = remember(current.question.id) { SimRegistry.specFor(current.question) }
        val photoContext = androidx.compose.ui.platform.LocalContext.current
        val spaceKey = remember(current.question.id) {
            spaceCardKeyFor(current.question.id) ?: RealPhotos.spaceKeyFor(photoContext, current.question.id)
        }
        val realPhotos = remember(current.question.id) { RealPhotos.filesFor(photoContext, current.question.id) }
        var showSim by remember(stageKey, flow.position) { mutableStateOf(false) }
        var showReal by remember(stageKey, flow.position) { mutableStateOf(false) }
        var showPhoto by remember(stageKey, flow.position) { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            if (onCardPage) {
                ExperimentCardPage(
                    q = current.question,
                    showRead = canRead,
                    onReadQuestion = { speak(current.question.question) },
                    onRead = { speak(cardReadAloudText(current.question, context)) }
                )
            } else {
                if (flow.inRetry) {
                    IconText(
                        stringResource(R.string.quiz_retry_message),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = wrongLine
                    )
                    Spacer(Modifier.height(8.dp))
                }
                // 그림과 준비물 '눌러 보기'를 먼저, 그 아래에 문제를 크고 눈에 띄게 둔다.
                QuestionImage(current.question.id)
                PrepItemsPanel(current.question.id)
                Spacer(Modifier.height(14.dp))
                val darkTheme = isSystemInDarkTheme()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (darkTheme) Color(0xFF2E2823) else Color(0xFFFFF0E0))
                        .border(3.dp, if (darkTheme) Color(0xFFC9703F) else Color(0xFFE8A070), RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        stringResource(R.string.quiz_question_label),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (darkTheme) Color(0xFFFFD54F) else Color(0xFFB3261E)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        current.question.question,
                        fontSize = 26.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (darkTheme) Color(0xFFFFE0B8) else Color(0xFF5A2E14)
                    )
                }
                if (canRead) {
                    // 읽어 주기 버튼은 문제 카드와 따로, 작게 둔다.
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallReadButton(stringResource(R.string.quiz_read_question)) { speak(readAloudText(current, withChoices = false, context = context)) }
                        SmallReadButton(stringResource(R.string.quiz_read_with_choices)) { speak(readAloudText(current, withChoices = true, context = context)) }
                    }
                }
                // 단계별 힌트: 미리 써 둔 힌트(없으면 기본 한 줄) → 답이 아닌 보기를 하나씩 지운다(보기 2개가 남을 때까지).
                val wrongOrder = remember(current) { current.choices.indices.filter { it != current.correctIndex }.shuffled() }
                val written = current.question.hints.ifEmpty { listOf("문제를 천천히 다시 읽어 봐요. 무엇을 묻는지 찾아봐요!") }
                val eliminateMax = (current.choices.size - 2).coerceAtLeast(0)
                val hintTotal = written.size + eliminateMax
                var hintLevel by remember(stageKey, flow.position) { mutableStateOf(0) }
                val removed = wrongOrder.take((hintLevel - written.size).coerceIn(0, eliminateMax)).toSet()
                if (!checked && hintLevel > 0) {
                    Spacer(Modifier.height(10.dp))
                    val lines = buildList {
                        written.take(hintLevel).forEach { add(it) }
                        removed.forEach { add("\"${current.choices[it]}\"은(는) 답이 아니에요.") }
                    }
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(if (darkTheme) Color(0xFF3A3215) else Color(0xFFFFF6D6)).padding(12.dp)
                    ) {
                        Text("💡 $mascotName", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = if (darkTheme) Color(0xFFFFE082) else Color(0xFF7A5200))
                        lines.forEach { Text(it, fontSize = 18.sp, lineHeight = 26.sp, color = if (darkTheme) Color(0xFFFFF8E1) else Color(0xFF3E2C00)) }
                    }
                }
                if (!checked && hintLevel < hintTotal) {
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.material3.OutlinedButton(onClick = {
                        hintLevel += 1
                        val nowRemoved = wrongOrder.take((hintLevel - written.size).coerceIn(0, eliminateMax))
                        if (selected?.let { it in nowRemoved } == true) selected = null
                    }) { Text(if (hintLevel == 0) "💡 힌트" else "💡 힌트 더 보기") }
                }
                Spacer(Modifier.height(16.dp))

                current.choices.forEachIndexed { i, text ->
                    val gone = !checked && i in removed
                    androidx.compose.foundation.layout.Box(Modifier.then(if (gone) Modifier.alpha(0.3f) else Modifier)) {
                        ChoiceRow(
                            index = i,
                            text = text,
                            isSelected = selected == i,
                            checked = checked,
                            isCorrectChoice = i == current.correctIndex,
                            onClick = { if (!checked && !gone) selected = i }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
            // 실험은 문제 흐름을 끊지 않도록 정답 확인 뒤에만 '더 해 보기'로 보여 준다.
            if (!onCardPage && checked && (simSpec != null || realPhotos.isNotEmpty() || spaceKey != null)) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (simSpec != null) ActionButton(stringResource(R.string.quiz_do_experiment), Color(0xFF2E8B62), R.drawable.ic_btn_experiment) { showSim = true }
                    if (checked && realPhotos.isNotEmpty()) ActionButton(stringResource(R.string.quiz_view_real_photo), Color(0xFF2F6FC8), R.drawable.ic_btn_photo) { showReal = true }
                    if (checked && spaceKey != null) ActionButton(stringResource(R.string.quiz_view_actual_photo), Color(0xFFD9541E), R.drawable.ic_subject_space) { showPhoto = true }
                }
                if (showSim && simSpec != null) ExperimentDialog(spec = simSpec, onDismiss = { showSim = false })
                if (showReal) PhotoDialog(stringResource(R.string.quiz_actual_photo_title), realPhotos) { showReal = false }
                if (showPhoto && spaceKey != null) SpaceCardDialog(key = spaceKey, onDismiss = { showPhoto = false })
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
                pickedText = selected?.let { current.choices.getOrNull(it) },
                explanation = current.question.explanation,
                isLast = flow.next().isDone,
                onReport = { reason ->
                    onReport(current.question.id, reason)
                    Toast.makeText(context, context.getString(R.string.quiz_report_thanks), Toast.LENGTH_SHORT).show()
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
                        SoundManager.play(if (right) SoundManager.Sfx.CORRECT else SoundManager.Sfx.WRONG)
                    }
                },
                enabled = onCardPage || selected != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (onCardPage) stringResource(R.string.quiz_solve_problem) else stringResource(R.string.quiz_check_answer))
            }
        }
    }
}

// 본문 아래 고정 버튼 줄의 큰 색 버튼 (가로 한 줄을 나눠 쓴다).
@Composable
private fun RowScope.ActionButton(text: String, color: Color, icon: Int, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.weight(1f).height(60.dp),
        shape = RoundedCornerShape(14.dp),
        colors = com.gwahakbot.app.ui.clayButtonColors(color),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp),
    ) {
        IconChip(icon, 38.dp)
        Spacer(Modifier.width(6.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Start,
            maxLines = 2,
        )
    }
}

// 소리 내어 읽기 버튼 (스피커 아이콘)
@Composable
private fun SmallReadButton(label: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.height(36.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 0.dp)
    ) {
        IconChip(R.drawable.ic_btn_speaker, 22.dp)
        Spacer(Modifier.width(5.dp))
        Text(label, fontSize = 13.sp, maxLines = 1, softWrap = false)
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
    pickedText: String? = null,
    explanation: String,
    isLast: Boolean,
    onReport: (reason: String) -> Unit,
    onNext: () -> Unit
) {
    var reportOpen by remember { mutableStateOf(false) }
    var reported by remember { mutableStateOf(false) }
    val fill = if (right) correctFill else wrongFill
    val accent = if (right) correctLine else wrongLine
    val darkMode = androidx.compose.foundation.isSystemInDarkTheme()
    val dark = if (darkMode) Color(0xFFF6EFE7) else Color(0xFF3B2F2A)
    val soft = if (darkMode) Color(0xFFBFB3A6) else Color(0xFF8A7B70)
    val card = if (darkMode) Color(0xFF27221E) else Color.White
    val sheet = if (darkMode) Color(0xFF1F1B18) else Color(0xFFFFF8EE)
    val bandFill = if (darkMode) (if (right) Color(0xFF1F3A2C) else Color(0xFF47241F)) else fill
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(sheet)
            .border(2.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
    ) {
        // 1) 결과 띠: 색은 이 한 줄에만
        Row(
            Modifier.fillMaxWidth().background(bandFill).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(
                    if (right) com.gwahakbot.app.R.drawable.ic_mark_correct else com.gwahakbot.app.R.drawable.ic_mark_wrong
                ),
                contentDescription = null,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                if (right) stringResource(R.string.quiz_correct) else stringResource(R.string.quiz_incorrect),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (darkMode) Color.White else accent,
                modifier = Modifier.weight(1f),
            )
            MascotAvatar(mascotId = mascotId, nameKo = mascotName, size = 44.dp, expression = expression)
        }
        Column(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .heightIn(max = 300.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 2) 정답 카드
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(card)
                    .border(2.dp, correctLine.copy(alpha = 0.45f), RoundedCornerShape(18.dp)).padding(14.dp)
            ) {
                ResultTag(com.gwahakbot.app.ui.L.t("정답"), correctLine)
                Spacer(Modifier.height(6.dp))
                Text(answerText, fontSize = 22.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold, color = dark)
                if (!right && pickedText != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        com.gwahakbot.app.ui.L.t("내가 고른 답") + ": " + pickedText,
                        fontSize = 15.sp, lineHeight = 21.sp, color = soft,
                        textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough,
                    )
                }
            }
            // 3) 설명 카드
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(card).padding(14.dp)) {
                ResultTag(com.gwahakbot.app.ui.L.t("왜 그럴까?"), Color(0xFFC2622D))
                Spacer(Modifier.height(6.dp))
                Text(explanation, fontSize = 18.sp, lineHeight = 29.sp, color = dark)
            }
            // 4) 마스코트 응원은 작게
            if (line != null) {
                Text(
                    "$mascotName: $line",
                    fontSize = 14.sp, lineHeight = 20.sp, color = soft,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
        Column(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)) {
        TextButton(onClick = { reportOpen = true }, enabled = !reported) {
            IconText(if (reported) stringResource(R.string.quiz_reported) else stringResource(R.string.quiz_report_problem), color = soft)
        }
        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Text(if (isLast) stringResource(R.string.quiz_finish) else stringResource(R.string.quiz_next))
        }
        }
        if (reportOpen) {
            val reasons = listOf(
                stringResource(R.string.quiz_report_reason_1), 
                stringResource(R.string.quiz_report_reason_2), 
                stringResource(R.string.quiz_report_reason_3), 
                stringResource(R.string.quiz_report_reason_4), 
                stringResource(R.string.quiz_report_reason_5)
            )
            AlertDialog(
                onDismissRequest = { reportOpen = false },
                title = { Text(stringResource(R.string.quiz_report_title)) },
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
                dismissButton = { TextButton(onClick = { reportOpen = false }) { Text(stringResource(R.string.quiz_close)) } }
            )
        }
    }
}

// 실험 카드: 준비물, 방법, 안전. 직접 하는 실험이 아니면 "눈으로 보는 실험"으로 표시한다.
@Composable
private fun ExperimentCardPage(q: Question, showRead: Boolean, onReadQuestion: () -> Unit, onRead: () -> Unit) {
    val method = q.method ?: return
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(
                if (isLookOnly(q)) com.gwahakbot.app.R.drawable.ic_icon_search else com.gwahakbot.app.R.drawable.ic_btn_experiment
            ),
            contentDescription = null,
            modifier = Modifier.size(32.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            if (isLookOnly(q)) stringResource(R.string.quiz_card_look_only) else stringResource(R.string.quiz_card_experiment),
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
                    stringResource(R.string.quiz_card_with_adult),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF202020)
                )
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    val darkCard = isSystemInDarkTheme()
    Text(
        q.question,
        fontSize = 24.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.ExtraBold,
        color = if (darkCard) Color(0xFFFFE0B8) else Color(0xFF5A2E14)
    )
    if (showRead) {
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallReadButton(stringResource(R.string.quiz_read_question)) { onReadQuestion() }
            SmallReadButton(stringResource(R.string.quiz_read_card_all)) { onRead() }
        }
    }
    Spacer(Modifier.height(12.dp))
    QuestionImage(q.id)
    PrepItemsPanel(q.id)
    Spacer(Modifier.height(16.dp))

    Text(stringResource(R.string.quiz_prep_materials), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(4.dp))
    MaterialChips(method.materials)
    Spacer(Modifier.height(16.dp))

    Text(stringResource(R.string.quiz_method), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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
            IconText(stringResource(R.string.quiz_safety), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF202020))
            Spacer(Modifier.height(2.dp))
            Text(method.safety, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF202020))
        }
    }
}

@Composable
private fun ChoiceRow(
    index: Int,
    text: String,
    isSelected: Boolean,
    checked: Boolean,
    isCorrectChoice: Boolean,
    onClick: () -> Unit
) {
    // 라이트·다크 모두에서 보이도록 칸 배경, 테두리, 글자색을 각각 정한다.
    // (이전에는 선택 전 칸의 배경과 테두리가 같은 색이고, 다크 모드에서 연한 정답·오답 배경 위에
    //  밝은 글자가 올라가 읽기 어려웠다.)
    val dark = isSystemInDarkTheme()
    val textMain = if (dark) Color(0xFFF6EFE7) else Color(0xFF3B2F2A)
    val primary = MaterialTheme.colorScheme.primary
    data class Look(val fill: Color, val line: Color, val width: Int, val text: Color, val badge: Color, val mark: String)
    val look = when {
        checked && isCorrectChoice -> Look(
            if (dark) Color(0xFF1F3A2C) else correctFill, correctLine, 3,
            if (dark) Color.White else Color(0xFF1E4D36), correctLine, "✓"
        )
        checked && isSelected -> Look(
            if (dark) Color(0xFF47241F) else wrongFill, wrongLine, 3,
            if (dark) Color.White else Color(0xFF6B231D), wrongLine, "✗"
        )
        isSelected -> Look(
            if (dark) Color(0xFF3D2A1E) else Color(0xFFFFE6D5), primary, 3,
            if (dark) Color.White else Color(0xFF7A3410), primary, (index + 1).toString()
        )
        else -> Look(
            if (dark) Color(0xFF27221E) else Color.White,
            if (dark) Color(0xFF4A3F36) else Color(0xFFE2CFBA), 2,
            textMain, if (dark) Color(0xFF5A4D42) else Color(0xFFB4A08C), (index + 1).toString()
        )
    }
    val dim = checked && !isCorrectChoice && !isSelected
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .alpha(if (dim) 0.55f else 1f)
            .clip(shape)
            .background(look.fill)
            .border(look.width.dp, look.line, shape)
            .clickable(enabled = !checked, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 번호(또는 ✓, ✗) 동그라미
        Box(
            modifier = Modifier.size(34.dp).clip(CircleShape).background(look.badge),
            contentAlignment = Alignment.Center
        ) {
            Text(
                look.mark,
                color = if (isSelected && !checked) MaterialTheme.colorScheme.onPrimary else Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text,
            color = look.text,
            fontSize = 18.sp,
            lineHeight = 26.sp,
            fontWeight = if (isSelected || (checked && isCorrectChoice)) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
    }
}

// 문제와 보기를 소리 내어 읽을 글: "문제. ... 보기. 1번 ... 2번 ..."
private fun readAloudText(q: ShuffledQuestion, withChoices: Boolean = true, context: android.content.Context): String {
    if (!withChoices) return q.question.question
    val options = q.choices.mapIndexed { i, c -> context.getString(R.string.quiz_tts_choice_format, i + 1, c) }.joinToString(" ")
    return context.getString(R.string.quiz_tts_read_aloud_format, q.question.question, options)
}

// 실험 카드를 소리 내어 읽을 글: "질문. 준비물은 ... 방법. 1번 ... 안전. ..."
private fun cardReadAloudText(q: Question, context: android.content.Context): String {
    val m = q.method ?: return q.question
    val steps = m.steps.mapIndexed { i, s -> context.getString(R.string.quiz_tts_choice_format, i + 1, s) }.joinToString(" ")
    val safety = if (m.safety.isNotBlank()) context.getString(R.string.quiz_tts_safety_format, m.safety) else ""
    val materials = m.materials.joinToString(", ")
    return context.getString(R.string.quiz_tts_card_format, q.question, materials, steps, safety)
}


@Composable
private fun ResultTag(text: String, color: Color) {
    Text(
        text, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(color).padding(horizontal = 10.dp, vertical = 3.dp),
    )
}
