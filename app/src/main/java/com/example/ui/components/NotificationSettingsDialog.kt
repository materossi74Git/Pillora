package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.DoseScheduleEntity
import com.example.notification.NotificationHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsDialog(
    medicationName: String,
    schedule: DoseScheduleEntity,
    onDismiss: () -> Unit,
    onSave: (DoseScheduleEntity) -> Unit,
    onTestNotification: (DoseScheduleEntity) -> Unit
) {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(schedule.customNotificationEnabled) }
    var advanceMinutes by remember { mutableIntStateOf(schedule.advanceNoticeMinutes) }
    var vibration by remember { mutableStateOf(schedule.vibrationEnabled) }
    var sound by remember { mutableStateOf(schedule.soundEnabled) }
    var soundTone by remember { mutableStateOf(schedule.soundTone) }
    var customMessage by remember { mutableStateOf(schedule.customMessage) }
    var snoozeMinutes by remember { mutableIntStateOf(schedule.snoozeMinutes) }

    val advanceOptions = listOf(
        0 to "All'orario esatto",
        5 to "5 minuti prima",
        10 to "10 minuti prima",
        15 to "15 minuti prima",
        30 to "30 minuti prima"
    )
    var advanceDropdownExpanded by remember { mutableStateOf(false) }

    val snoozeOptions = listOf(
        5 to "5 minuti",
        10 to "10 minuti",
        15 to "15 minuti",
        30 to "30 minuti"
    )
    var snoozeDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = true, dismissOnBackPress = true),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 20.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Notifiche: $medicationName",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                        maxLines = 1
                    )
                }
                IconButton(
                    onClick = {
                        NotificationHelper.stopSoundPreview()
                        onDismiss()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Chiudi",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Avviso per la dose delle ${String.format("%02d:%02d", schedule.timeHour, schedule.timeMinute)}:",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Promemoria attivo", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            "Ricevi la notifica per questa dose",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        modifier = Modifier.testTag("switch_notif_enabled")
                    )
                }

                if (enabled) {
                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Anticipo notifica", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    ExposedDropdownMenuBox(
                        expanded = advanceDropdownExpanded,
                        onExpandedChange = { advanceDropdownExpanded = !advanceDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = advanceOptions.firstOrNull { it.first == advanceMinutes }?.second ?: "All'orario esatto",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = advanceDropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = advanceDropdownExpanded,
                            onDismissRequest = { advanceDropdownExpanded = false }
                        ) {
                            advanceOptions.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt.second) },
                                    onClick = {
                                        advanceMinutes = opt.first
                                        advanceDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Suono notifica", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Switch(
                            checked = sound,
                            onCheckedChange = { sound = it }
                        )
                    }

                    if (sound) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Scegli il suono:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        val tones = listOf(
                            Triple(NotificationHelper.SOUND_PILL_SHAKE, "Pastiglie scosse", "Suono flacone pillole"),
                            Triple(NotificationHelper.SOUND_DEFAULT, "Campanello standard", "Notifica di sistema"),
                            Triple(NotificationHelper.SOUND_ALARM, "Sveglia medica", "Allarme forte"),
                            Triple(NotificationHelper.SOUND_RINGTONE, "Suoneria continua", "Tono chiamata")
                        )

                        tones.forEach { (toneId, toneName, toneSub) ->
                            val isSelected = soundTone == toneId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { soundTone = toneId }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = toneName,
                                        fontSize = 14.sp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    Text(
                                        toneSub,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                TextButton(
                                    onClick = { NotificationHelper.playSoundPreview(context, toneId) },
                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .testTag("btn_preview_sound_$toneId")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Ascolta", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        CustomSoundPickerSection(
                            selectedSoundTone = soundTone,
                            onSelectSoundTone = { pickedTone -> soundTone = pickedTone }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Vibration,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Vibrazione", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Switch(
                            checked = vibration,
                            onCheckedChange = { vibration = it }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Intervallo Posticipa", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    ExposedDropdownMenuBox(
                        expanded = snoozeDropdownExpanded,
                        onExpandedChange = { snoozeDropdownExpanded = !snoozeDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = snoozeOptions.firstOrNull { it.first == snoozeMinutes }?.second ?: "15 minuti",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = snoozeDropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = snoozeDropdownExpanded,
                            onDismissRequest = { snoozeDropdownExpanded = false }
                        ) {
                            snoozeOptions.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt.second) },
                                    onClick = {
                                        snoozeMinutes = opt.first
                                        snoozeDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Messaggio personalizzato", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = customMessage,
                        onValueChange = { customMessage = it },
                        placeholder = { Text("es. A stomaco pieno con acqua") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_message_input"),
                        singleLine = false,
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedButton(
                        onClick = {
                            val currentEditedSchedule = schedule.copy(
                                customNotificationEnabled = enabled,
                                advanceNoticeMinutes = advanceMinutes,
                                vibrationEnabled = vibration,
                                soundEnabled = sound,
                                soundTone = soundTone,
                                customMessage = customMessage,
                                snoozeMinutes = snoozeMinutes
                            )
                            onTestNotification(currentEditedSchedule)
                            Toast.makeText(context, "Notifica di prova inviata!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_test_notif_dialog"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Prova notifica adesso", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    NotificationHelper.stopSoundPreview()
                    NotificationHelper.ensureChannelForTone(context, sound, soundTone)
                    val updated = schedule.copy(
                        customNotificationEnabled = enabled,
                        advanceNoticeMinutes = advanceMinutes,
                        vibrationEnabled = vibration,
                        soundEnabled = sound,
                        soundTone = soundTone,
                        customMessage = customMessage,
                        snoozeMinutes = snoozeMinutes
                    )
                    onSave(updated)
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_notif_settings")
            ) {
                Text("Salva", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    NotificationHelper.stopSoundPreview()
                    onDismiss()
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Annulla", fontSize = 15.sp)
            }
        }
    )
}
