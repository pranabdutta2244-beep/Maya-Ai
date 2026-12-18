package com.example.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MemoryEntity
import com.example.data.TouchScriptEntity
import com.example.ui.components.MayaTopBar
import com.example.ui.components.NeumorphicCard
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.IceBackground
import com.example.ui.theme.IceBackgroundBottom
import com.example.ui.theme.IceBlueAccent
import com.example.ui.theme.IceBlueDeep
import com.example.ui.theme.IceChipBlueBg
import com.example.ui.theme.IceChipBlueText
import com.example.ui.theme.IceInkPrimary
import com.example.ui.theme.IceInkSecondary

@Composable
fun YaadeinScreen(
    memories: List<MemoryEntity>,
    touchScripts: List<TouchScriptEntity>,
    autoRemember: Boolean,
    accessibilityConnected: Boolean,
    hasUnreadAlerts: Boolean,
    onMenuClick: () -> Unit,
    onBellClick: () -> Unit,
    onToggleAutoRemember: (Boolean) -> Unit,
    onAddMemory: (String, String) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onRunScript: (TouchScriptEntity) -> Unit,
    onNewScriptClick: () -> Unit,
    onEditScriptClick: (TouchScriptEntity) -> Unit,
    onExportScriptClick: (TouchScriptEntity) -> Unit,
    onImportScriptClick: () -> Unit,
    onDeleteScriptClick: (Long) -> Unit
) {
    var showAddMemoryDialog by remember { mutableStateOf(false) }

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
                title = "Yaadein",
                darkGlass = false,
                hasNotificationDot = hasUnreadAlerts,
                onMenuClick = onMenuClick,
                onNotificationClick = onBellClick
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // "Mere baare me" section (matches Screenshot 4)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mere baare me",
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 21.sp),
                            color = IceInkPrimary
                        )
                        TextButton(
                            onClick = { showAddMemoryDialog = true },
                            modifier = Modifier.testTag("add_memory_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = IceBlueDeep,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Yaad jodo",
                                color = IceBlueDeep,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (memories.isEmpty()) {
                        Text(
                            text = "Abhi khaali hai. Apni details batao ya chat me share karo — main yaad rakhungi.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = IceInkSecondary,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }

                items(memories, key = { "mem_${it.id}" }) { memory ->
                    NeumorphicCard(cornerRadius = 20, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = memory.title,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = IceChipBlueText
                                )
                                Text(
                                    text = memory.detail,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = IceInkPrimary
                                )
                            }
                            IconButton(onClick = { onDeleteMemory(memory.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete memory",
                                    tint = IceInkSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // "Sikhe hue tasks" section (matches Screenshot 4)
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sikhe hue tasks",
                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 21.sp),
                                color = IceInkPrimary
                            )
                            Text(
                                text = if (accessibilityConnected) {
                                    "Touch control ready hai — kisi bhi script ko chalao"
                                } else {
                                    "Touch scripts dusre phone me share/import kar sakte ho"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (accessibilityConnected) Color(0xFF148A5A) else IceInkSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CompactActionChip(
                            label = "Naya Script",
                            icon = Icons.Rounded.Add,
                            testTag = "new_script_button",
                            onClick = onNewScriptClick
                        )
                        CompactActionChip(
                            label = "Import JSON",
                            icon = Icons.Rounded.Download,
                            testTag = "import_script_button",
                            onClick = onImportScriptClick
                        )
                    }
                }

                items(touchScripts, key = { "script_${it.id}" }) { script ->
                    NeumorphicCard(
                        cornerRadius = 24,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("script_card_${script.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = script.name,
                                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                                        color = IceInkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "${script.stepCount} steps  ·  ${script.category}  ·  ${if (script.isBuiltIn) "built-in" else "custom"}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = IceChipBlueText
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .background(Color.Transparent)
                                        .clickable { onRunScript(script) }
                                        .padding(horizontal = 10.dp, vertical = 10.dp)
                                        .testTag("run_script_${script.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Chalao ${script.name}",
                                        tint = IceBlueDeep,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Chalao",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = IceBlueDeep
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = script.description.ifBlank { "Multi-step touch automation" },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = IceInkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onExportScriptClick(script) },
                                    modifier = Modifier.testTag("share_script_${script.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = "Export script JSON for another mobile",
                                        tint = IceBlueDeep,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { onEditScriptClick(script) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit script",
                                        tint = IceInkSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (!script.isBuiltIn) {
                                    IconButton(onClick = { onDeleteScriptClick(script.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete script",
                                            tint = CoralAlert,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom toggle card matching Screenshot 4: "Baat ke baad khud yaad rakhe"
                item {
                    NeumorphicCard(cornerRadius = 24, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Baat ke baad khud yaad rakhe",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = IceInkPrimary
                                )
                                Text(
                                    text = "Chat me batayi pasand-napasand Maya automatically save karegi.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = IceInkSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = autoRemember,
                                onCheckedChange = onToggleAutoRemember,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = IceBlueAccent
                                ),
                                modifier = Modifier.testTag("toggle_auto_remember")
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddMemoryDialog) {
        var title by remember { mutableStateOf("") }
        var detail by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddMemoryDialog = false },
            title = { Text("Nayi yaad jodo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Topic (jaise: Favorite song)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = detail,
                        onValueChange = { detail = it },
                        label = { Text("Kya yaad rakhna hai?") },
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (detail.isNotBlank()) {
                            onAddMemory(title.ifBlank { "Mere baare me" }, detail)
                            showAddMemoryDialog = false
                        }
                    }
                ) {
                    Text("Save karo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMemoryDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun CompactActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = IceChipBlueBg,
        onClick = onClick,
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = IceChipBlueText,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = IceChipBlueText
            )
        }
    }
}
