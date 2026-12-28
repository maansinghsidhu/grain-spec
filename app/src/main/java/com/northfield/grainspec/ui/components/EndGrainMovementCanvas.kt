package com.northfield.grainspec.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.northfield.grainspec.domain.model.PoreAnatomy
import com.northfield.grainspec.domain.model.RayVisibility
import com.northfield.grainspec.domain.model.TylosesPresence

@Composable
fun EndGrainMovementCanvas(
    anatomy: PoreAnatomy,
    rayVisibility: RayVisibility,
    tyloses: TylosesPresence,
    heartwoodColorHex: Long,
    deltaWidthMm: Double,
    modifier: Modifier = Modifier,
) {
    val animatedDelta by animateFloatAsState(
        targetValue = deltaWidthMm.toFloat().coerceIn(-8f, 8f),
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 360f),
        label = "emc_delta_anim",
    )

    val baseWood = Color(heartwoodColorHex)
    val inkColor = MaterialTheme.colorScheme.onSurface
    val ringColor = inkColor.copy(alpha = 0.34f)
    val ghostOutline = MaterialTheme.colorScheme.secondary
    val caliperAccent = MaterialTheme.colorScheme.tertiary
    val tylosesHighlight = Color(0xFFF2D28B)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(212.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = MaterialTheme.shapes.medium,
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = MaterialTheme.shapes.medium,
            )
            .padding(12.dp)
            .testTag("end_grain_movement_canvas"),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val baseW = size.width * 0.72f
            val baseH = size.height * 0.68f
            val left = (size.width - baseW) / 2f
            val top = (size.height - baseH) / 2f

            // Expansion / shrinkage ghost overlay in mm scaled visually
            val expandPx = animatedDelta * 4.5f
            val newLeft = left - expandPx / 2f
            val newW = (baseW + expandPx).coerceIn(size.width * 0.48f, size.width * 0.96f)

            drawRoundRect(
                color = baseWood.copy(alpha = 0.88f),
                topLeft = Offset(newLeft, top),
                size = Size(newW, baseH),
                cornerRadius = CornerRadius(14f, 14f),
            )

            // Reference initial board outline (dashed)
            drawRoundRect(
                color = ghostOutline,
                topLeft = Offset(left, top),
                size = Size(baseW, baseH),
                cornerRadius = CornerRadius(14f, 14f),
                style = Stroke(
                    width = 2.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                ),
            )

            // Concentric growth rings & pore anatomy inside end-grain cross-section
            val ringCount = 5
            val stepY = baseH / (ringCount + 1)
            for (ringIdx in 1..ringCount) {
                val ringY = top + stepY * ringIdx
                drawLine(
                    color = ringColor,
                    start = Offset(newLeft + 10f, ringY),
                    end = Offset(newLeft + newW - 10f, ringY),
                    strokeWidth = if (anatomy == PoreAnatomy.NON_POROUS_SOFTWOOD) 3.6f else 2.2f,
                )
                drawPoresForRing(
                    anatomy = anatomy,
                    tyloses = tyloses,
                    ringY = ringY,
                    nextRingY = ringY + stepY,
                    startX = newLeft + 16f,
                    endX = newLeft + newW - 16f,
                    poreInk = inkColor,
                    tylosesColor = tylosesHighlight,
                )
            }

            // Medullary rays crossing vertically
            val rayCount = 9
            val rayStroke = when (rayVisibility) {
                RayVisibility.BROAD_CONSPICUOUS -> 3.4f
                RayVisibility.MEDIUM_VISIBLE_10X -> 2.0f
                RayVisibility.FINE_BARELY_VISIBLE -> 1.0f
            }
            for (i in 1..rayCount) {
                val rx = newLeft + (newW / (rayCount + 1)) * i
                drawLine(
                    color = inkColor.copy(alpha = 0.25f),
                    start = Offset(rx, top + 6f),
                    end = Offset(rx, top + baseH - 6f),
                    strokeWidth = rayStroke,
                )
            }

            // Caliper arrow along bottom showing dimensional shift
            val arrowY = top + baseH + 18f
            drawLine(
                color = caliperAccent,
                start = Offset(newLeft, arrowY),
                end = Offset(newLeft + newW, arrowY),
                strokeWidth = 3f,
            )
            drawCircle(color = caliperAccent, radius = 5f, center = Offset(newLeft, arrowY))
            drawCircle(color = caliperAccent, radius = 5f, center = Offset(newLeft + newW, arrowY))
        }
    }
}

private fun DrawScope.drawPoresForRing(
    anatomy: PoreAnatomy,
    tyloses: TylosesPresence,
    ringY: Float,
    nextRingY: Float,
    startX: Float,
    endX: Float,
    poreInk: Color,
    tylosesColor: Color,
) {
    val span = (endX - startX).coerceAtLeast(24f)
    val count = 14
    for (i in 0 until count) {
        val x = startX + (span / count) * i + 6f
        when (anatomy) {
            PoreAnatomy.RING_POROUS -> {
                val earlyRadius = 5.4f
                drawCircle(
                    color = poreInk.copy(alpha = 0.65f),
                    radius = earlyRadius,
                    center = Offset(x, ringY - 6f),
                )
                if (tyloses != TylosesPresence.ABSENT) {
                    drawCircle(
                        color = tylosesColor.copy(
                            alpha = if (tyloses == TylosesPresence.ABUNDANT) 0.92f else 0.55f,
                        ),
                        radius = earlyRadius * 0.58f,
                        center = Offset(x, ringY - 6f),
                    )
                }
                if (i % 2 == 0) {
                    drawCircle(
                        color = poreInk.copy(alpha = 0.35f),
                        radius = 2.0f,
                        center = Offset(x + 4f, (ringY + nextRingY) / 2f),
                    )
                }
            }
            PoreAnatomy.DIFFUSE_POROUS -> {
                val offsetY = ((i * 7) % 3) * (nextRingY - ringY) * 0.25f
                drawCircle(
                    color = poreInk.copy(alpha = 0.45f),
                    radius = 2.6f,
                    center = Offset(x, ringY + offsetY - 4f),
                )
            }
            PoreAnatomy.SEMI_RING_POROUS -> {
                val r1 = 4.2f
                val r2 = 2.4f
                drawCircle(
                    color = poreInk.copy(alpha = 0.58f),
                    radius = r1,
                    center = Offset(x, ringY - 5f),
                )
                drawCircle(
                    color = poreInk.copy(alpha = 0.38f),
                    radius = r2,
                    center = Offset(x + 5f, (ringY + nextRingY) / 2f),
                )
            }
            PoreAnatomy.NON_POROUS_SOFTWOOD -> {
                if (i % 4 == 0) {
                    drawCircle(
                        color = tylosesColor.copy(alpha = 0.72f),
                        radius = 2.2f,
                        center = Offset(x, ringY + 6f),
                    )
                }
            }
        }
    }
}
