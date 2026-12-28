import Foundation

/// How a practice session measures its target limit.
public enum PracticeLimitMode: String, Codable, CaseIterable, Sendable, Identifiable {
    case byTime
    case byBars

    public var id: String { rawValue }

    public var displayName: String {
        switch self {
        case .byTime: "By Time"
        case .byBars: "By Bars"
        }
    }
}

/// Behavior triggered once the configured timer or bar target completes.
public enum SessionEndBehavior: String, Codable, CaseIterable, Sendable, Identifiable {
    case noLimit
    case singleRun
    case practiceTimer

    public var id: String { rawValue }

    public var title: String {
        switch self {
        case .noLimit: "No Limit"
        case .singleRun: "Single Run"
        case .practiceTimer: "Practice Timer"
        }
    }

    public var subtitle: String {
        switch self {
        case .noLimit: "Keeps ticking continuously"
        case .singleRun: "Stops when the limit ends"
        case .practiceTimer: "Tracks countdown and chimes when done"
        }
    }

    /// Whether playback automatically stops upon reaching the target duration or bar count.
    public var shouldStopAtLimit: Bool {
        self != .noLimit
    }
}

/// Persisted practice timer settings.
public struct PracticeTimerConfig: Codable, Equatable, Sendable {
    public static let minDurationSeconds = 15
    public static let maxDurationSeconds = 3600
    public static let durationStepSeconds = 15
    public static let minBars = 1
    public static let maxBars = 256
    public static let quickDurationMinutes = [1, 3, 5, 10, 15, 30]
    public static let quickBarCounts = [4, 8, 16, 32, 64]

    public var mode: PracticeLimitMode
    public var durationSeconds: Int
    public var targetBars: Int
    public var endBehavior: SessionEndBehavior

    public static let `default` = PracticeTimerConfig(
        mode: .byTime,
        durationSeconds: 300,
        targetBars: 16,
        endBehavior: .noLimit
    )

    /// Formats a second count as MM:SS.
    public static func formatClock(_ totalSeconds: Int) -> String {
        let clamped = max(0, totalSeconds)
        let minutes = clamped / 60
        let seconds = clamped % 60
        return String(format: "%02d:%02d", minutes, seconds)
    }

    /// Formats elapsed practice seconds in a compact human label (e.g., "10 min 10 s").
    public static func formatCompactDuration(_ totalSeconds: Int) -> String {
        let clamped = max(0, totalSeconds)
        let minutes = clamped / 60
        let seconds = clamped % 60
        if minutes == 0 {
            return "\(seconds) s"
        }
        return "\(minutes) min \(seconds) s"
    }
}
