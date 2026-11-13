package com.gwahakbot.app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.gwahakbot.app.data.GameDataRepository
import com.gwahakbot.app.data.ProfileStore
import com.gwahakbot.app.data.ProgressRepository
import com.gwahakbot.app.data.db.GwahakDatabase
import com.gwahakbot.app.data.delayUntilNext
import com.gwahakbot.app.data.isQuietHour
import com.gwahakbot.app.data.parseReminder
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

// 복습 알림(작업 13): 하루 한 번, 복습할 문제가 있을 때만, 조용한 시간(밤 9시~아침 8시)은 피해서 보낸다.
// 인터넷을 쓰지 않고 휴대폰 안에서만 계산한다.
private const val CHANNEL_ID = "review"
private const val WORK_NAME = "daily_review_reminder"
private const val NOTIFICATION_ID = 1001
private const val REMINDER_MASCOT = "photy"

fun notificationsAllowed(context: Context): Boolean =
    Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

/** 매일 정한 시각에 한 번 울리도록 예약한다. 시간을 바꾸면 이 함수를 다시 부른다(예전 예약은 바뀐다). */
fun scheduleReminder(context: Context, timeText: String?) {
    val at = parseReminder(timeText)
    val delay = delayUntilNext(LocalDateTime.now(), at)
    val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
        .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
        .build()
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
}

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        if (isQuietHour(LocalTime.now()) || !notificationsAllowed(context)) return Result.success()

        val store = ProfileStore(context)
        val gradeCode = store.gradeCode.first() ?: return Result.success()
        val repo = GameDataRepository { lang, path -> 
            try {
                context.assets.open("data/$lang/$path").bufferedReader(Charsets.UTF_8).use { it.readText() } 
            } catch (e: Exception) {
                context.assets.open("data/$path").bufferedReader(Charsets.UTF_8).use { it.readText() } 
            }
        }
        val info = repo.config().grades.firstOrNull { it.code == gradeCode } ?: return Result.success()
        val progress = ProgressRepository(GwahakDatabase.get(context))
        val due = progress.dueReviewIds(LocalDate.now(), repo.grade(info.file).questions.keys)
        if (due.isEmpty()) return Result.success()

        val line = repo.dialogue().characters[REMINDER_MASCOT]?.get("reminder").orEmpty().randomOrNull()
            ?: "복습할 시간이에요!"
        show(context, "복습할 문제가 ${due.size}개 있어요", line)
        return Result.success()
    }

    private fun show(context: Context, title: String, text: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "복습 알림", NotificationManager.IMPORTANCE_DEFAULT))
        }
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.star_on)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }
}
