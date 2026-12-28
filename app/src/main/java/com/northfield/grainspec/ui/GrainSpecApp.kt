package com.northfield.grainspec.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.grainspec.R
import com.northfield.grainspec.domain.export.GrainSpecExporter
import com.northfield.grainspec.domain.model.WoodSpecies
import com.northfield.grainspec.ui.screens.AtlasScreen
import com.northfield.grainspec.ui.screens.BenchSettingsSheet
import com.northfield.grainspec.ui.screens.LoupeScreen
import com.northfield.grainspec.ui.screens.MovementScreen
import com.northfield.grainspec.ui.screens.ProPaywallSheet
import com.northfield.grainspec.ui.screens.ShopLogScreen
import com.northfield.grainspec.ui.state.GrainSpecUiState
import com.northfield.grainspec.ui.state.GrainSpecViewModel
import com.northfield.grainspec.ui.state.GrainWorkspace
import com.northfield.grainspec.ui.theme.GrainSpecTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

private const val PRIVACY_POLICY_URL =
    "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#grain-spec"

private data class BackupExportLaunchers(
    val launchCsv: () -> Unit,
    val launchJsonExport: () -> Unit,
    val launchJsonImport: () -> Unit,
)

@Composable
private fun rememberBackupLaunchers(viewModel: GrainSpecViewModel): BackupExportLaunchers {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val csvExporter = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use {
                        it.write(viewModel.exportCsvString().encodeToByteArray())
                    }
                }
            }
        }
    }
    val jsonExporter = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use {
                        it.write(viewModel.exportBackupJsonBytes())
                    }
                }
            }
        }
    }
    val jsonImporter = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val maxRead = GrainSpecExporter.MAX_IMPORT_BYTES + 1
                        val out = ByteArrayOutputStream()
                        val buf = ByteArray(8192)
                        var total = 0
                        while (total < maxRead) {
                            val read = stream.read(buf, 0, minOf(buf.size, maxRead - total))
                            if (read <= 0) break
                            out.write(buf, 0, read)
                            total += read
                        }
                        viewModel.importBackupJsonBytes(out.toByteArray())
                    }
                }
            }
        }
    }
    return BackupExportLaunchers(
        launchCsv = { csvExporter.launch("grainspec_lumber_lots.csv") },
        launchJsonExport = { jsonExporter.launch("grainspec_backup.json") },
        launchJsonImport = { jsonImporter.launch(arrayOf("application/json")) },
    )
}

@Composable
fun GrainSpecApp(viewModel: GrainSpecViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val launchers = rememberBackupLaunchers(viewModel)

    LaunchedEffect(state.transientBanner) {
        val message = state.transientBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearBanner()
    }

    GrainSpecTheme(dynamicColor = state.preferences.dynamicColorEnabled) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                BenchTopBar(
                    state = state,
                    onOpenPaywall = { viewModel.setPaywallVisible(true) },
                    onOpenSettings = { viewModel.setSettingsVisible(true) },
                )
            },
            bottomBar = {
                BenchBottomNav(
                    activeWorkspace = state.activeWorkspace,
                    onSelectWorkspace = viewModel::selectWorkspace,
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                WorkspaceContent(
                    state = state,
                    viewModel = viewModel,
                    onExportCsv = launchers.launchCsv,
                    onShareSpeciesText = { species ->
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, GrainSpecExporter.exportSpeciesPlainText(species))
                        }
                        context.startActivity(Intent.createChooser(intent, species.commonName))
                    },
                    onExportSpecPdf = { species ->
                        viewModel.generateSpecPdf(species) { pdfUri ->
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/pdf"
                                putExtra(Intent.EXTRA_STREAM, pdfUri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, species.commonName))
                        }
                    },
                )
            }

            if (state.showPaywallSheet || state.showSettingsSheet) {
                GrainSpecModalSheets(
                    state = state,
                    viewModel = viewModel,
                    onExportJson = launchers.launchJsonExport,
                    onImportJson = launchers.launchJsonImport,
                )
            }
        }
    }
}

@Composable
private fun GrainSpecModalSheets(
    state: GrainSpecUiState,
    viewModel: GrainSpecViewModel,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
) {
    val context = LocalContext.current
    if (state.showPaywallSheet) {
        ProPaywallSheet(
            state = state,
            onDismiss = { viewModel.setPaywallVisible(false) },
            onSelectPlan = { plan ->
                (context as? Activity)?.let { viewModel.launchBillingPurchase(it, plan) }
            },
            onRestorePurchases = viewModel::restorePurchases,
            onToggleProPreview = viewModel::toggleProPreview,
        )
    }

    if (state.showSettingsSheet) {
        BenchSettingsSheet(
            state = state,
            onDismiss = { viewModel.setSettingsVisible(false) },
            onToggleDynamicColor = viewModel::toggleDynamicColor,
            onToggleProPreview = viewModel::toggleProPreview,
            onOpenPaywall = {
                viewModel.setSettingsVisible(false)
                viewModel.setPaywallVisible(true)
            },
            onSignInGoogle = {
                (context as? Activity)?.let { viewModel.signInCloud(it) }
            },
            onSignOutGoogle = viewModel::signOutCloud,
            onSyncCloud = viewModel::syncCloudLots,
            onExportJson = onExportJson,
            onImportJson = onImportJson,
            onOpenLanguageSettings = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val langIntent = Intent(Settings.ACTION_APP_LOCALE_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    runCatching { context.startActivity(langIntent) }
                }
            },
            onOpenPrivacyPolicy = {
                val uri = Uri.parse(PRIVACY_POLICY_URL)
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
            },
        )
    }
}

@Composable
private fun WorkspaceContent(
    state: GrainSpecUiState,
    viewModel: GrainSpecViewModel,
    onExportCsv: () -> Unit,
    onShareSpeciesText: (WoodSpecies) -> Unit,
    onExportSpecPdf: (WoodSpecies) -> Unit,
) {
    when (state.activeWorkspace) {
        GrainWorkspace.LOUPE -> LoupeScreen(
            state = state,
            onZoomChange = viewModel::setZoomRatio,
            onToggleTorch = viewModel::toggleTorch,
            onPhotoSelected = viewModel::setCapturedPhotoBitmap,
            onRunInspection = viewModel::runSampleOrLiveInspection,
            onTogglePoreFilter = viewModel::togglePoreFilter,
            onOpenAtlas = { viewModel.selectWorkspace(GrainWorkspace.ATLAS) },
            onOpenMonograph = {
                viewModel.openSpeciesMonograph(it)
                viewModel.selectWorkspace(GrainWorkspace.ATLAS)
            },
            onSimulateSpecies = viewModel::loadSpeciesIntoMovement,
            onOpenPaywall = { viewModel.setPaywallVisible(true) },
        )
        GrainWorkspace.ATLAS -> AtlasScreen(
            state = state,
            onQueryChange = viewModel::updateKeyQuery,
            onTogglePore = viewModel::togglePoreFilter,
            onToggleRay = viewModel::toggleRayFilter,
            onToggleTyloses = viewModel::toggleTylosesFilter,
            onClearFilters = viewModel::clearAllKeyFilters,
            onSelectSpecies = viewModel::openSpeciesMonograph,
            onCloseMonograph = { viewModel.openSpeciesMonograph(null) },
            onSimulateSpecies = viewModel::loadSpeciesIntoMovement,
            onShareSpeciesText = onShareSpeciesText,
            onExportSpeciesPdf = onExportSpecPdf,
        )
        GrainWorkspace.MOVEMENT -> MovementScreen(
            state = state,
            onSelectAnatomy = viewModel::setMovementAnatomy,
            onSelectCut = viewModel::setMovementCut,
            onWidthChange = viewModel::setMovementWidthMm,
            onEmcRangeChange = viewModel::setMovementEmcRange,
            onCycleSpecies = viewModel::loadSpeciesIntoMovement,
            onCycleCompareSpecies = viewModel::setMovementCompareSpecies,
            onExportSpecPdf = onExportSpecPdf,
        )
        GrainWorkspace.SHOP_LOG -> ShopLogScreen(
            state = state,
            onSaveLot = viewModel::saveLumberLot,
            onDeleteLot = viewModel::deleteLot,
            onSelectDefect = viewModel::selectDefectGuide,
            onExportCsv = onExportCsv,
            onSyncCloud = viewModel::syncCloudLots,
            onExportLotPdf = onExportSpecPdf,
        )
    }
}

@Composable
private fun BenchTopBar(
    state: GrainSpecUiState,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                    Text(
                        stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = onOpenPaywall,
                        color = if (state.billing.isEffectivePro) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_top_pro_badge"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = stringResource(R.string.cd_upgrade_pro),
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = when {
                                    state.billing.isProPurchased -> stringResource(R.string.badge_pro_active)
                                    state.billing.isProPreview -> stringResource(R.string.badge_pro_preview)
                                    else -> stringResource(R.string.badge_free_tier)
                                },
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_open_settings"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        }
    }
}

@Composable
private fun BenchBottomNav(
    activeWorkspace: GrainWorkspace,
    onSelectWorkspace: (GrainWorkspace) -> Unit,
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        NavigationBarItem(
            selected = activeWorkspace == GrainWorkspace.LOUPE,
            onClick = { onSelectWorkspace(GrainWorkspace.LOUPE) },
            icon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_loupe)) },
            modifier = Modifier.testTag("nav_loupe"),
        )
        NavigationBarItem(
            selected = activeWorkspace == GrainWorkspace.ATLAS,
            onClick = { onSelectWorkspace(GrainWorkspace.ATLAS) },
            icon = { Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_atlas)) },
            modifier = Modifier.testTag("nav_atlas"),
        )
        NavigationBarItem(
            selected = activeWorkspace == GrainWorkspace.MOVEMENT,
            onClick = { onSelectWorkspace(GrainWorkspace.MOVEMENT) },
            icon = { Icon(Icons.Rounded.Straighten, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_movement)) },
            modifier = Modifier.testTag("nav_movement"),
        )
        NavigationBarItem(
            selected = activeWorkspace == GrainWorkspace.SHOP_LOG,
            onClick = { onSelectWorkspace(GrainWorkspace.SHOP_LOG) },
            icon = { Icon(Icons.Rounded.Inventory2, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_shoplog)) },
            modifier = Modifier.testTag("nav_shoplog"),
        )
    }
}
