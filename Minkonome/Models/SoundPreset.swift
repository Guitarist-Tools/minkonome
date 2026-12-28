import Foundation

/// Timbre families available in the Accents sound picker.
public enum SoundCategory: String, Codable, CaseIterable, Sendable, Identifiable {
    case classic
    case digital
    case drum
    case wood

    public var id: String { rawValue }

    public var displayName: String {
        switch self {
        case .classic: "Classic"
        case .digital: "Digital"
        case .drum: "Drum"
        case .wood: "Wood"
        }
    }

    public var voices: [SoundVoice] {
        SoundVoice.allCases.filter { $0.category == self }
    }
}

/// Individual synthesized metronome click voices grouped by category.
public enum SoundVoice: String, Codable, CaseIterable, Sendable, Identifiable {
    // Classic
    case plainTick
    case classicClick
    case mechanical
    case crispPulse

    // Digital
    case sineBlip
    case squarePing
    case hiTechTick
    case subBass

    // Drum
    case rimshot
    case sidestick
    case hiHat
    case cowbell

    // Wood
    case woodblock
    case clave
    case marimba
    case templeBlock

    public var id: String { rawValue }

    public var category: SoundCategory {
        switch self {
        case .plainTick, .classicClick, .mechanical, .crispPulse:
            return .classic
        case .sineBlip, .squarePing, .hiTechTick, .subBass:
            return .digital
        case .rimshot, .sidestick, .hiHat, .cowbell:
            return .drum
        case .woodblock, .clave, .marimba, .templeBlock:
            return .wood
        }
    }

    public var displayName: String {
        switch self {
        case .plainTick: "Plain tick"
        case .classicClick: "Classic click"
        case .mechanical: "Mechanical"
        case .crispPulse: "Crisp pulse"
        case .sineBlip: "Sine blip"
        case .squarePing: "Square ping"
        case .hiTechTick: "Hi-tech tick"
        case .subBass: "Sub bass"
        case .rimshot: "Rimshot"
        case .sidestick: "Sidestick"
        case .hiHat: "Hi-hat"
        case .cowbell: "Cowbell"
        case .woodblock: "Woodblock"
        case .clave: "Clave"
        case .marimba: "Marimba"
        case .templeBlock: "Temple block"
        }
    }
}
