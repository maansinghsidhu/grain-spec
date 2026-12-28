package com.northfield.grainspec.domain.catalog

import com.northfield.grainspec.domain.model.WoodSpecies

object XylariumCatalog {
    val allSpecies: List<WoodSpecies> by lazy {
        (XylariumDomesticCatalog.species + XylariumExoticCatalog.species)
            .sortedBy { it.commonName }
    }

    fun findById(id: String): WoodSpecies? = allSpecies.firstOrNull { it.id == id }
}
