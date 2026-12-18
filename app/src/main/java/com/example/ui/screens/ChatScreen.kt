package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ChatMessageEntity
import com.example.data.MayaPersona
import com.example.ui.components.MayaTopBar
import com.example.ui.components.NeumorphicCard
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.IceBackground
import com.example.ui.theme.IceBackgroundBottom
import com.example.ui.theme.IceBlueAccent
import com.example.ui.theme.IceBlueDeep
import com.example.ui.theme.IceCardHighlight
import com.example.ui.theme.IceCardSurface
import com.example.ui.theme.IceChipBlueBg
import com.example.ui.theme.IceChipBlueText
import com.example.ui.theme.IceInkPrimary
import com.example.ui.theme.IceInkSecondary
import com.example.viewmodel.AiRunState

@Composable
fun ChatScreen(
    messages: List<ChatMessageEntity>,
    persona: MayaPersona,
    aiState: AiRunState,
    ttsEnabled: Boolean,
    hasUnreadAlerts: Boolean,
    onMenuClick: () -> Unit,
    onBellClick: () -> Unit,
    onToggleTts: (Boolean) -> Unit,
    onClearChat: () -> Unit,
    onSendMessage: (String) -> Unit,
    onMicClick: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, aiState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val quickCommands = listOf(
        "Aaj mera mood kaisa lag raha hai?",
        "YouTube par romantic lo-fi video chalao",
        "Skip Ad kar do",
        "Niche scroll karo",
        "WhatsApp me Rahul ko message bhejo Hi kaise ho",
        "Mummy ko call karo"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(IceBackground, IceBackgroundBottom)))
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .padding(bottom = 96.dp)
        ) {
            MayaTopBar(
                title = "Chat with Maya",
                darkGlass = false,
                hasNotificationDot = hasUnreadAlerts,
                onMenuClick = onMenuClick,
                onNotificationClick = onBellClick
            )

            // Persona + TTS + Clear strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = IceChipBlueBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_maya_orb),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = persona.title,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = IceChipBlueText
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = { onToggleTts(!ttsEnabled) },
                    modifier = Modifier.testTag("chat_tts_toggle")
                ) {
                    Icon(
                        imageVector = if (ttsEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = if (ttsEnabled) "Voice reply ON" else "Voice reply OFF",
                        tint = if (ttsEnabled) IceBlueDeep else IceInkSecondary
                    )
                }
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier.testTag("chat_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = "Clear chat",
                        tint = IceInkSecondary
                    )
                }
            }

            // Messages list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        NeumorphicCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_maya_orb),
                                    contentDescription = "Maya smiling",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Hey! Main Maya hoon",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = IceInkPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Mujhse dil khol kar baat karo, ya bolo: video chalao, Skip Ad karo, ya WhatsApp par kisi ko message bhejo!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IceInkSecondary
                                )
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    ChatBubble(msg)
                }

                if (aiState is AiRunState.Streaming) {
                    item {
                        ChatBubble(
                            ChatMessageEntity(
                                id = -1L,
                                isUser = false,
                                text = aiState.text
                            )
                        )
                    }
                }

                if (aiState is AiRunState.Thinking) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = IceBlueDeep
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Maya likh rahi hai...",
                                style = MaterialTheme.typography.labelMedium,
                                color = IceInkSecondary
                            )
                        }
                    }
                }

                if (aiState is AiRunState.Error) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CoralAlert.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CoralAlert,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Quick Hinglish command chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickCommands.forEach { cmd ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = IceCardSurface,
                        border = BorderStroke(1.dp, IceCardHighlight),
                        onClick = { onSendMessage(cmd) },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cmd,
                                style = MaterialTheme.typography.labelMedium,
                                color = IceInkPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Chat composer bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .height(54.dp),
                shape = RoundedCornerShape(28.dp),
                color = IceCardSurface,
                border = BorderStroke(1.2.dp, IceCardHighlight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onMicClick,
                        modifier = Modifier.testTag("chat_mic_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Voice input",
                            tint = IceBlueDeep
                        )
                    }
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (input.isEmpty()) {
                            Text(
                                text = "Maya ko bolo ya likho...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = IceInkSecondary
                            )
                        }
                        BasicTextField(
                            value = input,
                            onValueChange = { input = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = IceInkPrimary),
                            cursorBrush = SolidColor(IceBlueDeep),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (input.isNotBlank()) {
                                        onSendMessage(input)
                                        input = ""
                                    }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("chat_text_input")
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = IceBlueAccent,
                        onClick = {
                            if (input.isNotBlank()) {
                                onSendMessage(input)
                                input = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_send_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send message",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessageEntity) {
    val isUser = message.isUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isUser) {
            Image(
                painter = painterResource(id = R.drawable.img_maya_orb),
                contentDescription = "Maya",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Column(
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = if (isUser) 20.dp else 6.dp,
                    bottomEnd = if (isUser) 6.dp else 20.dp
                ),
                color = if (isUser) IceBlueDeep else IceCardSurface,
                border = if (isUser) null else BorderStroke(1.dp, IceCardHighlight)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
                    color = if (isUser) Color.White else IceInkPrimary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
            if (!message.actionBadge.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = IceChipBlueBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = IceChipBlueText,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = message.actionBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = IceChipBlueText
                        )
                    }
                }
            }
        }
    }
}
