package dungeonpulse.ca.dungeon

import dungeonpulse.ca.pulse.collide.ContactPhase
import dungeonpulse.ca.pulse.world.Node
import org.junit.Assert.assertEquals
import org.junit.Test

class DungeonContactWorldTest {
    @Test
    fun emitsEnterStayExitAsHeroCrossesDoorTrigger() {
        val contacts = mutableListOf<ContactPhase>()
        val world = DungeonContactWorld()
        world.onContact = { _, _, phase -> contacts += phase }

        val heroNode = Node().apply { setPosition(0f, 0f) }
        val doorNode = Node().apply { setPosition(100f, 0f) }
        world.register(1, heroNode, 32f, 32f, CollisionLayers.HERO, CollisionLayers.DOOR_TRIGGER)
        world.register(2, doorNode, 48f, 48f, CollisionLayers.DOOR_TRIGGER, CollisionLayers.HERO)

        world.update(0.016f)
        assertTrueEmpty(contacts)

        heroNode.setPosition(90f, 0f)
        world.update(0.016f)
        world.update(0.016f)

        heroNode.setPosition(200f, 0f)
        world.update(0.016f)

        assertEquals(listOf(ContactPhase.Enter, ContactPhase.Stay, ContactPhase.Exit), contacts)
    }

    private fun assertTrueEmpty(list: List<*>) {
        assertEquals(0, list.size)
    }
}
