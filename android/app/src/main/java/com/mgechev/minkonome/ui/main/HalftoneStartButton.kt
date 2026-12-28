package com.mgechev.minkonome.ui.main

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mgechev.minkonome.ui.components.HalftoneMatrixCanvas
import com.mgechev.minkonome.ui.theme.MinkonomePalette
import kotlinx.coroutines.delay

@Composable
fun HalftoneStartButton(
    isPlaying: Boolean,
    beatPulseCount: Int,
    isCompact: Boolean,
    palette: MinkonomePalette,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var pulseHighlight by remember { mutableStateOf(false) }

    LaunchedEffect(beatPulseCount) {
        if (!isPlaying || beatPulseCount == 0) return@LaunchedEffect
        pulseHighlight = true
        delay(95L)
        pulseHighlight = false
    }

    val matrixScale by animateFloatAsState(
        targetValue = if (pulseHighlight) 1.04f else 1.0f,
        animationSpec = tween(durationMillis = 140),
        label = "matrixScale",
    )

    val pillShape = RoundedCornerShape(50)
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            palette.primaryText.copy(alpha = 0.28f),
            Color(0xFF40C2E8).copy(alpha = if (palette.isDark) 0.22f else 0.14f),
            Color(0xFFF0A338).copy(alpha = if (palette.isDark) 0.18f else 0.12f),
            palette.primaryText.copy(alpha = 0.24f),
        ),
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        HalftoneMatrixCanvas(
            dotColor = palette.primaryText,
            spacing = if (isCompact) 8.dp else 9.5.dp,
            maxDotRadius = if (isCompact) 1.3.dp else 1.75.dp,
            intensity = when {
                isPlaying && pulseHighlight -> 1.35f
                isPlaying -> 0.85f
                else -> 0.72f
            },
            modifier = Modifier
                .size(width = if (isCompact) 210.dp else 280.dp, height = if (isCompact) 104.dp else 168.dp)
                .scale(matrixScale),
        )

        val surfaceColor = if (palette.isDark) {
            Color.Black.copy(alpha = if (isPlaying) 0.44f else 0.62f)
        } else {
            Color.White.copy(alpha = 0.82f)
        }

        Box(
            modifier = Modifier
                .size(width = if (isCompact) 156.dp else 198.dp, height = if (isCompact) 50.dp else 64.dp)
                .clip(pillShape)
                .background(surfaceColor)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (palette.isDark) 0.08f else 0.35f),
                            Color.Transparent,
                        ),
                    ),
                )
                .border(1.2.dp, rimBrush, pillShape)
                .clickable(onClick = onToggle)
                .semantics { contentDescription = if (isPlaying) "Stop metronome" else "Start metronome" },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (isPlaying) "STOP" else "START",
                color = palette.primaryText,
                fontSize = if (isCompact) 15.sp else 17.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
            )
        }
    }
}
