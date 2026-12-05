package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.PlaybackStatus
import com.example.data.local.GeneratedClipEntity
import com.example.domain.model.VoiceCharacter

@Composable
fun WaveformBars(
    bars: List<Float>,
    progress: Float,
    isPlaying: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier
) {
    val safeBars = if (bars.isEmpty()) List(26) { 0.35f } else bars
    val infiniteTransition = rememberInfiniteTransition(label = "wave_anim")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Canvas(modifier = modifier.height(34.dp)) {
        val count = safeBars.size
        val barWidth = (size.width / (count * 1.65f)).coerceAtLeast(3f)
        val gap = (size.width - count * barWidth) / (count - 1).coerceAtLeast(1)
        val centerY = size.height / 2f

        for (i in 0 until count) {
            val fraction = i.toFloat() / count.toFloat()
            val played = fraction <= progress
            val baseNorm = safeBars[i].coerceIn(0.15f, 1.0f)
            val animatedNorm = if (isPlaying && played) (baseNorm * pulse).coerceIn(0.15f, 1.0f) else baseNorm
            val barH = size.height * animatedNorm
            val x = i * (barWidth + gap)
            drawRoundRect(
                color = if (played || isPlaying) activeColor else inactiveColor,
                topLeft = Offset(x, centerY - barH / 2f),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun GeneratedClipPlayerCard(
    clip: GeneratedClipEntity,
    voice: VoiceCharacter?,
    waveformBars: List<Float>,
    playbackStatus: PlaybackStatus,
    onTogglePlay: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isThisPlaying = playbackStatus.activeKey == "clip_${clip.id}" && playbackStatus.isPlaying
    val progress = if (playbackStatus.activeKey == "clip_${clip.id}") playbackStatus.progress else 0f

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (voice != null) {
                    CartoonAvatar(
                        voice = voice,
                        size = 48.dp,
                        isSpeaking = isThisPlaying
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = clip.voiceNameAr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatDurationSeconds(clip.durationMs),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedIconButton(
                    onClick = onShare,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("share_generated_clip_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.action_share_audio)
                    )
                }
                FilledIconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("play_generated_clip_button"),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isThisPlaying) "إيقاف" else "تشغيل"
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            WaveformBars(
                bars = waveformBars,
                progress = progress,
                isPlaying = isThisPlaying,
                activeColor = MaterialTheme.colorScheme.primary,
                inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = clip.spokenText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun formatDurationSeconds(durationMs: Long): String {
    val totalSecs = (durationMs / 1000L).coerceAtLeast(1L)
    val mins = totalSecs / 60L
    val secs = totalSecs % 60L
    return String.format("%02d:%02d", mins, secs)
}
