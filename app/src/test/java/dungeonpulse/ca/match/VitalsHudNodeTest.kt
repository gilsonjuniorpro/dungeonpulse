package dungeonpulse.ca.match

import dungeonpulse.ca.gameplay.HeroCatalog
import dungeonpulse.ca.gameplay.HeroVitals
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.view.Camera
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VitalsHudNodeTest {
    @Test
    fun rendersThreeGaugesAndFlagsLowHpBelowThirtyPercent() {
        val vitals = HeroVitals.fromSpec(HeroCatalog.spec(HeroId.Vanguard))
        val hud = VitalsHudNode(vitals)
        assertFalse(hud.isLowHp)

        vitals.takeDamage(140, grantIFrames = false)
        assertTrue(hud.isLowHp)

        hud.update(0.15f)
        val draw = RecordingDrawContext()
        hud.render(draw, Camera(0f, 0f, 960f, 540f))
        assertEquals(6, draw.commands.count { it.startsWith("rectangle(") })
    }
}
