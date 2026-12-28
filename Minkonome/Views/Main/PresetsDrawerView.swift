import SwiftUI

/// Collapsible quick-start Presets list matching the signature slide-up drawer.
public struct PresetsDrawerView: View {
    public let presets: [MetronomePreset]
    public let activePresetID: UUID?
    public let onSelectPreset: (MetronomePreset) -> Void
    public let onAddPreset: () -> Void
    public let onDeletePreset: (UUID) -> Void

    @Environment(\.colorScheme) private var colorScheme

    public var body: some View {
        let palette = MinkonomePalette(scheme: colorScheme)
        VStack(alignment: .leading, spacing: 14) {
            HStack {
                Text("Presets")
                    .font(.system(size: 28, weight: .bold))
                    .foregroundStyle(palette.primaryText)
                Spacer()
                Button(action: onAddPreset) {
                    Image(systemName: "plus")
                        .font(.system(size: 18, weight: .medium))
                        .foregroundStyle(palette.primaryText)
                        .frame(width: 40, height: 40)
                        .background(palette.elevatedSurface, in: Circle())
                        .overlay(Circle().stroke(palette.hairlineBorder, lineWidth: 1))
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Save current settings as preset")
            }
            .padding(.horizontal, 20)

            ScrollView {
                LazyVStack(spacing: 10) {
                    ForEach(presets) { preset in
                        PresetRowCard(
                            preset: preset,
                            isSelected: preset.id == activePresetID,
                            palette: palette,
                            onSelect: { onSelectPreset(preset) },
                            onDelete: { onDeletePreset(preset.id) }
                        )
                    }
                }
                .padding(.horizontal, 20)
                .padding(.bottom, 24)
            }
        }
        .padding(.top, 16)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(palette.sheetBackground)
    }
}

private struct PresetRowCard: View {
    let preset: MetronomePreset
    let isSelected: Bool
    let palette: MinkonomePalette
    let onSelect: () -> Void
    let onDelete: () -> Void

    var body: some View {
        Button(action: onSelect) {
            HStack(spacing: 12) {
                RoundedRectangle(cornerRadius: 10, style: .continuous)
                    .fill(palette.secondarySurface)
                    .frame(width: 42, height: 42)
                    .overlay(
                        Image(systemName: "music.note")
                            .font(.system(size: 16, weight: .medium))
                            .foregroundStyle(palette.secondaryText)
                    )

                VStack(alignment: .leading, spacing: 4) {
                    Text(preset.name)
                        .font(.system(size: 15, weight: .semibold))
                        .foregroundStyle(palette.primaryText)
                        .lineLimit(1)

                    HStack(spacing: 6) {
                        Text("\(preset.bpm) bpm")
                        Text("·")
                        Text(preset.timeSignature.displayLabel)
                        Text("·")
                        SubdivisionGlyphView(
                            subdivision: preset.subdivision,
                            color: palette.secondaryText,
                            size: 12
                        )
                        Text("·")
                        MiniAccentBarsView(
                            accents: preset.accents,
                            color: palette.secondaryText
                        )
                    }
                    .font(.system(size: 12, weight: .medium))
                    .foregroundStyle(palette.secondaryText)
                }

                Spacer(minLength: 8)

                ZStack {
                    Circle()
                        .stroke(
                            isSelected ? palette.invertedFill : palette.hairlineBorder,
                            lineWidth: 1.5
                        )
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
            .padding(.horizontal, 14)
            .padding(.vertical, 12)
            .background(palette.cardBackground, in: RoundedRectangle(cornerRadius: 16, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 16, style: .continuous)
                    .stroke(palette.hairlineBorder, lineWidth: 1)
            )
        }
        .buttonStyle(.plain)
        .contextMenu {
            Button(role: .destructive, action: onDelete) {
                Label("Delete Preset", systemImage: "trash")
            }
        }
    }
}
