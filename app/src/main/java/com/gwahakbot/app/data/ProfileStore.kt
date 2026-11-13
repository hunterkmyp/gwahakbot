package com.gwahakbot.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.profileDataStore by preferencesDataStore(name = "profile")

// 프로필(학년, 이름, 알림 시간, 가상 친구 seed)을 휴대폰 안에만 저장한다. 나이·생일·연락처는 받지 않는다.
class ProfileStore(private val context: Context) {

    private object Keys {
        val onboardingDone = booleanPreferencesKey("onboarding_done")
        val gradeCode = stringPreferencesKey("grade_code")
        val nickname = stringPreferencesKey("nickname")
        val reminderTime = stringPreferencesKey("reminder_time")
        val friendSeed = stringPreferencesKey("friend_seed")
        val adultNoticeSeen = booleanPreferencesKey("adult_notice_seen")
        val reviewSkippedOn = stringPreferencesKey("review_skipped_on")
        val notificationAsked = booleanPreferencesKey("notification_asked")
        val appLanguage = stringPreferencesKey("app_language")
    }

    /** 사용자가 선택한 언어 (기본값: "system"). */
    val appLanguage: Flow<String> =
        context.profileDataStore.data.map { it[Keys.appLanguage] ?: "system" }

    suspend fun setAppLanguage(lang: String) {
        context.profileDataStore.edit { it[Keys.appLanguage] = lang }
    }

    /** 첫 실행 화면을 이미 마쳤는지. */
    val onboardingDone: Flow<Boolean> =
        context.profileDataStore.data.map { it[Keys.onboardingDone] ?: false }

    /** 가상 친구 이름 앞말을 섞는 값(설치할 때 한 번 정해진다). */
    val friendSeed: Flow<String?> =
        context.profileDataStore.data.map { it[Keys.friendSeed] }

    val nickname: Flow<String?> =
        context.profileDataStore.data.map { it[Keys.nickname] }

    /** 알림을 받을 시간(HH:mm). */
    val reminderTime: Flow<String?> =
        context.profileDataStore.data.map { it[Keys.reminderTime] }

    suspend fun changeGrade(code: String) {
        context.profileDataStore.edit { it[Keys.gradeCode] = code }
    }

    suspend fun setNickname(name: String) {
        context.profileDataStore.edit { it[Keys.nickname] = name }
    }

    suspend fun setReminderTime(time: String) {
        context.profileDataStore.edit { it[Keys.reminderTime] = time }
    }

    /** 내보내기용: 저장된 프로필 값을 모아 돌려준다. */
    suspend fun snapshot(): ProfileBackup {
        val p = context.profileDataStore.data.first()
        return ProfileBackup(
            gradeCode = p[Keys.gradeCode],
            nickname = p[Keys.nickname],
            reminderTime = p[Keys.reminderTime],
            friendSeed = p[Keys.friendSeed],
            adultNoticeSeen = p[Keys.adultNoticeSeen] ?: false
        )
    }

    /** 불러오기용: 파일의 프로필 값을 저장한다. 학년이 있으면 첫 실행 화면은 다시 나오지 않는다. */
    suspend fun restore(b: ProfileBackup) {
        context.profileDataStore.edit { p ->
            b.gradeCode?.let { p[Keys.gradeCode] = it }
            b.nickname?.let { p[Keys.nickname] = it }
            b.reminderTime?.let { p[Keys.reminderTime] = it }
            b.friendSeed?.let { p[Keys.friendSeed] = it }
            p[Keys.adultNoticeSeen] = b.adultNoticeSeen
            if (b.gradeCode != null) p[Keys.onboardingDone] = true
        }
    }

    /** 지금 공부 중인 학년 코드(K, P12, E34, E56). 아직 고르지 않았으면 null. */
    val gradeCode: Flow<String?> =
        context.profileDataStore.data.map { it[Keys.gradeCode] }

    /** '어른과 함께' 실험 카드의 보호자 안내를 이미 봤는지(처음 한 번만 보여 준다). */
    val adultNoticeSeen: Flow<Boolean> =
        context.profileDataStore.data.map { it[Keys.adultNoticeSeen] ?: false }

    /** '쉬어 가기'를 누른 날짜(yyyy-MM-dd). 그날은 복습을 다시 묻지 않는다. */
    val reviewSkippedOn: Flow<String?> =
        context.profileDataStore.data.map { it[Keys.reviewSkippedOn] }

    /** 알림 권한을 이미 한 번 물어봤는지(두 번 묻지 않는다). */
    val notificationAsked: Flow<Boolean> =
        context.profileDataStore.data.map { it[Keys.notificationAsked] ?: false }

    suspend fun markNotificationAsked() {
        context.profileDataStore.edit { it[Keys.notificationAsked] = true }
    }

    suspend fun skipReviewOn(date: String) {
        context.profileDataStore.edit { it[Keys.reviewSkippedOn] = date }
    }

    suspend fun markAdultNoticeSeen() {
        context.profileDataStore.edit { it[Keys.adultNoticeSeen] = true }
    }

    /** 첫 실행 화면에서 고른 값을 저장한다. 가상 친구 seed는 처음 한 번만 만든다. */
    suspend fun completeOnboarding(gradeCode: String, nickname: String, reminderTime: String) {
        context.profileDataStore.edit { p ->
            p[Keys.gradeCode] = gradeCode
            p[Keys.nickname] = nickname
            p[Keys.reminderTime] = reminderTime
            if (p[Keys.friendSeed] == null) p[Keys.friendSeed] = newFriendSeed()
            p[Keys.onboardingDone] = true
        }
    }
}
