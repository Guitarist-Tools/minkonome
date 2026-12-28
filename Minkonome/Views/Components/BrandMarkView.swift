import SwiftUI

/// Signature three-capsule rhythmic mark representing Minkonome.
public struct BrandMarkView: View {
    public let size: CGFloat
    public let color: Color

    public init(size: CGFloat = 24, color: Color = .primary) {
        self.size = size
        self.color = color
    }

    public var body: some View {
        HStack(alignment: .bottom, spacing: size * 0.14) {
            Capsule(style: .continuous)
                .fill(color.opacity(0.65))
                .frame(width: size * 0.34, height: size * 0.34)
            Capsule(style: .continuous)
                .fill(color)
                .frame(width: size * 0.34, height: size * 0.96)
            Capsule(style: .continuous)
                .fill(color)
                .frame(width: size * 0.34, height: size * 0.96)
        }
        .frame(height: size)
        .accessibilityHidden(true)
    }
}
