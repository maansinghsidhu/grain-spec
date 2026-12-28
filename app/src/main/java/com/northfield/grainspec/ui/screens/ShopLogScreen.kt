package com.northfield.grainspec.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.grainspec.R
import com.northfield.grainspec.data.local.LumberLotEntity
import com.northfield.grainspec.domain.catalog.XylariumCatalog
import com.northfield.grainspec.domain.engine.BoardDefectGuide
import com.northfield.grainspec.domain.engine.DefectSeverity
import com.northfield.grainspec.domain.model.WoodSpecies
import com.northfield.grainspec.ui.state.GrainSpecUiState
import com.northfield.grainspec.ui.state.LumberLotDraft
import com.northfield.grainspec.ui.theme.TabularMetricStyle

@Composable
fun ShopLogScreen(
    state: GrainSpecUiState,
    onSaveLot: (LumberLotDraft) -> Unit,
    onDeleteLot: (Long) -> Unit,
    onSelectDefect: (BoardDefectGuide?) -> Unit,
    onExportCsv: () -> Unit,
    onSyncCloud: () -> Unit,
    onExportLotPdf: (WoodSpecies) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by rememberSaveable { mutableIntStateOf(0) }
    var showAddLotDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("shoplog_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.shoplog_title), style = MaterialTheme.typography.headlineMedium)

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("seg_tab_lots"),
            ) {
                Text(stringResource(R.string.shoplog_tab_lots))
            }
            SegmentedButton(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("seg_tab_defects"),
            ) {
                Text(stringResource(R.string.shoplog_tab_defects))
            }
        }

        if (activeTab == 0) {
            LumberLotsTab(
                state = state,
                onOpenAddDialog = { showAddLotDialog = true },
                onExportCsv = onExportCsv,
                onSyncCloud = onSyncCloud,
                onExportLotPdf = onExportLotPdf,
                onDeleteLot = onDeleteLot,
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("defect_triage_list"),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.defectGuides, key = { it.id }) { guide ->
                    DefectGuideCard(
                        guide = guide,
                        onClick = { onSelectDefect(guide) },
                    )
                }
            }
        }
    }

    if (showAddLotDialog) {
        AddLumberLotDialog(
            defaultSpecies = state.movement.selectedSpecies,
            onDismiss = { showAddLotDialog = false },
            onSave = { draft ->
                onSaveLot(draft)
                showAddLotDialog = false
            },
        )
    }

    state.selectedDefect?.let { defect ->
        DefectDetailSheet(
            guide = defect,
            onDismiss = { onSelectDefect(null) },
        )
    }
}

@Composable
private fun LumberLotsTab(
    state: GrainSpecUiState,
    onOpenAddDialog: () -> Unit,
    onExportCsv: () -> Unit,
    onSyncCloud: () -> Unit,
    onExportLotPdf: (WoodSpecies) -> Unit,
    onDeleteLot: (Long) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onOpenAddDialog,
            modifier = Modifier
                .weight(1.2f)
                .heightIn(min = 48.dp)
                .testTag("btn_add_lot"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(4.dp))
            Text(stringResource(R.string.shoplog_add_lot))
        }
        OutlinedButton(
            onClick = onExportCsv,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_export_csv"),
        ) {
            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(4.dp))
            Text(stringResource(R.string.shoplog_export_csv))
        }
    }

    OutlinedButton(
        onClick = onSyncCloud,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("btn_sync_cloud_lots"),
    ) {
        Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(6.dp))
        Text(stringResource(R.string.shoplog_sync_cloud))
    }

    if (state.lumberLots.isEmpty()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(stringResource(R.string.shoplog_empty_lots), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.shoplog_empty_lots_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("lumber_lots_list"),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(state.lumberLots, key = { it.id }) { lot ->
                val sp = XylariumCatalog.findById(lot.speciesId) ?: XylariumCatalog.allSpecies.first()
                LumberLotCard(
                    lot = lot,
                    onExportPdf = { onExportLotPdf(sp) },
                    onDelete = { onDeleteLot(lot.id) },
                )
            }
        }
    }
}

@Composable
private fun LumberLotCard(
    lot: LumberLotEntity,
    onExportPdf: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lot_card_${lot.lotCode}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${lot.lotCode} · ${lot.speciesName}", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "%.1f bf · %.1f%% MC · %.0f mm · %s".format(
                            lot.boardFeet,
                            lot.moisturePct,
                            lot.widthMm,
                            lot.defectTag,
                        ),
                        style = TabularMetricStyle,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                IconButton(onClick = onExportPdf, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.PictureAsPdf,
                        contentDescription = stringResource(R.string.monograph_export_pdf_btn),
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_lot),
                    )
                }
            }
            if (lot.notes.isNotBlank()) {
                Text(
                    text = lot.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DefectGuideCard(
    guide: BoardDefectGuide,
    onClick: () -> Unit,
) {
    val badgeColor = when (guide.severity) {
        DefectSeverity.COSMETIC -> MaterialTheme.colorScheme.secondaryContainer
        DefectSeverity.MILLING_ALLOWANCE -> MaterialTheme.colorScheme.tertiaryContainer
        DefectSeverity.STRUCTURAL_REJECT,
        DefectSeverity.QUARANTINE_TREAT,
        -> MaterialTheme.colorScheme.errorContainer
    }
    val badgeTextColor = when (guide.severity) {
        DefectSeverity.COSMETIC -> MaterialTheme.colorScheme.onSecondaryContainer
        DefectSeverity.MILLING_ALLOWANCE -> MaterialTheme.colorScheme.onTertiaryContainer
        DefectSeverity.STRUCTURAL_REJECT,
        DefectSeverity.QUARANTINE_TREAT,
        -> MaterialTheme.colorScheme.onErrorContainer
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("defect_card_${guide.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(guide.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Surface(color = badgeColor, shape = MaterialTheme.shapes.small) {
                    Text(
                        text = guide.severity.name.replace('_', ' '),
                        style = MaterialTheme.typography.labelMedium,
                        color = badgeTextColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Text(guide.visualSignature, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = stringResource(R.string.shoplog_salvage_fmt, guide.salvageYieldPct),
                style = TabularMetricStyle,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DefectDetailSheet(
    guide: BoardDefectGuide,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .semantics { testTagsAsResourceId = true }
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .testTag("defect_detail_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(guide.title, style = MaterialTheme.typography.headlineMedium)
            Text(
                "${guide.category} · ${stringResource(R.string.shoplog_salvage_fmt, guide.salvageYieldPct)}",
                style = TabularMetricStyle,
                color = MaterialTheme.colorScheme.secondary,
            )
            Text(guide.visualSignature, style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(R.string.shoplog_defect_cause), style = MaterialTheme.typography.titleMedium)
            Text(guide.rootCause, style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(R.string.shoplog_defect_remediation), style = MaterialTheme.typography.titleMedium)
            Text(guide.remediationProtocol, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AddLumberLotDialog(
    defaultSpecies: WoodSpecies,
    onDismiss: () -> Unit,
    onSave: (LumberLotDraft) -> Unit,
) {
    var lotCode by rememberSaveable { mutableStateOf("LOT-BW-09") }
    var boardFeetText by rememberSaveable { mutableStateOf("28.0") }
    var moistureText by rememberSaveable { mutableStateOf("8.6") }
    var widthText by rememberSaveable { mutableStateOf("185") }
    var notesText by rememberSaveable { mutableStateOf("") }
    var selectedSpeciesId by rememberSaveable { mutableStateOf(defaultSpecies.id) }
    var selectedDefect by rememberSaveable { mutableStateOf("Clear FAS") }

    val chosenSpecies = XylariumCatalog.findById(selectedSpeciesId) ?: defaultSpecies

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.shoplog_add_lot)) },
        text = {
            AddLotFieldsColumn(
                lotCode = lotCode,
                onLotCodeChange = { lotCode = it },
                selectedSpeciesId = selectedSpeciesId,
                onSelectSpeciesId = { selectedSpeciesId = it },
                boardFeetText = boardFeetText,
                onBoardFeetChange = { boardFeetText = it },
                moistureText = moistureText,
                onMoistureChange = { moistureText = it },
                widthText = widthText,
                onWidthChange = { widthText = it },
                selectedDefect = selectedDefect,
                onSelectDefect = { selectedDefect = it },
                notesText = notesText,
                onNotesChange = { notesText = it },
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        LumberLotDraft(
                            lotCode = lotCode,
                            species = chosenSpecies,
                            boardFeet = boardFeetText.toDoubleOrNull() ?: 20.0,
                            moisturePct = moistureText.toDoubleOrNull() ?: 9.0,
                            widthMm = widthText.toDoubleOrNull() ?: 180.0,
                            defectTag = selectedDefect,
                            notes = notesText,
                        ),
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_confirm_save_lot"),
            ) {
                Text(stringResource(R.string.shoplog_save_lot))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.shoplog_cancel))
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddLotFieldsColumn(
    lotCode: String,
    onLotCodeChange: (String) -> Unit,
    selectedSpeciesId: String,
    onSelectSpeciesId: (String) -> Unit,
    boardFeetText: String,
    onBoardFeetChange: (String) -> Unit,
    moistureText: String,
    onMoistureChange: (String) -> Unit,
    widthText: String,
    onWidthChange: (String) -> Unit,
    selectedDefect: String,
    onSelectDefect: (String) -> Unit,
    notesText: String,
    onNotesChange: (String) -> Unit,
) {
    val quickSpecies = remember {
        listOf("white_oak", "black_walnut", "hard_maple", "american_cherry")
            .mapNotNull { XylariumCatalog.findById(it) }
    }
    Column(
        modifier = Modifier
            .semantics { testTagsAsResourceId = true }
            .verticalScroll(rememberScrollState())
            .testTag("add_lot_dialog"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = lotCode,
            onValueChange = onLotCodeChange,
            label = { Text(stringResource(R.string.shoplog_lot_code_label)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_lot_code"),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            quickSpecies.forEach { sp ->
                FilterChip(
                    selected = sp.id == selectedSpeciesId,
                    onClick = { onSelectSpeciesId(sp.id) },
                    label = { Text(sp.commonName) },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = boardFeetText,
                onValueChange = onBoardFeetChange,
                label = { Text(stringResource(R.string.shoplog_board_feet_label)) },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_board_feet"),
            )
            OutlinedTextField(
                value = moistureText,
                onValueChange = onMoistureChange,
                label = { Text(stringResource(R.string.shoplog_moisture_label)) },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_moisture_pct"),
            )
        }
        OutlinedTextField(
            value = widthText,
            onValueChange = onWidthChange,
            label = { Text(stringResource(R.string.shoplog_width_label)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Clear FAS", "End-Check", "Cup & Bow", "Wane").forEach { tag ->
                FilterChip(
                    selected = selectedDefect == tag,
                    onClick = { onSelectDefect(tag) },
                    label = { Text(tag) },
                )
            }
        }
        OutlinedTextField(
            value = notesText,
            onValueChange = onNotesChange,
            label = { Text(stringResource(R.string.shoplog_notes_label)) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_lot_notes"),
        )
    }
}
