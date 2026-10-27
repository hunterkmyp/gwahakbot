package com.gwahakbot.app.data

import androidx.room.withTransaction
import com.gwahakbot.app.data.db.CookieLedger
import com.gwahakbot.app.data.db.GwahakDatabase
import com.gwahakbot.app.data.db.QuestionProgress
import com.gwahakbot.app.data.db.Report
import com.gwahakbot.app.data.db.DailyLog
import com.gwahakbot.app.data.db.StageProgress
import com.gwahakbot.app.data.db.WrongBox
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** 스테이지 하나를 끝낸 결과(완료 화면에 보여 줄 내용). */
data class StageResult(
    /** 처음 시도에서 맞힌 문제 수. */
    val firstTryCorrect: Int,
    val total: Int,
    val award: StageAward,
    /** 이 스테이지를 처음 끝낸 것인지(아니면 다시 풀기). */
    val firstCompletion: Boolean,
    /** 이번 완료로 단원의 모든 스테이지가 끝났는지. */
    val chapterCleared: Boolean
)

/** 복습을 끝낸 결과. cookies는 출석·보너스까지 합친 값이고, extra는 그중 출석·보너스 내역. */
data class ReviewResult(
    val firstTryCorrect: Int,
    val total: Int,
    val cookies: Int,
    val extra: List<CookieItem> = emptyList()
)

private fun WrongBox.toEntry() = BoxEntry(
    questionId = questionId,
    boxStage = boxStage,
    nextReview = LocalDate.parse(nextReview),
    wrongCount = wrongCount,
    graduated = graduated,
    recheckAt = recheckAt?.let { LocalDate.parse(it) }
)

private fun BoxEntry.toRow(reviewedAt: Long?) = WrongBox(
    questionId = questionId,
    boxStage = boxStage,
    nextReview = nextReview.toString(),
    lastReviewed = reviewedAt,
    wrongCount = wrongCount,
    graduated = graduated,
    recheckAt = recheckAt?.toString()
)

class ProgressRepository(private val db: GwahakDatabase) {

    /** 끝낸 스테이지의 키 모음(`단원id#번호`). 지도에서 열림·완료를 정하는 데 쓴다. */
    fun completedStageKeys(gradeCode: String): Flow<Set<String>> =
        db.stageProgress().observe(gradeCode).map { rows ->
            rows.map { stageKey(it.chapterId, it.stageIndex) }.toSet()
        }

    /** 공부한 날 수(스테이지나 복습을 하나라도 끝낸 날의 수). */
    fun studyDays(): Flow<Int> = db.dailyLog().observeStudyDays()

    /** 어떤 주(from~to 밀리초)에 번 쿠키. 탐험대 점수로 쓴다. */
    fun earnedBetween(from: Long, to: Long): Flow<Int> = db.cookies().observeEarnedBetween(from, to)

    /**
     * 오늘의 기록(daily_log)을 갱신하고, 오늘 처음이면 출석 쿠키와 공부한 날 보너스를 돌려준다.
     * 반드시 recordStage/recordReview의 트랜잭션 안에서 부른다.
     */
    private suspend fun touchDay(
        today: LocalDate,
        earn: Map<String, Int>,
        stages: Int,
        reviews: Int,
        answered: Int,
        baseCookies: Int
    ): List<CookieItem> {
        val dao = db.dailyLog()
        val log = dao.find(today.toString()) ?: DailyLog(today.toString(), 0, 0, 0, 0, false)
        val firstToday = !log.attended
        val studyDays = dao.countStudyDays() + if (firstToday) 1 else 0
        val extra = attendanceItems(firstToday, studyDays, earn, today.toString())
        dao.upsert(
            log.copy(
                stagesDone = log.stagesDone + stages,
                reviewsDone = log.reviewsDone + reviews,
                answered = log.answered + answered,
                cookiesEarned = log.cookiesEarned + baseCookies + extra.sumOf { it.amount },
                attended = true
            )
        )
        return extra
    }

    /** 연습 문제 5개(기본)를 고른다. 아직 안 푼 문제를 먼저 낸다. */
    suspend fun practiceIds(pool: List<String>, count: Int = 5): List<String> {
        val seen = db.questionProgress().byIds(pool.distinct()).filter { it.seen > 0 }.map { it.questionId }.toSet()
        return pickPractice(pool, seen, count)
    }

    /**
     * 연습 문제를 끝냈을 때 저장한다. 쿠키는 처음 맞힌 문제에만(이미 받은 문제는 없음),
     * 틀린 문제는 오답 상자로 들어가고, 오늘 공부한 날로 센다. 스테이지 진도는 바뀌지 않는다.
     */
    suspend fun recordPractice(
        chapter: Chapter,
        attempts: List<Attempt>,
        earn: Map<String, Int>,
        now: Long = System.currentTimeMillis(),
        today: LocalDate = LocalDate.now(),
        rules: ReviewRules = ReviewRules()
    ): StageResult = db.withTransaction {
        val ids = attempts.map { it.questionId }.distinct()
        val existing = db.questionProgress().byIds(ids).associateBy { it.questionId }
        val alreadyFirstCorrect = existing.filterValues { it.firstCorrectAt != null }.keys
        val award = scoreStage(attempts, alreadyFirstCorrect, false, false, earn, "practice#" + chapter.id, chapter.id)

        db.questionProgress().upsertAll(
            ids.map { id ->
                val mine = attempts.filter { it.questionId == id }
                val old = existing[id]
                QuestionProgress(
                    questionId = id,
                    seen = (old?.seen ?: 0) + mine.size,
                    correct = (old?.correct ?: 0) + mine.count { it.correct },
                    wrong = (old?.wrong ?: 0) + mine.count { !it.correct },
                    firstCorrectAt = old?.firstCorrectAt ?: (if (mine.any { it.correct }) now else null),
                    lastAnsweredAt = now
                )
            }
        )

        val firstTry = ids.associateWith { id -> attempts.first { it.questionId == id }.correct }
        val missed = ids.filter { !firstTry.getValue(it) }
        if (missed.isNotEmpty()) {
            val boxOld = db.wrongBox().byIds(missed).associateBy { it.questionId }
            db.wrongBox().upsertAll(
                missed.map { id -> afterWrong(boxOld[id]?.toEntry(), id, today, rules).toRow(boxOld[id]?.lastReviewed) }
            )
        }

        val extra = touchDay(today, earn, stages = 0, reviews = 0, answered = attempts.size, baseCookies = award.total)
        val fullAward = StageAward(award.items + extra)
        db.cookies().insertAll(
            fullAward.items.map { CookieLedger(at = now, amount = it.amount, reason = it.reason, ref = it.ref) }
        )
        StageResult(firstTry.values.count { it }, ids.size, fullAward, firstCompletion = false, chapterCleared = false)
    }

    /** 처음 맞힌 적이 있는 문항 ID. 이미 아는 문제 건너뛰기에 쓴다. */
    suspend fun knownQuestionIds(): Set<String> = db.questionProgress().firstCorrectIds().toSet()

    /** 이미 아는 문제만 있는 스테이지를 문제 없이 끝난 것으로 기록한다(쿠키는 없다). */
    suspend fun skipStage(gradeCode: String, chapterId: String, stageIndex: Int, now: Long = System.currentTimeMillis()) {
        db.stageProgress().insert(StageProgress(gradeCode, chapterId, stageIndex, now, 0, 0))
    }

    /** 문제 신고를 남긴다. */
    suspend fun addReport(questionId: String, reason: String, note: String = "", now: Long = System.currentTimeMillis()) {
        db.reports().insert(Report(questionId = questionId, reason = reason, note = note, at = now))
    }

    suspend fun reports(): List<Report> = db.reports().all()

    /** 기록 전체를 파일로 내보낼 내용으로 모은다. */
    suspend fun exportBackup(profile: ProfileBackup, now: Long = System.currentTimeMillis()): BackupFile =
        db.withTransaction {
            BackupFile(
                exportedAt = now,
                profile = profile,
                stageProgress = db.stageProgress().all(),
                questionProgress = db.questionProgress().all(),
                wrongBox = db.wrongBox().all(),
                dailyLog = db.dailyLog().all(),
                cookieLedger = db.cookies().all(),
                dialogueRecent = db.dialogueRecent().all(),
                reports = db.reports().all()
            )
        }

    /** 불러온 기록으로 지금 기록을 통째로 바꾼다(한 묶음으로: 중간에 끊겨도 반만 바뀌지 않는다). */
    suspend fun importBackup(b: BackupFile) {
        db.withTransaction {
            db.stageProgress().deleteAll()
            db.questionProgress().deleteAll()
            db.wrongBox().deleteAll()
            db.dailyLog().deleteAll()
            db.cookies().deleteAll()
            db.dialogueRecent().deleteAll()
            db.reports().deleteAll()
            db.stageProgress().insertAll(b.stageProgress)
            db.questionProgress().upsertAll(b.questionProgress)
            db.wrongBox().upsertAll(b.wrongBox)
            db.dailyLog().upsertAll(b.dailyLog)
            db.cookies().insertAll(b.cookieLedger)
            db.dialogueRecent().upsertAll(b.dialogueRecent)
            db.reports().insertAll(b.reports)
        }
    }

    /** 쿠키 합계(쿠키 장부의 합). */
    fun totalCookies(): Flow<Int> = db.cookies().observeTotal()

    /** 쿠키를 준다(방 마스코트 발도장 등). 이유를 장부에 남긴다. */
    suspend fun addCookies(amount: Int, reason: String, ref: String?, now: Long = System.currentTimeMillis()) {
        if (amount <= 0) return
        db.cookies().insertAll(listOf(CookieLedger(at = now, amount = amount, reason = reason, ref = ref)))
    }

    /** 쿠키를 쓴다(방 스킨 구매 등). 장부에는 음수로 남긴다. */
    suspend fun spendCookies(amount: Int, reason: String, ref: String?, now: Long = System.currentTimeMillis()) {
        if (amount <= 0) return
        db.cookies().insertAll(listOf(CookieLedger(at = now, amount = -amount, reason = reason, ref = ref)))
    }

    /** 우주 퀴즈에서 이전 최고 점수보다 더 맞힌 만큼 쿠키를 준다(쿠키 장부에 기록). */
    suspend fun recordQuizCookies(amount: Int, topic: String?, now: Long = System.currentTimeMillis()) {
        if (amount <= 0) return
        db.cookies().insertAll(listOf(CookieLedger(at = now, amount = amount, reason = "space_quiz", ref = topic)))
    }

    /**
     * 스테이지를 끝냈을 때 진도·문항 기록·쿠키를 한꺼번에 저장한다(중간에 끊겨도 반만 저장되지 않게 한 묶음으로).
     * 다시 푼 스테이지는 완료 기록과 완료 쿠키를 새로 만들지 않는다.
     */
    suspend fun recordStage(
        gradeCode: String,
        chapter: Chapter,
        stageIndex: Int,
        attempts: List<Attempt>,
        earn: Map<String, Int>,
        now: Long = System.currentTimeMillis(),
        today: LocalDate = LocalDate.now(),
        rules: ReviewRules = ReviewRules()
    ): StageResult = db.withTransaction {
        val ids = attempts.map { it.questionId }.distinct()
        val existing = db.questionProgress().byIds(ids).associateBy { it.questionId }
        val alreadyFirstCorrect = existing.filterValues { it.firstCorrectAt != null }.keys

        val stageDao = db.stageProgress()
        val firstCompletion = stageDao.find(gradeCode, chapter.id, stageIndex) == null
        val doneIndexes = stageDao.forChapter(gradeCode, chapter.id).map { it.stageIndex }.toSet() + stageIndex
        val chapterCleared = firstCompletion && chapter.stages.indices.all { it in doneIndexes }

        val firstTryCorrect = ids.count { id -> attempts.first { it.questionId == id }.correct }
        val key = stageKey(chapter.id, stageIndex)
        val award = scoreStage(attempts, alreadyFirstCorrect, firstCompletion, chapterCleared, earn, key, chapter.id)

        val questionRows = ids.map { id ->
            val mine = attempts.filter { it.questionId == id }
            val old = existing[id]
            val newFirstCorrectAt: Long? = old?.firstCorrectAt ?: (if (mine.any { it.correct }) now else null)
            QuestionProgress(
                questionId = id,
                seen = (old?.seen ?: 0) + mine.size,
                correct = (old?.correct ?: 0) + mine.count { it.correct },
                wrong = (old?.wrong ?: 0) + mine.count { !it.correct },
                firstCorrectAt = newFirstCorrectAt,
                lastAnsweredAt = now
            )
        }
        db.questionProgress().upsertAll(questionRows)

        // 처음 푼 답이 틀린 문제는 오답 상자로(이미 있으면 1단계로 되돌린다).
        val missed = ids.filter { id -> !attempts.first { it.questionId == id }.correct }
        if (missed.isNotEmpty()) {
            val boxOld = db.wrongBox().byIds(missed).associateBy { it.questionId }
            db.wrongBox().upsertAll(
                missed.map { id -> afterWrong(boxOld[id]?.toEntry(), id, today, rules).toRow(boxOld[id]?.lastReviewed) }
            )
        }

        if (firstCompletion) {
            stageDao.insert(
                StageProgress(
                    gradeCode = gradeCode,
                    chapterId = chapter.id,
                    stageIndex = stageIndex,
                    completedAt = now,
                    correctCount = firstTryCorrect,
                    total = ids.size
                )
            )
        }
        val extra = touchDay(
            today, earn,
            stages = if (firstCompletion) 1 else 0,
            reviews = 0,
            answered = attempts.size,
            baseCookies = award.total
        )
        val fullAward = StageAward(award.items + extra)
        db.cookies().insertAll(
            fullAward.items.map { CookieLedger(at = now, amount = it.amount, reason = it.reason, ref = it.ref) }
        )

        StageResult(firstTryCorrect, ids.size, fullAward, firstCompletion, chapterCleared)
    }
    /** 오늘 복습할 문항 ID(오늘 이미 푼 복습 수를 뺀 만큼, 최대 하루 상한). knownIds는 지금 학년에 있는 문항. */
    suspend fun dueReviewIds(today: LocalDate, knownIds: Set<String>, rules: ReviewRules = ReviewRules()): List<String> {
        val done = db.dailyLog().find(today.toString())?.reviewsDone ?: 0
        val entries = db.wrongBox().all().map { it.toEntry() }.filter { it.questionId in knownIds }
        return pickDue(entries, today, rules.dailyCap - done).map { it.questionId }
    }

    /**
     * 복습을 끝냈을 때 한 묶음으로 저장한다: 오답 상자 단계, 문항 기록, 쿠키(처음 푼 답이 맞은 문제마다), 오늘 기록.
     * 틀려도 벌칙은 없고, 그 문제는 1단계로 돌아가 내일 다시 나온다.
     */
    suspend fun recordReview(
        attempts: List<Attempt>,
        earn: Map<String, Int>,
        now: Long = System.currentTimeMillis(),
        today: LocalDate = LocalDate.now(),
        rules: ReviewRules = ReviewRules()
    ): ReviewResult = db.withTransaction {
        val ids = attempts.map { it.questionId }.distinct()
        val firstCorrect = ids.associateWith { id -> attempts.first { it.questionId == id }.correct }

        val boxOld = db.wrongBox().byIds(ids).associateBy { it.questionId }
        db.wrongBox().upsertAll(
            ids.mapNotNull { id ->
                val old = boxOld[id]?.toEntry() ?: return@mapNotNull null
                afterReview(old, firstCorrect.getValue(id), today, rules).toRow(now)
            }
        )

        val existing = db.questionProgress().byIds(ids).associateBy { it.questionId }
        db.questionProgress().upsertAll(
            ids.map { id ->
                val mine = attempts.filter { it.questionId == id }
                val old = existing[id]
                QuestionProgress(
                    questionId = id,
                    seen = (old?.seen ?: 0) + mine.size,
                    correct = (old?.correct ?: 0) + mine.count { it.correct },
                    wrong = (old?.wrong ?: 0) + mine.count { !it.correct },
                    firstCorrectAt = old?.firstCorrectAt ?: (if (mine.any { it.correct }) now else null),
                    lastAnsweredAt = now
                )
            }
        )

        val perCorrect = earn["review_correct"] ?: 0
        val rewarded = ids.filter { firstCorrect.getValue(it) }
        val cookies = rewarded.size * perCorrect
        if (perCorrect > 0 && rewarded.isNotEmpty()) {
            db.cookies().insertAll(rewarded.map { CookieLedger(at = now, amount = perCorrect, reason = "review_correct", ref = it) })
        }

        val extra = touchDay(
            today, earn,
            stages = 0,
            reviews = ids.size,
            answered = attempts.size,
            baseCookies = cookies
        )
        if (extra.isNotEmpty()) {
            db.cookies().insertAll(extra.map { CookieLedger(at = now, amount = it.amount, reason = it.reason, ref = it.ref) })
        }

        ReviewResult(rewarded.size, ids.size, cookies + extra.sumOf { it.amount }, extra)
    }
}
