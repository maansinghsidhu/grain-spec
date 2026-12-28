package com.northfield.grainspec.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.benchDataStore: DataStore<Preferences> by preferencesDataStore(name = "grainspec_bench_prefs")

data class BenchPreferences(
    val dynamicColorEnabled: Boolean = false,
    val proPreviewEnabled: Boolean = false,
    val favoriteSpeciesId: String = "white_oak",
    val boardWidthMm: Double = 200.0,
    val initialEmcPct: Double = 8.0,
    val targetEmcPct: Double = 12.0,
    val lastCloudSyncEpochMs: Long = 0L,
    val seededSampleLot: Boolean = false,
)

class BenchPreferencesRepository(context: Context) {
    private val dataStore = context.applicationContext.benchDataStore

    val preferencesFlow: Flow<BenchPreferences> = dataStore.data.map { prefs ->
        BenchPreferences(
            dynamicColorEnabled = prefs[KEY_DYNAMIC_COLOR] ?: false,
            proPreviewEnabled = prefs[KEY_PRO_PREVIEW] ?: false,
            favoriteSpeciesId = prefs[KEY_FAVORITE_SPECIES] ?: "white_oak",
            boardWidthMm = prefs[KEY_BOARD_WIDTH_MM] ?: 200.0,
            initialEmcPct = prefs[KEY_INITIAL_EMC] ?: 8.0,
            targetEmcPct = prefs[KEY_TARGET_EMC] ?: 12.0,
            lastCloudSyncEpochMs = prefs[KEY_LAST_SYNC] ?: 0L,
            seededSampleLot = prefs[KEY_SEEDED_LOT] ?: false,
        )
    }

    suspend fun getSnapshot(): BenchPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun updateMovementDefaults(
        speciesId: String,
        boardWidthMm: Double,
        initialEmcPct: Double,
        targetEmcPct: Double,
    ) {
        withContext(Dispatchers.IO) {
            dataStore.edit { prefs ->
                prefs[KEY_FAVORITE_SPECIES] = speciesId
                prefs[KEY_BOARD_WIDTH_MM] = boardWidthMm
                prefs[KEY_INITIAL_EMC] = initialEmcPct
                prefs[KEY_TARGET_EMC] = targetEmcPct
            }
        }
    }

    suspend fun markSeededSampleLot() {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_SEEDED_LOT] = true }
        }
    }

    suspend fun setLastCloudSync(epochMs: Long) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_LAST_SYNC] = epochMs }
        }
    }

    private companion object {
        val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color_enabled")
        val KEY_PRO_PREVIEW = booleanPreferencesKey("pro_preview_enabled")
        val KEY_FAVORITE_SPECIES = stringPreferencesKey("favorite_species_id")
        val KEY_BOARD_WIDTH_MM = doublePreferencesKey("board_width_mm")
        val KEY_INITIAL_EMC = doublePreferencesKey("initial_emc_pct")
        val KEY_TARGET_EMC = doublePreferencesKey("target_emc_pct")
        val KEY_LAST_SYNC = longPreferencesKey("last_cloud_sync_ms")
        val KEY_SEEDED_LOT = booleanPreferencesKey("seeded_sample_lot")
    }
}
