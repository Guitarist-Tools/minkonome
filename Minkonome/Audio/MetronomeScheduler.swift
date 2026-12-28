import Foundation

/// Position and intensity of one scheduled rhythmic step.
public struct ScheduledStep: Equatable, Sendable {
    public let barIndex: Int
    public let beatIndex: Int
    public let subStepIndex: Int
    public let accentLevel: AccentLevel

    public var isMainBeat: Bool {
        subStepIndex == 0
    }
}

/// Pure, deterministic timing math for metronome step intervals and accents.
public enum MetronomeScheduler {
    public static let minBPM = 20
    public static let maxBPM = 300
    public static let defaultBPM = 120

    /// Clamps any BPM value into the valid musical range.
    public static func clampedBPM(_ value: Int) -> Int {
        min(max(value, minBPM), maxBPM)
    }

    /// Exact fractional audio samples between consecutive subdivision ticks.
    public static func samplesPerStep(
        bpm: Int,
        subdivision: Subdivision,
        sampleRate: Double
    ) -> Double {
        let safeBPM = Double(clampedBPM(bpm))
        let stepsPerBeat = Double(max(1, subdivision.stepsPerBeat))
        let secondsPerBeat = 60.0 / safeBPM
        return (secondsPerBeat / stepsPerBeat) * sampleRate
    }

    /// Duration in seconds of one main beat at the given BPM.
    public static func beatDurationSeconds(bpm: Int) -> Double {
        60.0 / Double(clampedBPM(bpm))
    }

    /// Determines the audible accent tier at a specific beat and subdivision slot.
    public static func accentLevel(
        beatIndex: Int,
        subStepIndex: Int,
        accents: [AccentLevel],
        subdivision: Subdivision
    ) -> AccentLevel {
        let mask = subdivision.activeStepMask
        guard subStepIndex >= 0, subStepIndex < mask.count, mask[subStepIndex] else {
            return .muted
        }
        guard !accents.isEmpty else { return .regular }
        let safeBeat = ((beatIndex % accents.count) + accents.count) % accents.count
        if subStepIndex == 0 {
            return accents[safeBeat]
        }
        return .soft
    }

    /// Advances `(barIndex, beatIndex, subStepIndex)` forward by one subdivision step.
    public static func nextPosition(
        barIndex: Int,
        beatIndex: Int,
        subStepIndex: Int,
        beatsPerBar: Int,
        subdivision: Subdivision
    ) -> (barIndex: Int, beatIndex: Int, subStepIndex: Int) {
        let safeBeats = max(1, beatsPerBar)
        let stepsPerBeat = max(1, subdivision.stepsPerBeat)
        let nextSub = subStepIndex + 1
        if nextSub < stepsPerBeat {
            return (barIndex, beatIndex, nextSub)
        }
        let nextBeat = beatIndex + 1
        if nextBeat < safeBeats {
            return (barIndex, nextBeat, 0)
        }
        return (barIndex + 1, 0, 0)
    }
}
