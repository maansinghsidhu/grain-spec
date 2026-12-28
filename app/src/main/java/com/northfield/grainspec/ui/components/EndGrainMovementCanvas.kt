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

private data class EndGrainBoardColors(
    val baseWood: Color,
    val inkColor: Color,
    val ringColor: Color,
    val ghostOutline: Color,
    val caliperAccent: Color,
    val tylosesHighlight: Color,
)

private data class BoardGeometry(
    val newLeft: Float,
    val newW: Float,
    val top: Float,
    val baseH: Float,
)

private data class PoreRingSpec(
    val anatomy: PoreAnatomy,
    val tyloses: TylosesPresence,
    val ringY: Float,
    val nextRingY: Float,
    val startX: Float,
    val endX: Float,
    val poreInk: Color,
    val tylosesColor: Color,
)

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

    val inkColor = MaterialTheme.colorScheme.onSurface
    val colors = EndGrainBoardColors(
        baseWood = Color(heartwoodColorHex),
        inkColor = inkColor,
        ringColor = inkColor.copy(alpha = 0.34f),
        ghostOutline = MaterialTheme.colorScheme.secondary,
        caliperAccent = MaterialTheme.colorScheme.tertiary,
        tylosesHighlight = Color(0xFFF2D28B),
    )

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
            drawEndGrainBoard(
                anatomy = anatomy,
                rayVisibility = rayVisibility,
                tyloses = tyloses,
                animatedDelta = animatedDelta,
                colors = colors,
            )
        }
    }
}

private fun DrawScope.drawEndGrainBoard(
    anatomy: PoreAnatomy,
    rayVisibility: RayVisibility,
    tyloses: TylosesPresence,
    animatedDelta: Float,
    colors: EndGrainBoardColors,
) {
    val baseW = size.width * 0.72f
    val baseH = size.height * 0.68f
    val left = (size.width - baseW) / 2f
    val top = (size.height - baseH) / 2f
    val expandPx = animatedDelta * 4.5f
    val newLeft = left - expandPx / 2f
    val newW = (baseW + expandPx).coerceIn(size.width * 0.48f, size.width * 0.96f)

    drawRoundRect(
        color = colors.baseWood.copy(alpha = 0.88f),
        topLeft = Offset(newLeft, top),
        size = Size(newW, baseH),
        cornerRadius = CornerRadius(14f, 14f),
    )
    drawRoundRect(
        color = colors.ghostOutline,
        topLeft = Offset(left, top),
        size = Size(baseW, baseH),
        cornerRadius = CornerRadius(14f, 14f),
        style = Stroke(
            width = 2.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
        ),
    )

    val ringCount = 5
    val stepY = baseH / (ringCount + 1)
    for (ringIdx in 1..ringCount) {
        val ringY = top + stepY * ringIdx
        drawLine(
            color = colors.ringColor,
            start = Offset(newLeft + 10f, ringY),
            end = Offset(newLeft + newW - 10f, ringY),
            strokeWidth = if (anatomy == PoreAnatomy.NON_POROUS_SOFTWOOD) 3.6f else 2.2f,
        )
        drawPoresForRing(
            PoreRingSpec(
                anatomy = anatomy,
                tyloses = tyloses,
                ringY = ringY,
                nextRingY = ringY + stepY,
                startX = newLeft + 16f,
                endX = newLeft + newW - 16f,
                poreInk = colors.inkColor,
                tylosesColor = colors.tylosesHighlight,
            ),
        )
    }

    drawRaysAndCaliper(
        rayVisibility = rayVisibility,
        geometry = BoardGeometry(newLeft, newW, top, baseH),
        colors = colors,
    )
}

private fun DrawScope.drawRaysAndCaliper(
    rayVisibility: RayVisibility,
    geometry: BoardGeometry,
    colors: EndGrainBoardColors,
) {
    val rayCount = 9
    val rayStroke = when (rayVisibility) {
        RayVisibility.BROAD_CONSPICUOUS -> 3.4f
        RayVisibility.MEDIUM_VISIBLE_10X -> 2.0f
        RayVisibility.FINE_BARELY_VISIBLE -> 1.0f
    }
    for (i in 1..rayCount) {
        val rx = geometry.newLeft + (geometry.newW / (rayCount + 1)) * i
        drawLine(
            color = colors.inkColor.copy(alpha = 0.25f),
            start = Offset(rx, geometry.top + 6f),
            end = Offset(rx, geometry.top + geometry.baseH - 6f),
            strokeWidth = rayStroke,
        )
    }

    val arrowY = geometry.top + geometry.baseH + 18f
    drawLine(
        color = colors.caliperAccent,
        start = Offset(geometry.newLeft, arrowY),
        end = Offset(geometry.newLeft + geometry.newW, arrowY),
        strokeWidth = 3f,
    )
    drawCircle(color = colors.caliperAccent, radius = 5f, center = Offset(geometry.newLeft, arrowY))
    drawCircle(color = colors.caliperAccent, radius = 5f, center = Offset(geometry.newLeft + geometry.newW, arrowY))
}

private fun DrawScope.drawPoresForRing(spec: PoreRingSpec) {
    val span = (spec.endX - spec.startX).coerceAtLeast(24f)
    val count = 14
    for (i in 0 until count) {
        val x = spec.startX + (span / count) * i + 6f
        when (spec.anatomy) {
            PoreAnatomy.RING_POROUS -> {
                val earlyRadius = 5.4f
                drawCircle(
                    color = spec.poreInk.copy(alpha = 0.65f),
                    radius = earlyRadius,
                    center = Offset(x, spec.ringY - 6f),
                )
                if (spec.tyloses != TylosesPresence.ABSENT) {
                    drawCircle(
                        color = spec.tylosesColor.copy(
                            alpha = if (spec.tyloses == TylosesPresence.ABUNDANT) 0.92f else 0.55f,
                        ),
                        radius = earlyRadius * 0.58f,
                        center = Offset(x, spec.ringY - 6f),
                    )
                }
                if (i % 2 == 0) {
                    drawCircle(
                        color = spec.poreInk.copy(alpha = 0.35f),
                        radius = 2.0f,
                        center = Offset(x + 4f, (spec.ringY + spec.nextRingY) / 2f),
                    )
                }
            }
            PoreAnatomy.DIFFUSE_POROUS -> {
                val offsetY = ((i * 7) % 3) * (spec.nextRingY - spec.ringY) * 0.25f
                drawCircle(
                    color = spec.poreInk.copy(alpha = 0.45f),
                    radius = 2.6f,
                    center = Offset(x, spec.ringY + offsetY - 4f),
                )
            }
            PoreAnatomy.SEMI_RING_POROUS -> {
                drawCircle(
                    color = spec.poreInk.copy(alpha = 0.58f),
                    radius = 4.2f,
                    center = Offset(x, spec.ringY - 5f),
                )
                drawCircle(
                    color = spec.poreInk.copy(alpha = 0.38f),
                    radius = 2.4f,
                    center = Offset(x + 5f, (spec.ringY + spec.nextRingY) / 2f),
                )
            }
            PoreAnatomy.NON_POROUS_SOFTWOOD -> {
                if (i % 4 == 0) {
                    drawCircle(
                        color = spec.tylosesColor.copy(alpha = 0.72f),
                        radius = 2.2f,
                        center = Offset(x, spec.ringY + 6f),
                    )
                }
            }
        }
    }
}
