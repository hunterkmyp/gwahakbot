package com.gwahakbot.app.data

import com.gwahakbot.app.data.db.CookieLedger
import com.gwahakbot.app.data.db.DailyLog
import com.gwahakbot.app.data.db.DialogueRecent
import com.gwahakbot.app.data.db.QuestionProgress
import com.gwahakbot.app.data.db.Report
import com.gwahakbot.app.data.db.StageProgress
import com.gwahakbot.app.data.db.WrongBox
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// 기록 내보내기/불러오기(작업 15). 서버가 없으므로 기록은 파일 하나(JSON)로 옮긴다.
// 파일에는 진도·오답 상자·쿠키 장부·프로필 값이 들어간다. 이름 같은 개인 정보는 아이가 직접 적은 별명뿐이다.

@Serializable
data class ProfileBackup(
    val gradeCode: String? = null,
    val nickname: String? = null,
    val reminderTime: String? = null,
    val friendSeed: String? = null,
    val adultNoticeSeen: Boolean = false
)

@Serializable
data class BackupFile(
    val app: String = BACKUP_APP,
    val version: Int = BACKUP_VERSION,
    val exportedAt: Long,
    val profile: ProfileBackup,
    val stageProgress: List<StageProgress> = emptyList(),
    val questionProgress: List<QuestionProgress> = emptyList(),
    val wrongBox: List<WrongBox> = emptyList(),
    val dailyLog: List<DailyLog> = emptyList(),
    val cookieLedger: List<CookieLedger> = emptyList(),
    val dialogueRecent: List<DialogueRecent> = emptyList(),
    val reports: List<Report> = emptyList()
)

const val BACKUP_APP = "gwahakbot"
const val BACKUP_VERSION = 1

private val backupJson = Json {
    encodeDefaults = true
    ignoreUnknownKeys = true
    prettyPrint = true
}

fun encodeBackup(backup: BackupFile): String = backupJson.encodeToString(BackupFile.serializer(), backup)

/** 파일 글자를 읽어 기록으로 바꾼다. 과학봇 파일이 아니거나 더 새로운 버전이면 쉬운 말로 된 오류를 던진다. */
fun decodeBackup(text: String): BackupFile {
    val file = try {
        backupJson.decodeFromString(BackupFile.serializer(), text)
    } catch (e: Exception) {
        throw IllegalArgumentException("과학봇 기록 파일이 아니에요.")
    }
    if (file.app != BACKUP_APP) throw IllegalArgumentException("과학봇 기록 파일이 아니에요.")
    if (file.version > BACKUP_VERSION) {
        throw IllegalArgumentException("더 새로운 앱에서 만든 파일이에요. 앱을 먼저 새 버전으로 바꿔 주세요.")
    }
    return file
}

/** 불러오기 전에 보여 줄 한 줄 요약. */
fun summarize(b: BackupFile): String {
    val days = b.dailyLog.count { it.attended }
    val cookies = b.cookieLedger.sumOf { it.amount }
    return "공부한 날 ${days}일, 쿠키 ${cookies}개, 끝낸 스테이지 ${b.stageProgress.size}개"
}

/** 문제 신고 목록을 파일로 내보낼 때의 글자. 개발자에게 보내서 문항을 고치는 데 쓴다. */
fun encodeReports(reports: List<Report>, exportedAt: Long): String =
    backupJson.encodeToString(ReportsFile.serializer(), ReportsFile(BACKUP_APP, exportedAt, reports))

@Serializable
private class ReportsFile(val app: String, val exportedAt: Long, val reports: List<Report>)
