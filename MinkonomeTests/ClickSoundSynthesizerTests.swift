import XCTest
@testable import Minkonome

final class ClickSoundSynthesizerTests: XCTestCase {
    func testEveryVoiceSynthesizesValidNormalizedAudioForAudibleLevels() {
        for voice in SoundVoice.allCases {
            for level in AccentLevel.editableTiers {
                let samples = ClickSoundSynthesizer.renderClick(
                    voice: voice,
                    level: level,
                    volume: 1.0,
                    sampleRate: 48_000
                )
                XCTAssertFalse(samples.isEmpty, "Expected non-empty waveform for \(voice) / \(level)")
                let peak = samples.map { abs($0) }.max() ?? 0
                XCTAssertGreaterThan(peak, 0.05, "Expected audible energy for \(voice) / \(level)")
                XCTAssertLessThanOrEqual(peak, 0.99, "Waveform should not clip for \(voice) / \(level)")
            }
        }
    }

    func testMutedLevelProducesEmptyBuffer() {
        let samples = ClickSoundSynthesizer.renderClick(voice: .plainTick, level: .muted, volume: 1.0)
        XCTAssertTrue(samples.isEmpty)
    }

    func testCompletionChimeIsNonEmptyAndBounded() {
        let chime = ClickSoundSynthesizer.renderCompletionChime(sampleRate: 48_000)
        XCTAssertFalse(chime.isEmpty)
        let peak = chime.map { abs($0) }.max() ?? 0
        XCTAssertGreaterThan(peak, 0.1)
        XCTAssertLessThanOrEqual(peak, 0.99)
    }
}
