package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.math.RgbaColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CombatFxSystemTest {
    @Test
    fun burstsSpawnAndRecycleParticlesOverTime() {
        val fx = CombatFxSystem()
        fx.spawnHitSparks(100f, 100f, critical = true)
        fx.spawnChestBurst(140f, 120f)
        fx.spawnSpecialAura(160f, 120f, RgbaColor(0.22f, 0.91f, 0.84f, 1f))
        assertTrue(fx.liveParticleCount >= 40)

        repeat(45) { fx.update(1f / 60f) }
        assertEquals(0, fx.liveParticleCount)
    }
}
