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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Signature three-capsule rhythmic mark representing Minkonome.
 */
@Composable
fun BrandMark(
    size: Dp = 22.dp,
    color: Color = Color.White,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.height(size),
        horizontalArrangement = Arrangement.spacedBy(size * 0.14f),
        verticalAlignment = Alignment.Bottom,
    ) {
        Box(
            modifier = Modifier
                .width(size * 0.34f)
                .height(size * 0.34f)
                .clip(RoundedCornerShape(50))
                .background(color.copy(alpha = 0.65f)),
        )
        Box(
            modifier = Modifier
                .width(size * 0.34f)
                .height(size * 0.96f)
                .clip(RoundedCornerShape(50))
                .background(color),
        )
        Box(
            modifier = Modifier
                .width(size * 0.34f)
                .height(size * 0.96f)
                .clip(RoundedCornerShape(50))
                .background(color),
        )
    }
}
