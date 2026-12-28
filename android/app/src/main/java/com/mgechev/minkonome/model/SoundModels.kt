package com.mgechev.minkonome.model

import kotlinx.serialization.Serializable

/**
 * Timbre families available in the Accents sound picker.
 */
@Serializable
enum class SoundCategory(val displayName: String) {
    CLASSIC("Classic"),
    DIGITAL("Digital"),
    DRUM("Drum"),
    WOOD("Wood"),
    ;

    fun voices(): List<SoundVoice> = SoundVoice.entries.filter { it.category == this }
}

/**
 * Sixteen synthesized click voices grouped by category.
 */
@Serializable
enum class SoundVoice(val category: SoundCategory, val displayName: String) {
    PLAIN_TICK(SoundCategory.CLASSIC, "Plain tick"),
    CLASSIC_CLICK(SoundCategory.CLASSIC, "Classic click"),
    MECHANICAL(SoundCategory.CLASSIC, "Mechanical"),
    CRISP_PULSE(SoundCategory.CLASSIC, "Crisp pulse"),

    SINE_BLIP(SoundCategory.DIGITAL, "Sine blip"),
    SQUARE_PING(SoundCategory.DIGITAL, "Square ping"),
    HI_TECH_TICK(SoundCategory.DIGITAL, "Hi-tech tick"),
    SUB_BASS(SoundCategory.DIGITAL, "Sub bass"),

    RIMSHOT(SoundCategory.DRUM, "Rimshot"),
    SIDESTICK(SoundCategory.DRUM, "Sidestick"),
    HI_HAT(SoundCategory.DRUM, "Hi-hat"),
    COWBELL(SoundCategory.DRUM, "Cowbell"),

    WOODBLOCK(SoundCategory.WOOD, "Woodblock"),
    CLAVE(SoundCategory.WOOD, "Clave"),
    MARIMBA(SoundCategory.WOOD, "Marimba"),
    TEMPLE_BLOCK(SoundCategory.WOOD, "Temple block"),
}

/**
 * Visual and audio styling for one audible accent tier.
 */
@Serializable
data class AccentTierStyle(
    val color: AccentColorToken,
    val volume: Float,
    val voice: SoundVoice,
) {
    fun withClampedVolume(newVolume: Float): AccentTierStyle =
        copy(volume = newVolume.coerceIn(0f, 1f))
}

/**
 * Complete per-tier styling map for strong, regular, and soft/subdivision beats.
 */
@Serializable
data class AccentStyleConfig(
    val strong: AccentTierStyle = AccentTierStyle(AccentColorToken.WHITE, 1.0f, SoundVoice.PLAIN_TICK),
    val regular: AccentTierStyle = AccentTierStyle(AccentColorToken.WHITE, 0.85f, SoundVoice.PLAIN_TICK),
    val soft: AccentTierStyle = AccentTierStyle(AccentColorToken.AMBER, 0.60f, SoundVoice.CLASSIC_CLICK),
) {
    fun styleFor(level: AccentLevel): AccentTierStyle = when (level) {
        AccentLevel.STRONG -> strong
        AccentLevel.REGULAR -> regular
        AccentLevel.SOFT, AccentLevel.MUTED -> soft
    }

    fun updating(level: AccentLevel, transform: (AccentTierStyle) -> AccentTierStyle): AccentStyleConfig =
        when (level) {
            AccentLevel.STRONG -> copy(strong = transform(strong))
            AccentLevel.REGULAR -> copy(regular = transform(regular))
            AccentLevel.SOFT, AccentLevel.MUTED -> copy(soft = transform(soft))
        }
}
