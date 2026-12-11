package com.gwahakbot.app.ask

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gwahakbot.app.data.Character
import com.gwahakbot.app.data.GameDataRepository
import com.gwahakbot.app.data.ProfileStore
import com.gwahakbot.app.ui.L
import com.gwahakbot.app.ui.MascotAvatar
import com.gwahakbot.app.ui.Speaker
import com.gwahakbot.app.ui.Text
import com.gwahakbot.app.ui.clayColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** 학습 탭 위에 띄우는 둥근 '궁금해요' 버튼. 서버 주소가 없으면 그리지 않는다. */
@Composable
fun AskButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    if (!AskClient.isConfigured) return
    val c = clayColors()
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = c.primary,
        border = BorderStroke(2.dp, c.primaryEdge),
        shadowElevation = 4.dp,
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("❓", fontSize = 18.sp)
            Spacer(Modifier.width(6.dp))
            Text("궁금해요", color = c.onPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

/** 질문하기 화면(놀이터처럼 전체 화면 대화창). */
@Composable
fun AskScreen(repo: GameDataRepository, store: ProfileStore, onClose: () -> Unit) {
    val context = LocalContext.current
    val c = clayColors()
    val scope = rememberCoroutineScope()
    val grade by store.gradeCode.collectAsState(initial = null)
    val characters: List<Character> = remember { runCatching { repo.characters().characters }.getOrDefault(emptyList()) }
    val speaker = remember { Speaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }

    var mascotPick by remember { mutableStateOf("auto") }
    var input by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf<AnswerState?>(null) }
    var job by remember { mutableStateOf<Job?>(null) }
    var showReport by remember { mutableStateOf(false) }
    var reported by remember { mutableStateOf(false) }

    val busy = answer?.finished == false
    val max = AskProtocol.maxChars(grade)

    fun send(q: String) {
        val question = AskProtocol.cleanQuestion(q)
        if (question.isEmpty() || busy) return
        speaker.stop()
        reported = false
        answer = AnswerState(question = question)
        input = ""
        job = scope.launch {
            AskClient.ask(context, question, grade, mascotPick, if (L.active) "en" else "ko").collect { ev ->
                answer = answer?.let { AskProtocol.reduce(it, ev) }
            }
        }
    }

    fun stopAsking() {
        job?.cancel()
        job = null
        answer = answer?.copy(finished = true, doneReason = "cancelled")
    }

    val outerView = androidx.compose.ui.platform.LocalView.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val bottomPad = remember {
        androidx.core.view.ViewCompat.getRootWindowInsets(outerView)
            ?.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())?.bottom ?: 0
    }.let { with(density) { it.toDp() } }

    Dialog(
        onDismissRequest = { stopAsking(); onClose() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true),
    ) {
        BackHandler { stopAsking(); onClose() }
        Surface(Modifier.fillMaxSize(), color = c.bg) {
            Column(Modifier.fillMaxSize().padding(bottom = bottomPad + 8.dp).padding(horizontal = 16.dp)) {
                // 제목 줄
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("궁금해요", color = c.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { stopAsking(); onClose() }) { Text("✕", fontSize = 20.sp, color = c.inkSoft) }
                }
                Text(
                    "AI가 만든 답이라 틀릴 수 있어요. 이름·학교·전화번호는 적지 마세요.",
                    color = c.inkSoft, fontSize = 13.sp,
                )
                Spacer(Modifier.height(10.dp))

                // 누구에게 물어볼까?
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        PickChip(selected = mascotPick == "auto", onClick = { mascotPick = "auto" }) {
                            Text("알아서", color = c.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    items(AskProtocol.MASCOTS) { id ->
                        val ch = characters.firstOrNull { it.id == id }
                        PickChip(selected = mascotPick == id, onClick = { mascotPick = id }) {
                            MascotAvatar(mascotId = id, nameKo = ch?.nameKo ?: id, size = 36.dp)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))

                // 답 보여 주기
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    val a = answer
                    if (a == null) {
                        Text("과학에서 궁금한 것을 물어보세요!", color = c.ink, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(10.dp))
                        AskProtocol.examples(grade).forEach { ex ->
                            Surface(
                                onClick = { send(ex) },
                                shape = RoundedCornerShape(16.dp),
                                color = c.card,
                                border = BorderStroke(1.dp, c.cardBorder),
                                modifier = Modifier.padding(vertical = 4.dp),
                            ) {
                                Text(ex, color = c.ink, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                            }
                        }
                    } else {
                        AnswerCard(a, characters)
                        if (a.finished && a.errorCode == null && a.text.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    val v = characters.firstOrNull { it.id == a.mascot }?.speech?.voice
                                    if (!speaker.speak(a.text, v?.pitch ?: 1f, v?.speed ?: 1f)) {
                                        Toast.makeText(context, L.t("이 기기에서는 읽어 주기를 쓸 수 없어요"), Toast.LENGTH_SHORT).show()
                                    }
                                }) { Text("🔊 읽어 주기") }
                                if (!reported && a.answerId != null) {
                                    OutlinedButton(onClick = { showReport = true }) { Text("신고하기") }
                                }
                            }
                        }
                        a.remaining?.let {
                            Spacer(Modifier.height(6.dp))
                            Text("오늘 남은 질문: ${it}개", color = c.inkSoft, fontSize = 12.sp)
                        }
                    }
                }

                // 질문 쓰는 칸
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { if (it.length <= max) input = it },
                        modifier = Modifier.weight(1f),
                        enabled = !busy,
                        placeholder = { Text("예) 하늘은 왜 파래요?", color = c.inkSoft) },
                        supportingText = { Text("${input.length}/$max", color = c.inkSoft, fontSize = 11.sp) },
                        maxLines = 3,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { send(input) }),
                    )
                    Spacer(Modifier.width(8.dp))
                    if (busy) {
                        Button(onClick = { stopAsking() }, colors = ButtonDefaults.buttonColors(containerColor = c.inkSoft)) { Text("그만") }
                    } else {
                        Button(
                            onClick = { send(input) },
                            enabled = input.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary),
                        ) { Text("묻기") }
                    }
                }
            }
        }

        if (showReport) {
            val id = answer?.answerId
            AlertDialog(
                onDismissRequest = { showReport = false },
                title = { Text("어떤 점이 이상했나요?") },
                text = {
                    Column {
                        Text("신고하면 이 질문과 답을 확인하려고 보관해요.", fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        listOf("틀린 내용이에요", "무섭거나 불편해요", "이상한 말이 있어요").forEach { reason ->
                            TextButton(onClick = {
                                showReport = false
                                if (id != null) scope.launch {
                                    val ok = AskClient.report(context, id, reason)
                                    if (ok) reported = true
                                    Toast.makeText(
                                        context,
                                        L.t(if (ok) "알려 줘서 고마워요!" else "지금은 신고를 보낼 수 없어요. 잠시 뒤에 다시 해 주세요."),
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                }
                            }) { Text(reason) }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = { TextButton(onClick = { showReport = false }) { Text("닫기") } },
            )
        }
    }
}

@Composable
private fun PickChip(selected: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    val c = clayColors()
    Box(
        Modifier
            .clip(RoundedCornerShape(22.dp))
            .background(if (selected) c.primary.copy(alpha = 0.22f) else c.card)
            .border(2.dp, if (selected) c.primary else c.cardBorder, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun AnswerCard(a: AnswerState, characters: List<Character>) {
    val c = clayColors()
    val ch = characters.firstOrNull { it.id == a.mascot }
    val expression = when {
        a.errorCode != null -> "sorry"
        a.waiting -> "thinking"
        a.finished && a.doneReason == "stop" -> "happy"
        else -> "default"
    }
    // 내 질문
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        Text(
            a.question,
            color = c.onPrimary,
            fontSize = 15.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(c.primary)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
    Spacer(Modifier.height(10.dp))
    // 마스코트 답
    Row(verticalAlignment = Alignment.Top) {
        if (a.mascot != null) {
            MascotAvatar(mascotId = a.mascot, nameKo = ch?.nameKo ?: a.mascot, size = 56.dp, expression = expression)
        } else {
            Box(Modifier.size(56.dp).clip(CircleShape).background(c.card))
        }
        Spacer(Modifier.width(8.dp))
        Column(
            Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(c.card)
                .border(1.dp, c.cardBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
        ) {
            ch?.let { Text(it.displayName, color = c.inkSoft, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
            when {
                a.errorCode != null && a.text.isBlank() ->
                    Text(AskProtocol.friendly(a.errorCode), color = c.ink, fontSize = 16.sp)
                a.waiting -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = c.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        a.queuedPosition?.let { "앞에 ${it}명이 기다리고 있어요. 조금만 기다려 줘!" } ?: "생각하는 중…",
                        color = c.inkSoft, fontSize = 15.sp,
                    )
                }
                else -> {
                    // 답은 모델이 만든 글이라 번역 사전을 거치지 않고 그대로 보여 준다.
                    androidx.compose.material3.Text(a.text, color = c.ink, fontSize = 17.sp, lineHeight = 26.sp)
                    if (a.errorCode != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(AskProtocol.friendly(a.errorCode), color = c.inkSoft, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
