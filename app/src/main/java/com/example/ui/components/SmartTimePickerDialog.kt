package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartTimePickerDialog(
    title: String = "Imposta orario dose",
    currentHour: Int,
    currentMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val initialHour = currentHour.coerceIn(0, 23)
    val initialMinute = currentMinute.coerceIn(0, 59)

    var hour by remember { mutableIntStateOf(initialHour) }
    var minute by remember { mutableIntStateOf(initialMinute) }

    var hourField by remember {
        mutableStateOf(TextFieldValue(String.format("%02d", initialHour)))
    }
    var minuteField by remember {
        mutableStateOf(TextFieldValue(String.format("%02d", initialMinute)))
    }
    var hourHasFocus by remember { mutableStateOf(false) }
    var minuteHasFocus by remember { mutableStateOf(false) }

    var useClockMode by remember { mutableStateOf(false) }

    val minuteFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    val parsedHour = hourField.text.toIntOrNull()
    val parsedMinute = minuteField.text.toIntOrNull()
    val hourError = hourField.text.isNotEmpty() && (parsedHour == null || parsedHour !in 0..23)
    val minuteError = minuteField.text.isNotEmpty() && (parsedMinute == null || parsedMinute !in 0..59)
    val isInputValid = useClockMode || (parsedHour in 0..23 && parsedMinute in 0..59)

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .clickable { useClockMode = !useClockMode }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("btn_toggle_clock_mode"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (useClockMode) Icons.Default.Keyboard else Icons.Default.Schedule,
                        contentDescription = if (useClockMode) "Passa a tastiera" else "Passa a orologio",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (useClockMode) "Tastiera" else "Orologio",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (useClockMode) {
                    val clockState = rememberTimePickerState(
                        initialHour = hour,
                        initialMinute = minute,
                        is24Hour = true
                    )
                    LaunchedEffect(clockState.hour, clockState.minute) {
                        hour = clockState.hour
                        minute = clockState.minute
                        hourField = TextFieldValue(String.format("%02d", clockState.hour))
                        minuteField = TextFieldValue(String.format("%02d", clockState.minute))
                    }
                    TimePicker(state = clockState)
                } else {
                    Text(
                        text = "Digita l'orario oppure tocca una scelta rapida:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Big direct numeric input row (HH : MM)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.Top
                    ) {
                        OutlinedTextField(
                            value = hourField,
                            onValueChange = { newVal ->
                                val digits = newVal.text.filter { it.isDigit() }.take(2)
                                hourField = newVal.copy(text = digits)
                                val num = digits.toIntOrNull()
                                if (num != null && num in 0..23) {
                                    hour = num
                                }
                            },
                            label = { Text("Ora (0-23)", fontSize = 13.sp) },
                            isError = hourError,
                            supportingText = if (hourError) {
                                { Text("Inserisci 00–23", fontSize = 11.sp) }
                            } else null,
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { minuteFocusRequester.requestFocus() }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused && !hourHasFocus) {
                                        hourField = hourField.copy(
                                            selection = TextRange(0, hourField.text.length)
                                        )
                                    }
                                    hourHasFocus = focusState.isFocused
                                }
                                .testTag("time_hour_input")
                        )

                        Text(
                            text = ":",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 18.dp)
                        )

                        OutlinedTextField(
                            value = minuteField,
                            onValueChange = { newVal ->
                                val digits = newVal.text.filter { it.isDigit() }.take(2)
                                minuteField = newVal.copy(text = digits)
                                val num = digits.toIntOrNull()
                                if (num != null && num in 0..59) {
                                    minute = num
                                }
                            },
                            label = { Text("Minuti (0-59)", fontSize = 13.sp) },
                            isError = minuteError,
                            supportingText = if (minuteError) {
                                { Text("Inserisci 00–59", fontSize = 11.sp) }
                            } else null,
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { keyboardController?.hide() }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(minuteFocusRequester)
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused && !minuteHasFocus) {
                                        minuteField = minuteField.copy(
                                            selection = TextRange(0, minuteField.text.length)
                                        )
                                    }
                                    minuteHasFocus = focusState.isFocused
                                }
                                .testTag("time_minute_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick minutes row
                    Text(
                        text = "Minuti rapidi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0, 15, 30, 45).forEach { minPreset ->
                            val isSelected = parsedMinute == minPreset
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        minute = minPreset
                                        minuteField = TextFieldValue(String.format("%02d", minPreset))
                                    }
                                    .testTag("chip_quick_minute_$minPreset"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ":${String.format("%02d", minPreset)}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick common medication hours (2 neat rows of 4)
                    Text(
                        text = "Orari comuni (1 tocco)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    val hourRows = listOf(
                        listOf(7, 8, 9, 12),
                        listOf(13, 18, 20, 22)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        hourRows.forEach { rowHours ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowHours.forEach { hPreset ->
                                    val isSelected = parsedHour == hPreset && parsedMinute == 0
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.surfaceVariant
                                            )
                                            .border(
                                                1.dp,
                                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                hour = hPreset
                                                minute = 0
                                                hourField = TextFieldValue(String.format("%02d", hPreset))
                                                minuteField = TextFieldValue("00")
                                            }
                                            .testTag("chip_quick_hour_$hPreset"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${String.format("%02d", hPreset)}:00",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalHour = if (useClockMode) hour else (parsedHour ?: hour).coerceIn(0, 23)
                    val finalMinute = if (useClockMode) minute else (parsedMinute ?: minute).coerceIn(0, 59)
                    onConfirm(finalHour, finalMinute)
                },
                enabled = isInputValid,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_confirm_time")
            ) {
                Text("Imposta", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_cancel_time")
            ) {
                Text("Annulla", fontSize = 15.sp)
            }
        }
    )
}
