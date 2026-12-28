package com.mgechev.minkonome.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TapTempoCalculatorTest {
    @Test
    fun singleTapReturnsNullBpm() {
        val result = TapTempoCalculator().recordingTap(10.0)
        assertNull(result.bpm)
    }

    @Test
    fun steadyHalfSecondTapsReturn120Bpm() {
        var calc = TapTempoCalculator()
        var latestBpm: Int? = null
        for (index in 0 until 4) {
            val res = calc.recordingTap(1.0 + index * 0.5)
            calc = res.calculator
            latestBpm = res.bpm
        }
        assertEquals(120, latestBpm)
    }

    @Test
    fun inactivityGapResetsTapHistory() {
        var calc = TapTempoCalculator()
        calc = calc.recordingTap(1.0).calculator
        val beforeGap = calc.recordingTap(1.5)
        assertEquals(120, beforeGap.bpm)

        val afterGap = beforeGap.calculator.recordingTap(5.0)
        assertNull(afterGap.bpm)

        val resumed = afterGap.calculator.recordingTap(5.6)
        assertEquals(100, resumed.bpm)
    }
}
