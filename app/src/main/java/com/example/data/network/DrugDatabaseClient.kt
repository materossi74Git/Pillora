package com.example.data.network

import com.example.data.model.MedicationType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class DrugSearchScope {
    BRAND_PRODUCT,
    ACTIVE_INGREDIENT
}

data class DrugLookupEntry(
    val id: String,
    val brandName: String,
    val genericName: String,
    val substanceName: String,
    val manufacturer: String,
    val dosageFormRaw: String,
    val dosageFormLocalized: String,
    val routeRaw: String,
    val routeLocalized: String,
    val mappedMedicationType: MedicationType?,
    val extractedStrength: String,
    val indicationsAndUsage: String,
    val dosageAndAdministration: String,
    val warnings: String,
    val sourceDatabase: String,
    val rxCui: String? = null
)

sealed class DrugPrecheckResult {
    /**
     * Triggered when the user enters a commercial drug/brand name rather than the active ingredient.
     * The UI asks whether the user wants information about the specific brand drug or the active ingredient.
     */
    data class BrandDetected(
        val enteredBrand: String,
        val activeIngredientDisplay: String,
        val activeIngredientQueries: List<String>,
        val previewBrandResults: List<DrugLookupEntry>,
        val rxNormStrengths: List<String> = emptyList()
    ) : DrugPrecheckResult()

    data class DirectResults(
        val queryDisplay: String,
        val activeIngredientDisplay: String,
        val scope: DrugSearchScope,
        val entries: List<DrugLookupEntry>,
        val rxNormStrengths: List<String> = emptyList()
    ) : DrugPrecheckResult()

    data class NotFound(
        val query: String,
        val reason: String
    ) : DrugPrecheckResult()

    data class Error(
        val message: String
    ) : DrugPrecheckResult()
}

object DrugDatabaseClient {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private const val OPEN_FDA_BASE = "https://api.fda.gov/drug/label.json"
    private const val RX_NAV_BASE = "https://rxnav.nlm.nih.gov/REST"

    /**
     * Inspects the user's query against the local international catalog + live OpenFDA & NIH RxNorm APIs.
     * Automatically distinguishes between brand name and active ingredient.
     */
    suspend fun inspectQuery(rawQuery: String): DrugPrecheckResult = withContext(Dispatchers.IO) {
        val trimmed = rawQuery.trim()
        if (trimmed.length < 2) {
            return@withContext DrugPrecheckResult.Error("Inserisci almeno 2 caratteri per la ricerca.")
        }

        val cleanName = InternationalDrugCatalog.normalizeDrugNameQuery(trimmed)

        try {
            // 1. Check local bilingual brand map (e.g., Tachipirina, Oki, Eutirox, Advil, Ozempic...)
            val localBrand = InternationalDrugCatalog.resolveBrand(cleanName)
            if (localBrand != null) {
                return@withContext coroutineScope {
                    val brandDeferred = async {
                        searchOpenFdaByField("openfda.brand_name", localBrand.brandDisplay, limit = 6)
                    }
                    val strengthsDeferred = async {
                        val firstTerm = localBrand.apiIngredientTerms.firstOrNull().orEmpty()
                        if (firstTerm.isNotBlank()) fetchRxNormStrengths(firstTerm) else emptyList()
                    }
                    DrugPrecheckResult.BrandDetected(
                        enteredBrand = localBrand.brandDisplay,
                        activeIngredientDisplay = localBrand.activeIngredientDisplay,
                        activeIngredientQueries = localBrand.apiIngredientTerms,
                        previewBrandResults = brandDeferred.await(),
                        rxNormStrengths = strengthsDeferred.await()
                    )
                }
            }

            // 2. Check local bilingual Italian -> INN active ingredient map (e.g., Paracetamolo, Ibuprofene...)
            val localIngredient = InternationalDrugCatalog.resolveActiveIngredient(cleanName)
            if (localIngredient != null) {
                return@withContext fetchIngredientResultsInternal(
                    displayTitle = localIngredient.displayTitle,
                    ingredientQueries = localIngredient.apiIngredientTerms
                )
            }

            // 3. Unknown term -> query live international APIs (OpenFDA + NIH RxNorm) in parallel
            coroutineScope {
                val brandSearchDeferred = async {
                    searchOpenFdaByField("openfda.brand_name", cleanName, limit = 8)
                }
                val genericSearchDeferred = async {
                    searchOpenFdaByField("openfda.generic_name", cleanName, limit = 8)
                }
                val substanceSearchDeferred = async {
                    searchOpenFdaByField("openfda.substance_name", cleanName, limit = 6)
                }
                val rxNormRoleDeferred = async {
                    inspectRxNormConcept(cleanName)
                }

                val brandResults = brandSearchDeferred.await()
                val genericResults = (genericSearchDeferred.await() + substanceSearchDeferred.await())
                    .distinctBy { it.id }
                val rxNormInfo = rxNormRoleDeferred.await()

                val normalizedLower = cleanName.lowercase(Locale.ROOT)
                val matchesGenericDirectly = genericResults.any { entry ->
                    entry.genericName.lowercase(Locale.ROOT).contains(normalizedLower) ||
                        entry.substanceName.lowercase(Locale.ROOT).contains(normalizedLower)
                }

                // Case A: RxNorm explicitly classifies this as a Brand Name (BN) or Branded Drug (SBD),
                // OR OpenFDA found brand matches without matching generic/substance names directly.
                if ((brandResults.isNotEmpty() && !matchesGenericDirectly) ||
                    (rxNormInfo?.isBrand == true && rxNormInfo.ingredientNames.isNotEmpty())
                ) {
                    val detectedIngredients = when {
                        rxNormInfo?.ingredientNames?.isNotEmpty() == true -> rxNormInfo.ingredientNames
                        brandResults.isNotEmpty() -> extractIngredientsFromEntries(brandResults)
                        else -> emptyList()
                    }
                    val ingredientDisplay = if (detectedIngredients.isNotEmpty()) {
                        detectedIngredients.joinToString(" + ") { formatTitleCase(it) }
                    } else {
                        brandResults.firstOrNull()?.genericName?.takeIf { it.isNotBlank() }
                            ?: "Principio attivo non specificato"
                    }
                    val ingredientQueries = if (detectedIngredients.isNotEmpty()) {
                        detectedIngredients
                    } else {
                        listOf(ingredientDisplay)
                    }

                    val brandDisplayName = brandResults.firstOrNull()?.brandName
                        ?.takeIf { it.isNotBlank() && it.equals(cleanName, ignoreCase = true) }
                        ?: formatTitleCase(cleanName)

                    val strengths = ingredientQueries.firstOrNull()?.let { fetchRxNormStrengths(it) }.orEmpty()

                    return@coroutineScope DrugPrecheckResult.BrandDetected(
                        enteredBrand = brandDisplayName,
                        activeIngredientDisplay = ingredientDisplay,
                        activeIngredientQueries = ingredientQueries,
                        previewBrandResults = brandResults,
                        rxNormStrengths = strengths
                    )
                }

                // Case B: Direct active ingredient match
                if (genericResults.isNotEmpty()) {
                    val strengths = fetchRxNormStrengths(cleanName)
                    val firstIng = genericResults.first().genericName.ifBlank { formatTitleCase(cleanName) }
                    return@coroutineScope DrugPrecheckResult.DirectResults(
                        queryDisplay = formatTitleCase(cleanName),
                        activeIngredientDisplay = firstIng,
                        scope = DrugSearchScope.ACTIVE_INGREDIENT,
                        entries = genericResults,
                        rxNormStrengths = strengths
                    )
                }

                // Case C: Fallback broad OpenFDA search (handles partial names / combinations)
                val broadResults = searchOpenFdaBroad(cleanName, limit = 8)
                if (broadResults.isNotEmpty()) {
                    val first = broadResults.first()
                    val brandLooksDistinct = first.brandName.isNotBlank() &&
                        first.brandName.contains(cleanName, ignoreCase = true) &&
                        !first.genericName.contains(cleanName, ignoreCase = true)

                    if (brandLooksDistinct && first.genericName.isNotBlank()) {
                        val ings = extractIngredientsFromEntries(broadResults)
                        val strengths = ings.firstOrNull()?.let { fetchRxNormStrengths(it) }.orEmpty()
                        return@coroutineScope DrugPrecheckResult.BrandDetected(
                            enteredBrand = formatTitleCase(cleanName),
                            activeIngredientDisplay = first.genericName,
                            activeIngredientQueries = ings.ifEmpty { listOf(first.genericName) },
                            previewBrandResults = broadResults,
                            rxNormStrengths = strengths
                        )
                    }

                    val strengths = fetchRxNormStrengths(cleanName)
                    return@coroutineScope DrugPrecheckResult.DirectResults(
                        queryDisplay = formatTitleCase(cleanName),
                        activeIngredientDisplay = first.genericName.ifBlank { formatTitleCase(cleanName) },
                        scope = DrugSearchScope.ACTIVE_INGREDIENT,
                        entries = broadResults,
                        rxNormStrengths = strengths
                    )
                }

                DrugPrecheckResult.NotFound(
                    query = trimmed,
                    reason = "Nessuna scheda trovata nei database internazionali OpenFDA / NIH RxNorm per \"$trimmed\". Prova con il principio attivo internazionale (es. Paracetamol, Ibuprofen, Amoxicillin) oppure consulta il portale ufficiale AIFA / EMA."
                )
            }
        } catch (e: Exception) {
            DrugPrecheckResult.Error(
                "Errore di connessione al database pubblico: ${e.localizedMessage ?: "verifica la rete internet"}."
            )
        }
    }

    /**
     * Fetches results specifically for either the commercial brand or the active ingredient,
     * after the user answers the disambiguation prompt.
     */
    suspend fun fetchAfterScopeChoice(
        brandName: String,
        activeIngredientDisplay: String,
        activeIngredientQueries: List<String>,
        existingBrandPreview: List<DrugLookupEntry>,
        scope: DrugSearchScope
    ): DrugPrecheckResult = withContext(Dispatchers.IO) {
        try {
            when (scope) {
                DrugSearchScope.BRAND_PRODUCT -> {
                    val entries = existingBrandPreview.ifEmpty {
                        searchOpenFdaByField("openfda.brand_name", brandName, limit = 8)
                    }
                    if (entries.isNotEmpty()) {
                        val strengths = activeIngredientQueries.firstOrNull()
                            ?.let { fetchRxNormStrengths(it) }
                            .orEmpty()
                        DrugPrecheckResult.DirectResults(
                            queryDisplay = brandName,
                            activeIngredientDisplay = activeIngredientDisplay,
                            scope = DrugSearchScope.BRAND_PRODUCT,
                            entries = entries,
                            rxNormStrengths = strengths
                        )
                    } else {
                        DrugPrecheckResult.NotFound(
                            query = brandName,
                            reason = "Il marchio commerciale \"$brandName\" non è presente negli archivi statunitensi OpenFDA (spesso i marchi locali europei hanno nomi diversi), ma il principio attivo \"$activeIngredientDisplay\" è disponibile."
                        )
                    }
                }

                DrugSearchScope.ACTIVE_INGREDIENT -> {
                    fetchIngredientResultsInternal(
                        displayTitle = activeIngredientDisplay,
                        ingredientQueries = activeIngredientQueries
                    )
                }
            }
        } catch (e: Exception) {
            DrugPrecheckResult.Error(
                "Errore durante il recupero dei dettagli: ${e.localizedMessage ?: "verifica la connessione"}."
            )
        }
    }

    private suspend fun fetchIngredientResultsInternal(
        displayTitle: String,
        ingredientQueries: List<String>
    ): DrugPrecheckResult = coroutineScope {
        val collected = mutableListOf<DrugLookupEntry>()
        val deferredBatches = ingredientQueries.take(2).map { term ->
            async {
                val byGeneric = searchOpenFdaByField("openfda.generic_name", term, limit = 6)
                if (byGeneric.isNotEmpty()) byGeneric
                else searchOpenFdaByField("openfda.substance_name", term, limit = 6)
            }
        }
        val strengthsDeferred = async {
            val primary = ingredientQueries.firstOrNull().orEmpty()
            if (primary.isNotBlank()) fetchRxNormStrengths(primary) else emptyList()
        }

        deferredBatches.forEach { collected.addAll(it.await()) }
        val uniqueEntries = collected.distinctBy { it.id }
        val strengths = strengthsDeferred.await()

        if (uniqueEntries.isEmpty()) {
            DrugPrecheckResult.NotFound(
                query = displayTitle,
                reason = "Nessuna monografia trovata su OpenFDA per il principio attivo \"$displayTitle\". Puoi comunque consultare i portali ufficiali AIFA o EMA."
            )
        } else {
            DrugPrecheckResult.DirectResults(
                queryDisplay = displayTitle,
                activeIngredientDisplay = displayTitle,
                scope = DrugSearchScope.ACTIVE_INGREDIENT,
                entries = uniqueEntries,
                rxNormStrengths = strengths
            )
        }
    }

    private fun searchOpenFdaByField(field: String, value: String, limit: Int): List<DrugLookupEntry> {
        val clean = value.trim()
        if (clean.isBlank()) return emptyList()
        val encodedQuery = URLEncoder.encode("$field:\"$clean\"", "UTF-8")
        val url = "$OPEN_FDA_BASE?search=$encodedQuery&limit=$limit"
        return executeOpenFdaRequest(url)
    }

    private fun searchOpenFdaBroad(value: String, limit: Int): List<DrugLookupEntry> {
        val clean = value.trim()
        if (clean.isBlank()) return emptyList()
        val encodedQuery = URLEncoder.encode("\"$clean\"", "UTF-8")
        val url = "$OPEN_FDA_BASE?search=$encodedQuery&limit=$limit"
        return executeOpenFdaRequest(url)
    }

    private fun executeOpenFdaRequest(url: String): List<DrugLookupEntry> {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Pillora-Android-App")
            .header("Accept", "application/json")
            .build()

        client.newCall(request).execute().use { response ->
            if (response.code == 404) return emptyList()
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code} da OpenFDA")
            }
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) return emptyList()
            return parseOpenFdaJson(body)
        }
    }

    internal fun parseOpenFdaJson(jsonText: String): List<DrugLookupEntry> {
        val root = JSONObject(jsonText)
        val results = root.optJSONArray("results") ?: return emptyList()
        val list = mutableListOf<DrugLookupEntry>()

        for (i in 0 until results.length()) {
            val item = results.optJSONObject(i) ?: continue
            val openfda = item.optJSONObject("openfda")

            val brand = openfda?.optJSONArray("brand_name")?.firstNonBlank().orEmpty()
            val generic = openfda?.optJSONArray("generic_name")?.firstNonBlank().orEmpty()
            val substance = openfda?.optJSONArray("substance_name")?.firstNonBlank().orEmpty()
            val manufacturer = openfda?.optJSONArray("manufacturer_name")?.firstNonBlank().orEmpty()
            val dosageFormRaw = openfda?.optJSONArray("dosage_form")?.firstNonBlank().orEmpty()
            val routeRaw = openfda?.optJSONArray("route")?.firstNonBlank().orEmpty()
            val rxCui = openfda?.optJSONArray("rxcui")?.firstNonBlank()

            val indications = cleanLabelText(
                item.optJSONArray("indications_and_usage")?.joinText()
                    ?: item.optJSONArray("purpose")?.joinText()
                    ?: ""
            )
            val dosage = cleanLabelText(
                item.optJSONArray("dosage_and_administration")?.joinText() ?: ""
            )
            val warnings = cleanLabelText(
                item.optJSONArray("warnings")?.joinText()
                    ?: item.optJSONArray("warnings_and_cautions")?.joinText()
                    ?: item.optJSONArray("boxed_warning")?.joinText()
                    ?: item.optJSONArray("do_not_use")?.joinText()
                    ?: ""
            )

            val activeIngredientSection = item.optJSONArray("active_ingredient")?.joinText().orEmpty()
            val extractedStrength = extractStrengthFromText(
                "$activeIngredientSection $dosage"
            )

            // Skip entries without any useful clinical text
            if (indications.isBlank() && dosage.isBlank() && generic.isBlank() && brand.isBlank()) {
                continue
            }

            val id = item.optString("id").ifBlank {
                openfda?.optJSONArray("spl_set_id")?.firstNonBlank()
                    ?: "${brand}_${generic}_$i"
            }

            list.add(
                DrugLookupEntry(
                    id = id,
                    brandName = formatTitleCase(brand),
                    genericName = formatTitleCase(generic.ifBlank { substance }),
                    substanceName = formatTitleCase(substance),
                    manufacturer = manufacturer,
                    dosageFormRaw = dosageFormRaw,
                    dosageFormLocalized = localizeDosageForm(dosageFormRaw),
                    routeRaw = routeRaw,
                    routeLocalized = localizeRoute(routeRaw),
                    mappedMedicationType = mapToMedicationType(dosageFormRaw, routeRaw),
                    extractedStrength = extractedStrength,
                    indicationsAndUsage = indications.ifBlank { "Indicazioni non riportate in questa scheda sintetica." },
                    dosageAndAdministration = dosage.ifBlank { "Posologia dettagliata non disponibile in questa scheda." },
                    warnings = warnings,
                    sourceDatabase = "OpenFDA / NIH RxNorm",
                    rxCui = rxCui
                )
            )
        }
        return list
    }

    private data class RxNormConceptInfo(
        val isBrand: Boolean,
        val ingredientNames: List<String>
    )

    private fun inspectRxNormConcept(name: String): RxNormConceptInfo? {
        return try {
            val encoded = URLEncoder.encode(name, "UTF-8")
            val rxcuiUrl = "$RX_NAV_BASE/rxcui.json?name=$encoded&search=2"
            val req = Request.Builder()
                .url(rxcuiUrl)
                .header("User-Agent", "Pillora-Android-App")
                .build()

            val rxcui: String = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val json = JSONObject(resp.body?.string().orEmpty())
                val ids = json.optJSONObject("idGroup")?.optJSONArray("rxnormId") ?: return null
                if (ids.length() == 0) return null
                ids.optString(0, "")
            }
            if (rxcui.isBlank()) return null

            // Check concept term type (BN = Brand Name, IN = Ingredient, SBD = Branded Drug, SCD = Clinical Drug)
            val propReq = Request.Builder()
                .url("$RX_NAV_BASE/rxcui/$rxcui/properties.json")
                .header("User-Agent", "Pillora-Android-App")
                .build()

            val tty = client.newCall(propReq).execute().use { resp ->
                if (!resp.isSuccessful) "" else {
                    JSONObject(resp.body?.string().orEmpty())
                        .optJSONObject("properties")
                        ?.optString("tty", "")
                        .orEmpty()
                }
            }

            val isBrand = tty.equals("BN", ignoreCase = true) || tty.equals("SBD", ignoreCase = true)
            if (!isBrand) {
                return RxNormConceptInfo(isBrand = false, ingredientNames = emptyList())
            }

            val relReq = Request.Builder()
                .url("$RX_NAV_BASE/rxcui/$rxcui/related.json?tty=IN")
                .header("User-Agent", "Pillora-Android-App")
                .build()

            val ingredients = client.newCall(relReq).execute().use { resp ->
                if (!resp.isSuccessful) emptyList() else {
                    val root = JSONObject(resp.body?.string().orEmpty())
                    val groups = root.optJSONObject("relatedGroup")?.optJSONArray("conceptGroup")
                    val names = mutableListOf<String>()
                    if (groups != null) {
                        for (g in 0 until groups.length()) {
                            val props = groups.optJSONObject(g)?.optJSONArray("conceptProperties") ?: continue
                            for (p in 0 until props.length()) {
                                val ingName = props.optJSONObject(p)?.optString("name", "").orEmpty()
                                if (ingName.isNotBlank()) names.add(ingName)
                            }
                        }
                    }
                    names.distinct()
                }
            }

            RxNormConceptInfo(isBrand = true, ingredientNames = ingredients)
        } catch (_: Exception) {
            null
        }
    }

    internal fun fetchRxNormStrengths(ingredientName: String): List<String> {
        return try {
            val encoded = URLEncoder.encode(ingredientName.trim(), "UTF-8")
            val req = Request.Builder()
                .url("$RX_NAV_BASE/drugs.json?name=$encoded")
                .header("User-Agent", "Pillora-Android-App")
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val body = resp.body?.string().orEmpty()
                parseRxNormStrengths(body)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    internal fun parseRxNormStrengths(jsonText: String): List<String> {
        val root = JSONObject(jsonText)
        val conceptGroups = root.optJSONObject("drugGroup")?.optJSONArray("conceptGroup") ?: return emptyList()
        val strengthRegex = Regex("""\b\d+(?:[.,]\d+)?\s*(?:MG|MCG|G|ML|IU|UI|%)(?:/\d*(?:[.,]\d+)?\s*(?:ML|MG|HR|ACTUAT))?\b""", RegexOption.IGNORE_CASE)
        val strengths = linkedSetOf<String>()

        for (i in 0 until conceptGroups.length()) {
            val group = conceptGroups.optJSONObject(i) ?: continue
            val tty = group.optString("tty")
            if (tty != "SCD" && tty != "SBD") continue
            val props = group.optJSONArray("conceptProperties") ?: continue
            for (j in 0 until props.length()) {
                val name = props.optJSONObject(j)?.optString("name", "").orEmpty()
                val match = strengthRegex.find(name)
                if (match != null) {
                    val formatted = match.value.lowercase(Locale.ROOT)
                        .replace("mg", "mg")
                        .replace("mcg", "mcg")
                    strengths.add(formatted)
                    if (strengths.size >= 8) break
                }
            }
            if (strengths.size >= 8) break
        }
        return strengths.toList()
    }

    private fun extractIngredientsFromEntries(entries: List<DrugLookupEntry>): List<String> {
        val set = linkedSetOf<String>()
        entries.forEach { entry ->
            val raw = entry.substanceName.ifBlank { entry.genericName }
            raw.split(",", ";", " and ", " / ")
                .map { it.trim() }
                .filter { it.length >= 3 }
                .forEach { set.add(it) }
        }
        return set.take(3).toList()
    }

    private fun extractStrengthFromText(text: String): String {
        val regex = Regex("""\b\d+(?:[.,]\d+)?\s*(?:mg|mcg|g|ml|UI|IU)\b""", RegexOption.IGNORE_CASE)
        return regex.find(text)?.value?.trim().orEmpty()
    }

    internal fun mapToMedicationType(dosageForm: String, route: String): MedicationType? {
        val df = dosageForm.uppercase(Locale.ROOT)
        val rt = route.uppercase(Locale.ROOT)
        return when {
            df.contains("TABLET") || df.contains("CAPLET") || df.contains("LOZENGE") -> MedicationType.COMPRESSA
            df.contains("CAPSULE") -> MedicationType.CAPSULA
            df.contains("INJECT") || rt.contains("SUBCUTANEOUS") || rt.contains("INTRAMUSCULAR") || rt.contains("INTRAVENOUS") -> MedicationType.INIEZIONE
            df.contains("SYRUP") || df.contains("SUSPENSION") || df.contains("ELIXIR") -> MedicationType.SCIROPPO
            df.contains("DROP") || rt.contains("OPHTHALMIC") || rt.contains("OTIC") -> MedicationType.GOCCE
            df.contains("SPRAY") || df.contains("INHAL") || df.contains("AEROSOL") || rt.contains("RESPIRATORY") || rt.contains("NASAL") -> MedicationType.INALATORE
            df.contains("POWDER") || df.contains("GRANULE") || df.contains("PACKET") -> MedicationType.BUSTINA
            df.contains("CREAM") || df.contains("OINTMENT") || df.contains("GEL") || df.contains("LOTION") || rt.contains("TOPICAL") -> MedicationType.POMATA
            df.contains("SOLUTION") -> MedicationType.GOCCE
            else -> null
        }
    }

    private fun localizeDosageForm(raw: String): String {
        if (raw.isBlank()) return ""
        val up = raw.uppercase(Locale.ROOT)
        return when {
            up.contains("TABLET") -> "Compressa ($raw)"
            up.contains("CAPSULE") -> "Capsula ($raw)"
            up.contains("INJECT") -> "Soluzione iniettabile ($raw)"
            up.contains("SYRUP") -> "Sciroppo ($raw)"
            up.contains("SOLUTION") -> "Soluzione ($raw)"
            up.contains("SUSPENSION") -> "Sospensione ($raw)"
            up.contains("CREAM") -> "Crema ($raw)"
            up.contains("OINTMENT") -> "Pomata / Unguento ($raw)"
            up.contains("GEL") -> "Gel ($raw)"
            up.contains("SPRAY") || up.contains("AEROSOL") -> "Spray / Inalatore ($raw)"
            up.contains("POWDER") || up.contains("GRANULE") -> "Polvere / Bustina ($raw)"
            else -> formatTitleCase(raw)
        }
    }

    private fun localizeRoute(raw: String): String {
        if (raw.isBlank()) return ""
        return when (raw.uppercase(Locale.ROOT)) {
            "ORAL" -> "Orale"
            "TOPICAL" -> "Topica (cutanea)"
            "INTRAVENOUS" -> "Endovenosa"
            "INTRAMUSCULAR" -> "Intramuscolare"
            "SUBCUTANEOUS" -> "Sottocutanea"
            "OPHTHALMIC" -> "Oftalmica (occhi)"
            "NASAL" -> "Nasale"
            "RESPIRATORY (INHALATION)" -> "Inalatoria"
            "RECTAL" -> "Rettale"
            else -> formatTitleCase(raw)
        }
    }

    private fun cleanLabelText(raw: String): String {
        return raw
            .replace(Regex("""^(INDICATIONS AND USAGE|DOSAGE AND ADMINISTRATION|PURPOSE|WARNINGS AND CAUTIONS|WARNINGS|BOXED WARNING)\s*:?\s*""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s{2,}"""), " ")
            .trim()
    }

    private fun formatTitleCase(input: String): String {
        if (input.isBlank()) return ""
        return input.lowercase(Locale.ROOT)
            .split(" ")
            .joinToString(" ") { word ->
                word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
            }
    }

    private fun JSONArray.firstNonBlank(): String {
        for (i in 0 until length()) {
            val v = optString(i, "").trim()
            if (v.isNotBlank()) return v
        }
        return ""
    }

    private fun JSONArray.joinText(): String {
        val sb = StringBuilder()
        for (i in 0 until length()) {
            val v = optString(i, "").trim()
            if (v.isNotBlank()) {
                if (sb.isNotEmpty()) sb.append("\n\n")
                sb.append(v)
            }
        }
        return sb.toString()
    }
}
