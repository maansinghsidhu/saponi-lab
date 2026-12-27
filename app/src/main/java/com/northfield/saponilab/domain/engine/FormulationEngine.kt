package com.northfield.saponilab.domain.engine

import com.northfield.saponilab.domain.model.BarQualityProfile
import com.northfield.saponilab.domain.model.BatchCostInput
import com.northfield.saponilab.domain.model.BatchCostResult
import com.northfield.saponilab.domain.model.CandleCalculationInput
import com.northfield.saponilab.domain.model.CandleCalculationResult
import com.northfield.saponilab.domain.model.CandlePerformanceProfile
import com.northfield.saponilab.domain.model.LyeType
import com.northfield.saponilab.domain.model.SafetyFlag
import com.northfield.saponilab.domain.model.SafetySeverity
import com.northfield.saponilab.domain.model.SoapCalculationInput
import com.northfield.saponilab.domain.model.SoapCalculationResult
import com.northfield.saponilab.domain.model.WaterCalcMode
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Pure-Kotlin deterministic saponification, candle fragrance-load, and COGS math engine.
 */
object FormulationEngine {
    private const val MIN_SUPERFAT_PCT = 0.0
    private const val MAX_SUPERFAT_PCT = 20.0
    private const val MIN_LYE_CONC_PCT = 15.0
    private const val MAX_LYE_CONC_PCT = 50.0
    private const val MIN_KOH_PURITY_PCT = 80.0

    fun calculateSoapBatch(input: SoapCalculationInput): SoapCalculationResult {
        val validOils = input.oils.filter { it.grams > 0.0 }
        val totalOilGrams = validOils.sumOf { it.grams }
        if (totalOilGrams <= 0.0) {
            return SoapCalculationResult(
                totalOilGrams = 0.0,
                naohGrams = 0.0,
                kohGrams = 0.0,
                totalLyeGrams = 0.0,
                waterGrams = 0.0,
                fragranceGrams = 0.0,
                totalBatchGrams = 0.0,
                effectiveLyeConcentrationPct = 0.0,
                waterToLyeRatio = 0.0,
                barWeightGrams = 0.0,
                profile = BarQualityProfile(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0),
                inciDescending = emptyList(),
                oilIngredientCost = 0.0,
                safetyFlags = listOf(
                    SafetyFlag(
                        code = "EMPTY_OILS",
                        title = "Add Base Oils",
                        detail = "Add at least one oil or butter above 0 g to compute lye and water.",
                        severity = SafetySeverity.CAUTION,
                    ),
                ),
            )
        }

        val superfat = input.superfatPct.coerceIn(MIN_SUPERFAT_PCT, MAX_SUPERFAT_PCT)
        val lyeFactor = 1.0 - (superfat / 100.0)

        val naohFraction = when (input.lyeType) {
            LyeType.NAOH -> 1.0
            LyeType.KOH -> 0.0
            LyeType.HYBRID -> (input.naohSharePct.coerceIn(0.0, 100.0) / 100.0)
        }
        val kohFraction = 1.0 - naohFraction
        val kohPurityScale = 100.0 / input.kohPurityPct.coerceIn(MIN_KOH_PURITY_PCT, 100.0)

        val rawNaoh = validOils.sumOf { it.grams * it.naohSap } * lyeFactor * naohFraction
        val rawKoh = validOils.sumOf { it.grams * it.kohSap } * lyeFactor * kohFraction * kohPurityScale
        val totalLye = rawNaoh + rawKoh

        val waterGrams = when (input.waterMode) {
            WaterCalcMode.LYE_CONCENTRATION -> {
                val conc = input.lyeConcentrationPct.coerceIn(MIN_LYE_CONC_PCT, MAX_LYE_CONC_PCT) / 100.0
                if (totalLye > 0.0) totalLye * (1.0 - conc) / conc else 0.0
            }
            WaterCalcMode.WATER_PERCENT_OF_OILS -> {
                totalOilGrams * (input.waterPctOfOils.coerceIn(15.0, 60.0) / 100.0)
            }
        }

        val fragranceGrams = totalOilGrams * (input.fragrancePctOfOils.coerceIn(0.0, 15.0) / 100.0)
        val totalBatchGrams = totalOilGrams + totalLye + waterGrams + fragranceGrams
        val effectiveLyeConc = if ((totalLye + waterGrams) > 0.0) {
            (totalLye / (totalLye + waterGrams)) * 100.0
        } else {
            0.0
        }
        val waterToLyeRatio = if (totalLye > 0.0) waterGrams / totalLye else 0.0
        val barCount = max(1, input.barCount)
        val barWeight = totalBatchGrams / barCount

        val profile = computeBarProfile(validOils, totalOilGrams, superfat)
        val inciList = buildSoapInciList(
            oils = validOils,
            lyeType = input.lyeType,
            waterGrams = waterGrams,
            naohGrams = rawNaoh,
            kohGrams = rawKoh,
            fragranceGrams = fragranceGrams,
        )
        val oilCost = validOils.sumOf { (it.grams / 1000.0) * it.costPerKg }
        val flags = buildSoapSafetyFlags(superfat, effectiveLyeConc, input.fragrancePctOfOils, profile)

        return SoapCalculationResult(
            totalOilGrams = round1(totalOilGrams),
            naohGrams = round2(rawNaoh),
            kohGrams = round2(rawKoh),
            totalLyeGrams = round2(totalLye),
            waterGrams = round1(waterGrams),
            fragranceGrams = round1(fragranceGrams),
            totalBatchGrams = round1(totalBatchGrams),
            effectiveLyeConcentrationPct = round1(effectiveLyeConc),
            waterToLyeRatio = round2(waterToLyeRatio),
            barWeightGrams = round1(barWeight),
            profile = profile,
            inciDescending = inciList,
            oilIngredientCost = round2(oilCost),
            safetyFlags = flags,
        )
    }

    private fun computeBarProfile(
        oils: List<com.northfield.saponilab.domain.model.SoapOilLine>,
        totalOilGrams: Double,
        superfat: Double,
    ): BarQualityProfile {
        fun weighted(selector: (com.northfield.saponilab.domain.model.SoapOilLine) -> Number): Double =
            oils.sumOf { (it.grams / totalOilGrams) * selector(it).toDouble() }

        val lauric = weighted { it.lauric }
        val myristic = weighted { it.myristic }
        val palmitic = weighted { it.palmitic }
        val stearic = weighted { it.stearic }
        val ricinoleic = weighted { it.ricinoleic }
        val oleic = weighted { it.oleic }
        val linoleic = weighted { it.linoleic }
        val linolenic = weighted { it.linolenic }
        val rawIns = weighted { it.ins }
        val rawIodine = weighted { it.iodine }

        val hardness = (lauric + myristic + palmitic + stearic).coerceIn(0.0, 100.0)
        val cleansing = (lauric + myristic).coerceIn(0.0, 100.0)
        val conditioning = (ricinoleic + oleic + linoleic + linolenic + (superfat * 0.45)).coerceIn(0.0, 100.0)
        val bubbly = (lauric + myristic + ricinoleic).coerceIn(0.0, 100.0)
        val creamy = (palmitic + stearic + ricinoleic).coerceIn(0.0, 100.0)
        val insNormalized = (100.0 - abs(rawIns - 150.0) * 1.1).coerceIn(0.0, 100.0)

        return BarQualityProfile(
            hardness = round1(hardness),
            cleansing = round1(cleansing),
            conditioning = round1(conditioning),
            bubbly = round1(bubbly),
            creamy = round1(creamy),
            insScore = round1(insNormalized),
            rawIns = round1(rawIns),
            rawIodine = round1(rawIodine),
        )
    }

    private fun buildSoapInciList(
        oils: List<com.northfield.saponilab.domain.model.SoapOilLine>,
        lyeType: LyeType,
        waterGrams: Double,
        naohGrams: Double,
        kohGrams: Double,
        fragranceGrams: Double,
    ): List<String> {
        val components = mutableListOf<Pair<String, Double>>()
        oils.forEach { components += it.inciName to it.grams }
        if (waterGrams > 0.0) components += "Aqua (Water)" to waterGrams
        if (naohGrams > 0.0 && lyeType != LyeType.KOH) components += "Sodium Hydroxide" to naohGrams
        if (kohGrams > 0.0 && lyeType != LyeType.NAOH) components += "Potassium Hydroxide" to kohGrams
        if (fragranceGrams > 0.0) components += "Parfum (Fragrance)" to fragranceGrams
        return components
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, weights) -> weights.sum() }
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
    }

    private fun buildSoapSafetyFlags(
        superfatPct: Double,
        lyeConcPct: Double,
        fragrancePct: Double,
        profile: BarQualityProfile,
    ): List<SafetyFlag> {
        val flags = mutableListOf<SafetyFlag>()
        if (superfatPct < 2.0) {
            flags += SafetyFlag(
                code = "LOW_SUPERFAT",
                title = "Low Superfat Margin",
                detail = "Superfat below 2% leaves minimal margin for scale variance or lye-heavy bars.",
                severity = SafetySeverity.ALERT,
            )
        }
        if (lyeConcPct > 40.0) {
            flags += SafetyFlag(
                code = "HIGH_LYE_CONC",
                title = "Steep Lye Concentration",
                detail = "Lye concentration above 40% accelerates trace and increases overheating risk.",
                severity = SafetySeverity.CAUTION,
            )
        }
        if (fragrancePct > 6.0) {
            flags += SafetyFlag(
                code = "HIGH_SOAP_FO",
                title = "Verify IFRA Cat 9 Limit",
                detail = "Fragrance above 6% requires checking IFRA Category 9 skin-safe ceiling.",
                severity = SafetySeverity.ALERT,
            )
        }
        if (profile.cleansing > 24.0 && superfatPct < 10.0) {
            flags += SafetyFlag(
                code = "HIGH_CLEANSING",
                title = "Stripping Bar Risk",
                detail = "Cleansing index ${profile.cleansing} is brisk; consider raising superfat or olive/shea share.",
                severity = SafetySeverity.CAUTION,
            )
        }
        if (flags.isEmpty()) {
            flags += SafetyFlag(
                code = "BALANCED_SAP",
                title = "Balanced Saponification",
                detail = "Lye concentration, superfat buffer, and fatty-acid equilibrium are within target ranges.",
                severity = SafetySeverity.OK,
            )
        }
        return flags
    }

    /**
     * Exact candle fragrance load math: W = T / (1 + f) where f = fragranceLoadPct / 100.
     * Guarantees netWaxGrams + fragranceOilGrams == totalFillGrams.
     */
    fun calculateCandleBatch(input: CandleCalculationInput): CandleCalculationResult {
        val vessels = max(1, input.vesselCount)
        val fillPerVessel = input.vesselNetFillGrams.coerceAtLeast(10.0)
        val totalFillGrams = vessels * fillPerVessel
        val loadPct = input.fragranceLoadPct.coerceIn(0.0, 20.0)
        val f = loadPct / 100.0

        val netWaxGrams = totalFillGrams / (1.0 + f)
        val fragranceOilGrams = totalFillGrams - netWaxGrams
        val waxPerVessel = netWaxGrams / vessels
        val fragrancePerVessel = fragranceOilGrams / vessels

        val wax = input.wax
        val adjustedPourTemp = (wax.pourTempC + input.pourTempOffsetC).coerceIn(40, 115)
        val headroom = ((wax.maxFragrancePct - loadPct) / max(1.0, wax.maxFragrancePct) * 100.0).coerceIn(0.0, 100.0)
        val throwBoost = (loadPct / max(1.0, wax.maxFragrancePct)).coerceIn(0.0, 1.2)
        val coldThrow = (wax.coldThrowBase * (0.65 + 0.35 * throwBoost)).coerceIn(0.0, 100.0)
        val hotThrow = (wax.hotThrowBase * (0.60 + 0.40 * throwBoost)).coerceIn(0.0, 100.0)
        val overloadPenalty = max(0.0, loadPct - wax.maxFragrancePct) * 8.0
        val tempPenalty = abs(input.pourTempOffsetC) * 1.4
        val smoothness = (wax.smoothnessBase - overloadPenalty - tempPenalty).coerceIn(0.0, 100.0)
        val meltStability = (wax.meltStabilityBase - overloadPenalty * 0.7).coerceIn(0.0, 100.0)
        val cleanliness = (wax.cleanlinessBase - overloadPenalty * 1.1).coerceIn(0.0, 100.0)

        val ingredientCost = (netWaxGrams / 1000.0) * input.waxCostPerKg +
            (fragranceOilGrams / 1000.0) * input.fragranceCostPerKg

        val flags = buildCandleSafetyFlags(
            loadPct = loadPct,
            waxMaxPct = wax.maxFragrancePct,
            ifraMaxPct = input.ifraMaxSkinSafePct,
            pourOffsetC = input.pourTempOffsetC,
        )

        return CandleCalculationResult(
            totalFillGrams = round1(totalFillGrams),
            netWaxGrams = round1(netWaxGrams),
            fragranceOilGrams = round1(fragranceOilGrams),
            waxPerVesselGrams = round1(waxPerVessel),
            fragrancePerVesselGrams = round1(fragrancePerVessel),
            heatToTempC = wax.heatToC,
            addFragranceTempC = wax.addFragranceC,
            recommendedPourTempC = adjustedPourTemp,
            recommendedCureDays = wax.cureDays,
            profile = CandlePerformanceProfile(
                coldThrow = round1(coldThrow),
                hotThrow = round1(hotThrow),
                meltPoolStability = round1(meltStability),
                scentHeadroom = round1(headroom),
                surfaceSmoothness = round1(smoothness),
                burnCleanliness = round1(cleanliness),
            ),
            ingredientCost = round2(ingredientCost),
            safetyFlags = flags,
        )
    }

    private fun buildCandleSafetyFlags(
        loadPct: Double,
        waxMaxPct: Double,
        ifraMaxPct: Double,
        pourOffsetC: Int,
    ): List<SafetyFlag> {
        val flags = mutableListOf<SafetyFlag>()
        if (loadPct > waxMaxPct) {
            flags += SafetyFlag(
                code = "WAX_SATURATION",
                title = "Exceeds Wax Oil Ceiling",
                detail = "Load ${round1(loadPct)}% exceeds this wax's ${round1(waxMaxPct)}% bind limit (sweating/wick clog risk).",
                severity = SafetySeverity.ALERT,
            )
        }
        if (loadPct > ifraMaxPct) {
            flags += SafetyFlag(
                code = "IFRA_CANDLE_LIMIT",
                title = "Above Imported IFRA Ceiling",
                detail = "Load exceeds imported IFRA ceiling (${round1(ifraMaxPct)}%). Reduce fragrance load.",
                severity = SafetySeverity.ALERT,
            )
        }
        if (abs(pourOffsetC) > 8) {
            flags += SafetyFlag(
                code = "POUR_TEMP_DRIFT",
                title = "Pour Temperature Offset",
                detail = "Pour offset ${pourOffsetC}°C may cause sinkholes or frosting on cooling.",
                severity = SafetySeverity.CAUTION,
            )
        }
        if (flags.isEmpty()) {
            flags += SafetyFlag(
                code = "CANDLE_OPTIMAL",
                title = "Clean Burn Spec",
                detail = "Fragrance load and pour temperature align with supplier wax retention guidelines.",
                severity = SafetySeverity.OK,
            )
        }
        return flags
    }

    fun calculateBatchCogs(input: BatchCostInput): BatchCostResult {
        val units = max(1, input.unitCount)
        val totalPackaging = input.packagingCostPerUnit.coerceAtLeast(0.0) * units
        val totalBatchCost = input.ingredientCost.coerceAtLeast(0.0) +
            totalPackaging +
            input.laborAndOverheadTotal.coerceAtLeast(0.0)
        val costPerUnit = totalBatchCost / units
        val wholesale = costPerUnit * input.wholesaleMarkupMultiplier.coerceAtLeast(1.0)
        val retail = costPerUnit * input.retailMarkupMultiplier.coerceAtLeast(1.0)
        val wholesaleProfit = (wholesale - costPerUnit) * units
        val retailProfit = (retail - costPerUnit) * units
        val marginPct = if (retail > 0.0) ((retail - costPerUnit) / retail) * 100.0 else 0.0

        return BatchCostResult(
            totalBatchCost = round2(totalBatchCost),
            costPerUnit = round2(costPerUnit),
            suggestedWholesalePrice = round2(wholesale),
            suggestedRetailPrice = round2(retail),
            wholesaleProfitPerBatch = round2(wholesaleProfit),
            retailProfitPerBatch = round2(retailProfit),
            retailGrossMarginPct = round1(marginPct),
        )
    }

    fun round1(value: Double): Double = (value * 10.0).roundToInt() / 10.0

    fun round2(value: Double): Double = (value * 100.0).roundToInt() / 100.0

    fun gramsToOunces(grams: Double): Double = round2(grams / 28.349523125)

    fun celsiusToFahrenheit(c: Int): Int = ((c * 9.0 / 5.0) + 32.0).roundToInt()

    fun formatMass(grams: Double, unit: com.northfield.saponilab.domain.model.MassUnit): String =
        when (unit) {
            com.northfield.saponilab.domain.model.MassUnit.GRAMS -> "${round1(grams)} g"
            com.northfield.saponilab.domain.model.MassUnit.OUNCES -> "${gramsToOunces(grams)} oz"
        }

    fun formatTemp(celsius: Int, unit: com.northfield.saponilab.domain.model.TempUnit): String =
        when (unit) {
            com.northfield.saponilab.domain.model.TempUnit.CELSIUS -> "$celsius°C"
            com.northfield.saponilab.domain.model.TempUnit.FAHRENHEIT -> "${celsiusToFahrenheit(celsius)}°F"
        }

    fun clampFraction(value: Double, minVal: Double = 0.0, maxVal: Double = 100.0): Double =
        min(maxVal, max(minVal, value))
}
