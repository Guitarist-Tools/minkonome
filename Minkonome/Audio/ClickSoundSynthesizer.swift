import Foundation

/// Pure DSP synthesizer generating PCM click waveforms for every voice and accent tier.
public enum ClickSoundSynthesizer {
    public static let defaultSampleRate: Double = 48_000

    /// Renders a mono normalized PCM buffer for a given voice, accent tier, and volume.
    public static func renderClick(
        voice: SoundVoice,
        level: AccentLevel,
        volume: Double,
        sampleRate: Double = defaultSampleRate
    ) -> [Float] {
        guard level != .muted, volume > 0 else { return [] }
        let pitchScale = pitchMultiplier(for: level)
        let gain = Float(min(max(volume, 0), 1)) * level.baseGain
        let raw = synthesizeRawWave(voice: voice, pitchScale: pitchScale, sampleRate: sampleRate)
        return raw.map { max(-0.98, min(0.98, $0 * gain)) }
    }

    /// Renders a gentle two-tone chime played when a timed practice session finishes.
    public static func renderCompletionChime(sampleRate: Double = defaultSampleRate) -> [Float] {
        let count = Int(sampleRate * 0.45)
        let twoPi = 2.0 * Double.pi
        return (0..<count).map { index in
            let time = Double(index) / sampleRate
            let attack = min(1.0, time / 0.008)
            let decay = exp(-time * 7.5)
            let note1 = sin(twoPi * 880.0 * time)
            let note2 = time > 0.12 ? sin(twoPi * 1318.5 * (time - 0.12)) * exp(-(time - 0.12) * 8.0) : 0
            return Float((note1 * decay * 0.45 + note2 * 0.45) * attack)
        }
    }

    private static func pitchMultiplier(for level: AccentLevel) -> Double {
        switch level {
        case .strong: 1.38
        case .regular: 1.0
        case .soft: 0.78
        case .muted: 1.0
        }
    }

    private static func synthesizeRawWave(
        voice: SoundVoice,
        pitchScale: Double,
        sampleRate: Double
    ) -> [Float] {
        switch voice.category {
        case .classic:
            return synthesizeClassic(voice: voice, pitchScale: pitchScale, sampleRate: sampleRate)
        case .digital:
            return synthesizeDigital(voice: voice, pitchScale: pitchScale, sampleRate: sampleRate)
        case .drum:
            return synthesizeDrum(voice: voice, pitchScale: pitchScale, sampleRate: sampleRate)
        case .wood:
            return synthesizeWood(voice: voice, pitchScale: pitchScale, sampleRate: sampleRate)
        }
    }

    private static func synthesizeClassic(
        voice: SoundVoice,
        pitchScale: Double,
        sampleRate: Double
    ) -> [Float] {
        let params: (freq: Double, duration: Double, decay: Double, harmonic: Double) = switch voice {
        case .plainTick: (1180, 0.032, 130, 0.25)
        case .classicClick: (1480, 0.028, 155, 0.45)
        case .mechanical: (920, 0.042, 95, 0.65)
        default: (1760, 0.022, 185, 0.30)
        }
        return dampedResonator(
            frequency: params.freq * pitchScale,
            duration: params.duration,
            decayRate: params.decay,
            harmonicMix: params.harmonic,
            noiseAmount: voice == .mechanical ? 0.35 : 0.18,
            sampleRate: sampleRate
        )
    }

    private static func synthesizeDigital(
        voice: SoundVoice,
        pitchScale: Double,
        sampleRate: Double
    ) -> [Float] {
        let duration = voice == .subBass ? 0.065 : 0.030
        let count = Int(sampleRate * duration)
        let baseFreq: Double = switch voice {
        case .sineBlip: 1000
        case .squarePing: 880
        case .hiTechTick: 2200
        default: 150
        }
        let freq = baseFreq * pitchScale
        let twoPi = 2.0 * Double.pi
        return (0..<count).map { index in
            let t = Double(index) / sampleRate
            let env = min(1.0, t / 0.0008) * exp(-t * (voice == .subBass ? 52 : 120))
            let phase = twoPi * freq * t
            let sample: Double = switch voice {
            case .squarePing: sin(phase) >= 0 ? 0.65 : -0.65
            case .hiTechTick: sin(phase) * 0.6 + sin(phase * 1.5) * 0.4
            default: sin(phase)
            }
            return Float(sample * env * 0.9)
        }
    }

    private static func synthesizeDrum(
        voice: SoundVoice,
        pitchScale: Double,
        sampleRate: Double
    ) -> [Float] {
        let duration = voice == .cowbell ? 0.075 : 0.045
        let count = Int(sampleRate * duration)
        let twoPi = 2.0 * Double.pi
        var rngState: UInt64 = 0x5EED_CAFE_BABE
        return (0..<count).map { index in
            let t = Double(index) / sampleRate
            let env = min(1.0, t / 0.0005)
            let noise = nextNoiseSample(&rngState)
            let sample: Double
            switch voice {
            case .hiHat:
                let metallic = sin(twoPi * 5400 * pitchScale * t) + sin(twoPi * 7100 * t)
                sample = (noise * 0.7 + metallic * 0.2) * exp(-t * 140)
            case .cowbell:
                let f1 = 560 * pitchScale
                let f2 = 845 * pitchScale
                sample = (sin(twoPi * f1 * t) * 0.6 + sin(twoPi * f2 * t) * 0.4) * exp(-t * 48)
            case .sidestick:
                let body = sin(twoPi * 440 * pitchScale * t) * exp(-t * 110)
                let snap = noise * exp(-t * 280) * 0.55
                sample = body * 0.7 + snap
            default:
                let body = sin(twoPi * 360 * pitchScale * t) * exp(-t * 85)
                let rim = sin(twoPi * 1620 * pitchScale * t) * exp(-t * 160) * 0.5
                sample = (body + rim + noise * exp(-t * 210) * 0.45) * 0.65
            }
            return Float(sample * env)
        }
    }

    private static func synthesizeWood(
        voice: SoundVoice,
        pitchScale: Double,
        sampleRate: Double
    ) -> [Float] {
        let params: (freq: Double, duration: Double, decay: Double, overtoneRatio: Double) = switch voice {
        case .woodblock: (780, 0.045, 92, 2.38)
        case .clave: (2150, 0.032, 135, 1.52)
        case .marimba: (523.25, 0.085, 38, 4.0)
        default: (640, 0.055, 72, 2.12)
        }
        let count = Int(sampleRate * params.duration)
        let twoPi = 2.0 * Double.pi
        let f0 = params.freq * pitchScale
        let f1 = f0 * params.overtoneRatio
        var rngState: UInt64 = 0x1234_5678_9ABC
        return (0..<count).map { index in
            let t = Double(index) / sampleRate
            let attack = min(1.0, t / 0.0006)
            let primary = sin(twoPi * f0 * t) * exp(-t * params.decay)
            let overtone = sin(twoPi * f1 * t) * exp(-t * params.decay * 1.9) * 0.35
            let knock = nextNoiseSample(&rngState) * exp(-t * 420) * 0.22
            return Float((primary + overtone + knock) * attack * 0.85)
        }
    }

    private static func dampedResonator(
        frequency: Double,
        duration: Double,
        decayRate: Double,
        harmonicMix: Double,
        noiseAmount: Double,
        sampleRate: Double
    ) -> [Float] {
        let count = Int(sampleRate * duration)
        let twoPi = 2.0 * Double.pi
        var rngState: UInt64 = 0x9E37_79B9_7F4A
        return (0..<count).map { index in
            let t = Double(index) / sampleRate
            let attack = min(1.0, t / 0.0005)
            let env = exp(-t * decayRate)
            let fundamental = sin(twoPi * frequency * t)
            let harmonic = sin(twoPi * frequency * 2.02 * t) * harmonicMix
            let transient = nextNoiseSample(&rngState) * exp(-t * 360) * noiseAmount
            return Float(((fundamental + harmonic) * env * 0.72 + transient) * attack)
        }
    }

    private static func nextNoiseSample(_ state: inout UInt64) -> Double {
        state = state &* 6_364_136_223_846_793_005 &+ 1_442_695_040_888_963_407
        let normalized = Double((state >> 33) & 0x7FFF_FFFF) / Double(0x7FFF_FFFF)
        return normalized * 2.0 - 1.0
    }
}
