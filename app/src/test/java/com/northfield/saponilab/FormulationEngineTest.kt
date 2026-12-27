package com.northfield.saponilab

import com.northfield.saponilab.domain.catalog.OilCatalog
import com.northfield.saponilab.domain.catalog.WaxCatalog
import com.northfield.saponilab.domain.engine.FormulationEngine
import com.northfield.saponilab.domain.model.BatchCostInput
import com.northfield.saponilab.domain.model.CandleCalculationInput
import com.northfield.saponilab.domain.model.LyeType
import com.northfield.saponilab.domain.model.SafetySeverity
import com.northfield.saponilab.domain.model.SoapCalculationInput
import com.northfield.saponilab.domain.model.WaterCalcMode
import com.northfield.saponilab.ui.state.toLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class FormulationEngineTest {
    @Test
    fun catalogsContainRequiredMinimumEntries() {
        assertTrue("Expected >= 80 oils, found ${OilCatalog.allOils.size}", OilCatalog.allOils.size >= 80)
        assertTrue("Expected >= 14 waxes, found ${WaxCatalog.allWaxes.size}", WaxCatalog.allWaxes.size >= 14)
        assertTrue(OilCatalog.allOils.all { it.naohSap > 0.0 && it.kohSap > it.naohSap })
    }

    @Test
    fun soapNaohCalculationWithSuperfatAndLyeConcentrationIsExact() {
        val olive = OilCatalog.findById("olive")!!.toLine(500.0)
        val input = SoapCalculationInput(
            oils = listOf(olive),
            lyeType = LyeType.NAOH,
            superfatPct = 5.0,
            waterMode = WaterCalcMode.LYE_CONCENTRATION,
            lyeConcentrationPct = 33.0,
            fragrancePctOfOils = 3.0,
            barCount = 5,
        )
        val result = FormulationEngine.calculateSoapBatch(input)
        // 500 * 0.135 * 0.95 = 64.125 -> 64.13 g NaOH
        assertEquals(64.13, result.naohGrams, 0.02)
        assertEquals(0.0, result.kohGrams, 0.001)
        assertEquals(15.0, result.fragranceGrams, 0.05)
        assertEquals(33.0, result.effectiveLyeConcentrationPct, 0.2)
        assertTrue(result.inciDescending.first().contains("Olea Europaea"))
    }

    @Test
    fun soapHybridDualLyeSplitsNaohAndKohCorrectly() {
        val tallow = OilCatalog.findById("tallow_beef")!!.toLine(400.0)
        val coconut = OilCatalog.findById("coconut_76")!!.toLine(100.0)
        val input = SoapCalculationInput(
            oils = listOf(tallow, coconut),
            lyeType = LyeType.HYBRID,
            naohSharePct = 40.0,
            kohPurityPct = 90.0,
            superfatPct = 5.0,
            waterMode = WaterCalcMode.WATER_PERCENT_OF_OILS,
            waterPctOfOils = 38.0,
            barCount = 5,
        )
        val result = FormulationEngine.calculateSoapBatch(input)
        assertTrue(result.naohGrams > 0.0)
        assertTrue(result.kohGrams > 0.0)
        assertEquals(190.0, result.waterGrams, 0.1)
    }

    @Test
    fun soapEmptyOilsReturnsSafeWarningWithoutNaN() {
        val result = FormulationEngine.calculateSoapBatch(SoapCalculationInput(oils = emptyList()))
        assertEquals(0.0, result.totalBatchGrams, 0.001)
        assertTrue(result.safetyFlags.any { it.code == "EMPTY_OILS" })
    }

    @Test
    fun candleFormulaFollowsExactInverseRatioWEqualsTOverOnePlusF() {
        val soy464 = WaxCatalog.findById("gb_464")!!
        val input = CandleCalculationInput(
            wax = soy464,
            vesselCount = 6,
            vesselNetFillGrams = 220.0,
            fragranceLoadPct = 8.0,
            ifraMaxSkinSafePct = 10.0,
        )
        val result = FormulationEngine.calculateCandleBatch(input)
        // Total = 1320 g; W = 1320 / 1.08 = 1222.2 g; FO = 97.8 g
        assertEquals(1320.0, result.totalFillGrams, 0.1)
        assertEquals(1222.2, result.netWaxGrams, 0.2)
        assertEquals(97.8, result.fragranceOilGrams, 0.2)
        assertTrue(abs((result.netWaxGrams + result.fragranceOilGrams) - result.totalFillGrams) < 0.2)
    }

    @Test
    fun candleOverloadedFragranceTriggersAlertFlag() {
        val beeswax = WaxCatalog.findById("beeswax_100")!!
        val input = CandleCalculationInput(
            wax = beeswax,
            vesselCount = 4,
            vesselNetFillGrams = 180.0,
            fragranceLoadPct = 10.0, // Exceeds Beeswax 6% ceiling
            ifraMaxSkinSafePct = 12.0,
        )
        val result = FormulationEngine.calculateCandleBatch(input)
        assertTrue(result.safetyFlags.any { it.code == "WAX_SATURATION" && it.severity == SafetySeverity.ALERT })
    }

    @Test
    fun batchCogsComputesUnitCostWholesaleRetailAndGrossMargin() {
        val cogs = FormulationEngine.calculateBatchCogs(
            BatchCostInput(
                ingredientCost = 18.0,
                packagingCostPerUnit = 1.2,
                laborAndOverheadTotal = 10.0,
                unitCount = 10,
                wholesaleMarkupMultiplier = 2.0,
                retailMarkupMultiplier = 4.0,
            ),
        )
        // Total = 18 + 12 + 10 = 40 -> $4.00/unit, wholesale $8.00, retail $16.00, margin 75%
        assertEquals(40.0, cogs.totalBatchCost, 0.01)
        assertEquals(4.0, cogs.costPerUnit, 0.01)
        assertEquals(8.0, cogs.suggestedWholesalePrice, 0.01)
        assertEquals(16.0, cogs.suggestedRetailPrice, 0.01)
        assertEquals(75.0, cogs.retailGrossMarginPct, 0.1)
    }
}
