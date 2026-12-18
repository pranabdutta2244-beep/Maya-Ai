package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.MayaTopBar
import com.example.ui.components.NeumorphicCard
import com.example.ui.components.PrimaryGradientButton
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.IceBackground
import com.example.ui.theme.IceBackgroundBottom
import com.example.ui.theme.IceBlueDeep
import com.example.ui.theme.IceChipBlueBg
import com.example.ui.theme.IceChipBlueText
import com.example.ui.theme.IceInkPrimary
import com.example.ui.theme.IceInkSecondary

@Composable
fun ScanScreen(
    selectedBitmap: Bitmap?,
    scanResult: String,
    isLoading: Boolean,
    errorMessage: String?,
    hasUnreadAlerts: Boolean,
    onMenuClick: () -> Unit,
    onBellClick: () -> Unit,
    onPickPhoto: () -> Unit,
    onTakePhoto: () -> Unit,
    onAnalyze: (String) -> Unit
) {
    var question by remember { mutableStateOf("Is screen me kya hai aur kya reply/click karna chahiye?") }

    val presets = listOf(
        "WhatsApp chat ka reply suggest karo",
        "Kahan click karun?",
        "Hinglish me explain karo"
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
        ) {
            MayaTopBar(
                title = "Scan & Dekho",
                darkGlass = false,
                hasNotificationDot = hasUnreadAlerts,
                onMenuClick = onMenuClick,
                onNotificationClick = onBellClick
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    NeumorphicCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (selectedBitmap != null) {
                                Image(
                                    bitmap = selectedBitmap.asImageBitmap(),
                                    contentDescription = "Selected screenshot or photo",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color(0xFFD8E5FA))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(IceChipBlueBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = IceBlueDeep,
                                            modifier = Modifier.size(38.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Screenshot ya photo dikhao",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = IceInkPrimary
                                        )
                                        Text(
                                            text = "Maya padhkar reply ya tap guide degi",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = IceInkSecondary
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = IceChipBlueBg,
                                    onClick = onPickPhoto,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("scan_pick_photo")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PhotoLibrary,
                                            contentDescription = null,
                                            tint = IceChipBlueText,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Gallery", color = IceChipBlueText, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = IceChipBlueBg,
                                    onClick = onTakePhoto,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("scan_take_photo")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CameraAlt,
                                            contentDescription = null,
                                            tint = IceChipBlueText,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Camera", color = IceChipBlueText, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEach { p ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                onClick = { question = p },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = p,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IceInkPrimary,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        label = { Text("Maya se kya poochhna hai?") },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("scan_question_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PrimaryGradientButton(
                        text = if (isLoading) "Scan ho raha hai..." else "Maya se scan karwao",
                        icon = Icons.Rounded.AutoAwesome,
                        enabled = selectedBitmap != null && !isLoading,
                        testTag = "scan_analyze_button",
                        onClick = { onAnalyze(question) }
                    )
                }

                if (isLoading && scanResult.isBlank()) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = IceBlueDeep)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Maya photo dekh rahi hai...", color = IceInkSecondary)
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CoralAlert.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage,
                                color = CoralAlert,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                if (scanResult.isNotBlank()) {
                    item {
                        NeumorphicCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Maya ne dekha:",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = IceChipBlueText
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = scanResult,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = IceInkPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
