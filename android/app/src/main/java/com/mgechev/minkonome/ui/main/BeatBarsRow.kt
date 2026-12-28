package com.mgechev.minkonome.ui.main

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mgechev.minkonome.model.AccentLevel
import com.mgechev.minkonome.model.AccentStyleConfig
import com.mgechev.minkonome.ui.theme.MinkonomePalette

@Composable
fun BeatBarsRow(
    accents: List<AccentLevel>,
    activeBeatIndex: Int?,
    styleConfig: AccentStyleConfig,
    isCompact: Boolean,
    palette: MinkonomePalette,
    onTapBeat: (Int) -> Unit,
    onTapEdit: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val capsuleWidth = when {
        isCompact -> if (accents.size > 5) 30.dp else 38.dp
        accents.size > 6 -> 34.dp
        accents.size > 4 -> 38.dp
        else -> 44.dp
    }
    val capsuleHeight = if (isCompact) 80.dp else 106.dp
    val spacing = if (accents.size > 6) 6.dp else 10.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 0.dp else 14.dp),
    ) {
        val rowModifier = if (accents.size > 7) {
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp)
        } else {
            Modifier.padding(horizontal = 20.dp)
        }

        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            accents.forEachIndexed { index, level ->
                val activeColor = styleConfig.styleFor(level).color.resolveColor(palette.isDark)
                BeatCapsuleColumn(
                    level = level,
                    isActive = activeBeatIndex == index,
                    activeColor = activeColor,
                    width = capsuleWidth,
                    height = capsuleHeight,
                    palette = palette,
                    onClick = { onTapBeat(index) },
                )
            }
        }

        if (!isCompact && onTapEdit != null) {
            EditBracketRow(
                beatCount = accents.size,
                palette = palette,
                onClick = onTapEdit,
            )
        }
    }
}

@Composable
fun BeatCapsuleColumn(
    level: AccentLevel,
    isActive: Boolean,
    activeColor: Color,
    width: Dp,
    height: Dp,
    palette: MinkonomePalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val capsuleShape = RoundedCornerShape(50)
    val borderColor by animateColorAsState(
        targetValue = if (isActive && level != AccentLevel.MUTED) {
            activeColor.copy(alpha = 0.72f)
        } else {
            palette.hairlineBorder
        },
        animationSpec = tween(durationMillis = 80),
        label = "beatBorder",
    )

    Column(
        modifier = modifier
            .size(width = width, height = height)
            .clip(capsuleShape)
            .background(palette.beatSlotFill)
            .border(if (isActive) 1.5.dp else 1.dp, borderColor, capsuleShape)
            .clickable(onClick = onClick)
            .padding(4.dp)
            .semantics { contentDescription = "Beat accent ${level.displayName}" },
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        val outerRadius = (width - 8.dp) / 2f
        for (segment in 3 downTo 1) {
            val isFilled = segment <= level.filledSegments
            val fill by animateColorAsState(
                targetValue = when {
                    !isFilled -> Color.Transparent
                    isActive -> activeColor
                    else -> palette.beatSegmentInactive
                },
                animationSpec = tween(durationMillis = 80),
                label = "seg$segment",
            )
            val shape = when (segment) {
                3 -> RoundedCornerShape(
                    topStart = outerRadius,
                    topEnd = outerRadius,
                    bottomStart = 4.dp,
                    bottomEnd = 4.dp,
                )
                1 -> RoundedCornerShape(
                    topStart = 4.dp,
                    topEnd = 4.dp,
                    bottomStart = outerRadius,
                    bottomEnd = outerRadius,
                )
                else -> RoundedCornerShape(4.dp)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(shape)
                    .background(fill),
            )
        }
    }
}

@Composable
private fun EditBracketRow(
    beatCount: Int,
    palette: MinkonomePalette,
    onClick: () -> Unit,
) {
    val bracketWidth = (beatCount * 48).coerceIn(160, 260).dp
    Box(contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier
                .width(bracketWidth)
                .height(14.dp),
        ) {
            val corner = 10.dp.toPx()
            val path = Path().apply {
                moveTo(0f, 0f)
                quadraticTo(0f, size.height, corner, size.height)
                lineTo(size.width - corner, size.height)
                quadraticTo(size.width, size.height, size.width, 0f)
            }
            drawPath(
                path = path,
                color = palette.hairlineBorder,
                style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round),
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(palette.elevatedSurface)
                .border(1.dp, palette.hairlineBorder, RoundedCornerShape(50))
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            Text(
                text = "Edit",
                color = palette.primaryText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
