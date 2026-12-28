package com.mgechev.minkonome.model

import kotlinx.serialization.Serializable

/**
 * Intensity tier for an individual beat within a measure.
 */
@Serializable
enum class AccentLevel(
    val filledSegments: Int,
    val baseGain: Float,
    val displayName: String,
) {
    MUTED(filledSegments = 0, baseGain = 0f, displayName = "Muted"),
    SOFT(filledSegments = 1, baseGain = 0.55f, displayName = "Subdivision"),
    REGULAR(filledSegments = 2, baseGain = 0.85f, displayName = "Regular beat"),
    STRONG(filledSegments = 3, baseGain = 1.0f, displayName = "Downbeat"),
    ;

    /** Cycles upward from MUTED -> SOFT -> REGULAR -> STRONG -> MUTED. */
    fun next(): AccentLevel {
        val values = entries
        return values[(ordinal + 1) % values.size]
    }

    companion object {
        /** Audible tiers displayed in the Accents customization carousel. */
        val editableTiers: List<AccentLevel> = listOf(SOFT, STRONG, REGULAR)
    }
}
