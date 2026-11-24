package dungeonpulse.ca.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import dungeonpulse.ca.model.BiomeKind
import dungeonpulse.ca.pulse.audio.Mixer
import dungeonpulse.ca.pulse.audio.Song
import java.io.File

/**
 * Pulse [Song] controller driving audible looping procedural biome ambient audio via Android
 * [MediaPlayer] while remaining 100% testable in headless JVM unit tests.
 */
class BiomeAmbientTrack(
    val biome: BiomeKind,
    private val mixer: Mixer,
    private val onVolumeSynced: ((Float) -> Unit)? = null,
) : Song {
    private var mediaPlayer: MediaPlayer? = null

    override var volume: Float = 0.7f
        set(value) {
            field = value.coerceIn(0f, 1f)
            syncVolume()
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

    /** Synthesizes/caches this biome's seamless WAV loop and prepares an Android [MediaPlayer]. */
    fun loadIntoAndroid(context: Context) {
        if (isReleased) return
        val cacheDir = File(context.cacheDir, "dungeon_ambient").apply { mkdirs() }
        val file = File(cacheDir, "ambient_${biome.name.lowercase()}.wav")
        if (!file.exists() || file.length() < 1024L) {
            file.writeBytes(ProceduralWavSynth.synthesizeAmbientLoop(biome))
        }
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val player = MediaPlayer().apply {
            setAudioAttributes(attrs)
            setDataSource(file.absolutePath)
            isLooping = true
            prepare()
        }
        mediaPlayer = player
        syncVolume()
    }

    /** Re-applies the latest [Mixer.songLevel] gain to the underlying [MediaPlayer]. */
    fun syncVolume() {
        val gain = effectiveGain
        onVolumeSynced?.invoke(gain)
        runCatching { mediaPlayer?.setVolume(gain, gain) }
    }

    override fun play(loop: Boolean) {
        if (isReleased) return
        isLooping = loop
        isPlaying = true
        runCatching {
            mediaPlayer?.let { mp ->
                mp.isLooping = loop
                val gain = effectiveGain
                mp.setVolume(gain, gain)
                if (!mp.isPlaying) mp.start()
            }
        }
        onVolumeSynced?.invoke(effectiveGain)
    }

    override fun pause() {
        isPlaying = false
        runCatching {
            mediaPlayer?.let { mp -> if (mp.isPlaying) mp.pause() }
        }
        onVolumeSynced?.invoke(0f)
    }

    override fun stop() {
        isPlaying = false
        runCatching {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.pause()
                mp.seekTo(0)
            }
        }
        onVolumeSynced?.invoke(0f)
    }

    override fun release() {
        isPlaying = false
        isReleased = true
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}
