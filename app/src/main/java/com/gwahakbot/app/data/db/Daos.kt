package com.gwahakbot.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface StageProgressDao {
    @Query("SELECT * FROM stage_progress WHERE grade_code = :gradeCode")
    fun observe(gradeCode: String): Flow<List<StageProgress>>

    @Query("SELECT * FROM stage_progress WHERE grade_code = :gradeCode AND chapter_id = :chapterId")
    suspend fun forChapter(gradeCode: String, chapterId: String): List<StageProgress>

    @Query(
        "SELECT * FROM stage_progress WHERE grade_code = :gradeCode AND chapter_id = :chapterId " +
            "AND stage_index = :stageIndex LIMIT 1"
    )
    suspend fun find(gradeCode: String, chapterId: String, stageIndex: Int): StageProgress?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(row: StageProgress)

    @Query("SELECT * FROM stage_progress")
    suspend fun all(): List<StageProgress>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rows: List<StageProgress>)

    @Query("DELETE FROM stage_progress")
    suspend fun deleteAll()
}

@Dao
interface QuestionProgressDao {
    @Query("SELECT * FROM question_progress WHERE question_id IN (:ids)")
    suspend fun byIds(ids: List<String>): List<QuestionProgress>

    @Upsert
    suspend fun upsertAll(rows: List<QuestionProgress>)

    @Query("SELECT * FROM question_progress")
    suspend fun all(): List<QuestionProgress>

    /** 처음 맞힌 적이 있는 문항 ID(이미 아는 문제를 건너뛸 때 쓴다). */
    @Query("SELECT question_id FROM question_progress WHERE first_correct_at IS NOT NULL")
    suspend fun firstCorrectIds(): List<String>

    @Query("DELETE FROM question_progress")
    suspend fun deleteAll()
}

@Dao
interface CookieDao {
    @Insert
    suspend fun insertAll(rows: List<CookieLedger>)

    @Query("SELECT * FROM cookie_ledger ORDER BY id")
    suspend fun all(): List<CookieLedger>

    @Query("DELETE FROM cookie_ledger")
    suspend fun deleteAll()

    @Query("SELECT COALESCE(SUM(amount), 0) FROM cookie_ledger")
    fun observeTotal(): Flow<Int>

    /** 이번 주에 번 쿠키(쓴 쿠키는 빼지 않는다: 양수만 더한다). from 이상, to 미만. */
    @Query("SELECT COALESCE(SUM(amount), 0) FROM cookie_ledger WHERE amount > 0 AND at >= :from AND at < :to")
    fun observeEarnedBetween(from: Long, to: Long): Flow<Int>
}

@Dao
interface DialogueRecentDao {
    @Query("SELECT * FROM dialogue_recent")
    suspend fun all(): List<DialogueRecent>

    @Upsert
    suspend fun upsertAll(rows: List<DialogueRecent>)

    @Query("DELETE FROM dialogue_recent")
    suspend fun deleteAll()

    @Upsert
    suspend fun upsert(row: DialogueRecent)
}

@Dao
interface WrongBoxDao {
    @Query("SELECT * FROM wrong_box")
    suspend fun all(): List<WrongBox>

    @Query("SELECT * FROM wrong_box WHERE question_id IN (:ids)")
    suspend fun byIds(ids: List<String>): List<WrongBox>

    @Upsert
    suspend fun upsertAll(rows: List<WrongBox>)

    @Query("DELETE FROM wrong_box")
    suspend fun deleteAll()
}

@Dao
interface DailyLogDao {
    @Query("SELECT * FROM daily_log WHERE date = :date LIMIT 1")
    suspend fun find(date: String): DailyLog?

    @Upsert
    suspend fun upsert(row: DailyLog)

    @Query("SELECT COUNT(*) FROM daily_log WHERE attended = 1")
    suspend fun countStudyDays(): Int

    @Query("SELECT * FROM daily_log")
    suspend fun all(): List<DailyLog>

    @Upsert
    suspend fun upsertAll(rows: List<DailyLog>)

    @Query("DELETE FROM daily_log")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM daily_log WHERE attended = 1")
    fun observeStudyDays(): Flow<Int>
}

@Dao
interface ReportDao {
    @Insert
    suspend fun insert(row: Report)

    @Query("SELECT * FROM reports ORDER BY id")
    suspend fun all(): List<Report>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rows: List<Report>)

    @Query("DELETE FROM reports")
    suspend fun deleteAll()
}
