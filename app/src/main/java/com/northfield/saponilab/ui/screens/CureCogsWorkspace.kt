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
import androidx.compose.ui.unit.dp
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
                Text("Batch COGS & Margin Pricing", style = MaterialTheme.typography.titleMedium)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    CogsReadout(
                        label = "Unit COGS",
                        value = "$currency${state.cogsResult.costPerUnit}",
                        testTag = "cogs_unit_cost",
                        modifier = Modifier.weight(1f),
                    )
                    CogsReadout(
                        label = "Wholesale",
                        value = "$currency${state.cogsResult.suggestedWholesalePrice}",
                        testTag = "cogs_wholesale",
                        modifier = Modifier.weight(1f),
                    )
                    CogsReadout(
                        label = "Retail (${state.cogsResult.retailGrossMarginPct}%)",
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
                        "Packaging/Unit: $currency${state.packagingCostPerUnit}",
                        style = SaponiNumericMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Row {
                        IconButton(
                            onClick = { viewModel.updateCogsInputs(packagingCostPerUnit = state.packagingCostPerUnit - 0.25) },
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = "Decrease packaging cost")
                        }
                        IconButton(
                            onClick = { viewModel.updateCogsInputs(packagingCostPerUnit = state.packagingCostPerUnit + 0.25) },
                            modifier = Modifier.testTag("btn_inc_packaging"),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = "Increase packaging cost")
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Studio Labor & Overhead: $currency${state.laborOverheadTotal}",
                        style = SaponiNumericMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Row {
                        IconButton(
                            onClick = { viewModel.updateCogsInputs(laborOverhead = state.laborOverheadTotal - 2.0) },
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = "Decrease labor cost")
                        }
                        IconButton(
                            onClick = { viewModel.updateCogsInputs(laborOverhead = state.laborOverheadTotal + 2.0) },
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = "Increase labor cost")
                        }
                    }
                }

                Text(
                    "Retail Markup: ${state.retailMultiplier}x  ·  Batch Profit: $currency${state.cogsResult.retailProfitPerBatch}",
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
                    Text("Cure Rack Countdown (${state.savedBatches.size})", style = MaterialTheme.typography.titleMedium)
                    Button(
                        onClick = viewModel::saveCurrentBatch,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("Log Batch")
                    }
                }

                if (state.savedBatches.isEmpty()) {
                    Text(
                        text = "No saved batches on the cure rack yet. Save your active formula to start " +
                            "a soap or candle cure countdown and update the Home Screen Widget.",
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
                                        val summary = "${batch.mode} · Ready $readyDate ($daysLeft d left) · " +
                                            "$currency${batch.unitCogs}/unit"
                                        Text(
                                            text = summary,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = { batchPendingDeleteId = batch.id }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete ${batch.title}")
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { viewModel.loadSavedBatch(batch) }) {
                                        Text("Open in Ledger")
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
                    Text("Multi-Batch Cost Comparison", style = MaterialTheme.typography.titleMedium)
                    if (state.entitlement.tier != AppTier.PRO) {
                        Icon(Icons.Outlined.Lock, contentDescription = "Pro feature")
                    }
                }

                if (state.entitlement.tier != AppTier.PRO) {
                    Text(
                        text = "Unlock Atelier Pro to compare unit COGS, wholesale profit, and cure " +
                            "turnover across all saved soap and candle batches side by side.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = { viewModel.selectTab(StudioTab.ATELIER_PRO) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("Explore Atelier Pro")
                    }
                } else if (state.savedBatches.isEmpty()) {
                    Text(
                        text = "Save two or more batches to compare unit COGS and batch yield.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    state.savedBatches.take(6).forEach { b ->
                        val marginLabel = if (b.mode == BatchMode.CANDLE.name) "Candle" else "Soap"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("${b.title} ($marginLabel)", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Text(
                                "$currency${b.unitCogs}/u · ${b.unitCount}u",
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
            title = { Text("Remove Saved Batch?") },
            text = { Text("Delete '${target.title}' from the local cure rack? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSavedBatch(target.id)
                        batchPendingDeleteId = null
                    },
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { batchPendingDeleteId = null }) {
                    Text("Cancel")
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
