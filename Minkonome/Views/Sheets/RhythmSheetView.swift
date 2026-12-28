import SwiftUI

/// Modal sheet for editing time signature, rhythmic subdivisions, and beat accents.
public struct RhythmSheetView: View {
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
                VStack(alignment: .leading, spacing: 24) {
                    timeSignatureSection(palette: palette)
                    subdivisionSection(palette: palette)
                    accentsSection(palette: palette)
                }
                .padding(.horizontal, 20)
                .padding(.top, 8)
                .padding(.bottom, 32)
            }
            .background(palette.sheetBackground.ignoresSafeArea())
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .principal) {
                    Text("Rhythm")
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

    private func timeSignatureSection(palette: MinkonomePalette) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionHeader("TIME SIGNATURE", palette: palette)

            HStack(spacing: 12) {
                Picker("Beats per bar", selection: numeratorBinding) {
                    ForEach(TimeSignature.minBeats...TimeSignature.maxBeats, id: \.self) { value in
                        Text("\(value)")
                            .font(.system(size: 32, weight: .medium, design: .rounded))
                            .tag(value)
                    }
                }
                .pickerStyle(.wheel)
                .frame(maxWidth: .infinity)
                .frame(height: 112)
                .clipped()

                Text("/")
                    .font(.system(size: 34, weight: .ultraLight))
                    .foregroundStyle(palette.secondaryText)

                Picker("Beat unit", selection: denominatorBinding) {
                    ForEach(TimeSignature.supportedNoteValues, id: \.self) { value in
                        Text("\(value)")
                            .font(.system(size: 32, weight: .medium, design: .rounded))
                            .tag(value)
                    }
                }
                .pickerStyle(.wheel)
                .frame(maxWidth: .infinity)
                .frame(height: 112)
                .clipped()
            }
            .padding(.horizontal, 16)
            .background(palette.cardBackground, in: RoundedRectangle(cornerRadius: 20, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 20, style: .continuous)
                    .stroke(palette.hairlineBorder, lineWidth: 1)
            )

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    ForEach(TimeSignature.commonPresets, id: \.self) { preset in
                        let isSelected = preset == store.timeSignature
                        Button {
                            store.setTimeSignature(preset)
                        } label: {
                            Text(preset.displayLabel)
                                .font(.system(size: 14, weight: .semibold).monospacedDigit())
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
                }
            }
        }
    }

    private func subdivisionSection(palette: MinkonomePalette) -> some View {
        let columns = Array(repeating: GridItem(.flexible(), spacing: 8), count: 4)
        return VStack(alignment: .leading, spacing: 12) {
            sectionHeader("SUBDIVISION", palette: palette)

            LazyVGrid(columns: columns, spacing: 8) {
                ForEach(Subdivision.allCases) { subdivision in
                    let isSelected = subdivision == store.subdivision
                    Button {
                        store.setSubdivision(subdivision)
                    } label: {
                        SubdivisionGlyphView(
                            subdivision: subdivision,
                            color: isSelected ? palette.invertedText : palette.primaryText,
                            size: 18
                        )
                        .frame(maxWidth: .infinity)
                        .frame(height: 52)
                        .background(
                            isSelected ? palette.invertedFill : palette.cardBackground,
                            in: RoundedRectangle(cornerRadius: 16, style: .continuous)
                        )
                        .overlay(
                            RoundedRectangle(cornerRadius: 16, style: .continuous)
                                .stroke(palette.hairlineBorder, lineWidth: isSelected ? 0 : 1)
                        )
                    }
                    .buttonStyle(.plain)
                }
            }
        }
    }

    private func accentsSection(palette: MinkonomePalette) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionHeader("ACCENTS", palette: palette)

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 14) {
                    ForEach(Array(store.accents.enumerated()), id: \.offset) { index, level in
                        VStack(spacing: 8) {
                            BeatCapsuleColumn(
                                level: level,
                                isActive: store.isPlaying && store.activeBeatIndex == index,
                                activeColor: store.styleConfig.style(for: level).color.color(for: colorScheme),
                                width: 38,
                                height: 84,
                                palette: palette,
                                onTap: { store.cycleBeatAccent(at: index) }
                            )
                            Text("\(index + 1)")
                                .font(.system(size: 12, weight: .medium).monospacedDigit())
                                .foregroundStyle(palette.secondaryText)
                        }
                    }
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 18)
                .frame(minWidth: 320)
            }
            .frame(maxWidth: .infinity)
            .background(palette.cardBackground, in: RoundedRectangle(cornerRadius: 20, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 20, style: .continuous)
                    .stroke(palette.hairlineBorder, lineWidth: 1)
            )
        }
    }

    private var numeratorBinding: Binding<Int> {
        Binding(
            get: { store.timeSignature.beatsPerBar },
            set: { store.setTimeSignature(TimeSignature(beatsPerBar: $0, noteValue: store.timeSignature.noteValue)) }
        )
    }

    private var denominatorBinding: Binding<Int> {
        Binding(
            get: { store.timeSignature.noteValue },
            set: { store.setTimeSignature(TimeSignature(beatsPerBar: store.timeSignature.beatsPerBar, noteValue: $0)) }
        )
    }

    private func sectionHeader(_ text: String, palette: MinkonomePalette) -> some View {
        Text(text)
            .font(.system(size: 12, weight: .semibold))
            .tracking(0.8)
            .foregroundStyle(palette.secondaryText)
    }
}

/// Shared circular dismiss button used across all modal sheets.
@MainActor
public func sheetCloseButton(palette: MinkonomePalette, action: @escaping () -> Void) -> some View {
    Button(action: action) {
        Image(systemName: "xmark")
            .font(.system(size: 13, weight: .semibold))
            .foregroundStyle(palette.primaryText)
            .frame(width: 32, height: 32)
            .background(palette.secondarySurface, in: Circle())
    }
    .buttonStyle(.plain)
    .accessibilityLabel("Close")
}
