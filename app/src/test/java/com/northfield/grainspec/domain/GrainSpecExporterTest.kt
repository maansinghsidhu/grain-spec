package com.northfield.grainspec.domain

import com.northfield.grainspec.domain.catalog.XylariumCatalog
import com.northfield.grainspec.domain.export.GrainSpecExporter
import com.northfield.grainspec.domain.export.LumberLotRecordExport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GrainSpecExporterTest {

    @Test
    fun csvCellSanitizerNeutralizesFormulaPrefixes() {
        assertEquals("\"'=CMD()\"", GrainSpecExporter.sanitizeCsvCell("=CMD()"))
        assertEquals("\"'+SUM(A1:A2)\"", GrainSpecExporter.sanitizeCsvCell("+SUM(A1:A2)"))
        assertEquals("\"'-10+2\"", GrainSpecExporter.sanitizeCsvCell("-10+2"))
        assertEquals("\"'@import\"", GrainSpecExporter.sanitizeCsvCell("@import"))
        assertEquals("\"' =1+1\"", GrainSpecExporter.sanitizeCsvCell(" =1+1"))
        assertEquals("\"White Oak\"", GrainSpecExporter.sanitizeCsvCell("White Oak"))
    }

    @Test
    fun csvExportQuotesAndSanitizesLotRows() {
        val csv = GrainSpecExporter.exportLotsToCsv(
            listOf(
                LumberLotRecordExport(
                    id = 1L,
                    lotCode = "=EVIL",
                    speciesId = "white_oak",
                    speciesName = "White Oak",
                    boardFeet = 32.5,
                    moisturePct = 8.4,
                    thicknessMm = 25.4,
                    widthMm = 200.0,
                    defectTag = "End-Check",
                    kilnStatus = "Kiln Dried",
                    notes = "Quote \"A\", clear",
                    updatedAtEpochMs = 1000L,
                ),
            ),
        )
        assertTrue(csv.contains("\"'=EVIL\""))
        assertTrue(csv.contains("\"Quote \"\"A\"\", clear\""))
    }

    @Test
    fun jsonBackupRoundTripAndOversizeGuard() {
        val lot = LumberLotRecordExport(
            id = 5L,
            lotCode = "LOT-9",
            speciesId = "black_walnut",
            speciesName = "Black Walnut",
            boardFeet = 18.0,
            moisturePct = 9.2,
            thicknessMm = 30.0,
            widthMm = 175.0,
            defectTag = "Clear FAS",
            kilnStatus = "Kiln Dried",
            notes = "Air-dried purple heartwood",
            updatedAtEpochMs = 2000L,
        )
        val encoded = GrainSpecExporter.encodeBackupJson(listOf(lot), 5000L)
        val decoded = GrainSpecExporter.decodeBackupJson(encoded.encodeToByteArray())
        assertTrue(decoded.isSuccess)
        assertEquals(1, decoded.getOrThrow().lots.size)
        assertEquals("LOT-9", decoded.getOrThrow().lots.first().lotCode)

        val oversized = ByteArray(GrainSpecExporter.MAX_IMPORT_BYTES + 1) { ' '.code.toByte() }
        assertTrue(GrainSpecExporter.decodeBackupJson(oversized).isFailure)
    }

    @Test
    fun plainTextMonographIncludesKeyMetrics() {
        val oak = XylariumCatalog.findById("white_oak")!!
        val text = GrainSpecExporter.exportSpeciesPlainText(oak)
        assertTrue(text.contains("White Oak (Quercus alba)"))
        assertTrue(text.contains("1350 lbf"))
    }
}
