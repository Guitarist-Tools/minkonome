@preconcurrency import AVFoundation
import Foundation
import os

/// Snapshot of runtime playback parameters read lock-safely on the audio render thread.
public struct MetronomePlaybackConfig: Sendable, Equatable {
    public let bpm: Int
    public let beatsPerBar: Int
    public let subdivision: Subdivision
    public let accents: [AccentLevel]
    public let styleConfig: AccentStyleConfig

    public init(
        bpm: Int,
        beatsPerBar: Int,
        subdivision: Subdivision,
        accents: [AccentLevel],
        styleConfig: AccentStyleConfig
    ) {
        self.bpm = MetronomeScheduler.clampedBPM(bpm)
        self.beatsPerBar = max(1, beatsPerBar)
        self.subdivision = subdivision
        self.accents = accents
        self.styleConfig = styleConfig
    }
}

/// Real-time sample-accurate metronome audio engine backed by `AVAudioSourceNode`.
public final class MetronomeAudioEngine: @unchecked Sendable {
    private struct ActiveVoice {
        let buffer: [Float]
        var cursor: Int
    }

    private struct RenderState {
        var isPlaying = false
        var sampleRate: Double = ClickSoundSynthesizer.defaultSampleRate
        var bpm = MetronomeScheduler.defaultBPM
        var beatsPerBar = 4
        var subdivision: Subdivision = .quarter
        var accents: [AccentLevel] = TimeSignature(beatsPerBar: 4, noteValue: 4).defaultAccents()
        var strongBuffer: [Float] = []
        var regularBuffer: [Float] = []
        var softBuffer: [Float] = []
        var chimeBuffer: [Float] = []
        var activeVoices: [ActiveVoice] = []
        var samplesUntilNextStep: Double = 0
        var barIndex = 0
        var beatIndex = 0
        var subStepIndex = 0
    }

    private let stateLock: OSAllocatedUnfairLock<RenderState>
    private let engine = AVAudioEngine()
    private var sourceNode: AVAudioSourceNode?
    private let onStepCallback: OSAllocatedUnfairLock<(@Sendable (ScheduledStep) -> Void)?>

    public init() {
        self.stateLock = OSAllocatedUnfairLock(initialState: RenderState())
        self.onStepCallback = OSAllocatedUnfairLock(initialState: nil)
        setupEngineGraph()
    }

    deinit {
        engine.stop()
    }

    /// Registers a listener invoked on the main queue whenever a rhythmic step fires.
    public func setStepHandler(_ handler: (@Sendable (ScheduledStep) -> Void)?) {
        onStepCallback.withLock { $0 = handler }
    }

    /// Updates tempo, meter, subdivision, accents, and re-synthesizes click PCM buffers.
    public func applyConfig(_ config: MetronomePlaybackConfig) {
        let rate = currentSampleRate()
        let strong = ClickSoundSynthesizer.renderClick(
            voice: config.styleConfig.strong.voice,
            level: .strong,
            volume: config.styleConfig.strong.volume,
            sampleRate: rate
        )
        let regular = ClickSoundSynthesizer.renderClick(
            voice: config.styleConfig.regular.voice,
            level: .regular,
            volume: config.styleConfig.regular.volume,
            sampleRate: rate
        )
        let soft = ClickSoundSynthesizer.renderClick(
            voice: config.styleConfig.soft.voice,
            level: .soft,
            volume: config.styleConfig.soft.volume,
            sampleRate: rate
        )
        let chime = ClickSoundSynthesizer.renderCompletionChime(sampleRate: rate)

        stateLock.withLock { state in
            state.bpm = config.bpm
            state.beatsPerBar = config.beatsPerBar
            state.subdivision = config.subdivision
            state.accents = config.accents
            state.strongBuffer = strong
            state.regularBuffer = regular
            state.softBuffer = soft
            state.chimeBuffer = chime
            if state.beatIndex >= config.beatsPerBar {
                state.beatIndex = 0
                state.subStepIndex = 0
            }
        }
    }

    /// Starts real-time audio playback from beat 1 of bar 0.
    public func start() {
        configureAudioSession()
        startEngineIfNeeded()
        stateLock.withLock { state in
            state.barIndex = 0
            state.beatIndex = 0
            state.subStepIndex = 0
            state.samplesUntilNextStep = 0
            state.activeVoices.removeAll(keepingCapacity: true)
            state.isPlaying = true
        }
    }

    /// Stops ticking immediately while preserving synthesized click buffers.
    public func stop() {
        stateLock.withLock { state in
            state.isPlaying = false
            state.activeVoices.removeAll(keepingCapacity: true)
        }
    }

    /// Plays a single audition click for the Accents customization sheet.
    public func audition(voice: SoundVoice, level: AccentLevel, volume: Double) {
        configureAudioSession()
        startEngineIfNeeded()
        let buffer = ClickSoundSynthesizer.renderClick(
            voice: voice,
            level: level,
            volume: volume,
            sampleRate: currentSampleRate()
        )
        guard !buffer.isEmpty else { return }
        stateLock.withLock { state in
            Self.enqueueVoice(buffer, into: &state)
        }
    }

    /// Plays the gentle completion chime when a timed practice session finishes.
    public func playCompletionChime() {
        configureAudioSession()
        startEngineIfNeeded()
        stateLock.withLock { state in
            guard !state.chimeBuffer.isEmpty else { return }
            Self.enqueueVoice(state.chimeBuffer, into: &state)
        }
    }

    private func currentSampleRate() -> Double {
        let rate = engine.outputNode.outputFormat(forBus: 0).sampleRate
        return rate > 8_000 ? rate : ClickSoundSynthesizer.defaultSampleRate
    }

    private func setupEngineGraph() {
        let sampleRate = currentSampleRate()
        stateLock.withLock { $0.sampleRate = sampleRate }
        guard let format = AVAudioFormat(standardFormatWithSampleRate: sampleRate, channels: 1) else {
            return
        }

        let lock = stateLock
        let callbackLock = onStepCallback
        let node = AVAudioSourceNode(format: format) { _, _, frameCount, audioBufferList in
            let buffers = UnsafeMutableAudioBufferListPointer(audioBufferList)
            let pendingSteps = Self.renderFrames(
                frameCount: Int(frameCount),
                buffers: buffers,
                lock: lock
            )
            if !pendingSteps.isEmpty, let handler = callbackLock.withLock({ $0 }) {
                DispatchQueue.main.async {
                    for step in pendingSteps {
                        handler(step)
                    }
                }
            }
            return noErr
        }

        sourceNode = node
        engine.attach(node)
        engine.connect(node, to: engine.mainMixerNode, format: format)
        engine.prepare()
    }

    private static func renderFrames(
        frameCount: Int,
        buffers: UnsafeMutableAudioBufferListPointer,
        lock: OSAllocatedUnfairLock<RenderState>
    ) -> [ScheduledStep] {
        guard let firstBuffer = buffers.first,
              let channelData = firstBuffer.mData?.assumingMemoryBound(to: Float.self) else {
            return []
        }

        var firedSteps: [ScheduledStep] = []
        lock.withLockUnchecked { state in
            let stepLength = MetronomeScheduler.samplesPerStep(
                bpm: state.bpm,
                subdivision: state.subdivision,
                sampleRate: state.sampleRate
            )

            for frame in 0..<frameCount {
                if state.isPlaying {
                    if state.samplesUntilNextStep <= 0 {
                        let step = triggerCurrentStep(state: &state)
                        firedSteps.append(step)
                        state.samplesUntilNextStep += stepLength
                    }
                    state.samplesUntilNextStep -= 1
                }
                channelData[frame] = mixActiveVoices(state: &state)
            }
        }
        return firedSteps
    }

    private static func triggerCurrentStep(state: inout RenderState) -> ScheduledStep {
        let level = MetronomeScheduler.accentLevel(
            beatIndex: state.beatIndex,
            subStepIndex: state.subStepIndex,
            accents: state.accents,
            subdivision: state.subdivision
        )
        let step = ScheduledStep(
            barIndex: state.barIndex,
            beatIndex: state.beatIndex,
            subStepIndex: state.subStepIndex,
            accentLevel: level
        )
        let buffer: [Float] = switch level {
        case .strong: state.strongBuffer
        case .regular: state.regularBuffer
        case .soft: state.softBuffer
        case .muted: []
        }
        if !buffer.isEmpty {
            enqueueVoice(buffer, into: &state)
        }
        let next = MetronomeScheduler.nextPosition(
            barIndex: state.barIndex,
            beatIndex: state.beatIndex,
            subStepIndex: state.subStepIndex,
            beatsPerBar: state.beatsPerBar,
            subdivision: state.subdivision
        )
        state.barIndex = next.barIndex
        state.beatIndex = next.beatIndex
        state.subStepIndex = next.subStepIndex
        return step
    }

    private static func enqueueVoice(_ buffer: [Float], into state: inout RenderState) {
        if state.activeVoices.count >= 6 {
            state.activeVoices.removeFirst()
        }
        state.activeVoices.append(ActiveVoice(buffer: buffer, cursor: 0))
    }

    private static func mixActiveVoices(state: inout RenderState) -> Float {
        guard !state.activeVoices.isEmpty else { return 0 }
        var sum: Float = 0
        var index = state.activeVoices.count - 1
        while index >= 0 {
            let cursor = state.activeVoices[index].cursor
            let buffer = state.activeVoices[index].buffer
            if cursor < buffer.count {
                sum += buffer[cursor]
                state.activeVoices[index].cursor = cursor + 1
            } else {
                state.activeVoices.remove(at: index)
            }
            index -= 1
        }
        return max(-0.98, min(0.98, sum))
    }

    private func configureAudioSession() {
        #if os(iOS)
        let session = AVAudioSession.sharedInstance()
        do {
            try session.setCategory(.playback, mode: .default, options: [.mixWithOthers])
            try session.setPreferredIOBufferDuration(0.005)
            try session.setActive(true)
        } catch {
            // Audio session configuration may fail in restricted simulator environments;
            // continue gracefully so UI state and timer still operate.
        }
        #endif
    }

    private func startEngineIfNeeded() {
        guard !engine.isRunning else { return }
        do {
            try engine.start()
        } catch {
            // Keep app responsive even if hardware audio output is unavailable.
        }
    }
}
