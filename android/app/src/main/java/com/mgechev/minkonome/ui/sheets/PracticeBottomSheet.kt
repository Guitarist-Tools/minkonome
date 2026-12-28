@file:OptIn(ExperimentalMaterial3Api::class)

package com.mgechev.minkonome.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mgechev.minkonome.model.PracticeLimitMode
import com.mgechev.minkonome.model.PracticeTimerConfig
import com.mgechev.minkonome.model.SessionEndBehavior
import com.mgechev.minkonome.state.MetronomeUiState
import com.mgechev.minkonome.state.MetronomeViewModel
import com.mgechev.minkonome.ui.main.SelectionRadioCircle
import com.mgechev.minkonome.ui.theme.MinkonomePalette

@Composable
fun PracticeBottomSheet(
    state: MetronomeUiState,
    viewModel: MetronomeViewModel,
    palette: MinkonomePalette,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val timer = state.practiceTimer

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.sheetBackground,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            SheetHeader(title = "Practice", palette = palette, onDismiss = onDismiss)

            ModeSegmentBar(
                selectedMode = timer.mode,
                palette = palette,
                onSelectMode = { mode -> viewModel.updatePracticeTimer { it.copy(mode = mode) } },
            )

            TargetStepperCard(
                config = timer,
                palette = palette,
                onAdjust = { direction ->
                    viewModel.updatePracticeTimer { current ->
                        if (current.mode == PracticeLimitMode.BY_TIME) {
                            current.copy(
                                durationSeconds = current.durationSeconds +
                                    direction * PracticeTimerConfig.DURATION_STEP_SECONDS,
                            )
                        } else {
                            current.copy(targetBars = current.targetBars + direction * 4)
                        }
                    }
                },
            )

            QuickLimitPills(timer = timer, palette = palette, viewModel = viewModel)
            SessionEndSection(
                selectedBehavior = timer.endBehavior,
                palette = palette,
                onSelect = { behavior -> viewModel.updatePracticeTimer { it.copy(endBehavior = behavior) } },
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ModeSegmentBar(
    selectedMode: PracticeLimitMode,
    palette: MinkonomePalette,
    onSelectMode: (PracticeLimitMode) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(palette.cardBackground)
            .border(1.dp, palette.hairlineBorder, RoundedCornerShape(50))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        PracticeLimitMode.entries.forEach { mode ->
            val selected = mode == selectedMode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) palette.elevatedSurface else Color.Transparent)
                    .clickable { onSelectMode(mode) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = mode.displayName,
                    color = if (selected) palette.primaryText else palette.secondaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun TargetStepperCard(
    config: PracticeTimerConfig,
    palette: MinkonomePalette,
    onAdjust: (Int) -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.cardBackground)
            .border(1.dp, palette.hairlineBorder, shape)
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        RoundAdjustButton(Icons.Outlined.Remove, palette) { onAdjust(-1) }

        if (config.mode == PracticeLimitMode.BY_TIME) {
            val mins = config.durationSeconds / 60
            val secs = config.durationSeconds % 60
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ClockPart("%02d".format(mins), "min", palette)
                Text(":", color = palette.secondaryText, fontSize = 34.sp, fontWeight = FontWeight.Light)
                ClockPart("%02d".format(secs), "sec", palette)
            }
        } else {
            ClockPart("${config.targetBars}", "bars", palette)
        }

        RoundAdjustButton(Icons.Outlined.Add, palette) { onAdjust(1) }
    }
}

@Composable
private fun ClockPart(value: String, unit: String, palette: MinkonomePalette) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = palette.primaryText, fontSize = 40.sp, fontWeight = FontWeight.Normal)
        Text(unit, color = palette.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun RoundAdjustButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    palette: MinkonomePalette,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(palette.elevatedSurface)
            .border(1.dp, palette.hairlineBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = palette.primaryText)
    }
}

@Composable
private fun QuickLimitPills(
    timer: PracticeTimerConfig,
    palette: MinkonomePalette,
    viewModel: MetronomeViewModel,
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (timer.mode == PracticeLimitMode.BY_TIME) {
            PracticeTimerConfig.quickDurationMinutes.forEach { minutes ->
                val seconds = minutes * 60
                QuickPillButton(
                    label = "$minutes min",
                    isSelected = timer.durationSeconds == seconds,
                    palette = palette,
                    onClick = {
                        viewModel.updatePracticeTimer {
                            it.copy(
                                durationSeconds = seconds,
                                endBehavior = if (it.endBehavior == SessionEndBehavior.NO_LIMIT) {
                                    SessionEndBehavior.PRACTICE_TIMER
                                } else {
                                    it.endBehavior
                                },
                            )
                        }
                    },
                )
            }
        } else {
            PracticeTimerConfig.quickBarCounts.forEach { bars ->
                QuickPillButton(
                    label = "$bars bars",
                    isSelected = timer.targetBars == bars,
                    palette = palette,
                    onClick = {
                        viewModel.updatePracticeTimer {
                            it.copy(
                                targetBars = bars,
                                endBehavior = if (it.endBehavior == SessionEndBehavior.NO_LIMIT) {
                                    SessionEndBehavior.SINGLE_RUN
                                } else {
                                    it.endBehavior
                                },
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun SessionEndSection(
    selectedBehavior: SessionEndBehavior,
    palette: MinkonomePalette,
    onSelect: (SessionEndBehavior) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SheetSectionLabel("SESSION END", palette)
        SessionEndBehavior.entries.forEach { behavior ->
            val selected = behavior == selectedBehavior
            val shape = RoundedCornerShape(18.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(palette.cardBackground)
                    .border(1.dp, palette.hairlineBorder, shape)
                    .clickable { onSelect(behavior) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(behavior.title, color = palette.primaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(behavior.subtitle, color = palette.secondaryText, fontSize = 13.sp)
                }
                SelectionRadioCircle(isSelected = selected, palette = palette)
            }
        }
    }
}
