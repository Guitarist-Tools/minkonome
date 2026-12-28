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
import androidx.compose.material.icons.outlined.Close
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mgechev.minkonome.model.Subdivision
import com.mgechev.minkonome.model.TimeSignature
import com.mgechev.minkonome.state.MetronomeUiState
import com.mgechev.minkonome.state.MetronomeViewModel
import com.mgechev.minkonome.ui.components.SubdivisionGlyph
import com.mgechev.minkonome.ui.main.BeatCapsuleColumn
import com.mgechev.minkonome.ui.theme.MinkonomePalette

@Composable
fun RhythmBottomSheet(
    state: MetronomeUiState,
    viewModel: MetronomeViewModel,
    palette: MinkonomePalette,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
            SheetHeader(title = "Rhythm", palette = palette, onDismiss = onDismiss)
            TimeSignatureSection(state = state, palette = palette, onSelect = viewModel::setTimeSignature)
            SubdivisionSection(
                selected = state.subdivision,
                palette = palette,
                onSelect = viewModel::setSubdivision,
            )
            AccentsPreviewSection(
                state = state,
                palette = palette,
                onCycleAccent = viewModel::cycleBeatAccent,
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TimeSignatureSection(
    state: MetronomeUiState,
    palette: MinkonomePalette,
    onSelect: (TimeSignature) -> Unit,
) {
    val sig = state.timeSignature
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SheetSectionLabel("TIME SIGNATURE", palette)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(palette.cardBackground)
                .border(1.dp, palette.hairlineBorder, RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NumberStepperColumn(
                value = sig.safeBeatsPerBar,
                palette = palette,
                onDecrement = { onSelect(TimeSignature(sig.safeBeatsPerBar - 1, sig.safeNoteValue)) },
                onIncrement = { onSelect(TimeSignature(sig.safeBeatsPerBar + 1, sig.safeNoteValue)) },
            )
            Text("/", color = palette.secondaryText, fontSize = 36.sp, fontWeight = FontWeight.ExtraLight)
            NumberStepperColumn(
                value = sig.safeNoteValue,
                palette = palette,
                onDecrement = {
                    val idx = TimeSignature.SUPPORTED_NOTE_VALUES.indexOf(sig.safeNoteValue)
                    val prev = TimeSignature.SUPPORTED_NOTE_VALUES.getOrElse(idx - 1) { 2 }
                    onSelect(TimeSignature(sig.safeBeatsPerBar, prev))
                },
                onIncrement = {
                    val idx = TimeSignature.SUPPORTED_NOTE_VALUES.indexOf(sig.safeNoteValue)
                    val next = TimeSignature.SUPPORTED_NOTE_VALUES.getOrElse(idx + 1) { 16 }
                    onSelect(TimeSignature(sig.safeBeatsPerBar, next))
                },
            )
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TimeSignature.commonPresets.forEach { preset ->
                val selected = preset == sig
                QuickPillButton(
                    label = preset.displayLabel,
                    isSelected = selected,
                    palette = palette,
                    onClick = { onSelect(preset) },
                )
            }
        }
    }
}

@Composable
private fun NumberStepperColumn(
    value: Int,
    palette: MinkonomePalette,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SmallCircleAction(Icons.Outlined.Remove, palette, onDecrement)
        Text(
            text = "$value",
            color = palette.primaryText,
            fontSize = 32.sp,
            fontWeight = FontWeight.Medium,
        )
        SmallCircleAction(Icons.Outlined.Add, palette, onIncrement)
    }
}

@Composable
private fun SubdivisionSection(
    selected: Subdivision,
    palette: MinkonomePalette,
    onSelect: (Subdivision) -> Unit,
) {
    val rows = Subdivision.entries.chunked(4)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SheetSectionLabel("SUBDIVISION", palette)
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowItems.forEach { subdivision ->
                    val isSelected = subdivision == selected
                    val shape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(shape)
                            .background(if (isSelected) palette.invertedFill else palette.cardBackground)
                            .border(
                                width = if (isSelected) 0.dp else 1.dp,
                                color = palette.hairlineBorder,
                                shape = shape,
                            )
                            .clickable { onSelect(subdivision) },
                        contentAlignment = Alignment.Center,
                    ) {
                        SubdivisionGlyph(
                            subdivision = subdivision,
                            color = if (isSelected) palette.invertedText else palette.primaryText,
                            glyphHeight = 18.dp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AccentsPreviewSection(
    state: MetronomeUiState,
    palette: MinkonomePalette,
    onCycleAccent: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SheetSectionLabel("ACCENTS", palette)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(palette.cardBackground)
                .border(1.dp, palette.hairlineBorder, RoundedCornerShape(20.dp))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            state.accents.forEachIndexed { index, level ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BeatCapsuleColumn(
                        level = level,
                        isActive = state.isPlaying && state.activeBeatIndex == index,
                        activeColor = state.styleConfig.styleFor(level).color.resolveColor(palette.isDark),
                        width = 38.dp,
                        height = 84.dp,
                        palette = palette,
                        onClick = { onCycleAccent(index) },
                    )
                    Text(
                        text = "${index + 1}",
                        color = palette.secondaryText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
fun SheetHeader(
    title: String,
    palette: MinkonomePalette,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Text(
            text = title,
            color = palette.primaryText,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.Center),
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(32.dp)
                .clip(CircleShape)
                .background(palette.secondarySurface)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Close",
                tint = palette.primaryText,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
fun SheetSectionLabel(text: String, palette: MinkonomePalette) {
    Text(
        text = text,
        color = palette.secondaryText,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
    )
}

@Composable
fun QuickPillButton(
    label: String,
    isSelected: Boolean,
    palette: MinkonomePalette,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (isSelected) palette.invertedFill else palette.cardBackground)
            .border(if (isSelected) 0.dp else 1.dp, palette.hairlineBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            color = if (isSelected) palette.invertedText else palette.primaryText,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun SmallCircleAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    palette: MinkonomePalette,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(palette.elevatedSurface)
            .border(1.dp, palette.hairlineBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.primaryText,
            modifier = Modifier.size(16.dp),
        )
    }
}
