import Foundation
import WidgetKit

/// Complete serializable snapshot of user preferences, presets, and practice history.
public struct PersistedAppState: Codable, Equatable, Sendable {
    public var bpm: Int
    public var timeSignature: TimeSignature
    public var subdivision: Subdivision
    public var accents: [AccentLevel]
    public var styleConfig: AccentStyleConfig
    public var practiceTimer: PracticeTimerConfig
    public var presets: [MetronomePreset]
    public var stats: PracticeStats
    public var appearance: AppAppearance
    public var isHapticsEnabled: Bool
    public var isBeatHapticsEnabled: Bool
    public var keepScreenAwake: Bool

    public static let `default` = PersistedAppState(
        bpm: MetronomeScheduler.defaultBPM,
        timeSignature: TimeSignature(beatsPerBar: 4, noteValue: 4),
        subdivision: .quarter,
        accents: [.strong, .regular, .regular, .regular],
        styleConfig: .default,
        practiceTimer: .default,
        presets: MetronomePreset.starterPresets,
        stats: PracticeStats(),
        appearance: .dark,
        isHapticsEnabled: true,
        isBeatHapticsEnabled: false,
        keepScreenAwake: true
    )
}

/// Persists app state and syncs lightweight widget snapshots to the shared App Group store.
public final class PersistenceStore: @unchecked Sendable {
    private static let appStateKey = "minkonome.app.state.v1"
    private let defaults: UserDefaults

    public init(defaults: UserDefaults = SharedStorageConfig.sharedDefaults()) {
        self.defaults = defaults
    }

    public func load() -> PersistedAppState {
        guard let data = defaults.data(forKey: Self.appStateKey),
              let decoded = try? JSONDecoder().decode(PersistedAppState.self, from: data) else {
            return .default
        }
        return decoded
    }

    public func save(_ state: PersistedAppState, isPlaying: Bool, activePresetID: UUID?) {
        if let encoded = try? JSONEncoder().encode(state) {
            defaults.set(encoded, forKey: Self.appStateKey)
        }
        let snapshot = SharedWidgetSnapshot(
            bpm: state.bpm,
            timeSignature: state.timeSignature,
            subdivision: state.subdivision,
            isPlaying: isPlaying,
            stats: state.stats,
            presets: state.presets,
            activePresetID: activePresetID,
            updatedAt: Date()
        )
        snapshot.save(to: defaults)
        WidgetCenter.shared.reloadAllTimelines()
    }
}
