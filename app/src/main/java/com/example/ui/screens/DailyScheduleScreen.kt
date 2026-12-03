package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DoseScheduleEntity
import com.example.data.model.IntakeStatus
import com.example.data.model.ScheduledDoseItem
import com.example.ui.components.DoseCard
import com.example.ui.components.NotificationSettingsDialog
import com.example.ui.theme.PilloraTheme

@Composable
fun DailyScheduleScreen(
    doses: List<ScheduledDoseItem>,
    onMarkStatus: (ScheduledDoseItem, IntakeStatus) -> Unit,
    onSnooze: (ScheduledDoseItem) -> Unit,
    onTestNotification: (ScheduledDoseItem) -> Unit,
    onUpdateSchedule: (DoseScheduleEntity) -> Unit,
    onAddMedicationClick: () -> Unit,
    onViewWeeklySchedule: () -> Unit,
    onViewStatistics: () -> Unit = {},
    lowStockMedicationNames: List<String> = emptyList(),
    modifier: Modifier = Modifier
) {
    var editingScheduleItem by remember { mutableStateOf<ScheduledDoseItem?>(null) }
    val colors = PilloraTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Optional slim 1-line Low Stock Warning Banner
            if (lowStockMedicationNames.isNotEmpty()) {
                item(key = "low_stock_banner") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.warningContainer)
                            .border(1.dp, colors.warning.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Scorte in esaurimento",
                            tint = colors.onWarningContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Scorte basse: ${lowStockMedicationNames.joinToString(", ")}",
                            color = colors.onWarningContainer,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (doses.isEmpty()) {
                item {
                    EmptyDosesCard(onAddMedication = onAddMedicationClick)
                }
            } else {
                items(doses, key = { "dose_${it.schedule.id}_${it.dateString}" }) { item ->
                    DoseCard(
                        doseItem = item,
                        onMarkStatus = { status -> onMarkStatus(item, status) },
                        onSnooze = { onSnooze(item) },
                        onTestNotification = { onTestNotification(item) },
                        onEditSchedule = { editingScheduleItem = item }
                    )
                }
            }
        }

        // Clearly labeled FAB for elderly users
        ExtendedFloatingActionButton(
            onClick = onAddMedicationClick,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(16.dp),
            icon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Aggiungi farmaco",
                    modifier = Modifier.size(24.dp)
                )
            },
            text = {
                Text(
                    text = "Aggiungi",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("fab_add_medication")
        )
    }

    editingScheduleItem?.let { item ->
        NotificationSettingsDialog(
            medicationName = item.medication.name,
            schedule = item.schedule,
            onDismiss = { editingScheduleItem = null },
            onSave = { updatedSchedule ->
                onUpdateSchedule(updatedSchedule)
                editingScheduleItem = null
            },
            onTestNotification = { updatedSchedule ->
                onTestNotification(item.copy(schedule = updatedSchedule))
            }
        )
    }
}

@Composable
private fun EmptyDosesCard(onAddMedication: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.EventAvailable,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Nessuna medicina per questa giornata",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Aggiungi i tuoi farmaci per ricevere i promemoria all'orario giusto.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 15.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onAddMedication,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_empty_add_med")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Aggiungi farmaco", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
