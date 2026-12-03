package com.example.ui.components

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfileEntity
import com.example.ui.theme.PilloraTheme

@Composable
fun TopBarWithProfile(
    currentProfile: UserProfileEntity?,
    isAllProfilesSelected: Boolean,
    profiles: List<UserProfileEntity>,
    onSelectProfile: (UserProfileEntity) -> Unit,
    onSelectAllProfiles: () -> Unit,
    onAddProfile: (name: String, relationship: String, colorHex: String) -> Unit,
    onEditProfile: (UserProfileEntity) -> Unit,
    onDeleteProfile: (UserProfileEntity) -> Unit,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false,
    onToggleTheme: (() -> Unit)? = null,
    onShareSchedule: (() -> Unit)? = null
) {
    var showProfileManagerDialog by remember { mutableStateOf(false) }

    val avatarColor = remember(currentProfile, isAllProfilesSelected) {
        if (isAllProfilesSelected) {
            Color(0xFF7C3AED)
        } else {
            val hex = currentProfile?.avatarColorHex ?: "#0284C7"
            try {
                Color(android.graphics.Color.parseColor(hex))
            } catch (_: Exception) {
                Color(0xFF0284C7)
            }
        }
    }

    val displayName = remember(currentProfile, isAllProfilesSelected) {
        if (isAllProfilesSelected) "Tutti i profili"
        else currentProfile?.name ?: "Paziente"
    }

    val headerColors = PilloraTheme.colors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(headerColors.headerBg)
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile selector chip (>= 48dp touch target)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(headerColors.headerChipBg)
                    .clickable { showProfileManagerDialog = true }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("profile_selector_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(avatarColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (isAllProfilesSelected) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = "Tutti i profili",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Text(
                            text = displayName.trim().take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = headerColors.headerOnBg,
                                fontSize = 16.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Cambia utente",
                            tint = headerColors.headerOnBg.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (!isAllProfilesSelected && currentProfile?.relationship?.isNotBlank() == true) {
                        Text(
                            text = currentProfile.relationship,
                            color = Color(0xFF7DD3FC),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (onToggleTheme != null) {
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("theme_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (isDarkTheme) "Passa a tema chiaro" else "Passa a tema scuro",
                        tint = headerColors.headerOnBg,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            if (onShareSchedule != null) {
                IconButton(
                    onClick = onShareSchedule,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("share_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Condividi piano terapeutico",
                        tint = headerColors.headerOnBg,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }

    if (showProfileManagerDialog) {
        ProfileManagerDialog(
            currentProfile = currentProfile,
            isAllProfilesSelected = isAllProfilesSelected,
            profiles = profiles,
            onDismiss = { showProfileManagerDialog = false },
            onSelectProfile = { profile ->
                onSelectProfile(profile)
                showProfileManagerDialog = false
            },
            onSelectAllProfiles = {
                onSelectAllProfiles()
                showProfileManagerDialog = false
            },
            onAddProfile = onAddProfile,
            onEditProfile = onEditProfile,
            onDeleteProfile = onDeleteProfile
        )
    }
}

@Composable
private fun ProfileManagerDialog(
    currentProfile: UserProfileEntity?,
    isAllProfilesSelected: Boolean,
    profiles: List<UserProfileEntity>,
    onDismiss: () -> Unit,
    onSelectProfile: (UserProfileEntity) -> Unit,
    onSelectAllProfiles: () -> Unit,
    onAddProfile: (String, String, String) -> Unit,
    onEditProfile: (UserProfileEntity) -> Unit,
    onDeleteProfile: (UserProfileEntity) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<UserProfileEntity?>(null) }
    var profileToDelete by remember { mutableStateOf<UserProfileEntity?>(null) }
    val colors = PilloraTheme.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Persone e Profili",
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Tocca una persona per vedere le sue medicine o aggiungine un'altra:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(profiles, key = { it.id }) { prof ->
                        val isCurrent = !isAllProfilesSelected && currentProfile?.id == prof.id
                        val avatarColor = try {
                            Color(android.graphics.Color.parseColor(prof.avatarColorHex))
                        } catch (_: Exception) {
                            MaterialTheme.colorScheme.primary
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectProfile(prof) }
                                .border(
                                    width = if (isCurrent) 2.dp else 1.dp,
                                    color = if (isCurrent) avatarColor else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(14.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrent) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(avatarColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = prof.name.trim().take(1).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 16.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = prof.name,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 16.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isCurrent) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(MaterialTheme.colorScheme.primary)
                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "Attivo",
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = prof.relationship,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 13.sp
                                    )
                                }

                                IconButton(
                                    onClick = { editingProfile = prof },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Modifica profilo",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                if (profiles.size > 1) {
                                    IconButton(
                                        onClick = { profileToDelete = prof },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Elimina profilo",
                                            tint = colors.danger,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectAllProfiles() }
                                .border(
                                    width = if (isAllProfilesSelected) 2.dp else 1.dp,
                                    color = if (isAllProfilesSelected) Color(0xFF7C3AED) else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(14.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isAllProfilesSelected) {
                                    Color(0xFF7C3AED).copy(alpha = 0.14f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF7C3AED)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Groups,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Tutti i profili",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "Vista combinata per tutta la famiglia",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 13.sp
                                    )
                                }

                                if (isAllProfilesSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selezionato",
                                        tint = Color(0xFF7C3AED),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_add_new_profile"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Aggiungi familiare", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Chiudi", fontSize = 15.sp)
            }
        }
    )

    if (showAddDialog) {
        AddEditProfileModal(
            initialProfile = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, rel, col ->
                onAddProfile(name, rel, col)
                showAddDialog = false
            }
        )
    }

    editingProfile?.let { prof ->
        AddEditProfileModal(
            initialProfile = prof,
            onDismiss = { editingProfile = null },
            onSave = { name, rel, col ->
                onEditProfile(prof.copy(name = name, relationship = rel, avatarColorHex = col))
                editingProfile = null
            }
        )
    }

    profileToDelete?.let { prof ->
        AlertDialog(
            onDismissRequest = { profileToDelete = null },
            title = { Text("Eliminare il profilo?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Sei sicuro di voler eliminare il profilo di ${prof.name}? I suoi farmaci e promemoria associati verranno rimossi.",
                    fontSize = 15.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProfile(prof)
                        profileToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.danger),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Elimina", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { profileToDelete = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Annulla", fontSize = 15.sp)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddEditProfileModal(
    initialProfile: UserProfileEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, relationship: String, colorHex: String) -> Unit
) {
    var name by remember { mutableStateOf(initialProfile?.name ?: "") }
    val relationshipOptions = listOf("Personale", "Mamma", "Papà", "Figlio/a", "Nonno/a", "Paziente assistito", "Altro")
    var selectedRelationship by remember { mutableStateOf(initialProfile?.relationship ?: "Personale") }

    val colorPalette = listOf(
        "#0284C7" to "Blu Medico",
        "#0891B2" to "Turchese",
        "#059669" to "Smeraldo",
        "#7C3AED" to "Viola",
        "#E11D48" to "Corallo",
        "#D97706" to "Ambra"
    )
    var selectedColorHex by remember { mutableStateOf(initialProfile?.avatarColorHex ?: "#0284C7") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialProfile == null) "Nuovo Profilo" else "Modifica Profilo",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome della persona *") },
                    placeholder = { Text("es. Maria, Marco, Nonna...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_profile_name_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text("Ruolo:", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    relationshipOptions.forEach { rel ->
                        val isSelected = selectedRelationship == rel
                        Box(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { selectedRelationship = rel }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = rel,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text("Colore distintivo:", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    colorPalette.forEach { (hex, label) ->
                        val col = Color(android.graphics.Color.parseColor(hex))
                        val isSelected = selectedColorHex == hex
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(col)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColorHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = label,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name.trim(), selectedRelationship, selectedColorHex)
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_profile_btn")
            ) {
                Text("Salva", fontSize = 15.sp, fontWeight = FontWeight.Bold)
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
