package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.MayaAiEngine
import com.example.data.AgentAction
import com.example.data.AppTab
import com.example.data.AutoReplyLogEntity
import com.example.data.AutoReplyMode
import com.example.data.AutoReplyRuleEntity
import com.example.data.ChatMessageEntity
import com.example.data.DEFAULT_MOODS
import com.example.data.GirlfriendVoice
import com.example.data.JournalEntryEntity
import com.example.data.MayaDatabase
import com.example.data.MayaPersona
import com.example.data.MayaPreferences
import com.example.data.MayaRepository
import com.example.data.MayaUserPrefs
import com.example.data.MemoryEntity
import com.example.data.PermissionStatusSnapshot
import com.example.data.ScriptStep
import com.example.data.TouchScriptEntity
import com.example.data.WeatherClient
import com.example.data.WeatherInfo
import com.example.services.MayaAccessibilityService
import com.example.services.MayaBackgroundService
import com.example.services.MayaVoiceManager
import com.example.services.PermissionHelper
import com.example.services.PhoneActionExecutor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "MayaViewModel"

sealed interface AiRunState {
    data object Idle : AiRunState
    data object Thinking : AiRunState
    data class Streaming(val text: String) : AiRunState
    data class Error(val message: String) : AiRunState
}

enum class ActiveSheet {
    NONE,
    MENU,
    AUTO_REPLY,
    GAANE,
    PADHAI,
    JOURNAL,
    MOOD_PICKER,
    CITY_PICKER,
    SCRIPT_EDITOR,
    SCRIPT_IMPORT_EXPORT,
    VOICE_LISTENING
}

class MayaViewModel(application: Application) : AndroidViewModel(application) {
    private val context: Context = application.applicationContext
    private val db = MayaDatabase.getInstance(context)
    private val repo = MayaRepository(db)
    private val prefsStore = MayaPreferences(context)
    private val aiEngine = MayaAiEngine()
    private val weatherClient = WeatherClient()

    val userPrefs: StateFlow<MayaUserPrefs> = prefsStore.prefsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        MayaUserPrefs()
    )

    val chatMessages: StateFlow<List<ChatMessageEntity>> = repo.chatMessages.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val memories: StateFlow<List<MemoryEntity>> = repo.memories.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val touchScripts: StateFlow<List<TouchScriptEntity>> = repo.touchScripts.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val journalEntries: StateFlow<List<JournalEntryEntity>> = repo.journalEntries.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val autoReplyRules: StateFlow<List<AutoReplyRuleEntity>> = repo.autoReplyRules.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val autoReplyLogs: StateFlow<List<AutoReplyLogEntity>> = repo.autoReplyLogs.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val accessibilityConnected: StateFlow<Boolean> = MayaAccessibilityService.isConnected
    val backgroundServiceRunning: StateFlow<Boolean> = MayaBackgroundService.isRunning
    val isSpeakingVoice: StateFlow<Boolean> = MayaVoiceManager.isSpeaking

    private val _currentTab = MutableStateFlow(AppTab.HOME)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _activeSheet = MutableStateFlow(ActiveSheet.NONE)
    val activeSheet: StateFlow<ActiveSheet> = _activeSheet.asStateFlow()

    private val _onboardingStep = MutableStateFlow(1)
    val onboardingStep: StateFlow<Int> = _onboardingStep.asStateFlow()

    private val _forceShowOnboarding = MutableStateFlow(false)
    val forceShowOnboarding: StateFlow<Boolean> = _forceShowOnboarding.asStateFlow()

    private val _permissions = MutableStateFlow(PermissionHelper.getSnapshot(context))
    val permissions: StateFlow<PermissionStatusSnapshot> = _permissions.asStateFlow()

    private val _aiState = MutableStateFlow<AiRunState>(AiRunState.Idle)
    val aiState: StateFlow<AiRunState> = _aiState.asStateFlow()

    private val _scanResult = MutableStateFlow("")
    val scanResult: StateFlow<String> = _scanResult.asStateFlow()

    private val _scanLoading = MutableStateFlow(false)
    val scanLoading: StateFlow<Boolean> = _scanLoading.asStateFlow()

    private val _scanError = MutableStateFlow<String?>(null)
    val scanError: StateFlow<String?> = _scanError.asStateFlow()

    private val _weatherInfo = MutableStateFlow<WeatherInfo?>(null)
    val weatherInfo: StateFlow<WeatherInfo?> = _weatherInfo.asStateFlow()

    private val _weatherLoading = MutableStateFlow(false)
    val weatherLoading: StateFlow<Boolean> = _weatherLoading.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _padhaiAnswer = MutableStateFlow("")
    val padhaiAnswer: StateFlow<String> = _padhaiAnswer.asStateFlow()

    private val _padhaiLoading = MutableStateFlow(false)
    val padhaiLoading: StateFlow<Boolean> = _padhaiLoading.asStateFlow()

    private val _autoReplyTestOutput = MutableStateFlow<String?>(null)
    val autoReplyTestOutput: StateFlow<String?> = _autoReplyTestOutput.asStateFlow()

    private val _autoReplyTestLoading = MutableStateFlow(false)
    val autoReplyTestLoading: StateFlow<Boolean> = _autoReplyTestLoading.asStateFlow()

    private val _exportedScriptJson = MutableStateFlow("")
    val exportedScriptJson: StateFlow<String> = _exportedScriptJson.asStateFlow()

    private val _editingScript = MutableStateFlow<TouchScriptEntity?>(null)
    val editingScript: StateFlow<TouchScriptEntity?> = _editingScript.asStateFlow()

    private val _voiceTranscript = MutableStateFlow("")
    val voiceTranscript: StateFlow<String> = _voiceTranscript.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _latestSpokenReply = MutableStateFlow<String?>(null)
    val latestSpokenReply: StateFlow<String?> = _latestSpokenReply.asStateFlow()

    private val _pendingSpeakText = MutableStateFlow<String?>(null)
    val pendingSpeakText: StateFlow<String?> = _pendingSpeakText.asStateFlow()

    init {
        viewModelScope.launch {
            repo.seedBuiltInDataIfNeeded()
        }
        refreshPermissions()
        refreshWeather()
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun openSheet(sheet: ActiveSheet) {
        _activeSheet.value = sheet
    }

    fun closeSheet() {
        _activeSheet.value = ActiveSheet.NONE
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun consumePendingSpeakText() {
        _pendingSpeakText.value = null
    }

    fun showSetupWizard() {
        _onboardingStep.value = 1
        _forceShowOnboarding.value = true
        _activeSheet.value = ActiveSheet.NONE
    }

    fun setOnboardingStep(step: Int) {
        _onboardingStep.value = step.coerceIn(1, 3)
    }

    fun finishOnboarding() {
        viewModelScope.launch {
            prefsStore.setOnboardingDone(true)
            _forceShowOnboarding.value = false
            _currentTab.value = AppTab.HOME
            refreshPermissions()
            refreshWeather()
        }
    }

    fun refreshPermissions() {
        _permissions.value = PermissionHelper.getSnapshot(context)
    }

    fun refreshWeather(cityOverride: String? = null) {
        viewModelScope.launch {
            _weatherLoading.value = true
            val city = cityOverride ?: userPrefs.value.weatherCity
            if (cityOverride != null) {
                prefsStore.setWeatherCity(cityOverride)
            }
            _weatherInfo.value = weatherClient.fetchLiveWeather(context, city)
            _weatherLoading.value = false
        }
    }

    fun setUserName(name: String) = viewModelScope.launch { prefsStore.setUserName(name) }
    fun setPersona(persona: MayaPersona) = viewModelScope.launch { prefsStore.setPersona(persona) }
    fun setAutoRemember(enabled: Boolean) = viewModelScope.launch { prefsStore.setAutoRemember(enabled) }
    fun setAutoReplyEnabled(enabled: Boolean) = viewModelScope.launch { prefsStore.setAutoReplyEnabled(enabled) }
    fun setAutoReplyMode(mode: AutoReplyMode) = viewModelScope.launch { prefsStore.setAutoReplyMode(mode) }
    fun setTtsEnabled(enabled: Boolean) = viewModelScope.launch { prefsStore.setTtsEnabled(enabled) }
    fun setAiVoiceEnabled(enabled: Boolean) = viewModelScope.launch { prefsStore.setAiVoiceEnabled(enabled) }
    fun setGirlfriendVoice(voice: GirlfriendVoice) = viewModelScope.launch {
        prefsStore.setGirlfriendVoice(voice)
        _statusBanner.value = "Voice set: ${voice.label} (${voice.vibe})"
    }
    fun setVoicePitch(pitch: Float) = viewModelScope.launch {
        prefsStore.setVoicePitch(pitch)
        MayaVoiceManager.applyTone(pitch, userPrefs.value.voiceRate)
    }
    fun setVoiceRate(rate: Float) = viewModelScope.launch {
        prefsStore.setVoiceRate(rate)
        MayaVoiceManager.applyTone(userPrefs.value.voicePitch, rate)
    }
    fun testSweetVoice() {
        val prefs = userPrefs.value
        _statusBanner.value = "Girlfriend voice sun rahi hoon..."
        MayaVoiceManager.speak(
            context = context,
            rawText = "Hey ${prefs.userName}, main Maya hoon. Kya aapko meri yeh nayi girlfriend voice pasand aayi? Main hamesha sunne ke liye yahin hoon.",
            useAiVoice = prefs.aiVoiceEnabled,
            voiceName = prefs.girlfriendVoice.voiceName,
            pitch = prefs.voicePitch,
            rate = prefs.voiceRate,
            onError = { err -> _statusBanner.value = err }
        )
    }
    fun setBackgroundModeEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsStore.setBackgroundModeEnabled(enabled)
        if (enabled) {
            MayaBackgroundService.start(context)
            _statusBanner.value = "Background mode chalu ho gaya."
        } else {
            MayaBackgroundService.stop(context)
            _statusBanner.value = "Background mode band ho gaya."
        }
    }
    fun setMoodIndex(index: Int) = viewModelScope.launch { prefsStore.setMoodIndex(index) }

    fun setListeningState(listening: Boolean, partial: String = "") {
        _isListening.value = listening
        if (partial.isNotBlank()) {
            _voiceTranscript.value = partial
        }
    }

    fun sendChatMessage(rawText: String, speakReply: Boolean = userPrefs.value.ttsEnabled, navigateToChat: Boolean = false) {
        val text = rawText.trim()
        if (text.isBlank()) return
        if (navigateToChat) {
            _currentTab.value = AppTab.CHAT
        }
        viewModelScope.launch {
            _aiState.value = AiRunState.Thinking
            _latestSpokenReply.value = null
            repo.addMessage(isUser = true, text = text)

            try {
                val prefs = userPrefs.value
                val memFacts = memories.value.map { "${it.title}: ${it.detail}" }
                val scripts = touchScripts.value
                val result = aiEngine.chatAndPlan(
                    userMessage = text,
                    userName = prefs.userName,
                    persona = prefs.persona,
                    memories = memFacts,
                    recentHistory = chatMessages.value,
                    scriptNames = scripts.map { it.name },
                    autoRemember = prefs.autoRemember,
                    onPartialReply = { partial ->
                        _aiState.value = AiRunState.Streaming(partial)
                        _latestSpokenReply.value = partial
                    }
                )

                val executedBadge = PhoneActionExecutor.executeAction(
                    context = context,
                    action = result.action,
                    findScriptByName = { query ->
                        scripts.firstOrNull {
                            it.name.equals(query, ignoreCase = true) ||
                                it.name.contains(query, ignoreCase = true)
                        }?.let { MayaRepository.parseStepsJson(it.stepsJson) }
                    },
                    onStatus = { status ->
                        _statusBanner.value = status
                    }
                ) ?: result.actionLabel

                repo.addMessage(isUser = false, text = result.replyText, actionBadge = executedBadge)
                _latestSpokenReply.value = result.replyText
                if (executedBadge != null) {
                    _statusBanner.value = executedBadge
                }
                if (speakReply) {
                    _pendingSpeakText.value = result.replyText
                }
                result.memorySuggestion?.takeIf { it.isNotBlank() }?.let { fact ->
                    repo.addMemory(title = "Auto Yaad", detail = fact, source = "auto")
                }
                _aiState.value = AiRunState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chat timed out", e)
                _aiState.value = AiRunState.Error("Jawab aane me time lag gaya. Dobara try karo!")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat failed", e)
                val msg = e.localizedMessage ?: "AI se connect nahi ho paaya. Internet check karo."
                _aiState.value = AiRunState.Error(msg)
            }
        }
    }

    fun clearChatHistory() = viewModelScope.launch {
        repo.clearChat()
        _aiState.value = AiRunState.Idle
    }

    fun analyzeImage(bitmap: Bitmap, question: String) {
        viewModelScope.launch {
            _scanLoading.value = true
            _scanError.value = null
            _scanResult.value = ""
            try {
                val finalAnswer = aiEngine.analyzeImageStream(
                    bitmap = bitmap,
                    question = question.ifBlank { "Is screen/photo me kya hai aur kya action lena chahiye?" },
                    persona = userPrefs.value.persona,
                    onChunk = { partial ->
                        _scanResult.value = partial
                    }
                )
                if (finalAnswer.isBlank()) {
                    _scanError.value = "Koi jawab nahi mila. Dobara try karo."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Vision timed out", e)
                _scanError.value = "Image analyze karte waqt timeout ho gaya."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Vision error", e)
                _scanError.value = e.localizedMessage ?: "Image scan fail ho gaya."
            } finally {
                _scanLoading.value = false
            }
        }
    }

    fun askPadhai(topic: String) {
        if (topic.isBlank()) return
        viewModelScope.launch {
            _padhaiLoading.value = true
            _padhaiAnswer.value = ""
            try {
                aiEngine.generateStudyOrJournalNote("padhai", topic, userPrefs.value.persona) { partial ->
                    _padhaiAnswer.value = partial
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Padhai AI error", e)
                _padhaiAnswer.value = "Error: ${e.localizedMessage ?: "Try again"}"
            } finally {
                _padhaiLoading.value = false
            }
        }
    }

    fun saveJournalWithReflection(title: String, body: String) {
        if (body.isBlank()) return
        viewModelScope.launch {
            val moodEmoji = ""
            val aiNote = runCatching {
                var out = ""
                aiEngine.generateStudyOrJournalNote("journal", body, userPrefs.value.persona) { out = it }
                out.takeIf { it.isNotBlank() }
            }.getOrNull()
            repo.addJournalEntry(title, body, moodEmoji, aiNote)
            _statusBanner.value = "Journal save ho gaya."
        }
    }

    fun deleteJournalEntry(id: Long) = viewModelScope.launch { repo.deleteJournalEntry(id) }

    fun addMemory(title: String, detail: String) = viewModelScope.launch {
        repo.addMemory(title, detail, source = "manual")
        _statusBanner.value = "Maya ne yaad rakh liya."
    }

    fun deleteMemory(id: Long) = viewModelScope.launch { repo.deleteMemory(id) }

    fun runTouchScript(script: TouchScriptEntity) {
        val steps = MayaRepository.parseStepsJson(script.stepsJson)
        val service = MayaAccessibilityService.instance
        if (service == null) {
            _statusBanner.value = "Pehle Accessibility ON karo (Menu > Setup Step 3)"
            return
        }
        if (steps.isEmpty()) {
            _statusBanner.value = "Is script me koi step nahi hai."
            return
        }
        _statusBanner.value = "Chala rahi hoon: ${script.name}..."
        service.runTouchScript(steps) { status ->
            _statusBanner.value = status
        }
    }

    fun startNewScript() {
        _editingScript.value = null
        _activeSheet.value = ActiveSheet.SCRIPT_EDITOR
    }

    fun editScript(script: TouchScriptEntity) {
        _editingScript.value = script
        _activeSheet.value = ActiveSheet.SCRIPT_EDITOR
    }

    fun saveTouchScript(existingId: Long, name: String, category: String, description: String, steps: List<ScriptStep>) {
        if (name.isBlank() || steps.isEmpty()) return
        viewModelScope.launch {
            repo.saveScript(existingId, name, category, description, steps)
            _activeSheet.value = ActiveSheet.NONE
            _statusBanner.value = "Touch script '$name' save ho gaya!"
        }
    }

    fun deleteTouchScript(id: Long) = viewModelScope.launch {
        repo.deleteScript(id)
        _statusBanner.value = "Script delete ho gaya."
    }

    fun prepareExportScript(script: TouchScriptEntity) {
        _exportedScriptJson.value = repo.exportScriptToJson(script)
        _activeSheet.value = ActiveSheet.SCRIPT_IMPORT_EXPORT
    }

    fun openImportScriptDialog() {
        _exportedScriptJson.value = ""
        _activeSheet.value = ActiveSheet.SCRIPT_IMPORT_EXPORT
    }

    fun importScriptJson(rawJson: String) {
        viewModelScope.launch {
            val result = repo.importScriptFromJson(rawJson)
            result.onSuccess { name ->
                _statusBanner.value = "Script '$name' import ho gaya."
                _activeSheet.value = ActiveSheet.NONE
            }.onFailure { err ->
                _statusBanner.value = "Import error: ${err.localizedMessage ?: "Invalid JSON"}"
            }
        }
    }

    fun addAutoReplyRule(keyword: String, reply: String) = viewModelScope.launch {
        repo.addAutoReplyRule(keyword, reply)
        _statusBanner.value = "Auto-reply rule add ho gaya!"
    }

    fun toggleAutoReplyRule(rule: AutoReplyRuleEntity) = viewModelScope.launch {
        repo.toggleAutoReplyRule(rule)
    }

    fun deleteAutoReplyRule(id: Long) = viewModelScope.launch {
        repo.deleteAutoReplyRule(id)
    }

    fun clearAutoReplyLogs() = viewModelScope.launch {
        repo.clearAutoReplyLogs()
    }

    fun testAiAutoReply(sender: String, incoming: String) {
        if (incoming.isBlank()) return
        viewModelScope.launch {
            _autoReplyTestLoading.value = true
            _autoReplyTestOutput.value = null
            try {
                val reply = aiEngine.generateAutoReply(
                    sender = sender.ifBlank { "Dost" },
                    incomingMessage = incoming,
                    mode = userPrefs.value.autoReplyMode,
                    persona = userPrefs.value.persona
                )
                _autoReplyTestOutput.value = reply
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Auto-reply test error", e)
                _autoReplyTestOutput.value = "Error: ${e.localizedMessage ?: "Try again"}"
            } finally {
                _autoReplyTestLoading.value = false
            }
        }
    }

    fun sendQuickWhatsApp(phoneOrName: String, message: String) {
        val cleanMsg = com.example.ai.stripEmojisAndHearts(message)
        PhoneActionExecutor.executeAction(
            context = context,
            action = AgentAction.SendWhatsApp(
                recipientName = phoneOrName,
                phone = phoneOrName.filter { it.isDigit() || it == '+' },
                message = cleanMsg
            ),
            findScriptByName = { null },
            onStatus = { _statusBanner.value = it }
        )
    }

    fun triggerQuickMedia(command: String, query: String = "") {
        when (command) {
            "YOUTUBE" -> PhoneActionExecutor.playYouTubeSearch(context, query.ifBlank { "Trending Hindi lo-fi songs" })
            "MUSIC" -> PhoneActionExecutor.playMusicSearch(context, query.ifBlank { "Romantic Hindi hits" })
            else -> PhoneActionExecutor.controlMedia(context, command)
        }
    }

    fun triggerAccessibilityAction(action: AgentAction) {
        val msg = PhoneActionExecutor.executeAction(
            context = context,
            action = action,
            findScriptByName = { null },
            onStatus = { _statusBanner.value = it }
        )
        if (msg != null) _statusBanner.value = msg
    }
}
