import Foundation

/// Pure tap-tempo calculator averaging recent tap intervals with inactivity reset.
public struct TapTempoCalculator: Equatable, Sendable {
    public static let resetTimeoutSeconds: TimeInterval = 2.2
    public static let maxStoredTaps = 6

    private var timestamps: [TimeInterval] = []

    public init() {}

    /// Records a tap at `timestamp` and returns the updated calculator plus computed BPM if >= 2 taps exist.
    public func recordingTap(at timestamp: TimeInterval) -> (calculator: TapTempoCalculator, bpm: Int?) {
        var next = self
        if let last = next.timestamps.last, (timestamp - last) > Self.resetTimeoutSeconds || timestamp <= last {
            next.timestamps = [timestamp]
            return (next, nil)
        }

        next.timestamps.append(timestamp)
        if next.timestamps.count > Self.maxStoredTaps {
            next.timestamps.removeFirst(next.timestamps.count - Self.maxStoredTaps)
        }

        guard next.timestamps.count >= 2 else {
            return (next, nil)
        }

        let totalSpan = next.timestamps[next.timestamps.count - 1] - next.timestamps[0]
        let averageInterval = totalSpan / Double(next.timestamps.count - 1)
        guard averageInterval > 0 else { return (next, nil) }

        let rawBPM = Int((60.0 / averageInterval).rounded())
        return (next, MetronomeScheduler.clampedBPM(rawBPM))
    }

    /// Returns a cleared calculator with no stored tap history.
    public func reset() -> TapTempoCalculator {
        TapTempoCalculator()
    }
}
