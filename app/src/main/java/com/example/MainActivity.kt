package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.configureAppCheck
import com.example.data.AppTab
import com.example.services.MayaBackgroundService
import com.example.services.MayaVoiceManager
import com.example.services.PermissionHelper
import com.example.ui.components.MayaFloatingBottomNav
import com.example.ui.screens.AutoReplyHubSheet
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CityPickerSheet
import com.example.ui.screens.GaaneMusicSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JournalSheet
import com.example.ui.screens.MayaMenuSheet
import com.example.ui.screens.MoodPickerSheet
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PadhaiSheet
import com.example.ui.screens.ScanScreen
import com.example.ui.screens.ScriptEditorSheet
import com.example.ui.screens.ScriptImportExportSheet
import com.example.ui.screens.VoiceListeningSheet
import com.example.ui.screens.YaadeinScreen
import com.example.ui.theme.IceBlueDeep
import com.example.ui.theme.MayaTheme
import com.example.viewmodel.ActiveSheet
import com.example.viewmodel.MayaViewModel
import kotlinx.coroutines.delay
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: MayaViewModel by viewModels()
    private var speechRecognizer: SpeechRecognizer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Required Firebase App Check initialization with launch Intent before any UI or AI calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        MayaVoiceManager.init(this)

        setContent {
            MayaApp(
                viewModel = viewModel,
                onSpeak = { text, useAiVoice, voiceName, pitch, rate ->
                    MayaVoiceManager.speak(
                        context = this,
                        rawText = text,
                        useAiVoice = useAiVoice,
                        voiceName = voiceName,
                        pitch = pitch,
                        rate = rate
                    )
                },
                onStartListening = { startVoiceRecognition() }
            )
        }
    }

    private fun startVoiceRecognition() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Voice recognition is device par available nahi hai", Toast.LENGTH_SHORT).show()
            return
        }
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    viewModel.setListeningState(true, "Bolo...")
                }

                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() {
                    viewModel.setListeningState(false)
                }

                override fun onError(error: Int) {
                    viewModel.setListeningState(false)
                }

                override fun onResults(results: Bundle?) {
                    viewModel.setListeningState(false)
                    val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (!text.isNullOrBlank()) {
                        viewModel.setListeningState(false, text)
                        viewModel.sendChatMessage(text, speakReply = true)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (!partial.isNullOrBlank()) {
                        viewModel.setListeningState(true, partial)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 700L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 500L)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Maya sun rahi hai...")
        }
        runCatching { speechRecognizer?.startListening(intent) }
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer?.destroy()
        // Keep MayaVoiceManager alive if MayaBackgroundService is running in the background.
        if (!MayaBackgroundService.isRunning.value) {
            MayaVoiceManager.shutdown()
        }
    }
}

@Composable
private fun MayaApp(
    viewModel: MayaViewModel,
    onSpeak: (String, Boolean, String, Float, Float) -> Unit,
    onStartListening: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val activeSheet by viewModel.activeSheet.collectAsStateWithLifecycle()
    val onboardingStep by viewModel.onboardingStep.collectAsStateWithLifecycle()
    val forceOnboarding by viewModel.forceShowOnboarding.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val scripts by viewModel.touchScripts.collectAsStateWithLifecycle()
    val journals by viewModel.journalEntries.collectAsStateWithLifecycle()
    val rules by viewModel.autoReplyRules.collectAsStateWithLifecycle()
    val logs by viewModel.autoReplyLogs.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val scanResult by viewModel.scanResult.collectAsStateWithLifecycle()
    val scanLoading by viewModel.scanLoading.collectAsStateWithLifecycle()
    val scanError by viewModel.scanError.collectAsStateWithLifecycle()
    val weather by viewModel.weatherInfo.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val padhaiAnswer by viewModel.padhaiAnswer.collectAsStateWithLifecycle()
    val padhaiLoading by viewModel.padhaiLoading.collectAsStateWithLifecycle()
    val autoReplyTestOutput by viewModel.autoReplyTestOutput.collectAsStateWithLifecycle()
    val autoReplyTestLoading by viewModel.autoReplyTestLoading.collectAsStateWithLifecycle()
    val exportedJson by viewModel.exportedScriptJson.collectAsStateWithLifecycle()
    val editingScript by viewModel.editingScript.collectAsStateWithLifecycle()
    val accessibilityConnected by viewModel.accessibilityConnected.collectAsStateWithLifecycle()
    val backgroundRunning by viewModel.backgroundServiceRunning.collectAsStateWithLifecycle()
    val isSpeakingVoice by viewModel.isSpeakingVoice.collectAsStateWithLifecycle()
    val isListening by viewModel.isListening.collectAsStateWithLifecycle()
    val voiceTranscript by viewModel.voiceTranscript.collectAsStateWithLifecycle()
    val latestSpokenReply by viewModel.latestSpokenReply.collectAsStateWithLifecycle()
    val pendingSpeakText by viewModel.pendingSpeakText.collectAsStateWithLifecycle()

    var selectedScanBitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(prefs.onboardingDone, prefs.backgroundModeEnabled) {
        if (prefs.onboardingDone && prefs.backgroundModeEnabled) {
            MayaBackgroundService.start(context)
        }
    }

    // Refresh OS permission/service states whenever user returns from Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(pendingSpeakText) {
        val speak = pendingSpeakText
        if (!speak.isNullOrBlank()) {
            onSpeak(
                speak,
                prefs.aiVoiceEnabled,
                prefs.girlfriendVoice.voiceName,
                prefs.voicePitch,
                prefs.voiceRate
            )
            viewModel.consumePendingSpeakText()
        }
    }

    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            delay(3200)
            viewModel.clearBanner()
        }
    }

    val multiPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshPermissions()
        viewModel.refreshWeather()
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshPermissions()
        if (granted) {
            viewModel.openSheet(ActiveSheet.VOICE_LISTENING)
            onStartListening()
        } else {
            Toast.makeText(context, "Microphone permission chahiye baat karne ke liye", Toast.LENGTH_SHORT).show()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bitmap = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            }.getOrNull()
            if (bitmap != null) {
                selectedScanBitmap = bitmap
                viewModel.selectTab(AppTab.SCAN)
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            selectedScanBitmap = bmp
            viewModel.selectTab(AppTab.SCAN)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshPermissions()
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(context, "Camera permission chahiye photo lene ke liye", Toast.LENGTH_SHORT).show()
        }
    }

    val triggerMicVoice = {
        val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (hasMic) {
            viewModel.openSheet(ActiveSheet.VOICE_LISTENING)
            onStartListening()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val showOnboarding = !prefs.onboardingDone || forceOnboarding
    val isDarkScreen = !showOnboarding && currentTab == AppTab.HOME

    MayaTheme(darkTheme = isDarkScreen) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (showOnboarding) {
                BackHandler(enabled = onboardingStep > 1) {
                    viewModel.setOnboardingStep(onboardingStep - 1)
                }
                OnboardingScreen(
                    step = onboardingStep,
                    userName = prefs.userName,
                    selectedPersona = prefs.persona,
                    permissions = permissions,
                    onNameChange = { viewModel.setUserName(it) },
                    onPersonaSelect = { viewModel.setPersona(it) },
                    onRequestAllPermissions = {
                        multiPermissionLauncher.launch(PermissionHelper.runtimePermissionsToRequest())
                    },
                    onNextStep = {
                        if (onboardingStep < 3) viewModel.setOnboardingStep(onboardingStep + 1)
                        else viewModel.finishOnboarding()
                    },
                    onFinish = { viewModel.finishOnboarding() }
                )
            } else {
                // Proper BackHandler returning secondary tabs back to Home
                BackHandler(enabled = currentTab != AppTab.HOME && activeSheet == ActiveSheet.NONE) {
                    viewModel.selectTab(AppTab.HOME)
                }

                val hasUnreadAlerts = logs.isNotEmpty() || !permissions.notificationListenerEnabled

                when (currentTab) {
                    AppTab.HOME -> HomeScreen(
                        userName = prefs.userName,
                        moodIndex = prefs.selectedMoodIndex,
                        autoReplyEnabled = prefs.autoReplyEnabled,
                        accessibilityConnected = accessibilityConnected,
                        weatherInfo = weather,
                        hasUnreadAlerts = hasUnreadAlerts,
                        onMenuClick = { viewModel.openSheet(ActiveSheet.MENU) },
                        onBellClick = { viewModel.openSheet(ActiveSheet.AUTO_REPLY) },
                        onGaaneClick = { viewModel.openSheet(ActiveSheet.GAANE) },
                        onPadhaiClick = { viewModel.openSheet(ActiveSheet.PADHAI) },
                        onJournalClick = { viewModel.openSheet(ActiveSheet.JOURNAL) },
                        onWeatherClick = { viewModel.openSheet(ActiveSheet.CITY_PICKER) },
                        onMoodClick = { viewModel.openSheet(ActiveSheet.MOOD_PICKER) },
                        onAttachClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onSendPrompt = { prompt ->
                            viewModel.sendChatMessage(prompt, navigateToChat = true)
                        }
                    )

                    AppTab.SCAN -> ScanScreen(
                        selectedBitmap = selectedScanBitmap,
                        scanResult = scanResult,
                        isLoading = scanLoading,
                        errorMessage = scanError,
                        hasUnreadAlerts = hasUnreadAlerts,
                        onMenuClick = { viewModel.openSheet(ActiveSheet.MENU) },
                        onBellClick = { viewModel.openSheet(ActiveSheet.AUTO_REPLY) },
                        onPickPhoto = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onTakePhoto = {
                            val hasCam = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                            if (hasCam) cameraLauncher.launch(null)
                            else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        onAnalyze = { q ->
                            selectedScanBitmap?.let { bmp -> viewModel.analyzeImage(bmp, q) }
                        }
                    )

                    AppTab.YAADEIN -> YaadeinScreen(
                        memories = memories,
                        touchScripts = scripts,
                        autoRemember = prefs.autoRemember,
                        accessibilityConnected = accessibilityConnected,
                        hasUnreadAlerts = hasUnreadAlerts,
                        onMenuClick = { viewModel.openSheet(ActiveSheet.MENU) },
                        onBellClick = { viewModel.openSheet(ActiveSheet.AUTO_REPLY) },
                        onToggleAutoRemember = { viewModel.setAutoRemember(it) },
                        onAddMemory = { t, d -> viewModel.addMemory(t, d) },
                        onDeleteMemory = { viewModel.deleteMemory(it) },
                        onRunScript = { viewModel.runTouchScript(it) },
                        onNewScriptClick = { viewModel.startNewScript() },
                        onEditScriptClick = { viewModel.editScript(it) },
                        onExportScriptClick = { viewModel.prepareExportScript(it) },
                        onImportScriptClick = { viewModel.openImportScriptDialog() },
                        onDeleteScriptClick = { viewModel.deleteTouchScript(it) }
                    )

                    AppTab.CHAT -> ChatScreen(
                        messages = messages,
                        persona = prefs.persona,
                        aiState = aiState,
                        ttsEnabled = prefs.ttsEnabled,
                        hasUnreadAlerts = hasUnreadAlerts,
                        onMenuClick = { viewModel.openSheet(ActiveSheet.MENU) },
                        onBellClick = { viewModel.openSheet(ActiveSheet.AUTO_REPLY) },
                        onToggleTts = { viewModel.setTtsEnabled(it) },
                        onClearChat = { viewModel.clearChatHistory() },
                        onSendMessage = { viewModel.sendChatMessage(it) },
                        onMicClick = triggerMicVoice
                    )
                }

                // Floating bottom nav with raised glowing Mic Orb
                MayaFloatingBottomNav(
                    currentTab = currentTab,
                    darkGlass = isDarkScreen,
                    isListening = isListening,
                    onTabSelected = { viewModel.selectTab(it) },
                    onMicClick = triggerMicVoice,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )

                // Active modal sheets
                when (activeSheet) {
                    ActiveSheet.NONE -> Unit
                    ActiveSheet.MENU -> MayaMenuSheet(
                        prefs = prefs,
                        permissions = permissions,
                        backgroundRunning = backgroundRunning,
                        isSpeakingVoice = isSpeakingVoice,
                        onDismiss = { viewModel.closeSheet() },
                        onOpenSetup = { viewModel.showSetupWizard() },
                        onOpenAutoReply = { viewModel.openSheet(ActiveSheet.AUTO_REPLY) },
                        onPersonaSelect = { viewModel.setPersona(it) },
                        onToggleTts = { viewModel.setTtsEnabled(it) },
                        onToggleAiVoice = { viewModel.setAiVoiceEnabled(it) },
                        onSelectGirlfriendVoice = { viewModel.setGirlfriendVoice(it) },
                        onVoicePitchChange = { viewModel.setVoicePitch(it) },
                        onVoiceRateChange = { viewModel.setVoiceRate(it) },
                        onTestVoice = { viewModel.testSweetVoice() },
                        onToggleBackgroundMode = { viewModel.setBackgroundModeEnabled(it) },
                        onQuickAccessibility = { viewModel.triggerAccessibilityAction(it) }
                    )
                    ActiveSheet.AUTO_REPLY -> AutoReplyHubSheet(
                        prefs = prefs,
                        permissions = permissions,
                        rules = rules,
                        logs = logs,
                        testOutput = autoReplyTestOutput,
                        testLoading = autoReplyTestLoading,
                        onDismiss = { viewModel.closeSheet() },
                        onToggleAutoReply = { viewModel.setAutoReplyEnabled(it) },
                        onSelectMode = { viewModel.setAutoReplyMode(it) },
                        onAddRule = { k, r -> viewModel.addAutoReplyRule(k, r) },
                        onToggleRule = { viewModel.toggleAutoReplyRule(it) },
                        onDeleteRule = { viewModel.deleteAutoReplyRule(it) },
                        onClearLogs = { viewModel.clearAutoReplyLogs() },
                        onTestAiReply = { s, m -> viewModel.testAiAutoReply(s, m) },
                        onSendWhatsApp = { p, m -> viewModel.sendQuickWhatsApp(p, m) }
                    )
                    ActiveSheet.GAANE -> GaaneMusicSheet(
                        onDismiss = { viewModel.closeSheet() },
                        onMediaCommand = { cmd, q -> viewModel.triggerQuickMedia(cmd, q) }
                    )
                    ActiveSheet.PADHAI -> PadhaiSheet(
                        answer = padhaiAnswer,
                        isLoading = padhaiLoading,
                        onDismiss = { viewModel.closeSheet() },
                        onAsk = { viewModel.askPadhai(it) }
                    )
                    ActiveSheet.JOURNAL -> JournalSheet(
                        entries = journals,
                        onDismiss = { viewModel.closeSheet() },
                        onSave = { t, b -> viewModel.saveJournalWithReflection(t, b) },
                        onDelete = { viewModel.deleteJournalEntry(it) }
                    )
                    ActiveSheet.MOOD_PICKER -> MoodPickerSheet(
                        selectedIndex = prefs.selectedMoodIndex,
                        onDismiss = { viewModel.closeSheet() },
                        onSelect = { viewModel.setMoodIndex(it) }
                    )
                    ActiveSheet.CITY_PICKER -> CityPickerSheet(
                        currentCity = prefs.weatherCity,
                        onDismiss = { viewModel.closeSheet() },
                        onSaveCity = { viewModel.refreshWeather(it) }
                    )
                    ActiveSheet.SCRIPT_EDITOR -> ScriptEditorSheet(
                        editing = editingScript,
                        onDismiss = { viewModel.closeSheet() },
                        onSave = { id, n, c, d, s -> viewModel.saveTouchScript(id, n, c, d, s) }
                    )
                    ActiveSheet.SCRIPT_IMPORT_EXPORT -> ScriptImportExportSheet(
                        exportedJson = exportedJson,
                        onDismiss = { viewModel.closeSheet() },
                        onImportJson = { viewModel.importScriptJson(it) }
                    )
                    ActiveSheet.VOICE_LISTENING -> VoiceListeningSheet(
                        isListening = isListening,
                        transcript = voiceTranscript,
                        latestReply = latestSpokenReply,
                        onDismiss = { viewModel.closeSheet() },
                        onRetryListen = triggerMicVoice
                    )
                }
            }

            // Floating status toast pill for touch scripts / actions
            AnimatedVisibility(
                visible = !statusBanner.isNullOrBlank(),
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 66.dp, start = 20.dp, end = 20.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = IceBlueDeep,
                    shadowElevation = 8.dp
                ) {
                    Text(
                        text = statusBanner.orEmpty(),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
