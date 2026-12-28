package com.mgechev.minkonome.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mgechev.minkonome.model.MetronomePreset
import com.mgechev.minkonome.ui.components.MiniAccentBars
import com.mgechev.minkonome.ui.components.SubdivisionGlyph
import com.mgechev.minkonome.ui.theme.MinkonomePalette

@Composable
fun PresetsDrawer(
    presets: List<MetronomePreset>,
    activePresetId: String?,
    palette: MinkonomePalette,
    onSelectPreset: (MetronomePreset) -> Unit,
    onAddPreset: () -> Unit,
    onDeletePreset: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.sheetBackground)
            .padding(top = 14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Presets",
                color = palette.primaryText,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(palette.elevatedSurface)
                    .border(1.dp, palette.hairlineBorder, CircleShape)
                    .clickable(onClick = onAddPreset)
                    .semantics { contentDescription = "Save current settings as preset" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    tint = palette.primaryText,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(presets, key = { it.id }) { preset ->
                PresetRowCard(
                    preset = preset,
                    isSelected = preset.id == activePresetId,
                    palette = palette,
                    onSelect = { onSelectPreset(preset) },
                    onDelete = { onDeletePreset(preset.id) },
                )
            }
        }
    }
}

@Composable
private fun PresetRowCard(
    preset: MetronomePreset,
    isSelected: Boolean,
    palette: MinkonomePalette,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(palette.cardBackground)
            .border(1.dp, palette.hairlineBorder, cardShape)
            .clickable(onClick = onSelect)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(palette.secondarySurface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.MusicNote,
                contentDescription = null,
                tint = palette.secondaryText,
                modifier = Modifier.size(18.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = preset.name,
                color = palette.primaryText,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("${preset.bpm} bpm", color = palette.secondaryText, fontSize = 12.sp)
                Text("·", color = palette.secondaryText, fontSize = 12.sp)
                Text(preset.timeSignature.displayLabel, color = palette.secondaryText, fontSize = 12.sp)
                Text("·", color = palette.secondaryText, fontSize = 12.sp)
                SubdivisionGlyph(
                    subdivision = preset.subdivision,
                    color = palette.secondaryText,
                    glyphHeight = 12.dp,
                )
                Text("·", color = palette.secondaryText, fontSize = 12.sp)
                MiniAccentBars(accents = preset.accents, color = palette.secondaryText)
            }
        }

        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .clickable(onClick = onDelete)
                .semantics { contentDescription = "Delete preset ${preset.name}" },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                tint = palette.tertiaryText,
                modifier = Modifier.size(18.dp),
            )
        }

        SelectionRadioCircle(isSelected = isSelected, palette = palette)
    }
}

@Composable
fun SelectionRadioCircle(
    isSelected: Boolean,
    palette: MinkonomePalette,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (isSelected) palette.invertedFill else palette.cardBackground)
            .border(
                width = 1.5.dp,
                color = if (isSelected) palette.invertedFill else palette.hairlineBorder,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = palette.invertedText,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}
