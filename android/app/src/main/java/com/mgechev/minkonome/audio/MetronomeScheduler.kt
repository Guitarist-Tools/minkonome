package com.mgechev.minkonome.audio

import com.mgechev.minkonome.model.AccentLevel
import com.mgechev.minkonome.model.Subdivision

/**
 * Position and accent intensity of one scheduled rhythmic step.
 */
data class ScheduledStep(
    val barIndex: Int,
    val beatIndex: Int,
    val subStepIndex: Int,
    val accentLevel: AccentLevel,
) {
    val isMainBeat: Boolean
        get() = subStepIndex == 0
}

/**
 * Position triplet for advancing the bar/beat/subdivision cursor.
 */
data class StepPosition(
    val barIndex: Int,
    val beatIndex: Int,
    val subStepIndex: Int,
)

/**
 * Pure, deterministic timing math for metronome step intervals and accents.
 */
object MetronomeScheduler {
    const val MIN_BPM = 20
    const val MAX_BPM = 300
    const val DEFAULT_BPM = 120

    fun clampedBpm(value: Int): Int = value.coerceIn(MIN_BPM, MAX_BPM)

    fun samplesPerStep(bpm: Int, subdivision: Subdivision, sampleRate: Double): Double {
        val safeBpm = clampedBpm(bpm).toDouble()
        val stepsPerBeat = subdivision.stepsPerBeat.coerceAtLeast(1).toDouble()
        val secondsPerBeat = 60.0 / safeBpm
        return (secondsPerBeat / stepsPerBeat) * sampleRate
    }

    fun beatDurationMillis(bpm: Int): Long = (60_000.0 / clampedBpm(bpm)).toLong()

    fun accentLevel(
        beatIndex: Int,
        subStepIndex: Int,
        accents: List<AccentLevel>,
        subdivision: Subdivision,
    ): AccentLevel {
        val mask = subdivision.activeStepMask
        if (subStepIndex !in mask.indices || !mask[subStepIndex]) return AccentLevel.MUTED
        if (accents.isEmpty()) return AccentLevel.REGULAR
        val safeBeat = ((beatIndex % accents.size) + accents.size) % accents.size
        return if (subStepIndex == 0) accents[safeBeat] else AccentLevel.SOFT
    }

    fun nextPosition(
        barIndex: Int,
        beatIndex: Int,
        subStepIndex: Int,
        beatsPerBar: Int,
        subdivision: Subdivision,
    ): StepPosition {
        val safeBeats = beatsPerBar.coerceAtLeast(1)
        val stepsPerBeat = subdivision.stepsPerBeat.coerceAtLeast(1)
        val nextSub = subStepIndex + 1
        if (nextSub < stepsPerBeat) {
            return StepPosition(barIndex, beatIndex, nextSub)
        }
        val nextBeat = beatIndex + 1
        if (nextBeat < safeBeats) {
            return StepPosition(barIndex, nextBeat, 0)
        }
        return StepPosition(barIndex + 1, 0, 0)
    }
}
