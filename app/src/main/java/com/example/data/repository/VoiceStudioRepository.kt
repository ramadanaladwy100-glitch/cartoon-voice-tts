package com.example.data.repository

import android.content.Context
import com.example.audio.DeviceTts
import com.example.audio.WavAudioHelper
import com.example.data.ai.MasryAiService
import com.example.data.local.AppDao
import com.example.data.local.ClonedVoiceEntity
import com.example.data.local.GeneratedClipEntity
import com.example.domain.model.VoiceCharacter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import kotlinx.coroutines.CancellationException

class VoiceStudioRepository(
    private val context: Context,
    private val dao: AppDao,
    private val aiService: MasryAiService = MasryAiService()
) {

    /** Set after each synthesizeAndSaveClip: a short Arabic note when the phone voice was used instead. */
    @Volatile
    var lastFallbackNote: String? = null
        private set

    val clonedVoices: Flow<List<ClonedVoiceEntity>> = dao.observeClonedVoices()
    val generatedClips: Flow<List<GeneratedClipEntity>> = dao.observeGeneratedClips()

    private val generatedDir: File by lazy {
        File(context.filesDir, "generated_audio").apply { mkdirs() }
    }

    private val samplesCacheDir: File by lazy {
        File(context.cacheDir, "voice_samples").apply { mkdirs() }
    }

    private val clonedSamplesDir: File by lazy {
        File(context.filesDir, "cloned_samples").apply { mkdirs() }
    }

    fun newClonedRecordingFile(): File =
        File(clonedSamplesDir, "clone_sample_${System.currentTimeMillis()}.wav")

    suspend fun autoDiacritizeCairo(text: String, includeActingTags: Boolean): String =
        aiService.autoDiacritizeCairo(text, includeActingTags)

    suspend fun convertToCairoDialect(text: String, includeActingTags: Boolean): String =
        aiService.convertToCairoDialect(text, includeActingTags)

    suspend fun synthesizeAndSaveClip(
        rawText: String,
        spokenText: String,
        voice: VoiceCharacter,
        pitch: Float,
        speed: Float
    ): GeneratedClipEntity = withContext(Dispatchers.IO) {
        lastFallbackNote = null
        var usedDevice = false
        var usedBackupModel = false
        val wavBytes = try {
            val r = aiService.synthesizeWithBackups(spokenText, voice)
            usedBackupModel = r.usedBackup
            if (r.usedBackup) lastFallbackNote = "حصة الموديل الأول خلصت، اتولّد الصوت بموديل كرتون بديل (قد يختلف الأداء شوية)."
            r.wav
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = (e.message ?: "") + " " + e.javaClass.simpleName
            val quota = msg.contains("quota", true) || msg.contains("429") || msg.contains("RESOURCE_EXHAUSTED", true)
            val deviceFile = DeviceTts.synthesizeToWav(context, spokenText, speed)
            val bytes = deviceFile.readBytes()
            runCatching { deviceFile.delete() }
            usedDevice = true
            lastFallbackNote = if (quota) "خلصت حصة أصوات كرتون النهاردة، بنستخدم صوت التليفون."
            else "مقدرناش نوصل لأصوات كرتون (تأكد من النت)، بنستخدم صوت التليفون."
            bytes
        }
        val file = File(generatedDir, "clip_${System.currentTimeMillis()}.wav")
        file.writeBytes(wavBytes)
        val durationMs = WavAudioHelper.estimateWavDurationMs(wavBytes)

        val entity = GeneratedClipEntity(
            rawText = rawText,
            spokenText = spokenText,
            voiceId = voice.id,
            voiceNameAr = if (usedDevice) DeviceTts.LABEL else if (usedBackupModel) voice.nameAr + " (موديل بديل)" else voice.nameAr,
            wavFilePath = file.absolutePath,
            durationMs = durationMs,
            pitch = pitch,
            speed = speed
        )
        val insertedId = dao.insertGeneratedClip(entity)
        entity.copy(id = insertedId)
    }

    suspend fun getOrCreateVoiceSampleFile(voice: VoiceCharacter): File = withContext(Dispatchers.IO) {
        val cachedFile = File(samplesCacheDir, "sample_${voice.id}.wav")
        if (cachedFile.exists() && cachedFile.length() > 44L) {
            return@withContext cachedFile
        }
        val wavBytes = aiService.synthesizeCairoSpeech(voice.samplePhraseCairoAr, voice)
        cachedFile.writeBytes(wavBytes)
        cachedFile
    }

    suspend fun cloneVoiceFromRecording(
        voiceNameAr: String,
        recordedWavFile: File
    ): ClonedVoiceEntity = withContext(Dispatchers.IO) {
        val wavBytes = recordedWavFile.readBytes()
        val analysis = aiService.analyzeVoiceForCloning(wavBytes)

        // Invalidate any stale sample cache for cloned voice slots
        val entity = ClonedVoiceEntity(
            nameAr = voiceNameAr.trim(),
            baseGeminiVoice = analysis.recommendedBaseVoice,
            pitchFactor = analysis.estimatedPitchFactor,
            speedFactor = analysis.estimatedSpeedFactor,
            toneDescriptionAr = analysis.toneDescriptionAr,
            audioProfilePrompt = analysis.audioProfilePrompt,
            directorsNotesPrompt = analysis.directorsNotesPrompt,
            sampleWavPath = recordedWavFile.absolutePath
        )
        val id = dao.insertClonedVoice(entity)
        entity.copy(id = id)
    }

    suspend fun deleteClip(clip: GeneratedClipEntity) = withContext(Dispatchers.IO) {
        runCatching { File(clip.wavFilePath).delete() }
        dao.deleteGeneratedClip(clip.id)
    }

    suspend fun deleteClonedVoice(clonedVoiceId: Long, samplePath: String) = withContext(Dispatchers.IO) {
        runCatching { File(samplePath).delete() }
        File(samplesCacheDir, "sample_cloned_$clonedVoiceId.wav").let {
            if (it.exists()) it.delete()
        }
        dao.deleteClonedVoice(clonedVoiceId)
    }
}
