package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MayaPersona
import com.example.data.PermissionStatusSnapshot
import com.example.services.PermissionHelper
import com.example.ui.components.NeumorphicCard
import com.example.ui.components.PrimaryGradientButton
import com.example.ui.components.SoftIconBadge
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.IceBackground
import com.example.ui.theme.IceBackgroundBottom
import com.example.ui.theme.IceBlueAccent
import com.example.ui.theme.IceBlueDeep
import com.example.ui.theme.IceCardHighlight
import com.example.ui.theme.IceCardSurface
import com.example.ui.theme.IceInkPrimary
import com.example.ui.theme.IceInkSecondary

private data class SetupRowModel(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val isGranted: Boolean,
    val onClick: (() -> Unit)? = null
)

@Composable
fun OnboardingScreen(
    step: Int,
    userName: String,
    selectedPersona: MayaPersona,
    permissions: PermissionStatusSnapshot,
    onNameChange: (String) -> Unit,
    onPersonaSelect: (MayaPersona) -> Unit,
    onRequestAllPermissions: () -> Unit,
    onNextStep: () -> Unit,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    var localName by remember(userName) { mutableStateOf(if (userName == "dost") "" else userName) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(IceBackground, IceBackgroundBottom)))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            // Header row matching Screenshots 2, 3, 5, 6
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.img_maya_launcher),
                    contentDescription = "Maya app icon",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Maya set up karo",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                        color = IceInkPrimary
                    )
                    Text(
                        text = "Step $step / 3",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IceInkSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            // Segmented progress bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(3) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (idx < step) IceBlueAccent else Color(0xFFCDDDF4)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            when (step) {
                1 -> {
                    Text(
                        text = "Apni AI dost se milo",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IceInkPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Apna naam aur Maya ka baat karne ka style chuno. Baad me bhi badal sakte ho.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = IceInkSecondary
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        item {
                            NeumorphicCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_maya_orb),
                                        contentDescription = "Maya companion avatar",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Tumhara naam / nickname",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = IceInkPrimary
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedTextField(
                                            value = localName,
                                            onValueChange = {
                                                localName = it
                                                onNameChange(it)
                                            },
                                            placeholder = { Text("Jaise: Rahul, Jaan, Dost...") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(16.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = IceBlueDeep,
                                                unfocusedBorderColor = Color(0xFFCBDCF5),
                                                focusedTextColor = IceInkPrimary,
                                                unfocusedTextColor = IceInkPrimary,
                                                focusedContainerColor = Color.White,
                                                unfocusedContainerColor = Color.White.copy(alpha = 0.8f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("onboarding_name_input")
                                        )
                                    }
                                }
                            }
                        }

                        items(MayaPersona.entries) { persona ->
                            val isSelected = persona == selectedPersona
                            NeumorphicCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("persona_${persona.name.lowercase()}"),
                                onClick = { onPersonaSelect(persona) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = persona.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = IceInkPrimary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = persona.subtitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = IceInkSecondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    StatusPillBadge(isDone = isSelected, pendingLabel = "Chuno")
                                }
                            }
                        }
                    }

                    PrimaryGradientButton(
                        text = "Aage badho",
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        testTag = "onboarding_step1_next",
                        onClick = onNextStep
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }

                2 -> {
                    Text(
                        text = "Maya ko apna phone use karne do",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IceInkPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Ek tap — Android ek ek karke sab poochega. Sirf microphone zaroori hai; baaki se wo kaam ki banti hai.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = IceInkSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val rows = listOf(
                        SetupRowModel("Microphone", "Taaki tum Maya se baat kar sako. Zaroori hai.", Icons.Rounded.Mic, permissions.microphone),
                        SetupRowModel("Camera", "Taaki wo photo le sake ya jo tum phone se dikhao wo dekh sake.", Icons.Rounded.CameraAlt, permissions.camera),
                        SetupRowModel("Phone calls", "Taaki wo tumhare liye call laga sake.", Icons.Rounded.Call, permissions.phoneCalls),
                        SetupRowModel("Contacts", "Taaki sirf naam kaafi ho — number wo khud dhoondh legi.", Icons.Rounded.Contacts, permissions.contacts),
                        SetupRowModel("SMS", "Taaki wo text message bhej sake.", Icons.Rounded.Sms, permissions.sms),
                        SetupRowModel("Location", "Mausam, raasta, aur tum kahan ho.", Icons.Rounded.LocationOn, permissions.location),
                        SetupRowModel("Gallery aur files", "Zero-permission Photo Picker se safely photo chune.", Icons.Rounded.PhotoLibrary, true),
                        SetupRowModel("Call uthana aur sambhalna", "Taaki wo bata sake kaun call kar raha hai.", Icons.Rounded.HeadsetMic, permissions.phoneState),
                        SetupRowModel("Bluetooth", "Taaki uski awaaz tumhare earbuds ya speaker par aaye.", Icons.Rounded.Bluetooth, permissions.bluetooth)
                    )

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(rows) { row ->
                            PermissionNeumorphicRow(row)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    PrimaryGradientButton(
                        text = "Sab allow karo",
                        icon = Icons.Rounded.Check,
                        testTag = "onboarding_allow_all",
                        onClick = onRequestAllPermissions
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("onboarding_step2_next"),
                        shape = RoundedCornerShape(26.dp),
                        color = IceCardSurface,
                        border = BorderStroke(1.2.dp, IceCardHighlight),
                        onClick = onNextStep
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = IceBlueDeep,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Aage badho",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = IceInkPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                else -> {
                    Text(
                        text = "Maya ko background me zinda rakho",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IceInkPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Battery zaroori hai — baaki options se Maya WhatsApp auto-reply aur screen touch scripts chala pati hai.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = IceInkSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val specialRows = listOf(
                        SetupRowModel(
                            title = "Battery — optimisation band",
                            subtitle = "Iske bina phone background me Maya ko band kar deta hai. Tap karo, phir Allow chuno.",
                            icon = Icons.Rounded.BatteryChargingFull,
                            isGranted = permissions.batteryUnrestricted,
                            onClick = { PermissionHelper.openBatteryOptimizationSettings(context) }
                        ),
                        SetupRowModel(
                            title = "Dusre apps ke upar dikhna",
                            subtitle = "Taaki uska orb tum jo bhi kar rahe ho uske upar tair sake.",
                            icon = Icons.Rounded.Layers,
                            isGranted = permissions.overlayAllowed,
                            onClick = { PermissionHelper.openOverlaySettings(context) }
                        ),
                        SetupRowModel(
                            title = "Notification access",
                            subtitle = "WhatsApp messages padhne aur auto-reply karne ke liye. List me \"Maya\" on karo.",
                            icon = Icons.Rounded.NotificationsActive,
                            isGranted = permissions.notificationListenerEnabled,
                            onClick = { PermissionHelper.openNotificationListenerSettings(context) }
                        ),
                        SetupRowModel(
                            title = "Accessibility service",
                            subtitle = "Taaki wo apps khol sake, tap kar sake, Skip Ad dabaye aur touch scripts chalaye.",
                            icon = Icons.Rounded.AccessibilityNew,
                            isGranted = permissions.accessibilityEnabled,
                            onClick = { PermissionHelper.openAccessibilitySettings(context) }
                        ),
                        SetupRowModel(
                            title = "Default assistant",
                            subtitle = "Power button long-press ya kone se swipe karke Maya ko bulao.",
                            icon = Icons.Rounded.SupportAgent,
                            isGranted = false,
                            onClick = { PermissionHelper.openDefaultAssistantSettings(context) }
                        )
                    )

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(specialRows) { row ->
                            PermissionNeumorphicRow(row)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    PrimaryGradientButton(
                        text = "Ho gaya",
                        icon = Icons.Rounded.Check,
                        testTag = "onboarding_done_button",
                        onClick = onFinish
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Yeh settings baad me bhi Menu > Setup se kabhi bhi on kar sakte ho.",
                        style = MaterialTheme.typography.labelMedium,
                        color = IceInkSecondary,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun PermissionNeumorphicRow(row: SetupRowModel) {
    NeumorphicCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = row.onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SoftIconBadge(icon = row.icon, active = row.isGranted)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = row.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = IceInkPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = row.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = IceInkSecondary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            StatusPillBadge(isDone = row.isGranted)
        }
    }
}
