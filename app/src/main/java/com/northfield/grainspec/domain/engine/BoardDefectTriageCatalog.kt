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
            visualSignature = "V-shaped longitudinal splits radiating inward 25–150 mm from unsealed end grain.",
            rootCause = "End grain loses moisture 10–15x faster than face grain, shrinking the outer collar before the core dries.",
            remediationProtocol = "Coat fresh end-cuts immediately with wax emulsion; cross-cut 50 mm past visible split tip before jointing.",
            salvageYieldPct = 88,
        ),
        BoardDefectGuide(
            id = "wane",
            title = "Wane",
            category = "Sawmill Geometry",
            severity = DefectSeverity.COSMETIC,
            visualSignature = "Bark remnant or rounded sapwood bevel along board arris where log cylinder met saw kerf.",
            rootCause = "Sawyer maximized flitch width near log outer edge; weakens edge glue-line bearing area.",
            remediationProtocol = "Straight-line rip or orient toward live-edge apron / hidden underside unless live-edge slab aesthetic is intended.",
            salvageYieldPct = 92,
        ),
        BoardDefectGuide(
            id = "windshake",
            title = "Windshake (Ring Shake)",
            category = "Growth Stress",
            severity = DefectSeverity.STRUCTURAL_REJECT,
            visualSignature = "Concentric delamination along growth-ring boundary visible on end-grain; boards flake apart along rings.",
            rootCause = "High wind flexure, frost cracks, or bacterial wetwood weakening earlywood ring interface in standing tree.",
            remediationProtocol = "Reject from load-bearing rails, mortises, or structural bent laminations; salvage short clear blocks only.",
            salvageYieldPct = 42,
        ),
        BoardDefectGuide(
            id = "case_hardening",
            title = "Case-Hardening",
            category = "Kiln Stress",
            severity = DefectSeverity.MILLING_ALLOWANCE,
            visualSignature = "Prong test tines pinch inward on bandsaw resaw; deep saw kerf pinches riving knife tightly.",
            rootCause = "Rapid high-temp kiln drying sets outer shell in tension while wet core dries later without steam conditioning.",
            remediationProtocol = "Rip oversize before thicknessing, let rest 48 hours to relieve internal stress, or return to kiln for conditioning.",
            salvageYieldPct = 76,
        ),
        BoardDefectGuide(
            id = "powderpost_holes",
            title = "Powderpost Beetle Exit Holes",
            category = "Insect Infestation",
            severity = DefectSeverity.QUARANTINE_TREAT,
            visualSignature = "1–2 mm round pinholes in sapwood with fine flour-like frass dust piles beneath stored boards.",
            rootCause = "Lyctid larvae tunneling starch-rich ring-porous sapwood (oak, ash, hickory, walnut) below 30% MC.",
            remediationProtocol = "Quarantine stack immediately! Kiln-sterilize core to 56 °C (133 °F) for 6+ hours or apply borate treatment.",
            salvageYieldPct = 65,
        ),
        BoardDefectGuide(
            id = "cup_and_bow",
            title = "Cup & Bow Distortion",
            category = "Moisture Gradient",
            severity = DefectSeverity.MILLING_ALLOWANCE,
            visualSignature = "Transverse trough across board width (cup) or longitudinal arc along face (bow).",
            rootCause = "Uneven drying between bark/pith sides or stack sitting flat without cross-stickers on concrete.",
            remediationProtocol = "Acclimate 2 weeks stickered equally on all faces; rip wide flatsawn boards narrower before jointing flat.",
            salvageYieldPct = 82,
        ),
        BoardDefectGuide(
            id = "honeycombing",
            title = "Internal Honeycombing",
            category = "Kiln Collapse",
            severity = DefectSeverity.STRUCTURAL_REJECT,
            visualSignature = "Unseen internal radial voids along medullary rays revealed only after cross-cutting; surface looks sunken.",
            rootCause = "Severe case-hardening followed by excessive kiln heat exceeding safe schedule for dense oak/beech.",
            remediationProtocol = "Inspect all cross-cut ends carefully; cull honeycombed sections completely from structural or turned parts.",
            salvageYieldPct = 35,
        ),
        BoardDefectGuide(
            id = "spalting_blue_stain",
            title = "Blue Stain & Zone-Line Spalting",
            category = "Fungal Activity",
            severity = DefectSeverity.COSMETIC,
            visualSignature = "Black ink-line barriers or bluish-grey streaks across sapwood; soft punky pockets if advanced.",
            rootCause = "Ascomycete or white-rot fungi colonizing moist warm sapwood logs prior to kiln sterilization.",
            remediationProtocol = "Kiln dry below 12% MC to arrest fungus; probe with awl—stabilize punky zones with penetrating resin.",
            salvageYieldPct = 85,
        ),
    )

    fun findById(id: String): BoardDefectGuide? = guides.firstOrNull { it.id == id }
}
