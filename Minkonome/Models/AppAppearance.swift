import SwiftUI

/// User-selected app color scheme preference.
public enum AppAppearance: String, Codable, CaseIterable, Sendable, Identifiable {
    case dark
    case light
    case system

    public var id: String { rawValue }

    public var displayName: String {
        switch self {
        case .dark: "Dark"
        case .light: "Light"
        case .system: "System"
        }
    }

    public var preferredColorScheme: ColorScheme? {
        switch self {
        case .dark: .dark
        case .light: .light
        case .system: nil
        }
    }
}

/// Modal sheets presented over the main metronome interface.
public enum MetronomeSheet: String, Identifiable, Sendable {
    case rhythm
    case practice
    case accents
    case settings
    case about
    case savePreset

    public var id: String { rawValue }
}
