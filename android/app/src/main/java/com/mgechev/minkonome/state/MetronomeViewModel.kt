package com.mgechev.minkonome.state

import android.app.Application
import android.net.Uri
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mgechev.minkonome.audio.MetronomeAudioEngine
import com.mgechev.minkonome.audio.MetronomePlaybackConfig
import com.mgechev.minkonome.audio.MetronomeScheduler
import com.mgechev.minkonome.audio.ScheduledStep
import com.mgechev.minkonome.audio.TapTempoCalculator
import com.mgechev.minkonome.model.AccentLevel
import com.mgechev.minkonome.model.AccentStyleConfig
import com.mgechev.minkonome.model.AccentTierStyle
import com.mgechev.minkonome.model.AppAppearance
import com.mgechev.minkonome.model.MetronomePreset
import com.mgechev.minkonome.model.PracticeLimitMode
import com.mgechev.minkonome.model.PracticeStats
import com.mgechev.minkonome.model.PracticeTimerConfig
import com.mgechev.minkonome.model.SoundVoice
import com.mgechev.minkonome.model.Subdivision
import com.mgechev.minkonome.model.TimeSignature
import com.mgechev.minkonome.service.MetronomePlaybackService
import com.mgechev.minkonome.ui.theme.HapticsFeedback
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * State coordinator connecting the Android audio engine, session timer, haptics, and persistence.
 */
class MetronomeViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val persistence = PersistenceStore(appContext)
    private val haptics = HapticsFeedback(appContext)
    private val audioEngine = MetronomeAudioEngine()
    private var tapCalculator = TapTempoCalculator()
    private var timerJob: Job? = null

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<MetronomeUiState> = _uiState.asStateFlow()

    init {
        audioEngine.setStepHandler(::handleAudioStep)
        MetronomePlaybackService.stopCallback = { stop(didCompleteGoal = false) }
        syncAudioEngine(_uiState.value)
    }

    override fun onCleared() {
        timerJob?.cancel()
        MetronomePlaybackService.stopCallback = null
        MetronomePlaybackService.stop(appContext)
        audioEngine.release()
        super.onCleared()
    }

    fun togglePlayback() {
        if (_uiState.value.isPlaying) stop() else start()
    }

    fun start() {
        val current = _uiState.value
        if (current.isPlaying) return
        haptics.mediumTap(current.isHapticsEnabled)
        _uiState.update {
            it.copy(
                isPlaying = true,
                completedBars = 0,
                sessionElapsedSeconds = 0,
                activeBeatIndex = 0,
                activeSubStepIndex = 0,
            )
        }
        val updated = _uiState.value
        syncAudioEngine(updated)
        audioEngine.start()
        startSessionClock()
        MetronomePlaybackService.startOrUpdate(
            context = appContext,
            bpm = updated.bpm,
            meter = updated.timeSignature.displayLabel,
            clock = updated.sessionClockLabel,
        )
        persist(updated)
    }

    fun stop(didCompleteGoal: Boolean = false) {
        val current = _uiState.value
        if (!current.isPlaying) return
        audioEngine.stop()
        timerJob?.cancel()
        timerJob = null
        MetronomePlaybackService.stop(appContext)
        _uiState.update {
            it.copy(isPlaying = false, activeBeatIndex = null, activeSubStepIndex = 0)
        }
        if (didCompleteGoal) {
            audioEngine.playCompletionChime()
            haptics.sessionCompleted(current.isHapticsEnabled)
        } else {
            haptics.lightTap(current.isHapticsEnabled)
        }
        persist(_uiState.value)
    }

    fun setBpm(newValue: Int, withHaptic: Boolean = false) {
        val clamped = MetronomeScheduler.clampedBpm(newValue)
        if (clamped == _uiState.value.bpm) return
        if (withHaptic) {
            haptics.selectionTick(_uiState.value.isHapticsEnabled)
        }
        mutatePersistedState { it.copy(bpm = clamped, activePresetId = null) }
    }

    fun adjustBpm(delta: Int) {
        setBpm(_uiState.value.bpm + delta, withHaptic = true)
    }

    fun registerTapTempo() {
        haptics.lightTap(_uiState.value.isHapticsEnabled)
        val nowSeconds = SystemClock.elapsedRealtime() / 1000.0
        val result = tapCalculator.recordingTap(nowSeconds)
        tapCalculator = result.calculator
        result.bpm?.let { computed -> setBpm(computed, withHaptic = false) }
    }

    fun setTimeSignature(signature: TimeSignature) {
        if (signature == _uiState.value.timeSignature) return
        haptics.selectionTick(_uiState.value.isHapticsEnabled)
        mutatePersistedState { state ->
            state.copy(
                timeSignature = signature,
                accents = signature.resizedAccents(state.accents),
                activePresetId = null,
            )
        }
    }

    fun setSubdivision(subdivision: Subdivision) {
        if (subdivision == _uiState.value.subdivision) return
        haptics.selectionTick(_uiState.value.isHapticsEnabled)
        mutatePersistedState { it.copy(subdivision = subdivision, activePresetId = null) }
    }

    fun cycleBeatAccent(index: Int) {
        val accents = _uiState.value.accents
        if (index !in accents.indices) return
        haptics.lightTap(_uiState.value.isHapticsEnabled)
        val updated = accents.toMutableList().apply { this[index] = this[index].next() }
        mutatePersistedState { it.copy(accents = updated, activePresetId = null) }
    }

    fun updateAccentStyle(level: AccentLevel, transform: (AccentTierStyle) -> AccentTierStyle) {
        mutatePersistedState { state ->
            state.copy(styleConfig = state.styleConfig.updating(level, transform))
        }
    }

    fun auditionVoice(voice: SoundVoice, level: AccentLevel) {
        val state = _uiState.value
        val volume = state.styleConfig.styleFor(level).volume.coerceAtLeast(0.35f)
        haptics.lightTap(state.isHapticsEnabled)
        audioEngine.audition(voice, level, volume)
    }

    fun updatePracticeTimer(transform: (PracticeTimerConfig) -> PracticeTimerConfig) {
        mutatePersistedState { state ->
            state.copy(practiceTimer = transform(state.practiceTimer).clamped())
        }
    }

    fun applyPreset(preset: MetronomePreset, autoStart: Boolean = false) {
        haptics.selectionTick(_uiState.value.isHapticsEnabled)
        mutatePersistedState { state ->
            state.copy(
                bpm = MetronomeScheduler.clampedBpm(preset.bpm),
                timeSignature = preset.timeSignature,
                subdivision = preset.subdivision,
                accents = preset.timeSignature.resizedAccents(preset.accents),
                activePresetId = preset.id,
            )
        }
        if (autoStart && !_uiState.value.isPlaying) {
            start()
        }
    }

    fun saveCurrentAsPreset(rawName: String) {
        val current = _uiState.value
        val title = rawName.trim().ifEmpty { "Preset ${current.presets.size + 1}" }
        val preset = MetronomePreset(
            id = UUID.randomUUID().toString(),
            name = title,
            bpm = current.bpm,
            timeSignature = current.timeSignature,
            subdivision = current.subdivision,
            accents = current.accents,
        )
        haptics.mediumTap(current.isHapticsEnabled)
        mutatePersistedState { state ->
            state.copy(presets = listOf(preset) + state.presets, activePresetId = preset.id)
        }
    }

    fun deletePreset(id: String) {
        mutatePersistedState { state ->
            state.copy(
                presets = state.presets.filterNot { it.id == id },
                activePresetId = if (state.activePresetId == id) null else state.activePresetId,
            )
        }
    }

    fun setAppearance(appearance: AppAppearance) =
        mutatePersistedState { it.copy(appearance = appearance) }

    fun setHapticsEnabled(enabled: Boolean) =
        mutatePersistedState { it.copy(isHapticsEnabled = enabled) }

    fun setBeatHapticsEnabled(enabled: Boolean) =
        mutatePersistedState { it.copy(isBeatHapticsEnabled = enabled) }

    fun setKeepScreenAwake(enabled: Boolean) =
        mutatePersistedState { it.copy(keepScreenAwake = enabled) }

    fun setFocusModePresented(presented: Boolean) {
        _uiState.update { it.copy(isFocusModePresented = presented) }
    }

    fun handleDeepLink(uri: Uri?) {
        if (uri == null || uri.scheme != "minkonome") return
        when (uri.host) {
            "start" -> start()
            "focus" -> {
                setFocusModePresented(true)
                start()
            }
            "preset" -> {
                val id = uri.pathSegments.firstOrNull() ?: return
                val preset = _uiState.value.presets.firstOrNull { it.id == id } ?: return
                applyPreset(preset, autoStart = true)
            }
        }
    }

    private fun handleAudioStep(step: ScheduledStep) {
        val current = _uiState.value
        if (!current.isPlaying) return
        if (current.practiceTimer.endBehavior.shouldStopAtLimit &&
            current.practiceTimer.mode == PracticeLimitMode.BY_BARS &&
            step.barIndex >= current.practiceTimer.targetBars
        ) {
            _uiState.update { it.copy(completedBars = current.practiceTimer.targetBars) }
            stop(didCompleteGoal = true)
            return
        }

        _uiState.update { state ->
            state.copy(
                completedBars = step.barIndex,
                activeSubStepIndex = step.subStepIndex,
                activeBeatIndex = if (step.isMainBeat) step.beatIndex else state.activeBeatIndex,
                beatPulseCount = if (step.isMainBeat) state.beatPulseCount + 1 else state.beatPulseCount,
            )
        }
        if (step.isMainBeat) {
            haptics.beatPulse(step.accentLevel, current.isHapticsEnabled && current.isBeatHapticsEnabled)
        }
    }

    private fun startSessionClock() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.isPlaying) {
                delay(1_000L)
                if (!_uiState.value.isPlaying) break
                advanceSessionSecond()
            }
        }
    }

    private fun advanceSessionSecond() {
        _uiState.update { state ->
            state.copy(
                sessionElapsedSeconds = state.sessionElapsedSeconds + 1,
                stats = state.stats.adding(1),
            )
        }
        val updated = _uiState.value
        MetronomePlaybackService.startOrUpdate(
            context = appContext,
            bpm = updated.bpm,
            meter = updated.timeSignature.displayLabel,
            clock = updated.sessionClockLabel,
        )
        if (updated.sessionElapsedSeconds % 10 == 0) {
            persist(updated)
        }
        if (updated.practiceTimer.endBehavior.shouldStopAtLimit &&
            updated.practiceTimer.mode == PracticeLimitMode.BY_TIME &&
            updated.sessionElapsedSeconds >= updated.practiceTimer.durationSeconds
        ) {
            stop(didCompleteGoal = true)
        }
    }

    private fun mutatePersistedState(transform: (MetronomeUiState) -> MetronomeUiState) {
        _uiState.update(transform)
        val updated = _uiState.value
        syncAudioEngine(updated)
        persist(updated)
        if (updated.isPlaying) {
            MetronomePlaybackService.startOrUpdate(
                context = appContext,
                bpm = updated.bpm,
                meter = updated.timeSignature.displayLabel,
                clock = updated.sessionClockLabel,
            )
        }
    }

    private fun syncAudioEngine(state: MetronomeUiState) {
        audioEngine.applyConfig(
            MetronomePlaybackConfig(
                bpm = state.bpm,
                beatsPerBar = state.timeSignature.safeBeatsPerBar,
                subdivision = state.subdivision,
                accents = state.accents,
                styleConfig = state.styleConfig,
            ),
        )
    }

    private fun persist(state: MetronomeUiState) {
        persistence.save(
            PersistedAppState(
                bpm = state.bpm,
                timeSignature = state.timeSignature,
                subdivision = state.subdivision,
                accents = state.accents,
                styleConfig = state.styleConfig,
                practiceTimer = state.practiceTimer,
                presets = state.presets,
                stats = state.stats,
                appearance = state.appearance,
                isHapticsEnabled = state.isHapticsEnabled,
                isBeatHapticsEnabled = state.isBeatHapticsEnabled,
                keepScreenAwake = state.keepScreenAwake,
                activePresetId = state.activePresetId,
            ),
        )
    }

    private fun loadInitialState(): MetronomeUiState {
        val loaded = persistence.load()
        return MetronomeUiState(
            bpm = MetronomeScheduler.clampedBpm(loaded.bpm),
            timeSignature = loaded.timeSignature,
            subdivision = loaded.subdivision,
            accents = loaded.timeSignature.resizedAccents(loaded.accents),
            styleConfig = loaded.styleConfig,
            practiceTimer = loaded.practiceTimer.clamped(),
            presets = loaded.presets,
            stats = loaded.stats,
            appearance = loaded.appearance,
            isHapticsEnabled = loaded.isHapticsEnabled,
            isBeatHapticsEnabled = loaded.isBeatHapticsEnabled,
            keepScreenAwake = loaded.keepScreenAwake,
            activePresetId = loaded.activePresetId,
        )
    }
}
