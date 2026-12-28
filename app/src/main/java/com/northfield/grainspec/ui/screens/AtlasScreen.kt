package com.northfield.grainspec.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.northfield.grainspec.R
import com.northfield.grainspec.domain.catalog.XylariumCatalog
import com.northfield.grainspec.domain.model.PoreAnatomy
import com.northfield.grainspec.domain.model.RayVisibility
import com.northfield.grainspec.domain.model.SensitizerLevel
import com.northfield.grainspec.domain.model.TylosesPresence
import com.northfield.grainspec.domain.model.WoodSpecies
import com.northfield.grainspec.ui.state.GrainSpecUiState
import com.northfield.grainspec.ui.theme.TabularMetricStyle

@Composable
fun AtlasScreen(
    state: GrainSpecUiState,
    onQueryChange: (String) -> Unit,
    onTogglePore: (PoreAnatomy) -> Unit,
    onToggleRay: (RayVisibility) -> Unit,
    onToggleTyloses: (TylosesPresence) -> Unit,
    onClearFilters: () -> Unit,
    onSelectSpecies: (WoodSpecies) -> Unit,
    onCloseMonograph: () -> Unit,
    onSimulateSpecies: (WoodSpecies) -> Unit,
    onShareSpeciesText: (WoodSpecies) -> Unit,
    onExportSpeciesPdf: (WoodSpecies) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("atlas_screen"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.atlas_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(
                    R.string.atlas_count_label,
                    state.atlasMatches.size,
                    XylariumCatalog.allSpecies.size,
                ),
                style = TabularMetricStyle,
                color = MaterialTheme.colorScheme.secondary,
            )
        }

        OutlinedTextField(
            value = state.keyCriteria.query,
            onValueChange = onQueryChange,
            placeholder = { Text(stringResource(R.string.atlas_search_hint)) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (state.keyCriteria.query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_clear_search))
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_atlas_search"),
        )

        AtlasFilterStrip(
            selectedPore = state.keyCriteria.poreAnatomy,
            selectedRay = state.keyCriteria.rayVisibility,
            selectedTyloses = state.keyCriteria.tyloses,
            hasActiveFilters = state.keyCriteria.activeFilterCount > 0 || state.keyCriteria.query.isNotBlank(),
            onTogglePore = onTogglePore,
            onToggleRay = onToggleRay,
            onToggleTyloses = onToggleTyloses,
            onClearFilters = onClearFilters,
        )

        if (state.atlasMatches.isEmpty()) {
            AtlasEmptyCard(onClearFilters = onClearFilters)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("atlas_species_list"),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.atlasMatches, key = { it.species.id }) { item ->
                    SpeciesSpecimenCard(
                        species = item.species,
                        onClick = { onSelectSpecies(item.species) },
                    )
                }
            }
        }
    }

    state.selectedSpecies?.let { selected ->
        SpeciesMonographSheet(
            species = selected,
            onDismiss = onCloseMonograph,
            onSimulate = { onSimulateSpecies(selected) },
            onShareText = { onShareSpeciesText(selected) },
            onExportPdf = { onExportSpeciesPdf(selected) },
            onSelectLookalike = onSelectSpecies,
        )
    }
}

@Composable
private fun AtlasEmptyCard(onClearFilters: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.atlas_empty_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.atlas_empty_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onClearFilters,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.atlas_clear_filters))
            }
        }
    }
}

@Composable
private fun AtlasFilterStrip(
    selectedPore: PoreAnatomy?,
    selectedRay: RayVisibility?,
    selectedTyloses: TylosesPresence?,
    hasActiveFilters: Boolean,
    onTogglePore: (PoreAnatomy) -> Unit,
    onToggleRay: (RayVisibility) -> Unit,
    onToggleTyloses: (TylosesPresence) -> Unit,
    onClearFilters: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilterChip(
            selected = selectedPore == PoreAnatomy.RING_POROUS,
            onClick = { onTogglePore(PoreAnatomy.RING_POROUS) },
            label = { Text(stringResource(R.string.filter_ring_porous)) },
            modifier = Modifier.testTag("chip_atlas_ring"),
        )
        FilterChip(
            selected = selectedPore == PoreAnatomy.DIFFUSE_POROUS,
            onClick = { onTogglePore(PoreAnatomy.DIFFUSE_POROUS) },
            label = { Text(stringResource(R.string.filter_diffuse_porous)) },
            modifier = Modifier.testTag("chip_atlas_diffuse"),
        )
        FilterChip(
            selected = selectedPore == PoreAnatomy.SEMI_RING_POROUS,
            onClick = { onTogglePore(PoreAnatomy.SEMI_RING_POROUS) },
            label = { Text(stringResource(R.string.filter_semi_ring)) },
        )
        FilterChip(
            selected = selectedPore == PoreAnatomy.NON_POROUS_SOFTWOOD,
            onClick = { onTogglePore(PoreAnatomy.NON_POROUS_SOFTWOOD) },
            label = { Text(stringResource(R.string.filter_softwood)) },
        )
        FilterChip(
            selected = selectedRay == RayVisibility.BROAD_CONSPICUOUS,
            onClick = { onToggleRay(RayVisibility.BROAD_CONSPICUOUS) },
            label = { Text(stringResource(R.string.filter_broad_rays)) },
            modifier = Modifier.testTag("chip_atlas_broad_rays"),
        )
        FilterChip(
            selected = selectedTyloses == TylosesPresence.ABUNDANT,
            onClick = { onToggleTyloses(TylosesPresence.ABUNDANT) },
            label = { Text(stringResource(R.string.filter_tyloses_abundant)) },
            modifier = Modifier.testTag("chip_atlas_tyloses"),
        )
        if (hasActiveFilters) {
            TextButton(
                onClick = onClearFilters,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_atlas_reset_key"),
            ) {
                Text(stringResource(R.string.atlas_clear_filters))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpeciesSpecimenCard(
    species: WoodSpecies,
    onClick: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("species_card_${species.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(species.heartwoodColorHex), shape = MaterialTheme.shapes.small)
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = species.commonName,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    if (species.sensitizerLevel == SensitizerLevel.TOXIC_SILICA ||
                        species.sensitizerLevel == SensitizerLevel.SENSITIZER
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Text(
                    text = species.scientificName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.atlas_janka_fmt, species.jankaLbf),
                        style = TabularMetricStyle,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.atlas_sg_fmt, species.specificGravity),
                        style = TabularMetricStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(
                            R.string.atlas_shrink_fmt,
                            species.tangentialShrinkagePct,
                            species.radialShrinkagePct,
                        ),
                        style = TabularMetricStyle,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SpeciesMonographSheet(
    species: WoodSpecies,
    onDismiss: () -> Unit,
    onSimulate: () -> Unit,
    onShareText: () -> Unit,
    onExportPdf: () -> Unit,
    onSelectLookalike: (WoodSpecies) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .semantics { testTagsAsResourceId = true }
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .testTag("species_monograph_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(species.commonName, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "${species.scientificName} · ${species.family}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricChip(stringResource(R.string.atlas_janka_fmt, species.jankaLbf))
                MetricChip(stringResource(R.string.atlas_sg_fmt, species.specificGravity))
                MetricChip(
                    stringResource(
                        R.string.atlas_shrink_fmt,
                        species.tangentialShrinkagePct,
                        species.radialShrinkagePct,
                    ),
                )
            }

            MonographActionButtons(
                onSimulate = onSimulate,
                onShareText = onShareText,
                onExportPdf = onExportPdf,
            )

            HorizontalDivider()
            MonographDetailsBody(species = species, onSelectLookalike = onSelectLookalike)
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonographDetailsBody(
    species: WoodSpecies,
    onSelectLookalike: (WoodSpecies) -> Unit,
) {
    Text(stringResource(R.string.monograph_macro_section), style = MaterialTheme.typography.titleMedium)
    Text(species.macroSummary, style = MaterialTheme.typography.bodyLarge)

    Text(stringResource(R.string.monograph_safety_section), style = MaterialTheme.typography.titleMedium)
    Text(
        "${species.sensitizerLevel.name}: ${species.sensitizerNotes}",
        style = MaterialTheme.typography.bodyMedium,
        color = if (species.sensitizerLevel == SensitizerLevel.NONE) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.error
        },
    )

    Text(stringResource(R.string.monograph_workability_section), style = MaterialTheme.typography.titleMedium)
    Text(species.workabilityNotes, style = MaterialTheme.typography.bodyMedium)

    val lookalikes = species.lookalikeIds.mapNotNull { XylariumCatalog.findById(it) }
    if (lookalikes.isNotEmpty()) {
        Text(
            stringResource(R.string.monograph_lookalikes_section),
            style = MaterialTheme.typography.titleMedium,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            lookalikes.forEach { other ->
                FilterChip(
                    selected = false,
                    onClick = { onSelectLookalike(other) },
                    label = { Text(other.commonName) },
                )
            }
        }
    }
}

@Composable
private fun MonographActionButtons(
    onSimulate: () -> Unit,
    onShareText: () -> Unit,
    onExportPdf: () -> Unit,
) {
    Button(
        onClick = onSimulate,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("btn_monograph_simulate"),
    ) {
        Text(stringResource(R.string.monograph_simulate_btn))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onShareText,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_monograph_share_text"),
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(stringResource(R.string.monograph_share_text_btn))
        }
        OutlinedButton(
            onClick = onExportPdf,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_monograph_export_pdf"),
        ) {
            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(stringResource(R.string.monograph_export_pdf_btn))
        }
    }
}

@Composable
private fun MetricChip(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text = text,
            style = TabularMetricStyle,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}
