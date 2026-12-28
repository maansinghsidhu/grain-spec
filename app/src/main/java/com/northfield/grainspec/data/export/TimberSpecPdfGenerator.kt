package com.northfield.grainspec.data.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.grainspec.domain.engine.MovementCalculationResult
import com.northfield.grainspec.domain.model.WoodSpecies
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object TimberSpecPdfGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 48f

    private class PdfPaints {
        val header = Paint().apply {
            color = android.graphics.Color.rgb(140, 74, 39)
            textSize = 20f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val sub = Paint().apply {
            color = android.graphics.Color.rgb(84, 71, 61)
            textSize = 11f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val body = Paint().apply {
            color = android.graphics.Color.rgb(30, 23, 18)
            textSize = 12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val section = Paint().apply {
            color = android.graphics.Color.rgb(46, 111, 94)
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val divider = Paint().apply {
            color = android.graphics.Color.rgb(228, 217, 199)
            strokeWidth = 1.5f
        }
    }

    suspend fun generateSpeciesSpecPdf(
        context: Context,
        species: WoodSpecies,
        movement: MovementCalculationResult,
        lotNotes: String,
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeId = species.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val file = File(exportDir, "GrainSpec_${safeId}_SpecSheet.pdf")

            val doc = PdfDocument()
            try {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
                val page = doc.startPage(pageInfo)
                val paints = PdfPaints()

                var y = drawHeader(page.canvas, species, paints)
                y = drawMechanicalSection(page.canvas, species, movement, paints, y)
                y = drawMovementSection(page.canvas, movement, paints, y)
                drawSafetyAndNotes(page.canvas, species, lotNotes, paints, y)

                doc.finishPage(page)
                FileOutputStream(file).use { out -> doc.writeTo(out) }
            } finally {
                doc.close()
            }

            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
    }

    private fun drawHeader(canvas: Canvas, species: WoodSpecies, paints: PdfPaints): Float {
        var y = 60f
        canvas.drawText("GRAINSPEC TIMBER SPECIFICATION", MARGIN_X, y, paints.header)
        y += 22f
        canvas.drawText("${species.commonName} — ${species.scientificName}", MARGIN_X, y, paints.body)
        y += 16f
        canvas.drawText("Family: ${species.family}  |  Origin: ${species.origin.name}", MARGIN_X, y, paints.sub)
        y += 16f
        canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, paints.divider)
        return y + 28f
    }

    private fun drawMechanicalSection(
        canvas: Canvas,
        species: WoodSpecies,
        movement: MovementCalculationResult,
        paints: PdfPaints,
        startY: Float,
    ): Float {
        var y = startY
        canvas.drawText("MECHANICAL & MACROSCOPIC PROFILE", MARGIN_X, y, paints.section)
        y += 20f
        canvas.drawText("Janka Hardness: ${species.jankaLbf} lbf", MARGIN_X, y, paints.body)
        y += 18f
        canvas.drawText("Specific Gravity: ${"%.2f".format(species.specificGravity)}", MARGIN_X, y, paints.body)
        y += 18f
        canvas.drawText(
            "Shrinkage (T/R): ${"%.1f".format(species.tangentialShrinkagePct)}% / " +
                "${"%.1f".format(species.radialShrinkagePct)}% (T/R ${"%.2f".format(movement.trRatio)})",
            MARGIN_X,
            y,
            paints.body,
        )
        y += 18f
        canvas.drawText(
            "Pore Key: ${species.poreAnatomy.name} | Rays: ${species.rayVisibility.name}",
            MARGIN_X,
            y,
            paints.body,
        )
        return y + 30f
    }

    private fun drawMovementSection(
        canvas: Canvas,
        movement: MovementCalculationResult,
        paints: PdfPaints,
        startY: Float,
    ): Float {
        var y = startY
        canvas.drawText("SEASONAL MOVEMENT ALLOWANCE", MARGIN_X, y, paints.section)
        y += 20f
        canvas.drawText(
            "Board Width: ${"%.0f".format(movement.boardWidthMm)} mm (${movement.grainCut.name})",
            MARGIN_X,
            y,
            paints.body,
        )
        y += 18f
        canvas.drawText(
            "EMC: ${"%.1f".format(movement.initialEmcPct)}% -> ${"%.1f".format(movement.targetEmcPct)}% " +
                "=> Delta: ${"%+.2f".format(movement.deltaWidthMm)} mm",
            MARGIN_X,
            y,
            paints.body,
        )
        y += 18f
        canvas.drawText(
            "Stability: ${movement.stabilityRating.name} | Cupping Risk: ${movement.cuppingRisk.name}",
            MARGIN_X,
            y,
            paints.body,
        )
        return y + 30f
    }

    private data class TextBlockSpec(
        val x: Float,
        val startY: Float,
        val paint: Paint,
        val maxWidth: Float,
    )

    private fun drawSafetyAndNotes(
        canvas: Canvas,
        species: WoodSpecies,
        lotNotes: String,
        paints: PdfPaints,
        startY: Float,
    ) {
        var y = startY
        val maxWidth = PAGE_WIDTH - MARGIN_X * 2
        canvas.drawText("SAFETY & WORKABILITY", MARGIN_X, y, paints.section)
        y += 20f
        y = drawWrappedText(
            canvas,
            "Sensitizer (${species.sensitizerLevel.name}): ${species.sensitizerNotes}",
            TextBlockSpec(MARGIN_X, y, paints.body, maxWidth),
        )
        y += 10f
        y = drawWrappedText(
            canvas,
            "Workability: ${species.workabilityNotes}",
            TextBlockSpec(MARGIN_X, y, paints.body, maxWidth),
        )

        if (lotNotes.isNotBlank()) {
            y += 24f
            canvas.drawText("WORKSHOP AUDIT & LOT NOTES", MARGIN_X, y, paints.section)
            y += 20f
            drawWrappedText(canvas, lotNotes, TextBlockSpec(MARGIN_X, y, paints.body, maxWidth))
        }
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        spec: TextBlockSpec,
    ): Float {
        var y = spec.startY
        val words = text.split(Regex("\\s+"))
        var line = StringBuilder()
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (spec.paint.measureText(candidate) > spec.maxWidth && line.isNotEmpty()) {
                canvas.drawText(line.toString(), spec.x, y, spec.paint)
                y += 17f
                line = StringBuilder(word)
            } else {
                line = StringBuilder(candidate)
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line.toString(), spec.x, y, spec.paint)
            y += 17f
        }
        return y
    }
}
