package com.northfield.grainspec.domain

import com.northfield.grainspec.domain.catalog.XylariumCatalog
import com.northfield.grainspec.domain.engine.DichotomousKeyMatcher
import com.northfield.grainspec.domain.engine.MacroKeyCriteria
import com.northfield.grainspec.domain.model.PoreAnatomy
import com.northfield.grainspec.domain.model.RayVisibility
import com.northfield.grainspec.domain.model.TylosesPresence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class XylariumAndKeyTest {

    @Test
    fun catalogHasAtLeast85UniqueSpecies() {
        val all = XylariumCatalog.allSpecies
        assertTrue("Expected >= 85 species, got ${all.size}", all.size >= 85)
        assertEquals(all.size, all.map { it.id }.distinct().size)
        assertTrue(all.all { it.jankaLbf > 0 && it.specificGravity > 0.1 })
    }

    @Test
    fun dichotomousKeySeparatesWhiteOakFromRedOakByTyloses() {
        val results = DichotomousKeyMatcher.match(
            MacroKeyCriteria(
                poreAnatomy = PoreAnatomy.RING_POROUS,
                rayVisibility = RayVisibility.BROAD_CONSPICUOUS,
                tyloses = TylosesPresence.ABUNDANT,
            ),
        )
        val ids = results.map { it.species.id }
        assertTrue("white_oak" in ids)
        assertTrue("european_oak" in ids)
        assertFalse("red_oak" in ids)
    }

    @Test
    fun excludeSensitizersFiltersHighSilicaSpecies() {
        val results = DichotomousKeyMatcher.match(
            MacroKeyCriteria(excludeSensitizers = true),
        )
        val ids = results.map { it.species.id }
        assertFalse("teak" in ids)
        assertFalse("black_palm" in ids)
        assertTrue("hard_maple" in ids)
    }

    @Test
    fun queryMatchesScientificAndCommonNames() {
        val byLatin = DichotomousKeyMatcher.match(MacroKeyCriteria(query = "Quercus alba"))
        assertEquals("white_oak", byLatin.first().species.id)

        val byCommon = DichotomousKeyMatcher.match(MacroKeyCriteria(query = "Walnut"))
        assertTrue(byCommon.any { it.species.id == "black_walnut" })
    }
}
