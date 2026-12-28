import SwiftUI

/// Modal sheet configuring timed or bar-limited practice sessions.
public struct PracticeSheetView: View {
    @Bindable public var store: MetronomeStore
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorScheme) private var colorScheme

    public init(store: MetronomeStore) {
        self.store = store
    }

    public var body: some View {
        let palette = MinkonomePalette(scheme: colorScheme)
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 22) {
                    modeSegmentedControl(palette: palette)
                    targetStepperCard(palette: palette)
                    quickPresetPills(palette: palette)
                    sessionEndSection(palette: palette)
                }
                .padding(.horizontal, 20)
                .padding(.top, 8)
                .padding(.bottom, 32)
            }
            .background(palette.sheetBackground.ignoresSafeArea())
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .principal) {
                    Text("Practice")
                        .font(.system(size: 17, weight: .semibold))
                        .foregroundStyle(palette.primaryText)
                }
                ToolbarItem(placement: .topBarTrailing) {
                    sheetCloseButton(palette: palette) { dismiss() }
                }
            }
        }
        .presentationDetents([.large])
        .presentationDragIndicator(.visible)
    }

    private func modeSegmentedControl(palette: MinkonomePalette) -> some View {
        HStack(spacing: 4) {
            ForEach(PracticeLimitMode.allCases) { mode in
                let isSelected = store.practiceTimer.mode == mode
                Button {
                    withAnimation(.easeInOut(duration: 0.2)) {
                        store.updatePracticeTimer { $0.mode = mode }
                    }
                } label: {
                    Text(mode.displayName)
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundStyle(isSelected ? palette.primaryText : palette.secondaryText)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 10)
                        .background(
                            isSelected ? palette.elevatedSurface : .clear,
                            in: Capsule()
                        )
                }
                .buttonStyle(.plain)
            }
        }
        .padding(4)
        .background(palette.cardBackground, in: Capsule())
        .overlay(Capsule().stroke(palette.hairlineBorder, lineWidth: 1))
    }

    private func targetStepperCard(palette: MinkonomePalette) -> some View {
        HStack {
            roundAdjustButton(symbol: "minus", palette: palette) {
                adjustTarget(direction: -1)
            }

            Spacer()

            if store.practiceTimer.mode == .byTime {
                let mins = store.practiceTimer.durationSeconds / 60
                let secs = store.practiceTimer.durationSeconds % 60
                HStack(alignment: .firstTextBaseline, spacing: 6) {
                    VStack(spacing: 2) {
                        Text(String(format: "%02d", mins))
                            .font(.system(size: 42, weight: .regular, design: .rounded).monospacedDigit())
                        Text("min")
                            .font(.system(size: 12, weight: .medium))
                            .foregroundStyle(palette.secondaryText)
                    }
                    Text(":")
                        .font(.system(size: 36, weight: .light))
                        .foregroundStyle(palette.secondaryText)
                        .offset(y: -8)
                    VStack(spacing: 2) {
                        Text(String(format: "%02d", secs))
                            .font(.system(size: 42, weight: .regular, design: .rounded).monospacedDigit())
                        Text("sec")
                            .font(.system(size: 12, weight: .medium))
                            .foregroundStyle(palette.secondaryText)
                    }
                }
                .foregroundStyle(palette.primaryText)
            } else {
                VStack(spacing: 2) {
                    Text("\(store.practiceTimer.targetBars)")
                        .font(.system(size: 44, weight: .regular, design: .rounded).monospacedDigit())
                        .foregroundStyle(palette.primaryText)
                    Text("bars")
                        .font(.system(size: 12, weight: .medium))
                        .foregroundStyle(palette.secondaryText)
                }
            }

            Spacer()

            roundAdjustButton(symbol: "plus", palette: palette) {
                adjustTarget(direction: 1)
            }
        }
        .padding(.horizontal, 20)
        .padding(.vertical, 24)
        .background(palette.cardBackground, in: RoundedRectangle(cornerRadius: 22, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 22, style: .continuous)
                .stroke(palette.hairlineBorder, lineWidth: 1)
        )
    }

    private func quickPresetPills(palette: MinkonomePalette) -> some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                if store.practiceTimer.mode == .byTime {
                    ForEach(PracticeTimerConfig.quickDurationMinutes, id: \.self) { minutes in
                        let seconds = minutes * 60
                        let isSelected = store.practiceTimer.durationSeconds == seconds
                        quickPill(label: "\(minutes) min", isSelected: isSelected, palette: palette) {
                            store.updatePracticeTimer {
                                $0.durationSeconds = seconds
                                if $0.endBehavior == .noLimit {
                                    $0.endBehavior = .practiceTimer
                                }
                            }
                        }
                    }
                } else {
                    ForEach(PracticeTimerConfig.quickBarCounts, id: \.self) { bars in
                        let isSelected = store.practiceTimer.targetBars == bars
                        quickPill(label: "\(bars) bars", isSelected: isSelected, palette: palette) {
                            store.updatePracticeTimer {
                                $0.targetBars = bars
                                if $0.endBehavior == .noLimit {
                                    $0.endBehavior = .singleRun
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private func sessionEndSection(palette: MinkonomePalette) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("SESSION END")
                .font(.system(size: 12, weight: .semibold))
                .tracking(0.8)
                .foregroundStyle(palette.secondaryText)

            ForEach(SessionEndBehavior.allCases) { behavior in
                let isSelected = store.practiceTimer.endBehavior == behavior
                Button {
                    store.updatePracticeTimer { $0.endBehavior = behavior }
                } label: {
                    HStack {
                        VStack(alignment: .leading, spacing: 4) {
                            Text(behavior.title)
                                .font(.system(size: 16, weight: .semibold))
                                .foregroundStyle(palette.primaryText)
                            Text(behavior.subtitle)
                                .font(.system(size: 13, weight: .regular))
                                .foregroundStyle(palette.secondaryText)
                        }
                        Spacer()
                        radioCircle(isSelected: isSelected, palette: palette)
                    }
                    .padding(16)
                    .background(palette.cardBackground, in: RoundedRectangle(cornerRadius: 18, style: .continuous))
                    .overlay(
                        RoundedRectangle(cornerRadius: 18, style: .continuous)
                            .stroke(palette.hairlineBorder, lineWidth: 1)
                    )
                }
                .buttonStyle(.plain)
            }
        }
    }

    private func roundAdjustButton(
        symbol: String,
        palette: MinkonomePalette,
        action: @escaping () -> Void
    ) -> some View {
        Button(action: action) {
            Image(systemName: symbol)
                .font(.system(size: 18, weight: .medium))
                .foregroundStyle(palette.primaryText)
                .frame(width: 44, height: 44)
                .background(palette.elevatedSurface, in: Circle())
                .overlay(Circle().stroke(palette.hairlineBorder, lineWidth: 1))
        }
        .buttonStyle(.plain)
    }

    private func quickPill(
        label: String,
        isSelected: Bool,
        palette: MinkonomePalette,
        action: @escaping () -> Void
    ) -> some View {
        Button(action: action) {
            Text(label)
                .font(.system(size: 14, weight: .semibold))
                .foregroundStyle(isSelected ? palette.invertedText : palette.primaryText)
                .padding(.horizontal, 16)
                .padding(.vertical, 10)
                .background(
                    isSelected ? palette.invertedFill : palette.cardBackground,
                    in: Capsule()
                )
                .overlay(Capsule().stroke(palette.hairlineBorder, lineWidth: isSelected ? 0 : 1))
        }
        .buttonStyle(.plain)
    }

    private func radioCircle(isSelected: Bool, palette: MinkonomePalette) -> some View {
        ZStack {
            Circle()
                .stroke(isSelected ? palette.invertedFill : palette.hairlineBorder, lineWidth: 1.5)
                .frame(width: 24, height: 24)
            if isSelected {
                Circle()
                    .fill(palette.invertedFill)
                    .frame(width: 24, height: 24)
                Image(systemName: "checkmark")
                    .font(.system(size: 11, weight: .bold))
                    .foregroundStyle(palette.invertedText)
            }
        }
    }

    private func adjustTarget(direction: Int) {
        store.updatePracticeTimer { config in
            if config.mode == .byTime {
                config.durationSeconds += direction * PracticeTimerConfig.durationStepSeconds
            } else {
                config.targetBars += direction * 4
            }
        }
    }
}
