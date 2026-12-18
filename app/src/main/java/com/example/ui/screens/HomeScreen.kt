package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DEFAULT_MOODS
import com.example.data.WeatherInfo
import com.example.ui.components.GlassCard
import com.example.ui.components.MayaTopBar
import com.example.ui.theme.MidnightCardBorder
import com.example.ui.theme.MidnightCardGlass
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightGlowBlue
import com.example.ui.theme.MidnightGlowCyan
import com.example.ui.theme.MidnightMid
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeScreen(
    userName: String,
    moodIndex: Int,
    autoReplyEnabled: Boolean,
    accessibilityConnected: Boolean,
    weatherInfo: WeatherInfo?,
    hasUnreadAlerts: Boolean,
    onMenuClick: () -> Unit,
    onBellClick: () -> Unit,
    onGaaneClick: () -> Unit,
    onPadhaiClick: () -> Unit,
    onJournalClick: () -> Unit,
    onWeatherClick: () -> Unit,
    onMoodClick: () -> Unit,
    onAttachClick: () -> Unit,
    onSendPrompt: (String) -> Unit
) {
    val calendar = remember { Calendar.getInstance() }
    val greeting = remember(calendar) {
        when (calendar.get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning,"
            in 12..16 -> "Good afternoon,"
            in 17..21 -> "Good evening,"
            else -> "Good night,"
        }
    }
    val dayNumber = remember(calendar) { SimpleDateFormat("dd", Locale.getDefault()).format(calendar.time) }
    val dayMonth = remember(calendar) { SimpleDateFormat("EEE, MMM", Locale.getDefault()).format(calendar.time) }
    val currentMood = DEFAULT_MOODS.getOrElse(moodIndex) { DEFAULT_MOODS.first() }
    var promptText by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MidnightMid, MidnightDeep, Color(0xFF0A1224))
                )
            )
    ) {
        // Full-body Maya companion hero artwork centered seamlessly
        Image(
            painter = painterResource(id = R.drawable.img_maya_companion),
            contentDescription = "Maya AI companion standing",
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 24.dp, bottom = 92.dp)
        )

        // Subtle atmospheric gradient scrim for legibility behind text & glass cards
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to MidnightMid.copy(alpha = 0.65f),
                        0.22f to Color.Transparent,
                        0.55f to Color.Transparent,
                        0.76f to MidnightDeep.copy(alpha = 0.80f),
                        1.0f to MidnightDeep.copy(alpha = 0.96f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .padding(bottom = 96.dp)
        ) {
            MayaTopBar(
                title = "Maya",
                darkGlass = true,
                hasNotificationDot = hasUnreadAlerts,
                onMenuClick = onMenuClick,
                onNotificationClick = onBellClick
            )

            // Greeting + Status/Auto-Reply Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp
                        ),
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 31.sp),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                GlassCard(
                    cornerRadius = 18,
                    onClick = onBellClick,
                    modifier = Modifier.testTag("home_status_pill")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = if (autoReplyEnabled || accessibilityConnected) MidnightGlowCyan else Color(0xFFFFB86B),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (autoReplyEnabled) "ON" else "1",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Text(
                            text = if (autoReplyEnabled) "Auto-Reply" else "Energy",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Quick Action Chips: Gaane | Padhai | Journal (matches Screenshot 1)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickGlassChip(
                    label = "Gaane",
                    icon = Icons.Rounded.MusicNote,
                    testTag = "chip_gaane",
                    onClick = onGaaneClick,
                    modifier = Modifier.weight(1f)
                )
                QuickGlassChip(
                    label = "Padhai",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    testTag = "chip_padhai",
                    onClick = onPadhaiClick,
                    modifier = Modifier.weight(1f)
                )
                QuickGlassChip(
                    label = "Journal",
                    icon = Icons.Rounded.Edit,
                    testTag = "chip_journal",
                    onClick = onJournalClick,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3 Bento Glass Cards: Mausam | Aaj | Mood (matches Screenshot 1)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Mausam Card (Live Open-Meteo or Set City prompt)
                GlassCard(
                    cornerRadius = 22,
                    onClick = onWeatherClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(116.dp)
                        .testTag("card_mausam")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Mausam",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        if (weatherInfo != null) {
                            Column {
                                Text(
                                    text = "${weatherInfo.temperatureC}°",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 23.sp),
                                    color = Color.White
                                )
                                Text(
                                    text = weatherInfo.condition,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f),
                                    maxLines = 1
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.WaterDrop,
                                        contentDescription = null,
                                        tint = MidnightGlowCyan,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "${weatherInfo.humidityPercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                }
                            }
                        } else {
                            Column {
                                Text(
                                    text = "City",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "Tap to set",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MidnightGlowCyan
                                )
                            }
                        }
                    }
                }

                // Aaj Card (Live Clock Date)
                GlassCard(
                    cornerRadius = 22,
                    modifier = Modifier
                        .weight(1f)
                        .height(116.dp)
                        .testTag("card_aaj")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Aaj",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Column {
                            Text(
                                text = dayNumber,
                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 23.sp),
                                color = Color.White
                            )
                            Text(
                                text = dayMonth,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }

                // Mood Card (Interactive)
                GlassCard(
                    cornerRadius = 22,
                    onClick = onMoodClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(116.dp)
                        .testTag("card_mood")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(64.dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(MidnightGlowCyan.copy(alpha = 0.28f), Color.Transparent)
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Mood,
                                    contentDescription = null,
                                    tint = MidnightGlowCyan,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Mood",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                            Column {
                                Text(
                                    text = currentMood.label,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = currentMood.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.75f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Inline frosted input bar: "Maya se kuch bhi poochho..." (matches Screenshot 1)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(54.dp),
                shape = RoundedCornerShape(28.dp),
                color = MidnightCardGlass,
                border = BorderStroke(1.dp, MidnightCardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onAttachClick,
                        modifier = Modifier.testTag("home_attach_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AttachFile,
                            contentDescription = "Photo attach karo",
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (promptText.isEmpty()) {
                            Text(
                                text = "Maya se kuch bhi poochho...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.56f),
                                maxLines = 1
                            )
                        }
                        BasicTextField(
                            value = promptText,
                            onValueChange = { promptText = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                            cursorBrush = SolidColor(MidnightGlowCyan),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (promptText.isNotBlank()) {
                                        onSendPrompt(promptText)
                                        promptText = ""
                                    }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_prompt_input")
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MidnightGlowBlue.copy(alpha = if (promptText.isNotBlank()) 0.9f else 0.35f),
                        onClick = {
                            if (promptText.isNotBlank()) {
                                onSendPrompt(promptText)
                                promptText = ""
                            } else {
                                onSendPrompt("Hi Maya, aaj kaisi ho?")
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_send_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send prompt to Maya",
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
private fun QuickGlassChip(
    label: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        color = MidnightCardGlass,
        border = BorderStroke(1.dp, MidnightCardBorder),
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MidnightGlowCyan,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
