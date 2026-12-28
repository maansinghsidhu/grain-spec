package com.northfield.grainspec.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.grainspec.BuildConfig
import com.northfield.grainspec.R
import com.northfield.grainspec.data.billing.ProOfferUi
import com.northfield.grainspec.data.billing.ProPlanId
import com.northfield.grainspec.ui.state.GrainSpecUiState
import com.northfield.grainspec.ui.theme.TabularMetricStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProPaywallSheet(
    state: GrainSpecUiState,
    onDismiss: () -> Unit,
    onSelectPlan: (ProPlanId) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .semantics { testTagsAsResourceId = true }
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .testTag("pro_paywall_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PaywallHeader(onDismiss = onDismiss)
            PaywallScrollBody(
                state = state,
                onSelectPlan = onSelectPlan,
                onRestorePurchases = onRestorePurchases,
                onToggleProPreview = onToggleProPreview,
            )
        }
    }
}

@Composable
private fun PaywallScrollBody(
    state: GrainSpecUiState,
    onSelectPlan: (ProPlanId) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PaywallFeatureBullet(stringResource(R.string.paywall_feat_ai))
        PaywallFeatureBullet(stringResource(R.string.paywall_feat_pdf))
        PaywallFeatureBullet(stringResource(R.string.paywall_feat_sync))
        PaywallFeatureBullet(stringResource(R.string.paywall_feat_logs))

        if (state.billing.pendingPurchaseActive) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = MaterialTheme.shapes.small,
            ) {
                Text(
                    text = stringResource(R.string.paywall_pending_notice),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }

        state.billing.statusNotice?.let { notice ->
            Text(
                text = notice,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }

        state.billing.offers.forEach { offer ->
            PlanOfferCard(
                offer = offer,
                onClick = { onSelectPlan(offer.plan) },
            )
        }

        TextButton(
            onClick = onRestorePurchases,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_restore_purchases"),
        ) {
            Text(stringResource(R.string.paywall_restore))
        }

        if (BuildConfig.DEBUG) {
            HorizontalDivider()
            ProPreviewToggleRow(
                checked = state.billing.isProPreview,
                onCheckedChange = onToggleProPreview,
                tag = "switch_paywall_pro_preview",
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun PaywallHeader(onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.paywall_title), style = MaterialTheme.typography.headlineMedium)
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .size(48.dp)
                .testTag("btn_paywall_close"),
        ) {
            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
        }
    }
}

@Composable
private fun PaywallFeatureBullet(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(20.dp),
        )
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun PlanOfferCard(
    offer: ProOfferUi,
    onClick: () -> Unit,
) {
    val isBest = offer.plan == ProPlanId.YEARLY
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isBest) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = offer.plan.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (isBest) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text(
                                text = stringResource(R.string.paywall_best_value),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = offer.formattedPrice,
                    style = TabularMetricStyle,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Button(
                onClick = onClick,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_plan_${offer.plan.productId}"),
            ) {
                Text(offer.formattedPrice)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BenchSettingsSheet(
    state: GrainSpecUiState,
    onDismiss: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncCloud: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onOpenLanguageSettings: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .semantics { testTagsAsResourceId = true }
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .testTag("settings_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_settings_close"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }
            SettingsScrollBody(
                state = state,
                onToggleDynamicColor = onToggleDynamicColor,
                onToggleProPreview = onToggleProPreview,
                onOpenPaywall = onOpenPaywall,
                onSignInGoogle = onSignInGoogle,
                onSignOutGoogle = onSignOutGoogle,
                onSyncCloud = onSyncCloud,
                onExportJson = onExportJson,
                onImportJson = onImportJson,
                onOpenLanguageSettings = onOpenLanguageSettings,
                onOpenPrivacyPolicy = onOpenPrivacyPolicy,
            )
        }
    }
}

@Composable
private fun SettingsScrollBody(
    state: GrainSpecUiState,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncCloud: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onOpenLanguageSettings: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.settings_dynamic_color),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    stringResource(R.string.settings_dynamic_color_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = state.preferences.dynamicColorEnabled,
                onCheckedChange = onToggleDynamicColor,
                modifier = Modifier.testTag("switch_dynamic_color"),
            )
        }

        if (BuildConfig.DEBUG) {
            ProPreviewToggleRow(
                checked = state.billing.isProPreview,
                onCheckedChange = onToggleProPreview,
                tag = "switch_settings_pro_preview",
            )
        }

        Button(
            onClick = onOpenPaywall,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_settings_open_paywall"),
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(stringResource(R.string.settings_open_paywall))
        }

        HorizontalDivider()

        CloudSyncCard(
            state = state,
            onSignInGoogle = onSignInGoogle,
            onSignOutGoogle = onSignOutGoogle,
            onSyncCloud = onSyncCloud,
        )

        Text(stringResource(R.string.settings_backup_title), style = MaterialTheme.typography.titleMedium)
        SettingsPortabilityFooter(
            onExportJson = onExportJson,
            onImportJson = onImportJson,
            onOpenLanguageSettings = onOpenLanguageSettings,
            onOpenPrivacyPolicy = onOpenPrivacyPolicy,
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SettingsPortabilityFooter(
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onOpenLanguageSettings: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onExportJson,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_export_json"),
        ) {
            Text(stringResource(R.string.settings_export_json))
        }
        OutlinedButton(
            onClick = onImportJson,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_import_json"),
        ) {
            Text(stringResource(R.string.settings_import_json))
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onOpenLanguageSettings,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_app_language"),
        ) {
            Text(stringResource(R.string.settings_language))
        }
        OutlinedButton(
            onClick = onOpenPrivacyPolicy,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_privacy_policy"),
        ) {
            Text(stringResource(R.string.settings_privacy))
        }
    }
}

@Composable
private fun ProPreviewToggleRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.paywall_preview_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.paywall_preview_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}

@Composable
private fun CloudSyncCard(
    state: GrainSpecUiState,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncCloud: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.settings_cloud_title), style = MaterialTheme.typography.titleMedium)
            val email = state.cloudSync.signedInEmail
            if (email != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text(email, style = MaterialTheme.typography.bodyMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onSyncCloud,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_settings_sync_now"),
                    ) {
                        Text(stringResource(R.string.settings_cloud_sync_now))
                    }
                    OutlinedButton(
                        onClick = onSignOutGoogle,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.settings_cloud_sign_out))
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.settings_cloud_signed_out),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = onSignInGoogle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_settings_google_signin"),
                ) {
                    Text(stringResource(R.string.settings_cloud_sign_in))
                }
            }
            state.cloudSync.lastResultMessage?.let { msg ->
                Text(msg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}
