package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlayerManager
import com.example.audio.PlaybackStatus
import com.example.audio.VoiceRecorderManager
import com.example.audio.WavAudioHelper
import com.example.data.catalog.VoiceCatalog
import com.example.data.local.AppDatabase
import com.example.data.local.ClonedVoiceEntity
import com.example.data.local.GeneratedClipEntity
import com.example.data.repository.VoiceStudioRepository
import com.example.domain.model.VoiceCharacter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

private const val TAG = "MainViewModel"

data class StudioUiState(
    val editorText: String = "إِزَّيَّكُمْ يَا أَصْحَابِي! النَّهَارْدَه هَنَعْمِلْ أَحْلَى حَلْقَة بِالْعَامِّيَّةِ الْمِصْرِيَّةِ فِي الْقَاهِرَة!",
    val previousEditorText: String? = null,
    val includeActingTags: Boolean = true,
    val selectedVoiceId: String = VoiceCatalog.builtInVoices.first().id,
    val pitchOverride: Float = VoiceCatalog.builtInVoices.first().defaultPitch,
    val speedOverride: Float = VoiceCatalog.builtInVoices.first().defaultSpeed,
    val isDiacritizing: Boolean = false,
    val isConvertingDialect: Boolean = false,
    val isSynthesizing: Boolean = false,
    val loadingSampleVoiceId: String? = null,
    val lastGeneratedClip: GeneratedClipEntity? = null,
    val lastWaveformBars: List<Float> = emptyList(),
    val cloneVoiceName: String = "",
    val selectedClonePromptIndex: Int = 0,
    val recordedCloneFile: File? = null,
    val isAnalyzingClone: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
)

class MainViewModel(
    private val repository: VoiceStudioRepository,
    private val playerManager: AudioPlayerManager,
    private val recorderManager: VoiceRecorderManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    val clonedVoices: StateFlow<List<ClonedVoiceEntity>> = repository.clonedVoices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVoices: StateFlow<List<VoiceCharacter>> = repository.clonedVoices
        .map { VoiceCatalog.getAllVoices(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VoiceCatalog.builtInVoices)

    val savedClips: StateFlow<List<GeneratedClipEntity>> = repository.generatedClips
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playbackStatus: StateFlow<PlaybackStatus> = playerManager.status
    val isRecording: StateFlow<Boolean> = recorderManager.isRecording
    val recordingSeconds: StateFlow<Int> = recorderManager.elapsedSeconds
    val recordingAmplitude: StateFlow<Float> = recorderManager.amplitude

    val cloneReadingPrompts: List<String> = listOf(
        "أَهْلًا بِيكُمْ يَا جَمَاعَة، أَنَا بِسَجِّلْ عَيِّنَة صَوْتِي عَشَانْ أَجَرَّبْ اسْتِنْسَاخَ الصَّوْتِ بِاللَّهْجَةِ الْمِصْرِيَّةِ الْقَاهِرِيَّةِ!",
        "صَبَاحُ الْفُلِّ عَلَى كُلِّ حَبَايِبْنَا فِي مِصْرَ، النَّهَارْدَه يَوْمٌ جَمِيلٌ وَالدُّنْيَا رَابِيعْ وَالْجَوِّ بَدِيعْ!",
        "يَا عَمْ اسْمَعْ مِنِّي، مَفِيشْ أَحْلَى مِنْ كُوبَايَة شَايْ بِالنَّعْنَاعْ عَلَى النِّيلْ بَعْدَ الضُّهْرِ!"
    )

    fun updateEditorText(newText: String) {
        _uiState.update { it.copy(editorText = newText) }
    }

    fun applyStarterPhrase(phrase: String) {
        _uiState.update {
            it.copy(
                previousEditorText = it.editorText,
                editorText = phrase
            )
        }
    }

    fun undoEditorText() {
        _uiState.update { state ->
            val prev = state.previousEditorText ?: return@update state
            state.copy(editorText = prev, previousEditorText = null)
        }
    }

    fun clearEditorText() {
        _uiState.update { state ->
            state.copy(previousEditorText = state.editorText, editorText = "")
        }
    }

    fun toggleActingTags(enabled: Boolean) {
        _uiState.update { it.copy(includeActingTags = enabled) }
    }

    fun selectVoice(voice: VoiceCharacter) {
        _uiState.update {
            it.copy(
                selectedVoiceId = voice.id,
                pitchOverride = voice.defaultPitch,
                speedOverride = voice.defaultSpeed
            )
        }
    }

    fun updatePitch(pitch: Float) {
        _uiState.update { it.copy(pitchOverride = pitch) }
    }

    fun updateSpeed(speed: Float) {
        _uiState.update { it.copy(speedOverride = speed) }
    }

    fun resetVoiceTuning() {
        val currentVoice = getSelectedVoice()
        _uiState.update {
            it.copy(
                pitchOverride = currentVoice.defaultPitch,
                speedOverride = currentVoice.defaultSpeed
            )
        }
    }

    fun getSelectedVoice(): VoiceCharacter {
        val voices = allVoices.value
        return voices.firstOrNull { it.id == _uiState.value.selectedVoiceId } ?: voices.first()
    }

    fun autoDiacritizeText() {
        val text = _uiState.value.editorText.trim()
        if (text.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "اكتب نصاً أولاً ليتم ضبط تشكيله بالعامية المصرية.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isDiacritizing = true, errorMessage = null) }
            try {
                val diacritized = repository.autoDiacritizeCairo(
                    text = text,
                    includeActingTags = _uiState.value.includeActingTags
                )
                if (diacritized.isNotBlank()) {
                    _uiState.update {
                        it.copy(
                            previousEditorText = it.editorText,
                            editorText = diacritized,
                            isDiacritizing = false,
                            feedbackMessage = "تم ضبط التشكيل القاهري بنجاح لنطق دقيق!"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isDiacritizing = false,
                            errorMessage = "لم يرجع المحرر نصاً مشكلاً. حاول مرة أخرى."
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Diacritization timed out", e)
                _uiState.update {
                    it.copy(isDiacritizing = false, errorMessage = "انتهت مهلة الاتصال بالذكاء الاصطناعي. حاول مجدداً.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Diacritization failed", e)
                _uiState.update {
                    it.copy(
                        isDiacritizing = false,
                        errorMessage = e.localizedMessage ?: "تعذّر ضبط التشكيل."
                    )
                }
            }
        }
    }

    fun convertTextToCairoDialect() {
        val text = _uiState.value.editorText.trim()
        if (text.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "اكتب جملة لتحويلها إلى العامية المصرية القاهروية.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isConvertingDialect = true, errorMessage = null) }
            try {
                val converted = repository.convertToCairoDialect(
                    text = text,
                    includeActingTags = _uiState.value.includeActingTags
                )
                if (converted.isNotBlank()) {
                    _uiState.update {
                        it.copy(
                            previousEditorText = it.editorText,
                            editorText = converted,
                            isConvertingDialect = false,
                            feedbackMessage = "تم تحويل النص إلى عامية القاهرة مع التشكيل!"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(isConvertingDialect = false, errorMessage = "تعذّر تحويل النص.")
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Dialect conversion timed out", e)
                _uiState.update {
                    it.copy(isConvertingDialect = false, errorMessage = "انتهت مهلة التحويل. حاول مرة أخرى.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Dialect conversion failed", e)
                _uiState.update {
                    it.copy(
                        isConvertingDialect = false,
                        errorMessage = e.localizedMessage ?: "تعذّر التحويل للعامية المصرية."
                    )
                }
            }
        }
    }

    fun generateSpeech() {
        val text = _uiState.value.editorText.trim()
        if (text.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "يرجى كتابة النص المراد تحويله إلى كلام أولاً.") }
            return
        }
        val voice = getSelectedVoice()
        val pitch = _uiState.value.pitchOverride
        val speed = _uiState.value.speedOverride

        viewModelScope.launch {
            _uiState.update { it.copy(isSynthesizing = true, errorMessage = null) }
            try {
                val clip = repository.synthesizeAndSaveClip(
                    rawText = text,
                    spokenText = text,
                    voice = voice,
                    pitch = pitch,
                    speed = speed
                )
                val wavBytes = File(clip.wavFilePath).readBytes()
                val bars = WavAudioHelper.extractWaveformBars(wavBytes)

                _uiState.update {
                    it.copy(
                        isSynthesizing = false,
                        lastGeneratedClip = clip,
                        lastWaveformBars = bars,
                        feedbackMessage = repository.lastFallbackNote?.let { n -> if (n.contains("التليفون")) "$n (الصوت ده: ${com.example.audio.DeviceTts.LABEL})" else n } ?: "تم توليد الصوت بشخصية ${voice.nameAr}!"
                    )
                }

                playerManager.playFile(
                    key = "clip_${clip.id}",
                    filePath = clip.wavFilePath,
                    pitch = clip.pitch,
                    speed = clip.speed,
                    onError = { msg -> _uiState.update { it.copy(errorMessage = msg) } }
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "TTS timed out", e)
                _uiState.update {
                    it.copy(isSynthesizing = false, errorMessage = "استغرق توليد الصوت وقتاً طويلاً. حاول بنص أقصر.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "TTS failed", e)
                _uiState.update {
                    it.copy(
                        isSynthesizing = false,
                        errorMessage = e.localizedMessage ?: "تعذّر توليد الكلام. تأكد من الاتصال بالإنترنت."
                    )
                }
            }
        }
    }

    fun togglePlayVoiceSample(voice: VoiceCharacter) {
        val sampleKey = "sample_${voice.id}"
        if (playbackStatus.value.activeKey == sampleKey && playbackStatus.value.isPlaying) {
            playerManager.stop()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(loadingSampleVoiceId = voice.id, errorMessage = null) }
            try {
                val sampleFile = repository.getOrCreateVoiceSampleFile(voice)
                _uiState.update { it.copy(loadingSampleVoiceId = null) }
                playerManager.playFile(
                    key = sampleKey,
                    filePath = sampleFile.absolutePath,
                    pitch = voice.defaultPitch,
                    speed = voice.defaultSpeed,
                    onError = { msg -> _uiState.update { it.copy(errorMessage = msg) } }
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Sample preview timed out", e)
                _uiState.update {
                    it.copy(loadingSampleVoiceId = null, errorMessage = "انتهت مهلة تحميل العينة الصوتية.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Sample preview failed", e)
                _uiState.update {
                    it.copy(
                        loadingSampleVoiceId = null,
                        errorMessage = e.localizedMessage ?: "تعذّر تشغيل العينة الصوتية."
                    )
                }
            }
        }
    }

    fun togglePlayClip(clip: GeneratedClipEntity) {
        playerManager.playFile(
            key = "clip_${clip.id}",
            filePath = clip.wavFilePath,
            pitch = clip.pitch,
            speed = clip.speed,
            onError = { msg -> _uiState.update { it.copy(errorMessage = msg) } }
        )
    }

    fun deleteClip(clip: GeneratedClipEntity) {
        viewModelScope.launch {
            if (playbackStatus.value.activeKey == "clip_${clip.id}") {
                playerManager.stop()
            }
            repository.deleteClip(clip)
            _uiState.update { state ->
                if (state.lastGeneratedClip?.id == clip.id) {
                    state.copy(lastGeneratedClip = null, lastWaveformBars = emptyList())
                } else state
            }
        }
    }

    fun loadClipIntoEditor(clip: GeneratedClipEntity) {
        val matchingVoice = allVoices.value.firstOrNull { it.id == clip.voiceId }
        _uiState.update {
            it.copy(
                previousEditorText = it.editorText,
                editorText = clip.rawText,
                selectedVoiceId = matchingVoice?.id ?: it.selectedVoiceId,
                pitchOverride = clip.pitch,
                speedOverride = clip.speed,
                feedbackMessage = "تم فتح النص في المحرر"
            )
        }
    }

    // --- Voice Cloning Studio ---

    fun updateCloneVoiceName(name: String) {
        _uiState.update { it.copy(cloneVoiceName = name) }
    }

    fun selectClonePrompt(index: Int) {
        _uiState.update { it.copy(selectedClonePromptIndex = index) }
    }

    fun startCloneRecording() {
        playerManager.stop()
        val targetFile = repository.newClonedRecordingFile()
        try {
            recorderManager.startRecording(
                outputFile = targetFile,
                onAutoStop = { savedFile ->
                    _uiState.update {
                        it.copy(
                            recordedCloneFile = savedFile,
                            feedbackMessage = "اكتمل تسجيل العينة (15 ثانية)! يمكنك الآن تحليلها واستنساخ الصوت."
                        )
                    }
                }
            )
            _uiState.update { it.copy(recordedCloneFile = targetFile, errorMessage = null) }
        } catch (e: Exception) {
            Log.e(TAG, "Recording failed", e)
            _uiState.update {
                it.copy(errorMessage = e.localizedMessage ?: "تعذّر بدء التسجيل الصوتي.")
            }
        }
    }

    fun stopCloneRecording() {
        val targetFile = _uiState.value.recordedCloneFile ?: repository.newClonedRecordingFile()
        val saved = recorderManager.stopAndSave(targetFile)
        if (saved == null) {
            _uiState.update {
                it.copy(
                    recordedCloneFile = null,
                    errorMessage = "التسجيل قصير جداً. سجّل لمدة 3 ثوانٍ على الأقل."
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    recordedCloneFile = saved,
                    feedbackMessage = "تم حفظ عينة التسجيل! اسمعها أو اضغط تحليل واستنساخ الصوت."
                )
            }
        }
    }

    fun playRecordedCloneSample() {
        val file = _uiState.value.recordedCloneFile ?: return
        if (!file.exists()) return
        playerManager.playFile(
            key = "clone_preview_raw",
            filePath = file.absolutePath,
            pitch = 1.0f,
            speed = 1.0f,
            onError = { msg -> _uiState.update { it.copy(errorMessage = msg) } }
        )
    }

    fun playSavedClonedOriginal(entity: ClonedVoiceEntity) {
        if (!File(entity.sampleWavPath).exists()) {
            _uiState.update { it.copy(errorMessage = "ملف التسجيل الأصلي غير موجود.") }
            return
        }
        playerManager.playFile(
            key = "cloned_orig_${entity.id}",
            filePath = entity.sampleWavPath,
            pitch = 1.0f,
            speed = 1.0f,
            onError = { msg -> _uiState.update { it.copy(errorMessage = msg) } }
        )
    }

    fun analyzeAndSaveClonedVoice(onSuccessSelect: () -> Unit = {}) {
        val name = _uiState.value.cloneVoiceName.trim().ifEmpty { "صوتي المستنسخ" }
        val file = _uiState.value.recordedCloneFile
        if (file == null || !file.exists() || file.length() <= 44L) {
            _uiState.update { it.copy(errorMessage = "يرجى تسجيل عينة صوتية أولاً قبل التحليل.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingClone = true, errorMessage = null) }
            try {
                val cloned = repository.cloneVoiceFromRecording(name, file)
                val voiceChar = with(VoiceCatalog) { cloned.toVoiceCharacter() }
                _uiState.update {
                    it.copy(
                        isAnalyzingClone = false,
                        cloneVoiceName = "",
                        recordedCloneFile = null,
                        selectedVoiceId = voiceChar.id,
                        pitchOverride = voiceChar.defaultPitch,
                        speedOverride = voiceChar.defaultSpeed,
                        feedbackMessage = "تم استنساخ صوت \"$name\" وحفظه! جاهز للاستخدام الآن."
                    )
                }
                onSuccessSelect()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Voice clone analysis timed out", e)
                _uiState.update {
                    it.copy(isAnalyzingClone = false, errorMessage = "انتهت مهلة تحليل الصوت. حاول مجدداً.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Voice clone analysis failed", e)
                _uiState.update {
                    it.copy(
                        isAnalyzingClone = false,
                        errorMessage = e.localizedMessage ?: "تعذّر تحليل الصوت المستنسخ."
                    )
                }
            }
        }
    }

    fun deleteClonedVoice(entity: ClonedVoiceEntity) {
        viewModelScope.launch {
            val clonedVoiceId = "cloned_${entity.id}"
            if (_uiState.value.selectedVoiceId == clonedVoiceId) {
                selectVoice(VoiceCatalog.builtInVoices.first())
            }
            repository.deleteClonedVoice(entity.id, entity.sampleWavPath)
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, feedbackMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        playerManager.release()
        recorderManager.release()
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val appContext = context.applicationContext
                    val db = AppDatabase.getInstance(appContext)
                    val repo = VoiceStudioRepository(appContext, db.appDao())
                    return MainViewModel(
                        repository = repo,
                        playerManager = AudioPlayerManager(),
                        recorderManager = VoiceRecorderManager()
                    ) as T
                }
            }
    }
}
