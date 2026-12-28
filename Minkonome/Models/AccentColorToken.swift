import SwiftUI

/// Five minimalist highlight colors assignable to each beat accent tier.
public enum AccentColorToken: String, Codable, CaseIterable, Sendable, Identifiable {
    case white
    case green
    case amber
    case cyan
    case coral

    public var id: String { rawValue }

    /// Resolves to a SwiftUI Color adapted for Dark or Light mode contrast.
    public func color(for scheme: ColorScheme) -> Color {
        switch self {
        case .white:
            return scheme == .dark ? .white : Color(red: 0.11, green: 0.11, blue: 0.12)
        case .green:
            return Color(red: 0.44, green: 0.74, blue: 0.25)
        case .amber:
            return Color(red: 0.94, green: 0.64, blue: 0.22)
        case .cyan:
            return Color(red: 0.25, green: 0.76, blue: 0.91)
        case .coral:
            return Color(red: 0.87, green: 0.31, blue: 0.37)
        }
    }

    /// Swatch preview color shown inside the color picker row.
    public var swatchColor: Color {
        switch self {
        case .white: .white
        case .green: Color(red: 0.44, green: 0.74, blue: 0.25)
        case .amber: Color(red: 0.94, green: 0.64, blue: 0.22)
        case .cyan: Color(red: 0.25, green: 0.76, blue: 0.91)
        case .coral: Color(red: 0.87, green: 0.31, blue: 0.37)
        }
    }
}
