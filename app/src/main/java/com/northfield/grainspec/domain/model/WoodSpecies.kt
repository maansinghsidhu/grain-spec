package com.northfield.grainspec.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class PoreAnatomy {
    RING_POROUS,
    DIFFUSE_POROUS,
    SEMI_RING_POROUS,
    NON_POROUS_SOFTWOOD,
}

@Serializable
enum class RayVisibility {
    BROAD_CONSPICUOUS,
    MEDIUM_VISIBLE_10X,
    FINE_BARELY_VISIBLE,
}

@Serializable
enum class TylosesPresence {
    ABUNDANT,
    OCCASIONAL,
    ABSENT,
}

@Serializable
enum class OriginRegion {
    NORTH_AMERICA,
    EUROPE,
    TROPICAL_AMERICAS,
    AFRICA,
    ASIA_OCEANIA,
}

@Serializable
enum class HeartwoodTone {
    PALE_CREAM,
    GOLDEN_AMBER,
    REDDISH_BROWN,
    CHOCOLATE_DARK,
    VIOLET_EXOTIC,
    EBONY_BLACK,
}

@Serializable
enum class SensitizerLevel {
    NONE,
    MILD_IRRITANT,
    SENSITIZER,
    TOXIC_SILICA,
}

@Serializable
data class WoodSpecies(
    val id: String,
    val commonName: String,
    val scientificName: String,
    val family: String,
    val origin: OriginRegion,
    val tone: HeartwoodTone,
    val poreAnatomy: PoreAnatomy,
    val rayVisibility: RayVisibility,
    val tyloses: TylosesPresence,
    val jankaLbf: Int,
    val specificGravity: Double,
    val tangentialShrinkagePct: Double,
    val radialShrinkagePct: Double,
    val heartwoodColorHex: Long,
    val silicaContent: Boolean,
    val sensitizerLevel: SensitizerLevel,
    val sensitizerNotes: String,
    val macroSummary: String,
    val workabilityNotes: String,
    val lookalikeIds: List<String> = emptyList(),
)
