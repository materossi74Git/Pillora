package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.SubScreen

@Composable
fun HealthMenuScreen(
    onNavigateSubScreen: (SubScreen) -> Unit,
    onNavigateFarmaci: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Strumenti di Salute",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 20.sp
            )
        )

        // Zero-scroll 2-column x 3-row Grid filling available height
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HubGridTile(
                    title = "Statistiche",
                    subtitle = "Grafici e aderenza settimanale",
                    icon = Icons.Default.QueryStats,
                    accent = Color(0xFF059669),
                    testTag = "menu_statistiche",
                    onClick = { onNavigateSubScreen(SubScreen.STATISTICHE) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                HubGridTile(
                    title = "Salute",
                    subtitle = "Pressione, glicemia, battiti e peso",
                    icon = Icons.Default.MonitorHeart,
                    accent = Color(0xFF0284C7),
                    testTag = "menu_tracker_salute",
                    onClick = { onNavigateSubScreen(SubScreen.TRACKER_SALUTE) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HubGridTile(
                    title = "Appuntamenti",
                    subtitle = "Visite mediche ed esami",
                    icon = Icons.Default.CalendarMonth,
                    accent = Color(0xFF2563EB),
                    testTag = "menu_appuntamenti",
                    onClick = { onNavigateSubScreen(SubScreen.APPUNTAMENTI) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                HubGridTile(
                    title = "Medici",
                    subtitle = "Numeri di telefono dei dottori",
                    icon = Icons.Default.People,
                    accent = Color(0xFF0D9488),
                    testTag = "menu_medici",
                    onClick = { onNavigateSubScreen(SubScreen.MEDICI) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HubGridTile(
                    title = "Ricariche",
                    subtitle = "Scorte pillole e avvisi esaurimento",
                    icon = Icons.Default.Restore,
                    accent = Color(0xFF7C3AED),
                    testTag = "menu_ricariche",
                    onClick = { onNavigateSubScreen(SubScreen.RICARICHE) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                HubGridTile(
                    title = "Diario",
                    subtitle = "Sintomi e note quotidiane",
                    icon = Icons.Default.EditNote,
                    accent = Color(0xFFEA580C),
                    testTag = "menu_note_diario",
                    onClick = { onNavigateSubScreen(SubScreen.NOTE_DIARIO) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
        }

        // Widget Home Highlight Strip
        CompactUtilityTile(
            title = "Widget Schermata Home (Prossima Dose, Lista & Scorte)",
            icon = Icons.Default.Widgets,
            accent = Color(0xFF0284C7),
            testTag = "menu_widgets_home",
            onClick = { onNavigateSubScreen(SubScreen.WIDGET_HOME) },
            modifier = Modifier.fillMaxWidth()
        )

        // Compact Bottom Utility Strip (Backup/PIN & Updates)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CompactUtilityTile(
                title = "Sicurezza & Backup",
                icon = Icons.Default.Assignment,
                accent = Color(0xFF0284C7),
                testTag = "menu_backup_info",
                onClick = { onNavigateSubScreen(SubScreen.BACKUP_INFO) },
                modifier = Modifier.weight(1f)
            )
            CompactUtilityTile(
                title = "Aggiornamenti",
                icon = Icons.Default.SystemUpdate,
                accent = Color(0xFF4F46E5),
                testTag = "menu_aggiornamenti_app",
                onClick = { onNavigateSubScreen(SubScreen.AGGIORNAMENTI) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HubGridTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactUtilityTile(
    title: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
