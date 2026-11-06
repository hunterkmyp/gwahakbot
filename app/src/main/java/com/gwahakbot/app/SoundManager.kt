package com.gwahakbot.app

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool

/**
 * 실험콩 사운드 매니저
 * - 효과음: SoundPool (짧은 OGG, 저지연)
 * - 배경음: MediaPlayer (루프 재생, 화면마다 한 곡)
 * - 캐릭터 음성은 기존 ui/Speaker.kt가 담당 (이 파일에서 다루지 않음)
 * 설정은 SharedPreferences("sound_prefs")에 저장한다.
 */
object SoundManager {

    enum class Sfx(val file: String) {
        TAP("sfx_tap.ogg"), CORRECT("sfx_correct.ogg"), WRONG("sfx_wrong.ogg"),
        CLEAR("sfx_clear.ogg"), STAR("sfx_star.ogg"), COMBO("sfx_combo.ogg"),
        LEVELUP("sfx_levelup.ogg"), COIN("sfx_coin.ogg"), BUY("sfx_buy.ogg"),
        EQUIP("sfx_equip.ogg"), UNLOCK("sfx_unlock.ogg"), OPEN_BOX("sfx_open_box.ogg"),
        PAGE("sfx_page.ogg"), TICK("sfx_tick.ogg"), TIMEOUT("sfx_timeout.ogg"),
        CHEER("sfx_cheer.ogg"), GIFT("sfx_gift.ogg"), WARNING("sfx_warning.ogg"),
        TRANSITION("sfx_transition.ogg")
    }

    /** 화면별 배경음 */
    enum class Bgm(val file: String) {
        MAIN("bgm_main.ogg"), BRIGHT("bgm_bright.ogg"), ONBOARDING("bgm_onboarding.ogg"),
        RESULT("bgm_result.ogg"), ROOM_DAY("bgm_room_day.ogg"), ROOM_NIGHT("bgm_room_night.ogg"),
        LAB("bgm_lab.ogg"), COLLECTION("bgm_collection.ogg"), PROFILE("bgm_profile.ogg")
    }

    /** 캐릭터별 테마곡 파일명 (문제 풀이 중 적용) */
    private val themeFiles = mapOf(
        "photy" to "theme_photy.ogg", "elec" to "theme_elec.ogg", "celly" to "theme_celly.ogg",
        "vault" to "theme_vault.ogg", "boyle" to "theme_boyle.ogg", "luna" to "theme_luna.ogg",
        "clou" to "theme_clou.ogg", "pi" to "theme_pi.ogg", "force" to "theme_force.ogg",
        "echo" to "theme_echo.ogg"
    )

    private const val PREFS = "sound_prefs"
    private const val KEY_SFX = "sfx_on"
    private const val KEY_BGM = "bgm_on"
    private const val KEY_VOLUME = "volume"

    private var appContext: Context? = null
    private var pool: SoundPool? = null
    private val sfxIds = HashMap<Sfx, Int>()
    private var player: MediaPlayer? = null
    private var currentBgm: String? = null

    fun init(context: Context) {
        if (appContext != null) return
        val app = context.applicationContext
        appContext = app
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val sp = SoundPool.Builder().setMaxStreams(6).setAudioAttributes(attrs).build()
        pool = sp
        Sfx.values().forEach { sfx ->
            try {
                val fd = app.assets.openFd("sounds/${sfx.file}")
                sfxIds[sfx] = sp.load(fd, 1)
            } catch (_: Exception) { /* 파일이 없으면 조용히 건너뜀 */ }
        }
    }

    private fun prefs() = appContext?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var sfxOn: Boolean
        get() = prefs()?.getBoolean(KEY_SFX, true) ?: true
        set(v) { prefs()?.edit()?.putBoolean(KEY_SFX, v)?.apply() }

    var bgmOn: Boolean
        get() = prefs()?.getBoolean(KEY_BGM, true) ?: true
        set(v) {
            prefs()?.edit()?.putBoolean(KEY_BGM, v)?.apply()
            if (v) player?.start() else player?.pause()
        }

    /** 0.0 ~ 1.0, 배경음 볼륨 (기본 0.35 은은하게) */
    var volume: Float
        get() = prefs()?.getFloat(KEY_VOLUME, 0.35f) ?: 0.35f
        set(v) {
            val clamped = v.coerceIn(0f, 1f)
            prefs()?.edit()?.putFloat(KEY_VOLUME, clamped)?.apply()
            player?.setVolume(clamped, clamped)
        }

    fun play(sfx: Sfx) {
        if (!sfxOn) return
        val id = sfxIds[sfx] ?: return
        pool?.play(id, 0.9f, 0.9f, 1, 0, 1f)
    }

    /** 화면 배경음 재생. 같은 곡이면 이어서 재생한다. */
    fun playBgm(bgm: Bgm) = playFile(bgm.file)

    /** 문제 풀이 중 캐릭터 테마곡. 없는 캐릭터면 기본 배경음 */
    fun playTheme(mascotId: String) {
        val file = themeFiles[mascotId] ?: Bgm.MAIN.file
        playFile(file)
    }

    private fun playFile(file: String) {
        val app = appContext ?: return
        if (currentBgm == file && player != null) {
            if (bgmOn && player?.isPlaying == false) player?.start()
            return
        }
        stopBgm()
        try {
            val fd = app.assets.openFd("sounds/$file")
            player = MediaPlayer().apply {
                setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                isLooping = true
                setVolume(volume, volume)
                prepare()
                if (bgmOn) start()
            }
            fd.close()
            currentBgm = file
        } catch (_: Exception) {
            player = null
            currentBgm = null
        }
    }

    fun stopBgm() {
        player?.let {
            try { it.stop() } catch (_: Exception) {}
            it.release()
        }
        player = null
        currentBgm = null
    }

    /** 앱이 화면 뒤로 가면 배경음을 잠시 멈춘다(홈 버튼, 다른 앱으로 전환). */
    fun pauseBgm() {
        try { if (player?.isPlaying == true) player?.pause() } catch (_: Exception) {}
    }

    /** 앱으로 돌아오면 배경음을 이어서 튼다(배경음 설정이 켜져 있을 때만). */
    fun resumeBgm() {
        try { if (bgmOn && player != null && player?.isPlaying == false) player?.start() } catch (_: Exception) {}
    }

    fun release() {
        stopBgm()
        pool?.release()
        pool = null
        sfxIds.clear()
        appContext = null
    }
}
