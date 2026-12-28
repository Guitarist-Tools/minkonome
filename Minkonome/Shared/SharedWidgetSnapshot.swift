import Foundation

/// Shared storage constants and snapshot model read by both the app and WidgetKit extension.
public enum SharedStorageConfig {
    public static let appGroupID = "group.com.mgechev.minkonome"
    public static let snapshotKey = "minkonome.widget.snapshot.v1"

    public static func sharedDefaults() -> UserDefaults {
        UserDefaults(suiteName: appGroupID) ?? .standard
    }
}

/// Lightweight Codable snapshot published to Home and Lock Screen widgets.
public struct SharedWidgetSnapshot: Codable, Equatable, Sendable {
    public let bpm: Int
    public let timeSignature: TimeSignature
    public let subdivision: Subdivision
    public let isPlaying: Bool
    public let stats: PracticeStats
    public let presets: [MetronomePreset]
    public let activePresetID: UUID?
    public let updatedAt: Date

    public static let placeholder = SharedWidgetSnapshot(
        bpm: 120,
        timeSignature: TimeSignature(beatsPerBar: 4, noteValue: 4),
        subdivision: .quarter,
        isPlaying: false,
        stats: PracticeStats(),
        presets: MetronomePreset.starterPresets,
        activePresetID: nil,
        updatedAt: Date()
    )

    /// Loads the latest persisted snapshot or returns the placeholder when none exists.
    public static func load(from defaults: UserDefaults = SharedStorageConfig.sharedDefaults()) -> SharedWidgetSnapshot {
        guard let data = defaults.data(forKey: SharedStorageConfig.snapshotKey),
              let decoded = try? JSONDecoder().decode(SharedWidgetSnapshot.self, from: data) else {
            return .placeholder
        }
        return decoded
    }

    /// Saves this snapshot into the shared UserDefaults container.
    public func save(to defaults: UserDefaults = SharedStorageConfig.sharedDefaults()) {
        guard let data = try? JSONEncoder().encode(self) else { return }
        defaults.set(data, forKey: SharedStorageConfig.snapshotKey)
    }
}
