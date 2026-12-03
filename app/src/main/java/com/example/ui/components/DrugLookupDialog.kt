package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.MedicationType
import com.example.data.network.DrugDatabaseClient
import com.example.data.network.DrugPrecheckResult
import com.example.data.network.DrugSearchScope
import com.example.ui.theme.PilloraTheme
import kotlinx.coroutines.launch
import java.net.URLEncoder

data class DrugAutofillData(
    val suggestedName: String,
    val activeIngredient: String,
    val suggestedDosage: String,
    val suggestedType: MedicationType?,
    val suggestedInstructions: String,
    val suggestedNotes: String
)

private sealed class LookupUiState {
    object Idle : LookupUiState()
    data class Loading(val message: String) : LookupUiState()
    data class DisambiguateBrand(val data: DrugPrecheckResult.BrandDetected) : LookupUiState()
    data class Results(
        val data: DrugPrecheckResult.DirectResults,
        val originBrandInfo: DrugPrecheckResult.BrandDetected? = null
    ) : LookupUiState()
    data class Empty(
        val query: String,
        val reason: String,
        val originBrandInfo: DrugPrecheckResult.BrandDetected? = null
    ) : LookupUiState()
    data class Error(val message: String) : LookupUiState()
}

@Composable
fun DrugLookupDialog(
    initialQuery: String,
    onDismiss: () -> Unit,
    onApply: (DrugAutofillData) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = PilloraTheme.colors

    var query by remember { mutableStateOf(initialQuery.trim()) }
    var uiState by remember { mutableStateOf<LookupUiState>(LookupUiState.Idle) }

    fun launchSearch(searchTerm: String) {
        val clean = searchTerm.trim()
        if (clean.length < 2) {
            uiState = LookupUiState.Error("Inserisci almeno 2 lettere del farmaco o del principio attivo.")
            return
        }
        uiState = LookupUiState.Loading("Consultazione database internazionali...")
        scope.launch {
            uiState = when (val res = DrugDatabaseClient.inspectQuery(clean)) {
                is DrugPrecheckResult.BrandDetected -> LookupUiState.DisambiguateBrand(res)
                is DrugPrecheckResult.DirectResults -> LookupUiState.Results(res)
                is DrugPrecheckResult.NotFound -> LookupUiState.Empty(res.query, res.reason)
                is DrugPrecheckResult.Error -> LookupUiState.Error(res.message)
            }
        }
    }

    fun chooseScope(
        brandData: DrugPrecheckResult.BrandDetected,
        chosenScope: DrugSearchScope
    ) {
        val label = if (chosenScope == DrugSearchScope.BRAND_PRODUCT) {
            "Caricamento schede di ${brandData.enteredBrand}..."
        } else {
            "Caricamento schede di ${brandData.activeIngredientDisplay}..."
        }
        uiState = LookupUiState.Loading(label)
        scope.launch {
            val res = DrugDatabaseClient.fetchAfterScopeChoice(
                brandName = brandData.enteredBrand,
                activeIngredientDisplay = brandData.activeIngredientDisplay,
                activeIngredientQueries = brandData.activeIngredientQueries,
                existingBrandPreview = brandData.previewBrandResults,
                scope = chosenScope
            )
            uiState = when (res) {
                is DrugPrecheckResult.DirectResults -> LookupUiState.Results(res, originBrandInfo = brandData)
                is DrugPrecheckResult.NotFound -> LookupUiState.Empty(res.query, res.reason, originBrandInfo = brandData)
                is DrugPrecheckResult.Error -> LookupUiState.Error(res.message)
                is DrugPrecheckResult.BrandDetected -> LookupUiState.DisambiguateBrand(res)
            }
        }
    }

    LaunchedEffect(Unit) {
        if (initialQuery.trim().length >= 2) {
            launchSearch(initialQuery.trim())
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 20.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = "Database Internazionale",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Ricerca Farmaci Online",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )
                            Text(
                                text = "OpenFDA • NIH RxNorm • AIFA / EMA",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_close_drug_lookup")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Chiudi ricerca",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("Nome farmaco o principio attivo") },
                        placeholder = { Text("es. Tachipirina, Oki, Ibuprofen") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { launchSearch(query) }),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("drug_lookup_query_input")
                    )

                    Button(
                        onClick = { launchSearch(query) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("btn_execute_drug_lookup")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Cerca",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 200.dp, max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (val state = uiState) {
                        is LookupUiState.Idle -> {
                            IdleSearchTips(
                                onPickExample = { sample ->
                                    query = sample
                                    launchSearch(sample)
                                }
                            )
                        }

                        is LookupUiState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator()
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = state.message,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        is LookupUiState.DisambiguateBrand -> {
                            BrandVsIngredientPromptCard(
                                brandData = state.data,
                                onChooseBrand = { chooseScope(state.data, DrugSearchScope.BRAND_PRODUCT) },
                                onChooseIngredient = { chooseScope(state.data, DrugSearchScope.ACTIVE_INGREDIENT) }
                            )
                        }

                        is LookupUiState.Results -> {
                            DrugResultsSection(
                                results = state.data,
                                originBrandInfo = state.originBrandInfo,
                                originalTypedQuery = query,
                                onSwitchScope = { targetScope ->
                                    state.originBrandInfo?.let { chooseScope(it, targetScope) }
                                },
                                onApply = onApply,
                                onOpenUrl = { url ->
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                }
                            )
                        }

                        is LookupUiState.Empty -> {
                            EmptyOrRegionalFallbackCard(
                                query = state.query,
                                reason = state.reason,
                                originBrandInfo = state.originBrandInfo,
                                onSwitchToIngredient = {
                                    state.originBrandInfo?.let {
                                        chooseScope(it, DrugSearchScope.ACTIVE_INGREDIENT)
                                    }
                                },
                                onOpenUrl = { url ->
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                }
                            )
                        }

                        is LookupUiState.Error -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = colors.dangerContainer),
                                border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WarningAmber,
                                        contentDescription = null,
                                        tint = colors.danger
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = state.message,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Le schede provengono da banche dati pubbliche (OpenFDA / NIH RxNorm, in inglese) a scopo informativo e non sostituiscono il parere del medico.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IdleSearchTips(onPickExample: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Come cercare",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Inserisci il nome commerciale (es. Tachipirina, Oki) o il principio attivo (es. Ibuprofen, Metformin).",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }

        Text(
            text = "Esempi rapidi:",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Tachipirina", "Oki", "Ibuprofen", "Augmentin", "Ozempic", "Metformin").forEach { sample ->
                Box(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable { onPickExample(sample) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = sample,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun BrandVsIngredientPromptCard(
    brandData: DrugPrecheckResult.BrandDetected,
    onChooseBrand: () -> Unit,
    onChooseIngredient: () -> Unit
) {
    val colors = PilloraTheme.colors

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("brand_vs_ingredient_prompt"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Hai cercato «${brandData.enteredBrand}»",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Principio attivo: ${brandData.activeIngredientDisplay}",
                color = colors.success,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onChooseBrand)
                    .testTag("btn_choose_brand_info"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalPharmacy,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Scheda prodotto «${brandData.enteredBrand}»",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        val brandSub = if (brandData.previewBrandResults.isNotEmpty()) {
                            "${brandData.previewBrandResults.size} schede disponibili su OpenFDA"
                        } else {
                            "Verifica su OpenFDA e portali AIFA / EMA"
                        }
                        Text(
                            text = brandSub,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onChooseIngredient)
                    .testTag("btn_choose_ingredient_info"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, colors.success),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Biotech,
                        contentDescription = null,
                        tint = colors.success,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Principio attivo «${brandData.activeIngredientDisplay}»",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Posologia standard e avvertenze della molecola",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrugResultsSection(
    results: DrugPrecheckResult.DirectResults,
    originBrandInfo: DrugPrecheckResult.BrandDetected?,
    originalTypedQuery: String,
    onSwitchScope: (DrugSearchScope) -> Unit,
    onApply: (DrugAutofillData) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val colors = PilloraTheme.colors
    var selectedIndex by remember(results) { mutableIntStateOf(0) }
    val selectedEntry = results.entries.getOrNull(selectedIndex) ?: return

    var selectedStrength by remember(results, selectedIndex) {
        mutableStateOf(
            selectedEntry.extractedStrength.ifBlank { results.rxNormStrengths.firstOrNull().orEmpty() }
        )
    }
    var showWarnings by remember(selectedEntry.id) { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val badgeText = if (results.scope == DrugSearchScope.BRAND_PRODUCT) {
            "Farmaco: ${results.queryDisplay}"
        } else {
            "Principio Attivo: ${results.activeIngredientDisplay}"
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (results.scope == DrugSearchScope.BRAND_PRODUCT) MaterialTheme.colorScheme.primaryContainer
                    else colors.successContainer
                )
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = badgeText,
                color = if (results.scope == DrugSearchScope.BRAND_PRODUCT) MaterialTheme.colorScheme.onPrimaryContainer else colors.onSuccessContainer,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (originBrandInfo != null) {
            val switchTo = if (results.scope == DrugSearchScope.BRAND_PRODUCT) {
                DrugSearchScope.ACTIVE_INGREDIENT
            } else {
                DrugSearchScope.BRAND_PRODUCT
            }
            val switchLabel = if (switchTo == DrugSearchScope.ACTIVE_INGREDIENT) "Vedi principio attivo" else "Vedi farmaco"
            TextButton(onClick = { onSwitchScope(switchTo) }) {
                Text(switchLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (results.entries.size > 1) {
        Text(
            text = "Formulazioni trovate (${results.entries.size}):",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            results.entries.forEachIndexed { idx, entry ->
                val isSel = idx == selectedIndex
                val title = buildString {
                    append(entry.brandName.ifBlank { entry.genericName }.take(20))
                    if (entry.extractedStrength.isNotBlank()) append(" ${entry.extractedStrength}")
                }
                Box(
                    modifier = Modifier
                        .heightIn(min = 38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSel) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { selectedIndex = idx }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (results.rxNormStrengths.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Dosaggi standard (tocca per selezionare):",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                results.rxNormStrengths.forEach { strength ->
                    val isSel = selectedStrength.equals(strength, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSel) colors.success else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { selectedStrength = strength }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strength,
                            color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = selectedEntry.brandName.ifBlank { selectedEntry.genericName },
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
            if (selectedEntry.genericName.isNotBlank()) {
                Text(
                    text = "Principio attivo: ${selectedEntry.genericName}",
                    color = colors.success,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            val metaLine = listOfNotNull(
                selectedEntry.dosageFormLocalized.takeIf { it.isNotBlank() },
                selectedEntry.routeLocalized.takeIf { it.isNotBlank() }?.let { "Via: $it" },
                selectedEntry.manufacturer.takeIf { it.isNotBlank() }
            ).joinToString(" • ")
            if (metaLine.isNotBlank()) {
                Text(text = metaLine, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.successContainer)
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = "POSOLOGIA (EN - OpenFDA)",
                        color = colors.onSuccessContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = selectedEntry.dosageAndAdministration.take(1500),
                        color = colors.onSuccessContainer,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = "INDICAZIONI",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = selectedEntry.indicationsAndUsage.take(1000),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            if (selectedEntry.warnings.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.warningContainer)
                        .clickable { showWarnings = !showWarnings }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Avvertenze e precauzioni",
                        color = colors.onWarningContainer,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = if (showWarnings) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = colors.onWarningContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (showWarnings) {
                    Text(
                        text = selectedEntry.warnings.take(1200),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            OfficialPortalsRow(
                searchLabel = originBrandInfo?.enteredBrand ?: selectedEntry.genericName.ifBlank { originalTypedQuery },
                onOpenUrl = onOpenUrl
            )
        }
    }

    Button(
        onClick = {
            val preferredName = when {
                results.scope == DrugSearchScope.BRAND_PRODUCT ->
                    originBrandInfo?.enteredBrand ?: selectedEntry.brandName.ifBlank { originalTypedQuery }
                originalTypedQuery.isNotBlank() -> originalTypedQuery.replaceFirstChar { it.titlecase() }
                else -> selectedEntry.genericName
            }
            val concisePosology = selectedEntry.dosageAndAdministration
                .replace("\n", " ")
                .take(160)
                .let { if (selectedEntry.dosageAndAdministration.length > 160) "$it..." else it }

            val noteSummary = buildString {
                if (selectedEntry.genericName.isNotBlank()) {
                    append("Principio attivo: ${selectedEntry.genericName}\n")
                }
                append("Fonte: ${selectedEntry.sourceDatabase}")
            }

            onApply(
                DrugAutofillData(
                    suggestedName = preferredName,
                    activeIngredient = selectedEntry.genericName,
                    suggestedDosage = selectedStrength.ifBlank { selectedEntry.extractedStrength },
                    suggestedType = selectedEntry.mappedMedicationType,
                    suggestedInstructions = concisePosology,
                    suggestedNotes = noteSummary
                )
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .testTag("btn_apply_drug_info"),
        colors = ButtonDefaults.buttonColors(containerColor = colors.success, contentColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Applica dati al farmaco", fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EmptyOrRegionalFallbackCard(
    query: String,
    reason: String,
    originBrandInfo: DrugPrecheckResult.BrandDetected?,
    onSwitchToIngredient: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val colors = PilloraTheme.colors

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Nessuna scheda diretta per \"$query\"",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = reason,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            if (originBrandInfo != null) {
                Button(
                    onClick = onSwitchToIngredient,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_fallback_to_ingredient"),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.success, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Biotech, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Cerca principio attivo: ${originBrandInfo.activeIngredientDisplay}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OfficialPortalsRow(searchLabel = query, onOpenUrl = onOpenUrl)
        }
    }
}

@Composable
private fun OfficialPortalsRow(
    searchLabel: String,
    onOpenUrl: (String) -> Unit
) {
    val encoded = remember(searchLabel) {
        runCatching { URLEncoder.encode(searchLabel.trim(), "UTF-8") }.getOrDefault(searchLabel.trim())
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Foglietti illustrativi ufficiali:",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onOpenUrl("https://medicinali.aifa.gov.it/") },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("AIFA (Italia)", fontSize = 12.sp)
            }

            OutlinedButton(
                onClick = { onOpenUrl("https://www.ema.europa.eu/en/search?search_api_fulltext=$encoded") },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("EMA (Europa)", fontSize = 12.sp)
            }

            OutlinedButton(
                onClick = { onOpenUrl("https://dailymed.nlm.nih.gov/dailymed/search.cfm?query=$encoded") },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("DailyMed (NIH)", fontSize = 12.sp)
            }
        }
    }
}
