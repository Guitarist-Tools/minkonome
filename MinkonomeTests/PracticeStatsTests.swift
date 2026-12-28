import XCTest
@testable import Minkonome

final class PracticeStatsTests: XCTestCase {
    private var utcCalendar: Calendar {
        var cal = Calendar(identifier: .gregorian)
        cal.timeZone = TimeZone(secondsFromGMT: 0) ?? .current
        return cal
    }

    func testAggregatesDailyAndWeeklyPracticeAndStreak() {
        let cal = utcCalendar
        let wednesday = cal.date(from: DateComponents(year: 2026, month: 12, day: 23, hour: 12))!
        let tuesday = cal.date(byAdding: .day, value: -1, to: wednesday)!
        let monday = cal.date(byAdding: .day, value: -2, to: wednesday)!

        let stats = PracticeStats()
            .adding(seconds: 600, on: monday, calendar: cal)
            .adding(seconds: 900, on: tuesday, calendar: cal)
            .adding(seconds: 300, on: wednesday, calendar: cal)

        XCTAssertEqual(stats.secondsToday(referenceDate: wednesday, calendar: cal), 300)
        XCTAssertEqual(stats.weeklySeconds(referenceDate: wednesday, calendar: cal), 1800)
        XCTAssertEqual(stats.weeklyMinutes(referenceDate: wednesday, calendar: cal), 30)
        XCTAssertEqual(stats.currentStreakDays(referenceDate: wednesday, calendar: cal), 3)

        let summaries = stats.weeklySummaries(referenceDate: wednesday, calendar: cal)
        XCTAssertEqual(summaries.count, 7)
        XCTAssertTrue(summaries[0].hasPracticed)
        XCTAssertTrue(summaries[2].isToday)
        XCTAssertFalse(summaries[6].hasPracticed)
    }

    func testTimeSignatureResizesAccentsPreservingExistingPattern() {
        let sixEight = TimeSignature(beatsPerBar: 6, noteValue: 8)
        let resized = sixEight.resizedAccents(from: [.strong, .muted, .regular])
        XCTAssertEqual(resized.count, 6)
        XCTAssertEqual(resized[0], .strong)
        XCTAssertEqual(resized[1], .muted)
        XCTAssertEqual(resized[2], .regular)
    }
}
