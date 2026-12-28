import SwiftUI

/// Adaptive Dark & Light color tokens matching Minkonome's minimalist aesthetic.
public struct MinkonomePalette {
    public let scheme: ColorScheme

    public init(scheme: ColorScheme) {
        self.scheme = scheme
    }

    public var background: Color {
        scheme == .dark ? .black : Color(red: 0.965, green: 0.965, blue: 0.972)
    }

    public var sheetBackground: Color {
        scheme == .dark ? Color(red: 0.085, green: 0.085, blue: 0.092) : Color(red: 0.95, green: 0.95, blue: 0.96)
    }

    public var cardBackground: Color {
        scheme == .dark ? .black : .white
    }

    public var elevatedSurface: Color {
        scheme == .dark ? Color(red: 0.125, green: 0.125, blue: 0.135) : .white
    }

    public var secondarySurface: Color {
        scheme == .dark ? Color(red: 0.16, green: 0.16, blue: 0.175) : Color(red: 0.90, green: 0.90, blue: 0.92)
    }

    public var primaryText: Color {
        scheme == .dark ? .white : Color(red: 0.11, green: 0.11, blue: 0.12)
    }

    public var secondaryText: Color {
        scheme == .dark ? Color.white.opacity(0.55) : Color.black.opacity(0.52)
    }

    public var tertiaryText: Color {
        scheme == .dark ? Color.white.opacity(0.32) : Color.black.opacity(0.30)
    }

    public var hairlineBorder: Color {
        scheme == .dark ? Color.white.opacity(0.14) : Color.black.opacity(0.10)
    }

    public var beatSlotFill: Color {
        scheme == .dark ? Color(red: 0.09, green: 0.09, blue: 0.095) : Color(red: 0.93, green: 0.93, blue: 0.945)
    }

    public var beatSegmentInactive: Color {
        scheme == .dark ? Color(red: 0.22, green: 0.22, blue: 0.235) : Color(red: 0.17, green: 0.17, blue: 0.19)
    }

    public var invertedFill: Color {
        scheme == .dark ? .white : Color(red: 0.11, green: 0.11, blue: 0.12)
    }

    public var invertedText: Color {
        scheme == .dark ? .black : .white
    }
}
