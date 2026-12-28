import Foundation

/// Musical meter defining beats per bar and note unit value.
public struct TimeSignature: Codable, Equatable, Hashable, Sendable {
    public static let minBeats = 1
    public static let maxBeats = 16
    public static let supportedNoteValues = [2, 4, 8, 16]

    public let beatsPerBar: Int
    public let noteValue: Int

    public init(beatsPerBar: Int, noteValue: Int) {
        self.beatsPerBar = min(max(beatsPerBar, Self.minBeats), Self.maxBeats)
        self.noteValue = Self.supportedNoteValues.contains(noteValue) ? noteValue : 4
    }

    public var displayLabel: String {
        "\(beatsPerBar) / \(noteValue)"
    }

    /// Generates a sensible default accent array for this meter.
    public func defaultAccents() -> [AccentLevel] {
        guard beatsPerBar > 0 else { return [.strong] }
        return (0..<beatsPerBar).map { index in
            if index == 0 { return .strong }
            if noteValue == 8 && beatsPerBar.isMultiple(of: 3) && index.isMultiple(of: 3) {
                return .regular
            }
            if noteValue == 8 && beatsPerBar.isMultiple(of: 3) {
                return .soft
            }
            return .regular
        }
    }

    /// Preserves existing beat accents while resizing to match this time signature.
    public func resizedAccents(from current: [AccentLevel]) -> [AccentLevel] {
        let fallback = defaultAccents()
        return (0..<beatsPerBar).map { index in
            index < current.count ? current[index] : fallback[index]
        }
    }

    public static let commonPresets: [TimeSignature] = [
        TimeSignature(beatsPerBar: 2, noteValue: 4),
        TimeSignature(beatsPerBar: 3, noteValue: 4),
        TimeSignature(beatsPerBar: 4, noteValue: 4),
        TimeSignature(beatsPerBar: 5, noteValue: 4),
        TimeSignature(beatsPerBar: 6, noteValue: 8),
        TimeSignature(beatsPerBar: 7, noteValue: 8),
        TimeSignature(beatsPerBar: 12, noteValue: 8)
    ]
}
