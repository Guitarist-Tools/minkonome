package com.mgechev.minkonome.model

import kotlinx.serialization.Serializable

/**
 * Rhythmic subdivision applied to every beat within a measure.
 */
@Serializable
enum class Subdivision(
    val stepsPerBeat: Int,
    val activeStepMask: List<Boolean>,
    val displayName: String,
) {
    QUARTER(1, listOf(true), "Quarter notes"),
    EIGHTH(2, listOf(true, true), "Eighth notes"),
    TRIPLET(3, listOf(true, true, true), "Triplets"),
    SIXTEENTH(4, listOf(true, true, true, true), "Sixteenth notes"),
    OFFBEAT_EIGHTH(2, listOf(false, true), "Off-beat eighths"),
    TRIPLET_REST_FIRST(3, listOf(false, true, true), "Triplet off-beat"),
    SWING_TRIPLET(3, listOf(true, false, true), "Swing triplet"),
    TRIPLET_REST_LAST(3, listOf(true, true, false), "Triplet front pair"),
}

/**
 * Musical meter defining beats per bar and beat unit value.
 */
@Serializable
data class TimeSignature(
    val beatsPerBar: Int = 4,
    val noteValue: Int = 4,
) {
    val safeBeatsPerBar: Int
        get() = beatsPerBar.coerceIn(MIN_BEATS, MAX_BEATS)

    val safeNoteValue: Int
        get() = if (noteValue in SUPPORTED_NOTE_VALUES) noteValue else 4

    val displayLabel: String
        get() = "$safeBeatsPerBar / $safeNoteValue"

    fun defaultAccents(): List<AccentLevel> = List(safeBeatsPerBar) { index ->
        when {
            index == 0 -> AccentLevel.STRONG
            safeNoteValue == 8 && safeBeatsPerBar % 3 == 0 && index % 3 == 0 -> AccentLevel.REGULAR
            safeNoteValue == 8 && safeBeatsPerBar % 3 == 0 -> AccentLevel.SOFT
            else -> AccentLevel.REGULAR
        }
    }

    fun resizedAccents(current: List<AccentLevel>): List<AccentLevel> {
        val fallback = defaultAccents()
        return List(safeBeatsPerBar) { index ->
            current.getOrElse(index) { fallback[index] }
        }
    }

    companion object {
        const val MIN_BEATS = 1
        const val MAX_BEATS = 16
        val SUPPORTED_NOTE_VALUES = listOf(2, 4, 8, 16)

        val commonPresets: List<TimeSignature> = listOf(
            TimeSignature(2, 4),
            TimeSignature(3, 4),
            TimeSignature(4, 4),
            TimeSignature(5, 4),
            TimeSignature(6, 8),
            TimeSignature(7, 8),
            TimeSignature(12, 8),
        )
    }
}
