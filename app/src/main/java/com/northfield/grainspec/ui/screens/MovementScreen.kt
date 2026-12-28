package com.northfield.grainspec.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.grainspec.R
import com.northfield.grainspec.domain.catalog.XylariumCatalog
import com.northfield.grainspec.domain.engine.GrainCut
import com.northfield.grainspec.domain.model.PoreAnatomy
import com.northfield.grainspec.domain.model.WoodSpecies
import com.northfield.grainspec.ui.components.EndGrainMovementCanvas
import com.northfield.grainspec.ui.state.GrainSpecUiState
import com.northfield.grainspec.ui.theme.TabularMetricStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MovementScreen(
    state: GrainSpecUiState,
    onSelectAnatomy: (PoreAnatomy) -> Unit,
    onSelectCut: (GrainCut) -> Unit,
    onWidthChange: (Double) -> Unit,
    onEmcRangeChange: (Double, Double) -> Unit,
    onCycleSpecies: (WoodSpecies) -> Unit,
    onCycleCompareSpecies: (WoodSpecies) -> Unit,
    onExportSpecPdf: (WoodSpecies) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val movement = state.movement
    val calc = movement.calculation
    val comparison = movement.comparison

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("movement_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.movement_title), style = MaterialTheme.typography.headlineMedium)
        Text(
            text = stringResource(R.string.movement_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        MovementHeaderSection(
            movement = movement,
            onSelectAnatomy = onSelectAnatomy,
            onCycleSpecies = onCycleSpecies,
        )

        EndGrainMovementCanvas(
            anatomy = movement.canvasAnatomy,
            rayVisibility = movement.selectedSpecies.rayVisibility,
            tyloses = movement.selectedSpecies.tyloses,
            heartwoodColorHex = movement.selectedSpecies.heartwoodColorHex,
            deltaWidthMm = calc.deltaWidthMm,
        )

        MovementResultCard(calc = calc)

        MovementSlidersCard(
            movement = movement,
            onSelectCut = onSelectCut,
            onWidthChange = onWidthChange,
            onEmcRangeChange = { initEmc, targetEmc ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onEmcRangeChange(initEmc, targetEmc)
            },
        )

        JankaComparatorCard(
            movement = movement,
            comparison = comparison,
            onCycleCompareSpecies = onCycleCompareSpecies,
            onExportSpecPdf = onExportSpecPdf,
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MovementHeaderSection(
    movement: com.northfield.grainspec.ui.state.MovementUiState,
    onSelectAnatomy: (PoreAnatomy) -> Unit,
    onCycleSpecies: (WoodSpecies) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(movement.selectedSpecies.commonName, style = MaterialTheme.typography.titleLarge)
            Text(
                movement.selectedSpecies.scientificName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        OutlinedButton(
            onClick = {
                val list = XylariumCatalog.allSpecies
                val nextIdx = (list.indexOfFirst { it.id == movement.selectedSpecies.id } + 1) % list.size
                onCycleSpecies(list[nextIdx])
            },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_cycle_species"),
        ) {
            Text(stringResource(R.string.movement_change_species))
        }
    }

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = movement.canvasAnatomy == PoreAnatomy.RING_POROUS,
            onClick = { onSelectAnatomy(PoreAnatomy.RING_POROUS) },
            label = { Text(stringResource(R.string.filter_ring_porous)) },
            modifier = Modifier.testTag("chip_sim_ring"),
        )
        FilterChip(
            selected = movement.canvasAnatomy == PoreAnatomy.DIFFUSE_POROUS,
            onClick = { onSelectAnatomy(PoreAnatomy.DIFFUSE_POROUS) },
            label = { Text(stringResource(R.string.filter_diffuse_porous)) },
            modifier = Modifier.testTag("chip_sim_diffuse"),
        )
        FilterChip(
            selected = movement.canvasAnatomy == PoreAnatomy.NON_POROUS_SOFTWOOD,
            onClick = { onSelectAnatomy(PoreAnatomy.NON_POROUS_SOFTWOOD) },
            label = { Text(stringResource(R.string.filter_softwood)) },
            modifier = Modifier.testTag("chip_sim_softwood"),
        )
    }
}

@Composable
private fun MovementResultCard(calc: com.northfield.grainspec.domain.engine.MovementCalculationResult) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.testTag("movement_result_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(R.string.movement_delta_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                text = "%+.2f mm  (%+.3f in)".format(calc.deltaWidthMm, calc.deltaWidthInches),
                style = MaterialTheme.typography.headlineMedium.merge(TabularMetricStyle),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.testTag("txt_movement_delta_mm"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.movement_tr_ratio_fmt, calc.trRatio),
                    style = TabularMetricStyle,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${calc.stabilityRating.name} · ${calc.cuppingRisk.name}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MovementSlidersCard(
    movement: com.northfield.grainspec.ui.state.MovementUiState,
    onSelectCut: (GrainCut) -> Unit,
    onWidthChange: (Double) -> Unit,
    onEmcRangeChange: (Double, Double) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = movement.grainCut == GrainCut.FLATSAWN_TANGENTIAL,
                    onClick = { onSelectCut(GrainCut.FLATSAWN_TANGENTIAL) },
                    label = { Text(stringResource(R.string.movement_cut_flatsawn)) },
                    modifier = Modifier.testTag("chip_cut_flatsawn"),
                )
                FilterChip(
                    selected = movement.grainCut == GrainCut.QUARTERSAVN_RADIAL,
                    onClick = { onSelectCut(GrainCut.QUARTERSAVN_RADIAL) },
                    label = { Text(stringResource(R.string.movement_cut_quartersawn)) },
                    modifier = Modifier.testTag("chip_cut_quartersawn"),
                )
                FilterChip(
                    selected = movement.grainCut == GrainCut.RIFT_MIXED,
                    onClick = { onSelectCut(GrainCut.RIFT_MIXED) },
                    label = { Text(stringResource(R.string.movement_cut_rift)) },
                )
            }

            Text(
                text = stringResource(
                    R.string.movement_width_fmt,
                    movement.boardWidthMm,
                    movement.boardWidthMm / 25.4,
                ),
                style = TabularMetricStyle,
            )
            Slider(
                value = movement.boardWidthMm.toFloat(),
                onValueChange = { onWidthChange(it.toDouble()) },
                valueRange = 50f..600f,
                modifier = Modifier.testTag("slider_board_width"),
            )

            Text(
                text = stringResource(R.string.movement_initial_emc_fmt, movement.initialEmcPct),
                style = TabularMetricStyle,
            )
            Slider(
                value = movement.initialEmcPct.toFloat(),
                onValueChange = { onEmcRangeChange(it.toDouble(), movement.targetEmcPct) },
                valueRange = 4f..20f,
                modifier = Modifier.testTag("slider_initial_emc"),
            )

            Text(
                text = stringResource(R.string.movement_target_emc_fmt, movement.targetEmcPct),
                style = TabularMetricStyle,
            )
            Slider(
                value = movement.targetEmcPct.toFloat(),
                onValueChange = { onEmcRangeChange(movement.initialEmcPct, it.toDouble()) },
                valueRange = 4f..20f,
                modifier = Modifier.testTag("slider_target_emc"),
            )
        }
    }
}

@Composable
private fun JankaComparatorCard(
    movement: com.northfield.grainspec.ui.state.MovementUiState,
    comparison: com.northfield.grainspec.domain.engine.SpeciesComparison,
    onCycleCompareSpecies: (WoodSpecies) -> Unit,
    onExportSpecPdf: (WoodSpecies) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.testTag("janka_comparator_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.movement_comparator_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${comparison.primary.commonName} (${comparison.primary.jankaLbf} lbf) vs " +
                    "${comparison.secondary.commonName} (${comparison.secondary.jankaLbf} lbf)",
                style = TabularMetricStyle,
            )
            Text(
                text = "Δ Janka: %+d lbf (%.2fx) · Δ SG: %+.2f · Δ T: %+.1f%%".format(
                    comparison.jankaDeltaLbf,
                    comparison.jankaRatio,
                    comparison.specificGravityDelta,
                    comparison.tangentialDeltaPct,
                ),
                style = MaterialTheme.typography.bodyMedium.merge(TabularMetricStyle),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        val list = XylariumCatalog.allSpecies
                        val nextIdx = (list.indexOfFirst { it.id == movement.compareSpecies.id } + 1) % list.size
                        onCycleCompareSpecies(list[nextIdx])
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_cycle_compare"),
                ) {
                    Text(stringResource(R.string.movement_swap_compare))
                }
                Button(
                    onClick = { onExportSpecPdf(movement.selectedSpecies) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_movement_export_pdf"),
                ) {
                    Text(stringResource(R.string.monograph_export_pdf_btn))
                }
            }
        }
    }
}
