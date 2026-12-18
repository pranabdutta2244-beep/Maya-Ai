package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AgentAction
import com.example.data.AutoReplyLogEntity
import com.example.data.AutoReplyMode
import com.example.data.AutoReplyRuleEntity
import com.example.data.DEFAULT_MOODS
import com.example.data.GirlfriendVoice
import com.example.data.JournalEntryEntity
import com.example.data.MayaPersona
import com.example.data.MayaRepository
import com.example.data.MayaUserPrefs
import com.example.data.PermissionStatusSnapshot
import com.example.data.ScriptStep
import com.example.data.TouchScriptEntity
import com.example.services.PermissionHelper
import com.example.ui.components.NeumorphicCard
import com.example.ui.components.PrimaryGradientButton
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.IceBackground
import com.example.ui.theme.IceBlueAccent
import com.example.ui.theme.IceBlueDeep
import com.example.ui.theme.IceCardSurface
import com.example.ui.theme.IceChipBlueBg
import com.example.ui.theme.IceChipBlueText
import com.example.ui.theme.IceInkPrimary
import com.example.ui.theme.IceInkSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MayaMenuSheet(
    prefs: MayaUserPrefs,
    permissions: PermissionStatusSnapshot,
    backgroundRunning: Boolean,
    isSpeakingVoice: Boolean,
    onDismiss: () -> Unit,
    onOpenSetup: () -> Unit,
    onOpenAutoReply: () -> Unit,
    onPersonaSelect: (MayaPersona) -> Unit,
    onToggleTts: (Boolean) -> Unit,
    onToggleAiVoice: (Boolean) -> Unit,
    onSelectGirlfriendVoice: (GirlfriendVoice) -> Unit,
    onVoicePitchChange: (Float) -> Unit,
    onVoiceRateChange: (Float) -> Unit,
    onTestVoice: () -> Unit,
    onToggleBackgroundMode: (Boolean) -> Unit,
    onQuickAccessibility: (AgentAction) -> Unit
) {
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = IceBackground,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.img_maya_orb),
                    contentDescription = "Maya avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Maya Control Center", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                    Text("Hey ${prefs.userName} · ${prefs.persona.title}", color = IceInkSecondary)
                }
            }

            // Persona chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MayaPersona.entries.forEach { persona ->
                    FilterChip(
                        selected = prefs.persona == persona,
                        onClick = { onPersonaSelect(persona) },
                        label = { Text(persona.title.substringBefore(" ")) }
                    )
                }
            }

            NeumorphicCard(onClick = onOpenSetup, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null, tint = IceBlueDeep)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Setup Wizard (Step 1-3)", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                        Text("Permissions, battery, overlay aur default assistant", color = IceInkSecondary)
                    }
                }
            }

            NeumorphicCard(onClick = onOpenAutoReply, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = IceBlueDeep)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("WhatsApp Auto-Reply Hub", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                        Text("Rules, AI replies aur live notification inbox", color = IceInkSecondary)
                    }
                    StatusPillBadge(isDone = permissions.notificationListenerEnabled)
                }
            }

            NeumorphicCard(
                onClick = { PermissionHelper.openAccessibilitySettings(context) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, tint = IceBlueDeep)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Touch & Skip Control", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                        Text("Accessibility ON hone par Maya tap/skip/scroll karegi", color = IceInkSecondary)
                    }
                    StatusPillBadge(isDone = permissions.accessibilityEnabled)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = IceChipBlueBg,
                    onClick = { onQuickAccessibility(AgentAction.SkipAd) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.FastForward, contentDescription = null, tint = IceChipBlueText, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Skip Ad", color = IceChipBlueText, fontWeight = FontWeight.SemiBold)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = IceChipBlueBg,
                    onClick = { onQuickAccessibility(AgentAction.Swipe("UP")) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Scroll Up", color = IceChipBlueText, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            NeumorphicCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Background me chalao", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                            Text(
                                if (backgroundRunning) "Abhi background me active hai" else "App band karne par bhi ready rahegi",
                                color = if (backgroundRunning) Color(0xFF148A5A) else IceInkSecondary
                            )
                        }
                        Switch(
                            checked = prefs.backgroundModeEnabled,
                            onCheckedChange = onToggleBackgroundMode,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = IceBlueAccent),
                            modifier = Modifier.testTag("toggle_background_mode")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Maya ki awaaz (Voice TTS)", fontWeight = FontWeight.SemiBold, color = IceInkPrimary)
                        Switch(
                            checked = prefs.ttsEnabled,
                            onCheckedChange = onToggleTts,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = IceBlueAccent)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Girlfriend HD AI Voice", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                            Text("Natural human-jaisi meethi female awaaz", color = IceInkSecondary)
                        }
                        Switch(
                            checked = prefs.aiVoiceEnabled,
                            onCheckedChange = onToggleAiVoice,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = IceBlueAccent),
                            modifier = Modifier.testTag("toggle_ai_voice")
                        )
                    }

                    Text("Awaaz style chuno:", fontWeight = FontWeight.SemiBold, color = IceInkPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GirlfriendVoice.entries.forEach { voice ->
                            FilterChip(
                                selected = prefs.girlfriendVoice == voice,
                                onClick = { onSelectGirlfriendVoice(voice) },
                                label = { Text(voice.label) },
                                modifier = Modifier.testTag("voice_chip_${voice.name.lowercase()}")
                            )
                        }
                    }

                    Text("Backup Phone Pitch: ${"%.2f".format(prefs.voicePitch)}", color = IceInkSecondary)
                    Slider(
                        value = prefs.voicePitch,
                        onValueChange = onVoicePitchChange,
                        valueRange = 0.90f..1.40f,
                        colors = SliderDefaults.colors(thumbColor = IceBlueDeep, activeTrackColor = IceBlueAccent)
                    )
                    Text("Backup Phone Speed: ${"%.2f".format(prefs.voiceRate)}", color = IceInkSecondary)
                    Slider(
                        value = prefs.voiceRate,
                        onValueChange = onVoiceRateChange,
                        valueRange = 0.80f..1.30f,
                        colors = SliderDefaults.colors(thumbColor = IceBlueDeep, activeTrackColor = IceBlueAccent)
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = IceChipBlueBg,
                        onClick = onTestVoice,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("test_sweet_voice_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = IceChipBlueText, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (isSpeakingVoice) "Bol rahi hoon..." else "Girlfriend Voice Suno",
                                color = IceChipBlueText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoReplyHubSheet(
    prefs: MayaUserPrefs,
    permissions: PermissionStatusSnapshot,
    rules: List<AutoReplyRuleEntity>,
    logs: List<AutoReplyLogEntity>,
    testOutput: String?,
    testLoading: Boolean,
    onDismiss: () -> Unit,
    onToggleAutoReply: (Boolean) -> Unit,
    onSelectMode: (AutoReplyMode) -> Unit,
    onAddRule: (String, String) -> Unit,
    onToggleRule: (AutoReplyRuleEntity) -> Unit,
    onDeleteRule: (Long) -> Unit,
    onClearLogs: () -> Unit,
    onTestAiReply: (String, String) -> Unit,
    onSendWhatsApp: (String, String) -> Unit
) {
    val context = LocalContext.current
    var kw by remember { mutableStateOf("") }
    var rp by remember { mutableStateOf("") }
    var waPhone by remember { mutableStateOf("") }
    var waMsg by remember { mutableStateOf("Hi! Kya chal raha hai?") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = IceBackground,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("WhatsApp & Auto-Reply Hub", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                NeumorphicCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Reply Mode", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                            Text(
                                if (permissions.notificationListenerEnabled) "Notification access chalu hai"
                                else "On karne ke liye Notification access do",
                                color = if (permissions.notificationListenerEnabled) Color(0xFF148A5A) else CoralAlert
                            )
                        }
                        Switch(
                            checked = prefs.autoReplyEnabled,
                            onCheckedChange = {
                                onToggleAutoReply(it)
                                if (it && !permissions.notificationListenerEnabled) {
                                    PermissionHelper.openNotificationListenerSettings(context)
                                }
                            },
                            modifier = Modifier.testTag("toggle_auto_reply")
                        )
                    }
                }
                if (!permissions.notificationListenerEnabled) {
                    Spacer(modifier = Modifier.height(6.dp))
                    PrimaryGradientButton(
                        text = "Notification access ON karo",
                        icon = Icons.Rounded.NotificationsActive,
                        testTag = "enable_notif_listener_btn",
                        onClick = { PermissionHelper.openNotificationListenerSettings(context) }
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AutoReplyMode.entries.forEach { mode ->
                        FilterChip(
                            selected = prefs.autoReplyMode == mode,
                            onClick = { onSelectMode(mode) },
                            label = { Text(mode.title) }
                        )
                    }
                }
            }

            // Direct WhatsApp message sender
            item {
                NeumorphicCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Direct WhatsApp Message Bhejo", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                        OutlinedTextField(
                            value = waPhone,
                            onValueChange = { waPhone = it },
                            label = { Text("Phone number ya naam (e.g. 9876543210)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = waMsg,
                            onValueChange = { waMsg = it },
                            label = { Text("Message") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = IceChipBlueBg,
                                onClick = { onTestAiReply(waPhone, waMsg) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (testLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    } else {
                                        Text("AI Reply Test", color = IceChipBlueText, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = IceBlueDeep,
                                onClick = { onSendWhatsApp(waPhone, waMsg) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("send_whatsapp_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("WhatsApp Bhejo", color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        if (!testOutput.isNullOrBlank()) {
                            Text("AI Draft: $testOutput", color = IceChipBlueText, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // Custom rules
            item {
                Text("Custom Keyword Rules", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = kw,
                        onValueChange = { kw = it },
                        label = { Text("Keyword") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                    OutlinedTextField(
                        value = rp,
                        onValueChange = { rp = it },
                        label = { Text("Reply") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    IconButton(onClick = {
                        onAddRule(kw, rp)
                        kw = ""
                        rp = ""
                    }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add rule", tint = IceBlueDeep)
                    }
                }
            }

            items(rules, key = { "rule_${it.id}" }) { rule ->
                NeumorphicCard(cornerRadius = 18, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("\"${rule.triggerKeyword}\"", fontWeight = FontWeight.Bold, color = IceChipBlueText)
                            Text(rule.replyTemplate, color = IceInkPrimary)
                        }
                        Switch(checked = rule.isEnabled, onCheckedChange = { onToggleRule(rule) })
                        IconButton(onClick = { onDeleteRule(rule.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete rule", tint = IceInkSecondary)
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Messages & Replies (${logs.size})", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                    if (logs.isNotEmpty()) {
                        TextButton(onClick = onClearLogs) { Text("Clear") }
                    }
                }
                if (logs.isEmpty()) {
                    Text(
                        "Abhi koi WhatsApp/SMS log nahi hai. Notification access ON karke dekho.",
                        color = IceInkSecondary
                    )
                }
            }

            items(logs, key = { "log_${it.id}" }) { log ->
                NeumorphicCard(cornerRadius = 18, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("${log.sender} · ${log.appName}", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                            Text(log.status, color = IceChipBlueText)
                        }
                        Text("In: ${log.incomingText}", color = IceInkSecondary)
                        Text("Out: ${log.replySent}", color = IceInkPrimary, fontWeight = FontWeight.Medium)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GaaneMusicSheet(
    onDismiss: () -> Unit,
    onMediaCommand: (String, String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = IceBackground) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = IceBlueDeep)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Gaane & Video Control", fontWeight = FontWeight.Bold, color = IceInkPrimary)
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Gaana ya video search karo (e.g. Arijit Singh lo-fi)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = IceBlueDeep,
                    onClick = { onMediaCommand("YOUTUBE", query) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("YouTube Video", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = IceChipBlueBg,
                    onClick = { onMediaCommand("MUSIC", query) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Music App", color = IceChipBlueText, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = { onMediaCommand("PREV", "") }) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = IceInkPrimary)
                }
                IconButton(onClick = { onMediaCommand("PLAY_PAUSE", "") }) {
                    Icon(Icons.Rounded.Pause, contentDescription = "Play/Pause", tint = IceBlueDeep)
                }
                IconButton(onClick = { onMediaCommand("NEXT", "") }) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = IceInkPrimary)
                }
                IconButton(onClick = { onMediaCommand("VOLUME_UP", "") }) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = "Volume Up", tint = IceInkPrimary)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PadhaiSheet(
    answer: String,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onAsk: (String) -> Unit
) {
    var topic by remember { mutableStateOf("") }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = IceBackground,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Padhai Buddy", fontWeight = FontWeight.Bold, color = IceInkPrimary)
            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("Koi bhi topic ya sawal pucho") },
                modifier = Modifier.fillMaxWidth()
            )
            PrimaryGradientButton(
                text = if (isLoading) "Samjha rahi hoon..." else "Simple Hinglish me samjhao",
                icon = Icons.Rounded.AutoAwesome,
                enabled = topic.isNotBlank() && !isLoading,
                testTag = "padhai_ask_button",
                onClick = { onAsk(topic) }
            )
            if (answer.isNotBlank()) {
                NeumorphicCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = answer,
                        color = IceInkPrimary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalSheet(
    entries: List<JournalEntryEntity>,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
    onDelete: (Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = IceBackground,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("Mera Journal", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Heading") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Aaj dil me kya hai?") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                PrimaryGradientButton(
                    text = "Save + Maya ka note lo",
                    enabled = body.isNotBlank(),
                    testTag = "journal_save_btn",
                    onClick = {
                        onSave(title, body)
                        title = ""
                        body = ""
                    }
                )
            }
            items(entries, key = { it.id }) { entry ->
                NeumorphicCard(cornerRadius = 20, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(entry.title, fontWeight = FontWeight.Bold, color = IceInkPrimary, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onDelete(entry.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete entry", tint = IceInkSecondary)
                            }
                        }
                        Text(entry.body, color = IceInkPrimary)
                        if (!entry.aiNote.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Maya: ${entry.aiNote}", color = IceChipBlueText, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodPickerSheet(
    selectedIndex: Int,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = IceBackground) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Aaj kaisa feel ho raha hai?", fontWeight = FontWeight.Bold, color = IceInkPrimary)
            DEFAULT_MOODS.forEachIndexed { idx, mood ->
                NeumorphicCard(
                    cornerRadius = 18,
                    onClick = {
                        onSelect(idx)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(mood.label, fontWeight = FontWeight.Bold, color = IceInkPrimary, modifier = Modifier.weight(1f))
                        Text(mood.subtitle, color = IceInkSecondary)
                        if (idx == selectedIndex) {
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusPillBadge(isDone = true)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerSheet(
    currentCity: String,
    onDismiss: () -> Unit,
    onSaveCity: (String) -> Unit
) {
    var city by remember { mutableStateOf(currentCity) }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = IceBackground) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Mausam ke liye sheher batao", fontWeight = FontWeight.Bold, color = IceInkPrimary)
            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("City name (e.g. Mumbai, Delhi, Patna)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            PrimaryGradientButton(
                text = "Live mausam lao",
                testTag = "city_save_button",
                onClick = {
                    onSaveCity(city)
                    onDismiss()
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScriptEditorSheet(
    editing: TouchScriptEntity?,
    onDismiss: () -> Unit,
    onSave: (Long, String, String, String, List<ScriptStep>) -> Unit
) {
    var name by remember(editing) { mutableStateOf(editing?.name.orEmpty()) }
    var category by remember(editing) { mutableStateOf(editing?.category ?: "automation") }
    var desc by remember(editing) { mutableStateOf(editing?.description.orEmpty()) }
    val steps = remember(editing) {
        mutableStateListOf<ScriptStep>().apply {
            if (editing != null) {
                addAll(MayaRepository.parseStepsJson(editing.stepsJson))
            } else {
                add(ScriptStep("OPEN_APP", "YouTube", delayMs = 1500))
                add(ScriptStep("SKIP_AD", "Skip", delayMs = 900))
            }
        }
    }
    var newStepType by remember { mutableStateOf("TAP_TEXT") }
    var newStepValue by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = IceBackground,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(if (editing == null) "Naya Touch Script Banao" else "Touch Script Edit Karo", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Script naam") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category (automation, whatsapp, sawaal)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Short description") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }

            items(steps.size) { idx ->
                val st = steps[idx]
                NeumorphicCard(cornerRadius = 16, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${idx + 1}. ${st.displaySummary()}", modifier = Modifier.weight(1f), color = IceInkPrimary)
                        IconButton(onClick = { if (idx in steps.indices) steps.removeAt(idx) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove step", tint = CoralAlert)
                        }
                    }
                }
            }

            item {
                Text("Step add karo:", fontWeight = FontWeight.SemiBold, color = IceInkPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("OPEN_APP", "TAP_TEXT", "SWIPE", "TYPE_TEXT", "SKIP_AD").forEach { t ->
                        FilterChip(
                            selected = newStepType == t,
                            onClick = { newStepType = t },
                            label = { Text(t.substringBefore("_")) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newStepValue,
                        onValueChange = { newStepValue = it },
                        label = { Text("App / Button text / Text / UP or DOWN") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        steps.add(ScriptStep(newStepType, newStepValue.ifBlank { if (newStepType == "SWIPE") "UP" else "Skip" }))
                        newStepValue = ""
                    }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add step", tint = IceBlueDeep)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                PrimaryGradientButton(
                    text = "Touch Script Save Karo",
                    enabled = name.isNotBlank() && steps.isNotEmpty(),
                    testTag = "save_script_button",
                    onClick = { onSave(editing?.id ?: 0L, name, category, desc, steps.toList()) }
                )
                Spacer(modifier = Modifier.height(22.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScriptImportExportSheet(
    exportedJson: String,
    onDismiss: () -> Unit,
    onImportJson: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var pasteJson by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = IceBackground,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (exportedJson.isNotBlank()) {
                Text("Dusre mobile me bhejne ke liye Share karo", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                OutlinedTextField(
                    value = exportedJson,
                    onValueChange = {},
                    readOnly = true,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = IceChipBlueBg,
                        onClick = { clipboard.setText(AnnotatedString(exportedJson)) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Copy JSON", color = IceChipBlueText, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = IceBlueDeep,
                        onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, exportedJson)
                            }
                            runCatching { context.startActivity(Intent.createChooser(send, "Share Maya Touch Script")) }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            } else {
                Text("Dusre mobile ka Touch Script Import karo", fontWeight = FontWeight.Bold, color = IceInkPrimary)
                OutlinedTextField(
                    value = pasteJson,
                    onValueChange = { pasteJson = it },
                    label = { Text("JSON yahan paste karo") },
                    minLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                PrimaryGradientButton(
                    text = "Import Script",
                    enabled = pasteJson.isNotBlank(),
                    testTag = "confirm_import_script_btn",
                    onClick = { onImportJson(pasteJson) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceListeningSheet(
    isListening: Boolean,
    transcript: String,
    latestReply: String?,
    onDismiss: () -> Unit,
    onRetryListen: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E182D)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_maya_orb),
                contentDescription = "Maya listening",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(86.dp)
                    .clip(CircleShape)
            )
            Text(
                text = if (isListening) "Sun rahi hoon... bolo" else "Maya taiyaar hai",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            if (transcript.isNotBlank()) {
                Text("\"$transcript\"", color = Color(0xFF9AC9FF))
            }
            if (!latestReply.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF1A2A4A),
                    border = BorderStroke(1.dp, Color(0x4475B9FF))
                ) {
                    Text(
                        text = latestReply,
                        color = Color.White,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = IceBlueAccent,
                    onClick = onRetryListen,
                    modifier = Modifier.height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isListening) "Listening..." else "Dobara bolo", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close voice mode", tint = Color.White)
                }
            }
        }
    }
}
