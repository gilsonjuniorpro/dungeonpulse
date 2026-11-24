package dungeonpulse.ca.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SettingsStoreTest {
    @Test
    fun persistsAndClampsSettingsValues() {
        val store = SettingsStore(RuntimeEnvironment.getApplication())
        store.save(DungeonSettings(masterVolume = 1.5f, sfxVolume = -0.2f, musicVolume = 0.4f, hapticsEnabled = false, showMinimap = false, localeTag = "pt-BR"))
        val loaded = store.read()
        assertEquals(1.0f, loaded.masterVolume, 0.001f)
        assertEquals(0.0f, loaded.sfxVolume, 0.001f)
        assertEquals(0.4f, loaded.musicVolume, 0.001f)
        assertFalse(loaded.hapticsEnabled)
        assertFalse(loaded.showMinimap)
        assertEquals("pt-BR", loaded.localeTag)
    }
}
