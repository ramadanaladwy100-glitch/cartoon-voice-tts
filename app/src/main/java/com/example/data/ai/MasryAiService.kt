package com.example.data.ai

import android.util.Log
import com.example.audio.WavAudioHelper
import com.example.domain.model.VoiceCharacter
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "MasryAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val TTS_TIMEOUT_MS = 45_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private val AVAILABLE_GEMINI_VOICES = listOf(
    "Puck", "Charon", "Kore", "Fenrir", "Aoede", "Leda", "Orus", "Zephyr"
)

data class ClonedVoiceAnalysis(
    val recommendedBaseVoice: String,
    val estimatedPitchFactor: Float,
    val estimatedSpeedFactor: Float,
    val toneDescriptionAr: String,
    val audioProfilePrompt: String,
    val directorsNotesPrompt: String
)

class MasryAiService {

    private val editorSystemInstruction = content {
        text(
            """
            أنت خبير لغوي ومخرج دبلجة متخصص في اللغة العربية العامية المصرية القاهروية (لهجة القاهرة).
            مهمتك مساعدة محرر النصوص الذكي لتحضير الجمل لمحرك تحويل النص إلى كلام (TTS) بحيث ينطقها بدقة شديدة ولهجة قاهروية طبيعية 100%.
            القواعد الصارمة:
            1. التزم بالعامية المصرية القاهروية الأصيلة في التشكيل والصياغة (مثال: إِزَّيَّكْ، عَامِلْ إِيهِ، عَشَانْ، مِشْ، كِدَه، النَّهَارْدَه، الْحَمْدُ لِلَّهِ).
            2. ضع التشكيل الكامل (الفتحة، الكسرة، الضمة، السكون، الشدة، التنوين) بدقة على الحروف لضمان عدم التباس النطق في محرك الصوت.
            3. لا تضف أي مقدمات أو شروحات أو علامات تنصيص أو تنسيق Markdown — أعد النص المطلوب فقط جاهزاً للنطق.
            """.trimIndent()
        )
    }

    private fun createEditorModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = editorSystemInstruction,
            generationConfig = generationConfig {
                temperature = 0.35f
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryEditorModel by lazy {
        createEditorModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackEditorModel by lazy {
        createEditorModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val cloneAnalysisSchema = Schema.obj(
        properties = mapOf(
            "recommendedBaseVoice" to Schema.enumeration(
                values = AVAILABLE_GEMINI_VOICES,
                description = "Closest neural base voice matching the speaker's gender, brightness, and vocal timbre"
            ),
            "estimatedPitchFactor" to Schema.double(
                description = "Recommended pitch multiplier between 0.78 and 1.32 relative to neutral 1.0"
            ),
            "estimatedSpeedFactor" to Schema.double(
                description = "Recommended speaking pace multiplier between 0.85 and 1.25 relative to neutral 1.0"
            ),
            "toneDescriptionAr" to Schema.string(
                description = "Short natural Arabic description of the speaker's voice timbre and energy (e.g., صوت دافئ وواضح بإيقاع سريع)"
            ),
            "audioProfilePrompt" to Schema.string(
                description = "Detailed English vocal persona description capturing timbre, warmth, nasal/chest resonance, age, and energy for TTS cloning"
            ),
            "directorsNotesPrompt" to Schema.string(
                description = "English director's notes instructing the TTS actor to mirror the speaker's cadence, pauses, and Cairo Egyptian pronunciation"
            )
        )
    )

    private fun createCloneAnalyzerModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = cloneAnalysisSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryCloneModel by lazy {
        createCloneAnalyzerModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackCloneModel by lazy {
        createCloneAnalyzerModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun autoDiacritizeCairo(
        inputText: String,
        includeActingTags: Boolean
    ): String {
        val actingInstruction = if (includeActingTags) {
            "يمكنك إضافة وسوم أداء صوتي إنجليزية بين أقواس مربعة مثل [laughs] أو [excited] أو [gasp] أو [pause] في المواضع المناسبة لإضفاء روح كرتونية مرحة، مع الإبقاء على النص بالعامية المصرية المشكّلة."
        } else {
            "لا تضف أي وسوم إنجليزية أو رموز إضافية، أعد النص العربي المشكّل فقط."
        }

        val prompt = """
            قم بضبط التشكيل الكامل والدقيق للنص التالي بحيث ينطقه محرك الكلام باللهجة العربية المصرية القاهروية بشكل سليم وطبيعي تماماً (لا تحوّل الكلمات العامية إلى فصحى، بل شكّلها كما تُنطق في القاهرة).
            $actingInstruction

            النص:
            $inputText
        """.trimIndent()

        return runWithFallback(primaryEditorModel, fallbackEditorModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString().trim()
        }
    }

    suspend fun convertToCairoDialect(
        inputText: String,
        includeActingTags: Boolean
    ): String {
        val actingInstruction = if (includeActingTags) {
            "يمكنك إضافة وسم أو اثنين مثل [laughs] أو [excited] أو [pause] إذا ناسبا المعنى."
        } else {
            "بدون أي وسوم إنجليزية بين أقواس."
        }

        val prompt = """
            حوّل النص التالي إلى اللهجة المصرية القاهروية الطبيعية وخفيفة الظل (مثل كلام أهل القاهرة اليومي أو الدبلجة الكرتونية المصرية)، مع ضبط التشكيل الكامل على كل الكلمات لتكون جاهزة للنطق الفوري.
            $actingInstruction

            النص الأصلي:
            $inputText
        """.trimIndent()

        return runWithFallback(primaryEditorModel, fallbackEditorModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString().trim()
        }
    }

    suspend fun analyzeVoiceForCloning(wavBytes: ByteArray): ClonedVoiceAnalysis {
        if (wavBytes.size > 18 * 1024 * 1024) {
            throw IllegalArgumentException("حجم التسجيل الصوتي كبير جداً. يرجى تسجيل عينة أقصر من 15 ثانية.")
        }

        val requestContent = content {
            inlineData(wavBytes, "audio/wav")
            text(
                """
                Listen carefully to this Egyptian Arabic voice sample. Analyze the speaker's vocal pitch, timbre, chest/head resonance, speed, warmth, and Cairo dialect rhythm so a TTS voice actor can imitate this speaker's voice style.
                Choose the closest prebuilt Gemini TTS voice from: Puck, Charon, Kore, Fenrir, Aoede, Leda, Orus, Zephyr.
                Return accurate JSON matching the schema.
                """.trimIndent()
            )
        }

        val jsonString = runWithFallback(primaryCloneModel, fallbackCloneModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(requestContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("تعذّر تحليل عينة الصوت. حاول التسجيل مرة أخرى في مكان هادئ.")
        }

        val json = JSONObject(jsonString)
        val baseVoice = json.optString("recommendedBaseVoice", "Puck")
            .takeIf { it in AVAILABLE_GEMINI_VOICES } ?: "Puck"
        val pitch = json.optDouble("estimatedPitchFactor", 1.0).toFloat().coerceIn(0.78f, 1.32f)
        val speed = json.optDouble("estimatedSpeedFactor", 1.0).toFloat().coerceIn(0.85f, 1.25f)
        val toneAr = json.optString("toneDescriptionAr", "صوت قاهري واضح ومتزن")
        val profilePrompt = json.optString(
            "audioProfilePrompt",
            "Natural Egyptian speaker from Cairo with expressive warmth and clear articulation."
        )
        val directorsPrompt = json.optString(
            "directorsNotesPrompt",
            "Speak in natural Cairo Egyptian Arabic matching the speaker's calm yet lively cadence."
        )

        return ClonedVoiceAnalysis(
            recommendedBaseVoice = baseVoice,
            estimatedPitchFactor = pitch,
            estimatedSpeedFactor = speed,
            toneDescriptionAr = toneAr,
            audioProfilePrompt = profilePrompt,
            directorsNotesPrompt = directorsPrompt
        )
    }

    /** Models tried in order. The first keeps the character director prompt; the 3.8 ones read plain text. */
    data class TtsAttempt(val model: String, val plainTranscript: Boolean, val timeoutMs: Long)

    val ttsChain = listOf(
        TtsAttempt("gemini-3.1-flash-tts-preview", false, TTS_TIMEOUT_MS),
        TtsAttempt("gemini-3.8-flash-tts", true, 40_000L),
        TtsAttempt("gemini-3.8-flash-lite-tts", true, 30_000L)
    )

    class TtsResult(val wav: ByteArray, val model: String, val usedBackup: Boolean)

    /** Tries each cloud model in turn; throws the first error if all fail. */
    suspend fun synthesizeWithBackups(textToSpeak: String, voice: VoiceCharacter): TtsResult {
        var firstError: Throwable? = null
        for ((i, attempt) in ttsChain.withIndex()) {
            try {
                val wav = synthesizeCairoSpeech(textToSpeak, voice, attempt)
                return TtsResult(wav, attempt.model, i > 0)
            } catch (e: kotlinx.coroutines.CancellationException) {
                if (e is kotlinx.coroutines.TimeoutCancellationException) { if (firstError == null) firstError = e } else throw e
            } catch (e: Exception) {
                if (firstError == null) firstError = e
            }
        }
        throw firstError ?: IllegalStateException("تعذّر توليد الصوت.")
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun synthesizeCairoSpeech(
        textToSpeak: String,
        voice: VoiceCharacter,
        attempt: TtsAttempt = ttsChain.first()
    ): ByteArray = withContext(Dispatchers.IO) {
        val ttsModel = Firebase.ai.generativeModel(
            modelName = attempt.model,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(Voice(voice.geminiVoiceName))
            }
        )

        val directorPrompt = if (attempt.plainTranscript) textToSpeak.trim() else buildString {
            appendLine("# AUDIO PROFILE:")
            appendLine("Character: ${voice.nameAr}")
            appendLine("Characteristics: ${voice.audioProfilePrompt}")
            appendLine()
            appendLine("### DIRECTOR'S NOTES:")
            appendLine("- Language & Dialect: Authentic Cairo Egyptian Colloquial Arabic (العامية المصرية القاهروية). Pronounce the Arabic letter ج as a hard 'g' (جيم مصرية قاهرية) where natural in Egyptian Arabic, respect all Arabic diacritics (تشكيل), and keep natural Egyptian Cairo intonation and melody.")
            appendLine("- Performance Style: ${voice.directorsNotesPrompt}")
            appendLine("- Strict Rule: Read ONLY the exact text inside TRANSCRIPT verbatim. Do not speak any headers or notes.")
            appendLine()
            appendLine("### TRANSCRIPT:")
            append(textToSpeak.trim())
        }

        val response = withTimeout(attempt.timeoutMs) {
            ttsModel.generateContent(directorPrompt)
        }

        val audioPart = response.candidates
            .firstOrNull()
            ?.content
            ?.parts
            ?.filterIsInstance<InlineDataPart>()
            ?.firstOrNull { it.mimeType.startsWith("audio/", ignoreCase = true) }
            ?: throw IllegalStateException("لم يُرجِع محرك الصوت ملفاً صوتياً. تأكد من النص وحاول مرة أخرى.")

        WavAudioHelper.normalizeToWav(audioPart.inlineData, audioPart.mimeType)
    }
}
