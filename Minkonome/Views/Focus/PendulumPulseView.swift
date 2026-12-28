import SwiftUI

/// Luminous glowing orb sweeping between two vertical bumpers in sync with the metronome beat.
public struct PendulumPulseView: View {
    public let isPlaying: Bool
    public let bpm: Int
    public let beatPulseCount: Int
    public let accentColor: Color

    @Environment(\.colorScheme) private var colorScheme

    public var body: some View {
        let palette = MinkonomePalette(scheme: colorScheme)
        let isLeftTarget = beatPulseCount.isMultiple(of: 2)
        let travelDuration = max(0.14, min(0.85, MetronomeScheduler.beatDurationSeconds(bpm: bpm) * 0.82))

        GeometryReader { geometry in
            let width = geometry.size.width
            let bumperOffset = min(width * 0.30, 120)
            let orbTravel = max(24, bumperOffset - 36)

            ZStack {
                HalftoneMatrixView(
                    dotColor: palette.primaryText,
                    spacing: 14,
                    maxDotRadius: 1.4,
                    intensity: isPlaying ? 0.9 : 0.45
                )
                .frame(width: min(width * 0.78, 300), height: 220)
                .offset(x: isPlaying ? (isLeftTarget ? -bumperOffset * 0.45 : bumperOffset * 0.45) : 0)
                .animation(.easeInOut(duration: travelDuration), value: beatPulseCount)

                // Left bumper
                bumperCapsule(
                    isLit: isPlaying && isLeftTarget,
                    accentColor: accentColor,
                    palette: palette
                )
                .offset(x: -bumperOffset)

                // Right bumper
                bumperCapsule(
                    isLit: isPlaying && !isLeftTarget,
                    accentColor: accentColor,
                    palette: palette
                )
                .offset(x: bumperOffset)

                // Luminous bouncing orb
                Circle()
                    .fill(accentColor)
                    .frame(width: 24, height: 24)
                    .shadow(color: accentColor.opacity(0.95), radius: 18)
                    .shadow(color: accentColor.opacity(0.55), radius: 34)
                    .offset(x: isPlaying ? (isLeftTarget ? -orbTravel : orbTravel) : 0)
                    .animation(.easeInOut(duration: travelDuration), value: beatPulseCount)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
        .frame(height: 260)
    }

    private func bumperCapsule(isLit: Bool, accentColor: Color, palette: MinkonomePalette) -> some View {
        Capsule(style: .continuous)
            .fill(isLit ? accentColor.opacity(0.88) : palette.beatSegmentInactive.opacity(0.75))
            .frame(width: isLit ? 64 : 44, height: 92)
            .shadow(color: isLit ? accentColor.opacity(0.45) : .clear, radius: 22)
            .animation(.spring(response: 0.22, dampingFraction: 0.72), value: isLit)
    }
}
