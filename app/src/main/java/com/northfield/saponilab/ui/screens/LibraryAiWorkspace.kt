package com.northfield.saponilab.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ImageSearch
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.TableView
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.northfield.saponilab.domain.model.AppTier
import com.northfield.saponilab.ui.state.SaponiUiState
import com.northfield.saponilab.ui.state.SaponiViewModel
import com.northfield.saponilab.ui.state.StudioTab
import com.northfield.saponilab.ui.theme.SaponiNumericMedium
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryAiWorkspace(
    state: SaponiUiState,
    viewModel: SaponiViewModel,
    onExportTextPayload: (title: String, payload: String, mimeType: String) -> Unit,
    onSharePdfFile: (File) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showImportDialog by rememberSaveable { mutableStateOf(false) }
    var importPayload by rememberSaveable { mutableStateOf("") }
    var customName by rememberSaveable { mutableStateOf("") }
    var customInci by rememberSaveable { mutableStateOf("") }
    var customSapText by rememberSaveable { mutableStateOf("0.135") }
    var customCostText by rememberSaveable { mutableStateOf("18.50") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.parseSupplierSdsSheet(imageUri = uri)
        }
    }

    val isPro = state.entitlement.tier == AppTier.PRO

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
                Text("Bench Cards, CSV & Branded INCI PDF", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Free tier includes unlimited CSV, JSON backup, and plain-text bench recipe " +
                        "exports. Pro adds branded studio INCI PDF sheets.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            onExportTextPayload("SaponiLab CSV", viewModel.exportCsvPayload(), "text/csv")
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_csv"),
                    ) {
                        Icon(Icons.Outlined.TableView, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Export CSV")
                    }
                    OutlinedButton(
                        onClick = {
                            onExportTextPayload("SaponiLab JSON", viewModel.exportJsonPayload(), "application/json")
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_json"),
                    ) {
                        Icon(Icons.Outlined.Description, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Export JSON")
                    }
                    OutlinedButton(
                        onClick = { showImportDialog = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_import_json"),
                    ) {
                        Icon(Icons.Outlined.UploadFile, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Import JSON")
                    }
                    Button(
                        onClick = { viewModel.generateBrandedPdfSheet(onSharePdfFile) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_pdf"),
                    ) {
                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isPro) "Export Studio INCI PDF" else "INCI PDF (Pro)")
                    }
                }
                state.lastExportedPdf?.let { file ->
                    Text(
                        text = "Last PDF ready: ${file.name}",
                        style = SaponiNumericMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("txt_last_pdf"),
                    )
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
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Gemini 2.5 Flash SDS & IFRA Scanner", style = MaterialTheme.typography.titleMedium)
                    if (!isPro) {
                        Text(
                            text = "PRO",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
                Text(
                    text = "Parse supplier IFRA fragrance certificates or oil invoices from text or photo " +
                        "via zero-permission Android Photo Picker into your batch safety limits.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = state.sdsInputText,
                    onValueChange = viewModel::updateSdsInputText,
                    label = { Text("Supplier SDS / IFRA Excerpt or Invoice Text") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_sds_text"),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { viewModel.parseSupplierSdsSheet(imageUri = null) },
                        enabled = !state.isParsingAi,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_scan_sds"),
                    ) {
                        if (state.isParsingAi) {
                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.width(18.dp))
                        } else {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(if (isPro) "Parse SDS / IFRA" else "Unlock AI Scanner")
                    }
                    OutlinedButton(
                        onClick = {
                            if (isPro) {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            } else {
                                viewModel.selectTab(StudioTab.ATELIER_PRO)
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_pick_sds_photo"),
                    ) {
                        Icon(Icons.Outlined.ImageSearch, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Pick SDS Photo")
                    }
                }
                state.lastAiParse?.let { parsed ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${parsed.supplierOrFragranceName} (${parsed.sourceLabel})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            val metricsLine = "Soap Cat 9 Max: ${parsed.ifraCategory5aMaxPct}% · " +
                                "Candle Max: ${parsed.candleMaxPct}% · " +
                                "Flash: ${parsed.flashPointC}°C · $${parsed.costPerGram}/g"
                            Text(
                                text = metricsLine,
                                style = SaponiNumericMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.testTag("txt_ai_parse_result"),
                            )
                            Text(
                                text = parsed.notes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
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
                Text("Custom Studio Oil & Wax Specs (${state.customMaterials.size})", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    label = { Text("Material Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = customInci,
                    onValueChange = { customInci = it },
                    label = { Text("INCI / Wax Family") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = customSapText,
                        onValueChange = { customSapText = it },
                        label = { Text("NaOH SAP / Max FO%") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = customCostText,
                        onValueChange = { customCostText = it },
                        label = { Text("Cost / kg") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedButton(
                    onClick = {
                        viewModel.addCustomMaterial(
                            name = customName,
                            kind = "Custom Oil",
                            inciOrFamily = customInci,
                            sapOrMaxFo = customSapText.toDoubleOrNull() ?: 0.135,
                            costPerKg = customCostText.toDoubleOrNull() ?: 18.5,
                        )
                        customName = ""
                        customInci = ""
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(if (isPro) "Save Custom Spec" else "Save Custom Spec (Pro)")
                }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import SaponiLab JSON") },
            text = {
                OutlinedTextField(
                    value = importPayload,
                    onValueChange = { importPayload = it },
                    label = { Text("Paste JSON bundle") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.importJsonPayload(importPayload)
                        showImportDialog = false
                    },
                ) {
                    Text("Import")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}
