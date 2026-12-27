package com.northfield.saponilab.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class BatchMode {
    SOAP,
    CANDLE,
}

@Serializable
enum class LyeType {
    NAOH,
    KOH,
    HYBRID,
}

@Serializable
enum class WaterCalcMode {
    LYE_CONCENTRATION,
    WATER_PERCENT_OF_OILS,
}

@Serializable
enum class MassUnit {
    GRAMS,
    OUNCES,
}

@Serializable
enum class TempUnit {
    CELSIUS,
    FAHRENHEIT,
}

enum class AppTier {
    FREE,
    PRO,
}

enum class SafetySeverity {
    OK,
    CAUTION,
    ALERT,
}

@Serializable
data class SafetyFlag(
    val code: String,
    val title: String,
    val detail: String,
    val severity: SafetySeverity,
)

@Serializable
data class SoapOilSpec(
    val id: String,
    val name: String,
    val inciName: String,
    val category: String,
    val naohSap: Double,
    val kohSap: Double,
    val ins: Int,
    val iodine: Int,
    val lauric: Int,
    val myristic: Int,
    val palmitic: Int,
    val stearic: Int,
    val ricinoleic: Int,
    val oleic: Int,
    val linoleic: Int,
    val linolenic: Int,
    val defaultCostPerKg: Double,
)

@Serializable
data class SoapOilLine(
    val oilId: String,
    val oilName: String,
    val inciName: String,
    val grams: Double,
    val naohSap: Double,
    val kohSap: Double,
    val ins: Int,
    val iodine: Int,
    val lauric: Int,
    val myristic: Int,
    val palmitic: Int,
    val stearic: Int,
    val ricinoleic: Int,
    val oleic: Int,
    val linoleic: Int,
    val linolenic: Int,
    val costPerKg: Double,
)

@Serializable
data class SoapCalculationInput(
    val oils: List<SoapOilLine>,
    val lyeType: LyeType = LyeType.NAOH,
    val naohSharePct: Double = 100.0,
    val kohPurityPct: Double = 90.0,
    val superfatPct: Double = 5.0,
    val waterMode: WaterCalcMode = WaterCalcMode.LYE_CONCENTRATION,
    val lyeConcentrationPct: Double = 33.0,
    val waterPctOfOils: Double = 38.0,
    val fragrancePctOfOils: Double = 3.0,
    val barCount: Int = 10,
)

@Serializable
data class BarQualityProfile(
    val hardness: Double,
    val cleansing: Double,
    val conditioning: Double,
    val bubbly: Double,
    val creamy: Double,
    val insScore: Double,
    val rawIns: Double,
    val rawIodine: Double,
)

@Serializable
data class SoapCalculationResult(
    val totalOilGrams: Double,
    val naohGrams: Double,
    val kohGrams: Double,
    val totalLyeGrams: Double,
    val waterGrams: Double,
    val fragranceGrams: Double,
    val totalBatchGrams: Double,
    val effectiveLyeConcentrationPct: Double,
    val waterToLyeRatio: Double,
    val barWeightGrams: Double,
    val profile: BarQualityProfile,
    val inciDescending: List<String>,
    val oilIngredientCost: Double,
    val safetyFlags: List<SafetyFlag>,
)

@Serializable
data class CandleWaxSpec(
    val id: String,
    val name: String,
    val family: String,
    val meltPointC: Int,
    val heatToC: Int,
    val addFragranceC: Int,
    val pourTempC: Int,
    val maxFragrancePct: Double,
    val cureDays: Int,
    val coldThrowBase: Int,
    val hotThrowBase: Int,
    val meltStabilityBase: Int,
    val smoothnessBase: Int,
    val cleanlinessBase: Int,
    val defaultCostPerKg: Double,
)

@Serializable
data class CandleCalculationInput(
    val wax: CandleWaxSpec,
    val vesselCount: Int = 6,
    val vesselNetFillGrams: Double = 220.0,
    val fragranceLoadPct: Double = 8.0,
    val ifraMaxSkinSafePct: Double = 10.0,
    val pourTempOffsetC: Int = 0,
    val waxCostPerKg: Double = 16.5,
    val fragranceCostPerKg: Double = 92.0,
)

@Serializable
data class CandlePerformanceProfile(
    val coldThrow: Double,
    val hotThrow: Double,
    val meltPoolStability: Double,
    val scentHeadroom: Double,
    val surfaceSmoothness: Double,
    val burnCleanliness: Double,
)

@Serializable
data class CandleCalculationResult(
    val totalFillGrams: Double,
    val netWaxGrams: Double,
    val fragranceOilGrams: Double,
    val waxPerVesselGrams: Double,
    val fragrancePerVesselGrams: Double,
    val heatToTempC: Int,
    val addFragranceTempC: Int,
    val recommendedPourTempC: Int,
    val recommendedCureDays: Int,
    val profile: CandlePerformanceProfile,
    val ingredientCost: Double,
    val safetyFlags: List<SafetyFlag>,
)

@Serializable
data class BatchCostInput(
    val ingredientCost: Double,
    val packagingCostPerUnit: Double,
    val laborAndOverheadTotal: Double,
    val unitCount: Int,
    val wholesaleMarkupMultiplier: Double = 2.2,
    val retailMarkupMultiplier: Double = 4.0,
)

@Serializable
data class BatchCostResult(
    val totalBatchCost: Double,
    val costPerUnit: Double,
    val suggestedWholesalePrice: Double,
    val suggestedRetailPrice: Double,
    val wholesaleProfitPerBatch: Double,
    val retailProfitPerBatch: Double,
    val retailGrossMarginPct: Double,
)

@Serializable
data class IfraParseResult(
    val supplierOrFragranceName: String,
    val ifraCategory5aMaxPct: Double,
    val candleMaxPct: Double,
    val flashPointC: Int,
    val costPerGram: Double,
    val notes: String,
    val sourceLabel: String,
)
