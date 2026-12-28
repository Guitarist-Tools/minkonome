package com.mgechev.minkonome.model

import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

@Serializable
enum class PracticeLimitMode(val displayName: String) {
    BY_TIME("By Time"),
    BY_BARS("By Bars"),
}

@Serializable
enum class SessionEndBehavior(val title: String, val subtitle: String) {
    NO_LIMIT("No Limit", "Keeps ticking continuously"),
    SINGLE_RUN("Single Run", "Stops when the limit ends"),
    PRACTICE_TIMER("Practice Timer", "Tracks countdown and chimes when done"),
    ;

    val shouldStopAtLimit: Boolean
        get() = this != NO_LIMIT
}

@Serializable
data class PracticeTimerConfig(
    val mode: PracticeLimitMode = PracticeLimitMode.BY_TIME,
    val durationSeconds: Int = 300,
    val targetBars: Int = 16,
    val endBehavior: SessionEndBehavior = SessionEndBehavior.NO_LIMIT,
) {
    fun clamped(): PracticeTimerConfig = copy(
        durationSeconds = durationSeconds.coerceIn(MIN_DURATION_SECONDS, MAX_DURATION_SECONDS),
        targetBars = targetBars.coerceIn(MIN_BARS, MAX_BARS),
    )

    companion object {
        const val MIN_DURATION_SECONDS = 15
        const val MAX_DURATION_SECONDS = 3600
        const val DURATION_STEP_SECONDS = 15
        const val MIN_BARS = 1
        const val MAX_BARS = 256
        val quickDurationMinutes = listOf(1, 3, 5, 10, 15, 30)
        val quickBarCounts = listOf(4, 8, 16, 32, 64)

        fun formatClock(totalSeconds: Int): String {
            val safe = totalSeconds.coerceAtLeast(0)
            val mins = safe / 60
            val secs = safe % 60
            return "%02d:%02d".format(mins, secs)
        }

        fun formatCompactDuration(totalSeconds: Int): String {
            val safe = totalSeconds.coerceAtLeast(0)
            val mins = safe / 60
            val secs = safe % 60
            return if (mins == 0) "$secs s" else "$mins min $secs s"
        }
    }
}

@Serializable
enum class AppAppearance(val displayName: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System"),
}

@Serializable
data class MetronomePreset(
    val id: String,
    val name: String,
    val bpm: Int,
    val timeSignature: TimeSignature,
    val subdivision: Subdivision,
    val accents: List<AccentLevel>,
) {
    companion object {
        val starterPresets: List<MetronomePreset> = listOf(
            MetronomePreset(
                id = "11111111-1111-1111-1111-111111111101",
                name = "Warm-Up Groove",
                bpm = 90,
                timeSignature = TimeSignature(4, 4),
                subdivision = Subdivision.QUARTER,
                accents = listOf(
                    AccentLevel.STRONG,
                    AccentLevel.REGULAR,
                    AccentLevel.REGULAR,
                    AccentLevel.REGULAR,
                ),
            ),
            MetronomePreset(
                id = "11111111-1111-1111-1111-111111111102",
                name = "Paradiddle Drill",
                bpm = 120,
                timeSignature = TimeSignature(4, 4),
                subdivision = Subdivision.SIXTEENTH,
                accents = listOf(
                    AccentLevel.STRONG,
                    AccentLevel.SOFT,
                    AccentLevel.REGULAR,
                    AccentLevel.SOFT,
                ),
            ),
            MetronomePreset(
                id = "11111111-1111-1111-1111-111111111103",
                name = "Slow Blues Shuffle",
                bpm = 60,
                timeSignature = TimeSignature(12, 8),
                subdivision = Subdivision.QUARTER,
                accents = listOf(
                    AccentLevel.STRONG, AccentLevel.SOFT, AccentLevel.SOFT,
                    AccentLevel.REGULAR, AccentLevel.SOFT, AccentLevel.SOFT,
                    AccentLevel.REGULAR, AccentLevel.SOFT, AccentLevel.SOFT,
                    AccentLevel.REGULAR, AccentLevel.SOFT, AccentLevel.SOFT,
                ),
            ),
            MetronomePreset(
                id = "11111111-1111-1111-1111-111111111104",
                name = "Jazz Waltz",
                bpm = 140,
                timeSignature = TimeSignature(3, 4),
                subdivision = Subdivision.SWING_TRIPLET,
                accents = listOf(AccentLevel.STRONG, AccentLevel.REGULAR, AccentLevel.REGULAR),
            ),
            MetronomePreset(
                id = "11111111-1111-1111-1111-111111111105",
                name = "Live Set",
                bpm = 130,
                timeSignature = TimeSignature(4, 4),
                subdivision = Subdivision.EIGHTH,
                accents = listOf(
                    AccentLevel.STRONG,
                    AccentLevel.REGULAR,
                    AccentLevel.REGULAR,
                    AccentLevel.REGULAR,
                ),
            ),
        )
    }
}

data class WeekdayPracticeSummary(
    val dayKey: String,
    val shortName: String,
    val practicedSeconds: Int,
    val isToday: Boolean,
) {
    val hasPracticed: Boolean
        get() = practicedSeconds > 0
}

@Serializable
data class PracticeStats(
    val secondsByDayKey: Map<String, Int> = emptyMap(),
) {
    fun adding(seconds: Int, date: LocalDate = LocalDate.now()): PracticeStats {
        if (seconds <= 0) return this
        val key = dayKey(date)
        val updated = secondsByDayKey.toMutableMap()
        updated[key] = (updated[key] ?: 0) + seconds
        return PracticeStats(updated)
    }

    fun secondsToday(referenceDate: LocalDate = LocalDate.now()): Int =
        secondsByDayKey[dayKey(referenceDate)] ?: 0

    fun weeklySeconds(referenceDate: LocalDate = LocalDate.now()): Int =
        weeklySummaries(referenceDate).sumOf { it.practicedSeconds }

    fun weeklyMinutes(referenceDate: LocalDate = LocalDate.now()): Int =
        weeklySeconds(referenceDate) / 60

    fun currentStreakDays(referenceDate: LocalDate = LocalDate.now()): Int {
        var cursor = if (secondsToday(referenceDate) > 0) referenceDate else referenceDate.minusDays(1)
        var streak = 0
        while ((secondsByDayKey[dayKey(cursor)] ?: 0) > 0) {
            streak += 1
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun weeklySummaries(referenceDate: LocalDate = LocalDate.now()): List<WeekdayPracticeSummary> {
        val monday = referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        return (0 until 7).map { offset ->
            val date = monday.plusDays(offset.toLong())
            val key = dayKey(date)
            WeekdayPracticeSummary(
                dayKey = key,
                shortName = labels[offset],
                practicedSeconds = secondsByDayKey[key] ?: 0,
                isToday = date == referenceDate,
            )
        }
    }

    companion object {
        private val formatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

        fun dayKey(date: LocalDate): String = date.format(formatter)
    }
}
