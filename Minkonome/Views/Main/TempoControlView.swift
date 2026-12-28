import SwiftUI

/// Giant BPM readout with horizontal swipe wheel scrubbing, repeatable -/+ steppers, and Tap Tempo.
public struct TempoControlView: View {
    public let bpm: Int
    public let onSetBPM: (Int) -> Void
    public let onAdjustBPM: (Int) -> Void
    public let onTapTempo: () -> Void

    @Environment(\.colorScheme) private var colorScheme
    @State private var dragStartBPM: Int?
    @State private var repeatTask: Task<Void, Never>?

    public var body: some View {
        let palette = MinkonomePalette(scheme: colorScheme)
        VStack(spacing: 6) {
            HStack(spacing: 18) {
                stepperButton(symbol: "minus", delta: -1, palette: palette)
                bpmDisplay(palette: palette)
                stepperButton(symbol: "plus", delta: 1, palette: palette)
            }
            .padding(.horizontal, 16)

            HStack(spacing: 14) {
                HStack(spacing: 5) {
                    Text("Swipe")
                    Image(systemName: "hand.draw")
                    Text("BPM")
                }
                .font(.system(size: 12, weight: .medium))
                .foregroundStyle(palette.secondaryText)

                Button(action: onTapTempo) {
                    Text("TAP")
                        .font(.system(size: 11, weight: .semibold))
                        .tracking(1.0)
                        .foregroundStyle(palette.primaryText)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 5)
                        .background(palette.elevatedSurface, in: Capsule())
                        .overlay(Capsule().stroke(palette.hairlineBorder, lineWidth: 1))
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Tap tempo")
            }
        }
    }

    private func bpmDisplay(palette: MinkonomePalette) -> some View {
        Text("\(bpm)")
            .font(.system(size: 102, weight: .light, design: .rounded).monospacedDigit())
            .foregroundStyle(palette.primaryText)
            .minimumScaleFactor(0.75)
            .lineLimit(1)
            .frame(minWidth: 196)
            .contentShape(Rectangle())
            .gesture(
                DragGesture(minimumDistance: 6)
                    .onChanged { value in
                        if dragStartBPM == nil {
                            dragStartBPM = bpm
                        }
                        let base = dragStartBPM ?? bpm
                        let delta = Int((value.translation.width / 8.0).rounded())
                        let next = MetronomeScheduler.clampedBPM(base + delta)
                        if next != bpm {
                            onSetBPM(next)
                        }
                    }
                    .onEnded { _ in
                        dragStartBPM = nil
                    }
            )
            .accessibilityLabel("Tempo \(bpm) beats per minute")
            .accessibilityAdjustableAction { direction in
                switch direction {
                case .increment: onAdjustBPM(1)
                case .decrement: onAdjustBPM(-1)
                @unknown default: break
                }
            }
    }

    private func stepperButton(symbol: String, delta: Int, palette: MinkonomePalette) -> some View {
        Button {
            onAdjustBPM(delta)
        } label: {
            Image(systemName: symbol)
                .font(.system(size: 22, weight: .light))
                .foregroundStyle(palette.secondaryText)
                .frame(width: 48, height: 64)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .simultaneousGesture(
            LongPressGesture(minimumDuration: 0.35)
                .onEnded { _ in
                    startContinuousAdjust(delta: delta)
                }
        )
        .simultaneousGesture(
            DragGesture(minimumDistance: 0)
                .onEnded { _ in
                    stopContinuousAdjust()
                }
        )
        .accessibilityLabel(delta > 0 ? "Increase BPM" : "Decrease BPM")
    }

    private func startContinuousAdjust(delta: Int) {
        stopContinuousAdjust()
        repeatTask = Task { @MainActor in
            while !Task.isCancelled {
                onAdjustBPM(delta)
                try? await Task.sleep(for: .milliseconds(75))
            }
        }
    }

    private func stopContinuousAdjust() {
        repeatTask?.cancel()
        repeatTask = nil
    }
}
