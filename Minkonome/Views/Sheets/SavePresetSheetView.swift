import SwiftUI

/// Compact modal sheet for naming and saving the active metronome configuration as a Preset.
public struct SavePresetSheetView: View {
    @Bindable public var store: MetronomeStore
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorScheme) private var colorScheme

    @State private var presetName = ""
    @FocusState private var isFieldFocused: Bool

    public init(store: MetronomeStore) {
        self.store = store
    }

    public var body: some View {
        let palette = MinkonomePalette(scheme: colorScheme)
        NavigationStack {
            VStack(alignment: .leading, spacing: 20) {
                TextField("Preset name (e.g., Warm-Up Groove)", text: $presetName)
                    .font(.system(size: 16, weight: .medium))
                    .padding(16)
                    .background(palette.cardBackground, in: RoundedRectangle(cornerRadius: 16, style: .continuous))
                    .overlay(
                        RoundedRectangle(cornerRadius: 16, style: .continuous)
                            .stroke(palette.hairlineBorder, lineWidth: 1)
                    )
                    .focused($isFieldFocused)
                    .submitLabel(.done)
                    .onSubmit { saveAndClose() }

                HStack(spacing: 10) {
                    Text("\(store.bpm) bpm")
                    Text("·")
                    Text(store.timeSignature.displayLabel)
                    Text("·")
                    SubdivisionGlyphView(subdivision: store.subdivision, color: palette.secondaryText, size: 13)
                    Text("·")
                    MiniAccentBarsView(accents: store.accents, color: palette.secondaryText)
                }
                .font(.system(size: 13, weight: .medium))
                .foregroundStyle(palette.secondaryText)
                .padding(.horizontal, 4)

                Button(action: saveAndClose) {
                    Text("Save Preset")
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundStyle(palette.invertedText)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 15)
                        .background(palette.invertedFill, in: Capsule())
                }
                .buttonStyle(.plain)

                Spacer()
            }
            .padding(20)
            .background(palette.sheetBackground.ignoresSafeArea())
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .principal) {
                    Text("New Preset")
                        .font(.system(size: 17, weight: .semibold))
                        .foregroundStyle(palette.primaryText)
                }
                ToolbarItem(placement: .topBarTrailing) {
                    sheetCloseButton(palette: palette) { dismiss() }
                }
            }
            .onAppear {
                isFieldFocused = true
            }
        }
        .presentationDetents([.height(290)])
        .presentationDragIndicator(.visible)
    }

    private func saveAndClose() {
        store.saveCurrentAsPreset(named: presetName)
        dismiss()
    }
}
