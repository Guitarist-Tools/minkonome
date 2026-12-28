package com.mgechev.minkonome.model

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

/**
 * Five minimalist highlight colors assignable to each beat accent tier.
 */
@Serializable
enum class AccentColorToken(val label: String, val swatchHex: Long) {
    WHITE(label = "white", swatchHex = 0xFFFFFFFF),
    GREEN(label = "green", swatchHex = 0xFF70BD40),
    AMBER(label = "amber", swatchHex = 0xFFF0A338),
    CYAN(label = "cyan", swatchHex = 0xFF40C2E8),
    CORAL(label = "coral", swatchHex = 0xFFDE4F5E),
    ;

    val swatchColor: Color
        get() = Color(swatchHex)

    fun resolveColor(isDarkTheme: Boolean): Color = when {
        this == WHITE && !isDarkTheme -> Color(0xFF1C1C1F)
        else -> swatchColor
    }
}
