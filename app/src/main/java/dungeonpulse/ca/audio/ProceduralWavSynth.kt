package dungeonpulse.ca.audio

import dungeonpulse.ca.model.BiomeKind
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.round
import kotlin.math.sin

/** Gameplay sound effect cues synthesized procedurally at runtime. */
enum class DungeonSfx(
    val durationMs: Int,
    val startHz: Double,
    val endHz: Double,
    val noiseMix: Double,
) {
    AttackSlash(110, 440.0, 150.0, 0.35),
    DaggerThrow(85, 820.0, 340.0, 0.25),
    RuneBolt(130, 560.0, 920.0, 0.12),
    EnemyHit(90, 220.0, 95.0, 0.40),
    HeroHurt(160, 175.0, 72.0, 0.45),
    Dash(105, 320.0, 680.0, 0.30),
    SpecialCast(280, 260.0, 880.0, 0.18),
    ChestOpen(240, 420.0, 840.0, 0.08),
    KeyPickup(210, 660.0, 1120.0, 0.05),
    DoorUnlock(190, 190.0, 320.0, 0.28),
    RoomClear(300, 440.0, 880.0, 0.06),
    BossRoar(380, 140.0, 52.0, 0.50),
}

/**
 * Pure Kotlin 16-bit mono PCM WAV synthesizer generating both punchy combat SFX and seamless
 * looping subterranean ambient tracks for all 5 campaign biomes.
 */
object ProceduralWavSynth {
    const val SAMPLE_RATE: Int = 22_050

    /** Generates a complete RIFF/WAVE 16-bit mono PCM byte array for [cue]. */
    fun synthesizeWav(cue: DungeonSfx): ByteArray {
        val sampleCount = ((SAMPLE_RATE * cue.durationMs) / 1000).coerceAtLeast(64)
        val out = createHeader(sampleCount)

        var phase = 0.0
        var lfsr = 0x5A3CL xor cue.ordinal.toLong()
        for (i in 0 until sampleCount) {
            val t = i.toDouble() / sampleCount
            val freq = cue.startHz + (cue.endHz - cue.startHz) * t
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val tone = sin(phase) * 0.72 + sin(phase * 2.0) * 0.18
            lfsr = (lfsr * 1664525L + 1013904223L) and 0xFFFFFFFFL
            val noise = ((lfsr and 0xFFFFL).toDouble() / 32768.0) - 1.0
            val attack = (t / 0.06).coerceAtMost(1.0)
            val decay = exp(-4.2 * t)
            val sample = ((tone * (1.0 - cue.noiseMix) + noise * cue.noiseMix) * attack * decay)
                .coerceIn(-1.0, 1.0)
            val pcm = (sample * 28000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            writeShortLE(out, 44 + i * 2, pcm)
        }
        return out
    }

    /**
     * Generates a click-free looping 16-bit mono PCM WAV drone bed tailored to [biome].
     *
     * Every harmonic frequency is quantized to an integer number of cycles across [durationSeconds]
     * so loop boundaries wrap seamlessly without pops.
     */
    fun synthesizeAmbientLoop(biome: BiomeKind, durationSeconds: Float = 4.0f): ByteArray {
        val dur = durationSeconds.coerceIn(1.0f, 8.0f).toDouble()
        val sampleCount = (SAMPLE_RATE * dur).toInt()
        val out = createHeader(sampleCount)

        val baseHz = when (biome) {
            BiomeKind.Crypt -> 65.4
            BiomeKind.Fungal -> 73.4
            BiomeKind.Forge -> 55.0
            BiomeKind.IceCatacombs -> 82.4
            BiomeKind.VoidVault -> 49.0
        }
        val fifthRatio = when (biome) {
            BiomeKind.Crypt -> 1.5
            BiomeKind.Fungal -> 1.25
            BiomeKind.Forge -> 1.414
            BiomeKind.IceCatacombs -> 1.5
            BiomeKind.VoidVault -> 1.333
        }
        val cyclesRoot = round(baseHz * dur).coerceAtLeast(1.0)
        val cyclesFifth = round(baseHz * fifthRatio * dur).coerceAtLeast(1.0)
        val cyclesOctave = cyclesRoot * 2.0
        val cyclesPulse = 2.0 // Two slow breathing swells per loop

        for (i in 0 until sampleCount) {
            val u = i.toDouble() / sampleCount
            val lfo = 0.65 + 0.35 * sin(2.0 * PI * cyclesPulse * u)
            val root = sin(2.0 * PI * cyclesRoot * u) * 0.48
            val fifth = sin(2.0 * PI * cyclesFifth * u) * 0.28 * lfo
            val shimmer = sin(2.0 * PI * cyclesOctave * u) * 0.14 * (1.0 - lfo * 0.5)
            val sample = ((root + fifth + shimmer) * 0.42).coerceIn(-1.0, 1.0)
            val pcm = (sample * 24000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            writeShortLE(out, 44 + i * 2, pcm)
        }
        return out
    }

    private fun createHeader(sampleCount: Int): ByteArray {
        val dataBytes = sampleCount * 2
        val out = ByteArray(44 + dataBytes)
        writeAscii(out, 0, "RIFF")
        writeIntLE(out, 4, 36 + dataBytes)
        writeAscii(out, 8, "WAVE")
        writeAscii(out, 12, "fmt ")
        writeIntLE(out, 16, 16)
        writeShortLE(out, 20, 1)
        writeShortLE(out, 22, 1)
        writeIntLE(out, 24, SAMPLE_RATE)
        writeIntLE(out, 28, SAMPLE_RATE * 2)
        writeShortLE(out, 32, 2)
        writeShortLE(out, 34, 16)
        writeAscii(out, 36, "data")
        writeIntLE(out, 40, dataBytes)
        return out
    }

    private fun writeAscii(buf: ByteArray, offset: Int, text: String) {
        for (i in text.indices) {
            buf[offset + i] = text[i].code.toByte()
        }
    }

    private fun writeShortLE(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value ushr 8) and 0xFF).toByte()
    }

    private fun writeIntLE(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value ushr 8) and 0xFF).toByte()
        buf[offset + 2] = ((value ushr 16) and 0xFF).toByte()
        buf[offset + 3] = ((value ushr 24) and 0xFF).toByte()
    }
}
