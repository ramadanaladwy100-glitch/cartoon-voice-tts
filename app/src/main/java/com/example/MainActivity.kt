package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.audio.WavAudioHelper
import com.example.ui.MainViewModel
import com.example.ui.screens.CloneVoiceScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.VoicesScreen
import com.example.ui.theme.MasryTtsTheme

const val ROUTE_STUDIO = "studio"
const val ROUTE_VOICES = "voices"
const val ROUTE_CLONE = "clone"
const val ROUTE_LIBRARY = "library"

private data class AppNavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val APP_DESTINATIONS = listOf(
    AppNavDestination(
        route = ROUTE_STUDIO,
        labelRes = R.string.nav_studio,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome
    ),
    AppNavDestination(
        route = ROUTE_VOICES,
        labelRes = R.string.nav_voices,
        selectedIcon = Icons.Rounded.RecordVoiceOver,
        unselectedIcon = Icons.Outlined.RecordVoiceOver
    ),
    AppNavDestination(
        route = ROUTE_CLONE,
        labelRes = R.string.nav_clone,
        selectedIcon = Icons.Rounded.GraphicEq,
        unselectedIcon = Icons.Outlined.GraphicEq
    ),
    AppNavDestination(
        route = ROUTE_LIBRARY,
        labelRes = R.string.nav_library,
        selectedIcon = Icons.Rounded.LibraryMusic,
        unselectedIcon = Icons.Outlined.LibraryMusic
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            MasryTtsTheme {
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Rtl
                ) {
                    MasryCartoonApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasryCartoonApp() {
    val context = LocalContext.current
    val viewModel: MainViewModel = viewModel(factory = MainViewModel.provideFactory(context))

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val voices by viewModel.allVoices.collectAsStateWithLifecycle()
    val clonedVoices by viewModel.clonedVoices.collectAsStateWithLifecycle()
    val savedClips by viewModel.savedClips.collectAsStateWithLifecycle()
    val playbackStatus by viewModel.playbackStatus.collectAsStateWithLifecycle()
    val isRecording by viewModel.isRecording.collectAsStateWithLifecycle()
    val recordingSeconds by viewModel.recordingSeconds.collectAsStateWithLifecycle()
    val recordingAmplitude by viewModel.recordingAmplitude.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage, uiState.feedbackMessage) {
        val msg = uiState.errorMessage ?: uiState.feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        APP_DESTINATIONS.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any {
                                it.route == dest.route
                            } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail {
                        APP_DESTINATIONS.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any {
                                it.route == dest.route
                            } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_STUDIO,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_STUDIO) {
                        StudioScreen(
                            uiState = uiState,
                            voices = voices,
                            playbackStatus = playbackStatus,
                            onTextChange = viewModel::updateEditorText,
                            onApplyStarter = viewModel::applyStarterPhrase,
                            onUndoText = viewModel::undoEditorText,
                            onClearText = viewModel::clearEditorText,
                            onToggleActingTags = viewModel::toggleActingTags,
                            onAutoDiacritize = viewModel::autoDiacritizeText,
                            onConvertToCairo = viewModel::convertTextToCairoDialect,
                            onSelectVoice = viewModel::selectVoice,
                            onPlayVoiceSample = viewModel::togglePlayVoiceSample,
                            onOpenAllVoices = { navigateToTab(ROUTE_VOICES) },
                            onPitchChange = viewModel::updatePitch,
                            onSpeedChange = viewModel::updateSpeed,
                            onResetTuning = viewModel::resetVoiceTuning,
                            onGenerateSpeech = viewModel::generateSpeech,
                            onPlayLastClip = {
                                uiState.lastGeneratedClip?.let(viewModel::togglePlayClip)
                            },
                            onShareLastClip = {
                                uiState.lastGeneratedClip?.let { clip ->
                                    WavAudioHelper.shareAudioFile(
                                        context = context,
                                        filePath = clip.wavFilePath,
                                        title = "مشاركة صوت ${clip.voiceNameAr}"
                                    )
                                }
                            }
                        )
                    }

                    composable(ROUTE_VOICES) {
                        VoicesScreen(
                            voices = voices,
                            selectedVoiceId = uiState.selectedVoiceId,
                            loadingSampleVoiceId = uiState.loadingSampleVoiceId,
                            playbackStatus = playbackStatus,
                            onPlaySample = viewModel::togglePlayVoiceSample,
                            onSelectVoice = { voice ->
                                viewModel.selectVoice(voice)
                                navigateToTab(ROUTE_STUDIO)
                            }
                        )
                    }

                    composable(ROUTE_CLONE) {
                        CloneVoiceScreen(
                            uiState = uiState,
                            clonedVoices = clonedVoices,
                            readingPrompts = viewModel.cloneReadingPrompts,
                            isRecording = isRecording,
                            recordingSeconds = recordingSeconds,
                            recordingAmplitude = recordingAmplitude,
                            playbackStatus = playbackStatus,
                            onNameChange = viewModel::updateCloneVoiceName,
                            onSelectPrompt = viewModel::selectClonePrompt,
                            onStartRecord = viewModel::startCloneRecording,
                            onStopRecord = viewModel::stopCloneRecording,
                            onPlayRecordedSample = viewModel::playRecordedCloneSample,
                            onAnalyzeAndSave = {
                                viewModel.analyzeAndSaveClonedVoice {
                                    navigateToTab(ROUTE_STUDIO)
                                }
                            },
                            onPlaySavedOriginal = viewModel::playSavedClonedOriginal,
                            onUseClonedVoice = { voice ->
                                viewModel.selectVoice(voice)
                                navigateToTab(ROUTE_STUDIO)
                            },
                            onDeleteClonedVoice = viewModel::deleteClonedVoice
                        )
                    }

                    composable(ROUTE_LIBRARY) {
                        LibraryScreen(
                            clips = savedClips,
                            voices = voices,
                            playbackStatus = playbackStatus,
                            onTogglePlay = viewModel::togglePlayClip,
                            onOpenInEditor = { clip ->
                                viewModel.loadClipIntoEditor(clip)
                                navigateToTab(ROUTE_STUDIO)
                            },
                            onShareClip = { clip ->
                                WavAudioHelper.shareAudioFile(
                                    context = context,
                                    filePath = clip.wavFilePath,
                                    title = "مشاركة صوت ${clip.voiceNameAr}"
                                )
                            },
                            onDeleteClip = viewModel::deleteClip
                        )
                    }
                }
            }
        }
    }
}
