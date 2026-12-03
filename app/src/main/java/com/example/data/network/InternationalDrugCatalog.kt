package com.example.data.network

import java.util.Locale

data class LocalBrandMapping(
    val brandDisplay: String,
    val activeIngredientDisplay: String,
    val apiIngredientTerms: List<String>
)

data class LocalIngredientMapping(
    val italianOrInputName: String,
    val displayTitle: String,
    val apiIngredientTerms: List<String>
)

/**
 * Bilingual (Italian <-> International INN/USAN) drug name resolver.
 * Bridges regional/Italian brand names and Italian generic names to standard
 * international nomenclature (INN/USAN) used by OpenFDA & NIH RxNorm.
 */
object InternationalDrugCatalog {

    private val brandToIngredient: Map<String, LocalBrandMapping> = mapOf(
        "tachipirina" to LocalBrandMapping("Tachipirina", "Paracetamolo (Acetaminophen)", listOf("acetaminophen", "paracetamol")),
        "efferalgan" to LocalBrandMapping("Efferalgan", "Paracetamolo (Acetaminophen)", listOf("acetaminophen", "paracetamol")),
        "tylenol" to LocalBrandMapping("Tylenol", "Paracetamolo (Acetaminophen)", listOf("acetaminophen")),
        "oki" to LocalBrandMapping("Oki", "Ketoprofene (Ketoprofen)", listOf("ketoprofen")),
        "okiset" to LocalBrandMapping("Okiset", "Ketoprofene (Ketoprofen)", listOf("ketoprofen")),
        "ketodol" to LocalBrandMapping("Ketodol", "Ketoprofene + Sucralfato", listOf("ketoprofen")),
        "brufen" to LocalBrandMapping("Brufen", "Ibuprofene (Ibuprofen)", listOf("ibuprofen")),
        "moment" to LocalBrandMapping("Moment", "Ibuprofene (Ibuprofen)", listOf("ibuprofen")),
        "nurofen" to LocalBrandMapping("Nurofen", "Ibuprofene (Ibuprofen)", listOf("ibuprofen")),
        "advil" to LocalBrandMapping("Advil", "Ibuprofene (Ibuprofen)", listOf("ibuprofen")),
        "motrin" to LocalBrandMapping("Motrin", "Ibuprofene (Ibuprofen)", listOf("ibuprofen")),
        "spidifen" to LocalBrandMapping("Spidifen", "Ibuprofene (Ibuprofen)", listOf("ibuprofen")),
        "aspirina" to LocalBrandMapping("Aspirina", "Acido Acetilsalicilico (Aspirin)", listOf("aspirin")),
        "cardioaspirin" to LocalBrandMapping("Cardioaspirin", "Acido Acetilsalicilico (Aspirin)", listOf("aspirin")),
        "augmentin" to LocalBrandMapping("Augmentin", "Amoxicillina + Acido Clavulanico", listOf("amoxicillin", "clavulanate")),
        "clavulin" to LocalBrandMapping("Clavulin", "Amoxicillina + Acido Clavulanico", listOf("amoxicillin", "clavulanate")),
        "zimox" to LocalBrandMapping("Zimox", "Amoxicillina (Amoxicillin)", listOf("amoxicillin")),
        "velamox" to LocalBrandMapping("Velamox", "Amoxicillina (Amoxicillin)", listOf("amoxicillin")),
        "zitromax" to LocalBrandMapping("Zitromax", "Azitromicina (Azithromycin)", listOf("azithromycin")),
        "ciproxin" to LocalBrandMapping("Ciproxin", "Ciprofloxacina (Ciprofloxacin)", listOf("ciprofloxacin")),
        "rocefin" to LocalBrandMapping("Rocefin", "Ceftriaxone", listOf("ceftriaxone")),
        "eutirox" to LocalBrandMapping("Eutirox", "Levotiroxina Sodica (Levothyroxine)", listOf("levothyroxine")),
        "tirosint" to LocalBrandMapping("Tirosint", "Levotiroxina Sodica (Levothyroxine)", listOf("levothyroxine")),
        "synthroid" to LocalBrandMapping("Synthroid", "Levotiroxina Sodica (Levothyroxine)", listOf("levothyroxine")),
        "lasix" to LocalBrandMapping("Lasix", "Furosemide", listOf("furosemide")),
        "voltaren" to LocalBrandMapping("Voltaren", "Diclofenac", listOf("diclofenac")),
        "toradol" to LocalBrandMapping("Toradol", "Ketorolac", listOf("ketorolac")),
        "zirtec" to LocalBrandMapping("Zirtec", "Cetirizina (Cetirizine)", listOf("cetirizine")),
        "zyrtec" to LocalBrandMapping("Zyrtec", "Cetirizina (Cetirizine)", listOf("cetirizine")),
        "claritin" to LocalBrandMapping("Claritin", "Loratadina (Loratadine)", listOf("loratadine")),
        "aerius" to LocalBrandMapping("Aerius", "Desloratadina (Desloratadine)", listOf("desloratadine")),
        "tavor" to LocalBrandMapping("Tavor", "Lorazepam", listOf("lorazepam")),
        "xanax" to LocalBrandMapping("Xanax", "Alprazolam", listOf("alprazolam")),
        "valium" to LocalBrandMapping("Valium", "Diazepam", listOf("diazepam")),
        "lexotan" to LocalBrandMapping("Lexotan", "Bromazepam", listOf("bromazepam")),
        "coumadin" to LocalBrandMapping("Coumadin", "Warfarin", listOf("warfarin")),
        "eliquis" to LocalBrandMapping("Eliquis", "Apixaban", listOf("apixaban")),
        "xarelto" to LocalBrandMapping("Xarelto", "Rivaroxaban", listOf("rivaroxaban")),
        "pradaxa" to LocalBrandMapping("Pradaxa", "Dabigatran", listOf("dabigatran")),
        "plavix" to LocalBrandMapping("Plavix", "Clopidogrel", listOf("clopidogrel")),
        "brilique" to LocalBrandMapping("Brilique", "Ticagrelor", listOf("ticagrelor")),
        "clexane" to LocalBrandMapping("Clexane", "Enoxaparina Sodica (Enoxaparin)", listOf("enoxaparin")),
        "glucophage" to LocalBrandMapping("Glucophage", "Metformina (Metformin)", listOf("metformin")),
        "metforal" to LocalBrandMapping("Metforal", "Metformina (Metformin)", listOf("metformin")),
        "ozempic" to LocalBrandMapping("Ozempic", "Semaglutide", listOf("semaglutide")),
        "rybelsus" to LocalBrandMapping("Rybelsus", "Semaglutide", listOf("semaglutide")),
        "lantus" to LocalBrandMapping("Lantus", "Insulina Glargine (Insulin Glargine)", listOf("insulin glargine")),
        "humalog" to LocalBrandMapping("Humalog", "Insulina Lispro (Insulin Lispro)", listOf("insulin lispro")),
        "novorapid" to LocalBrandMapping("NovoRapid", "Insulina Aspart (Insulin Aspart)", listOf("insulin aspart")),
        "pantorc" to LocalBrandMapping("Pantorc", "Pantoprazolo (Pantoprazole)", listOf("pantoprazole")),
        "peptazol" to LocalBrandMapping("Peptazol", "Pantoprazolo (Pantoprazole)", listOf("pantoprazole")),
        "pantecta" to LocalBrandMapping("Pantecta", "Pantoprazolo (Pantoprazole)", listOf("pantoprazole")),
        "omeprazen" to LocalBrandMapping("Omeprazen", "Omeprazolo (Omeprazole)", listOf("omeprazole")),
        "antra" to LocalBrandMapping("Antra", "Omeprazolo (Omeprazole)", listOf("omeprazole")),
        "prilosec" to LocalBrandMapping("Prilosec", "Omeprazolo (Omeprazole)", listOf("omeprazole")),
        "nexium" to LocalBrandMapping("Nexium", "Esomeprazolo (Esomeprazole)", listOf("esomeprazole")),
        "lucen" to LocalBrandMapping("Lucen", "Esomeprazolo (Esomeprazole)", listOf("esomeprazole")),
        "lansox" to LocalBrandMapping("Lansox", "Lansoprazolo (Lansoprazole)", listOf("lansoprazole")),
        "pariet" to LocalBrandMapping("Pariet", "Rabeprazolo (Rabeprazole)", listOf("rabeprazole")),
        "gaviscon" to LocalBrandMapping("Gaviscon", "Sodio Alginato / Bicarbonato / Calcio Carbonato", listOf("calcium carbonate", "alginic acid")),
        "maalox" to LocalBrandMapping("Maalox", "Magnesio Idrossido + Alluminio Idrossido", listOf("aluminum hydroxide", "magnesium hydroxide")),
        "bentelan" to LocalBrandMapping("Bentelan", "Betametasone (Betamethasone)", listOf("betamethasone")),
        "deltacortene" to LocalBrandMapping("Deltacortene", "Prednisone", listOf("prednisone")),
        "medrol" to LocalBrandMapping("Medrol", "Metilprednisolone (Methylprednisolone)", listOf("methylprednisolone")),
        "plaquenil" to LocalBrandMapping("Plaquenil", "Idrossiclorochina (Hydroxychloroquine)", listOf("hydroxychloroquine")),
        "lyrica" to LocalBrandMapping("Lyrica", "Pregabalin", listOf("pregabalin")),
        "keppra" to LocalBrandMapping("Keppra", "Levetiracetam", listOf("levetiracetam")),
        "depakin" to LocalBrandMapping("Depakin", "Acido Valproico (Valproic Acid)", listOf("valproate", "valproic acid")),
        "triatec" to LocalBrandMapping("Triatec", "Ramipril", listOf("ramipril")),
        "norvasc" to LocalBrandMapping("Norvasc", "Amlodipina (Amlodipine)", listOf("amlodipine")),
        "congescor" to LocalBrandMapping("Congescor", "Bisoprololo (Bisoprolol)", listOf("bisoprolol")),
        "cardicor" to LocalBrandMapping("Cardicor", "Bisoprololo (Bisoprolol)", listOf("bisoprolol")),
        "lobivon" to LocalBrandMapping("Lobivon", "Nebivololo (Nebivolol)", listOf("nebivolol")),
        "crestor" to LocalBrandMapping("Crestor", "Rosuvastatina (Rosuvastatin)", listOf("rosuvastatin")),
        "torvast" to LocalBrandMapping("Torvast", "Atorvastatina (Atorvastatin)", listOf("atorvastatin")),
        "totalip" to LocalBrandMapping("Totalip", "Atorvastatina (Atorvastatin)", listOf("atorvastatin")),
        "lipitor" to LocalBrandMapping("Lipitor", "Atorvastatina (Atorvastatin)", listOf("atorvastatin")),
        "sivastin" to LocalBrandMapping("Sivastin", "Simvastatina (Simvastatin)", listOf("simvastatin")),
        "aromasin" to LocalBrandMapping("Aromasin", "Exemestane", listOf("exemestane")),
        "nolvadex" to LocalBrandMapping("Nolvadex", "Tamoxifene (Tamoxifen)", listOf("tamoxifen")),
        "femara" to LocalBrandMapping("Femara", "Letrozolo (Letrozole)", listOf("letrozole")),
        "arimidex" to LocalBrandMapping("Arimidex", "Anastrozolo (Anastrozole)", listOf("anastrozole")),
        "dibase" to LocalBrandMapping("Dibase", "Colecalciferolo / Vitamina D3 (Cholecalciferol)", listOf("cholecalciferol", "vitamin d")),
        "enterogermina" to LocalBrandMapping("Enterogermina", "Bacillus clausii", listOf("bacillus clausii")),
        "buscopan" to LocalBrandMapping("Buscopan", "Scopolamina Butilbromuro (Hyoscine)", listOf("hyoscine")),
        "imodium" to LocalBrandMapping("Imodium", "Loperamide", listOf("loperamide")),
        "plasil" to LocalBrandMapping("Plasil", "Metoclopramide", listOf("metoclopramide")),
        "fluimucil" to LocalBrandMapping("Fluimucil", "Acetilcisteina (Acetylcysteine)", listOf("acetylcysteine")),
        "bisolvon" to LocalBrandMapping("Bisolvon", "Bromexina (Bromhexine)", listOf("bromhexine")),
        "ventolin" to LocalBrandMapping("Ventolin", "Salbutamolo (Albuterol / Salbutamol)", listOf("albuterol", "salbutamol")),
        "foster" to LocalBrandMapping("Foster", "Beclometasone + Formoterolo", listOf("beclomethasone", "formoterol")),
        "symbicort" to LocalBrandMapping("Symbicort", "Budesonide + Formoterolo", listOf("budesonide", "formoterol")),
        "sinemet" to LocalBrandMapping("Sinemet", "Carbidopa + Levodopa", listOf("carbidopa", "levodopa")),
        "madopar" to LocalBrandMapping("Madopar", "Levodopa + Benserazide", listOf("levodopa"))
    )

    private val italianIngredientToInternational: Map<String, LocalIngredientMapping> = mapOf(
        "paracetamolo" to LocalIngredientMapping("Paracetamolo", "Paracetamolo (Acetaminophen)", listOf("acetaminophen")),
        "acetaminofene" to LocalIngredientMapping("Acetaminofene", "Paracetamolo (Acetaminophen)", listOf("acetaminophen")),
        "ibuprofene" to LocalIngredientMapping("Ibuprofene", "Ibuprofene (Ibuprofen)", listOf("ibuprofen")),
        "ketoprofene" to LocalIngredientMapping("Ketoprofene", "Ketoprofene (Ketoprofen)", listOf("ketoprofen")),
        "acido acetilsalicilico" to LocalIngredientMapping("Acido Acetilsalicilico", "Acido Acetilsalicilico (Aspirin)", listOf("aspirin")),
        "amoxicillina" to LocalIngredientMapping("Amoxicillina", "Amoxicillina (Amoxicillin)", listOf("amoxicillin")),
        "azitromicina" to LocalIngredientMapping("Azitromicina", "Azitromicina (Azithromycin)", listOf("azithromycin")),
        "ciprofloxacina" to LocalIngredientMapping("Ciprofloxacina", "Ciprofloxacina (Ciprofloxacin)", listOf("ciprofloxacin")),
        "levotiroxina" to LocalIngredientMapping("Levotiroxina", "Levotiroxina (Levothyroxine)", listOf("levothyroxine")),
        "metformina" to LocalIngredientMapping("Metformina", "Metformina (Metformin)", listOf("metformin")),
        "atorvastatina" to LocalIngredientMapping("Atorvastatina", "Atorvastatina (Atorvastatin)", listOf("atorvastatin")),
        "rosuvastatina" to LocalIngredientMapping("Rosuvastatina", "Rosuvastatina (Rosuvastatin)", listOf("rosuvastatin")),
        "simvastatina" to LocalIngredientMapping("Simvastatina", "Simvastatina (Simvastatin)", listOf("simvastatin")),
        "omeprazolo" to LocalIngredientMapping("Omeprazolo", "Omeprazolo (Omeprazole)", listOf("omeprazole")),
        "pantoprazolo" to LocalIngredientMapping("Pantoprazolo", "Pantoprazolo (Pantoprazole)", listOf("pantoprazole")),
        "esomeprazolo" to LocalIngredientMapping("Esomeprazolo", "Esomeprazolo (Esomeprazole)", listOf("esomeprazole")),
        "lansoprazolo" to LocalIngredientMapping("Lansoprazolo", "Lansoprazolo (Lansoprazole)", listOf("lansoprazole")),
        "rabeprazolo" to LocalIngredientMapping("Rabeprazolo", "Rabeprazolo (Rabeprazole)", listOf("rabeprazole")),
        "amlodipina" to LocalIngredientMapping("Amlodipina", "Amlodipina (Amlodipine)", listOf("amlodipine")),
        "bisoprololo" to LocalIngredientMapping("Bisoprololo", "Bisoprololo (Bisoprolol)", listOf("bisoprolol")),
        "nebivololo" to LocalIngredientMapping("Nebivololo", "Nebivololo (Nebivolol)", listOf("nebivolol")),
        "carvedilolo" to LocalIngredientMapping("Carvedilolo", "Carvedilolo (Carvedilol)", listOf("carvedilol")),
        "cetirizina" to LocalIngredientMapping("Cetirizina", "Cetirizina (Cetirizine)", listOf("cetirizine")),
        "loratadina" to LocalIngredientMapping("Loratadina", "Loratadina (Loratadine)", listOf("loratadine")),
        "desloratadina" to LocalIngredientMapping("Desloratadina", "Desloratadina (Desloratadine)", listOf("desloratadine")),
        "naprossene" to LocalIngredientMapping("Naprossene", "Naprossene (Naproxen)", listOf("naproxen")),
        "betametasone" to LocalIngredientMapping("Betametasone", "Betametasone (Betamethasone)", listOf("betamethasone")),
        "metilprednisolone" to LocalIngredientMapping("Metilprednisolone", "Metilprednisolone (Methylprednisolone)", listOf("methylprednisolone")),
        "idrossiclorochina" to LocalIngredientMapping("Idrossiclorochina", "Idrossiclorochina (Hydroxychloroquine)", listOf("hydroxychloroquine")),
        "enoxaparina" to LocalIngredientMapping("Enoxaparina", "Enoxaparina (Enoxaparin)", listOf("enoxaparin")),
        "colecalciferolo" to LocalIngredientMapping("Colecalciferolo", "Colecalciferolo (Cholecalciferol)", listOf("cholecalciferol")),
        "vitamina d" to LocalIngredientMapping("Vitamina D", "Colecalciferolo / Vitamina D", listOf("cholecalciferol", "ergocalciferol")),
        "acido folico" to LocalIngredientMapping("Acido Folico", "Acido Folico (Folic Acid)", listOf("folic acid")),
        "acetilcisteina" to LocalIngredientMapping("Acetilcisteina", "Acetilcisteina (Acetylcysteine)", listOf("acetylcysteine")),
        "salbutamolo" to LocalIngredientMapping("Salbutamolo", "Salbutamolo (Albuterol)", listOf("albuterol")),
        "letrozolo" to LocalIngredientMapping("Letrozolo", "Letrozolo (Letrozole)", listOf("letrozole")),
        "anastrozolo" to LocalIngredientMapping("Anastrozolo", "Anastrozolo (Anastrozole)", listOf("anastrozole")),
        "tamoxifene" to LocalIngredientMapping("Tamoxifene", "Tamoxifene (Tamoxifen)", listOf("tamoxifen")),
        "exemestane" to LocalIngredientMapping("Exemestane", "Exemestane", listOf("exemestane")),
        "acido valproico" to LocalIngredientMapping("Acido Valproico", "Acido Valproico (Valproic Acid)", listOf("valproic acid")),
        "insulina" to LocalIngredientMapping("Insulina", "Insulina (Insulin)", listOf("insulin")),
        "sertralina" to LocalIngredientMapping("Sertralina", "Sertralina (Sertraline)", listOf("sertraline")),
        "fluoxetina" to LocalIngredientMapping("Fluoxetina", "Fluoxetina (Fluoxetine)", listOf("fluoxetine")),
        "citalopram" to LocalIngredientMapping("Citalopram", "Citalopram", listOf("citalopram")),
        "escitalopram" to LocalIngredientMapping("Escitalopram", "Escitalopram", listOf("escitalopram")),
        "tadalafil" to LocalIngredientMapping("Tadalafil", "Tadalafil", listOf("tadalafil")),
        "sildenafil" to LocalIngredientMapping("Sildenafil", "Sildenafil", listOf("sildenafil"))
    )

    /**
     * Strips trailing dosage info (e.g. "Tachipirina 1000 mg" -> "tachipirina", "Oki 80mg" -> "oki")
     * so lookup succeeds even if the user enters the strength alongside the name.
     */
    fun normalizeDrugNameQuery(rawQuery: String): String {
        val cleaned = rawQuery.trim()
            .replace(Regex("""\b\d+([.,]\d+)?\s*(mg|mcg|ug|g|ml|ui|iu|%)\b""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
        return cleaned.ifBlank { rawQuery.trim() }
    }

    fun resolveBrand(rawQuery: String): LocalBrandMapping? {
        val normalized = normalizeDrugNameQuery(rawQuery).lowercase(Locale.ROOT)
        brandToIngredient[normalized]?.let { return it }

        // Also match first token if user typed e.g. "Augmentin 875/125" or "Tachipirina Orosolubile"
        val firstWord = normalized.split(" ").firstOrNull().orEmpty()
        if (firstWord.length >= 3) {
            brandToIngredient[firstWord]?.let { return it }
        }
        return null
    }

    fun resolveActiveIngredient(rawQuery: String): LocalIngredientMapping? {
        val normalized = normalizeDrugNameQuery(rawQuery).lowercase(Locale.ROOT)
        italianIngredientToInternational[normalized]?.let { return it }

        val firstWord = normalized.split(" ").firstOrNull().orEmpty()
        if (firstWord.length >= 4) {
            italianIngredientToInternational[firstWord]?.let { return it }
        }
        return null
    }
}
