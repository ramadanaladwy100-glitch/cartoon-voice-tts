package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.audio.PlaybackStatus
import com.example.data.catalog.VoiceCatalog
import com.example.data.local.ClonedVoiceEntity
import com.example.domain.model.VoiceCharacter
import com.example.ui.StudioUiState
import com.example.ui.components.CartoonAvatar
import kotlin.math.abs

@Composable
fun CloneVoiceScreen(
    uiState: StudioUiState,
    clonedVoices: List<ClonedVoiceEntity>,
    readingPrompts: List<String>,
    isRecording: Boolean,
    recordingSeconds: Int,
    recordingAmplitude: Float,
    playbackStatus: PlaybackStatus,
    onNameChange: (String) -> Unit,
    onSelectPrompt: (Int) -> Unit,
    onStartRecord: () -> Unit,
    onStopRecord: () -> Unit,
    onPlayRecordedSample: () -> Unit,
    onAnalyzeAndSave: () -> Unit,
    onPlaySavedOriginal: (ClonedVoiceEntity) -> Unit,
    onUseClonedVoice: (VoiceCharacter) -> Unit,
    onDeleteClonedVoice: (ClonedVoiceEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedExplicitly by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        permissionDeniedExplicitly = !granted
        if (granted) {
            onStartRecord()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ),
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.clone_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = stringResource(R.string.clone_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Voice Name & Reading Script Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.cloneVoiceName,
                        onValueChange = onNameChange,
                        label = { Text(stringResource(R.string.clone_name_label)) },
                        placeholder = { Text(stringResource(R.string.clone_name_hint)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clone_voice_name_input"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Text(
                        text = stringResource(R.string.clone_script_title),
                        style = MaterialTheme.typography.titleSmall
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        readingPrompts.indices.forEach { idx ->
                            FilterChip(
                                selected = uiState.selectedClonePromptIndex == idx,
                                onClick = { onSelectPrompt(idx) },
                                label = { Text("نص ${idx + 1}") }
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = readingPrompts.getOrElse(uiState.selectedClonePromptIndex) {
                                readingPrompts.first()
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Recorder Studio Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!hasMicPermission && permissionDeniedExplicitly) {
                        Text(
                            text = stringResource(R.string.clone_permission_needed),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    LiveMicVisualizer(
                        isRecording = isRecording,
                        amplitude = recordingAmplitude,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    )

                    Text(
                        text = String.format("00:%02d / 00:15", recordingSeconds),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isRecording) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )

                    val pulseTransition = rememberInfiniteTransition(label = "mic_pulse")
                    val pulseScale by pulseTransition.animateFloat(
                        initialValue = 1.0f,
                        targetValue = 1.1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(550, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "scale"
                    )

                    Button(
                        onClick = {
                            if (isRecording) {
                                onStopRecord()
                            } else if (hasMicPermission) {
                                onStartRecord()
                            } else {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        enabled = !uiState.isAnalyzingClone,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRecording) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        ),
                        modifier = Modifier
                            .size(84.dp)
                            .scale(if (isRecording) pulseScale else 1.0f)
                            .testTag("clone_record_button")
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (isRecording) {
                                stringResource(R.string.clone_stop_record)
                            } else {
                                stringResource(R.string.clone_start_record)
                            },
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Text(
                        text = if (isRecording) {
                            stringResource(R.string.clone_stop_record)
                        } else {
                            stringResource(R.string.clone_start_record)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )

                    val recordedFile = uiState.recordedCloneFile
                    if (recordedFile != null && !isRecording && recordedFile.exists()) {
                        val isPlayingRaw =
                            playbackStatus.activeKey == "clone_preview_raw" && playbackStatus.isPlaying
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onPlayRecordedSample,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("play_recorded_clone_button")
                            ) {
                                Icon(
                                    imageVector = if (isPlayingRaw) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(text = if (isPlayingRaw) "إيقاف" else "اسمع تسجيلك")
                            }

                            Button(
                                onClick = onAnalyzeAndSave,
                                enabled = !uiState.isAnalyzingClone,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(48.dp)
                                    .testTag("analyze_clone_button")
                            ) {
                                if (uiState.isAnalyzingClone) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(stringResource(R.string.clone_analyzing), maxLines = 1)
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(R.string.clone_analyze_save), maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // Saved Cloned Voices Section
            if (clonedVoices.isNotEmpty()) {
                Text(
                    text = "أصواتك المستنسخة (${clonedVoices.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                clonedVoices.forEach { entity ->
                    val voiceChar = remember(entity) {
                        with(VoiceCatalog) { entity.toVoiceCharacter() }
                    }
                    val isPlayingOrig =
                        playbackStatus.activeKey == "cloned_orig_${entity.id}" && playbackStatus.isPlaying

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CartoonAvatar(
                                    voice = voiceChar,
                                    size = 52.dp,
                                    isSpeaking = isPlayingOrig
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entity.nameAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = entity.toneDescriptionAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteClonedVoice(entity) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.action_delete),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onPlaySavedOriginal(entity) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingOrig) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isPlayingOrig) "إيقاف" else "العينة الأصلية")
                                }
                                Button(
                                    onClick = { onUseClonedVoice(voiceChar) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("استعمال بالاستوديو")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun LiveMicVisualizer(
    isRecording: Boolean,
    amplitude: Float,
    modifier: Modifier = Modifier
) {
    val activeColor = MaterialTheme.colorScheme.tertiary
    val idleColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = modifier) {
        val barCount = 24
        val barWidth = (size.width / (barCount * 1.8f)).coerceAtLeast(4f)
        val gap = (size.width - barCount * barWidth) / (barCount - 1)
        val centerY = size.height / 2f

        for (i in 0 until barCount) {
            val centerDist = abs(i - barCount / 2f) / (barCount / 2f)
            val envelope = (1f - centerDist * 0.65f).coerceIn(0.2f, 1f)
            val norm = if (isRecording) {
                (0.18f + amplitude * envelope * 0.85f).coerceIn(0.14f, 1f)
            } else {
                0.16f
            }
            val barH = size.height * norm
            val x = i * (barWidth + gap)
            drawRoundRect(
                color = if (isRecording) activeColor else idleColor,
                topLeft = Offset(x, centerY - barH / 2f),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
