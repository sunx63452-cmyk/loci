package app.loci.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import app.loci.model.Lang
import java.util.Locale

/**
 * Reads words aloud with the system text-to-speech engine. When no engine or no voice for the
 * language is installed, [speak] returns false and nothing else happens.
 */
class Speaker(context: Context) {
    private var ready = false
    private val tts: TextToSpeech? =
        try {
            TextToSpeech(context) { status -> ready = status == TextToSpeech.SUCCESS }
        } catch (e: RuntimeException) {
            Log.w(TAG, "Text-to-speech is not available", e)
            null
        }

    fun speak(text: String, lang: Lang): Boolean {
        val engine = tts ?: return false
        if (!ready) return false
        val result = engine.setLanguage(localeOf(lang))
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            Log.i(TAG, "No voice for $lang")
            return false
        }
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "loci-${text.hashCode()}")
        return true
    }

    fun shutdown() {
        tts?.shutdown()
    }

    private fun localeOf(lang: Lang): Locale =
        when (lang) {
            Lang.FR -> Locale.FRANCE
            Lang.EN -> Locale.US
            Lang.ZH -> Locale.SIMPLIFIED_CHINESE
        }

    private companion object {
        const val TAG = "LociSpeaker"
    }
}
