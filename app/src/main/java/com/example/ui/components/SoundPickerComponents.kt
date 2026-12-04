package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.notification.CustomSoundEntry
import com.example.notification.CustomSoundManager
import com.example.notification.NotificationHelper
import com.example.notification.SystemRingtoneItem
import com.example.ui.theme.PilloraTheme

@Composable
fun CustomSoundPickerSection(
    selectedSoundTone: String,
    onSelectSoundTone: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = PilloraTheme.colors

    var refreshTick by remember { mutableIntStateOf(0) }
    var showInAppRingtoneDialog by remember { mutableStateOf(false) }

    val savedCustomSounds = remember(refreshTick) {
        CustomSoundManager.getSavedCustomSounds(context)
    }

    DisposableEffect(Unit) {
        onDispose {
            NotificationHelper.stopSoundPreview()
        }
    }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val pickedUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            if (pickedUri != null) {
                val entry = CustomSoundManager.registerSystemRingtone(context, pickedUri)
                NotificationHelper.ensureChannelForTone(context, true, entry.toneId)
                onSelectSoundTone(entry.toneId)
                refreshTick++
                NotificationHelper.playSoundPreview(context, entry.toneId)
                Toast.makeText(context, "Suono selezionato: ${entry.label}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val storageAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val imported = CustomSoundManager.importAudioFileFromStorage(context, uri)
            if (imported != null) {
                NotificationHelper.ensureChannelForTone(context, true, imported.toneId)
                onSelectSoundTone(imported.toneId)
                refreshTick++
                NotificationHelper.playSoundPreview(context, imported.toneId)
                Toast.makeText(context, "Audio caricato: ${imported.label}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Impossibile caricare il file audio selezionato.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun launchSystemRingtonePicker() {
        val currentUri = CustomSoundManager.parseCustomTone(selectedSoundTone)?.first
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALL)
            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Scegli suono notifica promemoria")
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
            if (currentUri != null) {
                putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, currentUri)
            }
        }

        if (intent.resolveActivity(context.packageManager) != null) {
            try {
                ringtonePickerLauncher.launch(intent)
            } catch (_: Exception) {
                showInAppRingtoneDialog = true
            }
        } else {
            showInAppRingtoneDialog = true
        }
    }

    // Build displayed custom entries (always include currently selected custom tone even if not in list)
    val displayedEntries = remember(savedCustomSounds, selectedSoundTone) {
        val list = savedCustomSounds.toMutableList()
        val parsed = CustomSoundManager.parseCustomTone(selectedSoundTone)
        if (parsed != null && list.none { it.toneId == selectedSoundTone }) {
            list.add(
                0,
                CustomSoundEntry(
                    toneId = selectedSoundTone,
                    label = parsed.second,
                    uriString = parsed.first.toString(),
                    isFromStorage = parsed.first.authority == "${context.packageName}.fileprovider"
                )
            )
        }
        list
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Suoni personalizzati (Telefono o Memoria):",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { launchSystemRingtonePicker() },
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_pick_phone_ringtone")
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Notifiche telefono",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedButton(
                onClick = { storageAudioLauncher.launch(arrayOf("audio/*")) },
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_pick_storage_audio")
            ) {
                Icon(
                    imageVector = Icons.Default.AudioFile,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Da memoria",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (displayedEntries.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))

            displayedEntries.forEach { entry ->
                val isSelected = selectedSoundTone == entry.toneId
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
                        .clickable {
                            NotificationHelper.ensureChannelForTone(context, true, entry.toneId)
                            onSelectSoundTone(entry.toneId)
                        }
                        .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.label,
                            fontSize = 14.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (entry.isFromStorage) "File audio dalla memoria" else "Suono del telefono",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }

                    IconButton(
                        onClick = { NotificationHelper.playSoundPreview(context, entry.toneId) },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Ascolta ${entry.label}",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            NotificationHelper.stopSoundPreview()
                            CustomSoundManager.deleteCustomSoundEntry(context, entry.toneId)
                            if (isSelected) {
                                onSelectSoundTone(NotificationHelper.SOUND_PILL_SHAKE)
                            }
                            refreshTick++
                        },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Rimuovi suono",
                            tint = colors.danger,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showInAppRingtoneDialog) {
        SystemRingtonesPickerDialog(
            onDismiss = {
                NotificationHelper.stopSoundPreview()
                showInAppRingtoneDialog = false
            },
            onSelectItem = { item ->
                NotificationHelper.stopSoundPreview()
                val entry = CustomSoundManager.registerSystemRingtone(context, item.uri)
                NotificationHelper.ensureChannelForTone(context, true, entry.toneId)
                onSelectSoundTone(entry.toneId)
                refreshTick++
                showInAppRingtoneDialog = false
                Toast.makeText(context, "Suono selezionato: ${entry.label}", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun SystemRingtonesPickerDialog(
    onDismiss: () -> Unit,
    onSelectItem: (SystemRingtoneItem) -> Unit
) {
    val context = LocalContext.current
    val items = remember { CustomSoundManager.queryDeviceNotificationSounds(context) }
    var selectedItem by remember { mutableStateOf<SystemRingtoneItem?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Suoni del telefono", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                TextButton(onClick = { NotificationHelper.stopSoundPreview() }) {
                    Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Stop", fontSize = 13.sp)
                }
            }
        },
        text = {
            if (items.isEmpty()) {
                Text(
                    text = "Nessun suono di sistema trovato su questo dispositivo. Puoi comunque caricare un file audio dalla memoria.",
                    fontSize = 14.sp
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(items) { item ->
                        val isSelected = selectedItem?.uri == item.uri
                        val tempToneId = CustomSoundManager.encodeCustomTone(item.uri, item.title)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable {
                                    selectedItem = item
                                    NotificationHelper.playSoundPreview(context, tempToneId)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.categoryLabel,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selezionato",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { selectedItem?.let(onSelectItem) },
                enabled = selectedItem != null,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Usa suono", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Annulla")
            }
        }
    )
}
