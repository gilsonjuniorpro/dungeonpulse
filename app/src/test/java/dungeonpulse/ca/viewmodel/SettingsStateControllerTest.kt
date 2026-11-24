package dungeonpulse.ca.viewmodel

import dungeonpulse.ca.util.SettingsStore
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SettingsStateControllerTest {
    @Test
    fun updatesPersistThroughSettingsStore() {
        val store = SettingsStore(RuntimeEnvironment.getApplication())
        val ctrl = SettingsStateController(store)
        ctrl.update { it.copy(musicVolume = 0.25f, localeTag = "es") }
        assertEquals(0.25f, ctrl.state.value.musicVolume, 0.001f)
        assertEquals("es", store.read().localeTag)
    }
}
