import SwiftUI

/// Compact row of mini vertical capsules showing a preset's beat accent pattern.
public struct MiniAccentBarsView: View {
    public let accents: [AccentLevel]
    public let color: Color

    public init(accents: [AccentLevel], color: Color = .secondary) {
        self.accents = accents
        self.color = color
    }

    public var body: some View {
        HStack(alignment: .bottom, spacing: 2.5) {
            ForEach(Array(accents.prefix(12).enumerated()), id: \.offset) { _, level in
                Capsule(style: .continuous)
                    .fill(level == .muted ? color.opacity(0.22) : color.opacity(0.45 + Double(level.rawValue) * 0.18))
                    .frame(width: accents.count > 8 ? 2.5 : 3.5, height: barHeight(for: level))
            }
        }
        .frame(height: 12, alignment: .bottom)
        .accessibilityHidden(true)
    }

    private func barHeight(for level: AccentLevel) -> CGFloat {
        switch level {
        case .muted: 4
        case .soft: 6
        case .regular: 8.5
        case .strong: 12
        }
    }
}
