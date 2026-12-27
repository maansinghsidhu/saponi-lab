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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.saponilab.R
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
    val shareCsvTitle = stringResource(R.string.share_csv_title)
    val shareJsonTitle = stringResource(R.string.share_json_title)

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
                Text(stringResource(R.string.vault_exports_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(R.string.vault_exports_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            onExportTextPayload(shareCsvTitle, viewModel.exportCsvPayload(), "text/csv")
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_csv"),
                    ) {
                        Icon(Icons.Outlined.TableView, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_export_csv))
                    }
                    OutlinedButton(
                        onClick = {
                            onExportTextPayload(shareJsonTitle, viewModel.exportJsonPayload(), "application/json")
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_json"),
                    ) {
                        Icon(Icons.Outlined.Description, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_export_json))
                    }
                    OutlinedButton(
                        onClick = { showImportDialog = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_import_json"),
                    ) {
                        Icon(Icons.Outlined.UploadFile, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_import_json))
                    }
                    Button(
                        onClick = { viewModel.generateBrandedPdfSheet(onSharePdfFile) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_pdf"),
                    ) {
                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            stringResource(
                                if (isPro) R.string.btn_export_pdf_pro else R.string.btn_export_pdf_locked,
                            ),
                        )
                    }
                }
                state.lastExportedPdf?.let { file ->
                    Text(
                        text = stringResource(R.string.vault_last_pdf_ready_fmt, file.name),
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
                    Text(stringResource(R.string.vault_ai_scanner_title), style = MaterialTheme.typography.titleMedium)
                    if (!isPro) {
                        Text(
                            text = stringResource(R.string.badge_pro),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.vault_ai_scanner_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = state.sdsInputText,
                    onValueChange = viewModel::updateSdsInputText,
                    label = { Text(stringResource(R.string.label_sds_input)) },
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
                        Text(
                            stringResource(
                                if (isPro) R.string.btn_parse_sds else R.string.btn_unlock_ai_scanner,
                            ),
                        )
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
                        Text(stringResource(R.string.btn_pick_sds_photo))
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
                            val metricsLine = stringResource(
                                R.string.vault_ai_metrics_fmt,
                                parsed.ifraCategory5aMaxPct.toString(),
                                parsed.candleMaxPct.toString(),
                                parsed.flashPointC.toString(),
                                parsed.costPerGram.toString(),
                            )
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
                Text(
                    stringResource(R.string.vault_custom_specs_title_fmt, state.customMaterials.size),
                    style = MaterialTheme.typography.titleMedium,
                )
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    label = { Text(stringResource(R.string.label_material_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = customInci,
                    onValueChange = { customInci = it },
                    label = { Text(stringResource(R.string.label_inci_or_wax_family)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = customSapText,
                        onValueChange = { customSapText = it },
                        label = { Text(stringResource(R.string.label_sap_or_max_fo)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = customCostText,
                        onValueChange = { customCostText = it },
                        label = { Text(stringResource(R.string.label_cost_per_kg)) },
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
                    Text(
                        stringResource(
                            if (isPro) R.string.btn_save_custom_spec else R.string.btn_save_custom_spec_pro,
                        ),
                    )
                }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(stringResource(R.string.dialog_import_json_title)) },
            text = {
                OutlinedTextField(
                    value = importPayload,
                    onValueChange = { importPayload = it },
                    label = { Text(stringResource(R.string.label_paste_json_bundle)) },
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
                    Text(stringResource(R.string.btn_import))
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }
}
