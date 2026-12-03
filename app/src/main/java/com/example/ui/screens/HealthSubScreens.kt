package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppointmentEntity
import com.example.data.model.DiaryNoteEntity
import com.example.data.model.DoctorContactEntity
import com.example.data.model.HealthMeasurementEntity
import com.example.data.model.MedicationWithSchedules
import com.example.ui.components.SmartTimePickerDialog
import com.example.ui.theme.PilloraTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
private fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = PilloraTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(message, fontSize = 15.sp) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = colors.danger),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Elimina", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Annulla", fontSize = 15.sp)
            }
        }
    )
}

// -------------------------------------------------------------
// 1. TRACKER DI SALUTE E MISURAZIONI
// -------------------------------------------------------------
@Composable
fun HealthTrackerScreen(
    measurements: List<HealthMeasurementEntity>,
    onAddMeasurement: (HealthMeasurementEntity) -> Unit,
    onDeleteMeasurement: (HealthMeasurementEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var showAddDialog by remember { mutableStateOf(false) }
    var measurementToDelete by remember { mutableStateOf<HealthMeasurementEntity?>(null) }
    val colors = PilloraTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenHeader(title = "Misurazioni di Salute", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("btn_add_measurement"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Registra nuova misurazione", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (measurements.isEmpty()) {
                item {
                    Text(
                        text = "Nessuna misurazione registrata.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(measurements, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.MonitorHeart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                val valueText = if (item.valueSecondary != null) {
                                    "${item.valuePrimary.toInt()} / ${item.valueSecondary.toInt()} ${item.unit}"
                                } else {
                                    "${item.valuePrimary} ${item.unit}"
                                }
                                Text(
                                    text = "${item.type}: $valueText",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                                val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.ITALIAN).format(Date(item.timestamp))
                                Text(dateStr, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                                if (item.note.isNotBlank()) {
                                    Text(item.note, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                                }
                            }
                            IconButton(
                                onClick = { measurementToDelete = item },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Elimina misurazione", tint = colors.danger)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddMeasurementDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = {
                onAddMeasurement(it)
                showAddDialog = false
            }
        )
    }

    measurementToDelete?.let { item ->
        ConfirmDeleteDialog(
            title = "Eliminare misurazione?",
            message = "Vuoi eliminare la misurazione di ${item.type}?",
            onConfirm = {
                onDeleteMeasurement(item)
                measurementToDelete = null
            },
            onDismiss = { measurementToDelete = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddMeasurementDialog(
    onDismiss: () -> Unit,
    onConfirm: (HealthMeasurementEntity) -> Unit
) {
    var type by remember { mutableStateOf("PRESSIONE") }
    var val1 by remember { mutableStateOf("120") }
    var val2 by remember { mutableStateOf("80") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuova misurazione", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("PRESSIONE", "GLICEMIA", "BATTITI", "PESO").forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = {
                                type = t
                                when (t) {
                                    "GLICEMIA" -> { val1 = "95"; val2 = "" }
                                    "BATTITI" -> { val1 = "72"; val2 = "" }
                                    "PESO" -> { val1 = "65"; val2 = "" }
                                    else -> { val1 = "120"; val2 = "80" }
                                }
                            },
                            label = { Text(t, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = val1,
                    onValueChange = { val1 = it },
                    label = { Text(if (type == "PRESSIONE") "Sistolica (Massima)" else "Valore") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (type == "PRESSIONE") {
                    OutlinedTextField(
                        value = val2,
                        onValueChange = { val2 = it },
                        label = { Text("Diastolica (Minima)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note aggiuntive") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val unit = when (type) {
                        "PRESSIONE" -> "mmHg"
                        "GLICEMIA" -> "mg/dL"
                        "BATTITI" -> "bpm"
                        "PESO" -> "kg"
                        else -> ""
                    }
                    onConfirm(
                        HealthMeasurementEntity(
                            type = type,
                            valuePrimary = val1.toFloatOrNull() ?: 0f,
                            valueSecondary = if (type == "PRESSIONE") val2.toFloatOrNull() else null,
                            unit = unit,
                            note = note
                        )
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Salva", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Annulla", fontSize = 15.sp)
            }
        }
    )
}

// -------------------------------------------------------------
// 2. APPUNTAMENTI
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentsScreen(
    appointments: List<AppointmentEntity>,
    onAddAppointment: (AppointmentEntity) -> Unit,
    onDeleteAppointment: (AppointmentEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var showDialog by remember { mutableStateOf(false) }
    var appointmentToDelete by remember { mutableStateOf<AppointmentEntity?>(null) }
    val colors = PilloraTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenHeader(title = "Appuntamenti Medici", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Button(
                    onClick = { showDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("btn_add_appointment"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Aggiungi nuovo appuntamento", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (appointments.isEmpty()) {
                item {
                    Text(
                        text = "Nessun appuntamento in programma.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(appointments, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    )
                                    if (item.doctorOrSpecialty.isNotBlank()) {
                                        Text(
                                            text = item.doctorOrSpecialty,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { appointmentToDelete = item },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Elimina appuntamento",
                                        tint = colors.danger
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            val dateStr = SimpleDateFormat("EEEE dd MMMM yyyy, HH:mm", Locale.ITALIAN)
                                .format(Date(item.timestamp))
                                .replaceFirstChar { it.uppercase() }
                            Text(dateStr, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            if (item.location.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(item.location, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                                }
                            }
                            if (item.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(item.notes, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var title by remember { mutableStateOf("") }
        var doctor by remember { mutableStateOf("") }
        var location by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }

        val defaultUtcMillis = remember {
            val localTomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 1) }
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(
                    localTomorrow.get(Calendar.YEAR),
                    localTomorrow.get(Calendar.MONTH),
                    localTomorrow.get(Calendar.DAY_OF_MONTH)
                )
            }.timeInMillis
        }
        var selectedDateUtcMillis by remember { mutableStateOf(defaultUtcMillis) }
        var selectedHour by remember { mutableStateOf(9) }
        var selectedMinute by remember { mutableStateOf(0) }
        var showDatePicker by remember { mutableStateOf(false) }
        var showTimePicker by remember { mutableStateOf(false) }

        val combinedTimestamp = remember(selectedDateUtcMillis, selectedHour, selectedMinute) {
            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                timeInMillis = selectedDateUtcMillis
            }
            Calendar.getInstance().apply {
                set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                set(Calendar.HOUR_OF_DAY, selectedHour)
                set(Calendar.MINUTE, selectedMinute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        val formattedDate = remember(combinedTimestamp) {
            SimpleDateFormat("EEE dd MMM yyyy", Locale.ITALIAN)
                .format(Date(combinedTimestamp))
                .replaceFirstChar { it.uppercase() }
        }
        val formattedTime = String.format("%02d:%02d", selectedHour, selectedMinute)

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Nuovo Appuntamento", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Titolo visita / esame *") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("appointment_title_input"),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier
                                .weight(1.4f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_pick_appointment_date"),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                Icons.Default.CalendarToday,
                                contentDescription = "Scegli data",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = formattedDate,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = { showTimePicker = true },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_pick_appointment_time"),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                Icons.Default.Schedule,
                                contentDescription = "Scegli ora",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = formattedTime,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }

                    OutlinedTextField(value = doctor, onValueChange = { doctor = it }, label = { Text("Medico / Reparto") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Luogo / Struttura") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Note o raccomandazioni") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddAppointment(
                                AppointmentEntity(
                                    title = title.trim(),
                                    doctorOrSpecialty = doctor.trim(),
                                    timestamp = combinedTimestamp,
                                    location = location.trim(),
                                    notes = notes.trim()
                                )
                            )
                            showDialog = false
                        }
                    },
                    enabled = title.isNotBlank(),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_save_appointment")
                ) {
                    Text("Salva", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Annulla", fontSize = 15.sp)
                }
            }
        )

        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateUtcMillis)
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    Button(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { selectedDateUtcMillis = it }
                            showDatePicker = false
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Conferma")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Annulla")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        if (showTimePicker) {
            SmartTimePickerDialog(
                title = "Seleziona orario visita",
                currentHour = selectedHour,
                currentMinute = selectedMinute,
                onDismiss = { showTimePicker = false },
                onConfirm = { h, m ->
                    selectedHour = h
                    selectedMinute = m
                    showTimePicker = false
                }
            )
        }
    }

    appointmentToDelete?.let { item ->
        ConfirmDeleteDialog(
            title = "Eliminare appuntamento?",
            message = "Vuoi eliminare \"${item.title}\"?",
            onConfirm = {
                onDeleteAppointment(item)
                appointmentToDelete = null
            },
            onDismiss = { appointmentToDelete = null }
        )
    }
}

// -------------------------------------------------------------
// 3. MEDICI
// -------------------------------------------------------------
@Composable
fun DoctorsScreen(
    doctors: List<DoctorContactEntity>,
    onAddDoctor: (DoctorContactEntity) -> Unit,
    onDeleteDoctor: (DoctorContactEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    var doctorToDelete by remember { mutableStateOf<DoctorContactEntity?>(null) }
    val colors = PilloraTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenHeader(title = "Rubrica Medici", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Button(
                    onClick = { showDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("btn_add_doctor"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Aggiungi medico curante", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (doctors.isEmpty()) {
                item {
                    Text(
                        text = "Nessun contatto medico registrato.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(doctors, key = { it.id }) { doc ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(colors.successContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = colors.success)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(doc.name, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Text(doc.specialty, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                                }
                                IconButton(
                                    onClick = { doctorToDelete = doc },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Elimina medico", tint = colors.danger)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (doc.phone.isNotBlank()) {
                                    Button(
                                        onClick = {
                                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${doc.phone}"))
                                            context.startActivity(dialIntent)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.success,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Chiama", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (doc.email.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            val emailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${doc.email}"))
                                            context.startActivity(emailIntent)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Email", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            if (doc.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(doc.notes, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var name by remember { mutableStateOf("") }
        var spec by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Nuovo Contatto Medico", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome e cognome *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = spec, onValueChange = { spec = it }, label = { Text("Specializzazione") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Numero di telefono") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Orari ambulatorio / Note") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddDoctor(DoctorContactEntity(name = name, specialty = spec, phone = phone, email = email, notes = notes))
                            showDialog = false
                        }
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Salva", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Annulla", fontSize = 15.sp)
                }
            }
        )
    }

    doctorToDelete?.let { doc ->
        ConfirmDeleteDialog(
            title = "Eliminare contatto?",
            message = "Vuoi rimuovere ${doc.name} dalla rubrica medici?",
            onConfirm = {
                onDeleteDoctor(doc)
                doctorToDelete = null
            },
            onDismiss = { doctorToDelete = null }
        )
    }
}

// -------------------------------------------------------------
// 4. NOTE DEL DIARIO & SINTOMI
// -------------------------------------------------------------
@Composable
fun DiaryNotesScreen(
    notes: List<DiaryNoteEntity>,
    onAddNote: (DiaryNoteEntity) -> Unit,
    onDeleteNote: (DiaryNoteEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var showDialog by remember { mutableStateOf(false) }
    var noteToDelete by remember { mutableStateOf<DiaryNoteEntity?>(null) }
    val colors = PilloraTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenHeader(title = "Note del Diario & Sintomi", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Button(
                    onClick = { showDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("btn_add_diary_note"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Nuova nota o sintomo", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (notes.isEmpty()) {
                item {
                    Text(
                        text = "Nessuna annotazione nel diario.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(notes, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Text("Umore: ${item.mood}", color = MaterialTheme.colorScheme.primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                                IconButton(
                                    onClick = { noteToDelete = item },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Elimina nota", tint = colors.danger)
                                }
                            }
                            if (item.symptoms.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Sintomi: ${item.symptoms}", color = colors.warning, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                            if (item.content.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(item.content, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.ITALIAN).format(Date(item.timestamp))
                            Text(dateStr, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var title by remember { mutableStateOf("") }
        var mood by remember { mutableStateOf("Buono") }
        var symptoms by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Aggiungi Nota al Diario", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Titolo *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mood, onValueChange = { mood = it }, label = { Text("Come ti senti (es. Bene, Stanco)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = symptoms, onValueChange = { symptoms = it }, label = { Text("Eventuali sintomi") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Descrizione") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            onAddNote(
                                DiaryNoteEntity(
                                    dateString = todayStr,
                                    title = title,
                                    symptoms = symptoms,
                                    mood = mood,
                                    content = content
                                )
                            )
                            showDialog = false
                        }
                    },
                    enabled = title.isNotBlank(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Salva", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Annulla", fontSize = 15.sp)
                }
            }
        )
    }

    noteToDelete?.let { item ->
        ConfirmDeleteDialog(
            title = "Eliminare nota?",
            message = "Vuoi eliminare \"${item.title}\" dal diario?",
            onConfirm = {
                onDeleteNote(item)
                noteToDelete = null
            },
            onDismiss = { noteToDelete = null }
        )
    }
}

// -------------------------------------------------------------
// 5. RICARICHE & SCORTE FARMACI
// -------------------------------------------------------------
@Composable
fun StockRefillScreen(
    medications: List<MedicationWithSchedules>,
    onUpdateStock: (Long, Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val colors = PilloraTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenHeader(title = "Ricariche & Scorte", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Aggiorna le confezioni in casa per ricevere avvisi prima che finiscano:",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
            }

            items(medications, key = { it.medication.id }) { item ->
                val med = item.medication
                val isLow = med.stockRemaining <= med.stockThresholdAlert

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (isLow) colors.warning else MaterialTheme.colorScheme.outline
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(med.name, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("${med.dosage} • ${med.type.displayName}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                            }
                            if (isLow) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(colors.warningContainer)
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text("Scorta bassa", color = colors.onWarningContainer, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Rimanenti: ${med.stockRemaining}",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isLow) colors.warning else MaterialTheme.colorScheme.primary
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onUpdateStock(med.id, med.stockRemaining + 10) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("+10", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { onUpdateStock(med.id, med.stockRemaining + 30) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("+30", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubScreenHeader(
    title: String,
    onBack: () -> Unit
) {
    val colors = PilloraTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.headerBg)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .testTag("subscreen_back_btn")
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Indietro",
                tint = colors.headerOnBg,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = colors.headerOnBg,
                fontSize = 19.sp
            )
        )
    }
}

@Composable
fun BackupInfoScreen(
    medications: List<MedicationWithSchedules>,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = PilloraTheme.colors

    val alarmManager = remember { context.getSystemService(android.content.Context.ALARM_SERVICE) as android.app.AlarmManager }
    val powerManager = remember { context.getSystemService(android.content.Context.POWER_SERVICE) as android.os.PowerManager }

    val isExactAlarmAllowed = remember {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    val isBatteryOptIgnored = remember {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            powerManager.isIgnoringBatteryOptimizations(context.packageName)
        } else {
            true
        }
    }

    val prefs = remember { context.getSharedPreferences("med_security_prefs", android.content.Context.MODE_PRIVATE) }
    var pinEnabled by remember { mutableStateOf(prefs.getBoolean("pin_enabled", false)) }
    var showPinDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenHeader(title = "Sicurezza & Backup", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // SECTION 1: AFFIDABILITÀ ALLARMI
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.MonitorHeart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Affidabilità Sveglie",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                                Text(
                                    text = "Promemoria puntuali anche a schermo spento",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Sveglie esatte",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (isExactAlarmAllowed) "Attive: suona all'orario preciso" else "Limitato dal sistema",
                                    color = if (isExactAlarmAllowed) colors.success else colors.warning,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (!isExactAlarmAllowed && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                                OutlinedButton(
                                    onClick = {
                                        try {
                                            val intent = Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                                data = Uri.parse("package:${context.packageName}")
                                            }
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                            android.widget.Toast.makeText(context, "Impossibile aprire impostazioni sveglia", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.heightIn(min = 44.dp)
                                ) {
                                    Text("Attiva", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Risparmio batteria",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (isBatteryOptIgnored) "Senza restrizioni" else "Ottimizzato: può ritardare gli avvisi",
                                    color = if (isBatteryOptIgnored) colors.success else colors.warning,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (!isBatteryOptIgnored && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                                Button(
                                    onClick = {
                                        try {
                                            val intent = Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                                data = Uri.parse("package:${context.packageName}")
                                            }
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                            try {
                                                val intent = Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                                context.startActivity(intent)
                                            } catch (_: Exception) {
                                                android.widget.Toast.makeText(context, "Impostazioni batteria non accessibili", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    modifier = Modifier.heightIn(min = 44.dp)
                                ) {
                                    Text("Consenti", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 2: PROTEZIONE PIN
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF7C3AED).copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF7C3AED))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Blocco con PIN (4 cifre)",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = if (pinEnabled) "PIN attivo all'avvio" else "Accesso libero",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            Switch(
                                checked = pinEnabled,
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        showPinDialog = true
                                    } else {
                                        prefs.edit().putBoolean("pin_enabled", false).putString("security_pin", "").apply()
                                        pinEnabled = false
                                        android.widget.Toast.makeText(context, "Blocco PIN disattivato", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // SECTION 3: BACKUP & ESPORTAZIONE
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Copia di Sicurezza Terapia",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "Backup automatico su Google attivo",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "I tuoi dati restano salvati sul telefono durante gli aggiornamenti e vengono copiati sul tuo account Google.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                val sb = StringBuilder()
                                sb.append("=== BACKUP COMPLETO PROMEMORIA FARMACI ===\n")
                                sb.append("Data export: ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())}\n\n")
                                medications.forEach { item ->
                                    val med = item.medication
                                    sb.append("• ${med.name} (${med.dosage}) - ${med.type.displayName}\n")
                                    sb.append("  Istruzioni: ${med.instructions}\n")
                                    sb.append("  Scorta: ${med.stockRemaining} unità\n")
                                    val times = item.schedules.joinToString("; ") { sched ->
                                        "${String.format("%02d:%02d", sched.timeHour, sched.timeMinute)} (${sched.getFrequencyDescription()})"
                                    }
                                    sb.append("  Orari: $times\n\n")
                                }

                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, sb.toString())
                                    type = "text/plain"
                                }
                                val chooser = Intent.createChooser(sendIntent, "Salva o invia elenco farmaci")
                                context.startActivity(chooser)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("btn_export_backup"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Condividi / Esporta Elenco Farmaci", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showPinDialog) {
        SetPinDialog(
            onDismiss = { showPinDialog = false },
            onConfirmPin = { enteredPin ->
                prefs.edit().putBoolean("pin_enabled", true).putString("security_pin", enteredPin).apply()
                pinEnabled = true
                showPinDialog = false
                android.widget.Toast.makeText(context, "PIN di sicurezza impostato!", android.widget.Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun SetPinDialog(
    onDismiss: () -> Unit,
    onConfirmPin: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Imposta PIN di Sicurezza", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Inserisci un codice PIN a 4 cifre per proteggere i tuoi dati:", fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4 && it.all { char -> char.isDigit() }) pin = it },
                    label = { Text("PIN (4 cifre)") },
                    placeholder = { Text("es. 1234") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (pin.length == 4) onConfirmPin(pin) },
                enabled = pin.length == 4,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Salva PIN", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Annulla", fontSize = 15.sp)
            }
        }
    )
}
