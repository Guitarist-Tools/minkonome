package com.mgechev.minkonome.audio

import com.mgechev.minkonome.model.AccentLevel
import com.mgechev.minkonome.model.Subdivision
import org.junit.Assert.assertEquals
import org.junit.Test

class MetronomeSchedulerTest {
    @Test
    fun clampsBpmToMusicalBounds() {
        assertEquals(MetronomeScheduler.MIN_BPM, MetronomeScheduler.clampedBpm(5))
        assertEquals(MetronomeScheduler.MAX_BPM, MetronomeScheduler.clampedBpm(500))
        assertEquals(128, MetronomeScheduler.clampedBpm(128))
    }

    @Test
    fun samplesPerStepMatchesExpectedSubdivisionInterval() {
        val rate = 48_000.0
        assertEquals(24_000.0, MetronomeScheduler.samplesPerStep(120, Subdivision.QUARTER, rate), 0.001)
        assertEquals(12_000.0, MetronomeScheduler.samplesPerStep(120, Subdivision.EIGHTH, rate), 0.001)
        assertEquals(8_000.0, MetronomeScheduler.samplesPerStep(120, Subdivision.TRIPLET, rate), 0.001)
        assertEquals(6_000.0, MetronomeScheduler.samplesPerStep(120, Subdivision.SIXTEENTH, rate), 0.001)
    }

    @Test
    fun accentResolutionRespectsSubdivisionRestsAndMainBeats() {
        val accents = listOf(AccentLevel.STRONG, AccentLevel.REGULAR, AccentLevel.MUTED, AccentLevel.SOFT)

        assertEquals(AccentLevel.STRONG, MetronomeScheduler.accentLevel(0, 0, accents, Subdivision.EIGHTH))
        assertEquals(AccentLevel.SOFT, MetronomeScheduler.accentLevel(0, 1, accents, Subdivision.EIGHTH))
        assertEquals(AccentLevel.MUTED, MetronomeScheduler.accentLevel(0, 1, accents, Subdivision.SWING_TRIPLET))
        assertEquals(AccentLevel.SOFT, MetronomeScheduler.accentLevel(0, 2, accents, Subdivision.SWING_TRIPLET))
        assertEquals(AccentLevel.MUTED, MetronomeScheduler.accentLevel(2, 0, accents, Subdivision.QUARTER))
    }

    @Test
    fun nextPositionWrapsSubstepsBeatsAndBarsCorrectly() {
        val step1 = MetronomeScheduler.nextPosition(0, 0, 0, 3, Subdivision.EIGHTH)
        assertEquals(StepPosition(0, 0, 1), step1)

        val step2 = MetronomeScheduler.nextPosition(0, 2, 1, 3, Subdivision.EIGHTH)
        assertEquals(StepPosition(1, 0, 0), step2)
    }
}
