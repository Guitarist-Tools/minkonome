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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mgechev.minkonome.model.AppAppearance
import com.mgechev.minkonome.state.MetronomeUiState
import com.mgechev.minkonome.state.MetronomeViewModel
import com.mgechev.minkonome.ui.components.BrandMark
import com.mgechev.minkonome.ui.theme.MinkonomePalette

@Composable
fun SettingsBottomSheet(
    state: MetronomeUiState,
    viewModel: MetronomeViewModel,
    palette: MinkonomePalette,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showingAbout by remember { mutableStateOf(false) }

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
            if (showingAbout) {
                AboutContent(
                    palette = palette,
                    onBack = { showingAbout = false },
                    onDismiss = onDismiss,
                )
            } else {
                SheetHeader(title = "Settings", palette = palette, onDismiss = onDismiss)
                WeeklyPracticeCard(state = state, palette = palette)
                AppearanceSection(
                    selected = state.appearance,
                    palette = palette,
                    onSelect = viewModel::setAppearance,
                )
                PlaybackTogglesSection(state = state, viewModel = viewModel, palette = palette)
                AboutEntrySection(palette = palette, onOpenAbout = { showingAbout = true })
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun AboutEntrySection(
    palette: MinkonomePalette,
    onOpenAbout: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SheetSectionLabel("ABOUT", palette)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(palette.cardBackground)
                .border(1.dp, palette.hairlineBorder, shape)
                .clickable(onClick = onOpenAbout)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BrandMark(size = 18.dp, color = palette.primaryText)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("About Minkonome", color = palette.primaryText, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text("Open source · GitHub & Guitarist Tools", color = palette.secondaryText, fontSize = 12.sp)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.tertiaryText,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun WeeklyPracticeCard(state: MetronomeUiState, palette: MinkonomePalette) {
    val summaries = state.stats.weeklySummaries()
    val weeklyMinutes = state.stats.weeklyMinutes()
    val streak = state.stats.currentStreakDays()
    val shape = RoundedCornerShape(22.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.cardBackground)
            .border(1.dp, palette.hairlineBorder, shape)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("$weeklyMinutes", color = palette.primaryText, fontSize = 36.sp)
                    Text(
                        "min",
                        color = palette.secondaryText,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(bottom = 5.dp),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = palette.primaryText,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "WEEKLY PRACTICE · $streak DAY STREAK",
                        color = palette.primaryText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp,
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            BrandMark(size = 16.dp, color = palette.primaryText)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            summaries.forEach { day ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = day.shortName,
                        color = if (day.isToday) palette.primaryText else palette.secondaryText,
                        fontSize = 11.sp,
                        fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium,
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (day.isToday) 2.dp else 1.dp,
                                color = if (day.isToday) palette.primaryText else palette.hairlineBorder,
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (day.hasPracticed) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = palette.primaryText,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppearanceSection(
    selected: AppAppearance,
    palette: MinkonomePalette,
    onSelect: (AppAppearance) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SheetSectionLabel("APPEARANCE", palette)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppAppearance.entries.forEach { option ->
                val isSelected = option == selected
                val shape = RoundedCornerShape(50)
                val icon = when (option) {
                    AppAppearance.DARK -> Icons.Outlined.DarkMode
                    AppAppearance.LIGHT -> Icons.Outlined.LightMode
                    AppAppearance.SYSTEM -> Icons.Outlined.BrightnessAuto
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shape)
                        .background(if (isSelected) palette.invertedFill else palette.cardBackground)
                        .border(if (isSelected) 0.dp else 1.dp, palette.hairlineBorder, shape)
                        .clickable { onSelect(option) }
                        .padding(vertical = 11.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) palette.invertedText else palette.primaryText,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = " ${option.displayName}",
                        color = if (isSelected) palette.invertedText else palette.primaryText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaybackTogglesSection(
    state: MetronomeUiState,
    viewModel: MetronomeViewModel,
    palette: MinkonomePalette,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SheetSectionLabel("PLAYBACK & HAPTICS", palette)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(palette.cardBackground)
                .border(1.dp, palette.hairlineBorder, shape)
                .padding(horizontal = 16.dp),
        ) {
            SettingsToggleRow(
                label = "Tactile control haptics",
                checked = state.isHapticsEnabled,
                palette = palette,
                onCheckedChange = viewModel::setHapticsEnabled,
            )
            HorizontalDivider(color = palette.hairlineBorder)
            SettingsToggleRow(
                label = "Haptic pulse on every beat",
                checked = state.isBeatHapticsEnabled,
                palette = palette,
                onCheckedChange = viewModel::setBeatHapticsEnabled,
            )
            HorizontalDivider(color = palette.hairlineBorder)
            SettingsToggleRow(
                label = "Keep screen awake while ticking",
                checked = state.keepScreenAwake,
                palette = palette,
                onCheckedChange = viewModel::setKeepScreenAwake,
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    palette: MinkonomePalette,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = palette.primaryText,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF70BD40),
            ),
        )
    }
}
