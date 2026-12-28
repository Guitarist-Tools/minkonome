import XCTest
@testable import Minkonome

final class MetronomeSchedulerTests: XCTestCase {
    func testClampsBPMToMusicalBounds() {
        XCTAssertEqual(MetronomeScheduler.clampedBPM(5), MetronomeScheduler.minBPM)
        XCTAssertEqual(MetronomeScheduler.clampedBPM(500), MetronomeScheduler.maxBPM)
        XCTAssertEqual(MetronomeScheduler.clampedBPM(128), 128)
    }

    func testSamplesPerStepMatchesExpectedSubdivisionInterval() {
        let rate = 48_000.0
        XCTAssertEqual(
            MetronomeScheduler.samplesPerStep(bpm: 120, subdivision: .quarter, sampleRate: rate),
            24_000.0,
            accuracy: 0.001
        )
        XCTAssertEqual(
            MetronomeScheduler.samplesPerStep(bpm: 120, subdivision: .eighth, sampleRate: rate),
            12_000.0,
            accuracy: 0.001
        )
        XCTAssertEqual(
            MetronomeScheduler.samplesPerStep(bpm: 120, subdivision: .triplet, sampleRate: rate),
            8_000.0,
            accuracy: 0.001
        )
        XCTAssertEqual(
            MetronomeScheduler.samplesPerStep(bpm: 120, subdivision: .sixteenth, sampleRate: rate),
            6_000.0,
            accuracy: 0.001
        )
    }

    func testAccentResolutionRespectsSubdivisionRestsAndMainBeatAccents() {
        let accents: [AccentLevel] = [.strong, .regular, .muted, .soft]

        XCTAssertEqual(
            MetronomeScheduler.accentLevel(beatIndex: 0, subStepIndex: 0, accents: accents, subdivision: .eighth),
            .strong
        )
        XCTAssertEqual(
            MetronomeScheduler.accentLevel(beatIndex: 0, subStepIndex: 1, accents: accents, subdivision: .eighth),
            .soft
        )
        XCTAssertEqual(
            MetronomeScheduler.accentLevel(beatIndex: 0, subStepIndex: 1, accents: accents, subdivision: .swingTriplet),
            .muted
        )
        XCTAssertEqual(
            MetronomeScheduler.accentLevel(beatIndex: 0, subStepIndex: 2, accents: accents, subdivision: .swingTriplet),
            .soft
        )
        XCTAssertEqual(
            MetronomeScheduler.accentLevel(beatIndex: 2, subStepIndex: 0, accents: accents, subdivision: .quarter),
            .muted
        )
    }

    func testNextPositionWrapsSubstepsBeatsAndBarsCorrectly() {
        let step1 = MetronomeScheduler.nextPosition(barIndex: 0, beatIndex: 0, subStepIndex: 0, beatsPerBar: 3, subdivision: .eighth)
        XCTAssertEqual(step1.barIndex, 0)
        XCTAssertEqual(step1.beatIndex, 0)
        XCTAssertEqual(step1.subStepIndex, 1)

        let step2 = MetronomeScheduler.nextPosition(barIndex: 0, beatIndex: 2, subStepIndex: 1, beatsPerBar: 3, subdivision: .eighth)
        XCTAssertEqual(step2.barIndex, 1)
        XCTAssertEqual(step2.beatIndex, 0)
        XCTAssertEqual(step2.subStepIndex, 0)
    }
}
