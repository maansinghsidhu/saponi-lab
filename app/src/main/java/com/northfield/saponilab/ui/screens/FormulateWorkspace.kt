package com.northfield.saponilab.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.saponilab.domain.catalog.OilCatalog
import com.northfield.saponilab.domain.catalog.WaxCatalog
import com.northfield.saponilab.domain.engine.FormulationEngine
import com.northfield.saponilab.domain.model.BatchMode
import com.northfield.saponilab.domain.model.LyeType
import com.northfield.saponilab.domain.model.SafetyFlag
import com.northfield.saponilab.domain.model.SafetySeverity
import com.northfield.saponilab.domain.model.WaterCalcMode
import com.northfield.saponilab.ui.components.FormulationRadarCanvasDeck
import com.northfield.saponilab.ui.state.SaponiUiState
import com.northfield.saponilab.ui.state.SaponiViewModel
import com.northfield.saponilab.ui.theme.SaponiNumericLarge
import com.northfield.saponilab.ui.theme.SaponiNumericMedium
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormulateWorkspace(
    state: SaponiUiState,
    viewModel: SaponiViewModel,
    showInlineGaugeDeck: Boolean,
    onShareBenchCard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showOilPicker by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth(),
        ) {
            SegmentedButton(
                selected = state.batchMode == BatchMode.SOAP,
                onClick = { viewModel.setBatchMode(BatchMode.SOAP) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("mode_soap"),
            ) {
                Text("Soap Lye")
            }
            SegmentedButton(
                selected = state.batchMode == BatchMode.CANDLE,
                onClick = { viewModel.setBatchMode(BatchMode.CANDLE) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("mode_candle"),
            ) {
                Text("Candle Pour")
            }
        }

        OutlinedTextField(
            value = state.batchTitle,
            onValueChange = viewModel::updateBatchTitle,
            label = { Text("Formula Name") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_batch_title"),
        )

        if (state.batchMode == BatchMode.SOAP) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = false,
                    onClick = { viewModel.applySoapPreset("bastille") },
                    label = { Text("Bastille 50/22") },
                )
                FilterChip(
                    selected = false,
                    onClick = { viewModel.applySoapPreset("triple_butter") },
                    label = { Text("Triple Butter") },
                )
                FilterChip(
                    selected = false,
                    onClick = { viewModel.applySoapPreset("liquid_koh") },
                    label = { Text("Liquid KOH") },
                )
                FilterChip(
                    selected = false,
                    onClick = { viewModel.applySoapPreset("hybrid_shave") },
                    label = { Text("Dual-Lye Shave") },
                )
            }
        }

        LiveChemistrySummaryCard(state = state)

        if (showInlineGaugeDeck) {
            FormulationRadarCanvasDeck(
                mode = state.batchMode,
                soapProfile = state.soapResult.profile,
                candleProfile = state.candleResult.profile,
                superfatPct = state.soapInput.superfatPct,
                lyeConcentrationPct = state.soapInput.lyeConcentrationPct,
                fragranceLoadPct = state.candleInput.fragranceLoadPct,
                waxMaxFragrancePct = state.candleInput.wax.maxFragrancePct,
                pourTempOffsetC = state.candleInput.pourTempOffsetC,
                onSuperfatChange = viewModel::updateSoapSuperfat,
                onLyeConcChange = viewModel::updateSoapLyeConcentration,
                onFragranceLoadChange = viewModel::updateCandleFragranceLoad,
                onPourTempOffsetChange = viewModel::updateCandlePourOffset,
            )
        }

        if (state.batchMode == BatchMode.SOAP) {
            SoapLedgerSection(
                state = state,
                viewModel = viewModel,
                onOpenOilPicker = { showOilPicker = true },
            )
        } else {
            CandleLedgerSection(state = state, viewModel = viewModel)
        }

        SafetyFlagsCard(
            flags = if (state.batchMode == BatchMode.SOAP) {
                state.soapResult.safetyFlags
            } else {
                state.candleResult.safetyFlags
            },
        )

        OutlinedTextField(
            value = state.batchNotes,
            onValueChange = viewModel::updateBatchNotes,
            label = { Text("Bench Notes & Cure Conditions") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth(),
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = viewModel::saveCurrentBatch,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_batch"),
            ) {
                Icon(Icons.Outlined.BookmarkAdd, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Save to Cure Rack")
            }
            OutlinedButton(
                onClick = onShareBenchCard,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_share_card"),
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Share Bench Card")
            }
        }
    }

    if (showOilPicker) {
        OilCatalogPickerDialog(
            onDismiss = { showOilPicker = false },
            onSelectOil = { oilId ->
                OilCatalog.findById(oilId)?.let { viewModel.addOrIncrementOil(it, 100.0) }
                showOilPicker = false
            },
        )
    }
}

@Composable
fun LiveChemistrySummaryCard(
    state: SaponiUiState,
    modifier: Modifier = Modifier,
) {
    val massUnit = state.preferences.massUnit
    val tempUnit = state.preferences.tempUnit

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (state.batchMode == BatchMode.SOAP) {
                val r = state.soapResult
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    MetricReadout(
                        label = if (state.soapInput.lyeType == LyeType.KOH) "KOH (90%)" else "NaOH Lye",
                        value = if (state.soapInput.lyeType == LyeType.KOH) {
                            FormulationEngine.formatMass(r.kohGrams, massUnit)
                        } else {
                            FormulationEngine.formatMass(r.naohGrams, massUnit)
                        },
                        testTag = "metric_primary_lye",
                        modifier = Modifier.weight(1f),
                    )
                    MetricReadout(
                        label = "Water / Liquid",
                        value = FormulationEngine.formatMass(r.waterGrams, massUnit),
                        testTag = "metric_water",
                        modifier = Modifier.weight(1f),
                    )
                    MetricReadout(
                        label = "Total Batch",
                        value = FormulationEngine.formatMass(r.totalBatchGrams, massUnit),
                        testTag = "metric_total_batch",
                        modifier = Modifier.weight(1f),
                    )
                }
                if (state.soapInput.lyeType == LyeType.HYBRID) {
                    val naohStr = FormulationEngine.formatMass(r.naohGrams, massUnit)
                    val kohStr = FormulationEngine.formatMass(r.kohGrams, massUnit)
                    Text(
                        text = "Dual-Lye Split: NaOH $naohStr + KOH $kohStr",
                        style = SaponiNumericMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                val oilsStr = FormulationEngine.formatMass(r.totalOilGrams, massUnit)
                val foStr = FormulationEngine.formatMass(r.fragranceGrams, massUnit)
                val barStr = FormulationEngine.formatMass(r.barWeightGrams, massUnit)
                Text(
                    text = "Oils $oilsStr · FO $foStr · ${state.soapInput.barCount} bars ($barStr/bar)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            } else {
                val r = state.candleResult
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    MetricReadout(
                        label = "Net Wax",
                        value = FormulationEngine.formatMass(r.netWaxGrams, massUnit),
                        testTag = "metric_net_wax",
                        modifier = Modifier.weight(1f),
                    )
                    MetricReadout(
                        label = "Fragrance Oil",
                        value = FormulationEngine.formatMass(r.fragranceOilGrams, massUnit),
                        testTag = "metric_fragrance_oil",
                        modifier = Modifier.weight(1f),
                    )
                    MetricReadout(
                        label = "Total Pour",
                        value = FormulationEngine.formatMass(r.totalFillGrams, massUnit),
                        testTag = "metric_total_pour",
                        modifier = Modifier.weight(1f),
                    )
                }
                val heatStr = FormulationEngine.formatTemp(r.heatToTempC, tempUnit)
                val addFoStr = FormulationEngine.formatTemp(r.addFragranceTempC, tempUnit)
                val pourStr = FormulationEngine.formatTemp(r.recommendedPourTempC, tempUnit)
                Text(
                    text = "Heat $heatStr · Add FO $addFoStr · Pour $pourStr · Cure ${r.recommendedCureDays}d",
                    style = SaponiNumericMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun MetricReadout(
    label: String,
    value: String,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(end = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
        )
        Text(
            text = value,
            style = SaponiNumericLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SoapLedgerSection(
    state: SaponiUiState,
    viewModel: SaponiViewModel,
    onOpenOilPicker: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Oils & Butters (${state.soapInput.oils.size})", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${OilCatalog.allOils.size} verified fatty-acid specs offline",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = onOpenOilPicker,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_add_oil"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Add Oil")
                }
            }

            val totalOils = state.soapResult.totalOilGrams.coerceAtLeast(1.0)
            state.soapInput.oils.forEach { oil ->
                val pct = ((oil.grams / totalOils) * 100.0).roundToInt()
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(oil.oilName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${oil.grams.roundToInt()} g ($pct%) · SAP ${oil.naohSap}",
                            style = SaponiNumericMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.setOilGrams(oil.oilId, (oil.grams - 50.0).coerceAtLeast(10.0)) },
                            modifier = Modifier.testTag("btn_dec_oil_${oil.oilId}"),
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = "Decrease ${oil.oilName} by 50g")
                        }
                        IconButton(
                            onClick = { viewModel.setOilGrams(oil.oilId, oil.grams + 50.0) },
                            modifier = Modifier.testTag("btn_inc_oil_${oil.oilId}"),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = "Increase ${oil.oilName} by 50g")
                        }
                        IconButton(
                            onClick = { viewModel.removeOil(oil.oilId) },
                            modifier = Modifier.testTag("btn_remove_oil_${oil.oilId}"),
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove ${oil.oilName}")
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text("Lye & Liquid Strategy", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LyeType.entries.forEach { lye ->
                    FilterChip(
                        selected = state.soapInput.lyeType == lye,
                        onClick = { viewModel.updateSoapLyeType(lye) },
                        label = {
                            Text(
                                when (lye) {
                                    LyeType.NAOH -> "NaOH Bar"
                                    LyeType.KOH -> "KOH Liquid"
                                    LyeType.HYBRID -> "Dual NaOH/KOH"
                                },
                            )
                        },
                        modifier = Modifier.testTag("chip_lye_${lye.name.lowercase()}"),
                    )
                }
                FilterChip(
                    selected = state.soapInput.waterMode == WaterCalcMode.LYE_CONCENTRATION,
                    onClick = {
                        val next = if (state.soapInput.waterMode == WaterCalcMode.LYE_CONCENTRATION) {
                            WaterCalcMode.WATER_PERCENT_OF_OILS
                        } else {
                            WaterCalcMode.LYE_CONCENTRATION
                        }
                        viewModel.updateSoapWaterMode(next)
                    },
                    label = {
                        Text(
                            if (state.soapInput.waterMode == WaterCalcMode.LYE_CONCENTRATION) {
                                "Water: Lye Conc"
                            } else {
                                "Water: % of Oils"
                            },
                        )
                    },
                )
            }

            if (state.soapInput.lyeType == LyeType.HYBRID) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val naohPct = state.soapInput.naohSharePct.roundToInt()
                    Text(
                        text = "NaOH Share: $naohPct% / KOH ${100 - naohPct}%",
                        modifier = Modifier.weight(1f),
                    )
                    Row {
                        IconButton(onClick = { viewModel.updateSoapNaohShare(state.soapInput.naohSharePct - 10.0) }) {
                            Icon(Icons.Outlined.Remove, contentDescription = "Decrease NaOH share")
                        }
                        IconButton(onClick = { viewModel.updateSoapNaohShare(state.soapInput.naohSharePct + 10.0) }) {
                            Icon(Icons.Outlined.Add, contentDescription = "Increase NaOH share")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Bars: ${state.soapInput.barCount} · Fragrance: ${state.soapInput.fragrancePctOfOils}%",
                    style = SaponiNumericMedium,
                    modifier = Modifier.weight(1f),
                )
                Row {
                    IconButton(onClick = { viewModel.updateSoapBarCount(state.soapInput.barCount - 1) }) {
                        Icon(Icons.Outlined.Remove, contentDescription = "Decrease bar count")
                    }
                    IconButton(onClick = { viewModel.updateSoapBarCount(state.soapInput.barCount + 1) }) {
                        Icon(Icons.Outlined.Add, contentDescription = "Increase bar count")
                    }
                }
            }

            if (state.soapResult.inciDescending.isNotEmpty()) {
                Text(
                    text = "INCI: ${state.soapResult.inciDescending.joinToString(", ")}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CandleLedgerSection(
    state: SaponiUiState,
    viewModel: SaponiViewModel,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Wax Family & Pour Specs", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                WaxCatalog.allWaxes.forEach { wax ->
                    FilterChip(
                        selected = state.candleInput.wax.id == wax.id,
                        onClick = { viewModel.selectCandleWax(wax) },
                        label = { Text(wax.name) },
                        modifier = Modifier.testTag("chip_wax_${wax.id}"),
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Vessels in Batch", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${state.candleInput.vesselCount} jars × ${state.candleInput.vesselNetFillGrams.roundToInt()} g net fill",
                        style = SaponiNumericMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row {
                    IconButton(
                        onClick = {
                            viewModel.updateCandleVessels(
                                state.candleInput.vesselCount - 1,
                                state.candleInput.vesselNetFillGrams,
                            )
                        },
                        modifier = Modifier.testTag("btn_dec_vessels"),
                    ) {
                        Icon(Icons.Outlined.Remove, contentDescription = "Decrease vessel count")
                    }
                    IconButton(
                        onClick = {
                            viewModel.updateCandleVessels(
                                state.candleInput.vesselCount + 1,
                                state.candleInput.vesselNetFillGrams,
                            )
                        },
                        modifier = Modifier.testTag("btn_inc_vessels"),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Increase vessel count")
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Per-Vessel Net Fill", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Wax ${state.candleResult.waxPerVesselGrams} g + FO ${state.candleResult.fragrancePerVesselGrams} g / jar",
                        style = SaponiNumericMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row {
                    IconButton(
                        onClick = {
                            viewModel.updateCandleVessels(
                                state.candleInput.vesselCount,
                                state.candleInput.vesselNetFillGrams - 20.0,
                            )
                        },
                    ) {
                        Icon(Icons.Outlined.Remove, contentDescription = "Decrease jar fill by 20g")
                    }
                    IconButton(
                        onClick = {
                            viewModel.updateCandleVessels(
                                state.candleInput.vesselCount,
                                state.candleInput.vesselNetFillGrams + 20.0,
                            )
                        },
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Increase jar fill by 20g")
                    }
                }
            }
        }
    }
}

@Composable
fun SafetyFlagsCard(
    flags: List<SafetyFlag>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        flags.forEach { flag ->
            val container = when (flag.severity) {
                SafetySeverity.OK -> MaterialTheme.colorScheme.tertiaryContainer
                SafetySeverity.CAUTION -> MaterialTheme.colorScheme.secondaryContainer
                SafetySeverity.ALERT -> MaterialTheme.colorScheme.errorContainer
            }
            val contentColor = when (flag.severity) {
                SafetySeverity.OK -> MaterialTheme.colorScheme.onTertiaryContainer
                SafetySeverity.CAUTION -> MaterialTheme.colorScheme.onSecondaryContainer
                SafetySeverity.ALERT -> MaterialTheme.colorScheme.onErrorContainer
            }
            val icon = when (flag.severity) {
                SafetySeverity.OK -> Icons.Outlined.CheckCircle
                SafetySeverity.CAUTION -> Icons.Outlined.Info
                SafetySeverity.ALERT -> Icons.Outlined.WarningAmber
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = container,
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(icon, contentDescription = null, tint = contentColor)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(flag.title, style = MaterialTheme.typography.titleSmall, color = contentColor)
                        Text(flag.detail, style = MaterialTheme.typography.bodyMedium, color = contentColor)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun OilCatalogPickerDialog(
    onDismiss: () -> Unit,
    onSelectOil: (String) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            OilCatalog.allOils
        } else {
            OilCatalog.allOils.filter {
                it.name.lowercase().contains(q) ||
                    it.inciName.lowercase().contains(q) ||
                    it.category.lowercase().contains(q)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text("Add Oil / Butter (${OilCatalog.allOils.size})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search name, INCI, or category") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_oil_search"),
                )
                LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                    items(filtered, key = { it.id }) { spec ->
                        Surface(
                            onClick = { onSelectOil(spec.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .testTag("pick_oil_${spec.id}"),
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(spec.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${spec.inciName} · SAP ${spec.naohSap} · INS ${spec.ins}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}
