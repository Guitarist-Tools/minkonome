import SwiftUI

/// Primary metronome interface uniting rhythm bar, beat capsules, tempo wheel, and presets drawer.
public struct MainMetronomeView: View {
    @Bindable public var store: MetronomeStore
    @Environment(\.colorScheme) private var colorScheme

    @State private var isPresetsExpanded = false
    @State private var activeSheet: MetronomeSheet?

    public init(store: MetronomeStore) {
        self.store = store
    }

    public var body: some View {
        let palette = MinkonomePalette(scheme: colorScheme)
        ZStack {
            palette.background.ignoresSafeArea()

            VStack(spacing: 0) {
                if !isPresetsExpanded {
                    TopStatusBarView(
                        todayLabel: store.todayPracticeLabel,
                        activeSessionLabel: store.isPlaying ? store.sessionClockLabel : nil,
                        isLimitActive: store.practiceTimer.endBehavior.shouldStopAtLimit,
                        onOpenPractice: { activeSheet = .practice },
                        onOpenFocusMode: { store.isFocusModePresented = true },
                        onOpenSettings: { activeSheet = .settings }
                    )

                    Spacer(minLength: 8)
                    rhythmShortcutRow(palette: palette)
                    Spacer(minLength: 10)
                }

                BeatBarsRowView(
                    accents: store.accents,
                    activeBeatIndex: store.activeBeatIndex,
                    styleConfig: store.styleConfig,
                    isCompact: isPresetsExpanded,
                    onTapBeat: { store.cycleBeatAccent(at: $0) },
                    onTapEdit: { activeSheet = .accents }
                )
                .padding(.top, isPresetsExpanded ? 16 : 0)

                if isPresetsExpanded {
                    Text("\(store.bpm)")
                        .font(.system(size: 32, weight: .regular, design: .rounded).monospacedDigit())
                        .foregroundStyle(palette.primaryText)
                        .padding(.top, 12)
                } else {
                    Spacer(minLength: 14)
                    TempoControlView(
                        bpm: store.bpm,
                        onSetBPM: { store.setBPM($0, withHaptic: true) },
                        onAdjustBPM: { store.adjustBPM(by: $0) },
                        onTapTempo: { store.registerTapTempo() }
                    )
                    Spacer(minLength: 8)
                }

                HalftoneStartButtonView(
                    isPlaying: store.isPlaying,
                    beatPulseCount: store.beatPulseCount,
                    isCompact: isPresetsExpanded,
                    onToggle: { store.togglePlayback() }
                )

                presetsToggleBar(palette: palette)

                if isPresetsExpanded {
                    PresetsDrawerView(
                        presets: store.presets,
                        activePresetID: store.activePresetID,
                        onSelectPreset: { store.applyPreset($0) },
                        onAddPreset: { activeSheet = .savePreset },
                        onDeletePreset: { store.deletePreset(id: $0) }
                    )
                    .transition(.move(edge: .bottom).combined(with: .opacity))
                }
            }
        }
        .sheet(item: $activeSheet) { sheet in
            sheetDestination(for: sheet)
        }
    }

    private func rhythmShortcutRow(palette: MinkonomePalette) -> some View {
        Button {
            activeSheet = .rhythm
        } label: {
            HStack(spacing: 56) {
                TimeSignatureGlyphView(
                    timeSignature: store.timeSignature,
                    color: palette.primaryText,
                    fontSize: 22
                )
                SubdivisionGlyphView(
                    subdivision: store.subdivision,
                    color: palette.primaryText,
                    size: 22
                )
            }
            .padding(.horizontal, 28)
            .padding(.vertical, 8)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Edit time signature and subdivision")
    }

    private func presetsToggleBar(palette: MinkonomePalette) -> some View {
        Button {
            withAnimation(.spring(response: 0.38, dampingFraction: 0.86)) {
                isPresetsExpanded.toggle()
            }
        } label: {
            HStack(spacing: 6) {
                Image(systemName: isPresetsExpanded ? "chevron.down" : "chevron.up")
                    .font(.system(size: 11, weight: .semibold))
                Text(isPresetsExpanded ? "Hide" : "Presets")
                    .font(.system(size: 13, weight: .medium))
            }
            .foregroundStyle(palette.secondaryText)
            .padding(.vertical, 12)
            .frame(maxWidth: .infinity)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(isPresetsExpanded ? "Hide presets" : "Show presets")
    }

    @ViewBuilder
    private func sheetDestination(for sheet: MetronomeSheet) -> some View {
        switch sheet {
        case .rhythm:
            RhythmSheetView(store: store)
        case .practice:
            PracticeSheetView(store: store)
        case .accents:
            AccentsSheetView(store: store)
        case .settings:
            SettingsSheetView(store: store)
        case .savePreset:
            SavePresetSheetView(store: store)
        }
    }
}

private enum MetronomeSheet: String, Identifiable {
    case rhythm
    case practice
    case accents
    case settings
    case savePreset

    var id: String { rawValue }
}
