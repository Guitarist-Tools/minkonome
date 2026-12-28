import Foundation
import Observation
import UIKit

/// Main observable state coordinator linking metronome playback, presets, timer, and stats.
@MainActor
@Observable
public final class MetronomeStore {
    public private(set) var bpm: Int
    public private(set) var timeSignature: TimeSignature
    public private(set) var subdivision: Subdivision
    public private(set) var accents: [AccentLevel]
    public private(set) var styleConfig: AccentStyleConfig
    public private(set) var practiceTimer: PracticeTimerConfig
    public private(set) var presets: [MetronomePreset]
    public private(set) var stats: PracticeStats
    public var appearance: AppAppearance { didSet { persistState() } }
    public var isHapticsEnabled: Bool { didSet { persistState() } }
    public var isBeatHapticsEnabled: Bool { didSet { persistState() } }
    public var keepScreenAwake: Bool {
        didSet {
            syncIdleTimer()
            persistState()
        }
    }

    public private(set) var isPlaying = false
    public private(set) var activeBeatIndex: Int?
    public private(set) var activeSubStepIndex = 0
    public private(set) var completedBars = 0
    public private(set) var sessionElapsedSeconds = 0
    public private(set) var beatPulseCount = 0
    public private(set) var activePresetID: UUID?
    public var isFocusModePresented = false { didSet { syncIdleTimer() } }
    public var activeSheet: MetronomeSheet?
    public var isPresetsExpanded = false

    private let audioEngine: MetronomeAudioEngine
    private let persistence: PersistenceStore
    private let haptics: HapticsFeedback
    private let liveActivity: LiveActivityController
    private var tapCalculator = TapTempoCalculator()
    private var sessionTimerTask: Task<Void, Never>?

    public init(
        audioEngine: MetronomeAudioEngine = MetronomeAudioEngine(),
        persistence: PersistenceStore = PersistenceStore(),
        haptics: HapticsFeedback = HapticsFeedback(),
        liveActivity: LiveActivityController = LiveActivityController()
    ) {
        self.audioEngine = audioEngine
        self.persistence = persistence
        self.haptics = haptics
        self.liveActivity = liveActivity

        let loaded = persistence.load()
        self.bpm = MetronomeScheduler.clampedBPM(loaded.bpm)
        self.timeSignature = loaded.timeSignature
        self.subdivision = loaded.subdivision
        self.accents = loaded.timeSignature.resizedAccents(from: loaded.accents)
        self.styleConfig = loaded.styleConfig
        self.practiceTimer = loaded.practiceTimer
        self.presets = loaded.presets
        self.stats = loaded.stats
        self.appearance = loaded.appearance
        self.isHapticsEnabled = loaded.isHapticsEnabled
        self.isBeatHapticsEnabled = loaded.isBeatHapticsEnabled
        self.keepScreenAwake = loaded.keepScreenAwake

        wireAudioStepHandler()
        syncAudioEngine()
    }

    public var todayPracticeLabel: String {
        PracticeTimerConfig.formatCompactDuration(stats.secondsToday())
    }

    public var sessionClockLabel: String {
        if practiceTimer.endBehavior.shouldStopAtLimit && practiceTimer.mode == .byTime {
            let remaining = max(0, practiceTimer.durationSeconds - sessionElapsedSeconds)
            return PracticeTimerConfig.formatClock(remaining)
        }
        if practiceTimer.endBehavior.shouldStopAtLimit && practiceTimer.mode == .byBars {
            let remainingBars = max(0, practiceTimer.targetBars - completedBars)
            return "\(remainingBars) bars"
        }
        return PracticeTimerConfig.formatClock(sessionElapsedSeconds)
    }

    public func togglePlayback() {
        isPlaying ? stop() : start()
    }

    public func start() {
        guard !isPlaying else { return }
        haptics.mediumTap(enabled: isHapticsEnabled)
        completedBars = 0
        sessionElapsedSeconds = 0
        activeBeatIndex = 0
        activeSubStepIndex = 0
        isPlaying = true
        syncAudioEngine()
        audioEngine.start()
        startSessionClock()
        syncIdleTimer()
        liveActivity.start(sessionName: activePresetName, state: makeActivityState())
        persistState()
    }

    public func stop(didCompleteGoal: Bool = false) {
        guard isPlaying else { return }
        audioEngine.stop()
        sessionTimerTask?.cancel()
        sessionTimerTask = nil
        isPlaying = false
        activeBeatIndex = nil
        activeSubStepIndex = 0
        syncIdleTimer()
        if didCompleteGoal {
            audioEngine.playCompletionChime()
            haptics.sessionCompleted(enabled: isHapticsEnabled)
        } else {
            haptics.lightTap(enabled: isHapticsEnabled)
        }
        liveActivity.end(finalState: makeActivityState())
        persistState()
    }

    public func setBPM(_ newValue: Int, withHaptic: Bool = false) {
        let clamped = MetronomeScheduler.clampedBPM(newValue)
        guard clamped != bpm else { return }
        bpm = clamped
        activePresetID = nil
        if withHaptic {
            haptics.selectionChanged(enabled: isHapticsEnabled)
        }
        syncAudioEngine()
        persistState()
        if isPlaying {
            liveActivity.update(state: makeActivityState())
        }
    }

    public func adjustBPM(by delta: Int) {
        setBPM(bpm + delta, withHaptic: true)
    }

    public func registerTapTempo(now: TimeInterval = ProcessInfo.processInfo.systemUptime) {
        haptics.lightTap(enabled: isHapticsEnabled)
        let result = tapCalculator.recordingTap(at: now)
        tapCalculator = result.calculator
        if let computed = result.bpm {
            setBPM(computed, withHaptic: false)
        }
    }

    public func setTimeSignature(_ signature: TimeSignature) {
        guard signature != timeSignature else { return }
        haptics.selectionChanged(enabled: isHapticsEnabled)
        timeSignature = signature
        accents = signature.resizedAccents(from: accents)
        activePresetID = nil
        syncAudioEngine()
        persistState()
    }

    public func setSubdivision(_ newSubdivision: Subdivision) {
        guard newSubdivision != subdivision else { return }
        haptics.selectionChanged(enabled: isHapticsEnabled)
        subdivision = newSubdivision
        activePresetID = nil
        syncAudioEngine()
        persistState()
    }

    public func cycleBeatAccent(at index: Int) {
        guard index >= 0, index < accents.count else { return }
        haptics.lightTap(enabled: isHapticsEnabled)
        var updated = accents
        updated[index] = updated[index].next
        accents = updated
        activePresetID = nil
        syncAudioEngine()
        persistState()
    }

    public func updateAccentStyle(for level: AccentLevel, transform: (inout AccentTierStyle) -> Void) {
        styleConfig = styleConfig.updating(level, transform: transform)
        syncAudioEngine()
        persistState()
    }

    public func auditionVoice(_ voice: SoundVoice, for level: AccentLevel) {
        let volume = styleConfig.style(for: level).volume
        haptics.lightTap(enabled: isHapticsEnabled)
        audioEngine.audition(voice: voice, level: level, volume: max(0.35, volume))
    }

    public func updatePracticeTimer(_ transform: (inout PracticeTimerConfig) -> Void) {
        var updated = practiceTimer
        transform(&updated)
        updated.durationSeconds = min(
            max(updated.durationSeconds, PracticeTimerConfig.minDurationSeconds),
            PracticeTimerConfig.maxDurationSeconds
        )
        updated.targetBars = min(
            max(updated.targetBars, PracticeTimerConfig.minBars),
            PracticeTimerConfig.maxBars
        )
        practiceTimer = updated
        persistState()
    }

    public func applyPreset(_ preset: MetronomePreset, autoStart: Bool = false) {
        haptics.selectionChanged(enabled: isHapticsEnabled)
        bpm = MetronomeScheduler.clampedBPM(preset.bpm)
        timeSignature = preset.timeSignature
        subdivision = preset.subdivision
        accents = preset.timeSignature.resizedAccents(from: preset.accents)
        activePresetID = preset.id
        syncAudioEngine()
        persistState()
        if autoStart && !isPlaying {
            start()
        }
    }

    public func saveCurrentAsPreset(named rawName: String) {
        let trimmed = rawName.trimmingCharacters(in: .whitespacesAndNewlines)
        let title = trimmed.isEmpty ? "Preset \(presets.count + 1)" : trimmed
        let preset = MetronomePreset(
            name: title,
            bpm: bpm,
            timeSignature: timeSignature,
            subdivision: subdivision,
            accents: accents
        )
        presets.insert(preset, at: 0)
        activePresetID = preset.id
        haptics.mediumTap(enabled: isHapticsEnabled)
        persistState()
    }

    public func deletePreset(id: UUID) {
        presets.removeAll { $0.id == id }
        if activePresetID == id {
            activePresetID = nil
        }
        persistState()
    }

    public func handleDeepLink(_ url: URL) {
        guard url.scheme == "minkonome" else { return }
        switch url.host {
        case "start":
            start()
        case "stop":
            stop()
        case "focus":
            activeSheet = nil
            isFocusModePresented = true
            start()
        case "home":
            isFocusModePresented = false
            activeSheet = nil
            isPresetsExpanded = false
        case "presets":
            isFocusModePresented = false
            activeSheet = nil
            isPresetsExpanded = true
        case "rhythm", "practice", "accents", "settings":
            isFocusModePresented = false
            isPresetsExpanded = false
            activeSheet = url.host.flatMap(MetronomeSheet.init(rawValue:))
        case "dark":
            appearance = .dark
        case "light":
            appearance = .light
        case "preset":
            let idString = url.pathComponents.dropFirst().first
            if let idString, let uuid = UUID(uuidString: idString),
               let preset = presets.first(where: { $0.id == uuid }) {
                applyPreset(preset, autoStart: true)
            }
        default:
            break
        }
    }

    private var activePresetName: String {
        presets.first { $0.id == activePresetID }?.name ?? "Minkonome"
    }

    private func wireAudioStepHandler() {
        audioEngine.setStepHandler { [weak self] step in
            Task { @MainActor in
                self?.handleAudioStep(step)
            }
        }
    }

    private func handleAudioStep(_ step: ScheduledStep) {
        guard isPlaying else { return }
        if practiceTimer.endBehavior.shouldStopAtLimit,
           practiceTimer.mode == .byBars,
           step.barIndex >= practiceTimer.targetBars {
            completedBars = practiceTimer.targetBars
            stop(didCompleteGoal: true)
            return
        }

        completedBars = step.barIndex
        activeSubStepIndex = step.subStepIndex
        if step.isMainBeat {
            activeBeatIndex = step.beatIndex
            beatPulseCount += 1
            haptics.beatPulse(level: step.accentLevel, enabled: isHapticsEnabled && isBeatHapticsEnabled)
        }
    }

    private func startSessionClock() {
        sessionTimerTask?.cancel()
        sessionTimerTask = Task { [weak self] in
            while !Task.isCancelled {
                try? await Task.sleep(for: .seconds(1))
                guard !Task.isCancelled, let self, self.isPlaying else { break }
                self.advanceSessionSecond()
            }
        }
    }

    private func advanceSessionSecond() {
        sessionElapsedSeconds += 1
        stats = stats.adding(seconds: 1, on: Date())
        liveActivity.update(state: makeActivityState())

        if sessionElapsedSeconds.isMultiple(of: 10) {
            persistState()
        }

        if practiceTimer.endBehavior.shouldStopAtLimit,
           practiceTimer.mode == .byTime,
           sessionElapsedSeconds >= practiceTimer.durationSeconds {
            stop(didCompleteGoal: true)
        }
    }

    private func syncAudioEngine() {
        let config = MetronomePlaybackConfig(
            bpm: bpm,
            beatsPerBar: timeSignature.beatsPerBar,
            subdivision: subdivision,
            accents: accents,
            styleConfig: styleConfig
        )
        audioEngine.applyConfig(config)
    }

    private func syncIdleTimer() {
        UIApplication.shared.isIdleTimerDisabled = (isPlaying && keepScreenAwake) || isFocusModePresented
    }

    private func persistState() {
        let state = PersistedAppState(
            bpm: bpm,
            timeSignature: timeSignature,
            subdivision: subdivision,
            accents: accents,
            styleConfig: styleConfig,
            practiceTimer: practiceTimer,
            presets: presets,
            stats: stats,
            appearance: appearance,
            isHapticsEnabled: isHapticsEnabled,
            isBeatHapticsEnabled: isBeatHapticsEnabled,
            keepScreenAwake: keepScreenAwake
        )
        persistence.save(state, isPlaying: isPlaying, activePresetID: activePresetID)
    }

    private func makeActivityState() -> PracticeActivityAttributes.ContentState {
        let remaining: Int? = if practiceTimer.endBehavior.shouldStopAtLimit && practiceTimer.mode == .byTime {
            max(0, practiceTimer.durationSeconds - sessionElapsedSeconds)
        } else {
            nil
        }
        return PracticeActivityAttributes.ContentState(
            bpm: bpm,
            timeSignatureLabel: timeSignature.displayLabel,
            isPlaying: isPlaying,
            elapsedSeconds: sessionElapsedSeconds,
            remainingSeconds: remaining,
            currentBeat: (activeBeatIndex ?? 0) + 1,
            beatsPerBar: timeSignature.beatsPerBar
        )
    }
}
