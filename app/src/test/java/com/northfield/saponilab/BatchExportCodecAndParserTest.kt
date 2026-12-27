package com.northfield.saponilab

import androidx.test.core.app.ApplicationProvider
import com.northfield.saponilab.cloud.IfraSdsParserService
import com.northfield.saponilab.data.local.AtelierPreferencesStore
import com.northfield.saponilab.domain.codec.BatchExportCodec
import com.northfield.saponilab.domain.codec.ExportedBatchRecord
import com.northfield.saponilab.domain.codec.ImportResult
import com.northfield.saponilab.domain.model.BatchMode
import com.northfield.saponilab.domain.model.MassUnit
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BatchExportCodecAndParserTest {
    @Test
    fun csvSanitizerNeutralizesSpreadsheetFormulaPrefixes() {
        assertEquals("\"'=CMD('calc')\"", BatchExportCodec.sanitizeCsvCell("=CMD('calc')"))
        assertEquals("\"'+1+1\"", BatchExportCodec.sanitizeCsvCell("+1+1"))
        assertEquals("\"'-2*3\"", BatchExportCodec.sanitizeCsvCell("-2*3"))
        assertEquals("\"'@SUM(A1:A2)\"", BatchExportCodec.sanitizeCsvCell("@SUM(A1:A2)"))
        assertEquals("\"'\tattack\"", BatchExportCodec.sanitizeCsvCell("\tattack"))
        assertEquals("\"'\rattack\"", BatchExportCodec.sanitizeCsvCell("\rattack"))
        assertEquals("\"' =leadingSpace\"", BatchExportCodec.sanitizeCsvCell(" =leadingSpace"))
    }

    @Test
    fun jsonRoundTripAndOversizeImportGuardsWork() {
        val sample = ExportedBatchRecord(
            id = "b-1",
            title = "Lavandin Castile",
            mode = BatchMode.SOAP,
            primarySummary = "Olive 100%",
            totalBatchGrams = 1350.0,
            lyeOrWaxGrams = 128.2,
            waterOrFragranceGrams = 260.0,
            superfatOrLoadPct = 5.0,
            unitCount = 10,
            unitCogs = 2.45,
            cureDays = 28,
            notes = "Keep cool",
            inciIngredients = listOf("Olea Europaea Fruit Oil", "Aqua"),
        )
        val encoded = BatchExportCodec.exportToJson(listOf(sample))
        val decoded = BatchExportCodec.importFromJson(encoded)
        assertTrue(decoded is ImportResult.Success)
        assertEquals("Lavandin Castile", (decoded as ImportResult.Success).batches.first().title)

        val badIdJson = encoded.replace("\"b-1\"", "\"../../users/evil/doc\"")
        val badIdDecoded = BatchExportCodec.importFromJson(badIdJson) as ImportResult.Success
        assertFalse(badIdDecoded.batches.first().id.contains("/"))

        val oversized = "a".repeat(BatchExportCodec.MAX_IMPORT_BYTES + 128)
        val rejected = BatchExportCodec.importFromJson(oversized)
        assertTrue(rejected is ImportResult.Failure)
    }

    @Test
    fun offlineIfraSdsParserExtractsSoapCandleFlashpointAndCost() {
        val parser = IfraSdsParserService(ApplicationProvider.getApplicationContext())
        val parsed = parser.parseDeterministicallyOffline(
            "Vetiver & Fig Leaf\nIFRA Category 9 Soap: 3.4%\nCategory 12 Candle: 9.5%\nFlash Point: 200°F\nPrice: $120/kg",
        )
        assertEquals("Vetiver & Fig Leaf", parsed.supplierOrFragranceName)
        assertEquals(3.4, parsed.ifraCategory5aMaxPct, 0.01)
        assertEquals(9.5, parsed.candleMaxPct, 0.01)
        assertEquals(93, parsed.flashPointC)
        assertEquals(0.12, parsed.costPerGram, 0.005)
    }

    @Test
    fun dataStorePreferencesReadAndWriteWithoutMainThreadDeadlock() = runTest {
        val store = AtelierPreferencesStore(ApplicationProvider.getApplicationContext())
        store.setMassUnit(MassUnit.OUNCES)
        store.setStudioName("Meadow & Ash Soapworks")
        val snap = store.getSnapshot()
        assertEquals(MassUnit.OUNCES, snap.massUnit)
        assertEquals("Meadow & Ash Soapworks", snap.studioName)
        assertFalse(snap.dynamicColorEnabled)
    }
}
