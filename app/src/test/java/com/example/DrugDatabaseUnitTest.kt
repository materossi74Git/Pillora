package com.example

import com.example.data.model.MedicationType
import com.example.data.network.DrugDatabaseClient
import com.example.data.network.InternationalDrugCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DrugDatabaseUnitTest {

    @Test
    fun `brand name with strength resolves to brand and active ingredient`() {
        val brand = InternationalDrugCatalog.resolveBrand("Tachipirina 1000 mg")
        assertNotNull(brand)
        assertEquals("Tachipirina", brand?.brandDisplay)
        assertTrue(brand?.apiIngredientTerms?.contains("acetaminophen") == true)
    }

    @Test
    fun `active ingredient resolves directly without brand prompt`() {
        val asBrand = InternationalDrugCatalog.resolveBrand("Paracetamolo")
        assertNull(asBrand)

        val asIng = InternationalDrugCatalog.resolveActiveIngredient("Paracetamolo 500 mg")
        assertNotNull(asIng)
        assertEquals(listOf("acetaminophen"), asIng?.apiIngredientTerms)
    }

    @Test
    fun `openfda label json parses dosage indications and type`() {
        val sampleJson = """
            {
              "results": [
                {
                  "id": "label-1",
                  "indications_and_usage": ["INDICATIONS AND USAGE Temporarily relieves minor aches and pains."],
                  "dosage_and_administration": ["DOSAGE AND ADMINISTRATION Adults: take 1 tablet (400 mg) every 6 hours."],
                  "warnings": ["Stomach bleeding warning."],
                  "active_ingredient": ["Ibuprofen 400 mg"],
                  "openfda": {
                    "brand_name": ["ADVIL"],
                    "generic_name": ["IBUPROFEN"],
                    "substance_name": ["IBUPROFEN"],
                    "manufacturer_name": ["Haleon"],
                    "dosage_form": ["TABLET, FILM COATED"],
                    "route": ["ORAL"]
                  }
                }
              ]
            }
        """.trimIndent()

        val entries = DrugDatabaseClient.parseOpenFdaJson(sampleJson)
        assertEquals(1, entries.size)
        val entry = entries.first()
        assertEquals("Advil", entry.brandName)
        assertEquals("Ibuprofen", entry.genericName)
        assertEquals(MedicationType.COMPRESSA, entry.mappedMedicationType)
        assertEquals("400 mg", entry.extractedStrength)
        assertTrue(entry.dosageAndAdministration.startsWith("Adults: take 1 tablet"))
        assertTrue(entry.indicationsAndUsage.startsWith("Temporarily relieves"))
    }

    @Test
    fun `rxnorm drugs json parses unique strengths`() {
        val rxJson = """
            {
              "drugGroup": {
                "conceptGroup": [
                  {
                    "tty": "SCD",
                    "conceptProperties": [
                      { "name": "ibuprofen 200 MG Oral Tablet" },
                      { "name": "ibuprofen 400 MG Oral Tablet" },
                      { "name": "ibuprofen 600 MG Oral Tablet" }
                    ]
                  }
                ]
              }
            }
        """.trimIndent()

        val strengths = DrugDatabaseClient.parseRxNormStrengths(rxJson)
        assertEquals(listOf("200 mg", "400 mg", "600 mg"), strengths)
    }
}
