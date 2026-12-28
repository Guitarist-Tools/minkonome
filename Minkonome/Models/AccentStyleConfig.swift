import Foundation

/// Visual and audio styling for one audible accent tier.
public struct AccentTierStyle: Codable, Equatable, Sendable {
    public var color: AccentColorToken
    public var volume: Double
    public var voice: SoundVoice

    public init(color: AccentColorToken, volume: Double, voice: SoundVoice) {
        self.color = color
        self.volume = min(max(volume, 0.0), 1.0)
        self.voice = voice
    }
}

/// Complete per-tier styling map for strong, regular, and soft/subdivision hits.
public struct AccentStyleConfig: Codable, Equatable, Sendable {
    public var strong: AccentTierStyle
    public var regular: AccentTierStyle
    public var soft: AccentTierStyle

    public static let `default` = AccentStyleConfig(
        strong: AccentTierStyle(color: .white, volume: 1.0, voice: .plainTick),
        regular: AccentTierStyle(color: .white, volume: 0.85, voice: .plainTick),
        soft: AccentTierStyle(color: .amber, volume: 0.60, voice: .classicClick)
    )

    /// Returns the style configured for a given accent tier.
    public func style(for level: AccentLevel) -> AccentTierStyle {
        switch level {
        case .strong: strong
        case .regular: regular
        case .soft, .muted: soft
        }
    }

    /// Returns a new config with the given tier updated without mutating self.
    public func updating(_ level: AccentLevel, transform: (inout AccentTierStyle) -> Void) -> AccentStyleConfig {
        var copy = self
        switch level {
        case .strong: transform(&copy.strong)
        case .regular: transform(&copy.regular)
        case .soft, .muted: transform(&copy.soft)
        }
        return copy
    }
}
