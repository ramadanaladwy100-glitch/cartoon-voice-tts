package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.PlaybackStatus
import com.example.domain.model.VoiceCharacter
import com.example.ui.StudioUiState
import com.example.ui.components.CartoonAvatar
import com.example.ui.components.GeneratedClipPlayerCard
import kotlin.math.roundToInt

private val STARTER_PHRASES = listOf(
    "إِزَّيَّكُمْ يَا جَمَاعَة، يَوْمْ جَمِيلْ وَكُلُّه حَمَاسْ!",
    "يَا عَمْ الشَّغْلَانَة دِي عَجِيبَة قَوِي!",
    "فُلُوسِي! فُلُوسِي الْحِلْوَة رَاحَتْ فِينْ؟",
    "أَهْلًا بِيكُمْ فِي أَقْوَى مَقْلَبْ فِي مِصْرَ!"
)

@Composable
fun StudioScreen(
    uiState: StudioUiState,
    voices: List<VoiceCharacter>,
    playbackStatus: PlaybackStatus,
    onTextChange: (String) -> Unit,
    onApplyStarter: (String) -> Unit,
    onUndoText: () -> Unit,
    onClearText: () -> Unit,
    onToggleActingTags: (Boolean) -> Unit,
    onAutoDiacritize: () -> Unit,
    onConvertToCairo: () -> Unit,
    onSelectVoice: (VoiceCharacter) -> Unit,
    onPlayVoiceSample: (VoiceCharacter) -> Unit,
    onOpenAllVoices: () -> Unit,
    onPitchChange: (Float) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onResetTuning: () -> Unit,
    onGenerateSpeech: () -> Unit,
    onPlayLastClip: () -> Unit,
    onShareLastClip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedVoice = voices.firstOrNull { it.id == uiState.selectedVoiceId } ?: voices.first()
    var showTuning by remember { mutableStateOf(false) }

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
            // Hero Studio Banner
            StudioHeroHeader(
                selectedVoice = selectedVoice,
                onOpenAllVoices = onOpenAllVoices
            )

            // Quick Character Strip
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.label_active_voice),
                        style = MaterialTheme.typography.titleMedium
                    )
                    TextButton(
                        onClick = onOpenAllVoices,
                        modifier = Modifier.testTag("open_all_voices_button")
                    ) {
                        Text(text = "كل الشخصيات (${voices.size})")
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(voices, key = { it.id }) { voice ->
                        val isSelected = voice.id == selectedVoice.id
                        val sampleKey = "sample_${voice.id}"
                        val isPlayingSample =
                            playbackStatus.activeKey == sampleKey && playbackStatus.isPlaying
                        val isLoadingSample = uiState.loadingSampleVoiceId == voice.id

                        QuickVoiceChipCard(
                            voice = voice,
                            isSelected = isSelected,
                            isPlayingSample = isPlayingSample,
                            isLoadingSample = isLoadingSample,
                            onSelect = { onSelectVoice(voice) },
                            onPlaySample = { onPlayVoiceSample(voice) }
                        )
                    }
                }
            }

            // Smart Egyptian Arabic Text Editor
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.studio_editor_title),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Row {
                            if (uiState.previousEditorText != null) {
                                IconButton(
                                    onClick = onUndoText,
                                    modifier = Modifier.testTag("undo_text_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                                        contentDescription = stringResource(R.string.action_undo_text)
                                    )
                                }
                            }
                            if (uiState.editorText.isNotEmpty()) {
                                IconButton(
                                    onClick = onClearText,
                                    modifier = Modifier.testTag("clear_text_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Clear,
                                        contentDescription = stringResource(R.string.action_clear_text)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = uiState.editorText,
                        onValueChange = onTextChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cairo_text_editor_input"),
                        minLines = 4,
                        maxLines = 7,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.studio_editor_placeholder),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        shape = RoundedCornerShape(16.dp)
                    )

                    // Starter Egyptian Phrases
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(STARTER_PHRASES) { phrase ->
                            AssistChip(
                                onClick = { onApplyStarter(phrase) },
                                label = {
                                    Text(
                                        text = phrase.take(24) + "...",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }

                    // Smart AI Diacritize & Cairo Slang Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onAutoDiacritize,
                            enabled = !uiState.isDiacritizing && !uiState.isConvertingDialect,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("auto_diacritize_button")
                        ) {
                            if (uiState.isDiacritizing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(text = stringResource(R.string.action_diacritizing), maxLines = 1)
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_auto_diacritize),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onConvertToCairo,
                            enabled = !uiState.isDiacritizing && !uiState.isConvertingDialect,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("convert_cairo_button")
                        ) {
                            if (uiState.isConvertingDialect) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_to_cairo_slang),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Acting Tags + Fine Tuning Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Switch(
                                checked = uiState.includeActingTags,
                                onCheckedChange = onToggleActingTags,
                                modifier = Modifier.testTag("acting_tags_switch")
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.label_acting_tags),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = { showTuning = !showTuning },
                            modifier = Modifier.testTag("toggle_voice_tuning_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(text = "الطبقة والسرعة")
                        }
                    }

                    AnimatedVisibility(visible = showTuning) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${stringResource(R.string.label_pitch)}: ${((uiState.pitchOverride * 100).roundToInt())}%",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    IconButton(
                                        onClick = onResetTuning,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.RestartAlt,
                                            contentDescription = "إعادة ضبط"
                                        )
                                    }
                                }
                                Slider(
                                    value = uiState.pitchOverride,
                                    onValueChange = onPitchChange,
                                    valueRange = 0.72f..1.45f
                                )
                                Text(
                                    text = "${stringResource(R.string.label_speed)}: ${((uiState.speedOverride * 100).roundToInt())}%",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Slider(
                                    value = uiState.speedOverride,
                                    onValueChange = onSpeedChange,
                                    valueRange = 0.75f..1.35f
                                )
                            }
                        }
                    }
                }
            }

            // Primary Synthesize Speech CTA
            Button(
                onClick = onGenerateSpeech,
                enabled = !uiState.isSynthesizing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("generate_speech_button"),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                if (uiState.isSynthesizing) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.action_generating),
                        style = MaterialTheme.typography.titleMedium
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "${stringResource(R.string.action_generate_speech)} (${selectedVoice.nameAr})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            // Last Generated Clip Player Card
            val lastClip = uiState.lastGeneratedClip
            if (lastClip != null) {
                val clipVoice = voices.firstOrNull { it.id == lastClip.voiceId }
                GeneratedClipPlayerCard(
                    clip = lastClip,
                    voice = clipVoice,
                    waveformBars = uiState.lastWaveformBars,
                    playbackStatus = playbackStatus,
                    onTogglePlay = onPlayLastClip,
                    onShare = onShareLastClip
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StudioHeroHeader(
    selectedVoice: VoiceCharacter,
    onOpenAllVoices: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_studio_hero),
                contentDescription = stringResource(R.string.app_tagline),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xCC0F172A),
                                Color(0x880F172A),
                                Color(0x330F172A)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CartoonAvatar(
                    voice = selectedVoice,
                    size = 74.dp,
                    isSpeaking = false
                )
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = selectedVoice.accentColor.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = selectedVoice.badgeAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF10172A),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = selectedVoice.nameAr,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = selectedVoice.roleAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    onClick = onOpenAllVoices,
                    color = Color.White.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_change_voice),
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickVoiceChipCard(
    voice: VoiceCharacter,
    isSelected: Boolean,
    isPlayingSample: Boolean,
    isLoadingSample: Boolean,
    onSelect: () -> Unit,
    onPlaySample: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(122.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onSelect)
            .testTag("quick_voice_${voice.id}"),
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) {
            voice.accentColor.copy(alpha = 0.16f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) voice.accentColor else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                CartoonAvatar(
                    voice = voice,
                    size = 54.dp,
                    isSpeaking = isPlayingSample
                )
                Surface(
                    onClick = onPlaySample,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when {
                            isLoadingSample -> CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp
                            )
                            isPlayingSample -> Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = stringResource(R.string.action_stop_sample),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            else -> Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.action_play_sample),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
            Text(
                text = voice.nameAr,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isSelected) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = stringResource(R.string.label_selected),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
