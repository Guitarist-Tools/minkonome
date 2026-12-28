package com.mgechev.minkonome.audio

import com.mgechev.minkonome.model.AccentLevel
import com.mgechev.minkonome.model.SoundCategory
import com.mgechev.minkonome.model.SoundVoice
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Pure DSP synthesizer generating normalized mono PCM click waveforms for every voice and accent tier.
 */
object ClickSoundSynthesizer {
    const val DEFAULT_SAMPLE_RATE = 48_000

    fun renderClick(
        voice: SoundVoice,
        level: AccentLevel,
        volume: Float,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
    ): FloatArray {
        if (level == AccentLevel.MUTED || volume <= 0f) return FloatArray(0)
        val pitchScale = pitchMultiplier(level)
        val gain = volume.coerceIn(0f, 1f) * level.baseGain
        val raw = synthesizeRawWave(voice, pitchScale, sampleRate.toDouble())
        return FloatArray(raw.size) { index ->
            (raw[index] * gain).coerceIn(-0.98f, 0.98f)
        }
    }

    fun renderCompletionChime(sampleRate: Int = DEFAULT_SAMPLE_RATE): FloatArray {
        val rate = sampleRate.toDouble()
        val count = (rate * 0.45).toInt()
        val twoPi = 2.0 * PI
        return FloatArray(count) { index ->
            val time = index / rate
            val attack = min(1.0, time / 0.008)
            val decay = exp(-time * 7.5)
            val note1 = sin(twoPi * 880.0 * time)
            val note2 = if (time > 0.12) {
                sin(twoPi * 1318.5 * (time - 0.12)) * exp(-(time - 0.12) * 8.0)
            } else {
                0.0
            }
            ((note1 * decay * 0.45 + note2 * 0.45) * attack).toFloat()
        }
    }

    private fun pitchMultiplier(level: AccentLevel): Double = when (level) {
        AccentLevel.STRONG -> 1.38
        AccentLevel.REGULAR -> 1.0
        AccentLevel.SOFT -> 0.78
        AccentLevel.MUTED -> 1.0
    }

    private fun synthesizeRawWave(
        voice: SoundVoice,
        pitchScale: Double,
        sampleRate: Double,
    ): FloatArray = when (voice.category) {
        SoundCategory.CLASSIC -> synthesizeClassic(voice, pitchScale, sampleRate)
        SoundCategory.DIGITAL -> synthesizeDigital(voice, pitchScale, sampleRate)
        SoundCategory.DRUM -> synthesizeDrum(voice, pitchScale, sampleRate)
        SoundCategory.WOOD -> synthesizeWood(voice, pitchScale, sampleRate)
    }

    private fun synthesizeClassic(voice: SoundVoice, pitchScale: Double, sampleRate: Double): FloatArray {
        val freq: Double
        val duration: Double
        val decay: Double
        val harmonic: Double
        when (voice) {
            SoundVoice.PLAIN_TICK -> { freq = 1180.0; duration = 0.032; decay = 130.0; harmonic = 0.25 }
            SoundVoice.CLASSIC_CLICK -> { freq = 1480.0; duration = 0.028; decay = 155.0; harmonic = 0.45 }
            SoundVoice.MECHANICAL -> { freq = 920.0; duration = 0.042; decay = 95.0; harmonic = 0.65 }
            else -> { freq = 1760.0; duration = 0.022; decay = 185.0; harmonic = 0.30 }
        }
        return dampedResonator(
            frequency = freq * pitchScale,
            duration = duration,
            decayRate = decay,
            harmonicMix = harmonic,
            noiseAmount = if (voice == SoundVoice.MECHANICAL) 0.35 else 0.18,
            sampleRate = sampleRate,
        )
    }

    private fun synthesizeDigital(voice: SoundVoice, pitchScale: Double, sampleRate: Double): FloatArray {
        val duration = if (voice == SoundVoice.SUB_BASS) 0.065 else 0.030
        val count = (sampleRate * duration).toInt()
        val baseFreq = when (voice) {
            SoundVoice.SINE_BLIP -> 1000.0
            SoundVoice.SQUARE_PING -> 880.0
            SoundVoice.HI_TECH_TICK -> 2200.0
            else -> 150.0
        }
        val freq = baseFreq * pitchScale
        val decay = if (voice == SoundVoice.SUB_BASS) 52.0 else 120.0
        val twoPi = 2.0 * PI
        return FloatArray(count) { index ->
            val t = index / sampleRate
            val env = min(1.0, t / 0.0008) * exp(-t * decay)
            val phase = twoPi * freq * t
            val sample = when (voice) {
                SoundVoice.SQUARE_PING -> if (sin(phase) >= 0.0) 0.65 else -0.65
                SoundVoice.HI_TECH_TICK -> sin(phase) * 0.6 + sin(phase * 1.5) * 0.4
                else -> sin(phase)
            }
            (sample * env * 0.9).toFloat()
        }
    }

    private fun synthesizeDrum(voice: SoundVoice, pitchScale: Double, sampleRate: Double): FloatArray {
        val duration = if (voice == SoundVoice.COWBELL) 0.075 else 0.045
        val count = (sampleRate * duration).toInt()
        val twoPi = 2.0 * PI
        val rng = DeterministicNoise(0x5EED_CAFE_BABEL)
        return FloatArray(count) { index ->
            val t = index / sampleRate
            val env = min(1.0, t / 0.0005)
            val noise = rng.next()
            val sample = when (voice) {
                SoundVoice.HI_HAT -> {
                    val metallic = sin(twoPi * 5400.0 * pitchScale * t) + sin(twoPi * 7100.0 * t)
                    (noise * 0.7 + metallic * 0.2) * exp(-t * 140.0)
                }
                SoundVoice.COWBELL -> {
                    val f1 = 560.0 * pitchScale
                    val f2 = 845.0 * pitchScale
                    (sin(twoPi * f1 * t) * 0.6 + sin(twoPi * f2 * t) * 0.4) * exp(-t * 48.0)
                }
                SoundVoice.SIDESTICK -> {
                    val body = sin(twoPi * 440.0 * pitchScale * t) * exp(-t * 110.0)
                    val snap = noise * exp(-t * 280.0) * 0.55
                    body * 0.7 + snap
                }
                else -> {
                    val body = sin(twoPi * 360.0 * pitchScale * t) * exp(-t * 85.0)
                    val rim = sin(twoPi * 1620.0 * pitchScale * t) * exp(-t * 160.0) * 0.5
                    (body + rim + noise * exp(-t * 210.0) * 0.45) * 0.65
                }
            }
            (sample * env).toFloat()
        }
    }

    private fun synthesizeWood(voice: SoundVoice, pitchScale: Double, sampleRate: Double): FloatArray {
        val freq: Double
        val duration: Double
        val decay: Double
        val overtoneRatio: Double
        when (voice) {
            SoundVoice.WOODBLOCK -> { freq = 780.0; duration = 0.045; decay = 92.0; overtoneRatio = 2.38 }
            SoundVoice.CLAVE -> { freq = 2150.0; duration = 0.032; decay = 135.0; overtoneRatio = 1.52 }
            SoundVoice.MARIMBA -> { freq = 523.25; duration = 0.085; decay = 38.0; overtoneRatio = 4.0 }
            else -> { freq = 640.0; duration = 0.055; decay = 72.0; overtoneRatio = 2.12 }
        }
        val count = (sampleRate * duration).toInt()
        val twoPi = 2.0 * PI
        val f0 = freq * pitchScale
        val f1 = f0 * overtoneRatio
        val rng = DeterministicNoise(0x1234_5678_9ABCL)
        return FloatArray(count) { index ->
            val t = index / sampleRate
            val attack = min(1.0, t / 0.0006)
            val primary = sin(twoPi * f0 * t) * exp(-t * decay)
            val overtone = sin(twoPi * f1 * t) * exp(-t * decay * 1.9) * 0.35
            val knock = rng.next() * exp(-t * 420.0) * 0.22
            ((primary + overtone + knock) * attack * 0.85).toFloat()
        }
    }

    private fun dampedResonator(
        frequency: Double,
        duration: Double,
        decayRate: Double,
        harmonicMix: Double,
        noiseAmount: Double,
        sampleRate: Double,
    ): FloatArray {
        val count = (sampleRate * duration).toInt()
        val twoPi = 2.0 * PI
        val rng = DeterministicNoise(0x9E37_79B9_7F4AL)
        return FloatArray(count) { index ->
            val t = index / sampleRate
            val attack = min(1.0, t / 0.0005)
            val env = exp(-t * decayRate)
            val fundamental = sin(twoPi * frequency * t)
            val harmonic = sin(twoPi * frequency * 2.02 * t) * harmonicMix
            val transient = rng.next() * exp(-t * 360.0) * noiseAmount
            (((fundamental + harmonic) * env * 0.72 + transient) * attack).toFloat()
        }
    }

    private class DeterministicNoise(private var state: Long) {
        fun next(): Double {
            state = state * 6_364_136_223_846_793_005L + 1_442_695_040_888_963_407L
            val normalized = ((state ushr 33) and 0x7FFF_FFFFL).toDouble() / 0x7FFF_FFFFL.toDouble()
            return normalized * 2.0 - 1.0
        }
    }
}
