package com.mgechev.minkonome.ui.theme

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.mgechev.minkonome.model.AccentLevel

/**
 * Tactile haptic helper using modern VibrationEffect primitives gated by user preferences.
 */
class HapticsFeedback(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun selectionTick(enabled: Boolean) {
        if (!enabled) return
        vibrate(durationMs = 10L, amplitude = 90)
    }

    fun lightTap(enabled: Boolean) {
        if (!enabled) return
        vibrate(durationMs = 16L, amplitude = 135)
    }

    fun mediumTap(enabled: Boolean) {
        if (!enabled) return
        vibrate(durationMs = 24L, amplitude = 200)
    }

    fun beatPulse(level: AccentLevel, enabled: Boolean) {
        if (!enabled || level == AccentLevel.MUTED) return
        when (level) {
            AccentLevel.STRONG -> vibrate(durationMs = 26L, amplitude = 220)
            AccentLevel.REGULAR -> vibrate(durationMs = 15L, amplitude = 130)
            AccentLevel.SOFT -> vibrate(durationMs = 9L, amplitude = 70)
            AccentLevel.MUTED -> Unit
        }
    }

    fun sessionCompleted(enabled: Boolean) {
        if (!enabled) return
        val instance = vibrator ?: return
        if (!instance.hasVibrator()) return
        runCatching {
            val effect = VibrationEffect.createWaveform(longArrayOf(0, 35, 70, 55), intArrayOf(0, 180, 0, 230), -1)
            instance.vibrate(effect)
        }
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        val instance = vibrator ?: return
        if (!instance.hasVibrator()) return
        runCatching {
            instance.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
        }
    }
}
