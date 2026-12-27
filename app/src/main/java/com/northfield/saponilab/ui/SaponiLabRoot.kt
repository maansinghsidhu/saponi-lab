package com.northfield.saponilab.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.saponilab.R
import com.northfield.saponilab.domain.model.AppTier
import com.northfield.saponilab.domain.model.BatchMode
import com.northfield.saponilab.ui.components.FormulationRadarCanvasDeck
import com.northfield.saponilab.ui.screens.AtelierProWorkspace
import com.northfield.saponilab.ui.screens.CureCogsWorkspace
import com.northfield.saponilab.ui.screens.FormulateWorkspace
import com.northfield.saponilab.ui.screens.LibraryAiWorkspace
import com.northfield.saponilab.ui.screens.LiveChemistrySummaryCard
import com.northfield.saponilab.ui.screens.SafetyFlagsCard
import com.northfield.saponilab.ui.state.SaponiViewModel
import com.northfield.saponilab.ui.state.StudioTab
import java.io.File

@OptIn(ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun SaponiLabRoot(viewModel: SaponiViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val shareInciPdfTitle = stringResource(R.string.share_inci_pdf_title)
    val shareBenchCardTitle = stringResource(R.string.share_bench_card_title)

    BackHandler(enabled = state.activeTab != StudioTab.FORMULATE) {
        viewModel.selectTab(StudioTab.FORMULATE)
    }

    val shareText: (String, String, String) -> Unit = { title, payload, mimeType ->
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, payload)
        }
        context.startActivity(Intent.createChooser(sendIntent, title))
    }

    val sharePdf: (File) -> Unit = { file ->
        runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(sendIntent, shareInciPdfTitle))
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
        ) {
            val isDualPane = maxWidth >= 720.dp
            val workspaceScroll = rememberScrollState()
            LaunchedEffect(state.activeTab) {
                workspaceScroll.scrollTo(0)
            }

            Column(modifier = Modifier.fillMaxSize()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = if (state.entitlement.tier == AppTier.PRO) {
                                stringResource(R.string.header_subtitle_pro_fmt, state.preferences.studioName)
                            } else {
                                stringResource(R.string.header_subtitle_free)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Bespoke Atelier Workspace Pill Rail
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StudioTabPill(
                        label = stringResource(R.string.nav_tab_formulate),
                        selected = state.activeTab == StudioTab.FORMULATE,
                        testTag = "nav_formulate",
                        onClick = { viewModel.selectTab(StudioTab.FORMULATE) },
                    )
                    StudioTabPill(
                        label = stringResource(R.string.nav_tab_cure_cogs),
                        selected = state.activeTab == StudioTab.CURE_COGS,
                        testTag = "nav_cure_cogs",
                        onClick = { viewModel.selectTab(StudioTab.CURE_COGS) },
                    )
                    StudioTabPill(
                        label = stringResource(R.string.nav_tab_vault_ai),
                        selected = state.activeTab == StudioTab.LIBRARY_AI,
                        testTag = "nav_library",
                        onClick = { viewModel.selectTab(StudioTab.LIBRARY_AI) },
                    )
                    StudioTabPill(
                        label = stringResource(
                            if (state.entitlement.tier == AppTier.PRO) {
                                R.string.nav_tab_pro_unlocked
                            } else {
                                R.string.nav_tab_atelier_pro
                            },
                        ),
                        selected = state.activeTab == StudioTab.ATELIER_PRO,
                        testTag = "nav_settings",
                        onClick = { viewModel.selectTab(StudioTab.ATELIER_PRO) },
                    )
                }

                state.statusBanner?.let { msg ->
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("status_banner"),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = viewModel::clearStatusBanner) {
                                Icon(
                                    Icons.Outlined.Close,
                                    contentDescription = stringResource(R.string.cd_dismiss_status),
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (isDualPane) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1.15f)
                                .verticalScroll(rememberScrollState()),
                        ) {
                            ActiveWorkspaceContent(
                                state = state,
                                viewModel = viewModel,
                                showInlineGaugeDeck = false,
                                onShareBenchCard = {
                                    shareText(shareBenchCardTitle, viewModel.exportBenchCardText(), "text/plain")
                                },
                                onExportTextPayload = shareText,
                                onSharePdfFile = sharePdf,
                            )
                            Spacer(Modifier.height(24.dp))
                        }
                        Column(
                            modifier = Modifier
                                .weight(0.85f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            LiveChemistrySummaryCard(state = state)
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
                            SafetyFlagsCard(
                                flags = if (state.batchMode == BatchMode.SOAP) {
                                    state.soapResult.safetyFlags
                                } else {
                                    state.candleResult.safetyFlags
                                },
                            )
                            Spacer(Modifier.height(24.dp))
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(workspaceScroll),
                    ) {
                        ActiveWorkspaceContent(
                            state = state,
                            viewModel = viewModel,
                            showInlineGaugeDeck = true,
                            onShareBenchCard = {
                                shareText("SaponiLab Bench Card", viewModel.exportBenchCardText(), "text/plain")
                            },
                            onExportTextPayload = shareText,
                            onSharePdfFile = sharePdf,
                        )
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveWorkspaceContent(
    state: com.northfield.saponilab.ui.state.SaponiUiState,
    viewModel: SaponiViewModel,
    showInlineGaugeDeck: Boolean,
    onShareBenchCard: () -> Unit,
    onExportTextPayload: (String, String, String) -> Unit,
    onSharePdfFile: (File) -> Unit,
) {
    when (state.activeTab) {
        StudioTab.FORMULATE -> FormulateWorkspace(
            state = state,
            viewModel = viewModel,
            showInlineGaugeDeck = showInlineGaugeDeck,
            onShareBenchCard = onShareBenchCard,
        )
        StudioTab.CURE_COGS -> CureCogsWorkspace(
            state = state,
            viewModel = viewModel,
        )
        StudioTab.LIBRARY_AI -> LibraryAiWorkspace(
            state = state,
            viewModel = viewModel,
            onExportTextPayload = onExportTextPayload,
            onSharePdfFile = onSharePdfFile,
        )
        StudioTab.ATELIER_PRO -> AtelierProWorkspace(
            state = state,
            viewModel = viewModel,
        )
    }
}

@Composable
private fun StudioTabPill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = Modifier.testTag(testTag),
    )
}
