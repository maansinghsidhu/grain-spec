package com.northfield.grainspec.domain

import com.northfield.grainspec.domain.catalog.XylariumCatalog
import com.northfield.grainspec.domain.engine.BoardDefectTriageCatalog
import com.northfield.grainspec.domain.engine.CuppingRisk
import com.northfield.grainspec.domain.engine.GrainCut
import com.northfield.grainspec.domain.engine.MoistureMovementCalculator
import com.northfield.grainspec.domain.engine.StabilityRating
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoistureMovementAndDefectTest {

    @Test
    fun flatsawnExpandsMoreThanQuartersawnForPositiveEmcDelta() {
        val whiteOak = XylariumCatalog.findById("white_oak")!!
        val flat = MoistureMovementCalculator.calculate(
            species = whiteOak,
            boardWidthMm = 200.0,
            initialEmcPct = 8.0,
            targetEmcPct = 14.0,
            grainCut = GrainCut.FLATSAWN_TANGENTIAL,
        )
        val quarter = MoistureMovementCalculator.calculate(
            species = whiteOak,
            boardWidthMm = 200.0,
            initialEmcPct = 8.0,
            targetEmcPct = 14.0,
            grainCut = GrainCut.QUARTERSAVN_RADIAL,
        )

        assertTrue(flat.deltaWidthMm > quarter.deltaWidthMm)
        assertTrue(flat.deltaWidthMm > 3.5)
        assertEquals(flat.deltaWidthMm / 25.4, flat.deltaWidthInches, 0.0001)
    }

    @Test
    fun negativeEmcDeltaProducesNegativeShrinkageAndClampsInputs() {
        val walnut = XylariumCatalog.findById("black_walnut")!!
        val result = MoistureMovementCalculator.calculate(
            species = walnut,
            boardWidthMm = 5000.0,
            initialEmcPct = 25.0,
            targetEmcPct = 2.0,
            grainCut = GrainCut.RIFT_MIXED,
        )
        assertEquals(2500.0, result.boardWidthMm, 0.01)
        assertEquals(22.0, result.initialEmcPct, 0.01)
        assertEquals(4.0, result.targetEmcPct, 0.01)
        assertTrue(result.deltaWidthMm < 0.0)
    }

    @Test
    fun mahoganyShowsExcellentStabilityWhileBeechShowsElevatedCuppingRisk() {
        val mahogany = XylariumCatalog.findById("genuine_mahogany")!!
        val beech = XylariumCatalog.findById("american_beech")!!

        val mahogCalc = MoistureMovementCalculator.calculate(
            species = mahogany,
            boardWidthMm = 180.0,
            initialEmcPct = 8.0,
            targetEmcPct = 10.0,
            grainCut = GrainCut.QUARTERSAVN_RADIAL,
        )
        val beechCalc = MoistureMovementCalculator.calculate(
            species = beech,
            boardWidthMm = 300.0,
            initialEmcPct = 6.0,
            targetEmcPct = 14.0,
            grainCut = GrainCut.FLATSAWN_TANGENTIAL,
        )

        assertEquals(StabilityRating.EXCELLENT, mahogCalc.stabilityRating)
        assertEquals(CuppingRisk.LOW, mahogCalc.cuppingRisk)
        assertEquals(StabilityRating.HIGH_MOVEMENT, beechCalc.stabilityRating)
        assertEquals(CuppingRisk.ELEVATED, beechCalc.cuppingRisk)
    }

    @Test
    fun defectTriageCatalogCoversAllRequiredMillDefects() {
        val ids = BoardDefectTriageCatalog.guides.map { it.id }.toSet()
        assertTrue("end_check" in ids)
        assertTrue("wane" in ids)
        assertTrue("windshake" in ids)
        assertTrue("case_hardening" in ids)
        assertTrue("powderpost_holes" in ids)
        assertTrue(BoardDefectTriageCatalog.guides.all { it.salvageYieldPct in 10..100 })
    }
}
