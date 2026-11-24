/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.android

import android.content.Context
import android.content.res.AssetFileDescriptor
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import dungeonpulse.ca.pulse.Disposable
import dungeonpulse.ca.pulse.audio.Mixer
import dungeonpulse.ca.pulse.audio.Sample
import dungeonpulse.ca.pulse.audio.Song

/**
 * Android [Sample] backed by [SoundPool].
 *
 * Do not construct this directly; load through [AndroidAudio.sample], then [play] / [stop].
 * Volume is `mixer.sampleLevel(volume)`.
 *
 * @param soundPool shared pool
 * @param soundId loaded sample id
 * @param mixer bus that supplies the final volume
 */
class AndroidSample(
    private val soundPool: SoundPool,
    private val soundId: Int,
    private val mixer: Mixer,
) : Sample {
    override var volume: Float = 1f
        set(value) {
            field = value.coerceIn(0f, 1f)
            applyStreamLevel()
        }

    private var streamId: Int = 0

    override fun play() {
        play(loop = false, rate = 1f)
    }

    /**
     * Starts playback.
     *
     * @param loop when true, the clip repeats until [stop]
     * @param rate SoundPool speed from 0.5 to 2
     */
    fun play(loop: Boolean, rate: Float) {
        val loops = if (loop) -1 else 0
        val speed = rate.coerceIn(0.5f, 2f)
        streamId = soundPool.play(
            soundId,
            mixer.sampleLevel(volume),
            mixer.sampleLevel(volume),
            1,
            loops,
            speed,
        )
    }

    /**
     * Changes the live stream speed without restarting the clip.
     *
     * @param rate SoundPool speed from 0.5 to 2
     */
    fun setPlaybackRate(rate: Float) {
        if (streamId != 0) soundPool.setRate(streamId, rate.coerceIn(0.5f, 2f))
    }

    /**
     * Starts a looping stream once SoundPool has finished loading, then keeps
     * the live rate and mixer level in sync. Safe to call every frame.
     *
     * @param rate SoundPool speed from 0.5 to 2
     */
    fun ensureLoop(rate: Float) {
        if (streamId != 0) {
            setPlaybackRate(rate)
            applyStreamLevel()
            return
        }
        play(loop = true, rate = rate)
    }

    override fun stop() {
        if (streamId != 0) soundPool.stop(streamId)
        streamId = 0
    }

    /** Writes the mixer level onto the active stream. */
    private fun applyStreamLevel() {
        if (streamId == 0) return
        val level = mixer.sampleLevel(volume)
        soundPool.setVolume(streamId, level, level)
    }

    override fun release() {
        stop()
        soundPool.unload(soundId)
    }
}

/**
 * Android [Song] backed by [MediaPlayer].
 *
 * Load through [AndroidAudio.song]. Call [play] with `loop = true` for background music.
 *
 * @param mediaPlayer prepared player
 * @param mixer bus that supplies the final volume
 */
class AndroidSong(
    private val mediaPlayer: MediaPlayer,
    private val mixer: Mixer,
) : Song {
    override var volume: Float = 1f
        set(value) {
            field = value.coerceIn(0f, 1f)
            applyVolume()
        }

    override val isPlaying: Boolean get() = mediaPlayer.isPlaying

    override fun play(loop: Boolean) {
        mediaPlayer.isLooping = loop
        applyVolume()
        mediaPlayer.start()
    }

    override fun pause() {
        if (mediaPlayer.isPlaying) mediaPlayer.pause()
    }

    override fun stop() {
        mediaPlayer.pause()
        mediaPlayer.seekTo(0)
    }

    override fun release() {
        mediaPlayer.release()
    }

    /** Writes the mixer level onto the player. */
    private fun applyVolume() {
        val level = mixer.songLevel(volume)
        mediaPlayer.setVolume(level, level)
    }
}

/**
 * Builds [AndroidSample] and [AndroidSong] instances from raw resource ids.
 *
 * Create one per activity (or keep it on [Pulse.assets]), load clips in [PulseActivity.onAssets],
 * and [Mixer.own] them so [Pulse.dispose] releases native players.
 *
 * Typical use:
 * ```
 * val audio = AndroidAudio(this, pulse.mixer)
 * val shot = pulse.mixer.own(audio.sample(R.raw.laser))
 * shot.play()
 * ```
 *
 * @param context Android context
 * @param mixer volume bus
 * @param maxStreams simultaneous sample voices
 */
class AndroidAudio(
    context: Context,
    private val mixer: Mixer,
    maxStreams: Int = 8,
) : Disposable {
    private val appContext = context.applicationContext
    private val pendingFds = HashMap<Int, AssetFileDescriptor>()
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(maxStreams)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
        .also { pool ->
            pool.setOnLoadCompleteListener { _, sampleId, _ ->
                synchronized(pendingFds) {
                    pendingFds.remove(sampleId)?.close()
                }
            }
        }

    /**
     * Loads a short effect from a raw resource.
     *
     * @param rawResId `R.raw` id
     */
    fun sample(rawResId: Int): AndroidSample {
        val soundId = soundPool.load(appContext, rawResId, 1)
        return AndroidSample(soundPool, soundId, mixer)
    }

    /**
     * Loads a short effect from an asset path such as `mfx/tiro.wav`.
     *
     * @param assetPath path under `assets/`
     */
    fun sampleFromAsset(assetPath: String): AndroidSample {
        val descriptor = appContext.assets.openFd(assetPath)
        val soundId = soundPool.load(descriptor, 1)
        synchronized(pendingFds) {
            pendingFds[soundId] = descriptor
        }
        return AndroidSample(soundPool, soundId, mixer)
    }

    /**
     * Loads a music track from a raw resource.
     *
     * @param rawResId `R.raw` id
     */
    fun song(rawResId: Int): AndroidSong {
        val player = MediaPlayer.create(appContext, rawResId)
            ?: error("Could not load song resource $rawResId")
        return AndroidSong(player, mixer)
    }

    /**
     * Loads a music track from an asset path such as `mfx/space_back.wav`.
     *
     * @param assetPath path under `assets/`
     */
    fun songFromAsset(assetPath: String): AndroidSong {
        val player = MediaPlayer()
        val descriptor = appContext.assets.openFd(assetPath)
        player.setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
        descriptor.close()
        player.prepare()
        return AndroidSong(player, mixer)
    }

    override fun dispose() {
        synchronized(pendingFds) {
            pendingFds.values.forEach { runCatching { it.close() } }
            pendingFds.clear()
        }
        soundPool.release()
    }
}
