package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.InvertColors
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DayAdherence
import com.example.data.model.MedicationType
import com.example.data.model.WeeklyStatisticsState
import com.example.ui.theme.PilloraTheme

@Composable
fun StatisticsScreen(
    statisticsState: WeeklyStatisticsState,
    patientName: String,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onResetToday: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = PilloraTheme.colors

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Settimana", "Per Farmaco", "Fasce Orarie")
    var selectedDayAdherence by remember { mutableStateOf<DayAdherence?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header (48dp touch targets, theme-aware)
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
                    .testTag("stats_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Indietro",
                    tint = colors.headerOnBg,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Statistiche",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = colors.headerOnBg,
                        fontSize = 19.sp
                    )
                )
                Text(
                    text = "Aderenza di $patientName",
                    color = Color(0xFF7DD3FC),
                    fontSize = 13.sp
                )
            }

            IconButton(
                onClick = {
                    val sb = StringBuilder()
                    sb.append("📊 REPORT ADERENZA TERAPIA FARMACOLOGICA\n")
                    sb.append("Paziente: $patientName\n")
                    sb.append("Periodo: ${statisticsState.weekRangeLabel}\n\n")
                    sb.append("• Aderenza complessiva: ${statisticsState.overallPercentage}%\n")
                    sb.append("• Dosi assunte: ${statisticsState.totalTaken} su ${statisticsState.totalScheduled}\n")
                    sb.append("• Serie continuativa: ${statisticsState.consecutiveStreakDays} giorni\n\n")
                    sb.append("Dettaglio giornaliero:\n")
                    statisticsState.dayAdherences.forEach { da ->
                        sb.append("  ${da.dayItem.dayNameShort.uppercase()} ${da.dayItem.dayNumber}: ${da.percentage}% (${da.takenCount}/${da.scheduledCount} dosi)\n")
                    }
                    sb.append("\nDettaglio per farmaco:\n")
                    statisticsState.medicationAdherences.forEach { ma ->
                        sb.append("  ${ma.medication.name} (${ma.medication.dosage}): ${ma.percentage}% (${ma.takenCount}/${ma.scheduledCount} dosi)\n")
                    }
                    sb.append("\nGenerato con l'app MiaCura.")

                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, sb.toString())
                        type = "text/plain"
                    }
                    val chooser = Intent.createChooser(sendIntent, "Condividi report statistiche con il medico")
                    context.startActivity(chooser)
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("stats_share_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Condividi Report",
                    tint = colors.headerOnBg,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Week Navigation Selector
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onPreviousWeek,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("stats_prev_week")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Settimana precedente",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = statisticsState.weekRangeLabel.ifBlank { "Settimana corrente" },
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )

                        if (statisticsState.weekOffset != 0) {
                            Text(
                                text = "Torna a oggi",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { onResetToday() }
                                    .padding(top = 2.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onNextWeek,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("stats_next_week")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Settimana successiva",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Segmented Tabs to eliminate scrolling
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    val isSelected = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else Color.Transparent
                            )
                            .clickable { selectedTab = idx }
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Tab Content
            when (selectedTab) {
                0 -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WeeklyOverviewKpiCard(state = statisticsState)

                        WeeklyBarChartCard(
                            dayAdherences = statisticsState.dayAdherences,
                            selectedDay = selectedDayAdherence,
                            onSelectDay = { day ->
                                selectedDayAdherence = if (selectedDayAdherence == day) null else day
                            }
                        )

                        selectedDayAdherence?.let { da ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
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
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${da.percentage}%",
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${da.dayItem.dayNameShort.uppercase()} ${da.dayItem.dayNumber}",
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            text = if (da.scheduledCount == 0) "Nessuna dose prevista"
                                            else "${da.takenCount} di ${da.scheduledCount} dosi assunte",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 14.sp
                                        )
                                    }
                                    IconButton(
                                        onClick = { selectedDayAdherence = null },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Text("✕", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 18.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (statisticsState.medicationAdherences.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                text = "Nessun farmaco attivo programmato per questa settimana.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(20.dp),
                                fontSize = 15.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(statisticsState.medicationAdherences) { medAdherence ->
                                MedicationAdherenceCard(adherence = medAdherence)
                            }
                        }
                    }
                }

                else -> {
                    TimeSlotsAnalysisCard(timeSlots = statisticsState.timeSlotAdherences)
                }
            }
        }
    }
}

@Composable
private fun WeeklyOverviewKpiCard(state: WeeklyStatisticsState) {
    val colors = PilloraTheme.colors

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_kpi_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(78.dp),
                contentAlignment = Alignment.Center
            ) {
                val animatedPercentage by animateFloatAsState(
                    targetValue = state.overallPercentage / 100f,
                    animationSpec = tween(durationMillis = 800),
                    label = "kpi_progress"
                )

                val gaugeColor = when {
                    state.overallPercentage >= 85 -> colors.success
                    state.overallPercentage >= 65 -> MaterialTheme.colorScheme.primary
                    state.overallPercentage >= 40 -> colors.warning
                    else -> colors.danger
                }
                val trackColor = MaterialTheme.colorScheme.surfaceVariant

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 7.dp.toPx()
                    drawCircle(
                        color = trackColor,
                        style = Stroke(width = strokeWidth)
                    )
                    drawArc(
                        color = gaugeColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedPercentage,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${state.overallPercentage}%",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 19.sp
                    )
                    Text(
                        text = "Aderenza",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                val statusText = when {
                    state.overallPercentage >= 90 -> "Aderenza Eccellente"
                    state.overallPercentage >= 80 -> "Obiettivo Raggiunto"
                    state.overallPercentage >= 60 -> "Aderenza Discreta"
                    else -> "Da migliorare"
                }
                val statusColor = when {
                    state.overallPercentage >= 80 -> colors.success
                    state.overallPercentage >= 60 -> MaterialTheme.colorScheme.primary
                    else -> colors.warning
                }

                Text(
                    text = statusText,
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${state.totalTaken} dosi su ${state.totalScheduled} previste",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.warningContainer)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = "Serie giorni",
                        tint = colors.onWarningContainer,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (state.consecutiveStreakDays > 0)
                            "${state.consecutiveStreakDays} giorni consecutivi"
                        else "Inizia la tua serie!",
                        color = colors.onWarningContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyBarChartCard(
    dayAdherences: List<DayAdherence>,
    selectedDay: DayAdherence?,
    onSelectDay: (DayAdherence) -> Unit
) {
    val colors = PilloraTheme.colors

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_bar_chart_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Assunzioni Giornaliere",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colors.success)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Target 80%",
                        color = colors.success,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val y80 = size.height * (1f - 0.80f)
                    drawLine(
                        color = colors.success.copy(alpha = 0.4f),
                        start = Offset(0f, y80),
                        end = Offset(size.width, y80),
                        strokeWidth = 2f
                    )
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    dayAdherences.forEach { da ->
                        val isSelected = selectedDay == da
                        val isToday = da.dayItem.isToday

                        DayBarColumn(
                            adherence = da,
                            isSelected = isSelected,
                            isToday = isToday,
                            onClick = { onSelectDay(da) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Tocca una colonna per il resoconto del giorno",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DayBarColumn(
    adherence: DayAdherence,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PilloraTheme.colors
    val pct = adherence.percentage
    val hasDoses = adherence.scheduledCount > 0

    val animatedHeightRatio by animateFloatAsState(
        targetValue = if (hasDoses) (pct / 100f).coerceIn(0.08f, 1f) else 0.05f,
        animationSpec = tween(durationMillis = 700),
        label = "bar_height"
    )

    val barBrush = when {
        !hasDoses -> Brush.verticalGradient(listOf(MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.surfaceVariant))
        pct >= 90 -> Brush.verticalGradient(listOf(Color(0xFF10B981), Color(0xFF047857)))
        pct >= 70 -> Brush.verticalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF0369A1)))
        pct > 0 -> Brush.verticalGradient(listOf(Color(0xFFF59E0B), Color(0xFFB45309)))
        else -> Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFFB91C1C)))
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = if (hasDoses) "$pct%" else "-",
            color = when {
                !hasDoses -> MaterialTheme.colorScheme.onSurfaceVariant
                pct >= 80 -> colors.success
                pct > 0 -> colors.warning
                else -> colors.danger
            },
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 2.dp)
        )

        Box(
            modifier = Modifier
                .width(if (isSelected) 24.dp else 20.dp)
                .height(86.dp)
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fraction = animatedHeightRatio)
                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                    .background(barBrush)
                    .border(
                        width = if (isSelected) 2.dp else 0.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                        shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                    )
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = adherence.dayItem.dayNameShort.take(3).uppercase(),
            color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = 11.sp
        )

        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isToday -> MaterialTheme.colorScheme.primary
                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                        else -> Color.Transparent
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${adherence.dayItem.dayNumber}",
                color = if (isToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun MedicationAdherenceCard(adherence: com.example.data.model.MedicationAdherence) {
    val colors = PilloraTheme.colors
    val med = adherence.medication
    val pct = adherence.percentage

    val progressColor = when {
        pct >= 85 -> colors.success
        pct >= 65 -> MaterialTheme.colorScheme.primary
        pct >= 40 -> colors.warning
        else -> colors.danger
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("med_adherence_card_${med.name}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = when (med.type) {
                        MedicationType.GOCCE -> Icons.Default.InvertColors
                        MedicationType.INIEZIONE -> Icons.Default.Vaccines
                        MedicationType.SCIROPPO -> Icons.Default.MedicalServices
                        else -> Icons.Default.Medication
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = med.name,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "${med.dosage} • ${med.type.displayName}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(progressColor.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$pct%",
                        color = progressColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { (pct / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = progressColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${adherence.takenCount} su ${adherence.scheduledCount} dosi settimanali",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )

                val badgeLabel = when {
                    pct == 100 -> "Regolare al 100%"
                    pct >= 80 -> "Buona aderenza"
                    pct > 0 -> "Qualche dimenticanza"
                    else -> "Nessuna dose presa"
                }
                Text(
                    text = badgeLabel,
                    color = progressColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun TimeSlotsAnalysisCard(timeSlots: List<com.example.data.model.TimeSlotAdherence>) {
    val colors = PilloraTheme.colors

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("time_slots_analysis_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            timeSlots.forEach { slot ->
                val slotColor = when {
                    slot.percentage >= 80 -> colors.success
                    slot.percentage >= 60 -> MaterialTheme.colorScheme.primary
                    else -> colors.warning
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val icon = if (slot.slotName.startsWith("Mattina")) Icons.Default.WbSunny
                            else if (slot.slotName.startsWith("Pomeriggio")) Icons.Default.WbTwilight
                            else Icons.Default.CalendarMonth

                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = slot.slotName,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        Text(
                            text = "${slot.percentage}% (${slot.takenCount}/${slot.scheduledCount})",
                            color = slotColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { (slot.percentage / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = slotColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }
    }
}
