package dungeonpulse.ca.util

import android.content.Context
import android.content.SharedPreferences

/** Immutable snapshot of user audio, HUD, and locale preferences. */
data class DungeonSettings(
    val masterVolume: Float = 0.85f,
    val sfxVolume: Float = 0.90f,
    val musicVolume: Float = 0.65f,
    val hapticsEnabled: Boolean = true,
    val showMinimap: Boolean = true,
    val localeTag: String = "system",
)

/** SharedPreferences-backed persistence for [DungeonSettings]. */
class SettingsStore(
    private val prefs: SharedPreferences,
) {
    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
    )

    fun read(): DungeonSettings = DungeonSettings(
        masterVolume = prefs.getFloat(KEY_MASTER, 0.85f).coerceIn(0f, 1f),
        sfxVolume = prefs.getFloat(KEY_SFX, 0.90f).coerceIn(0f, 1f),
        musicVolume = prefs.getFloat(KEY_MUSIC, 0.65f).coerceIn(0f, 1f),
        hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
        showMinimap = prefs.getBoolean(KEY_MINIMAP, true),
        localeTag = prefs.getString(KEY_LOCALE, "system") ?: "system",
    )

    fun save(settings: DungeonSettings) {
        prefs.edit()
            .putFloat(KEY_MASTER, settings.masterVolume.coerceIn(0f, 1f))
            .putFloat(KEY_SFX, settings.sfxVolume.coerceIn(0f, 1f))
            .putFloat(KEY_MUSIC, settings.musicVolume.coerceIn(0f, 1f))
            .putBoolean(KEY_HAPTICS, settings.hapticsEnabled)
            .putBoolean(KEY_MINIMAP, settings.showMinimap)
            .putString(KEY_LOCALE, settings.localeTag)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "dungeon_pulse_settings"
        private const val KEY_MASTER = "master_volume"
        private const val KEY_SFX = "sfx_volume"
        private const val KEY_MUSIC = "music_volume"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_MINIMAP = "show_minimap"
        private const val KEY_LOCALE = "locale_tag"
    }
}
