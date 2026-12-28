import SwiftUI

/// Crisp vector musical notation glyph for all 8 rhythmic subdivisions.
public struct SubdivisionGlyphView: View {
    public let subdivision: Subdivision
    public let color: Color
    public let size: CGFloat

    public init(subdivision: Subdivision, color: Color = .primary, size: CGFloat = 22) {
        self.subdivision = subdivision
        self.color = color
        self.size = size
    }

    public var body: some View {
        Canvas { context, canvasSize in
            let mask = subdivision.activeStepMask
            let count = mask.count
            let isTriplet = count == 3
            let isSixteenth = count == 4

            let noteRadius = max(2.2, canvasSize.height * 0.13)
            let bottomY = canvasSize.height * 0.78
            let topY = canvasSize.height * (isTriplet ? 0.34 : 0.20)
            let horizontalInset = canvasSize.width * (count == 1 ? 0.5 : 0.22)
            let span = canvasSize.width - horizontalInset * 2

            let positions: [CGFloat] = (0..<count).map { idx in
                count == 1 ? canvasSize.width * 0.5 : horizontalInset + span * CGFloat(idx) / CGFloat(count - 1)
            }

            if count > 1 {
                drawBeam(
                    in: &context,
                    startX: positions.first ?? 0,
                    endX: positions.last ?? 0,
                    y: topY,
                    doubleBeam: isSixteenth,
                    color: color
                )
            }

            if isTriplet {
                drawTripletBracket(
                    in: &context,
                    startX: positions.first ?? 0,
                    endX: positions.last ?? 0,
                    y: canvasSize.height * 0.14,
                    color: color
                )
            }

            for (index, x) in positions.enumerated() {
                if mask[index] {
                    drawNote(
                        in: &context,
                        x: x,
                        bottomY: bottomY,
                        topY: topY,
                        radius: noteRadius,
                        hasFlag: count == 1 && subdivision == .offbeatEighth,
                        color: color
                    )
                } else {
                    drawRest(in: &context, x: x, centerY: bottomY - noteRadius * 0.6, scale: noteRadius, color: color)
                }
            }
        }
        .frame(width: size * 1.9, height: size * 1.15)
        .accessibilityLabel(subdivision.displayName)
    }

    private func drawNote(
        in context: inout GraphicsContext,
        x: CGFloat,
        bottomY: CGFloat,
        topY: CGFloat,
        radius: CGFloat,
        hasFlag: Bool,
        color: Color
    ) {
        let headRect = CGRect(
            x: x - radius * 1.15,
            y: bottomY - radius * 0.85,
            width: radius * 2.3,
            height: radius * 1.7
        )
        context.fill(Path(ellipseIn: headRect), with: .color(color))

        var stem = Path()
        let stemX = x + radius * 0.95
        stem.move(to: CGPoint(x: stemX, y: bottomY))
        stem.addLine(to: CGPoint(x: stemX, y: topY))
        context.stroke(stem, with: .color(color), lineWidth: max(1.3, radius * 0.45))

        if hasFlag {
            var flag = Path()
            flag.move(to: CGPoint(x: stemX, y: topY))
            flag.addQuadCurve(
                to: CGPoint(x: stemX + radius * 1.6, y: topY + radius * 2.2),
                control: CGPoint(x: stemX + radius * 2.0, y: topY + radius * 0.7)
            )
            context.stroke(flag, with: .color(color), lineWidth: max(1.3, radius * 0.45))
        }
    }

    private func drawRest(
        in context: inout GraphicsContext,
        x: CGFloat,
        centerY: CGFloat,
        scale: CGFloat,
        color: Color
    ) {
        let dotRect = CGRect(x: x - scale * 0.6, y: centerY - scale * 1.2, width: scale * 0.95, height: scale * 0.95)
        context.fill(Path(ellipseIn: dotRect), with: .color(color.opacity(0.85)))

        var slash = Path()
        slash.move(to: CGPoint(x: x + scale * 0.6, y: centerY - scale * 1.0))
        slash.addLine(to: CGPoint(x: x - scale * 0.35, y: centerY + scale * 1.25))
        context.stroke(slash, with: .color(color.opacity(0.85)), lineWidth: max(1.2, scale * 0.4))
    }

    private func drawBeam(
        in context: inout GraphicsContext,
        startX: CGFloat,
        endX: CGFloat,
        y: CGFloat,
        doubleBeam: Bool,
        color: Color
    ) {
        let beamHeight: CGFloat = 2.4
        let rect = CGRect(x: startX + 2.0, y: y, width: max(2, endX - startX + 1.5), height: beamHeight)
        context.fill(Path(rect), with: .color(color))

        if doubleBeam {
            let lower = rect.offsetBy(dx: 0, dy: beamHeight + 2.0)
            context.fill(Path(lower), with: .color(color))
        }
    }

    private func drawTripletBracket(
        in context: inout GraphicsContext,
        startX: CGFloat,
        endX: CGFloat,
        y: CGFloat,
        color: Color
    ) {
        let midX = (startX + endX) / 2
        let text = Text("3").font(.system(size: 8.5, weight: .bold)).foregroundStyle(color)
        context.draw(text, at: CGPoint(x: midX, y: y))

        var left = Path()
        left.move(to: CGPoint(x: startX - 1, y: y + 3.5))
        left.addLine(to: CGPoint(x: startX - 1, y: y))
        left.addLine(to: CGPoint(x: midX - 5, y: y))
        context.stroke(left, with: .color(color.opacity(0.75)), lineWidth: 1.0)

        var right = Path()
        right.move(to: CGPoint(x: midX + 5, y: y))
        right.addLine(to: CGPoint(x: endX + 3, y: y))
        right.addLine(to: CGPoint(x: endX + 3, y: y + 3.5))
        context.stroke(right, with: .color(color.opacity(0.75)), lineWidth: 1.0)
    }
}
