package com.northfield.saponilab.ui.state

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.saponilab.billing.BillingEntitlementRepository
import com.northfield.saponilab.billing.EntitlementState
import com.northfield.saponilab.cloud.AtelierCloudSyncService
import com.northfield.saponilab.cloud.CloudSyncState
import com.northfield.saponilab.cloud.IfraSdsParserService
import com.northfield.saponilab.data.export.BatchPdfExporter
import com.northfield.saponilab.data.local.AiParseHistoryEntity
import com.northfield.saponilab.data.local.AtelierPreferences
import com.northfield.saponilab.data.local.AtelierPreferencesStore
import com.northfield.saponilab.data.local.CustomMaterialEntity
import com.northfield.saponilab.data.local.SaponiDatabase
import com.northfield.saponilab.data.local.SavedBatchEntity
import com.northfield.saponilab.domain.catalog.OilCatalog
import com.northfield.saponilab.domain.catalog.WaxCatalog
import com.northfield.saponilab.domain.codec.BatchExportCodec
import com.northfield.saponilab.domain.codec.ExportedBatchRecord
import com.northfield.saponilab.domain.codec.ImportResult
import com.northfield.saponilab.domain.engine.FormulationEngine
import com.northfield.saponilab.domain.model.AppTier
import com.northfield.saponilab.domain.model.BatchCostInput
import com.northfield.saponilab.domain.model.BatchCostResult
import com.northfield.saponilab.domain.model.BatchMode
import com.northfield.saponilab.domain.model.CandleCalculationInput
import com.northfield.saponilab.domain.model.CandleCalculationResult
import com.northfield.saponilab.domain.model.CandleWaxSpec
import com.northfield.saponilab.domain.model.IfraParseResult
import com.northfield.saponilab.domain.model.LyeType
import com.northfield.saponilab.domain.model.MassUnit
import com.northfield.saponilab.domain.model.SoapCalculationInput
import com.northfield.saponilab.domain.model.SoapCalculationResult
import com.northfield.saponilab.domain.model.SoapOilLine
import com.northfield.saponilab.domain.model.SoapOilSpec
import com.northfield.saponilab.domain.model.TempUnit
import com.northfield.saponilab.domain.model.WaterCalcMode
import com.northfield.saponilab.widget.CureRackWidget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

enum class StudioTab {
    FORMULATE,
    CURE_COGS,
    LIBRARY_AI,
    ATELIER_PRO,
}

data class SaponiUiState(
    val activeTab: StudioTab = StudioTab.FORMULATE,
    val batchTitle: String = "Botanical Bastille Bar",
    val batchNotes: String = "Pour at light trace (~38°C). Insulate 24h before wire slice.",
    val batchMode: BatchMode = BatchMode.SOAP,
    val soapInput: SoapCalculationInput = defaultSoapInput(),
    val soapResult: SoapCalculationResult = FormulationEngine.calculateSoapBatch(defaultSoapInput()),
    val candleInput: CandleCalculationInput = defaultCandleInput(),
    val candleResult: CandleCalculationResult = FormulationEngine.calculateCandleBatch(defaultCandleInput()),
    val packagingCostPerUnit: Double = 1.15,
    val laborOverheadTotal: Double = 12.0,
    val wholesaleMultiplier: Double = 2.2,
    val retailMultiplier: Double = 4.0,
    val cureDaysOverride: Int = 28,
    val cogsResult: BatchCostResult = FormulationEngine.calculateBatchCogs(
        BatchCostInput(
            ingredientCost = FormulationEngine.calculateSoapBatch(defaultSoapInput()).oilIngredientCost,
            packagingCostPerUnit = 1.15,
            laborAndOverheadTotal = 12.0,
            unitCount = 10,
        ),
    ),
    val savedBatches: List<SavedBatchEntity> = emptyList(),
    val customMaterials: List<CustomMaterialEntity> = emptyList(),
    val aiHistory: List<AiParseHistoryEntity> = emptyList(),
    val preferences: AtelierPreferences = AtelierPreferences(),
    val entitlement: EntitlementState = EntitlementState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val sdsInputText: String = "Cedar & Bergamot Fragrance Oil — IFRA Cat 9 Soap Max: 4.8%, " +
        "Cat 12 Candle Max: 10.0%, Flashpoint 93°C, $88/kg",
    val isParsingAi: Boolean = false,
    val lastAiParse: IfraParseResult? = null,
    val lastExportedPdf: File? = null,
    val statusBanner: String? = null,
) {
    companion object {
        fun defaultSoapInput(): SoapCalculationInput {
            val oils = listOfNotNull(
                OilCatalog.findById("olive")?.toLine(500.0),
                OilCatalog.findById("coconut_76")?.toLine(220.0),
                OilCatalog.findById("shea_butter")?.toLine(140.0),
                OilCatalog.findById("castor")?.toLine(60.0),
                OilCatalog.findById("sweet_almond")?.toLine(80.0),
            )
            return SoapCalculationInput(
                oils = oils,
                lyeType = LyeType.NAOH,
                superfatPct = 5.0,
                waterMode = WaterCalcMode.LYE_CONCENTRATION,
                lyeConcentrationPct = 33.0,
                fragrancePctOfOils = 3.0,
                barCount = 10,
            )
        }

        fun defaultCandleInput(): CandleCalculationInput {
            val wax = WaxCatalog.findById("gb_464") ?: WaxCatalog.allWaxes.first()
            return CandleCalculationInput(
                wax = wax,
                vesselCount = 6,
                vesselNetFillGrams = 220.0,
                fragranceLoadPct = 8.0,
                ifraMaxSkinSafePct = 10.0,
                pourTempOffsetC = 0,
                waxCostPerKg = wax.defaultCostPerKg,
                fragranceCostPerKg = 88.0,
            )
        }
    }
}

fun SoapOilSpec.toLine(grams: Double): SoapOilLine = SoapOilLine(
    oilId = id,
    oilName = name,
    inciName = inciName,
    grams = grams,
    naohSap = naohSap,
    kohSap = kohSap,
    ins = ins,
    iodine = iodine,
    lauric = lauric,
    myristic = myristic,
    palmitic = palmitic,
    stearic = stearic,
    ricinoleic = ricinoleic,
    oleic = oleic,
    linoleic = linoleic,
    linolenic = linolenic,
    costPerKg = defaultCostPerKg,
)

class SaponiViewModel(application: Application) : AndroidViewModel(application) {
    private val db = SaponiDatabase.getInstance(application)
    private val prefsStore = AtelierPreferencesStore(application)
    private val billingRepo = BillingEntitlementRepository(application, prefsStore)
    private val ifraParser = IfraSdsParserService(application)
    private val cloudSyncService = AtelierCloudSyncService(application)
    private val pdfExporter = BatchPdfExporter(application)

    private val _uiState = MutableStateFlow(SaponiUiState())
    val uiState: StateFlow<SaponiUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            db.savedBatchDao().observeAll().collect { batches ->
                _uiState.update { it.copy(savedBatches = batches) }
            }
        }
        viewModelScope.launch {
            db.customMaterialDao().observeAll().collect { materials ->
                _uiState.update { it.copy(customMaterials = materials) }
            }
        }
        viewModelScope.launch {
            db.aiParseHistoryDao().observeRecent().collect { history ->
                _uiState.update { it.copy(aiHistory = history) }
            }
        }
        viewModelScope.launch {
            prefsStore.preferencesFlow.collect { prefs ->
                _uiState.update { it.copy(preferences = prefs) }
            }
        }
        viewModelScope.launch {
            billingRepo.state.collect { ent ->
                _uiState.update { it.copy(entitlement = ent) }
            }
        }
        viewModelScope.launch {
            cloudSyncService.state.collect { sync ->
                _uiState.update { it.copy(cloudSync = sync) }
            }
        }
    }

    fun onResumeLifecycle() {
        billingRepo.onResumeRefresh()
        cloudSyncService.refreshAuthSnapshot()
    }

    fun selectTab(tab: StudioTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setBatchMode(mode: BatchMode) {
        _uiState.update { cur ->
            val nextCure = if (mode == BatchMode.SOAP) 28 else cur.candleInput.wax.cureDays
            val nextTitle = if (mode == BatchMode.SOAP && cur.batchTitle.startsWith("Amber")) {
                "Botanical Bastille Bar"
            } else if (mode == BatchMode.CANDLE && cur.batchTitle == "Botanical Bastille Bar") {
                "Amber & Cedar Soy Jar"
            } else {
                cur.batchTitle
            }
            recomputeState(
                cur.copy(
                    batchMode = mode,
                    batchTitle = nextTitle,
                    cureDaysOverride = nextCure,
                ),
            )
        }
    }

    fun startFreshBatchFlow() {
        _uiState.update { cur ->
            recomputeState(
                cur.copy(
                    activeTab = StudioTab.FORMULATE,
                    batchTitle = if (cur.batchMode == BatchMode.SOAP) "Fresh Apothecary Soap" else "Fresh Studio Candle",
                    statusBanner = "Fresh batch timer ready — save to track cure countdown.",
                ),
            )
        }
    }

    fun updateBatchTitle(title: String) {
        _uiState.update { it.copy(batchTitle = title.take(120)) }
    }

    fun updateBatchNotes(notes: String) {
        _uiState.update { it.copy(batchNotes = notes.take(1500)) }
    }

    fun applySoapPreset(presetId: String) {
        val next = when (presetId) {
            "bastille" -> SaponiUiState.defaultSoapInput()
            "triple_butter" -> SoapCalculationInput(
                oils = listOfNotNull(
                    OilCatalog.findById("olive")?.toLine(350.0),
                    OilCatalog.findById("coconut_76")?.toLine(230.0),
                    OilCatalog.findById("shea_butter")?.toLine(180.0),
                    OilCatalog.findById("cocoa_butter")?.toLine(120.0),
                    OilCatalog.findById("mango_butter")?.toLine(70.0),
                    OilCatalog.findById("castor")?.toLine(50.0),
                ),
                lyeType = LyeType.NAOH,
                superfatPct = 6.0,
                lyeConcentrationPct = 34.0,
                fragrancePctOfOils = 3.5,
                barCount = 10,
            )
            "liquid_koh" -> SoapCalculationInput(
                oils = listOfNotNull(
                    OilCatalog.findById("olive")?.toLine(600.0),
                    OilCatalog.findById("coconut_76")?.toLine(250.0),
                    OilCatalog.findById("castor")?.toLine(100.0),
                    OilCatalog.findById("jojoba")?.toLine(50.0),
                ),
                lyeType = LyeType.KOH,
                kohPurityPct = 90.0,
                superfatPct = 3.0,
                lyeConcentrationPct = 28.0,
                fragrancePctOfOils = 2.0,
                barCount = 4,
            )
            else -> SoapCalculationInput(
                oils = listOfNotNull(
                    OilCatalog.findById("tallow_beef")?.toLine(450.0),
                    OilCatalog.findById("stearic_acid")?.toLine(200.0),
                    OilCatalog.findById("coconut_76")?.toLine(200.0),
                    OilCatalog.findById("shea_butter")?.toLine(100.0),
                    OilCatalog.findById("castor")?.toLine(50.0),
                ),
                lyeType = LyeType.HYBRID,
                naohSharePct = 40.0,
                kohPurityPct = 90.0,
                superfatPct = 7.0,
                lyeConcentrationPct = 32.0,
                fragrancePctOfOils = 2.5,
                barCount = 8,
            )
        }
        val title = when (presetId) {
            "triple_butter" -> "Triple-Butter Silk Bar"
            "liquid_koh" -> "Liquid Botanical Castile (KOH)"
            "hybrid_shave" -> "Dual-Lye Apothecary Shave Puck"
            else -> "Botanical Bastille Bar"
        }
        _uiState.update { cur ->
            recomputeState(cur.copy(batchMode = BatchMode.SOAP, batchTitle = title, soapInput = next))
        }
    }

    fun updateSoapLyeType(lyeType: LyeType) {
        _uiState.update { cur ->
            recomputeState(cur.copy(soapInput = cur.soapInput.copy(lyeType = lyeType)))
        }
    }

    fun updateSoapNaohShare(sharePct: Double) {
        _uiState.update { cur ->
            recomputeState(cur.copy(soapInput = cur.soapInput.copy(naohSharePct = sharePct.coerceIn(0.0, 100.0))))
        }
    }

    fun updateSoapSuperfat(superfatPct: Double) {
        _uiState.update { cur ->
            recomputeState(cur.copy(soapInput = cur.soapInput.copy(superfatPct = superfatPct.coerceIn(0.0, 20.0))))
        }
    }

    fun updateSoapWaterMode(mode: WaterCalcMode) {
        _uiState.update { cur ->
            recomputeState(cur.copy(soapInput = cur.soapInput.copy(waterMode = mode)))
        }
    }

    fun updateSoapLyeConcentration(concPct: Double) {
        _uiState.update { cur ->
            recomputeState(cur.copy(soapInput = cur.soapInput.copy(lyeConcentrationPct = concPct.coerceIn(15.0, 50.0))))
        }
    }

    fun updateSoapFragrancePct(pct: Double) {
        _uiState.update { cur ->
            recomputeState(cur.copy(soapInput = cur.soapInput.copy(fragrancePctOfOils = pct.coerceIn(0.0, 12.0))))
        }
    }

    fun updateSoapBarCount(count: Int) {
        _uiState.update { cur ->
            recomputeState(cur.copy(soapInput = cur.soapInput.copy(barCount = count.coerceIn(1, 500))))
        }
    }

    fun addOrIncrementOil(spec: SoapOilSpec, deltaGrams: Double = 100.0) {
        _uiState.update { cur ->
            val list = cur.soapInput.oils.toMutableList()
            val idx = list.indexOfFirst { it.oilId == spec.id }
            if (idx >= 0) {
                val existing = list[idx]
                list[idx] = existing.copy(grams = (existing.grams + deltaGrams).coerceIn(1.0, 50_000.0))
            } else {
                list += spec.toLine(deltaGrams)
            }
            recomputeState(cur.copy(soapInput = cur.soapInput.copy(oils = list)))
        }
    }

    fun setOilGrams(oilId: String, grams: Double) {
        _uiState.update { cur ->
            val updated = cur.soapInput.oils.map {
                if (it.oilId == oilId) it.copy(grams = grams.coerceIn(0.0, 50_000.0)) else it
            }
            recomputeState(cur.copy(soapInput = cur.soapInput.copy(oils = updated)))
        }
    }

    fun removeOil(oilId: String) {
        _uiState.update { cur ->
            val remaining = cur.soapInput.oils.filterNot { it.oilId == oilId }
            recomputeState(cur.copy(soapInput = cur.soapInput.copy(oils = remaining)))
        }
    }

    fun selectCandleWax(wax: CandleWaxSpec) {
        _uiState.update { cur ->
            recomputeState(
                cur.copy(
                    batchMode = BatchMode.CANDLE,
                    cureDaysOverride = wax.cureDays,
                    candleInput = cur.candleInput.copy(
                        wax = wax,
                        waxCostPerKg = wax.defaultCostPerKg,
                    ),
                ),
            )
        }
    }

    fun updateCandleVessels(count: Int, fillGrams: Double) {
        _uiState.update { cur ->
            recomputeState(
                cur.copy(
                    candleInput = cur.candleInput.copy(
                        vesselCount = count.coerceIn(1, 500),
                        vesselNetFillGrams = fillGrams.coerceIn(20.0, 5_000.0),
                    ),
                ),
            )
        }
    }

    fun updateCandleFragranceLoad(loadPct: Double) {
        _uiState.update { cur ->
            recomputeState(
                cur.copy(candleInput = cur.candleInput.copy(fragranceLoadPct = loadPct.coerceIn(0.0, 15.0))),
            )
        }
    }

    fun updateCandlePourOffset(offsetC: Int) {
        _uiState.update { cur ->
            recomputeState(
                cur.copy(candleInput = cur.candleInput.copy(pourTempOffsetC = offsetC.coerceIn(-15, 15))),
            )
        }
    }

    fun updateCogsInputs(
        packagingCostPerUnit: Double? = null,
        laborOverhead: Double? = null,
        wholesaleMultiplier: Double? = null,
        retailMultiplier: Double? = null,
        cureDays: Int? = null,
    ) {
        _uiState.update { cur ->
            recomputeState(
                cur.copy(
                    packagingCostPerUnit = packagingCostPerUnit?.coerceIn(0.0, 200.0) ?: cur.packagingCostPerUnit,
                    laborOverheadTotal = laborOverhead?.coerceIn(0.0, 5000.0) ?: cur.laborOverheadTotal,
                    wholesaleMultiplier = wholesaleMultiplier?.coerceIn(1.0, 10.0) ?: cur.wholesaleMultiplier,
                    retailMultiplier = retailMultiplier?.coerceIn(1.0, 15.0) ?: cur.retailMultiplier,
                    cureDaysOverride = cureDays?.coerceIn(0, 365) ?: cur.cureDaysOverride,
                ),
            )
        }
    }

    fun saveCurrentBatch() {
        val snapshot = _uiState.value
        val record = buildCurrentExportRecord(snapshot)
        val entity = SavedBatchEntity(
            id = UUID.randomUUID().toString(),
            title = record.title,
            mode = record.mode.name,
            payloadJson = BatchExportCodec.exportToJson(listOf(record)),
            primarySummary = record.primarySummary,
            totalBatchGrams = record.totalBatchGrams,
            lyeOrWaxGrams = record.lyeOrWaxGrams,
            waterOrFragranceGrams = record.waterOrFragranceGrams,
            superfatOrLoadPct = record.superfatOrLoadPct,
            unitCount = record.unitCount,
            unitCogs = record.unitCogs,
            cureStartEpochMs = System.currentTimeMillis(),
            cureDays = record.cureDays,
            notes = record.notes,
            inciCsv = record.inciIngredients.joinToString(", "),
            updatedAtEpochMs = System.currentTimeMillis(),
            syncDirty = true,
        )
        viewModelScope.launch {
            db.savedBatchDao().upsert(entity)
            CureRackWidget.requestUpdate(getApplication())
            _uiState.update {
                it.copy(statusBanner = "Saved '${entity.title}' to Cure Rack (${entity.cureDays}d cure).")
            }
        }
    }

    fun deleteSavedBatch(id: String) {
        viewModelScope.launch {
            db.savedBatchDao().deleteById(id)
            CureRackWidget.requestUpdate(getApplication())
            _uiState.update { it.copy(statusBanner = "Removed batch from local studio vault.") }
        }
    }

    fun loadSavedBatch(entity: SavedBatchEntity) {
        _uiState.update { cur ->
            val mode = runCatching { BatchMode.valueOf(entity.mode) }.getOrDefault(BatchMode.SOAP)
            cur.copy(
                activeTab = StudioTab.FORMULATE,
                batchTitle = entity.title,
                batchMode = mode,
                batchNotes = entity.notes,
                cureDaysOverride = entity.cureDays,
                statusBanner = "Loaded '${entity.title}' into active ledger.",
            )
        }
    }

    fun exportCsvPayload(): String {
        val records = allExportRecords()
        return BatchExportCodec.exportToCsv(records)
    }

    fun exportJsonPayload(): String = BatchExportCodec.exportToJson(allExportRecords())

    fun exportBenchCardText(): String = BatchExportCodec.formatBenchRecipeCard(buildCurrentExportRecord(_uiState.value))

    fun importJsonPayload(rawJson: String) {
        when (val parsed = BatchExportCodec.importFromJson(rawJson)) {
            is ImportResult.Failure -> {
                _uiState.update { it.copy(statusBanner = parsed.reason) }
            }
            is ImportResult.Success -> {
                val now = System.currentTimeMillis()
                val entities = parsed.batches.map { rec ->
                    SavedBatchEntity(
                        id = rec.id.ifBlank { UUID.randomUUID().toString() },
                        title = rec.title,
                        mode = rec.mode.name,
                        payloadJson = BatchExportCodec.exportToJson(listOf(rec)),
                        primarySummary = rec.primarySummary,
                        totalBatchGrams = rec.totalBatchGrams,
                        lyeOrWaxGrams = rec.lyeOrWaxGrams,
                        waterOrFragranceGrams = rec.waterOrFragranceGrams,
                        superfatOrLoadPct = rec.superfatOrLoadPct,
                        unitCount = rec.unitCount,
                        unitCogs = rec.unitCogs,
                        cureStartEpochMs = now,
                        cureDays = rec.cureDays,
                        notes = rec.notes,
                        inciCsv = rec.inciIngredients.joinToString(", "),
                        updatedAtEpochMs = now,
                        syncDirty = true,
                    )
                }
                viewModelScope.launch {
                    db.savedBatchDao().upsertAll(entities)
                    CureRackWidget.requestUpdate(getApplication())
                    _uiState.update {
                        it.copy(statusBanner = "Imported ${entities.size} formula record(s) cleanly.")
                    }
                }
            }
        }
    }

    fun generateBrandedPdfSheet(onPdfReady: (File) -> Unit) {
        val state = _uiState.value
        if (state.entitlement.tier != AppTier.PRO) {
            _uiState.update {
                it.copy(
                    activeTab = StudioTab.ATELIER_PRO,
                    statusBanner = "Branded Studio PDF & INCI label export requires Atelier Pro.",
                )
            }
            return
        }
        viewModelScope.launch {
            val file = pdfExporter.generateBatchSheetPdf(
                studioName = state.preferences.studioName,
                record = buildCurrentExportRecord(state),
            )
            _uiState.update {
                it.copy(
                    lastExportedPdf = file,
                    statusBanner = "Generated PDF sheet: ${file.name}",
                )
            }
            onPdfReady(file)
        }
    }

    fun updateSdsInputText(text: String) {
        _uiState.update { it.copy(sdsInputText = text.take(4000)) }
    }

    fun parseSupplierSdsSheet(imageUri: Uri? = null) {
        val state = _uiState.value
        if (state.entitlement.tier != AppTier.PRO) {
            _uiState.update {
                it.copy(
                    activeTab = StudioTab.ATELIER_PRO,
                    statusBanner = "Gemini 2.5 Flash SDS/IFRA Scanner is an Atelier Pro feature.",
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isParsingAi = true) }
            val result = ifraParser.parseSupplierSheet(state.sdsInputText, imageUri)
            db.aiParseHistoryDao().upsert(
                AiParseHistoryEntity(
                    id = UUID.randomUUID().toString(),
                    supplierOrFragranceName = result.supplierOrFragranceName,
                    ifraCategory5aMaxPct = result.ifraCategory5aMaxPct,
                    candleMaxPct = result.candleMaxPct,
                    flashPointC = result.flashPointC,
                    costPerGram = result.costPerGram,
                    notes = result.notes,
                    sourceLabel = result.sourceLabel,
                    createdAtEpochMs = System.currentTimeMillis(),
                ),
            )
            _uiState.update { cur ->
                val updatedCandle = cur.candleInput.copy(
                    ifraMaxSkinSafePct = result.candleMaxPct,
                    fragranceCostPerKg = result.costPerGram * 1000.0,
                )
                recomputeState(
                    cur.copy(
                        isParsingAi = false,
                        lastAiParse = result,
                        candleInput = updatedCandle,
                        statusBanner = "${result.sourceLabel}: ${result.supplierOrFragranceName} " +
                            "(Soap ${result.ifraCategory5aMaxPct}%, Candle ${result.candleMaxPct}%)",
                    ),
                )
            }
        }
    }

    fun addCustomMaterial(
        name: String,
        kind: String,
        inciOrFamily: String,
        sapOrMaxFo: Double,
        costPerKg: Double,
    ) {
        if (_uiState.value.entitlement.tier != AppTier.PRO) {
            _uiState.update { it.copy(activeTab = StudioTab.ATELIER_PRO) }
            return
        }
        viewModelScope.launch {
            db.customMaterialDao().upsert(
                CustomMaterialEntity(
                    id = UUID.randomUUID().toString(),
                    name = name.trim().take(80).ifBlank { "Custom Studio Material" },
                    kind = kind,
                    inciOrFamily = inciOrFamily.trim().take(120),
                    sapOrMaxFo = sapOrMaxFo,
                    costPerKg = costPerKg,
                    ifraMaxPct = 10.0,
                    flashPointC = 95,
                    supplierName = "Studio Custom",
                    updatedAtEpochMs = System.currentTimeMillis(),
                ),
            )
            _uiState.update { it.copy(statusBanner = "Saved custom material '$name'.") }
        }
    }

    fun setMassUnit(unit: MassUnit) {
        viewModelScope.launch { prefsStore.setMassUnit(unit) }
    }

    fun setTempUnit(unit: TempUnit) {
        viewModelScope.launch { prefsStore.setTempUnit(unit) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setDynamicColor(enabled) }
    }

    fun setStudioName(name: String) {
        viewModelScope.launch { prefsStore.setStudioName(name) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        billingRepo.setDebugProPreview(enabled)
    }

    fun launchProPurchase(activity: Activity, productId: String) {
        billingRepo.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billingRepo.restorePurchases()
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            val res = cloudSyncService.signInWithGoogle(activity)
            if (res.isSuccess) {
                _uiState.update { it.copy(statusBanner = "Google account linked for studio backup.") }
            }
        }
    }

    fun signOutGoogle() {
        cloudSyncService.signOut()
    }

    fun syncCloudNow() {
        val state = _uiState.value
        if (state.entitlement.tier != AppTier.PRO) {
            _uiState.update {
                it.copy(
                    activeTab = StudioTab.ATELIER_PRO,
                    statusBanner = "Cloud Firestore multi-device backup requires Atelier Pro.",
                )
            }
            return
        }
        viewModelScope.launch {
            val res = cloudSyncService.pushBatchesAndPreferences(state.savedBatches, state.preferences)
            if (res.isSuccess) {
                val ids = state.savedBatches.map { it.id }
                if (ids.isNotEmpty()) db.savedBatchDao().markSynced(ids)
                prefsStore.setLastSyncedEpochMs(System.currentTimeMillis())
            }
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    private fun recomputeState(next: SaponiUiState): SaponiUiState {
        val soapResult = FormulationEngine.calculateSoapBatch(next.soapInput)
        val candleResult = FormulationEngine.calculateCandleBatch(next.candleInput)
        val ingredientCost = if (next.batchMode == BatchMode.SOAP) {
            soapResult.oilIngredientCost
        } else {
            candleResult.ingredientCost
        }
        val unitCount = if (next.batchMode == BatchMode.SOAP) {
            next.soapInput.barCount
        } else {
            next.candleInput.vesselCount
        }
        val cogsResult = FormulationEngine.calculateBatchCogs(
            BatchCostInput(
                ingredientCost = ingredientCost,
                packagingCostPerUnit = next.packagingCostPerUnit,
                laborAndOverheadTotal = next.laborOverheadTotal,
                unitCount = unitCount,
                wholesaleMarkupMultiplier = next.wholesaleMultiplier,
                retailMarkupMultiplier = next.retailMultiplier,
            ),
        )
        return next.copy(
            soapResult = soapResult,
            candleResult = candleResult,
            cogsResult = cogsResult,
        )
    }

    private fun buildCurrentExportRecord(state: SaponiUiState): ExportedBatchRecord {
        return if (state.batchMode == BatchMode.SOAP) {
            val r = state.soapResult
            ExportedBatchRecord(
                id = "current-soap",
                title = state.batchTitle,
                mode = BatchMode.SOAP,
                primarySummary = "${state.soapInput.oils.size} oils · ${state.soapInput.lyeType.name} ${state.soapInput.superfatPct}% SF",
                totalBatchGrams = r.totalBatchGrams,
                lyeOrWaxGrams = r.totalLyeGrams,
                waterOrFragranceGrams = r.waterGrams,
                superfatOrLoadPct = state.soapInput.superfatPct,
                unitCount = state.soapInput.barCount,
                unitCogs = state.cogsResult.costPerUnit,
                cureDays = state.cureDaysOverride,
                notes = state.batchNotes,
                inciIngredients = r.inciDescending,
            )
        } else {
            val r = state.candleResult
            ExportedBatchRecord(
                id = "current-candle",
                title = state.batchTitle,
                mode = BatchMode.CANDLE,
                primarySummary = "${state.candleInput.wax.name} · ${state.candleInput.fragranceLoadPct}% FO",
                totalBatchGrams = r.totalFillGrams,
                lyeOrWaxGrams = r.netWaxGrams,
                waterOrFragranceGrams = r.fragranceOilGrams,
                superfatOrLoadPct = state.candleInput.fragranceLoadPct,
                unitCount = state.candleInput.vesselCount,
                unitCogs = state.cogsResult.costPerUnit,
                cureDays = state.cureDaysOverride,
                notes = state.batchNotes,
                inciIngredients = listOf(state.candleInput.wax.name, "Parfum (Fragrance)"),
            )
        }
    }

    private fun allExportRecords(): List<ExportedBatchRecord> {
        val state = _uiState.value
        val saved = state.savedBatches.map { b ->
            ExportedBatchRecord(
                id = b.id,
                title = b.title,
                mode = runCatching { BatchMode.valueOf(b.mode) }.getOrDefault(BatchMode.SOAP),
                primarySummary = b.primarySummary,
                totalBatchGrams = b.totalBatchGrams,
                lyeOrWaxGrams = b.lyeOrWaxGrams,
                waterOrFragranceGrams = b.waterOrFragranceGrams,
                superfatOrLoadPct = b.superfatOrLoadPct,
                unitCount = b.unitCount,
                unitCogs = b.unitCogs,
                cureDays = b.cureDays,
                notes = b.notes,
                inciIngredients = b.inciCsv.split(",").map { it.trim() }.filter { it.isNotBlank() },
            )
        }
        return if (saved.isEmpty()) listOf(buildCurrentExportRecord(state)) else saved
    }
}
