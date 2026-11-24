package dungeonpulse.ca.audio

import dungeonpulse.ca.model.BiomeKind
import dungeonpulse.ca.pulse.audio.Mixer
import dungeonpulse.ca.pulse.audio.Song

/**
 * Pulse [Song] controller tracking active biome ambient music bus state and pause/resume lifecycle.
 */
class BiomeAmbientTrack(
    val biome: BiomeKind,
    private val mixer: Mixer,
) : Song {
    override var volume: Float = 0.7f
        set(value) {
            field = value.coerceIn(0f, 1f)
        }

    override var isPlaying: Boolean = false
        private set

    var isLooping: Boolean = true
        private set

    var isReleased: Boolean = false
        private set

    /** Effective ambient gain combining Pulse [Mixer.master], [Mixer.music], and local [volume]. */
    val effectiveGain: Float
        get() = if (isPlaying && !isReleased) mixer.songLevel(volume) else 0f

    /** Base drone frequency in Hz characterizing this biome's subterranean atmosphere. */
    val baseDroneHz: Float
        get() = when (biome) {
            BiomeKind.Crypt -> 65.4f
            BiomeKind.Fungal -> 73.4f
            BiomeKind.Forge -> 55.0f
            BiomeKind.IceCatacombs -> 82.4f
            BiomeKind.VoidVault -> 49.0f
        }

    override fun play(loop: Boolean) {
        if (isReleased) return
        isLooping = loop
        isPlaying = true
    }

    override fun pause() {
        isPlaying = false
    }

    override fun stop() {
        isPlaying = false
    }

    override fun release() {
        isPlaying = false
        isReleased = true
    }
}
