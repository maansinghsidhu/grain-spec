package com.northfield.grainspec.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun LoupeReticleOverlay(
    zoomRatio: Float,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    val brassRing = MaterialTheme.colorScheme.tertiary
    val reticleStroke = MaterialTheme.colorScheme.secondary

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerRadius = minOf(size.width, size.height) * 0.36f
        val innerRadius = outerRadius * 0.48f

        drawCircle(
            color = brassRing.copy(alpha = 0.85f),
            radius = outerRadius,
            center = Offset(cx, cy),
            style = Stroke(width = 3.5f),
        )
        drawCircle(
            color = reticleStroke.copy(alpha = 0.75f),
            radius = innerRadius,
            center = Offset(cx, cy),
            style = Stroke(width = 2.0f),
        )

        // Precision crosshairs stopping outside inner center
        drawLine(
            color = brassRing.copy(alpha = 0.7f),
            start = Offset(cx - outerRadius - 14f, cy),
            end = Offset(cx - 10f, cy),
            strokeWidth = 2f,
        )
        drawLine(
            color = brassRing.copy(alpha = 0.7f),
            start = Offset(cx + 10f, cy),
            end = Offset(cx + outerRadius + 14f, cy),
            strokeWidth = 2f,
        )
        drawLine(
            color = brassRing.copy(alpha = 0.7f),
            start = Offset(cx, cy - outerRadius - 14f),
            end = Offset(cx, cy - 10f),
            strokeWidth = 2f,
        )
        drawLine(
            color = brassRing.copy(alpha = 0.7f),
            start = Offset(cx, cy + 10f),
            end = Offset(cx, cy + outerRadius + 14f),
            strokeWidth = 2f,
        )

        // Calibrated millimeter scale bar near bottom of loupe field
        val barWidthPx = (size.width * 0.28f * (1f + (zoomRatio - 1f) * 0.08f))
            .coerceIn(72f, size.width * 0.65f)
        val barLeft = cx - barWidthPx / 2f
        val barY = size.height - 28f
        drawLine(
            color = brassRing,
            start = Offset(barLeft, barY),
            end = Offset(barLeft + barWidthPx, barY),
            strokeWidth = 3f,
        )
        val ticks = 5
        for (i in 0..ticks) {
            val tx = barLeft + (barWidthPx / ticks) * i
            val tickHeight = if (i == 0 || i == ticks) 12f else 7f
            drawLine(
                color = brassRing,
                start = Offset(tx, barY - tickHeight),
                end = Offset(tx, barY + 2f),
                strokeWidth = 2.2f,
            )
        }
    }
}
