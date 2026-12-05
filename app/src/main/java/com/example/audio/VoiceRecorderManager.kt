package com.example.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

class VoiceRecorderManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var audioRecord: AudioRecord? = null
    private var recordJob: Job? = null
    private var timerJob: Job? = null
    private val pcmStream = ByteArrayOutputStream()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0)
    val elapsedSeconds: StateFlow<Int> = _elapsedSeconds.asStateFlow()

    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude.asStateFlow()

    private val sampleRate = 16000

    @SuppressLint("MissingPermission")
    fun startRecording(onAutoStop: ((File) -> Unit)? = null, outputFile: File) {
        if (_isRecording.value) return
        val minBufSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            minBufSize * 2
        )
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            throw IllegalStateException("تعذّر تهيئة الميكروفون للتسجيل.")
        }

        pcmStream.reset()
        audioRecord = recorder
        recorder.startRecording()
        _isRecording.value = true
        _elapsedSeconds.value = 0
        _amplitude.value = 0f

        recordJob = scope.launch {
            val shortBuffer = ShortArray(minBufSize / 2)
            while (isActive && _isRecording.value) {
                val read = recorder.read(shortBuffer, 0, shortBuffer.size)
                if (read > 0) {
                    var peak = 0
                    val byteBuffer = ByteBuffer.allocate(read * 2).order(ByteOrder.LITTLE_ENDIAN)
                    for (i in 0 until read) {
                        val s = shortBuffer[i]
                        byteBuffer.putShort(s)
                        val a = abs(s.toInt())
                        if (a > peak) peak = a
                    }
                    synchronized(pcmStream) {
                        pcmStream.write(byteBuffer.array())
                    }
                    _amplitude.value = (peak / 20000f).coerceIn(0.05f, 1.0f)
                }
            }
        }

        timerJob = scope.launch {
            while (isActive && _isRecording.value) {
                delay(1000L)
                val nextSec = _elapsedSeconds.value + 1
                _elapsedSeconds.value = nextSec
                if (nextSec >= 15) {
                    val saved = stopAndSave(outputFile)
                    if (saved != null) {
                        onAutoStop?.invoke(saved)
                    }
                    break
                }
            }
        }
    }

    fun stopAndSave(outputFile: File): File? {
        if (!_isRecording.value) return null
        _isRecording.value = false
        _amplitude.value = 0f

        timerJob?.cancel()
        recordJob?.cancel()

        try {
            audioRecord?.stop()
        } catch (_: Exception) {
        }
        try {
            audioRecord?.release()
        } catch (_: Exception) {
        }
        audioRecord = null

        val rawPcm = synchronized(pcmStream) { pcmStream.toByteArray() }
        if (rawPcm.size < 3200) {
            return null
        }

        outputFile.parentFile?.mkdirs()
        val wavBytes = WavAudioHelper.wrapPcm16MonoAsWav(rawPcm, sampleRate)
        outputFile.writeBytes(wavBytes)
        return outputFile
    }

    fun release() {
        _isRecording.value = false
        timerJob?.cancel()
        recordJob?.cancel()
        try {
            audioRecord?.release()
        } catch (_: Exception) {
        }
        audioRecord = null
    }
}
