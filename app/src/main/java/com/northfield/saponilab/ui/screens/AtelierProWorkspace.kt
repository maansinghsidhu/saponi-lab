package com.northfield.saponilab.ui.screens

import android.app.Activity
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
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.northfield.saponilab.BuildConfig
import com.northfield.saponilab.domain.model.AppTier
import com.northfield.saponilab.domain.model.MassUnit
import com.northfield.saponilab.domain.model.TempUnit
import com.northfield.saponilab.ui.state.SaponiUiState
import com.northfield.saponilab.ui.state.SaponiViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AtelierProWorkspace(
    state: SaponiUiState,
    viewModel: SaponiViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.Verified,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (state.entitlement.tier == AppTier.PRO) "Atelier Pro Unlocked" else "SaponiLab Atelier Pro",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.testTag("txt_pro_tier_badge"),
                    )
                }
                Text(
                    text = state.entitlement.statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }

        state.entitlement.offers.forEach { offer ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = if (offer.isBestValue) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(offer.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = offer.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = { activity?.let { viewModel.launchProPurchase(it, offer.productId) } },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_buy_${offer.productId}"),
                    ) {
                        Text(offer.formattedPrice)
                    }
                }
            }
        }

        OutlinedButton(
            onClick = viewModel::restorePurchases,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_restore_purchases"),
        ) {
            Icon(Icons.Outlined.Restore, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Restore Google Play Purchases")
        }

        if (BuildConfig.DEBUG) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Debug Pro Preview (QA Only)", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Test Gemini SDS scan, branded INCI PDF & cloud sync offline in debug builds.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.entitlement.debugProPreviewEnabled,
                        onCheckedChange = viewModel::setDebugProPreview,
                        modifier = Modifier.testTag("switch_debug_pro_preview"),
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
                Text("Optional Cloud Studio Sync", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = state.cloudSync.statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (state.cloudSync.signedInUid == null) {
                        OutlinedButton(
                            onClick = { activity?.let { viewModel.signInWithGoogle(it) } },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_google_signin"),
                        ) {
                            Text("Sign In with Google")
                        }
                    } else {
                        OutlinedButton(
                            onClick = viewModel::signOutGoogle,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("Sign Out")
                        }
                    }
                    Button(
                        onClick = viewModel::syncCloudNow,
                        enabled = !state.cloudSync.isSyncing,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_sync_cloud"),
                    ) {
                        Icon(Icons.Outlined.CloudSync, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Backup to Cloud")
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
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Studio Preferences", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = state.preferences.studioName,
                    onValueChange = viewModel::setStudioName,
                    label = { Text("Studio / Maker Brand Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MassUnit.entries.forEach { u ->
                        FilterChip(
                            selected = state.preferences.massUnit == u,
                            onClick = { viewModel.setMassUnit(u) },
                            label = { Text(if (u == MassUnit.GRAMS) "Grams (g)" else "Ounces (oz)") },
                        )
                    }
                    TempUnit.entries.forEach { t ->
                        FilterChip(
                            selected = state.preferences.tempUnit == t,
                            onClick = { viewModel.setTempUnit(t) },
                            label = { Text(if (t == TempUnit.CELSIUS) "Celsius (°C)" else "Fahrenheit (°F)") },
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Material You Dynamic Color", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Blend with wallpaper palette instead of Botanical Linen",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.preferences.dynamicColorEnabled,
                        onCheckedChange = viewModel::setDynamicColor,
                    )
                }
                TextButton(
                    onClick = { runCatching { uriHandler.openUri(BuildConfig.PRIVACY_POLICY_URL) } },
                ) {
                    Icon(Icons.Outlined.Policy, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Privacy Policy & Offline Guarantee")
                }
            }
        }
    }
}
