package com.mgechev.minkonome.ui.focus

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mgechev.minkonome.audio.MetronomeScheduler
import com.mgechev.minkonome.ui.components.HalftoneMatrixCanvas
import com.mgechev.minkonome.ui.theme.MinkonomePalette

/**
 * Luminous glowing orb bouncing smoothly between two vertical capsule bumpers in sync with BPM.
 */
@Composable
fun PendulumPulseCanvas(
    isPlaying: Boolean,
    bpm: Int,
    beatPulseCount: Int,
    accentColor: Color,
    palette: MinkonomePalette,
    modifier: Modifier = Modifier,
) {
    val isLeftTarget = beatPulseCount % 2 == 0
    val travelMs = (MetronomeScheduler.beatDurationMillis(bpm) * 0.82).toInt().coerceIn(140, 850)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp),
        contentAlignment = Alignment.Center,
    ) {
        val bumperOffset = minOf(maxWidth * 0.30f, 120.dp)
        val orbTravel = maxOf(24.dp, bumperOffset - 36.dp)

        val orbOffset by animateDpAsState(
            targetValue = when {
                !isPlaying -> 0.dp
                isLeftTarget -> -orbTravel
                else -> orbTravel
            },
            animationSpec = tween(durationMillis = travelMs, easing = FastOutSlowInEasing),
            label = "orbOffset",
        )
        val matrixOffset by animateDpAsState(
            targetValue = when {
                !isPlaying -> 0.dp
                isLeftTarget -> -bumperOffset * 0.45f
                else -> bumperOffset * 0.45f
            },
            animationSpec = tween(durationMillis = travelMs, easing = FastOutSlowInEasing),
            label = "matrixOffset",
        )

        HalftoneMatrixCanvas(
            dotColor = palette.primaryText,
            spacing = 14.dp,
            maxDotRadius = 1.4.dp,
            intensity = if (isPlaying) 0.9f else 0.45f,
            modifier = Modifier
                .size(width = minOf(maxWidth * 0.78f, 300.dp), height = 220.dp)
                .offset(x = matrixOffset),
        )

        BumperCapsule(
            isLit = isPlaying && isLeftTarget,
            accentColor = accentColor,
            palette = palette,
            modifier = Modifier.offset(x = -bumperOffset),
        )

        BumperCapsule(
            isLit = isPlaying && !isLeftTarget,
            accentColor = accentColor,
            palette = palette,
            modifier = Modifier.offset(x = bumperOffset),
        )

        // Luminous orb with radial glow halo
        Canvas(
            modifier = Modifier
                .size(96.dp)
                .offset(x = orbOffset),
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.85f),
                        accentColor.copy(alpha = 0.28f),
                        Color.Transparent,
                    ),
                ),
                radius = size.minDimension / 2f,
            )
            drawCircle(
                color = accentColor,
                radius = 12.dp.toPx(),
            )
        }
    }
}

@Composable
private fun BumperCapsule(
    isLit: Boolean,
    accentColor: Color,
    palette: MinkonomePalette,
    modifier: Modifier = Modifier,
) {
    val width by animateDpAsState(
        targetValue = if (isLit) 64.dp else 44.dp,
        animationSpec = tween(durationMillis = 180),
        label = "bumperWidth",
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (isLit) 0.88f else 0.75f,
        animationSpec = tween(durationMillis = 160),
        label = "bumperAlpha",
    )
    Box(
        modifier = modifier
            .size(width = width, height = 92.dp)
            .clip(RoundedCornerShape(50))
            .background(
                if (isLit) accentColor.copy(alpha = glowAlpha) else palette.beatSegmentInactive.copy(alpha = glowAlpha),
            ),
    )
}
