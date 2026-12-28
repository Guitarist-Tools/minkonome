import SwiftUI
import WidgetKit

/// Medium & Large Home Screen widget showcasing quick-launch presets.
struct PresetsWidget: Widget {
    let kind = "PresetsWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: MinkonomeWidgetProvider()) { entry in
            PresetsWidgetView(entry: entry)
        }
        .configurationDisplayName("Quick Presets")
        .description("Jump straight into your saved tempos and grooves.")
        .supportedFamilies([.systemMedium, .systemLarge])
    }
}

private struct PresetsWidgetView: View {
    let entry: MinkonomeWidgetEntry
    @Environment(\.widgetFamily) private var family

    var body: some View {
        let maxCount = family == .systemLarge ? 4 : 2
        let visiblePresets = Array(entry.snapshot.presets.prefix(maxCount))

        ZStack {
            HalftoneMatrixView(dotColor: .white, spacing: 11, maxDotRadius: 1.2, intensity: 0.55)
            VStack(spacing: 10) {
                BrandMarkView(size: 14, color: .white)
                Text("Don't rush. Don't drag.")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(.white)

                VStack(spacing: 8) {
                    ForEach(visiblePresets) { preset in
                        presetLinkRow(preset: preset)
                    }
                }
                Spacer(minLength: 0)
            }
            .padding(14)
        }
        .containerBackground(.black, for: .widget)
    }

    private func presetLinkRow(preset: MetronomePreset) -> some View {
        let isActive = entry.snapshot.isPlaying && entry.snapshot.activePresetID == preset.id
        let url = URL(string: "minkonome://preset/\(preset.id.uuidString)") ?? URL(string: "minkonome://start")!

        return Link(destination: url) {
            HStack {
                VStack(alignment: .leading, spacing: 3) {
                    Text(preset.name)
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundStyle(.white)
                        .lineLimit(1)

                    HStack(spacing: 5) {
                        Text("\(preset.bpm) bpm")
                        Text("·")
                        Text(preset.timeSignature.displayLabel)
                        Text("·")
                        MiniAccentBarsView(accents: preset.accents, color: .white.opacity(0.65))
                    }
                    .font(.system(size: 11, weight: .medium))
                    .foregroundStyle(.white.opacity(0.55))
                }
                Spacer()
                Image(systemName: isActive ? "pause.fill" : "play.fill")
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundStyle(.white)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 10)
            .background(Color.white.opacity(0.08), in: RoundedRectangle(cornerRadius: 14, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 14, style: .continuous)
                    .stroke(Color.white.opacity(0.14), lineWidth: 1)
            )
        }
    }
}
