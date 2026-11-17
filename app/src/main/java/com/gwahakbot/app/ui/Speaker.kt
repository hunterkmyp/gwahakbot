package com.gwahakbot.app.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

// 읽어 주기: 안드로이드 기본 TTS(한국어, 인터넷 없이)를 쓴다. 마스코트마다 높낮이·빠르기가 다르다.
// 기기에 한국어 음성이 없으면 isReady가 false로 남고, speak는 아무것도 하지 않고 false를 돌려준다.
class Speaker(context: Context) {

    private var tts: TextToSpeech? = null

    @Volatile
    var isReady: Boolean = false
        private set

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // 영어 등 번역 모드에서는 영어 음성으로 읽는다(글자도 번역해서 넘긴다).
                val result = tts?.setLanguage(if (L.active) Locale.US else Locale.KOREAN)
                isReady = result != null &&
                    result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
    }

    /** 읽기를 시작한다. 읽을 수 없는 기기면 false. */
    fun speak(text: String, pitch: Float, speed: Float): Boolean {
        val engine = tts
        if (!isReady || engine == null) return false
        engine.setPitch(pitch)
        engine.setSpeechRate(speed)
        engine.speak(L.t(text), TextToSpeech.QUEUE_FLUSH, null, "gwahakbot_question")
        return true
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
