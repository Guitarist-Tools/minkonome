package com.mgechev.minkonome.audio

import kotlin.math.roundToInt

/**
 * Result of recording a single tap-tempo event.
 */
data class TapTempoResult(
    val calculator: TapTempoCalculator,
    val bpm: Int?,
)

/**
 * Immutable tap-tempo calculator averaging recent intervals with inactivity reset.
 */
data class TapTempoCalculator(
    private val timestampsSeconds: List<Double> = emptyList(),
) {
    fun recordingTap(timestampSeconds: Double): TapTempoResult {
        val last = timestampsSeconds.lastOrNull()
        if (last != null && ((timestampSeconds - last) > RESET_TIMEOUT_SECONDS || timestampSeconds <= last)) {
            return TapTempoResult(TapTempoCalculator(listOf(timestampSeconds)), null)
        }

        val updated = (timestampsSeconds + timestampSeconds).takeLast(MAX_STORED_TAPS)
        val nextCalc = TapTempoCalculator(updated)
        if (updated.size < 2) {
            return TapTempoResult(nextCalc, null)
        }

        val totalSpan = updated.last() - updated.first()
        val averageInterval = totalSpan / (updated.size - 1)
        if (averageInterval <= 0.0) {
            return TapTempoResult(nextCalc, null)
        }

        val rawBpm = (60.0 / averageInterval).roundToInt()
        return TapTempoResult(nextCalc, MetronomeScheduler.clampedBpm(rawBpm))
    }

    fun reset(): TapTempoCalculator = TapTempoCalculator()

    companion object {
        const val RESET_TIMEOUT_SECONDS = 2.2
        const val MAX_STORED_TAPS = 6
    }
}
