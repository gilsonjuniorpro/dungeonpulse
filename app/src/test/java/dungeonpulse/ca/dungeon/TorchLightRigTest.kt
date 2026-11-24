package dungeonpulse.ca.dungeon

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TorchLightRigTest {
    @Test
    fun spawnsPointLightPerTorchAndModulatesRadiusOverTime() {
        val room = RoomBlueprint.walledRoom(columns = 11, rows = 7)
        val rig = TorchLightRig(room, baseRadius = 120f, flickerAmplitude = 10f)
        assertEquals(4, rig.lightCount)

        val first = rig.lights().first()
        val initialRadius = first.radius
        rig.update(0.25f)
        assertTrue(first.radius in 110f..130f)
        assertTrue(first.radius != initialRadius)
        assertTrue(first.intensityAt(first.x, first.y) > 0f)
    }
}
