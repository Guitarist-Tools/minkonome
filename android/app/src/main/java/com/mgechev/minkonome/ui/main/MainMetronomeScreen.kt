package com.mgechev.minkonome.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mgechev.minkonome.state.MetronomeUiState
import com.mgechev.minkonome.state.MetronomeViewModel
import com.mgechev.minkonome.ui.components.SubdivisionGlyph
import com.mgechev.minkonome.ui.components.TimeSignatureGlyph
import com.mgechev.minkonome.ui.sheets.AccentsBottomSheet
import com.mgechev.minkonome.ui.sheets.PracticeBottomSheet
import com.mgechev.minkonome.ui.sheets.RhythmBottomSheet
import com.mgechev.minkonome.ui.sheets.SavePresetBottomSheet
import com.mgechev.minkonome.ui.sheets.SettingsBottomSheet
import com.mgechev.minkonome.ui.theme.MinkonomePalette

private enum class ActiveSheet {
    RHYTHM,
    PRACTICE,
    ACCENTS,
    SETTINGS,
    SAVE_PRESET,
}

@Composable
fun MainMetronomeScreen(
    state: MetronomeUiState,
    viewModel: MetronomeViewModel,
    palette: MinkonomePalette,
    modifier: Modifier = Modifier,
) {
    var isPresetsExpanded by remember { mutableStateOf(false) }
    var activeSheet by remember { mutableStateOf<ActiveSheet?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (!isPresetsExpanded) {
            TopStatusBar(
                todayLabel = state.todayPracticeLabel,
                activeSessionLabel = if (state.isPlaying) state.sessionClockLabel else null,
                isLimitActive = state.practiceTimer.endBehavior.shouldStopAtLimit,
                palette = palette,
                onOpenPractice = { activeSheet = ActiveSheet.PRACTICE },
                onOpenFocusMode = { viewModel.setFocusModePresented(true) },
                onOpenSettings = { activeSheet = ActiveSheet.SETTINGS },
            )

            Spacer(modifier = Modifier.weight(0.55f))
            RhythmShortcutRow(
                state = state,
                palette = palette,
                onClick = { activeSheet = ActiveSheet.RHYTHM },
            )
            Spacer(modifier = Modifier.weight(0.45f))
        } else {
            Spacer(modifier = Modifier.height(14.dp))
        }

        BeatBarsRow(
            accents = state.accents,
            activeBeatIndex = state.activeBeatIndex,
            styleConfig = state.styleConfig,
            isCompact = isPresetsExpanded,
            palette = palette,
            onTapBeat = viewModel::cycleBeatAccent,
            onTapEdit = { activeSheet = ActiveSheet.ACCENTS },
        )

        if (isPresetsExpanded) {
            Text(
                text = "${state.bpm}",
                color = palette.primaryText,
                fontSize = 32.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(top = 10.dp),
            )
        } else {
            Spacer(modifier = Modifier.weight(0.7f))
            TempoControl(
                bpm = state.bpm,
                palette = palette,
                onSetBpm = { viewModel.setBpm(it, withHaptic = true) },
                onAdjustBpm = viewModel::adjustBpm,
                onTapTempo = viewModel::registerTapTempo,
            )
            Spacer(modifier = Modifier.weight(0.45f))
        }

        HalftoneStartButton(
            isPlaying = state.isPlaying,
            beatPulseCount = state.beatPulseCount,
            isCompact = isPresetsExpanded,
            palette = palette,
            onToggle = viewModel::togglePlayback,
        )

        PresetsToggleRow(
            isExpanded = isPresetsExpanded,
            palette = palette,
            onToggle = { isPresetsExpanded = !isPresetsExpanded },
        )

        AnimatedVisibility(
            visible = isPresetsExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
            modifier = Modifier.weight(1f, fill = true),
        ) {
            PresetsDrawer(
                presets = state.presets,
                activePresetId = state.activePresetId,
                palette = palette,
                onSelectPreset = { viewModel.applyPreset(it) },
                onAddPreset = { activeSheet = ActiveSheet.SAVE_PRESET },
                onDeletePreset = viewModel::deletePreset,
            )
        }
    }

    when (activeSheet) {
        ActiveSheet.RHYTHM -> RhythmBottomSheet(state, viewModel, palette) { activeSheet = null }
        ActiveSheet.PRACTICE -> PracticeBottomSheet(state, viewModel, palette) { activeSheet = null }
        ActiveSheet.ACCENTS -> AccentsBottomSheet(state, viewModel, palette) { activeSheet = null }
        ActiveSheet.SETTINGS -> SettingsBottomSheet(state, viewModel, palette) { activeSheet = null }
        ActiveSheet.SAVE_PRESET -> SavePresetBottomSheet(state, viewModel, palette) { activeSheet = null }
        null -> Unit
    }
}

@Composable
private fun RhythmShortcutRow(
    state: MetronomeUiState,
    palette: MinkonomePalette,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 28.dp, vertical = 8.dp)
            .semantics { contentDescription = "Edit time signature and subdivision" },
        horizontalArrangement = Arrangement.spacedBy(56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TimeSignatureGlyph(
            timeSignature = state.timeSignature,
            color = palette.primaryText,
            fontSize = 22.sp,
        )
        SubdivisionGlyph(
            subdivision = state.subdivision,
            color = palette.primaryText,
            glyphHeight = 22.dp,
        )
    }
}

@Composable
private fun PresetsToggleRow(
    isExpanded: Boolean,
    palette: MinkonomePalette,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (isExpanded) Icons.Outlined.KeyboardArrowDown else Icons.Outlined.KeyboardArrowUp,
            contentDescription = null,
            tint = palette.secondaryText,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = if (isExpanded) "Hide" else "Presets",
            color = palette.secondaryText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}
