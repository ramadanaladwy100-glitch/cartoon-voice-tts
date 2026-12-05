package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import java.io.File
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Thrown with a plain Arabic message the user can act on. */
class DeviceTtsException(message: String) : Exception(message)

/** Free offline fallback: Android's own text-to-speech, written to a WAV file. */
object DeviceTts {

    const val LABEL = "صوت التليفون"

    private const val NO_VOICE_MSG =
        "مفيش صوت عربي متسطّب على التليفون. افتح إعدادات التليفون > اللغة > إخراج تحويل النص إلى كلام " +
            "(Text-to-speech)، وحمّل الصوت العربي (بيانات الصوت)، وبعدين جرّب تاني."

    private fun cleanText(t: String): String =
        t.replace(Regex("\\[[^\\]]*\\]"), " ").replace(Regex("\\s+"), " ").trim()

    suspend fun synthesizeToWav(context: Context, text: String, speedRate: Float = 1f): File {
        val spoken = cleanText(text)
        if (spoken.isEmpty()) throw DeviceTtsException("مفيش نص يتقرا.")
        val out = File(context.cacheDir, "device_tts_${System.currentTimeMillis()}.wav")
        return withTimeout(60_000L) {
            suspendCancellableCoroutine<File> { cont ->
                var tts: TextToSpeech? = null
                var finished = false
                fun done(block: () -> Unit) {
                    if (finished) return
                    finished = true
                    block()
                }
                tts = TextToSpeech(context.applicationContext) { status ->
                    val engine = tts
                    if (status != TextToSpeech.SUCCESS || engine == null) {
                        done {
                            try { engine?.shutdown() } catch (_: Throwable) {}
                            cont.resumeWithException(DeviceTtsException("محرك الكلام بتاع التليفون مش شغال. شوف إعدادات Text-to-speech في التليفون."))
                        }
                        return@TextToSpeech
                    }
                    val candidates = listOf(Locale("ar", "EG"), Locale("ar"), Locale("ar", "SA"))
                    val chosen = candidates.firstOrNull {
                        val r = engine.isLanguageAvailable(it)
                        r == TextToSpeech.LANG_AVAILABLE || r == TextToSpeech.LANG_COUNTRY_AVAILABLE || r == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
                    }
                    if (chosen == null) {
                        done {
                            try { engine.shutdown() } catch (_: Throwable) {}
                            cont.resumeWithException(DeviceTtsException(NO_VOICE_MSG))
                        }
                        return@TextToSpeech
                    }
                    engine.language = chosen
                    engine.setSpeechRate(speedRate.coerceIn(0.5f, 2f))
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {}
                        override fun onDone(utteranceId: String?) {
                            done {
                                try { engine.shutdown() } catch (_: Throwable) {}
                                if (out.exists() && out.length() > 44) cont.resume(out)
                                else cont.resumeWithException(DeviceTtsException("صوت التليفون مطلعش ملف. جرّب تاني."))
                            }
                        }
                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            done {
                                try { engine.shutdown() } catch (_: Throwable) {}
                                cont.resumeWithException(DeviceTtsException(NO_VOICE_MSG))
                            }
                        }
                    })
                    val r = engine.synthesizeToFile(spoken.take(3900), null, out, "cv_fallback")
                    if (r != TextToSpeech.SUCCESS) {
                        done {
                            try { engine.shutdown() } catch (_: Throwable) {}
                            cont.resumeWithException(DeviceTtsException(NO_VOICE_MSG))
                        }
                    }
                }
                cont.invokeOnCancellation { try { tts?.shutdown() } catch (_: Throwable) {} }
            }
        }
    }
}
