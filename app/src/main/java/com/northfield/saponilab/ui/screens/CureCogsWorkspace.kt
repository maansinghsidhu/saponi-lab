package com.northfield.saponilab.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.saponilab.R
import com.northfield.saponilab.domain.model.AppTier
import com.northfield.saponilab.domain.model.BatchMode
import com.northfield.saponilab.ui.state.SaponiUiState
import com.northfield.saponilab.ui.state.SaponiViewModel
import com.northfield.saponilab.ui.state.StudioTab
import com.northfield.saponilab.ui.theme.SaponiNumericLarge
import com.northfield.saponilab.ui.theme.SaponiNumericMedium
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

@Composable
fun CureCogsWorkspace(
    state: SaponiUiState,
    viewModel: SaponiViewModel,
    modifier: Modifier = Modifier,
) {
    var batchPendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    val batchPendingDelete = state.savedBatches.firstOrNull { it.id == batchPendingDeleteId }
    val currency = state.preferences.currencySymbol

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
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
                Text(stringResource(R.string.cogs_section_title), style = MaterialTheme.typography.titleMedium)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    CogsReadout(
                        label = stringResource(R.string.cogs_label_unit),
                        value = "$currency${state.cogsResult.costPerUnit}",
                        testTag = "cogs_unit_cost",
                        modifier = Modifier.weight(1f),
                    )
                    CogsReadout(
                        label = stringResource(R.string.cogs_label_wholesale),
                        value = "$currency${state.cogsResult.suggestedWholesalePrice}",
                        testTag = "cogs_wholesale",
                        modifier = Modifier.weight(1f),
                    )
                    CogsReadout(
                        label = stringResource(
                            R.string.cogs_label_retail_fmt,
                            state.cogsResult.retailGrossMarginPct.toString(),
                        ),
                        value = "$currency${state.cogsResult.suggestedRetailPrice}",
                        testTag = "cogs_retail",
                        modifier = Modifier.weight(1f),
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(
                            R.string.cogs_packaging_per_unit_fmt,
                            currency,
                            state.packagingCostPerUnit.toString(),
                        ),
                        style = SaponiNumericMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Row {
                        IconButton(
                            onClick = { viewModel.updateCogsInputs(packagingCostPerUnit = state.packagingCostPerUnit - 0.25) },
                        ) {
                            Icon(
                                Icons.Outlined.Remove,
                                contentDescription = stringResource(R.string.cd_decrease_packaging),
                            )
                        }
                        IconButton(
                            onClick = { viewModel.updateCogsInputs(packagingCostPerUnit = state.packagingCostPerUnit + 0.25) },
                            modifier = Modifier.testTag("btn_inc_packaging"),
                        ) {
                            Icon(
                                Icons.Outlined.Add,
                                contentDescription = stringResource(R.string.cd_increase_packaging),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(
                            R.string.cogs_labor_overhead_fmt,
                            currency,
                            state.laborOverheadTotal.toString(),
                        ),
                        style = SaponiNumericMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Row {
                        IconButton(
                            onClick = { viewModel.updateCogsInputs(laborOverhead = state.laborOverheadTotal - 2.0) },
                        ) {
                            Icon(
                                Icons.Outlined.Remove,
                                contentDescription = stringResource(R.string.cd_decrease_labor),
                            )
                        }
                        IconButton(
                            onClick = { viewModel.updateCogsInputs(laborOverhead = state.laborOverheadTotal + 2.0) },
                        ) {
                            Icon(
                                Icons.Outlined.Add,
                                contentDescription = stringResource(R.string.cd_increase_labor),
                            )
                        }
                    }
                }

                Text(
                    stringResource(
                        R.string.cogs_markup_profit_fmt,
                        state.retailMultiplier.toString(),
                        currency,
                        state.cogsResult.retailProfitPerBatch.toString(),
                    ),
                    style = SaponiNumericMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Slider(
                    value = state.retailMultiplier.toFloat(),
                    onValueChange = { viewModel.updateCogsInputs(retailMultiplier = (it * 2f).toInt() / 2.0) },
                    valueRange = 1.5f..8.0f,
                )
            }
        }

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
                    Text(
                        stringResource(R.string.cure_rack_title_fmt, state.savedBatches.size),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Button(
                        onClick = viewModel::saveCurrentBatch,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.btn_log_batch))
                    }
                }

                if (state.savedBatches.isEmpty()) {
                    Text(
                        text = stringResource(R.string.cure_rack_empty_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    val now = System.currentTimeMillis()
                    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.US) }
                    state.savedBatches.forEach { batch ->
                        val cureMs = batch.cureDays.coerceAtLeast(1) * 86_400_000L
                        val elapsedMs = (now - batch.cureStartEpochMs).coerceAtLeast(0L)
                        val progress = (elapsedMs.toFloat() / cureMs.toFloat()).coerceIn(0f, 1f)
                        val daysLeft = ceil(((cureMs - elapsedMs).coerceAtLeast(0L)) / 86_400_000.0).toInt()
                        val readyDate = dateFormat.format(Date(batch.cureStartEpochMs + cureMs))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(batch.title, style = MaterialTheme.typography.titleSmall)
                                        val summary = stringResource(
                                            R.string.cure_batch_summary_fmt,
                                            batch.mode,
                                            readyDate,
                                            daysLeft,
                                            currency,
                                            batch.unitCogs.toString(),
                                        )
                                        Text(
                                            text = summary,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = { batchPendingDeleteId = batch.id }) {
                                        Icon(
                                            Icons.Outlined.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_delete_batch_fmt, batch.title),
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { viewModel.loadSavedBatch(batch) }) {
                                        Text(stringResource(R.string.btn_open_in_ledger))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.cogs_multi_batch_title), style = MaterialTheme.typography.titleMedium)
                    if (state.entitlement.tier != AppTier.PRO) {
                        Icon(Icons.Outlined.Lock, contentDescription = stringResource(R.string.cd_pro_feature))
                    }
                }

                if (state.entitlement.tier != AppTier.PRO) {
                    Text(
                        text = stringResource(R.string.cogs_multi_batch_upsell),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = { viewModel.selectTab(StudioTab.ATELIER_PRO) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.btn_explore_atelier_pro))
                    }
                } else if (state.savedBatches.isEmpty()) {
                    Text(
                        text = stringResource(R.string.cogs_multi_batch_empty),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    state.savedBatches.take(6).forEach { b ->
                        val marginLabel = stringResource(
                            if (b.mode == BatchMode.CANDLE.name) R.string.mode_label_candle else R.string.mode_label_soap,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                "${b.title} ($marginLabel)",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                stringResource(R.string.cogs_compare_unit_fmt, currency, b.unitCogs.toString(), b.unitCount),
                                style = SaponiNumericMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }

    batchPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { batchPendingDeleteId = null },
            title = { Text(stringResource(R.string.dialog_remove_batch_title)) },
            text = { Text(stringResource(R.string.dialog_remove_batch_body_fmt, target.title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSavedBatch(target.id)
                        batchPendingDeleteId = null
                    },
                ) {
                    Text(stringResource(R.string.btn_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { batchPendingDeleteId = null }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }
}

@Composable
private fun CogsReadout(
    label: String,
    value: String,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(end = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = SaponiNumericLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag(testTag),
        )
    }
}
