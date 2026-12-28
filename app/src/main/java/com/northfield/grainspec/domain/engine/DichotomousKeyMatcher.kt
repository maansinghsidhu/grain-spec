package com.northfield.grainspec.domain.engine

import com.northfield.grainspec.domain.catalog.XylariumCatalog
import com.northfield.grainspec.domain.model.HeartwoodTone
import com.northfield.grainspec.domain.model.OriginRegion
import com.northfield.grainspec.domain.model.PoreAnatomy
import com.northfield.grainspec.domain.model.RayVisibility
import com.northfield.grainspec.domain.model.TylosesPresence
import com.northfield.grainspec.domain.model.WoodSpecies

data class MacroKeyCriteria(
    val poreAnatomy: PoreAnatomy? = null,
    val rayVisibility: RayVisibility? = null,
    val tyloses: TylosesPresence? = null,
    val origin: OriginRegion? = null,
    val tone: HeartwoodTone? = null,
    val query: String = "",
    val excludeSensitizers: Boolean = false,
) {
    val activeFilterCount: Int
        get() = listOfNotNull(poreAnatomy, rayVisibility, tyloses, origin, tone).size +
            if (excludeSensitizers) 1 else 0
}

data class KeyMatchResult(
    val species: WoodSpecies,
    val matchScore: Int,
    val matchedTraits: List<String>,
)

object DichotomousKeyMatcher {

    fun match(
        criteria: MacroKeyCriteria,
        catalog: List<WoodSpecies> = XylariumCatalog.allSpecies,
    ): List<KeyMatchResult> {
        val trimmedQuery = criteria.query.trim().lowercase()

        return catalog.asSequence()
            .filter { species ->
                (!criteria.excludeSensitizers || !species.silicaContent) &&
                    matchesQuery(species, trimmedQuery) &&
                    (criteria.poreAnatomy == null || species.poreAnatomy == criteria.poreAnatomy) &&
                    (criteria.rayVisibility == null || species.rayVisibility == criteria.rayVisibility) &&
                    (criteria.tyloses == null || species.tyloses == criteria.tyloses) &&
                    (criteria.origin == null || species.origin == criteria.origin) &&
                    (criteria.tone == null || species.tone == criteria.tone)
            }
            .map { species -> scoreMatch(species, criteria, trimmedQuery) }
            .sortedWith(compareByDescending<KeyMatchResult> { it.matchScore }.thenBy { it.species.commonName })
            .toList()
    }

    private fun matchesQuery(species: WoodSpecies, query: String): Boolean {
        if (query.isEmpty()) return true
        return species.commonName.lowercase().contains(query) ||
            species.scientificName.lowercase().contains(query) ||
            species.family.lowercase().contains(query) ||
            species.macroSummary.lowercase().contains(query)
    }

    private fun scoreMatch(
        species: WoodSpecies,
        criteria: MacroKeyCriteria,
        query: String,
    ): KeyMatchResult {
        var score = 60
        val traits = mutableListOf<String>()

        if (criteria.poreAnatomy == species.poreAnatomy) {
            score += 12
            traits += species.poreAnatomy.name
        }
        if (criteria.rayVisibility == species.rayVisibility) {
            score += 8
            traits += species.rayVisibility.name
        }
        if (criteria.tyloses == species.tyloses) {
            score += 8
            traits += species.tyloses.name
        }
        if (criteria.tone == species.tone) {
            score += 6
            traits += species.tone.name
        }
        if (criteria.origin == species.origin) {
            score += 6
            traits += species.origin.name
        }
        if (query.isNotEmpty() && species.commonName.lowercase().startsWith(query)) {
            score += 10
        }

        return KeyMatchResult(
            species = species,
            matchScore = score.coerceAtMost(100),
            matchedTraits = traits,
        )
    }
}
