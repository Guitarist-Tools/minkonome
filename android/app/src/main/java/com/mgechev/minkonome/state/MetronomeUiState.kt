package com.mgechev.minkonome.state

import com.mgechev.minkonome.audio.MetronomeScheduler
import com.mgechev.minkonome.model.AccentLevel
import com.mgechev.minkonome.model.AccentStyleConfig
import com.mgechev.minkonome.model.AppAppearance
import com.mgechev.minkonome.model.MetronomePreset
import com.mgechev.minkonome.model.PracticeLimitMode
import com.mgechev.minkonome.model.PracticeStats
import com.mgechev.minkonome.model.PracticeTimerConfig
import com.mgechev.minkonome.model.Subdivision
import com.mgechev.minkonome.model.TimeSignature

/**
 * Immutable UI snapshot observed by Jetpack Compose screens and bottom sheets.
 */
data class MetronomeUiState(
    val bpm: Int = MetronomeScheduler.DEFAULT_BPM,
    val timeSignature: TimeSignature = TimeSignature(4, 4),
    val subdivision: Subdivision = Subdivision.QUARTER,
    val accents: List<AccentLevel> = TimeSignature(4, 4).defaultAccents(),
    val styleConfig: AccentStyleConfig = AccentStyleConfig(),
    val practiceTimer: PracticeTimerConfig = PracticeTimerConfig(),
    val presets: List<MetronomePreset> = MetronomePreset.starterPresets,
    val stats: PracticeStats = PracticeStats(),
    val appearance: AppAppearance = AppAppearance.DARK,
    val isHapticsEnabled: Boolean = true,
    val isBeatHapticsEnabled: Boolean = false,
    val keepScreenAwake: Boolean = true,
    val activePresetId: String? = null,
    val isPlaying: Boolean = false,
    val activeBeatIndex: Int? = null,
    val activeSubStepIndex: Int = 0,
    val completedBars: Int = 0,
    val sessionElapsedSeconds: Int = 0,
    val beatPulseCount: Int = 0,
    val isFocusModePresented: Boolean = false,
) {
    val todayPracticeLabel: String
        get() = PracticeTimerConfig.formatCompactDuration(stats.secondsToday())

    val sessionClockLabel: String
        get() = when {
            practiceTimer.endBehavior.shouldStopAtLimit && practiceTimer.mode == PracticeLimitMode.BY_TIME -> {
                val remaining = (practiceTimer.durationSeconds - sessionElapsedSeconds).coerceAtLeast(0)
                PracticeTimerConfig.formatClock(remaining)
            }
            practiceTimer.endBehavior.shouldStopAtLimit && practiceTimer.mode == PracticeLimitMode.BY_BARS -> {
                val remainingBars = (practiceTimer.targetBars - completedBars).coerceAtLeast(0)
                "$remainingBars bars"
            }
            else -> PracticeTimerConfig.formatClock(sessionElapsedSeconds)
        }
}
