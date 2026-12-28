package com.mgechev.minkonome.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PracticeStatsTest {
    @Test
    fun aggregatesDailyWeeklyPracticeAndStreak() {
        val wednesday = LocalDate.of(2026, 12, 23)
        val tuesday = wednesday.minusDays(1)
        val monday = wednesday.minusDays(2)

        val stats = PracticeStats()
            .adding(600, monday)
            .adding(900, tuesday)
            .adding(300, wednesday)

        assertEquals(300, stats.secondsToday(wednesday))
        assertEquals(1800, stats.weeklySeconds(wednesday))
        assertEquals(30, stats.weeklyMinutes(wednesday))
        assertEquals(3, stats.currentStreakDays(wednesday))

        val summaries = stats.weeklySummaries(wednesday)
        assertEquals(7, summaries.size)
        assertTrue(summaries[0].hasPracticed)
        assertTrue(summaries[2].isToday)
        assertFalse(summaries[6].hasPracticed)
    }

    @Test
    fun timeSignatureResizesAccentsPreservingExistingPattern() {
        val sixEight = TimeSignature(6, 8)
        val resized = sixEight.resizedAccents(listOf(AccentLevel.STRONG, AccentLevel.MUTED, AccentLevel.REGULAR))
        assertEquals(6, resized.size)
        assertEquals(AccentLevel.STRONG, resized[0])
        assertEquals(AccentLevel.MUTED, resized[1])
        assertEquals(AccentLevel.REGULAR, resized[2])
    }
}
