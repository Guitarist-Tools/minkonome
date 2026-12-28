package com.mgechev.minkonome.ui.focus

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mgechev.minkonome.model.AccentLevel
import com.mgechev.minkonome.state.MetronomeUiState
import com.mgechev.minkonome.ui.theme.MinkonomePalette

@Composable
fun FocusModeScreen(
    state: MetronomeUiState,
    palette: MinkonomePalette,
    onTogglePlayback: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeLevel = state.activeBeatIndex
        ?.let { idx -> state.accents.getOrNull(idx) }
        ?.takeIf { it != AccentLevel.MUTED }
        ?: AccentLevel.STRONG
    val pulseColor = state.styleConfig.styleFor(activeLevel).color.resolveColor(palette.isDark)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .safeDrawingPadding()
            .pointerInput(Unit) {
                var totalDrag = 0f
                detectVerticalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onDragEnd = {
                        if (totalDrag > 120f) onDismiss()
                    },
                ) { _, dragAmount ->
                    totalDrag += dragAmount
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTogglePlayback,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(palette.elevatedSurface.copy(alpha = 0.65f))
                    .clickable(onClick = onDismiss)
                    .semantics { contentDescription = "Exit focus mode" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = null,
                    tint = palette.secondaryText,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        Row(
            modifier = Modifier.height(32.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            state.accents.indices.forEach { index ->
                val isCurrent = state.isPlaying && state.activeBeatIndex == index
                val height by animateDpAsState(
                    targetValue = if (isCurrent) 28.dp else 14.dp,
                    animationSpec = tween(durationMillis = 120),
                    label = "pip$index",
                )
                Box(
                    modifier = Modifier
                        .size(width = if (isCurrent) 8.dp else 6.dp, height = height)
                        .clip(RoundedCornerShape(50))
                        .background(if (isCurrent) pulseColor else palette.secondaryText.copy(alpha = 0.35f)),
                )
            }
        }

        Text(
            text = state.sessionClockLabel,
            color = palette.secondaryText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 12.dp),
        )

        Spacer(modifier = Modifier.weight(1f))

        PendulumPulseCanvas(
            isPlaying = state.isPlaying,
            bpm = state.bpm,
            beatPulseCount = state.beatPulseCount,
            accentColor = pulseColor,
            palette = palette,
        )

        Spacer(modifier = Modifier.weight(1f))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(bottom = 28.dp),
        ) {
            Text(
                text = "${state.bpm}",
                color = palette.primaryText,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = if (state.isPlaying) "Tap anywhere to pause" else "Tap anywhere to start",
                color = palette.tertiaryText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
