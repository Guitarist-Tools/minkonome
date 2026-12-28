@file:OptIn(ExperimentalMaterial3Api::class)

package com.mgechev.minkonome.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mgechev.minkonome.state.MetronomeUiState
import com.mgechev.minkonome.state.MetronomeViewModel
import com.mgechev.minkonome.ui.components.MiniAccentBars
import com.mgechev.minkonome.ui.components.SubdivisionGlyph
import com.mgechev.minkonome.ui.theme.MinkonomePalette

@Composable
fun SavePresetBottomSheet(
    state: MetronomeUiState,
    viewModel: MetronomeViewModel,
    palette: MinkonomePalette,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.sheetBackground,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            SheetHeader(title = "New Preset", palette = palette, onDismiss = onDismiss)

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("Preset name (e.g., Warm-Up Groove)", color = palette.secondaryText) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.cardBackground,
                    unfocusedContainerColor = palette.cardBackground,
                    focusedTextColor = palette.primaryText,
                    unfocusedTextColor = palette.primaryText,
                    focusedBorderColor = palette.primaryText.copy(alpha = 0.45f),
                    unfocusedBorderColor = palette.hairlineBorder,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("${state.bpm} bpm", color = palette.secondaryText, fontSize = 13.sp)
                Text("·", color = palette.secondaryText, fontSize = 13.sp)
                Text(state.timeSignature.displayLabel, color = palette.secondaryText, fontSize = 13.sp)
                Text("·", color = palette.secondaryText, fontSize = 13.sp)
                SubdivisionGlyph(state.subdivision, palette.secondaryText, glyphHeight = 13.dp)
                Text("·", color = palette.secondaryText, fontSize = 13.sp)
                MiniAccentBars(state.accents, palette.secondaryText)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(palette.invertedFill)
                    .clickable {
                        viewModel.saveCurrentAsPreset(name)
                        onDismiss()
                    }
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Save Preset",
                    color = palette.invertedText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
