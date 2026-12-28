package com.mgechev.minkonome.audio

import com.mgechev.minkonome.model.AccentLevel
import com.mgechev.minkonome.model.SoundVoice
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ClickSoundSynthesizerTest {
    @Test
    fun everyVoiceSynthesizesNormalizedAudioForAudibleTiers() {
        SoundVoice.entries.forEach { voice ->
            AccentLevel.editableTiers.forEach { level ->
                val samples = ClickSoundSynthesizer.renderClick(voice, level, 1.0f, 48_000)
                assertTrue("Expected non-empty buffer for $voice/$level", samples.isNotEmpty())
                val peak = samples.maxOf { abs(it) }
                assertTrue("Expected audible energy for $voice/$level", peak > 0.05f)
                assertTrue("Expected bounded peak for $voice/$level", peak <= 0.99f)
            }
        }
    }

    @Test
    fun mutedLevelProducesEmptyBuffer() {
        val samples = ClickSoundSynthesizer.renderClick(SoundVoice.PLAIN_TICK, AccentLevel.MUTED, 1.0f)
        assertTrue(samples.isEmpty())
    }

    @Test
    fun completionChimeIsAudibleAndBounded() {
        val chime = ClickSoundSynthesizer.renderCompletionChime(48_000)
        assertTrue(chime.isNotEmpty())
        val peak = chime.maxOf { abs(it) }
        assertTrue(peak > 0.1f && peak <= 0.99f)
    }
}
