import SwiftUI

/// Engraved stacked time signature symbol matching classical sheet music typography.
public struct TimeSignatureGlyphView: View {
    public let timeSignature: TimeSignature
    public let color: Color
    public let fontSize: CGFloat

    public init(timeSignature: TimeSignature, color: Color = .primary, fontSize: CGFloat = 22) {
        self.timeSignature = timeSignature
        self.color = color
        self.fontSize = fontSize
    }

    public var body: some View {
        VStack(spacing: -fontSize * 0.28) {
            Text("\(timeSignature.beatsPerBar)")
            Text("\(timeSignature.noteValue)")
        }
        .font(.system(size: fontSize, weight: .semibold, design: .serif))
        .foregroundStyle(color)
        .accessibilityLabel("Time signature \(timeSignature.beatsPerBar) over \(timeSignature.noteValue)")
    }
}
