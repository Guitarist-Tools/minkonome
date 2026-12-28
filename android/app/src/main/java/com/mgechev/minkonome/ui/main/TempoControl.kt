package com.mgechev.minkonome.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Swipe
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mgechev.minkonome.audio.MetronomeScheduler
import com.mgechev.minkonome.ui.theme.MinkonomePalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TempoControl(
    bpm: Int,
    palette: MinkonomePalette,
    onSetBpm: (Int) -> Unit,
    onAdjustBpm: (Int) -> Unit,
    onTapTempo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentBpm by rememberUpdatedState(bpm)
    var accumulatedDrag by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            RepeatableStepperButton(
                icon = Icons.Outlined.Remove,
                label = "Decrease BPM",
                palette = palette,
                onStep = { onAdjustBpm(-1) },
            )

            Text(
                text = "$bpm",
                color = palette.primaryText,
                fontSize = 96.sp,
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier
                    .widthIn(min = 192.dp)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragStart = { accumulatedDrag = 0f },
                            onDragEnd = { accumulatedDrag = 0f },
                            onDragCancel = { accumulatedDrag = 0f },
                        ) { _, dragAmount ->
                            accumulatedDrag += dragAmount
                            val stepThresholdPx = 18f
                            val steps = (accumulatedDrag / stepThresholdPx).toInt()
                            if (steps != 0) {
                                accumulatedDrag -= steps * stepThresholdPx
                                onSetBpm(MetronomeScheduler.clampedBpm(currentBpm + steps))
                            }
                        }
                    }
                    .semantics { contentDescription = "Tempo $bpm beats per minute" },
            )

            RepeatableStepperButton(
                icon = Icons.Outlined.Add,
                label = "Increase BPM",
                palette = palette,
                onStep = { onAdjustBpm(1) },
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text("Swipe", color = palette.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Icon(
                    imageVector = Icons.Outlined.Swipe,
                    contentDescription = null,
                    tint = palette.secondaryText,
                    modifier = Modifier.size(14.dp),
                )
                Text("BPM", color = palette.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(palette.elevatedSurface)
                    .border(1.dp, palette.hairlineBorder, RoundedCornerShape(50))
                    .clickable(onClick = onTapTempo)
                    .padding(horizontal = 13.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "TAP",
                    color = palette.primaryText,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun RepeatableStepperButton(
    icon: ImageVector,
    label: String,
    palette: MinkonomePalette,
    onStep: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val latestOnStep by rememberUpdatedState(onStep)

    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 64.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        latestOnStep()
                        val repeatJob = scope.launch {
                            delay(360L)
                            while (true) {
                                latestOnStep()
                                delay(75L)
                            }
                        }
                        tryAwaitRelease()
                        repeatJob.cancel()
                    },
                )
            }
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.secondaryText,
            modifier = Modifier.size(24.dp),
        )
    }
}
