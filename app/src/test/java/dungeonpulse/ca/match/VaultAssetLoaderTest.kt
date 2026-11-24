package dungeonpulse.ca.match

import dungeonpulse.ca.audio.DungeonSfx
import dungeonpulse.ca.audio.ProceduralWavSynth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class VaultAssetLoaderTest {
    @Test
    fun enqueuesDecodesAndPumpsAssetsDeterministically() {
        val loader = VaultAssetLoader()
        loader.enqueue("sfx_slash") { ProceduralWavSynth.synthesizeWav(DungeonSfx.AttackSlash) }
        loader.enqueue("sfx_boss") { ProceduralWavSynth.synthesizeWav(DungeonSfx.BossRoar) }
        assertEquals(2, loader.pendingCount)

        val pumped = loader.decodeAllAndPump()
        assertEquals(2, pumped)
        assertEquals(0, loader.pendingCount)
        assertNotNull(loader.get<ByteArray>("sfx_slash"))
        assertNotNull(loader.get<ByteArray>("sfx_boss"))
    }
}
