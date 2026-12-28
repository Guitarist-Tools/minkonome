import ActivityKit
import Foundation

/// Live Activity attributes displayed on the Lock Screen and Dynamic Island during playback.
public struct PracticeActivityAttributes: ActivityAttributes {
    public struct ContentState: Codable, Hashable, Sendable {
        public let bpm: Int
        public let timeSignatureLabel: String
        public let isPlaying: Bool
        public let elapsedSeconds: Int
        public let remainingSeconds: Int?
        public let currentBeat: Int
        public let beatsPerBar: Int

        public init(
            bpm: Int,
            timeSignatureLabel: String,
            isPlaying: Bool,
            elapsedSeconds: Int,
            remainingSeconds: Int?,
            currentBeat: Int,
            beatsPerBar: Int
        ) {
            self.bpm = bpm
            self.timeSignatureLabel = timeSignatureLabel
            self.isPlaying = isPlaying
            self.elapsedSeconds = elapsedSeconds
            self.remainingSeconds = remainingSeconds
            self.currentBeat = currentBeat
            self.beatsPerBar = beatsPerBar
        }
    }

    public let sessionName: String

    public init(sessionName: String) {
        self.sessionName = sessionName
    }
}
