@file:OptIn(ExperimentalMaterial3Api::class)

package com.mgechev.minkonome.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mgechev.minkonome.model.AccentColorToken
import com.mgechev.minkonome.model.AccentLevel
import com.mgechev.minkonome.model.AccentTierStyle
import com.mgechev.minkonome.model.SoundCategory
import com.mgechev.minkonome.model.SoundVoice
import com.mgechev.minkonome.state.MetronomeUiState
import com.mgechev.minkonome.state.MetronomeViewModel
import com.mgechev.minkonome.ui.main.SelectionRadioCircle
import com.mgechev.minkonome.ui.theme.MinkonomePalette
import kotlin.math.roundToInt

@Composable
fun AccentsBottomSheet(
    state: MetronomeUiState,
    viewModel: MetronomeViewModel,
    palette: MinkonomePalette,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTier by remember { mutableStateOf(AccentLevel.STRONG) }
    var selectedCategory by remember { mutableStateOf(state.styleConfig.styleFor(selectedTier).voice.category) }

    LaunchedEffect(selectedTier) {
        selectedCategory = state.styleConfig.styleFor(selectedTier).voice.category
    }

    val tierStyle = state.styleConfig.styleFor(selectedTier)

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
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            SheetHeader(title = "Accents", palette = palette, onDismiss = onDismiss)

            TierCarousel(
                state = state,
                selectedTier = selectedTier,
                palette = palette,
                onSelectTier = { selectedTier = it },
                onDemo = { tier, voice -> viewModel.auditionVoice(voice, tier) },
            )

            Text(
                text = selectedTier.displayName,
                color = palette.primaryText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )

            ColorPickerCard(
                selectedColor = tierStyle.color,
                palette = palette,
                onSelectColor = { token ->
                    viewModel.updateAccentStyle(selectedTier) { it.copy(color = token) }
                },
            )

            SheetSectionLabel("SOUND SETTINGS", palette)
            VolumeCard(
                tier = selectedTier,
                tierStyle = tierStyle,
                palette = palette,
                onVolumeChange = { newVolume ->
                    viewModel.updateAccentStyle(selectedTier) { it.withClampedVolume(newVolume) }
                },
            )
            SoundPickerCard(
                selectedCategory = selectedCategory,
                selectedVoice = tierStyle.voice,
                palette = palette,
                onSelectCategory = { selectedCategory = it },
                onDemoVoice = { viewModel.auditionVoice(it, selectedTier) },
                onSelectVoice = { voice ->
                    viewModel.updateAccentStyle(selectedTier) { it.copy(voice = voice) }
                    viewModel.auditionVoice(voice, selectedTier)
                },
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TierCarousel(
    state: MetronomeUiState,
    selectedTier: AccentLevel,
    palette: MinkonomePalette,
    onSelectTier: (AccentLevel) -> Unit,
    onDemo: (AccentLevel, SoundVoice) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AccentLevel.editableTiers.forEach { tier ->
            val selected = tier == selectedTier
            val style = state.styleConfig.styleFor(tier)
            val color = style.color.resolveColor(palette.isDark)
            val cardShape = RoundedCornerShape(22.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(if (selected) 148.dp else 108.dp)
                    .clip(cardShape)
                    .background(palette.cardBackground)
                    .border(
                        width = 1.dp,
                        color = if (selected) color.copy(alpha = 0.45f) else palette.hairlineBorder,
                        shape = cardShape,
                    )
                    .clickable { onSelectTier(tier) }
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val pillWidth = when (tier) {
                    AccentLevel.SOFT -> 34.dp
                    AccentLevel.STRONG -> 34.dp
                    AccentLevel.REGULAR, AccentLevel.MUTED -> 28.dp
                }
                val pillHeight = when (tier) {
                    AccentLevel.SOFT -> 22.dp
                    AccentLevel.STRONG -> 52.dp
                    AccentLevel.REGULAR, AccentLevel.MUTED -> 64.dp
                }
                Box(
                    modifier = Modifier
                        .size(width = pillWidth, height = pillHeight)
                        .clip(RoundedCornerShape(50))
                        .background(color),
                )
                if (selected) {
                    Spacer(modifier = Modifier.height(12.dp))
                    DemoPillButton(palette = palette) { onDemo(tier, style.voice) }
                }
            }
        }
    }
}

@Composable
private fun ColorPickerCard(
    selectedColor: AccentColorToken,
    palette: MinkonomePalette,
    onSelectColor: (AccentColorToken) -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.cardBackground)
            .border(1.dp, palette.hairlineBorder, shape)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Color", color = palette.primaryText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AccentColorToken.entries.forEach { token ->
                val selected = token == selectedColor
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (selected) palette.cardBackground else token.swatchColor)
                        .border(
                            width = if (selected) 3.5.dp else 1.dp,
                            color = if (selected) token.swatchColor else palette.hairlineBorder,
                            shape = CircleShape,
                        )
                        .clickable { onSelectColor(token) },
                )
            }
        }
    }
}

@Composable
private fun VolumeCard(
    tier: AccentLevel,
    tierStyle: AccentTierStyle,
    palette: MinkonomePalette,
    onVolumeChange: (Float) -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.cardBackground)
            .border(1.dp, palette.hairlineBorder, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "${tier.displayName} volume",
            color = palette.primaryText,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Slider(
                value = tierStyle.volume,
                onValueChange = onVolumeChange,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = palette.primaryText,
                    activeTrackColor = palette.primaryText,
                    inactiveTrackColor = palette.secondarySurface,
                ),
            )
            Text(
                text = "${(tierStyle.volume * 100).roundToInt()}%",
                color = palette.secondaryText,
                fontSize = 14.sp,
                modifier = Modifier.width(44.dp),
            )
        }
    }
}

@Composable
private fun SoundPickerCard(
    selectedCategory: SoundCategory,
    selectedVoice: SoundVoice,
    palette: MinkonomePalette,
    onSelectCategory: (SoundCategory) -> Unit,
    onDemoVoice: (SoundVoice) -> Unit,
    onSelectVoice: (SoundVoice) -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.cardBackground)
            .border(1.dp, palette.hairlineBorder, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(palette.secondarySurface)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SoundCategory.entries.forEach { category ->
                val selected = category == selectedCategory
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) palette.cardBackground else Color.Transparent)
                        .clickable { onSelectCategory(category) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = category.displayName,
                        color = if (selected) palette.primaryText else palette.secondaryText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        val voices = selectedCategory.voices()
        voices.forEachIndexed { index, voice ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectVoice(voice) }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = voice.displayName,
                    color = palette.primaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
                DemoPillButton(palette = palette) { onDemoVoice(voice) }
                Spacer(modifier = Modifier.width(10.dp))
                SelectionRadioCircle(isSelected = voice == selectedVoice, palette = palette)
            }
            if (index < voices.lastIndex) {
                HorizontalDivider(color = palette.hairlineBorder)
            }
        }
    }
}

@Composable
private fun DemoPillButton(palette: MinkonomePalette, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(palette.elevatedSurface)
            .border(1.dp, palette.hairlineBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 5.dp),
    ) {
        Text("Demo", color = palette.primaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
