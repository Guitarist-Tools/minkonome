import SwiftUI

/// Iconic START / STOP glass pill floating above a rhythmic radial dot-matrix halftone glow.
public struct HalftoneStartButtonView: View {
    public let isPlaying: Bool
    public let beatPulseCount: Int
    public let isCompact: Bool
    public let onToggle: () -> Void

    @Environment(\.colorScheme) private var colorScheme
    @State private var pulseHighlight = false

    public var body: some View {
        let palette = MinkonomePalette(scheme: colorScheme)
        ZStack {
            HalftoneMatrixView(
                dotColor: palette.primaryText,
                spacing: isCompact ? 8 : 9.5,
                maxDotRadius: isCompact ? 1.3 : 1.75,
                intensity: isPlaying ? (pulseHighlight ? 1.35 : 0.85) : 0.72
            )
            .frame(width: isCompact ? 210 : 280, height: isCompact ? 104 : 168)
            .scaleEffect(pulseHighlight ? 1.04 : 1.0)
            .animation(.easeOut(duration: 0.16), value: pulseHighlight)

            Button(action: onToggle) {
                Text(isPlaying ? "STOP" : "START")
                    .font(.system(size: isCompact ? 15 : 17, weight: .semibold))
                    .tracking(1.2)
                    .foregroundStyle(palette.primaryText)
                    .frame(width: isCompact ? 156 : 198, height: isCompact ? 50 : 64)
                    .background(buttonBackground(palette: palette))
                    .clipShape(Capsule(style: .continuous))
                    .overlay(prismaticRimOverlay(palette: palette))
                    .shadow(
                        color: colorScheme == .dark
                            ? Color.white.opacity(isPlaying ? 0.12 : 0.05)
                            : Color.black.opacity(0.08),
                        radius: isPlaying ? 18 : 10,
                        y: 4
                    )
            }
            .buttonStyle(.plain)
            .accessibilityLabel(isPlaying ? "Stop metronome" : "Start metronome")
        }
        .onChange(of: beatPulseCount) { _, _ in
            guard isPlaying else { return }
            pulseHighlight = true
            Task { @MainActor in
                try? await Task.sleep(for: .milliseconds(95))
                pulseHighlight = false
            }
        }
    }

    @ViewBuilder
    private func buttonBackground(palette: MinkonomePalette) -> some View {
        if colorScheme == .dark {
            Capsule(style: .continuous)
                .fill(Color.black.opacity(isPlaying ? 0.42 : 0.62))
                .overlay(
                    Capsule(style: .continuous)
                        .fill(
                            LinearGradient(
                                colors: [Color.white.opacity(0.08), Color.white.opacity(0.02)],
                                startPoint: .top,
                                endPoint: .bottom
                            )
                        )
                )
        } else {
            Capsule(style: .continuous)
                .fill(Color.white.opacity(0.78))
        }
    }

    private func prismaticRimOverlay(palette: MinkonomePalette) -> some View {
        Capsule(style: .continuous)
            .strokeBorder(
                LinearGradient(
                    colors: [
                        palette.primaryText.opacity(0.28),
                        Color.cyan.opacity(colorScheme == .dark ? 0.20 : 0.14),
                        Color.orange.opacity(colorScheme == .dark ? 0.18 : 0.12),
                        palette.primaryText.opacity(0.24)
                    ],
                    startPoint: .topLeading,
                    endPoint: .bottomTrailing
                ),
                lineWidth: 1.2
            )
    }
}
