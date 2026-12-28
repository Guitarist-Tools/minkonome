package com.mgechev.minkonome.state

import android.content.Context
import com.mgechev.minkonome.audio.MetronomeScheduler
import com.mgechev.minkonome.model.AccentLevel
import com.mgechev.minkonome.model.AccentStyleConfig
import com.mgechev.minkonome.model.AppAppearance
import com.mgechev.minkonome.model.MetronomePreset
import com.mgechev.minkonome.model.PracticeStats
import com.mgechev.minkonome.model.PracticeTimerConfig
import com.mgechev.minkonome.model.Subdivision
import com.mgechev.minkonome.model.TimeSignature
import com.mgechev.minkonome.widget.MinkonomeWidgetUpdater
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class PersistedAppState(
    val bpm: Int = MetronomeScheduler.DEFAULT_BPM,
    val timeSignature: TimeSignature = TimeSignature(4, 4),
    val subdivision: Subdivision = Subdivision.QUARTER,
    val accents: List<AccentLevel> = listOf(
        AccentLevel.STRONG,
        AccentLevel.REGULAR,
        AccentLevel.REGULAR,
        AccentLevel.REGULAR,
    ),
    val styleConfig: AccentStyleConfig = AccentStyleConfig(),
    val practiceTimer: PracticeTimerConfig = PracticeTimerConfig(),
    val presets: List<MetronomePreset> = MetronomePreset.starterPresets,
    val stats: PracticeStats = PracticeStats(),
    val appearance: AppAppearance = AppAppearance.DARK,
    val isHapticsEnabled: Boolean = true,
    val isBeatHapticsEnabled: Boolean = false,
    val keepScreenAwake: Boolean = true,
    val activePresetId: String? = null,
)

/**
 * SharedPreferences-backed JSON store shared between the app and Home Screen widgets.
 */
class PersistenceStore(private val context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun load(): PersistedAppState {
        val raw = prefs.getString(STATE_KEY, null) ?: return PersistedAppState()
        return runCatching {
            json.decodeFromString(PersistedAppState.serializer(), raw)
        }.getOrDefault(PersistedAppState())
    }

    fun save(state: PersistedAppState, notifyWidgets: Boolean = true) {
        val encoded = json.encodeToString(PersistedAppState.serializer(), state)
        prefs.edit().putString(STATE_KEY, encoded).apply()
        if (notifyWidgets) {
            MinkonomeWidgetUpdater.requestUpdate(context)
        }
    }

    companion object {
        private const val PREFS_NAME = "minkonome_state_prefs"
        private const val STATE_KEY = "minkonome.app.state.v1"
    }
}
