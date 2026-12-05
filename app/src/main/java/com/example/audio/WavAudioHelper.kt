package com.example.audio

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

object WavAudioHelper {

    private val RATE_REGEX = Regex("rate=(\\d+)", RegexOption.IGNORE_CASE)

    /**
     * Normalizes returned Gemini TTS audio bytes into a playable RIFF WAV byte array.
     * Gemini TTS models typically return 24kHz 16-bit mono PCM (audio/L16;codec=pcm;rate=24000).
     */
    fun normalizeToWav(audioBytes: ByteArray, mimeType: String): ByteArray {
        if (audioBytes.size >= 4 &&
            audioBytes[0] == 'R'.code.toByte() &&
            audioBytes[1] == 'I'.code.toByte() &&
            audioBytes[2] == 'F'.code.toByte() &&
            audioBytes[3] == 'F'.code.toByte()
        ) {
            return audioBytes
        }

        val sampleRate = RATE_REGEX.find(mimeType)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 24000
        return wrapPcm16MonoAsWav(audioBytes, sampleRate)
    }

    fun wrapPcm16MonoAsWav(pcmBytes: ByteArray, sampleRate: Int): ByteArray {
        val channels = 1
        val bitsPerSample = 16
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val dataSize = pcmBytes.size
        val chunkSize = 36 + dataSize

        val out = ByteArrayOutputStream(44 + dataSize)
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(chunkSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM subchunk size
            putShort(1.toShort()) // AudioFormat = PCM
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }
        out.write(header.array())
        out.write(pcmBytes)
        return out.toByteArray()
    }

    fun estimateWavDurationMs(wavBytes: ByteArray): Long {
        if (wavBytes.size <= 44) return 0L
        val buffer = ByteBuffer.wrap(wavBytes).order(ByteOrder.LITTLE_ENDIAN)
        val byteRate = buffer.getInt(28).coerceAtLeast(1)
        val dataBytes = (wavBytes.size - 44).coerceAtLeast(0)
        return (dataBytes * 1000L) / byteRate
    }

    fun extractWaveformBars(wavBytes: ByteArray, barCount: Int = 28): List<Float> {
        if (wavBytes.size <= 46) return List(barCount) { 0.25f }
        val pcmStart = 44
        val totalSamples = (wavBytes.size - pcmStart) / 2
        if (totalSamples <= 0) return List(barCount) { 0.25f }

        val samplesPerBar = (totalSamples / barCount).coerceAtLeast(1)
        val bars = ArrayList<Float>(barCount)
        val bb = ByteBuffer.wrap(wavBytes).order(ByteOrder.LITTLE_ENDIAN)

        for (b in 0 until barCount) {
            val startSample = b * samplesPerBar
            val endSample = minOf(totalSamples, startSample + samplesPerBar)
            var peak = 0
            val step = ((endSample - startSample) / 24).coerceAtLeast(1)
            var s = startSample
            while (s < endSample) {
                val byteIdx = pcmStart + s * 2
                if (byteIdx + 1 < wavBytes.size) {
                    val sampleVal = abs(bb.getShort(byteIdx).toInt())
                    if (sampleVal > peak) peak = sampleVal
                }
                s += step
            }
            val normalized = (peak / 26000f).coerceIn(0.14f, 1.0f)
            bars.add(normalized)
        }
        return bars
    }

    fun shareAudioFile(context: Context, filePath: String, title: String) {
        val file = File(filePath)
        if (!file.exists()) return
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "audio/wav"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
