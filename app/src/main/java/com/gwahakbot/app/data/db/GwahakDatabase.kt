package com.gwahakbot.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// 진도 데이터베이스. 휴대폰 안에만 있고 서버로 보내지 않는다.
// 표를 바꾸면 version을 올리고 마이그레이션을 써야 한다(아이의 기록이 걸려 있다).
// 스키마 파일은 app/schemas 에 남는다(app/build.gradle.kts의 room.schemaLocation).
@Database(
    entities = [
        StageProgress::class,
        QuestionProgress::class,
        WrongBox::class,
        DailyLog::class,
        CookieLedger::class,
        DialogueRecent::class,
        Report::class
    ],
    version = 1,
    exportSchema = true
)
abstract class GwahakDatabase : RoomDatabase() {
    abstract fun stageProgress(): StageProgressDao
    abstract fun questionProgress(): QuestionProgressDao
    abstract fun cookies(): CookieDao
    abstract fun dialogueRecent(): DialogueRecentDao
    abstract fun wrongBox(): WrongBoxDao
    abstract fun dailyLog(): DailyLogDao
    abstract fun reports(): ReportDao

    companion object {
        @Volatile
        private var instance: GwahakDatabase? = null

        fun get(context: Context): GwahakDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    GwahakDatabase::class.java,
                    "gwahakbot.db"
                ).build().also { instance = it }
            }
    }
}
