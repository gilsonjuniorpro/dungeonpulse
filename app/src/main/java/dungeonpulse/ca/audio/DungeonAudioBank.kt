package dungeonpulse.ca.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import dungeonpulse.ca.pulse.Disposable
import dungeonpulse.ca.pulse.audio.Mixer
import dungeonpulse.ca.util.DungeonSettings
import java.io.File

/** Lightweight playback sink consumed by the 60 Hz gameplay loop. */
interface AudioSink : Disposable {
    fun play(cue: DungeonSfx, gain: Float = 1f)
    fun applySettings(settings: DungeonSettings)
    fun setMuted(muted: Boolean)
    val isMuted: Boolean
}

/** No-op [AudioSink] used in headless JVM simulation tests. */
class SilentAudioSink : AudioSink {
    val played: MutableList<DungeonSfx> = ArrayList()
    override var isMuted: Boolean = false
        private set

    override fun play(cue: DungeonSfx, gain: Float) {
        if (!isMuted) played += cue
    }

    override fun applySettings(settings: DungeonSettings) = Unit

    override fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    override fun dispose() = Unit
}

/**
 * Runtime SFX bank bridging [ProceduralWavSynth], Android [SoundPool], and Pulse [Mixer].
 */
class DungeonAudioBank(
    private val mixer: Mixer,
    private val backendPlay: ((DungeonSfx, Float) -> Unit)? = null,
) : AudioSink {
    private var soundPool: SoundPool? = null
    private val soundIds = HashMap<DungeonSfx, Int>()
    private var savedMaster: Float = 0.85f
    override var isMuted: Boolean = false
        private set

    /** Loads all procedural WAV cues into Android [SoundPool] via app cache files. */
    fun loadIntoAndroid(context: Context) {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val pool = SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(attrs)
            .build()
        val cacheDir = File(context.cacheDir, "dungeon_sfx").apply { mkdirs() }
        for (cue in DungeonSfx.entries) {
            val file = File(cacheDir, "${cue.name.lowercase()}.wav")
            if (!file.exists() || file.length() < 48L) {
                file.writeBytes(ProceduralWavSynth.synthesizeWav(cue))
            }
            soundIds[cue] = pool.load(file.absolutePath, 1)
        }
        soundPool = pool
        mixer.own(this)
    }

    override fun applySettings(settings: DungeonSettings) {
        savedMaster = settings.masterVolume.coerceIn(0f, 1f)
        mixer.master = if (isMuted) 0f else savedMaster
        mixer.sound = settings.sfxVolume.coerceIn(0f, 1f)
        mixer.music = settings.musicVolume.coerceIn(0f, 1f)
    }

    override fun setMuted(muted: Boolean) {
        isMuted = muted
        if (muted) {
            mixer.mute()
        } else {
            mixer.master = savedMaster.coerceAtLeast(0.1f)
        }
    }

    override fun play(cue: DungeonSfx, gain: Float) {
        val vol = mixer.sampleLevel(gain)
        if (vol <= 0.001f) return
        backendPlay?.invoke(cue, vol)
        val pool = soundPool ?: return
        val id = soundIds[cue] ?: return
        pool.play(id, vol, vol, 1, 0, 1f)
    }

    override fun dispose() {
        soundPool?.release()
        soundPool = null
        soundIds.clear()
    }
}
