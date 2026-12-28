import Foundation

/// Intensity tier for an individual beat within a measure.
public enum AccentLevel: Int, Codable, CaseIterable, Sendable, Hashable {
    case muted = 0
    case soft = 1
    case regular = 2
    case strong = 3

    /// Number of illuminated stacked segments in the beat capsule UI.
    public var filledSegments: Int {
        rawValue
    }

    /// Relative amplitude multiplier applied on top of tier volume.
    public var baseGain: Float {
        switch self {
        case .muted: 0.0
        case .soft: 0.55
        case .regular: 0.85
        case .strong: 1.0
        }
    }

    /// Cycles upward from muted -> soft -> regular -> strong -> muted.
    public var next: AccentLevel {
        AccentLevel(rawValue: (rawValue + 1) % Self.allCases.count) ?? .muted
    }

    /// Human-readable tier name used in the Accents customization sheet.
    public var displayName: String {
        switch self {
        case .muted: "Muted"
        case .soft: "Subdivision"
        case .regular: "Regular beat"
        case .strong: "Downbeat"
        }
    }

    /// Editable audible accent tiers shown in the Accents carousel.
    public static let editableTiers: [AccentLevel] = [.soft, .strong, .regular]
}
