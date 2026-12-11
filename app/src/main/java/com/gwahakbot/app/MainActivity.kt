package com.gwahakbot.app

import android.os.Bundle
import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Surface
import androidx.compose.material3.NavigationBar
import androidx.compose.foundation.background
import androidx.compose.material3.NavigationBarItem
import com.gwahakbot.app.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.gwahakbot.app.data.AttendanceStore
import com.gwahakbot.app.data.BackupFile
import com.gwahakbot.app.data.Chapter
import com.gwahakbot.app.data.Character
import com.gwahakbot.app.data.DialogueHistory
import com.gwahakbot.app.data.GameDataRepository
import com.gwahakbot.app.data.GradeInfo
import com.gwahakbot.app.data.ProfileStore
import com.gwahakbot.app.data.ProgressRepository
import com.gwahakbot.app.data.ReviewResult
import com.gwahakbot.app.data.Question
import com.gwahakbot.app.data.StageResult
import com.gwahakbot.app.data.Voice
import com.gwahakbot.app.data.decodeBackup
import com.gwahakbot.app.data.encodeBackup
import com.gwahakbot.app.data.encodeReports
import com.gwahakbot.app.data.equivalentKnown
import com.gwahakbot.app.data.skippableIds
import com.gwahakbot.app.data.summarize
import com.gwahakbot.app.data.WeeklyRankingConfig
import com.gwahakbot.app.data.friendNames
import com.gwahakbot.app.data.rank
import com.gwahakbot.app.data.weekRangeMillis
import com.gwahakbot.app.data.weekStartOf
import com.gwahakbot.app.data.db.DialogueRecent
import com.gwahakbot.app.data.db.GwahakDatabase
import com.gwahakbot.app.data.stageKey
import com.gwahakbot.app.data.Hearts
import com.gwahakbot.app.data.stageStatuses
import com.gwahakbot.app.ui.CollectionScreen
import com.gwahakbot.app.ui.HomeScreen
import com.gwahakbot.app.ui.OnboardingScreen
import com.gwahakbot.app.ui.PlaceholderScreen
import com.gwahakbot.app.ui.ProfileScreen
import com.gwahakbot.app.ui.QuizScreen
import com.gwahakbot.app.ui.RankView
import com.gwahakbot.app.ui.SplashScreen
import com.gwahakbot.app.ui.ReviewDoneScreen
import com.gwahakbot.app.ui.ReviewIntroScreen
import com.gwahakbot.app.ui.StageClearScreen
import com.gwahakbot.app.ui.StageMapScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.time.LocalDate

// 앱 시작: 처음이면 첫 실행 화면, 아니면 학습 탭(단원 지도 → 문제 화면 → 완료 화면).
class MainActivity : ComponentActivity() {
    // 앱이 화면에서 사라지면 배경음을 멈추고, 돌아오면 다시 튼다.
    override fun onStop() {
        super.onStop()
        SoundManager.pauseBgm()
    }

    override fun onStart() {
        super.onStart()
        SoundManager.resumeBgm()
    }

    override fun onDestroy() {
        if (isFinishing) SoundManager.stopBgm()
        super.onDestroy()
    }

    override fun attachBaseContext(newBase: android.content.Context) {
        val store = ProfileStore(newBase)
        val userLang = kotlinx.coroutines.runBlocking { store.appLanguage.first() }
        val sysLang = java.util.Locale.getDefault().language
        val activeLang = if (userLang == "system") sysLang else userLang

        val locale = java.util.Locale(activeLang)
        java.util.Locale.setDefault(locale)
        val config = android.content.res.Configuration(newBase.resources.configuration)
        config.setLocale(locale)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SoundManager.init(applicationContext)

        val store = ProfileStore(applicationContext)
        val userLang = kotlinx.coroutines.runBlocking { store.appLanguage.first() }
        val sysLang = java.util.Locale.getDefault().language
        val activeLang = if (userLang == "system") sysLang else userLang

        // 코드 속 한글 화면 글자 사전(data/<언어>/ui_strings.json). 한국어이거나 파일이 없으면 원문 그대로 보인다.
        fun rdAsset(p: String): String? = try { assets.open(p).bufferedReader(Charsets.UTF_8).use { it.readText() } } catch (e: Exception) { null }
        val dictFiles = if (activeLang == "ko") emptyList() else try { assets.list("data/$activeLang/dict")?.filter { it.endsWith(".json") }?.sorted() ?: emptyList() } catch (e: Exception) { emptyList() }
        // 큰 사전(문제·도감·사진·우주카드)은 시작을 늦추지 않도록 뒤에서 불러온다.
        val heavyDicts = dictFiles.filter { it.startsWith("q_") || it.startsWith("dex_") || it.startsWith("photos") || it.startsWith("spacecode") || it.startsWith("spacequiz") }
        com.gwahakbot.app.ui.L.loadAll(
            if (activeLang == "ko") emptyList()
            else dictFiles.filter { it !in heavyDicts }.map { rdAsset("data/$activeLang/dict/$it") } + rdAsset("data/$activeLang/ui_strings.json")
        )
        if (heavyDicts.isNotEmpty()) {
            Thread {
                // 문제 사전을 먼저(전체 사전에서는 먼저 들어간 번역이 이긴다). 화면별 세트 사전으로도 따로 둔다.
                for (h in heavyDicts.sortedBy { if (it.startsWith("q_")) 0 else 1 }) com.gwahakbot.app.ui.L.addSet(h.removeSuffix(".json"), rdAsset("data/$activeLang/dict/$h"))
            }.apply { priority = Thread.NORM_PRIORITY - 1; start() }
        }
        val repo = GameDataRepository(activeLang) { lang, path ->
            try {
                android.util.Log.d("GameData", "Trying to read data/$lang/$path")
                val text = assets.open("data/$lang/$path").bufferedReader(Charsets.UTF_8).use { it.readText() }
                android.util.Log.d("GameData", "Successfully read data/$lang/$path")
                text
            } catch (e: Exception) {
                android.util.Log.e("GameData", "Failed to read data/$lang/$path, falling back to data/$path", e)
                assets.open("data/$path").bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
        }
        
        // 화면을 시스템 바 뒤까지 쓰고, 여백은 Compose 쪽에서 직접 준다(상태 표시줄·내비게이션 바 여백이 정확히 계산되게).
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            GwahakTheme {
                // 앱 전체 바탕. 이것이 없으면 다크 모드에서 글씨가 검정으로 남아 보이지 않는다.
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    // 화면이 아주 넓은 기기(접이식 폰을 펼친 화면, 태블릿)에서는 내용을 가운데 한 줄로 모으고,
                    // 가로로 돌렸을 때 카메라 구멍·내비게이션 바 쪽 여백도 비워 둔다.
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        Box(
                            Modifier
                                .fillMaxHeight()
                                .widthIn(max = MAX_CONTENT_WIDTH)
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                        ) {
                            val done by store.onboardingDone.collectAsState<Boolean, Boolean?>(initial = null)
                            val scope = rememberCoroutineScope()
                            // 시작 화면은 앱을 켤 때 한 번만. 접이식 폰을 접고 펴도 다시 나오지 않게 저장해 둔다.
                            var splashDone by rememberSaveable { mutableStateOf(false) }
                            val isDone = done
                            when {
                                isDone == null -> Box(Modifier.fillMaxSize())  // 저장된 값을 읽는 동안 빈 화면
                                !splashDone -> SplashHost(repo, firstRun = !isDone) { splashDone = true }
                                !isDone -> OnboardingScreen(grades = repo.config().grades) { grade, nickname, time ->
                                    scope.launch { store.completeOnboarding(grade, nickname, time) }
                                }
                                else -> HomeShell(repo, store)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 내용이 가로로 이 폭보다 넓어지지 않게 한다(접이식 폰을 펼친 화면, 태블릿).
private val MAX_CONTENT_WIDTH = 720.dp

// 시작 화면에 필요한 마스코트 정보와 대사를 읽은 뒤 시작 화면을 보여 준다.
@Composable
private fun SplashHost(repo: GameDataRepository, firstRun: Boolean, onDone: () -> Unit) {
    val data by produceState<Pair<List<Character>, Map<String, Map<String, List<String>>>>?>(initialValue = null) {
        value = withContext(Dispatchers.Default) { repo.characters().characters to repo.dialogue().characters }
    }
    val loaded = data
    if (loaded == null) Box(Modifier.fillMaxSize()) else SplashScreen(loaded.first, loaded.second, firstRun, onDone)
}

// 학습 탭에 필요한 데이터 묶음(학년, 단원, 문항, 마스코트 정보, 쿠키 규칙, 대사 기억).
private class MapData(
    val gradeCode: String,
    val gradeName: String,
    val grades: List<GradeInfo>,
    val readAloud: Boolean,
    val chapters: List<Chapter>,
    val questions: Map<String, Question>,
    val characters: Map<String, Character>,
    // 마스코트 id → (대사 종류 → 대사 목록)
    val dialogue: Map<String, Map<String, List<String>>>,
    val earn: Map<String, Int>,
    val ranking: WeeklyRankingConfig?,
    val history: DialogueHistory
)

// 스테이지를 끝낸 뒤 완료 화면에 보여 줄 내용.
private class ClearInfo(val chapter: Chapter, val result: StageResult, val line: String?, val practice: Boolean = false)

// 앱을 열 때 먼저 나오는 복습의 진행 상태. 복습 안내는 포티가 맡는다.
private const val REVIEW_MASCOT = "photy"

private sealed interface ReviewState {
    object None : ReviewState
    class Intro(val ids: List<String>, val line: String?) : ReviewState
    class Quiz(val ids: List<String>) : ReviewState
    class Done(val result: ReviewResult, val line: String?) : ReviewState
}

// 최근 번호 목록을 JSON 글자("[3,7,1]")로 만든다. dialogue_recent 표의 recent 칸에 저장한다.
private fun recentToText(recent: List<Int>): String =
    recent.joinToString(separator = ",", prefix = "[", postfix = "]")

private fun parseRecent(text: String): List<Int> =
    try {
        Json.decodeFromString<List<Int>>(text)
    } catch (e: Exception) {
        emptyList()
    }

// 아래 탭 바: 학습 / 도감 / 실험실 / 상점 / 프로필. 문제를 풀거나 복습하는 동안에는 탭 바를 숨긴다.
private val tabs = listOf(
    R.string.tab_learn to R.drawable.ic_tab_learn, 
    R.string.tab_dex to R.drawable.ic_tab_cards, 
    R.string.tab_lab to R.drawable.ic_tab_lab,
    R.string.tab_shop to R.drawable.ic_tab_shop, 
    R.string.tab_profile to R.drawable.ic_tab_profile
)

@Composable
private fun HomeShell(repo: GameDataRepository, store: ProfileStore) {
    var tab by rememberSaveable { mutableStateOf(0) }
    var learnBusy by remember { mutableStateOf(false) }
    var showPlay by remember { mutableStateOf(false) }
    var showAsk by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 출석 도장: 앱을 열면 오늘 도장을 한 번 찍는다(출석 달력은 프로필 탭에서 보여 준다).
    LaunchedEffect(Unit) { AttendanceStore.checkIn(context) }

    // 복습 알림: 정한 시간으로 예약하고(시간을 바꾸면 다시 예약), Android 13 이상에서는 알림 권한을 한 번 물어본다.
    LaunchedEffect(Unit) {
        androidx.work.WorkManager.getInstance(context).cancelUniqueWork("daily_review_reminder")
    }
    // 탭 바를 숨기는 동안에는 시스템 내비게이션 바가 화면 아래 버튼을 가리지 않도록 여백을 준다.
    val hideBar = tab == 0 && learnBusy

    // 학습(단원 지도) 탭에 있을 때 메인 배경음을 튼다. 앱을 처음 켰을 때도 바로 재생된다.
    // 문제 풀이 중에는 QuizScreen이 캐릭터 테마곡을 틀므로 여기서는 건드리지 않는다.
    LaunchedEffect(tab, hideBar) {
        if (!hideBar) when (tab) {
            0 -> SoundManager.playBgm(SoundManager.Bgm.MAIN)
            1 -> SoundManager.playBgm(SoundManager.Bgm.COLLECTION)
            2 -> SoundManager.playBgm(SoundManager.Bgm.LAB)
            4 -> SoundManager.playBgm(SoundManager.Bgm.PROFILE)
            // 3(상점)은 ShopScreen이 직접 튼다.
        }
    }

    // 뒤로가기: 다른 탭이면 학습 탭(메인)으로, 학습 탭이면 종료할지 묻는다.
    // 문제 풀이 중(hideBar)에는 각 화면의 뒤로가기 처리를 그대로 둔다.
    var askExit by remember { mutableStateOf(false) }
    BackHandler(enabled = !hideBar) {
        if (tab != 0) tab = 0 else askExit = true
    }
    if (askExit) {
        AlertDialog(
            onDismissRequest = { askExit = false },
            title = { Text("실험콩을 종료할까요?") },
            text = { Text("오늘도 실험하느라 수고했어요!") },
            confirmButton = {
                TextButton(onClick = {
                    askExit = false
                    SoundManager.stopBgm()
                    (context as? android.app.Activity)?.finish()
                }) { Text("종료") }
            },
            dismissButton = { TextButton(onClick = { askExit = false }) { Text("계속하기") } },
        )
    }
    Column(Modifier.fillMaxSize()) {
        // 도감·실험실·상점, 그리고 문제·복습·완료 화면은 화면 위쪽 상태 표시줄(시간·배터리)에 ✕·제목이 겹치지 않게 여백을 준다.
        // 단원 지도와 프로필 화면은 자체 여백이 있어 제외한다.
        val topInset = if (tab in 1..3 || hideBar) Modifier.statusBarsPadding() else Modifier
        Box(Modifier.weight(1f).then(topInset).then(if (hideBar) Modifier.navigationBarsPadding().padding(bottom = 19.dp) else Modifier)) {
            when (tab) {
                0 -> LearnTab(repo, store, onBusyChange = { learnBusy = it })
                1 -> CollectionTab(repo)
                2 -> com.gwahakbot.app.sim.LabScreen()
                3 -> com.gwahakbot.app.room.ShopScreen()
                else -> ProfileTab(repo, store)
            }
            // 궁금해요: 학습 탭(단원 지도)에서만 오른쪽 아래에 띄운다. 서버 주소가 없는 빌드에서는 보이지 않는다.
            if (tab == 0 && !hideBar) {
                com.gwahakbot.app.ask.AskButton(
                    onClick = { showAsk = true },
                    modifier = Modifier.align(androidx.compose.ui.Alignment.BottomEnd).padding(end = 16.dp, bottom = 16.dp),
                )
            }
        }
        if (!hideBar) {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                tabs.forEachIndexed { index, (label, icon) ->
                    val sel = tab == index
                    NavigationBarItem(
                        selected = sel,
                        onClick = { tab = index },
                        icon = {
                            // 탭이 6칸이라 기본 둥근 표시(64dp)는 화면 양 끝에서 잘린다. 그래서 칸 안에 들어가는 표시를 직접 그린다.
                            Box(
                                Modifier.size(54.dp, 40.dp).background(
                                    if (sel) MaterialTheme.colorScheme.primaryContainer else androidx.compose.ui.graphics.Color.Transparent,
                                    androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                                ),
                                contentAlignment = androidx.compose.ui.Alignment.Center,
                            ) {
                                androidx.compose.foundation.Image(
                                    painter = androidx.compose.ui.res.painterResource(icon),
                                    contentDescription = null,
                                    modifier = Modifier.size(if (sel) 34.dp else 30.dp)
                                        .then(if (sel) Modifier else Modifier.alpha(0.8f))
                                )
                            }
                        },
                        label = { Text(androidx.compose.ui.res.stringResource(label), fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium) },
                        colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                            indicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                            selectedTextColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    // 놀이터: 실험실 탭 바로 옆에 둔다. 탭을 바꾸지 않고 놀이터 화면을 위에 띄운다.
                    if (index == 2) {
                        NavigationBarItem(
                            selected = false,
                            onClick = { showPlay = true },
                            icon = {
                                androidx.compose.foundation.Image(
                                    painter = androidx.compose.ui.res.painterResource(R.drawable.ic_tab_play),
                                    contentDescription = null,
                                    // 다른 탭 아이콘과 같은 높이(표시 칸 40dp)에 맞춘다.
                                    modifier = Modifier.padding(vertical = 3.dp).size(34.dp)
                                )
                            },
                            label = { Text(androidx.compose.ui.res.stringResource(R.string.tab_play), fontWeight = FontWeight.Medium, maxLines = 1) },
                        )
                    }
                }
            }
        }
    }
    if (showPlay) com.gwahakbot.app.games.PlaygroundScreen(onClose = { showPlay = false })
    if (showAsk) com.gwahakbot.app.ask.AskScreen(repo, store, onClose = { showAsk = false })
    // 새 버전이 있으면 한 번 물어본다(문제를 푸는 중에는 방해하지 않는다).
    com.gwahakbot.app.update.UpdatePrompt(show = !hideBar)
}

@Composable
private fun ProfileTab(repo: GameDataRepository, store: ProfileStore) {
    val context = LocalContext.current
    val db = remember { GwahakDatabase.get(context) }
    val progress = remember { ProgressRepository(db) }
    val scope = rememberCoroutineScope()
    val grades by produceState<List<GradeInfo>>(initialValue = emptyList()) {
        value = withContext(Dispatchers.Default) { repo.config().grades }
    }
    val gradeCode by store.gradeCode.collectAsState(initial = null)
    val nickname by store.nickname.collectAsState(initial = null)
    val reminder by store.reminderTime.collectAsState(initial = null)
    val studyDays by remember { progress.studyDays() }.collectAsState(initial = 0)
    val cookies by remember { progress.totalCookies() }.collectAsState(initial = 0)
    var message by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<BackupFile?>(null) }

    // 파일 저장/열기는 안드로이드의 파일 선택 창을 쓴다(인터넷도, 저장소 권한도 필요 없다).
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                message = try {
                    withContext(Dispatchers.IO) {
                        val text = encodeBackup(progress.exportBackup(store.snapshot()))
                        val out = context.contentResolver.openOutputStream(uri) ?: error("파일을 열 수 없어요")
                        out.use { it.write(text.toByteArray(Charsets.UTF_8)) }
                    }
                    "기록을 파일로 저장했어요."
                } catch (e: Exception) {
                    Log.e("과학봇", "기록 내보내기 실패", e)
                    "기록을 저장하지 못했어요."
                }
            }
        }
    }
    val reportsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                message = try {
                    withContext(Dispatchers.IO) {
                        val text = encodeReports(progress.reports(), System.currentTimeMillis())
                        val out = context.contentResolver.openOutputStream(uri) ?: error("파일을 열 수 없어요")
                        out.use { it.write(text.toByteArray(Charsets.UTF_8)) }
                    }
                    "신고 목록을 파일로 저장했어요."
                } catch (e: Exception) {
                    Log.e("과학봇", "신고 내보내기 실패", e)
                    "신고 목록을 저장하지 못했어요."
                }
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val text = withContext(Dispatchers.IO) {
                        val input = context.contentResolver.openInputStream(uri) ?: error("파일을 열 수 없어요")
                        input.use { String(it.readBytes(), Charsets.UTF_8) }
                    }
                    pending = decodeBackup(text)
                    message = null
                } catch (e: IllegalArgumentException) {
                    message = e.message
                } catch (e: Exception) {
                    Log.e("과학봇", "기록 불러오기 실패", e)
                    message = "파일을 읽지 못했어요."
                }
            }
        }
    }

    val currentLang by store.appLanguage.collectAsState(initial = "system")
    val attendanceContext = LocalContext.current
    val stamps = remember { AttendanceStore.days(attendanceContext) }
    ProfileScreen(
        nickname = nickname.orEmpty(),
        grades = grades,
        currentCode = gradeCode,
        studyDays = studyDays,
        stamps = stamps,
        cookies = cookies,
        currentLanguage = currentLang,
        onChangeLanguage = { lang ->
            scope.launch {
                store.setAppLanguage(lang)
                // 언어가 바뀌면 액티비티를 다시 시작하여 리소스와 JSON 설정을 새로고침한다.
                (attendanceContext as? ComponentActivity)?.recreate()
            }
        },
        message = message,
        pendingImportSummary = pending?.let { summarize(it) },
        onChangeGrade = { code ->
            scope.launch {
                store.changeGrade(code)
                message = "학년을 바꿨어요. 학습 탭에서 이어서 해요!"
            }
        },
        onNicknameChange = { name ->
            scope.launch {
                store.setNickname(name)
                message = if (name.isBlank()) "이름을 비웠어요." else "이름을 ${name}(으)로 바꿨어요."
            }
        },
        onExport = { exportLauncher.launch("gwahakbot_기록_" + LocalDate.now() + ".json") },
        onImport = { importLauncher.launch(arrayOf("*/*")) },
        onImportConfirm = {
            val b = pending
            pending = null
            if (b != null) {
                scope.launch {
                    message = try {
                        progress.importBackup(b)
                        store.restore(b.profile)
                        "기록을 불러왔어요."
                    } catch (e: Exception) {
                        Log.e("과학봇", "기록 불러오기 실패", e)
                        "기록을 불러오지 못했어요. 지금 기록은 그대로예요."
                    }
                }
            }
        },
        onImportCancel = { pending = null },
        onExportReports = { reportsLauncher.launch("gwahakbot_문제신고_" + LocalDate.now() + ".json") }
    )
}

@Composable
private fun CollectionTab(repo: GameDataRepository) {
    // 도감은 학년과 상관없이 마스코트 10명 모두를 보여 준다.
    val data by produceState<Pair<List<Character>, Map<String, Map<String, List<String>>>>?>(initialValue = null) {
        value = withContext(Dispatchers.Default) { repo.characters().characters to repo.dialogue().characters }
    }
    val history = remember { DialogueHistory() }
    val loaded = data
    if (loaded == null) Box(Modifier.fillMaxSize()) else CollectionScreen(loaded.first, loaded.second, history)
}

@Composable
private fun LearnTab(repo: GameDataRepository, store: ProfileStore, onBusyChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    val db = remember { GwahakDatabase.get(context) }
    val progress = remember { ProgressRepository(db) }
    val scope = rememberCoroutineScope()
    // 문제 신고는 데이터베이스에 남기고, 프로필 탭에서 파일로 내보낸다.
    val reportHandler: (String, String) -> Unit = { id, reason -> scope.launch { progress.addReport(id, reason) } }

    val gradeCode by store.gradeCode.collectAsState(initial = null)
    // 문항 파일이 커서(수백 KB) 화면 밖 작업 줄에서 읽는다.
    val mapData by produceState<MapData?>(initialValue = null, key1 = gradeCode) {
        val code = gradeCode
        value = if (code == null) {
            null
        } else {
            withContext(Dispatchers.Default) {
                val config = repo.config()
                val info = config.grades.firstOrNull { it.code == code }
                if (info == null) {
                    null
                } else {
                    val grade = repo.grade(info.file)
                    // 최근에 쓴 마스코트 대사를 불러와서, 앱을 껐다 켜도 같은 대사가 10번 안에 다시 나오지 않게 한다.
                    val saved = db.dialogueRecent().all()
                        .associate { "${it.characterId}/${it.category}" to parseRecent(it.recent) }
                    val history = DialogueHistory(
                        initial = saved,
                        onChange = { key, recent ->
                            scope.launch {
                                val (characterId, category) = key.split("/", limit = 2)
                                db.dialogueRecent().upsert(
                                    DialogueRecent(characterId, category, recentToText(recent))
                                )
                            }
                        }
                    )
                    MapData(
                        gradeCode = info.code,
                        gradeName = info.name,
                        grades = config.grades,
                        readAloud = info.readAloud,
                        chapters = grade.chapters,
                        questions = grade.questions,
                        characters = repo.characters().characters.associateBy { it.id },
                        dialogue = repo.dialogue().characters,
                        earn = config.rewards.earn,
                        ranking = config.weeklyRanking?.takeIf { it.enabled },
                        history = history
                    )
                }
            }
        }
    }

    // 끝낸 스테이지와 쿠키 합계는 데이터베이스에서 바로 읽는다(바뀌면 화면이 저절로 바뀐다).
    val completed by remember(gradeCode) { progress.completedStageKeys(gradeCode.orEmpty()) }
        .collectAsState(initial = emptySet<String>())
    val cookies by remember { progress.totalCookies() }.collectAsState(initial = 0)
    val studyDays by remember { progress.studyDays() }.collectAsState(initial = 0)
    // 이번 주(서울 시간, 월요일 0시 시작)에 번 쿠키가 탐험대 점수다.
    val weekStart = remember { weekStartOf(System.currentTimeMillis()) }
    val weekEarned by remember(weekStart) {
        val (from, to) = weekRangeMillis(weekStart)
        progress.earnedBetween(from, to)
    }.collectAsState(initial = 0)
    val friendSeed by store.friendSeed.collectAsState(initial = null)
    // 처음 값은 true로 둔다(저장된 값을 읽기 전에 안내가 번쩍 뜨지 않게).
    val adultNoticeSeen by store.adultNoticeSeen.collectAsState(initial = true)

    // 지금 풀고 있는 스테이지(단원 id, 스테이지 번호), 방금 끝낸 스테이지의 결과, 저장 중 표시.
    var openStage by remember { mutableStateOf<Pair<String, Int>?>(null) }
    var clear by remember { mutableStateOf<ClearInfo?>(null) }
    var saving by remember { mutableStateOf(false) }
    // 지금 풀고 있는 연습 문제(단원, 고른 문항 ID).
    var practiceRun by remember { mutableStateOf<Pair<Chapter, List<String>>?>(null) }
    // 이미 아는 문제라서 이번 스테이지에서 뺄 문항 ID(처음 푸는 스테이지에서만).
    var skipIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    var selectedMascot by rememberSaveable { mutableStateOf<String?>(null) }
    var review by remember { mutableStateOf<ReviewState>(ReviewState.None) }
    var reviewChecked by remember { mutableStateOf(false) }
    // 데이터가 준비되면 한 번만: 오늘 복습할 문제가 있고 오늘 '쉬어 가기'를 누르지 않았다면 복습 안내를 먼저 보여 준다.
    // (복습 안내는 쓰지 않는다: 앱을 열 때 복습 화면을 먼저 띄우지 않는다.)

    // 문제·복습·완료 화면 중에는 탭 바를 숨기라고 알린다.
    val busy = review !is ReviewState.None || clear != null || openStage != null || practiceRun != null
    LaunchedEffect(busy) { onBusyChange(busy) }

    val data = mapData
    if (data == null) {
        Box(Modifier.fillMaxSize())
        return
    }

    val cleared = clear
    val stage = openStage
    val rv = review
    val pr = practiceRun
    val reviewName = data.characters[REVIEW_MASCOT]?.nameKo ?: REVIEW_MASCOT
    when {
        rv is ReviewState.Intro -> ReviewIntroScreen(
            mascotId = REVIEW_MASCOT,
            mascotName = reviewName,
            line = rv.line,
            count = rv.ids.size,
            onStart = { review = ReviewState.Quiz(rv.ids) },
            onSkip = {
                review = ReviewState.None
                scope.launch { store.skipReviewOn(LocalDate.now().toString()) }
            }
        )
        rv is ReviewState.Quiz -> {
            val reviewQuestions = remember(rv) { rv.ids.mapNotNull { data.questions[it] } }
            QuizScreen(
                onReport = reportHandler,
                stageKey = "review#" + LocalDate.now(),
                questions = reviewQuestions,
                voice = data.characters[REVIEW_MASCOT]?.speech?.voice ?: Voice(),
                showReadAloud = data.readAloud,
                mascotId = REVIEW_MASCOT,
                mascotName = reviewName,
                dialogue = data.dialogue[REVIEW_MASCOT].orEmpty(),
                history = data.history,
                adultNoticeSeen = adultNoticeSeen,
                onAdultNoticeSeen = { scope.launch { store.markAdultNoticeSeen() } },
                onFinished = { attempts ->
                    if (!saving) {
                        saving = true
                        scope.launch {
                            try {
                                val result = progress.recordReview(attempts, data.earn)
                                val line = data.history.pick(
                                    REVIEW_MASCOT,
                                    "stage_clear",
                                    data.dialogue[REVIEW_MASCOT]?.get("stage_clear").orEmpty()
                                )
                                review = ReviewState.Done(result, line)
                            } catch (e: Exception) {
                                Log.e("과학봇", "복습 기록을 저장하지 못했어요", e)
                                review = ReviewState.None
                            }
                            saving = false
                        }
                    }
                },
                // 중간에 닫으면 아무것도 저장하지 않고 지도로 간다(내일 다시 나온다).
                onClose = { review = ReviewState.None }
            )
        }
        rv is ReviewState.Done -> ReviewDoneScreen(
            mascotId = REVIEW_MASCOT,
            mascotName = reviewName,
            line = rv.line,
            result = rv.result,
            onDone = { review = ReviewState.None }
        )
        cleared != null -> {
            val mascot = cleared.chapter.mascot
            StageClearScreen(
                mascotId = mascot,
                mascotName = data.characters[mascot]?.nameKo ?: mascot,
                line = cleared.line,
                chapterTitle = cleared.chapter.title,
                result = cleared.result,
                practice = cleared.practice,
                onDone = { clear = null }
            )
        }
        pr != null -> {
            val chapter = pr.first
            val practiceQuestions = remember(pr) { pr.second.mapNotNull { data.questions[it] } }
            QuizScreen(
                onReport = reportHandler,
                stageKey = "practice#" + chapter.id + "#" + pr.second.joinToString(","),
                questions = practiceQuestions,
                voice = data.characters[chapter.mascot]?.speech?.voice ?: Voice(),
                showReadAloud = data.readAloud,
                mascotId = chapter.mascot,
                mascotName = data.characters[chapter.mascot]?.nameKo ?: chapter.mascot,
                dialogue = data.dialogue[chapter.mascot].orEmpty(),
                history = data.history,
                adultNoticeSeen = adultNoticeSeen,
                onAdultNoticeSeen = { scope.launch { store.markAdultNoticeSeen() } },
                onFinished = { attempts ->
                    if (!saving) {
                        saving = true
                        scope.launch {
                            try {
                                val result = progress.recordPractice(chapter, attempts, data.earn)
                                val line = data.history.pick(
                                    chapter.mascot,
                                    "stage_clear",
                                    data.dialogue[chapter.mascot]?.get("stage_clear").orEmpty()
                                )
                                clear = ClearInfo(chapter, result, line, practice = true)
                            } catch (e: Exception) {
                                Log.e("과학봇", "연습 기록을 저장하지 못했어요", e)
                            }
                            practiceRun = null
                            saving = false
                        }
                    }
                },
                onClose = { practiceRun = null }
            )
        }
        stage != null -> {
            val chapter = data.chapters.first { it.id == stage.first }
            val key = stageKey(stage.first, stage.second)
            val questions = remember(key, skipIds) {
                chapter.stages[stage.second].filter { it !in skipIds }.mapNotNull { data.questions[it] }
            }
            QuizScreen(
                onReport = reportHandler,
                stageKey = key,
                questions = questions,
                voice = data.characters[chapter.mascot]?.speech?.voice ?: Voice(),
                showReadAloud = data.readAloud,
                mascotId = chapter.mascot,
                mascotName = data.characters[chapter.mascot]?.nameKo ?: chapter.mascot,
                dialogue = data.dialogue[chapter.mascot].orEmpty(),
                history = data.history,
                adultNoticeSeen = adultNoticeSeen,
                onAdultNoticeSeen = { scope.launch { store.markAdultNoticeSeen() } },
                onFinished = { attempts ->
                    if (!saving) {
                        saving = true
                        scope.launch {
                            try {
                                val result = progress.recordStage(
                                    gradeCode = data.gradeCode,
                                    chapter = chapter,
                                    stageIndex = stage.second,
                                    attempts = attempts,
                                    earn = data.earn
                                )
                                val line = data.history.pick(
                                    chapter.mascot,
                                    "stage_clear",
                                    data.dialogue[chapter.mascot]?.get("stage_clear").orEmpty()
                                )
                                clear = ClearInfo(chapter, result, line)
                            } catch (e: Exception) {
                                Log.e("과학봇", "스테이지 기록을 저장하지 못했어요", e)
                            }
                            openStage = null
                            saving = false
                        }
                    }
                },
                onClose = { openStage = null }
            )
        }
        else -> {
            val statuses = remember(data, completed) { stageStatuses(data.chapters, completed) }
            val rankView = remember(data, weekEarned, friendSeed, weekStart) {
                val cfg = data.ranking
                val seed = friendSeed
                if (cfg == null || seed == null) {
                    null
                } else {
                    RankView(
                        result = rank(weekEarned, weekStart.toString(), cfg),
                        names = friendNames(seed, cfg)
                    )
                }
            }
            val pickedId = selectedMascot
            if (pickedId == null || data.chapters.none { it.mascot == pickedId }) {
                HomeScreen(
                    grades = data.grades,
                    currentGrade = data.gradeCode,
                    cookies = cookies,
                    studyDays = studyDays,
                    rank = rankView,
                    chapters = data.chapters,
                    characters = data.characters.values.toList(),
                    statuses = statuses,
                    onGradeClick = { code -> if (code != data.gradeCode) scope.launch { store.changeGrade(code) } },
                    onMascotClick = { selectedMascot = it }
                )
            } else StageMapScreen(
                onBack = { selectedMascot = null },
                gradeName = data.gradeName,
                hearts = Hearts.label(context),
                cookies = cookies,
                studyDays = studyDays,
                rank = rankView,
                chapters = data.chapters.filter { it.mascot == pickedId },
                characters = data.characters,
                statuses = statuses,
                onStageClick = { chapterId, index ->
                    val ids = data.chapters.first { it.id == chapterId }.stages[index]
                    if (stageKey(chapterId, index) in completed) {
                        // 다시 풀기: 모든 문제를 낸다.
                        skipIds = emptySet()
                        if (Hearts.consume(context)) openStage = chapterId to index else Toast.makeText(context, com.gwahakbot.app.ui.L.t("하트가 모두 떨어졌어요. ${Hearts.minutesToNext(context)}분 뒤에 다시 올 수 있어요."), Toast.LENGTH_LONG).show()
                    } else {
                        scope.launch {
                            // 처음 푸는 스테이지: 이미 맞힌 문제와 같은 문제는 건너뛴다(초1~2 ↔ 초3~4/5~6).
                            val stageQuestions = ids.mapNotNull { data.questions[it] }
                            val known = progress.knownQuestionIds()
                            val twins = if (data.gradeCode == "P12") {
                                emptySet<String>()
                            } else {
                                withContext(Dispatchers.Default) {
                                    val file = repo.config().grades.firstOrNull { it.code == "P12" }?.file
                                    if (file == null) emptySet<String>() else equivalentKnown(known, repo.grade(file).questions.values)
                                }
                            }
                            val skip = skippableIds(stageQuestions, known, twins)
                            if (stageQuestions.isNotEmpty() && skip.size == stageQuestions.size) {
                                progress.skipStage(data.gradeCode, chapterId, index)
                                Toast.makeText(context, com.gwahakbot.app.ui.L.t("이미 아는 문제만 있어서 건너뛰었어요!"), Toast.LENGTH_SHORT).show()
                            } else {
                                skipIds = skip
                                if (Hearts.consume(context)) openStage = chapterId to index else Toast.makeText(context, com.gwahakbot.app.ui.L.t("하트가 모두 떨어졌어요. ${Hearts.minutesToNext(context)}분 뒤에 다시 올 수 있어요."), Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                onPracticeClick = { chapterId ->
                    val chapter = data.chapters.first { it.id == chapterId }
                    scope.launch {
                        val ids = progress.practiceIds(chapter.practice.filter { it in data.questions })
                        if (ids.isNotEmpty()) practiceRun = chapter to ids
                    }
                }
            )
        }
    }
}
