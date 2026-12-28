import Foundation

/// Rhythmic subdivision applied to every beat within a bar.
public enum Subdivision: String, Codable, CaseIterable, Sendable, Identifiable {
    case quarter
    case eighth
    case triplet
    case sixteenth
    case offbeatEighth
    case tripletRestFirst
    case swingTriplet
    case tripletRestLast

    public var id: String { rawValue }

    /// Total equal slices per beat.
    public var stepsPerBeat: Int {
        switch self {
        case .quarter: 1
        case .eighth, .offbeatEighth: 2
        case .triplet, .tripletRestFirst, .swingTriplet, .tripletRestLast: 3
        case .sixteenth: 4
        }
    }

    /// Mask indicating which slice indices inside a beat produce an audible click.
    public var activeStepMask: [Bool] {
        switch self {
        case .quarter: [true]
        case .eighth: [true, true]
        case .triplet: [true, true, true]
        case .sixteenth: [true, true, true, true]
        case .offbeatEighth: [false, true]
        case .tripletRestFirst: [false, true, true]
        case .swingTriplet: [true, false, true]
        case .tripletRestLast: [true, true, false]
        }
    }

    /// Accessibility label for VoiceOver and preset subtitles.
    public var displayName: String {
        switch self {
        case .quarter: "Quarter notes"
        case .eighth: "Eighth notes"
        case .triplet: "Triplets"
        case .sixteenth: "Sixteenth notes"
        case .offbeatEighth: "Off-beat eighths"
        case .tripletRestFirst: "Triplet off-beat"
        case .swingTriplet: "Swing triplet"
        case .tripletRestLast: "Triplet front pair"
        }
    }
}
