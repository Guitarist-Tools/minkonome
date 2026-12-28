import Foundation

/// Status for a single day inside the current Monday-Sunday practice week.
public struct WeekdayPracticeSummary: Equatable, Identifiable, Sendable {
    public let id: String
    public let shortName: String
    public let practicedSeconds: Int
    public let isToday: Bool

    public var hasPracticed: Bool {
        practicedSeconds > 0
    }
}

/// Daily practice duration ledger keyed by ISO local calendar day (`yyyy-MM-dd`).
public struct PracticeStats: Codable, Equatable, Sendable {
    public var secondsByDayKey: [String: Int]

    public init(secondsByDayKey: [String: Int] = [:]) {
        self.secondsByDayKey = secondsByDayKey
    }

    /// Returns a new ledger with additional practice seconds recorded for `date`.
    public func adding(seconds: Int, on date: Date, calendar: Calendar = .current) -> PracticeStats {
        guard seconds > 0 else { return self }
        let key = Self.dayKey(for: date, calendar: calendar)
        var updated = secondsByDayKey
        updated[key, default: 0] += seconds
        return PracticeStats(secondsByDayKey: updated)
    }

    /// Total seconds practiced on the local day containing `date`.
    public func secondsToday(referenceDate: Date = Date(), calendar: Calendar = .current) -> Int {
        secondsByDayKey[Self.dayKey(for: referenceDate, calendar: calendar)] ?? 0
    }

    /// Total seconds practiced across the Monday-Sunday week containing `referenceDate`.
    public func weeklySeconds(referenceDate: Date = Date(), calendar: Calendar = .current) -> Int {
        weeklySummaries(referenceDate: referenceDate, calendar: calendar)
            .reduce(0) { $0 + $1.practicedSeconds }
    }

    /// Whole minutes practiced during the current week.
    public func weeklyMinutes(referenceDate: Date = Date(), calendar: Calendar = .current) -> Int {
        weeklySeconds(referenceDate: referenceDate, calendar: calendar) / 60
    }

    /// Consecutive days ending today (or yesterday if not yet practiced today) with logged time.
    public func currentStreakDays(referenceDate: Date = Date(), calendar: Calendar = .current) -> Int {
        let startDay = calendar.startOfDay(for: referenceDate)
        var cursor = startDay
        if secondsToday(referenceDate: startDay, calendar: calendar) == 0 {
            guard let yesterday = calendar.date(byAdding: .day, value: -1, to: startDay) else {
                return 0
            }
            cursor = yesterday
        }

        var streak = 0
        while (secondsByDayKey[Self.dayKey(for: cursor, calendar: calendar)] ?? 0) > 0 {
            streak += 1
            guard let previous = calendar.date(byAdding: .day, value: -1, to: cursor) else { break }
            cursor = previous
        }
        return streak
    }

    /// Builds the 7-day Monday..Sunday summary for Home Screen widgets and stats views.
    public func weeklySummaries(
        referenceDate: Date = Date(),
        calendar: Calendar = .current
    ) -> [WeekdayPracticeSummary] {
        let labels = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"]
        let startOfToday = calendar.startOfDay(for: referenceDate)
        let weekday = calendar.component(.weekday, from: startOfToday)
        let daysSinceMonday = (weekday + 5) % 7
        guard let monday = calendar.date(byAdding: .day, value: -daysSinceMonday, to: startOfToday) else {
            return []
        }

        return (0..<7).compactMap { offset in
            guard let date = calendar.date(byAdding: .day, value: offset, to: monday) else {
                return nil
            }
            let key = Self.dayKey(for: date, calendar: calendar)
            return WeekdayPracticeSummary(
                id: key,
                shortName: labels[offset],
                practicedSeconds: secondsByDayKey[key] ?? 0,
                isToday: calendar.isDate(date, inSameDayAs: startOfToday)
            )
        }
    }

    /// Formats a calendar day key in `yyyy-MM-dd` using the supplied calendar.
    public static func dayKey(for date: Date, calendar: Calendar = .current) -> String {
        let parts = calendar.dateComponents([.year, .month, .day], from: date)
        let year = parts.year ?? 2026
        let month = parts.month ?? 1
        let day = parts.day ?? 1
        return String(format: "%04d-%02d-%02d", year, month, day)
    }
}
