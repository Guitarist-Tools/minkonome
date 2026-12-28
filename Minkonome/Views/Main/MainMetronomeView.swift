import SwiftUI

/// Primary metronome interface uniting rhythm bar, beat capsules, tempo wheel, and presets drawer.
public struct MainMetronomeView: View {
    @Bindable public var store: MetronomeStore
    @Environment(\.colorScheme) private var colorScheme

    public init(store: MetronomeStore) {
        self.store = store
    }

    public var body: some View {
        let palette = MinkonomePalette(scheme: colorScheme)
        ZStack {
            palette.background.ignoresSafeArea()

            VStack(spacing: 0) {
                if !store.isPresetsExpanded {
                    TopStatusBarView(
                        todayLabel: store.todayPracticeLabel,
                        activeSessionLabel: store.isPlaying ? store.sessionClockLabel : nil,
                        isLimitActive: store.practiceTimer.endBehavior.shouldStopAtLimit,
                        onOpenPractice: { store.activeSheet = .practice },
                        onOpenFocusMode: { store.isFocusModePresented = true },
                        onOpenSettings: { store.activeSheet = .settings }
                    )

                    Spacer(minLength: 8)
                    rhythmShortcutRow(palette: palette)
                    Spacer(minLength: 10)
                }

                BeatBarsRowView(
                    accents: store.accents,
                    activeBeatIndex: store.activeBeatIndex,
                    styleConfig: store.styleConfig,
                    isCompact: store.isPresetsExpanded,
                    onTapBeat: { store.cycleBeatAccent(at: $0) },
                    onTapEdit: { store.activeSheet = .accents }
                )
                .padding(.top, store.isPresetsExpanded ? 16 : 0)

                if store.isPresetsExpanded {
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
                    isCompact: store.isPresetsExpanded,
                    onToggle: { store.togglePlayback() }
                )

                presetsToggleBar(palette: palette)

                if store.isPresetsExpanded {
                    PresetsDrawerView(
                        presets: store.presets,
                        activePresetID: store.activePresetID,
                        onSelectPreset: { store.applyPreset($0) },
                        onAddPreset: { store.activeSheet = .savePreset },
                        onDeletePreset: { store.deletePreset(id: $0) }
                    )
                    .transition(.move(edge: .bottom).combined(with: .opacity))
                }
            }
        }
        .sheet(item: $store.activeSheet) { sheet in
            sheetDestination(for: sheet)
                .preferredColorScheme(store.appearance.preferredColorScheme)
        }
    }

    private func rhythmShortcutRow(palette: MinkonomePalette) -> some View {
        Button {
            store.activeSheet = .rhythm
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
                store.isPresetsExpanded.toggle()
            }
        } label: {
            HStack(spacing: 6) {
                Image(systemName: store.isPresetsExpanded ? "chevron.down" : "chevron.up")
                    .font(.system(size: 11, weight: .semibold))
                Text(store.isPresetsExpanded ? "Hide" : "Presets")
                    .font(.system(size: 13, weight: .medium))
            }
            .foregroundStyle(palette.secondaryText)
            .padding(.vertical, 12)
            .frame(maxWidth: .infinity)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(store.isPresetsExpanded ? "Hide presets" : "Show presets")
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
        case .about:
            NavigationStack {
                AboutView()
                    .toolbar {
                        ToolbarItem(placement: .topBarTrailing) {
                            sheetCloseButton(palette: MinkonomePalette(scheme: colorScheme)) {
                                store.activeSheet = nil
                            }
                        }
                    }
            }
            .presentationDetents([.large])
            .presentationDragIndicator(.visible)
        case .savePreset:
            SavePresetSheetView(store: store)
        }
    }
}
