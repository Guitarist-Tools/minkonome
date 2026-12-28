package com.mgechev.minkonome.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Adaptive Dark and Light design tokens matching Minkonome's minimalist aesthetic.
 */
data class MinkonomePalette(val isDark: Boolean) {
    val background: Color = if (isDark) Color(0xFF000000) else Color(0xFFF6F6F8)
    val sheetBackground: Color = if (isDark) Color(0xFF151517) else Color(0xFFF2F2F5)
    val cardBackground: Color = if (isDark) Color(0xFF000000) else Color(0xFFFFFFFF)
    val elevatedSurface: Color = if (isDark) Color(0xFF202022) else Color(0xFFFFFFFF)
    val secondarySurface: Color = if (isDark) Color(0xFF29292D) else Color(0xFFE6E6EB)
    val primaryText: Color = if (isDark) Color(0xFFFFFFFF) else Color(0xFF1C1C1F)
    val secondaryText: Color = if (isDark) Color.White.copy(alpha = 0.56f) else Color.Black.copy(alpha = 0.52f)
    val tertiaryText: Color = if (isDark) Color.White.copy(alpha = 0.34f) else Color.Black.copy(alpha = 0.30f)
    val hairlineBorder: Color = if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.10f)
    val beatSlotFill: Color = if (isDark) Color(0xFF171719) else Color(0xFFEDEDEF)
    val beatSegmentInactive: Color = if (isDark) Color(0xFF38383C) else Color(0xFF2B2B30)
    val invertedFill: Color = if (isDark) Color(0xFFFFFFFF) else Color(0xFF1C1C1F)
    val invertedText: Color = if (isDark) Color(0xFF000000) else Color(0xFFFFFFFF)
}
