package com.northfield.grainspec.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.grainspec.data.billing.PlayBillingRepository
import com.northfield.grainspec.data.local.GrainSpecDatabase
import com.northfield.grainspec.data.local.LumberLotEntity
import com.northfield.grainspec.data.local.MoistureReadingEntity
import com.northfield.grainspec.data.remote.TimberVisionAiRepository
import com.northfield.grainspec.data.remote.WorkshopCloudSyncRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GrainSpecRepositoriesTest {
    private lateinit var context: Context
    private lateinit var db: GrainSpecDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, GrainSpecDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun upsertLotPreservesCascadeChildReadings() = runTest {
        val dao = db.grainSpecDao()
        val id = dao.upsertLot(
            LumberLotEntity(
                lotCode = "LOT-01",
                speciesId = "white_oak",
                speciesName = "White Oak",
                boardFeet = 40.0,
                moisturePct = 9.0,
                thicknessMm = 25.4,
                widthMm = 200.0,
                defectTag = "Clear FAS",
                kilnStatus = "Kiln Dried",
                notes = "Initial",
                updatedAtEpochMs = 100L,
            ),
        )
        dao.insertReading(
            MoistureReadingEntity(
                lotId = id,
                moisturePct = 9.0,
                ambientRhPct = 45,
                note = "Day 1",
                recordedAtEpochMs = 101L,
            ),
        )

        dao.upsertLot(
            LumberLotEntity(
                id = id,
                lotCode = "LOT-01",
                speciesId = "white_oak",
                speciesName = "White Oak",
                boardFeet = 40.0,
                moisturePct = 8.5,
                thicknessMm = 25.4,
                widthMm = 200.0,
                defectTag = "Clear FAS",
                kilnStatus = "Kiln Dried",
                notes = "Acclimated",
                updatedAtEpochMs = 200L,
            ),
        )

        val readings = dao.observeReadingsForLot(id).first()
        assertEquals(1, readings.size)
        assertEquals("Acclimated", dao.getAllLots().first().notes)
    }

    @Test
    fun aiRepositoryFallsBackOfflineCleanly() = runTest {
        val aiRepo = TimberVisionAiRepository(context)
        val diag = aiRepo.analyzeLumberPhoto(
            bitmap = null,
            macroHintSpeciesId = "cocobolo",
            isProActive = false,
        )
        assertFalse(diag.poweredByGemini)
        assertEquals("cocobolo", diag.primarySpeciesId)
        assertTrue(diag.sensitizerAlert.contains("TOXIC_SILICA"))
    }

    @Test
    fun billingPreviewAndCloudRepositoryDegradeGracefullyOffline() = runTest {
        val billing = PlayBillingRepository(context) { }
        assertFalse(billing.state.value.isEffectivePro)
        billing.setProPreview(true)
        assertTrue(billing.state.value.isEffectivePro)
        billing.release()

        val cloud = WorkshopCloudSyncRepository(context)
        cloud.refreshAuthState()
        val syncResult = cloud.syncLotsToFirestore(emptyList())
        assertTrue(syncResult.isFailure)
    }
}
