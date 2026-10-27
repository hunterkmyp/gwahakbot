package com.gwahakbot.app.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

// 휴대폰에 저장하는 진도 표(docs/02_데이터_구조.md 2번). 1단계 표를 처음부터 모두 만들어 두어서,
// 앞으로 칸이 바뀌지 않는 한 아이의 기록을 옮겨 담는 일(마이그레이션)이 생기지 않게 한다.
// 프로필(학년·이름·알림 시간·가상 친구 seed)은 DataStore(ProfileStore)에 있다.

/** 스테이지 완료 기록. 처음 끝냈을 때 한 번만 남긴다. */
@Serializable
@Entity(tableName = "stage_progress", primaryKeys = ["grade_code", "chapter_id", "stage_index"])
data class StageProgress(
    @ColumnInfo(name = "grade_code") val gradeCode: String,
    @ColumnInfo(name = "chapter_id") val chapterId: String,
    @ColumnInfo(name = "stage_index") val stageIndex: Int,
    @ColumnInfo(name = "completed_at") val completedAt: Long,
    /** 처음 시도에서 맞힌 문제 수. */
    @ColumnInfo(name = "correct_count") val correctCount: Int,
    val total: Int
)

/** 문항별 기록. 첫 정답 쿠키와 '이미 아는 문제' 판단에 쓴다. */
@Serializable
@Entity(tableName = "question_progress")
data class QuestionProgress(
    @PrimaryKey @ColumnInfo(name = "question_id") val questionId: String,
    /** 푼 횟수(다시 풀기 포함). */
    val seen: Int,
    val correct: Int,
    val wrong: Int,
    @ColumnInfo(name = "first_correct_at") val firstCorrectAt: Long?,
    @ColumnInfo(name = "last_answered_at") val lastAnsweredAt: Long
)

/** 오답 상자(작업 9에서 사용). 날짜는 yyyy-MM-dd 글자. */
@Serializable
@Entity(tableName = "wrong_box")
data class WrongBox(
    @PrimaryKey @ColumnInfo(name = "question_id") val questionId: String,
    @ColumnInfo(name = "box_stage") val boxStage: Int,
    @ColumnInfo(name = "next_review") val nextReview: String,
    @ColumnInfo(name = "last_reviewed") val lastReviewed: Long?,
    @ColumnInfo(name = "wrong_count") val wrongCount: Int,
    val graduated: Boolean,
    @ColumnInfo(name = "recheck_at") val recheckAt: String?
)

/** 하루 기록(작업 10에서 사용). */
@Serializable
@Entity(tableName = "daily_log")
data class DailyLog(
    @PrimaryKey val date: String,
    @ColumnInfo(name = "stages_done") val stagesDone: Int,
    @ColumnInfo(name = "reviews_done") val reviewsDone: Int,
    val answered: Int,
    @ColumnInfo(name = "cookies_earned") val cookiesEarned: Int,
    val attended: Boolean
)

/** 쿠키가 어디서 났는지 남기는 장부. 쿠키 합계는 이 표의 합이다. ref는 문항 ID·스테이지 키·단원 ID. */
@Serializable
@Entity(tableName = "cookie_ledger")
data class CookieLedger(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val at: Long,
    val amount: Int,
    val reason: String,
    val ref: String? = null
)

/** 마스코트 대사의 최근 10개 번호(JSON 목록). 같은 대사 반복을 막는다. */
@Serializable
@Entity(tableName = "dialogue_recent", primaryKeys = ["character_id", "category"])
data class DialogueRecent(
    @ColumnInfo(name = "character_id") val characterId: String,
    val category: String,
    val recent: String
)

/** '문제 신고'(작업 15에서 사용). */
@Serializable
@Entity(tableName = "reports")
data class Report(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "question_id") val questionId: String,
    val reason: String,
    val note: String,
    val at: Long
)
