import SwiftUI
import WidgetKit

/// Timeline entry backed by the latest shared app snapshot.
struct MinkonomeWidgetEntry: TimelineEntry {
    let date: Date
    let snapshot: SharedWidgetSnapshot
}

struct MinkonomeWidgetProvider: TimelineProvider {
    func placeholder(in context: Context) -> MinkonomeWidgetEntry {
        MinkonomeWidgetEntry(date: Date(), snapshot: .placeholder)
    }

    func getSnapshot(in context: Context, completion: @escaping (MinkonomeWidgetEntry) -> Void) {
        completion(MinkonomeWidgetEntry(date: Date(), snapshot: SharedWidgetSnapshot.load()))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<MinkonomeWidgetEntry>) -> Void) {
        let entry = MinkonomeWidgetEntry(date: Date(), snapshot: SharedWidgetSnapshot.load())
        let refresh = Calendar.current.date(byAdding: .minute, value: 15, to: Date()) ?? Date()
        completion(Timeline(entries: [entry], policy: .after(refresh)))
    }
}

/// Small Home Screen & Lock Screen quick-start widget showing BPM and "Practice!" launcher.
struct QuickStartWidget: Widget {
    let kind = "QuickStartWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: MinkonomeWidgetProvider()) { entry in
            QuickStartWidgetView(entry: entry)
        }
        .configurationDisplayName("Quick Practice")
        .description("Launch Minkonome and start ticking at your current BPM.")
        .supportedFamilies([.systemSmall, .accessoryCircular, .accessoryRectangular])
    }
}

private struct QuickStartWidgetView: View {
    let entry: MinkonomeWidgetEntry
    @Environment(\.widgetFamily) private var family

    var body: some View {
        switch family {
        case .accessoryCircular:
            ZStack {
                AccessoryWidgetBackground()
                VStack(spacing: 1) {
                    Text("\(entry.snapshot.bpm)")
                        .font(.system(size: 18, weight: .bold, design: .rounded).monospacedDigit())
                    Text("BPM")
                        .font(.system(size: 8, weight: .semibold))
                        .opacity(0.75)
                }
            }
            .widgetURL(URL(string: "minkonome://start"))
        case .accessoryRectangular:
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text("MINKONOME")
                        .font(.system(size: 10, weight: .bold))
                        .opacity(0.7)
                    Text("\(entry.snapshot.bpm) BPM · \(entry.snapshot.timeSignature.displayLabel)")
                        .font(.system(size: 15, weight: .semibold, design: .rounded).monospacedDigit())
                }
                Spacer()
                BrandMarkView(size: 16, color: .primary)
            }
            .widgetURL(URL(string: "minkonome://start"))
        default:
            smallHomeCard
        }
    }

    private var smallHomeCard: some View {
        ZStack {
            HalftoneMatrixView(dotColor: .white, spacing: 9, maxDotRadius: 1.3, intensity: 0.7)
            VStack(alignment: .leading, spacing: 0) {
                HStack(alignment: .top) {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("BPM")
                            .font(.system(size: 11, weight: .medium))
                            .foregroundStyle(.white.opacity(0.55))
                        Text("\(entry.snapshot.bpm)")
                            .font(.system(size: 32, weight: .regular, design: .rounded).monospacedDigit())
                            .foregroundStyle(.white)
                    }
                    Spacer()
                    BrandMarkView(size: 14, color: .white)
                }

                Spacer()

                Text("Practice!")
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundStyle(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 12)
                    .background(.white, in: Capsule())
            }
            .padding(14)
        }
        .containerBackground(.black, for: .widget)
        .widgetURL(URL(string: "minkonome://start"))
    }
}
