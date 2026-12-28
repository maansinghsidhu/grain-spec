package com.northfield.grainspec.domain.engine

import com.northfield.grainspec.domain.model.WoodSpecies
import kotlin.math.abs

enum class GrainCut {
    FLATSAWN_TANGENTIAL,
    QUARTERSAVN_RADIAL,
    RIFT_MIXED,
}

enum class StabilityRating {
    EXCELLENT,
    MODERATE,
    HIGH_MOVEMENT,
}

enum class CuppingRisk {
    LOW,
    MODERATE,
    ELEVATED,
}

data class MovementCalculationResult(
    val species: WoodSpecies,
    val boardWidthMm: Double,
    val initialEmcPct: Double,
    val targetEmcPct: Double,
    val deltaEmcPct: Double,
    val grainCut: GrainCut,
    val activeShrinkagePct: Double,
    val deltaWidthMm: Double,
    val deltaWidthInches: Double,
    val trRatio: Double,
    val stabilityRating: StabilityRating,
    val cuppingRisk: CuppingRisk,
)

data class SpeciesComparison(
    val primary: WoodSpecies,
    val secondary: WoodSpecies,
    val jankaDeltaLbf: Int,
    val jankaRatio: Double,
    val specificGravityDelta: Double,
    val tangentialDeltaPct: Double,
)

object MoistureMovementCalculator {
    private const val FIBER_SATURATION_POINT_PCT = 28.0
    private const val MM_PER_INCH = 25.4
    private const val MIN_BOARD_WIDTH_MM = 10.0
    private const val MAX_BOARD_WIDTH_MM = 2500.0
    private const val MIN_EMC_PCT = 4.0
    private const val MAX_EMC_PCT = 22.0

    fun calculate(
        species: WoodSpecies,
        boardWidthMm: Double,
        initialEmcPct: Double,
        targetEmcPct: Double,
        grainCut: GrainCut,
    ): MovementCalculationResult {
        val safeWidth = boardWidthMm.coerceIn(MIN_BOARD_WIDTH_MM, MAX_BOARD_WIDTH_MM)
        val safeInitial = initialEmcPct.coerceIn(MIN_EMC_PCT, MAX_EMC_PCT)
        val safeTarget = targetEmcPct.coerceIn(MIN_EMC_PCT, MAX_EMC_PCT)
        val deltaEmc = safeTarget - safeInitial

        val activeShrinkage = when (grainCut) {
            GrainCut.FLATSAWN_TANGENTIAL -> species.tangentialShrinkagePct
            GrainCut.QUARTERSAVN_RADIAL -> species.radialShrinkagePct
            GrainCut.RIFT_MIXED -> (species.tangentialShrinkagePct + species.radialShrinkagePct) / 2.0
        }

        val coeffPerPctEmc = (activeShrinkage / 100.0) / FIBER_SATURATION_POINT_PCT
        val deltaWidthMm = safeWidth * coeffPerPctEmc * deltaEmc
        val deltaWidthInches = deltaWidthMm / MM_PER_INCH
        val trRatio = species.tangentialShrinkagePct / species.radialShrinkagePct.coerceAtLeast(0.5)

        return MovementCalculationResult(
            species = species,
            boardWidthMm = safeWidth,
            initialEmcPct = safeInitial,
            targetEmcPct = safeTarget,
            deltaEmcPct = deltaEmc,
            grainCut = grainCut,
            activeShrinkagePct = activeShrinkage,
            deltaWidthMm = deltaWidthMm,
            deltaWidthInches = deltaWidthInches,
            trRatio = trRatio,
            stabilityRating = classifyStability(trRatio, species.tangentialShrinkagePct),
            cuppingRisk = classifyCuppingRisk(grainCut, trRatio, abs(deltaWidthMm)),
        )
    }

    private fun classifyStability(trRatio: Double, tangentialPct: Double): StabilityRating = when {
        trRatio <= 1.55 && tangentialPct <= 6.5 -> StabilityRating.EXCELLENT
        trRatio <= 2.0 && tangentialPct <= 9.0 -> StabilityRating.MODERATE
        else -> StabilityRating.HIGH_MOVEMENT
    }

    private fun classifyCuppingRisk(grainCut: GrainCut, trRatio: Double, absDeltaMm: Double): CuppingRisk = when {
        grainCut == GrainCut.QUARTERSAVN_RADIAL && absDeltaMm < 1.5 -> CuppingRisk.LOW
        trRatio > 2.0 && absDeltaMm >= 1.5 -> CuppingRisk.ELEVATED
        absDeltaMm >= 2.5 -> CuppingRisk.ELEVATED
        absDeltaMm >= 0.9 -> CuppingRisk.MODERATE
        else -> CuppingRisk.LOW
    }

    fun compareSpecies(primary: WoodSpecies, secondary: WoodSpecies): SpeciesComparison {
        val ratio = primary.jankaLbf.toDouble() / secondary.jankaLbf.coerceAtLeast(1).toDouble()
        return SpeciesComparison(
            primary = primary,
            secondary = secondary,
            jankaDeltaLbf = primary.jankaLbf - secondary.jankaLbf,
            jankaRatio = ratio,
            specificGravityDelta = primary.specificGravity - secondary.specificGravity,
            tangentialDeltaPct = primary.tangentialShrinkagePct - secondary.tangentialShrinkagePct,
        )
    }
}
