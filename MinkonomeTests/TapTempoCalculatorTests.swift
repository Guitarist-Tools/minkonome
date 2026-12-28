import XCTest
@testable import Minkonome

final class TapTempoCalculatorTests: XCTestCase {
    func testSingleTapReturnsNilBPM() {
        let calc = TapTempoCalculator()
        let result = calc.recordingTap(at: 10.0)
        XCTAssertNil(result.bpm)
    }

    func testSteadyHalfSecondTapsReturn120BPM() {
        var calc = TapTempoCalculator()
        var latestBPM: Int?
        for tapIndex in 0..<4 {
            let res = calc.recordingTap(at: 1.0 + Double(tapIndex) * 0.5)
            calc = res.calculator
            latestBPM = res.bpm
        }
        XCTAssertEqual(latestBPM, 120)
    }

    func testInactivityGapResetsTapHistory() {
        var calc = TapTempoCalculator()
        calc = calc.recordingTap(at: 1.0).calculator
        let beforeGap = calc.recordingTap(at: 1.5)
        XCTAssertEqual(beforeGap.bpm, 120)

        let afterGap = beforeGap.calculator.recordingTap(at: 5.0)
        XCTAssertNil(afterGap.bpm)

        let resumed = afterGap.calculator.recordingTap(at: 5.6)
        XCTAssertEqual(resumed.bpm, 100)
    }
}
