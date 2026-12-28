package com.northfield.grainspec.domain.export

import com.northfield.grainspec.domain.model.WoodSpecies
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class LumberLotRecordExport(
    val id: Long,
    val lotCode: String,
    val speciesId: String,
    val speciesName: String,
    val boardFeet: Double,
    val moisturePct: Double,
    val thicknessMm: Double,
    val widthMm: Double,
    val defectTag: String,
    val kilnStatus: String,
    val notes: String,
    val updatedAtEpochMs: Long,
)

@Serializable
data class GrainSpecBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val lots: List<LumberLotRecordExport>,
)

object GrainSpecExporter {
    const val MAX_IMPORT_BYTES = 512 * 1024
    const val MAX_IMPORT_RECORDS = 500

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    private val formulaTriggers = setOf('=', '+', '-', '@', '\t', '\r')

    fun sanitizeCsvCell(raw: String): String {
        val trimmedLeading = raw.trimStart(' ')
        val neutralized = if (trimmedLeading.isNotEmpty() && trimmedLeading[0] in formulaTriggers) {
            "'$raw"
        } else {
            raw
        }
        val escaped = neutralized.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun exportLotsToCsv(lots: List<LumberLotRecordExport>): String {
        val header = listOf(
            "Lot Code",
            "Species",
            "Species ID",
            "Board Feet",
            "Moisture %",
            "Width (mm)",
            "Thickness (mm)",
            "Kiln Status",
            "Defect Tag",
            "Notes",
        ).joinToString(",") { sanitizeCsvCell(it) }

        val rows = lots.map { lot ->
            listOf(
                lot.lotCode,
                lot.speciesName,
                lot.speciesId,
                "%.2f".format(lot.boardFeet),
                "%.1f".format(lot.moisturePct),
                "%.0f".format(lot.widthMm),
                "%.1f".format(lot.thicknessMm),
                lot.kilnStatus,
                lot.defectTag,
                lot.notes,
            ).joinToString(",") { sanitizeCsvCell(it) }
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun exportSpeciesPlainText(species: WoodSpecies): String = buildString {
        appendLine("GrainSpec Xylarium Monograph")
        appendLine("Species: ${species.commonName} (${species.scientificName})")
        appendLine("Family: ${species.family} | Origin: ${species.origin.name}")
        appendLine("Janka Hardness: ${species.jankaLbf} lbf | SG: ${"%.2f".format(species.specificGravity)}")
        appendLine(
            "Shrinkage (T/R): ${"%.1f".format(species.tangentialShrinkagePct)}% / " +
                "${"%.1f".format(species.radialShrinkagePct)}%",
        )
        appendLine("Macro Key: ${species.poreAnatomy.name} | Rays: ${species.rayVisibility.name}")
        appendLine("Tyloses: ${species.tyloses.name} | Silica: ${if (species.silicaContent) "Yes" else "No"}")
        appendLine("Sensitizer (${species.sensitizerLevel.name}): ${species.sensitizerNotes}")
        appendLine("End-Grain Cue: ${species.macroSummary}")
        appendLine("Workability: ${species.workabilityNotes}")
    }

    fun encodeBackupJson(lots: List<LumberLotRecordExport>, nowEpochMs: Long): String {
        val bounded = lots.take(MAX_IMPORT_RECORDS)
        return json.encodeToString(
            GrainSpecBackupPayload(
                exportedAtEpochMs = nowEpochMs,
                lots = bounded,
            ),
        )
    }

    fun decodeBackupJson(rawBytes: ByteArray): Result<GrainSpecBackupPayload> {
        if (rawBytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup exceeds 512 KB limit"))
        }
        return runCatching {
            val payload = json.decodeFromString<GrainSpecBackupPayload>(rawBytes.decodeToString())
            if (payload.lots.size > MAX_IMPORT_RECORDS) {
                throw IllegalArgumentException("Backup exceeds 500 record limit")
            }
            payload
        }
    }
}
