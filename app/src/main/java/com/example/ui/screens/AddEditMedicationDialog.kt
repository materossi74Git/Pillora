package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.DoseScheduleEntity
import com.example.data.model.FrequencyType
import com.example.data.model.MedicationEntity
import com.example.data.model.MedicationType
import com.example.data.model.MedicationWithSchedules
import com.example.data.model.UserProfileEntity
import com.example.notification.NotificationHelper
import com.example.ui.components.CustomSoundPickerSection
import com.example.ui.components.DrugLookupDialog
import com.example.ui.components.SmartTimePickerDialog
import com.example.ui.theme.PilloraTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMedicationDialog(
    initialMedication: MedicationWithSchedules?,
    profiles: List<UserProfileEntity> = emptyList(),
    defaultProfileId: Long = 0L,
    onDismiss: () -> Unit,
    onSave: (MedicationEntity, List<DoseScheduleEntity>) -> Unit
) {
    val existingMed = initialMedication?.medication
    var currentStep by remember { mutableIntStateOf(1) }

    var name by remember { mutableStateOf(existingMed?.name ?: "") }
    var dosage by remember { mutableStateOf(existingMed?.dosage ?: "") }
    var selectedType by remember { mutableStateOf(existingMed?.type ?: MedicationType.COMPRESSA) }
    var typeDropdownExpanded by remember { mutableStateOf(false) }

    val initialProfileId = existingMed?.profileId ?: (if (defaultProfileId > 0) defaultProfileId else profiles.firstOrNull()?.id ?: 1L)
    var selectedProfileId by remember { mutableStateOf(initialProfileId) }
    var profileDropdownExpanded by remember { mutableStateOf(false) }

    var instructions by remember { mutableStateOf(existingMed?.instructions ?: "Prendi con acqua a stomaco pieno") }
    var stockRemaining by remember { mutableStateOf(existingMed?.stockRemaining?.toString() ?: "30") }
    var stockThreshold by remember { mutableStateOf(existingMed?.stockThresholdAlert?.toString() ?: "5") }
    var notes by remember { mutableStateOf(existingMed?.notes ?: "") }
    var showDrugLookup by remember { mutableStateOf(false) }

    var schedules by remember {
        mutableStateOf(
            if (initialMedication != null && initialMedication.schedules.isNotEmpty()) {
                initialMedication.schedules
            } else {
                listOf(
                    DoseScheduleEntity(
                        medicationId = 0,
                        timeHour = 8,
                        timeMinute = 0,
                        dosageQuantity = "1 dose",
                        daysOfWeekMask = 127,
                        customNotificationEnabled = true,
                        advanceNoticeMinutes = 0,
                        vibrationEnabled = true,
                        soundEnabled = true,
                        customMessage = ""
                    )
                )
            }
        )
    }

    val stepTitle = when (currentStep) {
        1 -> "Dati del farmaco"
        2 -> "Orari e frequenza"
        else -> "Istruzioni e scorte"
    }

    fun saveMedication() {
        if (name.isBlank()) return
        val chosenProf = profiles.firstOrNull { it.id == selectedProfileId }
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val cleanedSchedules = schedules.map { s ->
            if (s.frequencyType == FrequencyType.INTERVAL_DAYS && s.startDateString.isBlank()) {
                s.copy(startDateString = todayStr)
            } else {
                s
            }
        }
        val med = MedicationEntity(
            id = existingMed?.id ?: 0,
            name = name.trim(),
            dosage = dosage.trim(),
            type = selectedType,
            instructions = instructions.trim(),
            stockRemaining = stockRemaining.toIntOrNull() ?: 30,
            stockThresholdAlert = stockThreshold.toIntOrNull() ?: 5,
            notes = notes.trim(),
            profileId = selectedProfileId,
            profileName = chosenProf?.name ?: ""
        )
        onSave(med, cleanedSchedules)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 16.dp),
        title = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (existingMed == null) "Nuovo Farmaco" else "Modifica Farmaco",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "Passo $currentStep di 3",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { currentStep / 3f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Quick clickable step pills (great when editing an existing med)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(1 to "1. Nome", 2 to "2. Orari", 3 to "3. Scorte").forEach { (stepNum, label) ->
                        val isCurrent = currentStep == stepNum
                        val canJump = stepNum == 1 || name.isNotBlank()
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isCurrent) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable(enabled = canJump) { currentStep = stepNum },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                color = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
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
                    text = stepTitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))

                when (currentStep) {
                    1 -> {
                        if (profiles.size > 1) {
                            val currentProf = profiles.firstOrNull { it.id == selectedProfileId } ?: profiles.first()
                            ExposedDropdownMenuBox(
                                expanded = profileDropdownExpanded,
                                onExpandedChange = { profileDropdownExpanded = !profileDropdownExpanded },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            ) {
                                OutlinedTextField(
                                    value = "${currentProf.name} (${currentProf.relationship})",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Persona") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = profileDropdownExpanded) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                )
                                ExposedDropdownMenu(
                                    expanded = profileDropdownExpanded,
                                    onDismissRequest = { profileDropdownExpanded = false }
                                ) {
                                    profiles.forEach { prof ->
                                        DropdownMenuItem(
                                            text = { Text("${prof.name} (${prof.relationship})") },
                                            onClick = {
                                                selectedProfileId = prof.id
                                                profileDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Nome del farmaco *") },
                            placeholder = { Text("es. Cardioaspirina, Tachipirina...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("med_name_input"),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = dosage,
                                onValueChange = { dosage = it },
                                label = { Text("Dosaggio") },
                                placeholder = { Text("es. 100 mg") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("med_dosage_input"),
                                singleLine = true
                            )

                            ExposedDropdownMenuBox(
                                expanded = typeDropdownExpanded,
                                onExpandedChange = { typeDropdownExpanded = !typeDropdownExpanded },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = selectedType.displayName,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Forma") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeDropdownExpanded) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                )
                                ExposedDropdownMenu(
                                    expanded = typeDropdownExpanded,
                                    onDismissRequest = { typeDropdownExpanded = false }
                                ) {
                                    MedicationType.values().forEach { type ->
                                        DropdownMenuItem(
                                            text = { Text(type.displayName) },
                                            onClick = {
                                                selectedType = type
                                                typeDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Secondary, low-emphasis drug lookup
                        TextButton(
                            onClick = { showDrugLookup = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                                .testTag("btn_open_drug_lookup")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Cerca info scheda farmaco online",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    2 -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Quante volte al giorno?",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedButton(
                                onClick = {
                                    schedules = schedules + DoseScheduleEntity(
                                        medicationId = existingMed?.id ?: 0,
                                        timeHour = 20,
                                        timeMinute = 0,
                                        dosageQuantity = "1 dose",
                                        daysOfWeekMask = 127,
                                        customNotificationEnabled = true,
                                        advanceNoticeMinutes = 0,
                                        customMessage = ""
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .testTag("btn_add_dose_time")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Aggiungi orario", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        schedules.forEachIndexed { index, schedule ->
                            DoseScheduleEditor(
                                schedule = schedule,
                                onUpdate = { updated ->
                                    schedules = schedules.toMutableList().also { it[index] = updated }
                                },
                                onDelete = {
                                    if (schedules.size > 1) {
                                        schedules = schedules.toMutableList().also { it.removeAt(index) }
                                    }
                                },
                                canDelete = schedules.size > 1
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    else -> {
                        OutlinedTextField(
                            value = instructions,
                            onValueChange = { instructions = it },
                            label = { Text("Come prenderlo (Istruzioni)") },
                            placeholder = { Text("es. A stomaco pieno dopo colazione") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = stockRemaining,
                                onValueChange = { stockRemaining = it.filter { c -> c.isDigit() } },
                                label = { Text("Dosi in casa") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = stockThreshold,
                                onValueChange = { stockThreshold = it.filter { c -> c.isDigit() } },
                                label = { Text("Avviso sotto n.") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Note / Principio attivo") },
                            placeholder = { Text("Note utili del medico") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("med_notes_input"),
                            maxLines = 3
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (currentStep < 3) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (existingMed != null && name.isNotBlank()) {
                        OutlinedButton(
                            onClick = { saveMedication() },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_save_medication")
                        ) {
                            Text("Salva", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = { currentStep++ },
                        enabled = currentStep > 1 || name.isNotBlank(),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_wizard_next")
                    ) {
                        Text("Avanti", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Button(
                    onClick = { saveMedication() },
                    enabled = name.isNotBlank(),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_save_medication")
                ) {
                    Text("Salva farmaco", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            if (currentStep > 1) {
                TextButton(
                    onClick = { currentStep-- },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Indietro", fontSize = 15.sp)
                }
            } else {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Annulla", fontSize = 15.sp)
                }
            }
        }
    )

    if (showDrugLookup) {
        DrugLookupDialog(
            initialQuery = name,
            onDismiss = { showDrugLookup = false },
            onApply = { autofill ->
                if (name.isBlank() && autofill.suggestedName.isNotBlank()) {
                    name = autofill.suggestedName
                }
                if (autofill.suggestedDosage.isNotBlank()) {
                    dosage = autofill.suggestedDosage
                }
                if (autofill.suggestedType != null) {
                    selectedType = autofill.suggestedType
                }
                if (autofill.suggestedInstructions.isNotBlank()) {
                    instructions = autofill.suggestedInstructions
                }
                if (autofill.suggestedNotes.isNotBlank()) {
                    notes = if (notes.isBlank()) {
                        autofill.suggestedNotes
                    } else if (!notes.contains(autofill.activeIngredient, ignoreCase = true)) {
                        "$notes\n${autofill.suggestedNotes}"
                    } else {
                        notes
                    }
                }
                showDrugLookup = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun DoseScheduleEditor(
    schedule: DoseScheduleEntity,
    onUpdate: (DoseScheduleEntity) -> Unit,
    onDelete: () -> Unit,
    canDelete: Boolean
) {
    val context = LocalContext.current
    val colors = PilloraTheme.colors
    val todayDateStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

    var hour by remember { mutableIntStateOf(schedule.timeHour) }
    var minute by remember { mutableIntStateOf(schedule.timeMinute) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var notifEnabled by remember { mutableStateOf(schedule.customNotificationEnabled) }
    var customMemo by remember { mutableStateOf(schedule.customMessage) }
    var dosageQty by remember { mutableStateOf(schedule.dosageQuantity) }
    var soundTone by remember { mutableStateOf(schedule.soundTone) }

    var freqType by remember { mutableStateOf(schedule.frequencyType) }
    var intervalText by remember { mutableStateOf(if (schedule.intervalDays > 1) schedule.intervalDays.toString() else "15") }
    var startDateText by remember { mutableStateOf(if (schedule.startDateString.isNotBlank()) schedule.startDateString else todayDateStr) }
    var daysMask by remember { mutableIntStateOf(schedule.daysOfWeekMask) }

    val formattedStartDateDisplay = remember(startDateText) {
        try {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(startDateText)
            if (parsed != null) SimpleDateFormat("dd MMM yyyy", Locale.ITALIAN).format(parsed) else startDateText
        } catch (_: Exception) {
            startDateText
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Big 48dp Time Picker Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable { showTimePicker = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "Cambia orario",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = String.format("%02d:%02d", hour, minute),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedTextField(
                    value = dosageQty,
                    onValueChange = {
                        dosageQty = it
                        onUpdate(schedule.copy(dosageQuantity = it))
                    },
                    label = { Text("Quantità") },
                    placeholder = { Text("1 compressa") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                if (canDelete) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Elimina orario",
                            tint = colors.danger,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Notification Toggle Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = if (notifEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Avviso sonoro attivo",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Switch(
                    checked = notifEnabled,
                    onCheckedChange = {
                        notifEnabled = it
                        onUpdate(schedule.copy(customNotificationEnabled = it))
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Ogni quanto prenderlo:",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = freqType == FrequencyType.DAILY,
                    onClick = {
                        freqType = FrequencyType.DAILY
                        onUpdate(schedule.copy(frequencyType = FrequencyType.DAILY, intervalDays = 1))
                    },
                    label = { Text("Tutti i giorni", fontSize = 13.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )

                FilterChip(
                    selected = freqType == FrequencyType.INTERVAL_DAYS,
                    onClick = {
                        freqType = FrequencyType.INTERVAL_DAYS
                        val days = intervalText.toIntOrNull() ?: 15
                        val sDate = if (startDateText.isNotBlank()) startDateText else todayDateStr
                        onUpdate(
                            schedule.copy(
                                frequencyType = FrequencyType.INTERVAL_DAYS,
                                intervalDays = days,
                                startDateString = sDate
                            )
                        )
                    },
                    label = { Text("Ogni X giorni", fontSize = 13.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )

                FilterChip(
                    selected = freqType == FrequencyType.DAYS_OF_WEEK,
                    onClick = {
                        freqType = FrequencyType.DAYS_OF_WEEK
                        onUpdate(schedule.copy(frequencyType = FrequencyType.DAYS_OF_WEEK, daysOfWeekMask = daysMask))
                    },
                    label = { Text("Giorni fissi", fontSize = 13.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }

            when (freqType) {
                FrequencyType.DAILY -> Unit

                FrequencyType.INTERVAL_DAYS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                2 to "Giorni alterni",
                                7 to "Ogni 7 gg",
                                14 to "Ogni 14 gg",
                                28 to "Ogni 28 gg",
                                30 to "Ogni 30 gg"
                            ).forEach { (presetDays, label) ->
                                val isSelected = intervalText == presetDays.toString()
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable {
                                            intervalText = presetDays.toString()
                                            val sDate = if (startDateText.isNotBlank()) startDateText else todayDateStr
                                            onUpdate(
                                                schedule.copy(
                                                    frequencyType = FrequencyType.INTERVAL_DAYS,
                                                    intervalDays = presetDays,
                                                    startDateString = sDate
                                                )
                                            )
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = intervalText,
                                onValueChange = {
                                    val filtered = it.filter { char -> char.isDigit() }
                                    intervalText = filtered
                                    val parsed = filtered.toIntOrNull() ?: 1
                                    val sDate = if (startDateText.isNotBlank()) startDateText else todayDateStr
                                    onUpdate(
                                        schedule.copy(
                                            frequencyType = FrequencyType.INTERVAL_DAYS,
                                            intervalDays = parsed.coerceAtLeast(1),
                                            startDateString = sDate
                                        )
                                    )
                                },
                                label = { Text("Ogni N giorni") },
                                modifier = Modifier.weight(0.9f),
                                singleLine = true
                            )

                            OutlinedButton(
                                onClick = { showStartDatePicker = true },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .heightIn(min = 52.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = "Scegli data inizio",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Dal $formattedStartDateDisplay",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                FrequencyType.DAYS_OF_WEEK -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(10.dp)
                    ) {
                        val dayNames = listOf("L", "M", "M", "G", "V", "S", "D")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            (1..7).forEach { dayNum ->
                                val isDaySelected = (daysMask and (1 shl (dayNum - 1))) != 0
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isDaySelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable {
                                            val newMask = if (isDaySelected) {
                                                daysMask and (1 shl (dayNum - 1)).inv()
                                            } else {
                                                daysMask or (1 shl (dayNum - 1))
                                            }
                                            daysMask = newMask
                                            onUpdate(
                                                schedule.copy(
                                                    frequencyType = FrequencyType.DAYS_OF_WEEK,
                                                    daysOfWeekMask = newMask
                                                )
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNames[dayNum - 1],
                                        color = if (isDaySelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = customMemo,
                onValueChange = {
                    customMemo = it
                    onUpdate(schedule.copy(customMessage = it))
                },
                placeholder = { Text("Nota dose (es. 'Dopo colazione')") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (notifEnabled) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Suono avviso:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))

                val tones = listOf(
                    NotificationHelper.SOUND_PILL_SHAKE to "Flacone",
                    NotificationHelper.SOUND_DEFAULT to "Standard",
                    NotificationHelper.SOUND_ALARM to "Sveglia",
                    NotificationHelper.SOUND_RINGTONE to "Suoneria"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tones.forEach { (tId, tLabel) ->
                        val isSelected = soundTone == tId
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surface
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    soundTone = tId
                                    onUpdate(schedule.copy(soundTone = tId))
                                    NotificationHelper.playSoundPreview(context, tId)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tLabel,
                                fontSize = 12.sp,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                CustomSoundPickerSection(
                    selectedSoundTone = soundTone,
                    onSelectSoundTone = { pickedTone ->
                        soundTone = pickedTone
                        onUpdate(schedule.copy(soundTone = pickedTone))
                    }
                )
            }
        }
    }

    if (showTimePicker) {
        SmartTimePickerDialog(
            title = "Imposta orario dose",
            currentHour = hour,
            currentMinute = minute,
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                hour = h
                minute = m
                onUpdate(schedule.copy(timeHour = h, timeMinute = m))
                showTimePicker = false
            }
        )
    }

    if (showStartDatePicker) {
        val initialUtcMillis = remember(startDateText) {
            try {
                val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(startDateText)
                val cal = Calendar.getInstance().apply { if (parsed != null) time = parsed }
                Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                    clear()
                    set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
                }.timeInMillis
            } catch (_: Exception) {
                System.currentTimeMillis()
            }
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { utcMillis ->
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = utcMillis
                            }
                            val localCal = Calendar.getInstance().apply {
                                set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                                set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                                set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                            }
                            val newDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(localCal.time)
                            startDateText = newDateStr
                            val days = intervalText.toIntOrNull() ?: 15
                            onUpdate(
                                schedule.copy(
                                    frequencyType = FrequencyType.INTERVAL_DAYS,
                                    intervalDays = days,
                                    startDateString = newDateStr
                                )
                            )
                        }
                        showStartDatePicker = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Conferma")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showStartDatePicker = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Annulla")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
