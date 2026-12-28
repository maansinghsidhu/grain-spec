package com.northfield.grainspec.ui.state

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.grainspec.data.billing.BillingEntitlementState
import com.northfield.grainspec.data.billing.PlayBillingRepository
import com.northfield.grainspec.data.billing.ProPlanId
import com.northfield.grainspec.data.export.TimberSpecPdfGenerator
import com.northfield.grainspec.data.local.GrainSpecDatabase
import com.northfield.grainspec.data.local.InspectionAuditEntity
import com.northfield.grainspec.data.local.LumberLotEntity
import com.northfield.grainspec.data.local.MoistureReadingEntity
import com.northfield.grainspec.data.prefs.BenchPreferences
import com.northfield.grainspec.data.prefs.BenchPreferencesRepository
import com.northfield.grainspec.data.remote.CloudSyncStatus
import com.northfield.grainspec.data.remote.TimberAiDiagnosis
import com.northfield.grainspec.data.remote.TimberVisionAiRepository
import com.northfield.grainspec.data.remote.WorkshopCloudSyncRepository
import com.northfield.grainspec.domain.catalog.XylariumCatalog
import com.northfield.grainspec.domain.engine.BoardDefectGuide
import com.northfield.grainspec.domain.engine.BoardDefectTriageCatalog
import com.northfield.grainspec.domain.engine.DichotomousKeyMatcher
import com.northfield.grainspec.domain.engine.GrainCut
import com.northfield.grainspec.domain.engine.KeyMatchResult
import com.northfield.grainspec.domain.engine.MacroKeyCriteria
import com.northfield.grainspec.domain.engine.MoistureMovementCalculator
import com.northfield.grainspec.domain.engine.MovementCalculationResult
import com.northfield.grainspec.domain.engine.SpeciesComparison
import com.northfield.grainspec.domain.export.GrainSpecExporter
import com.northfield.grainspec.domain.export.LumberLotRecordExport
import com.northfield.grainspec.domain.model.HeartwoodTone
import com.northfield.grainspec.domain.model.OriginRegion
import com.northfield.grainspec.domain.model.PoreAnatomy
import com.northfield.grainspec.domain.model.RayVisibility
import com.northfield.grainspec.domain.model.TylosesPresence
import com.northfield.grainspec.domain.model.WoodSpecies
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class GrainWorkspace(val route: String) {
    LOUPE("loupe"),
    ATLAS("atlas"),
    MOVEMENT("movement"),
    SHOP_LOG("shoplog"),
}

data class LoupeUiState(
    val zoomRatio: Float = 1.0f,
    val torchEnabled: Boolean = false,
    val isAnalyzing: Boolean = false,
    val sharedPhotoUri: Uri? = null,
    val activePhotoLabel: String? = null,
    val lastDiagnosis: TimberAiDiagnosis? = null,
)

data class MovementUiState(
    val selectedSpecies: WoodSpecies = XylariumCatalog.findById("white_oak") ?: XylariumCatalog.allSpecies.first(),
    val compareSpecies: WoodSpecies = XylariumCatalog.findById("black_walnut") ?: XylariumCatalog.allSpecies.last(),
    val boardWidthMm: Double = 200.0,
    val initialEmcPct: Double = 8.0,
    val targetEmcPct: Double = 12.0,
    val grainCut: GrainCut = GrainCut.FLATSAWN_TANGENTIAL,
    val canvasAnatomy: PoreAnatomy = PoreAnatomy.RING_POROUS,
) {
    val calculation: MovementCalculationResult
        get() = MoistureMovementCalculator.calculate(
            species = selectedSpecies,
            boardWidthMm = boardWidthMm,
            initialEmcPct = initialEmcPct,
            targetEmcPct = targetEmcPct,
            grainCut = grainCut,
        )

    val comparison: SpeciesComparison
        get() = MoistureMovementCalculator.compareSpecies(selectedSpecies, compareSpecies)
}

data class LumberLotDraft(
    val lotCode: String,
    val species: WoodSpecies,
    val boardFeet: Double,
    val moisturePct: Double,
    val widthMm: Double,
    val thicknessMm: Double = 25.4,
    val kilnStatus: String = "Kiln Dried",
    val defectTag: String,
    val notes: String,
)

data class GrainSpecUiState(
    val activeWorkspace: GrainWorkspace = GrainWorkspace.LOUPE,
    val loupe: LoupeUiState = LoupeUiState(),
    val keyCriteria: MacroKeyCriteria = MacroKeyCriteria(),
    val atlasMatches: List<KeyMatchResult> = DichotomousKeyMatcher.match(MacroKeyCriteria()),
    val selectedSpecies: WoodSpecies? = null,
    val movement: MovementUiState = MovementUiState(),
    val defectGuides: List<BoardDefectGuide> = BoardDefectTriageCatalog.guides,
    val selectedDefect: BoardDefectGuide? = null,
    val lumberLots: List<LumberLotEntity> = emptyList(),
    val selectedLotId: Long? = null,
    val lotReadings: List<MoistureReadingEntity> = emptyList(),
    val inspectionAudits: List<InspectionAuditEntity> = emptyList(),
    val preferences: BenchPreferences = BenchPreferences(),
    val billing: BillingEntitlementState = BillingEntitlementState(),
    val cloudSync: CloudSyncStatus = CloudSyncStatus(),
    val showPaywallSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val transientBanner: String? = null,
)

@Suppress("TooManyFunctions")
class GrainSpecViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = GrainSpecDatabase.getInstance(application).grainSpecDao()
    private val prefsRepo = BenchPreferencesRepository(application)
    private val billingRepo = PlayBillingRepository(application) { enabled ->
        prefsRepo.setProPreviewEnabled(enabled)
    }
    private val aiRepo = TimberVisionAiRepository(application)
    private val cloudRepo = WorkshopCloudSyncRepository(application)

    private val _localState = MutableStateFlow(GrainSpecUiState())
    private var capturedBitmap: Bitmap? = null

    val uiState: StateFlow<GrainSpecUiState> = combine(
        _localState,
        dao.observeLots(),
        dao.observeInspections(),
        prefsRepo.preferencesFlow,
        combine(billingRepo.state, cloudRepo.status) { b, c -> b to c },
    ) { local, lots, audits, prefs, (billing, cloud) ->
        local.copy(
            lumberLots = lots,
            inspectionAudits = audits,
            preferences = prefs,
            billing = billing,
            cloudSync = cloud,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = _localState.value,
    )

    init {
        billingRepo.connectAndQuery()
        cloudRepo.refreshAuthState()
        viewModelScope.launch {
            val snapshot = prefsRepo.getSnapshot()
            billingRepo.applyCachedPreviewFlag(snapshot.proPreviewEnabled)
            val fav = XylariumCatalog.findById(snapshot.favoriteSpeciesId)
                ?: XylariumCatalog.allSpecies.first()
            _localState.update { state ->
                state.copy(
                    movement = state.movement.copy(
                        selectedSpecies = fav,
                        canvasAnatomy = fav.poreAnatomy,
                        boardWidthMm = snapshot.boardWidthMm,
                        initialEmcPct = snapshot.initialEmcPct,
                        targetEmcPct = snapshot.targetEmcPct,
                    ),
                )
            }
            seedInitialSampleLotIfEmpty(snapshot.seededSampleLot)
        }
    }

    private suspend fun seedInitialSampleLotIfEmpty(alreadySeeded: Boolean) {
        if (alreadySeeded) return
        val existingCount = withContext(Dispatchers.IO) { dao.countLots() }
        if (existingCount == 0) {
            withContext(Dispatchers.IO) {
                val lotId = dao.upsertLot(
                    LumberLotEntity(
                        lotCode = "LOT-WO-04",
                        speciesId = "white_oak",
                        speciesName = "White Oak",
                        boardFeet = 42.5,
                        moisturePct = 9.4,
                        thicknessMm = 25.4,
                        widthMm = 210.0,
                        defectTag = "End-Check",
                        kilnStatus = "Kiln Dried",
                        notes = "Quartersawn bench stock; wax-sealed ends.",
                        updatedAtEpochMs = System.currentTimeMillis(),
                    ),
                )
                dao.insertReading(
                    MoistureReadingEntity(
                        lotId = lotId,
                        moisturePct = 9.4,
                        ambientRhPct = 46,
                        note = "Bench delivery reading",
                        recordedAtEpochMs = System.currentTimeMillis(),
                    ),
                )
            }
        }
        prefsRepo.markSeededSampleLot()
    }

    fun onResumeLifecycle() {
        billingRepo.onResumeRefresh()
        cloudRepo.refreshAuthState()
    }

    fun selectWorkspace(workspace: GrainWorkspace) {
        _localState.update { it.copy(activeWorkspace = workspace) }
    }

    fun setZoomRatio(zoom: Float) {
        _localState.update {
            it.copy(loupe = it.loupe.copy(zoomRatio = zoom.coerceIn(1f, 10f)))
        }
    }

    fun toggleTorch() {
        _localState.update {
            it.copy(loupe = it.loupe.copy(torchEnabled = !it.loupe.torchEnabled))
        }
    }

    fun handleIncomingPhotoUri(uri: Uri) {
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
                }.getOrNull()
            }
            capturedBitmap = bitmap
            _localState.update {
                it.copy(
                    activeWorkspace = GrainWorkspace.LOUPE,
                    loupe = it.loupe.copy(
                        sharedPhotoUri = uri,
                        activePhotoLabel = uri.lastPathSegment ?: "Shared Lumber Photo",
                    ),
                )
            }
        }
    }

    fun setCapturedPhotoBitmap(bitmap: Bitmap, label: String) {
        capturedBitmap = bitmap
        _localState.update {
            it.copy(
                loupe = it.loupe.copy(activePhotoLabel = label),
            )
        }
    }

    fun runSampleOrLiveInspection(macroHintSpeciesId: String = "white_oak") {
        val currentState = uiState.value
        val isPro = currentState.billing.isEffectivePro
        viewModelScope.launch {
            _localState.update { it.copy(loupe = it.loupe.copy(isAnalyzing = true)) }
            val diagnosis = aiRepo.analyzeLumberPhoto(
                bitmap = capturedBitmap,
                macroHintSpeciesId = macroHintSpeciesId,
                isProActive = isPro,
            )
            withContext(Dispatchers.IO) {
                dao.insertInspection(
                    InspectionAuditEntity(
                        summaryTitle = diagnosis.primarySpeciesName,
                        matchedSpeciesId = diagnosis.primarySpeciesId,
                        confidenceLabel = diagnosis.confidenceLabel,
                        sensitizerAlert = diagnosis.sensitizerAlert,
                        defectNote = diagnosis.defectSeverity,
                        isAiPowered = diagnosis.poweredByGemini,
                        createdAtEpochMs = System.currentTimeMillis(),
                    ),
                )
            }
            _localState.update {
                it.copy(
                    loupe = it.loupe.copy(
                        isAnalyzing = false,
                        lastDiagnosis = diagnosis,
                    ),
                )
            }
        }
    }

    fun updateKeyQuery(query: String) {
        updateCriteria { it.copy(query = query) }
    }

    fun togglePoreFilter(anatomy: PoreAnatomy?) {
        updateCriteria { current ->
            current.copy(poreAnatomy = if (current.poreAnatomy == anatomy) null else anatomy)
        }
    }

    fun toggleRayFilter(ray: RayVisibility?) {
        updateCriteria { current ->
            current.copy(rayVisibility = if (current.rayVisibility == ray) null else ray)
        }
    }

    fun toggleTylosesFilter(tyloses: TylosesPresence?) {
        updateCriteria { current ->
            current.copy(tyloses = if (current.tyloses == tyloses) null else tyloses)
        }
    }

    fun toggleOriginFilter(origin: OriginRegion?) {
        updateCriteria { current ->
            current.copy(origin = if (current.origin == origin) null else origin)
        }
    }

    fun toggleToneFilter(tone: HeartwoodTone?) {
        updateCriteria { current ->
            current.copy(tone = if (current.tone == tone) null else tone)
        }
    }

    fun clearAllKeyFilters() {
        updateCriteria { MacroKeyCriteria() }
    }

    private fun updateCriteria(transform: (MacroKeyCriteria) -> MacroKeyCriteria) {
        _localState.update { state ->
            val updated = transform(state.keyCriteria)
            state.copy(
                keyCriteria = updated,
                atlasMatches = DichotomousKeyMatcher.match(updated),
            )
        }
    }

    fun openSpeciesMonograph(species: WoodSpecies?) {
        _localState.update { it.copy(selectedSpecies = species) }
    }

    fun loadSpeciesIntoMovement(species: WoodSpecies) {
        _localState.update { state ->
            state.copy(
                selectedSpecies = null,
                activeWorkspace = GrainWorkspace.MOVEMENT,
                movement = state.movement.copy(
                    selectedSpecies = species,
                    canvasAnatomy = species.poreAnatomy,
                ),
            )
        }
        viewModelScope.launch {
            val m = _localState.value.movement
            prefsRepo.updateMovementDefaults(
                speciesId = species.id,
                boardWidthMm = m.boardWidthMm,
                initialEmcPct = m.initialEmcPct,
                targetEmcPct = m.targetEmcPct,
            )
        }
    }

    fun setMovementCompareSpecies(species: WoodSpecies) {
        _localState.update { it.copy(movement = it.movement.copy(compareSpecies = species)) }
    }

    fun setMovementAnatomy(anatomy: PoreAnatomy) {
        _localState.update { it.copy(movement = it.movement.copy(canvasAnatomy = anatomy)) }
    }

    fun setMovementCut(cut: GrainCut) {
        _localState.update { it.copy(movement = it.movement.copy(grainCut = cut)) }
    }

    fun setMovementWidthMm(widthMm: Double) {
        _localState.update {
            it.copy(movement = it.movement.copy(boardWidthMm = widthMm.coerceIn(25.0, 1200.0)))
        }
    }

    fun setMovementEmcRange(initialPct: Double, targetPct: Double) {
        _localState.update {
            it.copy(
                movement = it.movement.copy(
                    initialEmcPct = initialPct.coerceIn(4.0, 20.0),
                    targetEmcPct = targetPct.coerceIn(4.0, 20.0),
                ),
            )
        }
    }

    fun selectDefectGuide(guide: BoardDefectGuide?) {
        _localState.update { it.copy(selectedDefect = guide) }
    }

    fun saveLumberLot(draft: LumberLotDraft) {
        val cleanCode = draft.lotCode.trim().take(48).ifBlank { "LOT-${System.currentTimeMillis() % 10000}" }
        val safeMc = draft.moisturePct.coerceIn(3.0, 80.0)
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val id = dao.upsertLot(
                    LumberLotEntity(
                        lotCode = cleanCode,
                        speciesId = draft.species.id,
                        speciesName = draft.species.commonName,
                        boardFeet = draft.boardFeet.coerceAtLeast(0.5),
                        moisturePct = safeMc,
                        thicknessMm = draft.thicknessMm.coerceIn(3.0, 250.0),
                        widthMm = draft.widthMm.coerceIn(10.0, 1500.0),
                        defectTag = draft.defectTag.take(48),
                        kilnStatus = draft.kilnStatus.take(48),
                        notes = draft.notes.trim().take(300),
                        updatedAtEpochMs = System.currentTimeMillis(),
                    ),
                )
                dao.insertReading(
                    MoistureReadingEntity(
                        lotId = id,
                        moisturePct = safeMc,
                        ambientRhPct = 45,
                        note = "Logged lot reading",
                        recordedAtEpochMs = System.currentTimeMillis(),
                    ),
                )
            }
            _localState.update { it.copy(transientBanner = "Saved $cleanCode") }
        }
    }

    fun addMoistureReading(lotId: Long, moisturePct: Double, ambientRhPct: Int, note: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                dao.insertReading(
                    MoistureReadingEntity(
                        lotId = lotId,
                        moisturePct = moisturePct.coerceIn(3.0, 80.0),
                        ambientRhPct = ambientRhPct.coerceIn(10, 95),
                        note = note.trim(),
                        recordedAtEpochMs = System.currentTimeMillis(),
                    ),
                )
            }
        }
    }

    fun deleteLot(lotId: Long) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { dao.deleteLot(lotId) }
        }
    }

    fun exportCsvString(): String {
        val records = uiState.value.lumberLots.map { it.toExport() }
        return GrainSpecExporter.exportLotsToCsv(records)
    }

    fun exportBackupJsonBytes(): ByteArray {
        val records = uiState.value.lumberLots.map { it.toExport() }
        return GrainSpecExporter.encodeBackupJson(records, System.currentTimeMillis()).encodeToByteArray()
    }

    fun importBackupJsonBytes(bytes: ByteArray) {
        viewModelScope.launch {
            val decoded = GrainSpecExporter.decodeBackupJson(bytes)
            decoded.fold(
                onSuccess = { payload ->
                    withContext(Dispatchers.IO) {
                        payload.lots.forEach { rec ->
                            dao.upsertLot(
                                LumberLotEntity(
                                    lotCode = rec.lotCode.trim().take(48).ifBlank { "LOT-IMP" },
                                    speciesId = rec.speciesId.trim().take(48),
                                    speciesName = rec.speciesName.trim().take(64),
                                    boardFeet = rec.boardFeet.coerceIn(0.5, 50_000.0),
                                    moisturePct = rec.moisturePct.coerceIn(3.0, 80.0),
                                    thicknessMm = rec.thicknessMm.coerceIn(3.0, 250.0),
                                    widthMm = rec.widthMm.coerceIn(10.0, 1500.0),
                                    defectTag = rec.defectTag.trim().take(48),
                                    kilnStatus = rec.kilnStatus.trim().take(48),
                                    notes = rec.notes.trim().take(300),
                                    updatedAtEpochMs = rec.updatedAtEpochMs,
                                ),
                            )
                        }
                    }
                    _localState.update { it.copy(transientBanner = "Imported ${payload.lots.size} lots.") }
                },
                onFailure = { err ->
                    _localState.update { it.copy(transientBanner = err.localizedMessage ?: "Import failed.") }
                },
            )
        }
    }

    fun generateSpecPdf(species: WoodSpecies, onReady: (Uri) -> Unit) {
        val current = uiState.value
        if (!current.billing.isEffectivePro) {
            setPaywallVisible(true)
            return
        }
        val movement = MoistureMovementCalculator.calculate(
            species = species,
            boardWidthMm = current.movement.boardWidthMm,
            initialEmcPct = current.movement.initialEmcPct,
            targetEmcPct = current.movement.targetEmcPct,
            grainCut = current.movement.grainCut,
        )
        val matchingLots = current.lumberLots.filter { it.speciesId == species.id }
        val lotSummary = if (matchingLots.isEmpty()) {
            "No active shop lot notes logged for ${species.commonName}."
        } else {
            matchingLots.joinToString(" | ") { "${it.lotCode} (${it.moisturePct}% MC, ${it.defectTag})" }
        }
        viewModelScope.launch {
            val result = TimberSpecPdfGenerator.generateSpeciesSpecPdf(
                context = getApplication(),
                species = species,
                movement = movement,
                lotNotes = lotSummary,
            )
            result.fold(
                onSuccess = onReady,
                onFailure = { err ->
                    _localState.update { it.copy(transientBanner = err.localizedMessage ?: "PDF export failed.") }
                },
            )
        }
    }

    fun setPaywallVisible(visible: Boolean) {
        _localState.update { it.copy(showPaywallSheet = visible) }
    }

    fun setSettingsVisible(visible: Boolean) {
        _localState.update { it.copy(showSettingsSheet = visible) }
    }

    fun toggleDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDynamicColorEnabled(enabled) }
    }

    fun toggleProPreview(enabled: Boolean) {
        billingRepo.setProPreview(enabled)
    }

    fun launchBillingPurchase(activity: Activity, plan: ProPlanId) {
        billingRepo.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        billingRepo.restorePurchases()
    }

    fun signInCloud(activity: Activity) {
        viewModelScope.launch {
            val res = cloudRepo.signInWithGoogle(activity)
            res.onFailure { err ->
                _localState.update {
                    it.copy(transientBanner = err.localizedMessage ?: "Sign-in unavailable.")
                }
            }
        }
    }

    fun signOutCloud() {
        cloudRepo.signOut()
    }

    fun syncCloudLots() {
        val current = uiState.value
        if (!current.billing.isEffectivePro) {
            setPaywallVisible(true)
            return
        }
        viewModelScope.launch {
            val records = current.lumberLots.map { it.toExport() }
            val result = cloudRepo.syncLotsToFirestore(records)
            if (result.isSuccess) {
                prefsRepo.setLastCloudSync(System.currentTimeMillis())
            }
        }
    }

    fun clearBanner() {
        _localState.update { it.copy(transientBanner = null) }
    }

    override fun onCleared() {
        super.onCleared()
        billingRepo.release()
    }

    private fun LumberLotEntity.toExport() = LumberLotRecordExport(
        id = id,
        lotCode = lotCode,
        speciesId = speciesId,
        speciesName = speciesName,
        boardFeet = boardFeet,
        moisturePct = moisturePct,
        thicknessMm = thicknessMm,
        widthMm = widthMm,
        defectTag = defectTag,
        kilnStatus = kilnStatus,
        notes = notes,
        updatedAtEpochMs = updatedAtEpochMs,
    )
}
