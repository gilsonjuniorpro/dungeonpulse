/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.audio

import dungeonpulse.ca.pulse.Disposable

/**
 * A short sound effect. Play it for lasers, explosions, and UI clicks.
 *
 * Load an [dungeonpulse.ca.pulse.android.AndroidSample] (or a test stub), then call [play].
 * Final loudness is [Mixer.sampleLevel] times [volume].
 */
interface Sample : Disposable {
    /** Local volume from 0 to 1, multiplied by the mixer. */
    var volume: Float

    /** Starts playback from the beginning. */
    fun play()

    /** Stops playback immediately. */
    fun stop()

    /** Releases native resources. */
    fun release()

    override fun dispose() = release()
}

/**
 * A looping or long-form music track.
 *
 * Load an [dungeonpulse.ca.pulse.android.AndroidSong], then [play] / [pause] / [stop].
 * Final loudness is [Mixer.songLevel] times [volume].
 */
interface Song : Disposable {
    /** Local volume from 0 to 1, multiplied by the mixer. */
    var volume: Float

    /** True while the track is currently playing. */
    val isPlaying: Boolean

    /**
     * Starts playback.
     *
     * @param loop when true, the track restarts at the end
     */
    fun play(loop: Boolean = true)

    /** Pauses without rewinding. */
    fun pause()

    /** Stops and rewinds. */
    fun stop()

    /** Releases native resources. */
    fun release()

    override fun dispose() = release()
}

/**
 * Master bus for samples and songs.
 *
 * Final sample level is `master * sound * local`.
 * Final song level is `master * music * local`.
 * Register clips with [own] so [dispose] releases them. Mute with [mute] / [unmute].
 *
 * Typical use:
 * ```
 * pulse.mixer.master = 0.8f
 * pulse.mixer.music = 0.5f
 * pulse.mixer.own(theme).play(loop = true)
 * ```
 */
class Mixer : Disposable {
    private val owned = mutableListOf<Disposable>()

    /** Global volume from 0 to 1. */
    var master: Float = 1f
        set(value) {
            field = value.coerceIn(0f, 1f)
        }

    /** Sound-effect bus from 0 to 1. */
    var sound: Float = 1f
        set(value) {
            field = value.coerceIn(0f, 1f)
        }

    /** Music bus from 0 to 1. */
    var music: Float = 1f
        set(value) {
            field = value.coerceIn(0f, 1f)
        }

    /**
     * Combined volume for a sound effect.
     *
     * @param local per-clip volume
     */
    fun sampleLevel(local: Float = 1f): Float = master * sound * local.coerceIn(0f, 1f)

    /**
     * Combined volume for a music track.
     *
     * @param local per-track volume
     */
    fun songLevel(local: Float = 1f): Float = master * music * local.coerceIn(0f, 1f)

    /** Sets [master] to 0. */
    fun mute() {
        master = 0f
    }

    /** Restores [master] to 1 if it was muted. */
    fun unmute() {
        if (master == 0f) master = 1f
    }

    /**
     * Tracks [resource] so [dispose] can release it.
     *
     * @param resource sample, song, or other disposable
     * @return [resource]
     */
    fun <T : Disposable> own(resource: T): T {
        owned += resource
        return resource
    }

    override fun dispose() {
        for (resource in owned) {
            resource.dispose()
        }
        owned.clear()
    }
}
