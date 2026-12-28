package com.northfield.grainspec.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.northfield.grainspec.R
import com.northfield.grainspec.data.remote.TimberAiDiagnosis
import com.northfield.grainspec.domain.catalog.XylariumCatalog
import com.northfield.grainspec.domain.model.PoreAnatomy
import com.northfield.grainspec.domain.model.WoodSpecies
import com.northfield.grainspec.ui.components.LoupeReticleOverlay
import com.northfield.grainspec.ui.state.GrainSpecUiState
import com.northfield.grainspec.ui.theme.TabularMetricStyle

@Composable
private fun rememberCameraPermissionState(): Pair<Boolean, () -> Unit> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasCameraPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA,
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
    }

    return hasCameraPermission to { launcher.launch(Manifest.permission.CAMERA) }
}

@Composable
fun LoupeScreen(
    state: GrainSpecUiState,
    onZoomChange: (Float) -> Unit,
    onToggleTorch: () -> Unit,
    onPhotoSelected: (Bitmap, String) -> Unit,
    onRunInspection: (String) -> Unit,
    onTogglePoreFilter: (PoreAnatomy) -> Unit,
    onOpenAtlas: () -> Unit,
    onOpenMonograph: (WoodSpecies) -> Unit,
    onSimulateSpecies: (WoodSpecies) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val (hasCameraPermission, requestCameraPermission) = rememberCameraPermissionState()
    var selectedSampleSpeciesId by rememberSaveable { mutableStateOf(state.movement.selectedSpecies.id) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()?.let { bmp ->
                onPhotoSelected(bmp, uri.lastPathSegment ?: "Picked Photo")
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("loupe_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(text = stringResource(R.string.loupe_title), style = MaterialTheme.typography.headlineMedium)
        Text(
            text = stringResource(R.string.loupe_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        LoupeViewportCard(
            hasCameraPermission = hasCameraPermission,
            zoomRatio = state.loupe.zoomRatio,
            torchEnabled = state.loupe.torchEnabled,
            activePhotoLabel = state.loupe.activePhotoLabel,
            onRequestPermission = requestCameraPermission,
            onToggleTorch = onToggleTorch,
        )

        LoupeControlsCard(
            zoomRatio = state.loupe.zoomRatio,
            isAnalyzing = state.loupe.isAnalyzing,
            onZoomChange = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onZoomChange(it)
            },
            onPickPhoto = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            onInspect = { onRunInspection(selectedSampleSpeciesId) },
        )

        state.loupe.lastDiagnosis?.let { diagnosis ->
            DiagnosisResultCard(
                diagnosis = diagnosis,
                isPro = state.billing.isEffectivePro,
                onOpenMonograph = onOpenMonograph,
                onSimulateSpecies = onSimulateSpecies,
                onOpenPaywall = onOpenPaywall,
            )
        }

        QuickKeyCard(
            selectedPore = state.keyCriteria.poreAnatomy,
            candidateSpecies = state.atlasMatches.take(4).map { it.species },
            selectedSampleSpeciesId = selectedSampleSpeciesId,
            onSelectSampleSpecies = { selectedSampleSpeciesId = it.id },
            onTogglePoreFilter = onTogglePoreFilter,
            onOpenAtlas = onOpenAtlas,
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun LoupeViewportCard(
    hasCameraPermission: Boolean,
    zoomRatio: Float,
    torchEnabled: Boolean,
    activePhotoLabel: String?,
    onRequestPermission: () -> Unit,
    onToggleTorch: () -> Unit,
) {
    val viewportModifier = if (hasCameraPermission) {
        Modifier.fillMaxWidth().height(256.dp)
    } else {
        Modifier.fillMaxWidth().heightIn(min = 256.dp)
    }
    Box(
        modifier = viewportModifier
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = MaterialTheme.shapes.large,
            ),
    ) {
        if (hasCameraPermission) {
            CameraXLoupePreview(
                zoomRatio = zoomRatio,
                torchEnabled = torchEnabled,
                modifier = Modifier.matchParentSize(),
            )
        } else {
            CameraPermissionFallback(
                activePhotoLabel = activePhotoLabel,
                onRequestPermission = onRequestPermission,
            )
        }

        LoupeReticleOverlay(
            zoomRatio = zoomRatio,
            modifier = Modifier.matchParentSize(),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                shape = MaterialTheme.shapes.small,
            ) {
                Text(
                    text = "%.1fx · mm".format(zoomRatio),
                    style = TabularMetricStyle,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
            IconButton(
                onClick = onToggleTorch,
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        shape = MaterialTheme.shapes.small,
                    )
                    .testTag("btn_loupe_torch"),
            ) {
                Icon(
                    imageVector = if (torchEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    contentDescription = stringResource(R.string.cd_torch_toggle),
                    tint = if (torchEnabled) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
            }
        }
    }
}

@Composable
private fun CameraPermissionFallback(
    activePhotoLabel: String?,
    onRequestPermission: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 64.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Rounded.CameraAlt,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(32.dp),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.loupe_permission_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = activePhotoLabel ?: stringResource(R.string.loupe_permission_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onRequestPermission,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_grant_camera"),
        ) {
            Text(stringResource(R.string.loupe_grant_camera))
        }
    }
}

@Composable
private fun CameraXLoupePreview(
    zoomRatio: Float,
    torchEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lifecycleOwner) {
        val future = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        future.addListener(
            {
                runCatching {
                    val provider = future.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    provider.unbindAll()
                    boundCamera = provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                    )
                }
            },
            executor,
        )
        onDispose {
            if (future.isDone) {
                runCatching { future.get().unbindAll() }
            }
        }
    }

    LaunchedEffect(boundCamera, zoomRatio, torchEnabled) {
        boundCamera?.let { cam ->
            runCatching {
                val linear = ((zoomRatio - 1f) / 9f).coerceIn(0f, 1f)
                cam.cameraControl.setLinearZoom(linear)
                cam.cameraControl.enableTorch(torchEnabled)
            }
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LoupeControlsCard(
    zoomRatio: Float,
    isAnalyzing: Boolean,
    onZoomChange: (Float) -> Unit,
    onPickPhoto: () -> Unit,
    onInspect: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.loupe_zoom_label, zoomRatio),
                style = MaterialTheme.typography.labelLarge,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(1f, 3f, 5f, 10f).forEach { preset ->
                    FilterChip(
                        selected = kotlin.math.abs(zoomRatio - preset) < 0.3f,
                        onClick = { onZoomChange(preset) },
                        label = { Text("${preset.toInt()}x", style = TabularMetricStyle) },
                        modifier = Modifier.testTag("chip_zoom_${preset.toInt()}x"),
                    )
                }
            }

            Slider(
                value = zoomRatio,
                onValueChange = onZoomChange,
                valueRange = 1f..10f,
                modifier = Modifier.testTag("slider_loupe_zoom"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onPickPhoto,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_pick_photo"),
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.loupe_pick_photo))
                }
                Button(
                    onClick = onInspect,
                    enabled = !isAnalyzing,
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_inspect_end_grain"),
                ) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    }
                    Spacer(Modifier.size(6.dp))
                    Text(
                        if (isAnalyzing) {
                            stringResource(R.string.loupe_analyzing)
                        } else {
                            stringResource(R.string.loupe_inspect_sample)
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickKeyCard(
    selectedPore: PoreAnatomy?,
    candidateSpecies: List<WoodSpecies>,
    selectedSampleSpeciesId: String,
    onSelectSampleSpecies: (WoodSpecies) -> Unit,
    onTogglePoreFilter: (PoreAnatomy) -> Unit,
    onOpenAtlas: () -> Unit,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.loupe_quick_key_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                FilledTonalButton(
                    onClick = onOpenAtlas,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_open_atlas_from_loupe"),
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(stringResource(R.string.nav_atlas))
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = selectedPore == PoreAnatomy.RING_POROUS,
                    onClick = { onTogglePoreFilter(PoreAnatomy.RING_POROUS) },
                    label = { Text(stringResource(R.string.filter_ring_porous)) },
                    modifier = Modifier.testTag("chip_quick_ring"),
                )
                FilterChip(
                    selected = selectedPore == PoreAnatomy.DIFFUSE_POROUS,
                    onClick = { onTogglePoreFilter(PoreAnatomy.DIFFUSE_POROUS) },
                    label = { Text(stringResource(R.string.filter_diffuse_porous)) },
                    modifier = Modifier.testTag("chip_quick_diffuse"),
                )
                FilterChip(
                    selected = selectedPore == PoreAnatomy.NON_POROUS_SOFTWOOD,
                    onClick = { onTogglePoreFilter(PoreAnatomy.NON_POROUS_SOFTWOOD) },
                    label = { Text(stringResource(R.string.filter_softwood)) },
                    modifier = Modifier.testTag("chip_quick_softwood"),
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                candidateSpecies.forEach { sp ->
                    FilterChip(
                        selected = sp.id == selectedSampleSpeciesId,
                        onClick = { onSelectSampleSpecies(sp) },
                        label = { Text(sp.commonName) },
                        modifier = Modifier.testTag("chip_sample_${sp.id}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun DiagnosisResultCard(
    diagnosis: TimberAiDiagnosis,
    isPro: Boolean,
    onOpenMonograph: (WoodSpecies) -> Unit,
    onSimulateSpecies: (WoodSpecies) -> Unit,
    onOpenPaywall: () -> Unit,
) {
    val matched = XylariumCatalog.findById(diagnosis.primarySpeciesId)
        ?: XylariumCatalog.allSpecies.first()

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.testTag("loupe_diagnosis_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = diagnosis.primarySpeciesName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondary,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = if (diagnosis.poweredByGemini) {
                            stringResource(R.string.loupe_diagnosis_ai_tag)
                        } else {
                            stringResource(R.string.loupe_diagnosis_macro_tag)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = diagnosis.poreObservation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                text = diagnosis.lookalikeComparison,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = diagnosis.sensitizerAlert,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }

            DiagnosisActionsSection(
                matched = matched,
                isPro = isPro,
                onOpenMonograph = onOpenMonograph,
                onSimulateSpecies = onSimulateSpecies,
                onOpenPaywall = onOpenPaywall,
            )
        }
    }
}

@Composable
private fun DiagnosisActionsSection(
    matched: WoodSpecies,
    isPro: Boolean,
    onOpenMonograph: (WoodSpecies) -> Unit,
    onSimulateSpecies: (WoodSpecies) -> Unit,
    onOpenPaywall: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = { onOpenMonograph(matched) },
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_diagnosis_monograph"),
        ) {
            Text(stringResource(R.string.loupe_open_monograph))
        }
        OutlinedButton(
            onClick = { onSimulateSpecies(matched) },
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_diagnosis_simulate"),
        ) {
            Text(stringResource(R.string.loupe_send_to_sim))
        }
    }

    if (!isPro) {
        OutlinedButton(
            onClick = onOpenPaywall,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_loupe_upgrade_pro"),
        ) {
            Text(stringResource(R.string.loupe_upgrade_ai_hint))
        }
    }
}
