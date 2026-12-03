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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DayItem
import com.example.ui.theme.PilloraTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun WeeklyDateStrip(
    weekDays: List<DayItem>,
    selectedCalendar: Calendar,
    onDaySelected: (String) -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onResetToday: () -> Unit,
    isCurrentWeek: Boolean,
    modifier: Modifier = Modifier,
    totalDoses: Int = 0,
    takenDoses: Int = 0
) {
    val todayCal = Calendar.getInstance()
    val isSelectedToday = todayCal.get(Calendar.YEAR) == selectedCalendar.get(Calendar.YEAR) &&
        todayCal.get(Calendar.DAY_OF_YEAR) == selectedCalendar.get(Calendar.DAY_OF_YEAR)

    val dayNameFull = SimpleDateFormat("EEEE", Locale.ITALIAN).format(selectedCalendar.time)
        .replaceFirstChar { it.uppercase() }
    val dayNum = selectedCalendar.get(Calendar.DAY_OF_MONTH)
    val monthShort = SimpleDateFormat("MMM", Locale.ITALIAN).format(selectedCalendar.time)

    val dateSubheader = if (isSelectedToday) {
        "Oggi, $dayNum $monthShort"
    } else {
        "$dayNameFull, $dayNum $monthShort"
    }

    val colors = PilloraTheme.colors
    val allTaken = totalDoses > 0 && takenDoses >= totalDoses

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.subtleBg)
    ) {
        // Week days row with 48dp accessible left & right arrows
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPreviousWeek,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("prev_week_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Settimana precedente",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                weekDays.forEach { day ->
                    DayCell(
                        day = day,
                        onClick = { onDaySelected(day.dateString) }
                    )
                }
            }

            IconButton(
                onClick = onNextWeek,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("next_week_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Settimana successiva",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Compact single-line subheader: date on left, progress pill + "Torna a oggi" on right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = dateSubheader,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 16.sp
                )
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (totalDoses > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (allTaken) colors.successContainer
                                else MaterialTheme.colorScheme.primaryContainer
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (allTaken) "Tutte prese ($takenDoses/$totalDoses)" else "$takenDoses/$totalDoses prese",
                            color = if (allTaken) colors.onSuccessContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (!isSelectedToday || !isCurrentWeek) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable { onResetToday() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("reset_today_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Oggi",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun DayCell(
    day: DayItem,
    onClick: () -> Unit
) {
    val dayLabel = when (day.dayOfWeek1To7) {
        1 -> "LU"
        2 -> "MA"
        3 -> "ME"
        4 -> "GI"
        5 -> "VE"
        6 -> "SA"
        7 -> "DO"
        else -> day.dayNameShort.take(2).uppercase()
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag("day_cell_${day.dateString}")
    ) {
        Text(
            text = dayLabel,
            fontSize = 12.sp,
            fontWeight = if (day.isSelected || day.isToday) FontWeight.Bold else FontWeight.Medium,
            color = if (day.isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false
        )

        Spacer(modifier = Modifier.height(2.dp))

        Box(
            modifier = Modifier
                .size(30.dp)
                .then(
                    when {
                        day.isSelected -> Modifier.background(MaterialTheme.colorScheme.primary, CircleShape)
                        day.isToday -> Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        else -> Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = day.dayNumber.toString(),
                fontSize = 14.sp,
                fontWeight = if (day.isSelected || day.isToday) FontWeight.Bold else FontWeight.SemiBold,
                color = when {
                    day.isSelected -> MaterialTheme.colorScheme.onPrimary
                    day.isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center
            )
        }
    }
}
