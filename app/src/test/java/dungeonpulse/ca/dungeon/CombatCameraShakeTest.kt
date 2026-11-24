package dungeonpulse.ca.dungeon

import dungeonpulse.ca.pulse.view.Camera
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CombatCameraShakeTest {
    @Test
    fun shakeDecaysToZeroAndNeverDriftsSurfaceToWorld() {
        val camera = Camera(0f, 0f, 960f, 540f).apply {
            surfaceWidth = 1920
            surfaceHeight = 1080
        }
        val baseline = camera.surfaceToWorld(300f, 800f)
        val combatShake = CombatCameraShake(camera)

        combatShake.trigger(ShakeProfile.SpecialCast)
        combatShake.update(0.016f)
        assertTrue(combatShake.isShaking)

        val during = camera.surfaceToWorld(300f, 800f)
        assertEquals(baseline.x, during.x, 0.001f)
        assertEquals(baseline.y, during.y, 0.001f)

        repeat(40) { combatShake.update(0.025f) }
        assertFalse(combatShake.isShaking)
        assertEquals(0f, camera.shakeX, 0.001f)
        assertEquals(0f, camera.shakeY, 0.001f)
    }
}
