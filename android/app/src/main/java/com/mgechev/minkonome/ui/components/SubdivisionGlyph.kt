package com.mgechev.minkonome.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mgechev.minkonome.model.Subdivision

/**
 * Vector musical notation glyph for all 8 rhythmic subdivisions.
 */
@Composable
fun SubdivisionGlyph(
    subdivision: Subdivision,
    color: Color,
    glyphHeight: Dp = 22.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .size(width = glyphHeight * 1.9f, height = glyphHeight * 1.15f)
            .semantics { contentDescription = subdivision.displayName },
    ) {
        val mask = subdivision.activeStepMask
        val count = mask.size
        val isTriplet = count == 3
        val isSixteenth = count == 4

        val noteRadius = maxOf(2.4.dp.toPx(), size.height * 0.13f)
        val bottomY = size.height * 0.78f
        val topY = size.height * if (isTriplet) 0.36f else 0.20f
        val inset = size.width * if (count == 1) 0.5f else 0.22f
        val span = size.width - inset * 2f

        val positions = List(count) { index ->
            if (count == 1) size.width * 0.5f else inset + span * index / (count - 1)
        }

        if (count > 1) {
            drawBeam(positions.first(), positions.last(), topY, isSixteenth, color)
        }
        if (isTriplet) {
            drawTripletBracket(positions.first(), positions.last(), size.height * 0.14f, color)
        }

        positions.forEachIndexed { index, x ->
            if (mask[index]) {
                drawNote(x, bottomY, topY, noteRadius, color)
            } else {
                drawRest(x, bottomY - noteRadius * 0.6f, noteRadius, color)
            }
        }
    }
}

private fun DrawScope.drawNote(x: Float, bottomY: Float, topY: Float, radius: Float, color: Color) {
    drawOval(
        color = color,
        topLeft = Offset(x - radius * 1.15f, bottomY - radius * 0.85f),
        size = Size(radius * 2.3f, radius * 1.7f),
    )
    val stemX = x + radius * 0.95f
    drawLine(
        color = color,
        start = Offset(stemX, bottomY),
        end = Offset(stemX, topY),
        strokeWidth = maxOf(1.4.dp.toPx(), radius * 0.45f),
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawRest(x: Float, centerY: Float, scale: Float, color: Color) {
    val restColor = color.copy(alpha = 0.85f)
    drawCircle(
        color = restColor,
        radius = scale * 0.48f,
        center = Offset(x - scale * 0.12f, centerY - scale * 0.72f),
    )
    drawLine(
        color = restColor,
        start = Offset(x + scale * 0.55f, centerY - scale * 0.95f),
        end = Offset(x - scale * 0.35f, centerY + scale * 1.25f),
        strokeWidth = maxOf(1.2.dp.toPx(), scale * 0.4f),
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawBeam(startX: Float, endX: Float, y: Float, doubleBeam: Boolean, color: Color) {
    val beamHeight = 2.4.dp.toPx()
    val width = (endX - startX + 2.dp.toPx()).coerceAtLeast(2f)
    drawRect(color = color, topLeft = Offset(startX + 1.8.dp.toPx(), y), size = Size(width, beamHeight))
    if (doubleBeam) {
        drawRect(
            color = color,
            topLeft = Offset(startX + 1.8.dp.toPx(), y + beamHeight + 2.dp.toPx()),
            size = Size(width, beamHeight),
        )
    }
}

private fun DrawScope.drawTripletBracket(startX: Float, endX: Float, y: Float, color: Color) {
    val bracketColor = color.copy(alpha = 0.78f)
    val midX = (startX + endX) / 2f
    val gap = 4.dp.toPx()
    val tick = 3.dp.toPx()

    val left = Path().apply {
        moveTo(startX - 1f, y + tick)
        lineTo(startX - 1f, y)
        lineTo(midX - gap, y)
    }
    val right = Path().apply {
        moveTo(midX + gap, y)
        lineTo(endX + 3.dp.toPx(), y)
        lineTo(endX + 3.dp.toPx(), y + tick)
    }
    drawPath(left, color = bracketColor, style = Stroke(width = 1.dp.toPx()))
    drawPath(right, color = bracketColor, style = Stroke(width = 1.dp.toPx()))
    // Subtle center dot denoting triplet grouping cleanly without Android Paint allocations
    drawCircle(color = bracketColor, radius = 1.5.dp.toPx(), center = Offset(midX, y))
}
