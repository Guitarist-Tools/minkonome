import SwiftUI

/// Radial dot-matrix halftone pattern rendered behind the Start button, Focus pendulum, and widgets.
public struct HalftoneMatrixView: View {
    public let dotColor: Color
    public let spacing: CGFloat
    public let maxDotRadius: CGFloat
    public let intensity: Double

    public init(
        dotColor: Color = .white,
        spacing: CGFloat = 10,
        maxDotRadius: CGFloat = 1.65,
        intensity: Double = 1.0
    ) {
        self.dotColor = dotColor
        self.spacing = spacing
        self.maxDotRadius = maxDotRadius
        self.intensity = intensity
    }

    public var body: some View {
        Canvas { context, size in
            guard size.width > 0, size.height > 0 else { return }
            let center = CGPoint(x: size.width / 2, y: size.height / 2)
            let maxRadius = hypot(size.width * 0.5, size.height * 0.5)
            let cols = Int(size.width / spacing) + 1
            let rows = Int(size.height / spacing) + 1

            for row in 0...rows {
                let y = CGFloat(row) * spacing
                for col in 0...cols {
                    let x = CGFloat(col) * spacing
                    let dist = hypot(x - center.x, y - center.y)
                    let norm = max(0, 1.0 - dist / maxRadius)
                    let falloff = norm * norm
                    guard falloff > 0.04 else { continue }

                    let radius = maxDotRadius * (0.45 + 0.55 * falloff)
                    let rect = CGRect(x: x - radius, y: y - radius, width: radius * 2, height: radius * 2)
                    context.fill(
                        Path(ellipseIn: rect),
                        with: .color(dotColor.opacity(falloff * 0.42 * intensity))
                    )
                }
            }
        }
        .allowsHitTesting(false)
        .accessibilityHidden(true)
    }
}
