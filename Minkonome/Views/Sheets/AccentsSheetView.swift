import SwiftUI

/// Modal sheet for customizing beat accent colors, volumes, and click sounds per tier.
public struct AccentsSheetView: View {
    @Bindable public var store: MetronomeStore
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorScheme) private var colorScheme

    @State private var selectedTier: AccentLevel = .strong
    @State private var selectedCategory: SoundCategory = .classic

    public init(store: MetronomeStore) {
        self.store = store
    }

    public var body: some View {
        let palette = MinkonomePalette(scheme: colorScheme)
        let tierStyle = store.styleConfig.style(for: selectedTier)

        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    tierCarousel(palette: palette)

                    Text(selectedTier.displayName)
                        .font(.system(size: 22, weight: .bold))
                        .foregroundStyle(palette.primaryText)

                    colorPickerCard(selectedColor: tierStyle.color, palette: palette)
                    soundSettingsSection(tierStyle: tierStyle, palette: palette)
                }
                .padding(.horizontal, 20)
                .padding(.top, 8)
                .padding(.bottom, 32)
            }
            .background(palette.sheetBackground.ignoresSafeArea())
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .principal) {
                    Text("Accents")
                        .font(.system(size: 17, weight: .semibold))
                        .foregroundStyle(palette.primaryText)
                }
                ToolbarItem(placement: .topBarTrailing) {
                    sheetCloseButton(palette: palette) { dismiss() }
                }
            }
            .onAppear {
                selectedCategory = store.styleConfig.style(for: selectedTier).voice.category
            }
            .onChange(of: selectedTier) { _, newTier in
                selectedCategory = store.styleConfig.style(for: newTier).voice.category
            }
        }
        .presentationDetents([.large])
        .presentationDragIndicator(.visible)
    }

    private func tierCarousel(palette: MinkonomePalette) -> some View {
        HStack(spacing: 12) {
            ForEach(AccentLevel.editableTiers, id: \.self) { tier in
                let isSelected = tier == selectedTier
                let tierStyle = store.styleConfig.style(for: tier)
                let fillColor = tierStyle.color.color(for: colorScheme)

                Button {
                    withAnimation(.spring(response: 0.3, dampingFraction: 0.82)) {
                        selectedTier = tier
                    }
                } label: {
                    VStack(spacing: 14) {
                        Spacer(minLength: 8)
                        pillPreview(for: tier, color: fillColor)
                        if isSelected {
                            Button {
                                store.auditionVoice(tierStyle.voice, for: tier)
                            } label: {
                                Text("Demo")
                                    .font(.system(size: 13, weight: .semibold))
                                    .foregroundStyle(palette.primaryText)
                                    .padding(.horizontal, 16)
                                    .padding(.vertical, 6)
                                    .background(palette.elevatedSurface, in: Capsule())
                                    .overlay(Capsule().stroke(palette.hairlineBorder, lineWidth: 1))
                            }
                            .buttonStyle(.plain)
                        }
                        Spacer(minLength: 6)
                    }
                    .frame(maxWidth: .infinity)
                    .frame(height: isSelected ? 148 : 108)
                    .background(palette.cardBackground, in: RoundedRectangle(cornerRadius: 22, style: .continuous))
                    .overlay(
                        RoundedRectangle(cornerRadius: 22, style: .continuous)
                            .stroke(isSelected ? fillColor.opacity(0.45) : palette.hairlineBorder, lineWidth: 1)
                    )
                }
                .buttonStyle(.plain)
            }
        }
        .frame(height: 156)
    }

    private func pillPreview(for tier: AccentLevel, color: Color) -> some View {
        let size: CGSize = switch tier {
        case .soft: CGSize(width: 34, height: 22)
        case .strong: CGSize(width: 34, height: 52)
        case .regular, .muted: CGSize(width: 28, height: 64)
        }
        return Capsule(style: .continuous)
            .fill(color)
            .frame(width: size.width, height: size.height)
    }

    private func colorPickerCard(selectedColor: AccentColorToken, palette: MinkonomePalette) -> some View {
        HStack {
            Text("Color")
                .font(.system(size: 16, weight: .medium))
                .foregroundStyle(palette.primaryText)
            Spacer()
            HStack(spacing: 10) {
                ForEach(AccentColorToken.allCases) { token in
                    let isSelected = token == selectedColor
                    Button {
                        store.updateAccentStyle(for: selectedTier) { $0.color = token }
                    } label: {
                        ZStack {
                            Circle()
                                .fill(isSelected ? palette.cardBackground : token.swatchColor)
                                .frame(width: 28, height: 28)
                            Circle()
                                .stroke(
                                    isSelected ? token.swatchColor : palette.hairlineBorder,
                                    lineWidth: isSelected ? 3.5 : 1
                                )
                                .frame(width: 28, height: 28)
                        }
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel("Color \(token.rawValue)")
                }
            }
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 14)
        .background(palette.cardBackground, in: RoundedRectangle(cornerRadius: 18, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .stroke(palette.hairlineBorder, lineWidth: 1)
        )
    }

    private func soundSettingsSection(tierStyle: AccentTierStyle, palette: MinkonomePalette) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("SOUND SETTINGS")
                .font(.system(size: 12, weight: .semibold))
                .tracking(0.8)
                .foregroundStyle(palette.secondaryText)

            volumeCard(tierStyle: tierStyle, palette: palette)
            soundPickerCard(tierStyle: tierStyle, palette: palette)
        }
    }

    private func volumeCard(tierStyle: AccentTierStyle, palette: MinkonomePalette) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("\(selectedTier.displayName) volume")
                .font(.system(size: 15, weight: .medium))
                .foregroundStyle(palette.primaryText)

            HStack(spacing: 12) {
                Slider(
                    value: Binding(
                        get: { tierStyle.volume },
                        set: { newVolume in
                            store.updateAccentStyle(for: selectedTier) { $0.volume = newVolume }
                        }
                    ),
                    in: 0...1
                )
                .tint(palette.primaryText)

                Text("\(Int((tierStyle.volume * 100).rounded()))%")
                    .font(.system(size: 14, weight: .medium).monospacedDigit())
                    .foregroundStyle(palette.secondaryText)
                    .frame(width: 44, alignment: .trailing)
            }
        }
        .padding(16)
        .background(palette.cardBackground, in: RoundedRectangle(cornerRadius: 18, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .stroke(palette.hairlineBorder, lineWidth: 1)
        )
    }

    private func soundPickerCard(tierStyle: AccentTierStyle, palette: MinkonomePalette) -> some View {
        VStack(spacing: 14) {
            HStack(spacing: 4) {
                ForEach(SoundCategory.allCases) { category in
                    let isSelected = category == selectedCategory
                    Button {
                        selectedCategory = category
                    } label: {
                        Text(category.displayName)
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(isSelected ? palette.primaryText : palette.secondaryText)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 8)
                            .background(
                                isSelected ? palette.cardBackground : .clear,
                                in: Capsule()
                            )
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(3)
            .background(palette.secondarySurface, in: Capsule())

            VStack(spacing: 0) {
                ForEach(Array(selectedCategory.voices.enumerated()), id: \.element.id) { index, voice in
                    let isSelected = tierStyle.voice == voice
                    soundRow(voice: voice, isSelected: isSelected, palette: palette)
                    if index < selectedCategory.voices.count - 1 {
                        Divider().overlay(palette.hairlineBorder)
                    }
                }
            }
        }
        .padding(14)
        .background(palette.cardBackground, in: RoundedRectangle(cornerRadius: 20, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 20, style: .continuous)
                .stroke(palette.hairlineBorder, lineWidth: 1)
        )
    }

    private func soundRow(voice: SoundVoice, isSelected: Bool, palette: MinkonomePalette) -> some View {
        HStack {
            Text(voice.displayName)
                .font(.system(size: 15, weight: .medium))
                .foregroundStyle(palette.primaryText)

            Spacer()

            Button {
                store.auditionVoice(voice, for: selectedTier)
            } label: {
                Text("Demo")
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundStyle(palette.primaryText)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 5)
                    .background(palette.elevatedSurface, in: Capsule())
                    .overlay(Capsule().stroke(palette.hairlineBorder, lineWidth: 1))
            }
            .buttonStyle(.plain)

            Button {
                store.updateAccentStyle(for: selectedTier) { $0.voice = voice }
                store.auditionVoice(voice, for: selectedTier)
            } label: {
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
            .buttonStyle(.plain)
            .padding(.leading, 8)
        }
        .padding(.vertical, 12)
        .contentShape(Rectangle())
        .onTapGesture {
            store.updateAccentStyle(for: selectedTier) { $0.voice = voice }
            store.auditionVoice(voice, for: selectedTier)
        }
    }
}
