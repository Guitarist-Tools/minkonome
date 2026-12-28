package com.mgechev.minkonome.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mgechev.minkonome.model.AccentLevel

/**
 * Compact row of vertical bars showing a preset's beat accent pattern.
 */
@Composable
fun MiniAccentBars(
    accents: List<AccentLevel>,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val visible = accents.take(12)
    val barWidth = if (visible.size > 8) 2.5.dp else 3.5.dp
    Row(
        modifier = modifier.height(12.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        visible.forEach { level ->
            val height = when (level) {
                AccentLevel.MUTED -> 4.dp
                AccentLevel.SOFT -> 6.dp
                AccentLevel.REGULAR -> 8.5.dp
                AccentLevel.STRONG -> 12.dp
            }
            val alpha = if (level == AccentLevel.MUTED) 0.22f else 0.45f + level.ordinal * 0.18f
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .height(height)
                    .clip(RoundedCornerShape(50))
                    .background(color.copy(alpha = alpha.coerceAtMost(1f))),
            )
        }
    }
}
