import Foundation

/// A saved metronome configuration shown in the Presets drawer and Widgets.
public struct MetronomePreset: Codable, Equatable, Identifiable, Sendable {
    public let id: UUID
    public var name: String
    public var bpm: Int
    public var timeSignature: TimeSignature
    public var subdivision: Subdivision
    public var accents: [AccentLevel]

    public init(
        id: UUID = UUID(),
        name: String,
        bpm: Int,
        timeSignature: TimeSignature,
        subdivision: Subdivision,
        accents: [AccentLevel]
    ) {
        self.id = id
        self.name = name
        self.bpm = bpm
        self.timeSignature = timeSignature
        self.subdivision = subdivision
        self.accents = timeSignature.resizedAccents(from: accents)
    }

    /// Default starter presets inspired by classic musical practice routines.
    public static let starterPresets: [MetronomePreset] = [
        MetronomePreset(
            id: UUID(uuidString: "11111111-1111-1111-1111-111111111101") ?? UUID(),
            name: "Warm-Up Groove",
            bpm: 90,
            timeSignature: TimeSignature(beatsPerBar: 4, noteValue: 4),
            subdivision: .quarter,
            accents: [.strong, .regular, .regular, .regular]
        ),
        MetronomePreset(
            id: UUID(uuidString: "11111111-1111-1111-1111-111111111102") ?? UUID(),
            name: "Paradiddle Drill",
            bpm: 120,
            timeSignature: TimeSignature(beatsPerBar: 4, noteValue: 4),
            subdivision: .sixteenth,
            accents: [.strong, .soft, .regular, .soft]
        ),
        MetronomePreset(
            id: UUID(uuidString: "11111111-1111-1111-1111-111111111103") ?? UUID(),
            name: "Slow Blues Shuffle",
            bpm: 60,
            timeSignature: TimeSignature(beatsPerBar: 12, noteValue: 8),
            subdivision: .quarter,
            accents: [
                .strong, .soft, .soft,
                .regular, .soft, .soft,
                .regular, .soft, .soft,
                .regular, .soft, .soft
            ]
        ),
        MetronomePreset(
            id: UUID(uuidString: "11111111-1111-1111-1111-111111111104") ?? UUID(),
            name: "Jazz Waltz",
            bpm: 140,
            timeSignature: TimeSignature(beatsPerBar: 3, noteValue: 4),
            subdivision: .swingTriplet,
            accents: [.strong, .regular, .regular]
        ),
        MetronomePreset(
            id: UUID(uuidString: "11111111-1111-1111-1111-111111111105") ?? UUID(),
            name: "Live Set",
            bpm: 130,
            timeSignature: TimeSignature(beatsPerBar: 4, noteValue: 4),
            subdivision: .eighth,
            accents: [.strong, .regular, .regular, .regular]
        )
    ]
}
