import SwiftUI
import WidgetKit

/// Small & Medium Home Screen widget displaying weekly practice minutes and 7-day flame streak.
struct WeeklyPracticeWidget: Widget {
    let kind = "WeeklyPracticeWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: MinkonomeWidgetProvider()) { entry in
            WeeklyPracticeWidgetView(entry: entry)
        }
        .configurationDisplayName("Weekly Practice")
        .description("Track your weekly practice minutes and daily streak.")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}

private struct WeeklyPracticeWidgetView: View {
    let entry: MinkonomeWidgetEntry
    @Environment(\.widgetFamily) private var family

    var body: some View {
        let minutes = entry.snapshot.stats.weeklyMinutes(referenceDate: entry.date)
        let days = entry.snapshot.stats.weeklySummaries(referenceDate: entry.date)

        ZStack {
            HalftoneMatrixView(dotColor: .white, spacing: 10, maxDotRadius: 1.3, intensity: 0.65)
            if family == .systemSmall {
                smallLayout(minutes: minutes)
            } else {
                mediumLayout(minutes: minutes, days: days)
            }
        }
        .containerBackground(.black, for: .widget)
        .widgetURL(URL(string: "minkonome://start"))
    }

    private func smallLayout(minutes: Int) -> some View {
        VStack(alignment: .leading) {
            HStack {
                Spacer()
                BrandMarkView(size: 14, color: .white)
            }
            Spacer()
            HStack(alignment: .firstTextBaseline, spacing: 4) {
                Text("\(minutes)")
                    .font(.system(size: 36, weight: .regular, design: .rounded).monospacedDigit())
                    .foregroundStyle(.white)
                Text("m")
                    .font(.system(size: 15, weight: .medium))
                    .foregroundStyle(.white.opacity(0.6))
            }
            Text("WEEKLY PRACTICE")
                .font(.system(size: 10, weight: .bold))
                .tracking(0.5)
                .foregroundStyle(.white)
                .padding(.top, 2)
        }
        .padding(14)
    }

    private func mediumLayout(minutes: Int, days: [WeekdayPracticeSummary]) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(alignment: .top) {
                VStack(alignment: .leading, spacing: 4) {
                    HStack(alignment: .firstTextBaseline, spacing: 4) {
                        Text("\(minutes)")
                            .font(.system(size: 36, weight: .regular, design: .rounded).monospacedDigit())
                            .foregroundStyle(.white)
                        Text("min")
                            .font(.system(size: 16, weight: .medium))
                            .foregroundStyle(.white.opacity(0.6))
                    }
                    HStack(spacing: 4) {
                        Image(systemName: "flame.fill")
                            .font(.system(size: 10))
                        Text("WEEKLY PRACTICE")
                            .font(.system(size: 10, weight: .bold))
                            .tracking(0.6)
                    }
                    .foregroundStyle(.white)
                }
                Spacer()
                BrandMarkView(size: 15, color: .white)
            }

            HStack {
                ForEach(days) { day in
                    VStack(spacing: 4) {
                        Text(day.shortName)
                            .font(.system(size: 10, weight: day.isToday ? .bold : .medium))
                            .foregroundStyle(day.isToday ? .white : .white.opacity(0.55))

                        ZStack {
                            Circle()
                                .stroke(
                                    day.isToday ? Color.white : Color.white.opacity(0.28),
                                    lineWidth: day.isToday ? 2 : 1
                                )
                                .frame(width: 26, height: 26)
                            if day.hasPracticed {
                                Image(systemName: "flame.fill")
                                    .font(.system(size: 11))
                                    .foregroundStyle(.white)
                            }
                        }
                    }
                    .frame(maxWidth: .infinity)
                }
            }
        }
        .padding(16)
    }
}
