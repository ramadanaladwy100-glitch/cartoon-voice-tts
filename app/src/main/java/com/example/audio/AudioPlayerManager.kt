package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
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

data class PlaybackStatus(
    val activeKey: String? = null,
    val isPlaying: Boolean = false,
    val progress: Float = 0f,
    val currentMs: Long = 0L,
    val durationMs: Long = 0L
)

class AudioPlayerManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _status = MutableStateFlow(PlaybackStatus())
    val status: StateFlow<PlaybackStatus> = _status.asStateFlow()

    fun playFile(
        key: String,
        filePath: String,
        pitch: Float = 1.0f,
        speed: Float = 1.0f,
        onError: (String) -> Unit = {}
    ) {
        if (_status.value.activeKey == key && _status.value.isPlaying) {
            stop()
            return
        }

        stop()

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(filePath)
                prepare()
                val safePitch = pitch.coerceIn(0.65f, 1.55f)
                val safeSpeed = speed.coerceIn(0.65f, 1.55f)
                playbackParams = PlaybackParams().setPitch(safePitch).setSpeed(safeSpeed)
                setOnCompletionListener {
                    stop()
                }
                start()
            }
            mediaPlayer = player
            val dur = player.duration.toLong().coerceAtLeast(1L)
            _status.value = PlaybackStatus(
                activeKey = key,
                isPlaying = true,
                progress = 0f,
                currentMs = 0L,
                durationMs = dur
            )

            progressJob = scope.launch {
                while (isActive && mediaPlayer?.isPlaying == true) {
                    val pos = mediaPlayer?.currentPosition?.toLong() ?: 0L
                    val total = (mediaPlayer?.duration?.toLong() ?: dur).coerceAtLeast(1L)
                    _status.value = _status.value.copy(
                        currentMs = pos,
                        durationMs = total,
                        progress = (pos.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    )
                    delay(80L)
                }
            }
        } catch (e: Exception) {
            stop()
            onError(e.localizedMessage ?: "تعذّر تشغيل الملف الصوتي.")
        }
    }

    fun stop() {
        progressJob?.cancel()
        progressJob = null
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        _status.value = PlaybackStatus()
    }

    fun release() {
        stop()
    }
}
