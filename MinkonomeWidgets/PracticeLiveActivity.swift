import ActivityKit
import SwiftUI
import WidgetKit

/// Lock Screen banner and Dynamic Island Live Activity for an active Minkonome session.
struct PracticeLiveActivity: Widget {
    var body: some WidgetConfiguration {
        ActivityConfiguration(for: PracticeActivityAttributes.self) { context in
            lockScreenBanner(context: context)
                .activityBackgroundTint(.black)
                .activitySystemActionForegroundColor(.white)
        } dynamicIsland: { context in
            DynamicIsland {
                DynamicIslandExpandedRegion(.leading) {
                    HStack(spacing: 6) {
                        BrandMarkView(size: 16, color: .white)
                        Text(context.attributes.sessionName)
                            .font(.system(size: 14, weight: .semibold))
                            .lineLimit(1)
                    }
                }
                DynamicIslandExpandedRegion(.trailing) {
                    Text(context.state.timeSignatureLabel)
                        .font(.system(size: 14, weight: .semibold).monospacedDigit())
                        .foregroundStyle(.white.opacity(0.7))
                }
                DynamicIslandExpandedRegion(.bottom) {
                    HStack {
                        Text("\(context.state.bpm) BPM")
                            .font(.system(size: 24, weight: .bold, design: .rounded).monospacedDigit())
                        Spacer()
                        beatDots(current: context.state.currentBeat, total: context.state.beatsPerBar)
                        Spacer()
                        Text(formattedClock(state: context.state))
                            .font(.system(size: 15, weight: .medium).monospacedDigit())
                            .foregroundStyle(.white.opacity(0.75))
                    }
                    .padding(.top, 4)
                }
            } compactLeading: {
                BrandMarkView(size: 13, color: .white)
            } compactTrailing: {
                Text("\(context.state.bpm)")
                    .font(.system(size: 13, weight: .bold, design: .rounded).monospacedDigit())
            } minimal: {
                BrandMarkView(size: 12, color: .white)
            }
        }
    }

    private func lockScreenBanner(context: ActivityViewContext<PracticeActivityAttributes>) -> some View {
        HStack(spacing: 14) {
            BrandMarkView(size: 22, color: .white)

            VStack(alignment: .leading, spacing: 2) {
                Text(context.attributes.sessionName)
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundStyle(.white.opacity(0.7))
                HStack(spacing: 8) {
                    Text("\(context.state.bpm) BPM")
                        .font(.system(size: 22, weight: .bold, design: .rounded).monospacedDigit())
                        .foregroundStyle(.white)
                    Text(context.state.timeSignatureLabel)
                        .font(.system(size: 14, weight: .medium))
                        .foregroundStyle(.white.opacity(0.6))
                }
            }

            Spacer()

            VStack(alignment: .trailing, spacing: 6) {
                beatDots(current: context.state.currentBeat, total: context.state.beatsPerBar)
                Text(formattedClock(state: context.state))
                    .font(.system(size: 13, weight: .medium).monospacedDigit())
                    .foregroundStyle(.white.opacity(0.7))
            }
        }
        .padding(.horizontal, 18)
        .padding(.vertical, 14)
    }

    private func beatDots(current: Int, total: Int) -> some View {
        HStack(spacing: 4) {
            ForEach(1...max(1, min(total, 8)), id: \.self) { beat in
                Capsule(style: .continuous)
                    .fill(beat == current ? Color.white : Color.white.opacity(0.28))
                    .frame(width: 5, height: beat == current ? 16 : 9)
            }
        }
    }

    private func formattedClock(state: PracticeActivityAttributes.ContentState) -> String {
        let total = state.remainingSeconds ?? state.elapsedSeconds
        let mins = total / 60
        let secs = total % 60
        return String(format: "%02d:%02d", mins, secs)
    }
}
