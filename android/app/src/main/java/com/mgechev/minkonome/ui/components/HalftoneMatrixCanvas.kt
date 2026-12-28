package com.mgechev.minkonome.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.hypot

/**
 * Radial dot-matrix halftone pattern rendered behind the Start pill and Focus Mode pendulum.
 */
@Composable
fun HalftoneMatrixCanvas(
    dotColor: Color,
    spacing: Dp = 9.5.dp,
    maxDotRadius: Dp = 1.75.dp,
    intensity: Float = 1f,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val stepPx = spacing.toPx()
        val maxRadiusPx = maxDotRadius.toPx()
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val maxDist = hypot(centerX, centerY)
        val cols = (size.width / stepPx).toInt() + 1
        val rows = (size.height / stepPx).toInt() + 1

        for (row in 0..rows) {
            val y = row * stepPx
            for (col in 0..cols) {
                val x = col * stepPx
                val dist = hypot(x - centerX, y - centerY)
                val norm = (1f - dist / maxDist).coerceAtLeast(0f)
                val falloff = norm * norm
                if (falloff <= 0.04f) continue

                val radius = maxRadiusPx * (0.45f + 0.55f * falloff)
                drawCircle(
                    color = dotColor.copy(alpha = (falloff * 0.42f * intensity).coerceIn(0f, 1f)),
                    radius = radius,
                    center = Offset(x, y),
                )
            }
        }
    }
}
