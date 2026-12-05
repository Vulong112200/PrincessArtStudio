package com.kidart.princess.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

/** Small persisted settings (see ADR-002). */
class Settings(context: Context) {
    private val p = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    var sound: Boolean
        get() = p.getBoolean("sound", true)
        set(v) = p.edit().putBoolean("sound", v).apply()
    var voice: Boolean
        get() = p.getBoolean("voice", true)
        set(v) = p.edit().putBoolean("voice", v).apply()
    var stars: Int
        get() = p.getInt("stars", 0)
        set(v) = p.edit().putInt("stars", v).apply()
}

/**
 * Reads bilingual labels aloud with the device's offline TTS: Vietnamese first, then English.
 * Language is switched between utterances because engines apply setLanguage globally.
 * If a voice is missing, that half is silently skipped — the label text is still shown.
 */
class Speaker(context: Context, private val settings: Settings) {
    private var ready = false
    private var pendingEn: String? = null
    private val vi = Locale("vi", "VN")
    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        ready = status == TextToSpeech.SUCCESS
    }

    init {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {}
            override fun onError(id: String?) {}
            override fun onDone(id: String?) {
                if (id == "vi") pendingEn?.let { pendingEn = null; say(Locale.US, it, "en") }
            }
        })
    }

    fun hasVietnamese(): Boolean = ready && tts.isLanguageAvailable(vi) >= TextToSpeech.LANG_AVAILABLE

    fun speak(viText: String?, enText: String?) {
        if (!ready || !settings.voice) return
        tts.stop()
        pendingEn = null
        if (!viText.isNullOrBlank() && hasVietnamese()) {
            pendingEn = enText
            say(vi, viText, "vi")
        } else if (!enText.isNullOrBlank()) {
            say(Locale.US, enText, "en")
        }
    }

    private fun say(locale: Locale, text: String, id: String) {
        tts.language = locale
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun shutdown() = tts.shutdown()
}

class AppServices(val settings: Settings, val speaker: Speaker, val sfx: Sfx)

val LocalServices = staticCompositionLocalOf<AppServices> { error("AppServices not provided") }
