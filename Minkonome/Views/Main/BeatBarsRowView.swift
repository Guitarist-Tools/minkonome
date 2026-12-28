import SwiftUI

/// Interactive row of 3-segment beat capsules with the signature bracket and Edit pill underneath.
public struct BeatBarsRowView: View {
    public let accents: [AccentLevel]
    public let activeBeatIndex: Int?
    public let styleConfig: AccentStyleConfig
    public let isCompact: Bool
    public let onTapBeat: (Int) -> Void
    public let onTapEdit: (() -> Void)?

    @Environment(\.colorScheme) private var colorScheme

    public var body: some View {
        let palette = MinkonomePalette(scheme: colorScheme)
        VStack(spacing: isCompact ? 0 : 14) {
            beatCapsulesContainer(palette: palette)

            if !isCompact, let onTapEdit {
                editBracketRow(palette: palette, action: onTapEdit)
            }
        }
    }

    @ViewBuilder
    private func beatCapsulesContainer(palette: MinkonomePalette) -> some View {
        let content = HStack(spacing: accents.count > 6 ? 6 : 10) {
            ForEach(Array(accents.enumerated()), id: \.offset) { index, level in
                BeatCapsuleColumn(
                    level: level,
                    isActive: activeBeatIndex == index,
                    activeColor: styleConfig.style(for: level).color.color(for: colorScheme),
                    width: capsuleWidth,
                    height: isCompact ? 80 : 106,
                    palette: palette,
                    onTap: { onTapBeat(index) }
                )
            }
        }
        .padding(.horizontal, 20)

        if accents.count > 7 {
            ScrollView(.horizontal, showsIndicators: false) {
                content
            }
        } else {
            content
        }
    }

    private var capsuleWidth: CGFloat {
        if isCompact {
            return accents.count > 5 ? 30 : 38
        }
        if accents.count > 6 {
            return 34
        }
        return accents.count > 4 ? 38 : 44
    }

    private func editBracketRow(palette: MinkonomePalette, action: @escaping () -> Void) -> some View {
        ZStack {
            BracketLineShape()
                .stroke(palette.hairlineBorder, style: StrokeStyle(lineWidth: 1, lineCap: .round))
                .frame(width: min(260, max(160, CGFloat(accents.count) * 48)), height: 12)
                .offset(y: -4)

            Button(action: action) {
                Text("Edit")
                    .font(.system(size: 13, weight: .medium))
                    .foregroundStyle(palette.primaryText)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 6)
                    .background(palette.elevatedSurface, in: Capsule())
                    .overlay(Capsule().stroke(palette.hairlineBorder, lineWidth: 1))
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Edit beat accents and sounds")
        }
    }
}

/// Single vertical 3-segment capsule representing one beat's accent strength.
public struct BeatCapsuleColumn: View {
    public let level: AccentLevel
    public let isActive: Bool
    public let activeColor: Color
    public let width: CGFloat
    public let height: CGFloat
    public let palette: MinkonomePalette
    public let onTap: () -> Void

    public var body: some View {
        Button(action: onTap) {
            VStack(spacing: 3) {
                ForEach((1...3).reversed(), id: \.self) { segment in
                    let isFilled = segment <= level.filledSegments
                    UnevenRoundedRectangle(
                        cornerRadii: segmentCornerRadii(for: segment),
                        style: .continuous
                    )
                    .fill(segmentFill(isFilled: isFilled))
                }
            }
            .padding(4)
            .frame(width: width, height: height)
            .background(palette.beatSlotFill, in: Capsule(style: .continuous))
            .overlay(
                Capsule(style: .continuous)
                    .stroke(
                        isActive && level != .muted ? activeColor.opacity(0.65) : palette.hairlineBorder,
                        lineWidth: isActive ? 1.5 : 1
                    )
            )
            .shadow(
                color: isActive && level != .muted ? activeColor.opacity(0.45) : .clear,
                radius: 12
            )
            .animation(.easeOut(duration: 0.08), value: isActive)
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Beat accent \(level.displayName)")
        .accessibilityHint("Tap to cycle accent strength")
    }

    private func segmentFill(isFilled: Bool) -> Color {
        guard isFilled else { return .clear }
        return isActive ? activeColor : palette.beatSegmentInactive
    }

    private func segmentCornerRadii(for segment: Int) -> RectangleCornerRadii {
        let outer = (width - 8) / 2
        let inner: CGFloat = 4
        switch segment {
        case 3:
            return RectangleCornerRadii(
                topLeading: outer,
                bottomLeading: inner,
                bottomTrailing: inner,
                topTrailing: outer
            )
        case 1:
            return RectangleCornerRadii(
                topLeading: inner,
                bottomLeading: outer,
                bottomTrailing: outer,
                topTrailing: inner
            )
        default:
            return RectangleCornerRadii(
                topLeading: inner,
                bottomLeading: inner,
                bottomTrailing: inner,
                topTrailing: inner
            )
        }
    }
}

private struct BracketLineShape: Shape {
    func path(in rect: CGRect) -> Path {
        var path = Path()
        let corner: CGFloat = 10
        path.move(to: CGPoint(x: rect.minX, y: rect.minY))
        path.addQuadCurve(
            to: CGPoint(x: rect.minX + corner, y: rect.maxY),
            control: CGPoint(x: rect.minX, y: rect.maxY)
        )
        path.addLine(to: CGPoint(x: rect.maxX - corner, y: rect.maxY))
        path.addQuadCurve(
            to: CGPoint(x: rect.maxX, y: rect.minY),
            control: CGPoint(x: rect.maxX, y: rect.maxY)
        )
        return path
    }
}
