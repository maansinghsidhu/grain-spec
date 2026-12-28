package com.northfield.grainspec.domain.engine

import kotlinx.serialization.Serializable

@Serializable
enum class DefectSeverity {
    COSMETIC,
    MILLING_ALLOWANCE,
    STRUCTURAL_REJECT,
    QUARANTINE_TREAT,
}

@Serializable
data class BoardDefectGuide(
    val id: String,
    val title: String,
    val category: String,
    val severity: DefectSeverity,
    val visualSignature: String,
    val rootCause: String,
    val remediationProtocol: String,
    val salvageYieldPct: Int,
)

object BoardDefectTriageCatalog {
    val guides: List<BoardDefectGuide> = listOf(
        BoardDefectGuide(
            id = "end_check",
            title = "End-Check",
            category = "Drying Stress",
            severity = DefectSeverity.MILLING_ALLOWANCE,
            visualSignature = "V-shaped longitudinal splits radiating 25–150 mm inward from unsealed end grain.",
            rootCause = "End grain loses moisture 10–15x faster than faces, shrinking the outer collar before core.",
            remediationProtocol = "Coat fresh end-cuts with wax emulsion; cross-cut 50 mm past visible split tip.",
            salvageYieldPct = 88,
        ),
        BoardDefectGuide(
            id = "wane",
            title = "Wane",
            category = "Sawmill Geometry",
            severity = DefectSeverity.COSMETIC,
            visualSignature = "Bark remnant or rounded sapwood bevel along board arris where log met saw kerf.",
            rootCause = "Sawyer maximized flitch width near log outer edge; reduces edge glue-line bearing area.",
            remediationProtocol = "Straight-line rip or orient toward live-edge apron or hidden underside.",
            salvageYieldPct = 92,
        ),
        BoardDefectGuide(
            id = "windshake",
            title = "Windshake (Ring Shake)",
            category = "Growth Stress",
            severity = DefectSeverity.STRUCTURAL_REJECT,
            visualSignature = "Concentric delamination along growth-ring boundary visible on end-grain faces.",
            rootCause = "Wind flexure, frost cracks, or bacterial wetwood weakening earlywood ring interface.",
            remediationProtocol = "Reject from load-bearing rails or bent laminations; salvage short clear blocks.",
            salvageYieldPct = 42,
        ),
        BoardDefectGuide(
            id = "case_hardening",
            title = "Case-Hardening",
            category = "Kiln Stress",
            severity = DefectSeverity.MILLING_ALLOWANCE,
            visualSignature = "Prong test tines pinch inward on bandsaw resaw; deep kerf binds riving knife.",
            rootCause = "Rapid high-temp drying sets shell in tension while wet core dries without conditioning.",
            remediationProtocol = "Rip oversize before thicknessing, rest 48 hours, or steam-condition in kiln.",
            salvageYieldPct = 76,
        ),
        BoardDefectGuide(
            id = "powderpost_holes",
            title = "Powderpost Beetle Exit Holes",
            category = "Insect Infestation",
            severity = DefectSeverity.QUARANTINE_TREAT,
            visualSignature = "1–2 mm round pinholes in sapwood with fine flour-like frass piles beneath boards.",
            rootCause = "Lyctid larvae tunneling starch-rich ring-porous sapwood (oak, ash, hickory, walnut).",
            remediationProtocol = "Quarantine stack immediately; kiln-sterilize core to 56 C for 6+ hours or borate.",
            salvageYieldPct = 65,
        ),
        BoardDefectGuide(
            id = "cup_and_bow",
            title = "Cup & Bow Distortion",
            category = "Moisture Gradient",
            severity = DefectSeverity.MILLING_ALLOWANCE,
            visualSignature = "Transverse trough across board width (cup) or longitudinal arc along face (bow).",
            rootCause = "Uneven drying between bark and pith faces or stacks stored flat without cross-stickers.",
            remediationProtocol = "Acclimate 2 weeks stickered on all faces; rip wide flatsawn boards narrower.",
            salvageYieldPct = 82,
        ),
        BoardDefectGuide(
            id = "honeycombing",
            title = "Internal Honeycombing",
            category = "Kiln Collapse",
            severity = DefectSeverity.STRUCTURAL_REJECT,
            visualSignature = "Hidden internal radial voids along medullary rays revealed only after cross-cutting.",
            rootCause = "Severe case-hardening followed by excessive kiln heat exceeding safe dense-oak schedule.",
            remediationProtocol = "Inspect all cross-cut ends carefully; cull honeycombed sections completely.",
            salvageYieldPct = 35,
        ),
        BoardDefectGuide(
            id = "spalting_blue_stain",
            title = "Blue Stain & Zone-Line Spalting",
            category = "Fungal Activity",
            severity = DefectSeverity.COSMETIC,
            visualSignature = "Black ink-line barriers or bluish-grey streaks across sapwood; soft pockets if late.",
            rootCause = "Ascomycete or white-rot fungi colonizing moist warm sapwood logs before kiln cycle.",
            remediationProtocol = "Kiln dry below 12% MC to arrest fungus; stabilize punky zones with resin.",
            salvageYieldPct = 85,
        ),
    )

    fun findById(id: String): BoardDefectGuide? = guides.firstOrNull { it.id == id }
}
