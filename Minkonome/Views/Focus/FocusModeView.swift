import SwiftUI

/// Distraction-free immersive focus mode showing only the pulse, beat pips, timer, and BPM.
public struct FocusModeView: View {
    @Bindable public var store: MetronomeStore
    @Environment(\.colorScheme) private var colorScheme

    public init(store: MetronomeStore) {
        self.store = store
    }

    public var body: some View {
        let palette = MinkonomePalette(scheme: colorScheme)
        let activeLevel = currentAccentLevel
        let pulseColor = store.styleConfig.style(for: activeLevel).color.color(for: colorScheme)

        ZStack {
            palette.background.ignoresSafeArea()

            VStack(spacing: 0) {
                topBar(palette: palette)
                minimalBeatStrip(pulseColor: pulseColor, palette: palette)
                    .padding(.top, 8)

                Text(store.sessionClockLabel)
                    .font(.system(size: 13, weight: .medium).monospacedDigit())
                    .foregroundStyle(palette.secondaryText)
                    .padding(.top, 12)

                Spacer()

                PendulumPulseView(
                    isPlaying: store.isPlaying,
                    bpm: store.bpm,
                    beatPulseCount: store.beatPulseCount,
                    accentColor: pulseColor
                )

                Spacer()

                VStack(spacing: 8) {
                    Text("\(store.bpm)")
                        .font(.system(size: 24, weight: .semibold, design: .rounded).monospacedDigit())
                        .foregroundStyle(palette.primaryText)

                    Text(store.isPlaying ? "Tap anywhere to pause" : "Tap anywhere to start")
                        .font(.system(size: 11, weight: .medium))
                        .foregroundStyle(palette.tertiaryText)
                }
                .padding(.bottom, 28)
            }
        }
        .contentShape(Rectangle())
        .onTapGesture {
            store.togglePlayback()
        }
        .gesture(
            DragGesture(minimumDistance: 40)
                .onEnded { value in
                    if value.translation.height > 60 {
                        store.isFocusModePresented = false
                    }
                }
        )
        .statusBarHidden(true)
    }

    private var currentAccentLevel: AccentLevel {
        guard let index = store.activeBeatIndex, index < store.accents.count else {
            return .strong
        }
        let level = store.accents[index]
        return level == .muted ? .regular : level
    }

    private func topBar(palette: MinkonomePalette) -> some View {
        HStack {
            Spacer()
            Button {
                store.isFocusModePresented = false
            } label: {
                Image(systemName: "xmark")
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(palette.secondaryText)
                    .frame(width: 36, height: 36)
                    .background(palette.elevatedSurface.opacity(0.65), in: Circle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Exit focus mode")
        }
        .padding(.horizontal, 20)
        .padding(.top, 12)
    }

    private func minimalBeatStrip(pulseColor: Color, palette: MinkonomePalette) -> some View {
        HStack(spacing: 10) {
            ForEach(0..<store.accents.count, id: \.self) { index in
                let isCurrent = store.isPlaying && store.activeBeatIndex == index
                Capsule(style: .continuous)
                    .fill(isCurrent ? pulseColor : palette.secondaryText.opacity(0.35))
                    .frame(width: isCurrent ? 8 : 6, height: isCurrent ? 28 : 14)
                    .animation(.easeOut(duration: 0.12), value: isCurrent)
            }
        }
        .frame(height: 32)
    }
}
