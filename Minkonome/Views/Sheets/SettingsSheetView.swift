import SwiftUI

/// Settings sheet for Dark/Light appearance, weekly practice summary, haptics, and screen wake lock.
public struct SettingsSheetView: View {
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
                    weeklyPracticeCard(palette: palette)
                    appearanceSection(palette: palette)
                    feedbackSection(palette: palette)
                    aboutSection(palette: palette)
                }
                .padding(.horizontal, 20)
                .padding(.top, 8)
                .padding(.bottom, 32)
            }
            .background(palette.sheetBackground.ignoresSafeArea())
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .principal) {
                    Text("Settings")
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

    private func weeklyPracticeCard(palette: MinkonomePalette) -> some View {
        let summaries = store.stats.weeklySummaries()
        let weeklyMinutes = store.stats.weeklyMinutes()
        let streak = store.stats.currentStreakDays()

        return VStack(alignment: .leading, spacing: 14) {
            HStack(alignment: .top) {
                VStack(alignment: .leading, spacing: 4) {
                    HStack(alignment: .firstTextBaseline, spacing: 4) {
                        Text("\(weeklyMinutes)")
                            .font(.system(size: 38, weight: .regular, design: .rounded).monospacedDigit())
                            .foregroundStyle(palette.primaryText)
                        Text("min")
                            .font(.system(size: 16, weight: .medium))
                            .foregroundStyle(palette.secondaryText)
                    }
                    HStack(spacing: 5) {
                        Image(systemName: "flame.fill")
                            .font(.system(size: 11))
                        Text("WEEKLY PRACTICE · \(streak) DAY STREAK")
                            .font(.system(size: 11, weight: .semibold))
                            .tracking(0.6)
                    }
                    .foregroundStyle(palette.primaryText)
                }
                Spacer()
                BrandMarkView(size: 16, color: palette.primaryText)
            }

            HStack {
                ForEach(summaries) { day in
                    VStack(spacing: 6) {
                        Text(day.shortName)
                            .font(.system(size: 11, weight: day.isToday ? .bold : .medium))
                            .foregroundStyle(day.isToday ? palette.primaryText : palette.secondaryText)

                        ZStack {
                            Circle()
                                .stroke(
                                    day.isToday ? palette.primaryText : palette.hairlineBorder,
                                    lineWidth: day.isToday ? 2 : 1
                                )
                                .frame(width: 30, height: 30)
                            if day.hasPracticed {
                                Image(systemName: "flame.fill")
                                    .font(.system(size: 12))
                                    .foregroundStyle(palette.primaryText)
                            }
                        }
                    }
                    .frame(maxWidth: .infinity)
                }
            }
        }
        .padding(18)
        .background(palette.cardBackground, in: RoundedRectangle(cornerRadius: 22, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 22, style: .continuous)
                .stroke(palette.hairlineBorder, lineWidth: 1)
        )
    }

    private func appearanceSection(palette: MinkonomePalette) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("APPEARANCE")
                .font(.system(size: 12, weight: .semibold))
                .tracking(0.8)
                .foregroundStyle(palette.secondaryText)

            HStack(spacing: 6) {
                ForEach(AppAppearance.allCases) { option in
                    let isSelected = store.appearance == option
                    Button {
                        store.appearance = option
                    } label: {
                        HStack(spacing: 6) {
                            Image(systemName: appearanceIcon(for: option))
                                .font(.system(size: 13, weight: .medium))
                            Text(option.displayName)
                                .font(.system(size: 14, weight: .semibold))
                        }
                        .foregroundStyle(isSelected ? palette.invertedText : palette.primaryText)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 11)
                        .background(
                            isSelected ? palette.invertedFill : palette.cardBackground,
                            in: Capsule()
                        )
                        .overlay(Capsule().stroke(palette.hairlineBorder, lineWidth: isSelected ? 0 : 1))
                    }
                    .buttonStyle(.plain)
                }
            }
        }
    }

    private func feedbackSection(palette: MinkonomePalette) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("PLAYBACK & HAPTICS")
                .font(.system(size: 12, weight: .semibold))
                .tracking(0.8)
                .foregroundStyle(palette.secondaryText)

            VStack(spacing: 0) {
                Toggle("Tactile control haptics", isOn: $store.isHapticsEnabled)
                    .padding(.vertical, 12)
                Divider().overlay(palette.hairlineBorder)
                Toggle("Haptic pulse on every beat", isOn: $store.isBeatHapticsEnabled)
                    .padding(.vertical, 12)
                Divider().overlay(palette.hairlineBorder)
                Toggle("Keep screen awake while ticking", isOn: $store.keepScreenAwake)
                    .padding(.vertical, 12)
            }
            .tint(Color(red: 0.44, green: 0.74, blue: 0.25))
            .font(.system(size: 15, weight: .medium))
            .foregroundStyle(palette.primaryText)
            .padding(.horizontal, 16)
            .background(palette.cardBackground, in: RoundedRectangle(cornerRadius: 18, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 18, style: .continuous)
                    .stroke(palette.hairlineBorder, lineWidth: 1)
            )
        }
    }

    private func aboutSection(palette: MinkonomePalette) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("ABOUT")
                .font(.system(size: 12, weight: .semibold))
                .tracking(0.8)
                .foregroundStyle(palette.secondaryText)

            NavigationLink {
                AboutView()
            } label: {
                HStack(spacing: 12) {
                    BrandMarkView(size: 18, color: palette.primaryText)
                    VStack(alignment: .leading, spacing: 2) {
                        Text("About Minkonome")
                            .font(.system(size: 15, weight: .medium))
                            .foregroundStyle(palette.primaryText)
                        Text("Open source · GitHub & Guitarist Tools")
                            .font(.system(size: 12, weight: .regular))
                            .foregroundStyle(palette.secondaryText)
                    }
                    Spacer()
                    Image(systemName: "chevron.right")
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundStyle(palette.tertiaryText)
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 14)
                .background(palette.cardBackground, in: RoundedRectangle(cornerRadius: 18, style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 18, style: .continuous)
                        .stroke(palette.hairlineBorder, lineWidth: 1)
                )
            }
            .buttonStyle(.plain)
        }
    }

    private func appearanceIcon(for option: AppAppearance) -> String {
        switch option {
        case .dark: "moon.fill"
        case .light: "sun.max.fill"
        case .system: "circle.lefthalf.filled"
        }
    }
}
