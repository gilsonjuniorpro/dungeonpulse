package dungeonpulse.ca.gameplay

import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.world.Node
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KnockbackPhysicsTest {
    @Test
    fun knockbackMovesLighterActorsFurtherAndSettlesToZero() {
        val physics = KnockbackPhysics(roomBounds = BoundingBox(0f, 0f, 600f, 400f))
        val lightNode = Node().apply { setPosition(100f, 100f) }
        val heavyNode = Node().apply { setPosition(100f, 250f) }
        physics.registerActor(1, lightNode, mass = 1f)
        physics.registerActor(2, heavyNode, mass = 3f)

        physics.applyImpulse(1, 1f, 0f, force = 300f)
        physics.applyImpulse(2, 1f, 0f, force = 300f)

        repeat(60) { physics.update(1f / 60f) }
        assertTrue(lightNode.x > heavyNode.x + 15f)
        assertEquals(0f, physics.body(1)!!.velocity.velocityX, 0.001f)
        assertEquals(0f, physics.body(2)!!.velocity.velocityX, 0.001f)
    }

    @Test
    fun bouncingAgainstRoomBoundReflectsCleanlyWithoutJitter() {
        val physics = KnockbackPhysics(roomBounds = BoundingBox(0f, 0f, 200f, 200f))
        val node = Node().apply { setPosition(165f, 100f) }
        physics.registerActor(1, node, diameter = 30f, bounce = 0.5f)

        physics.applyImpulse(1, 1f, 0f, force = 400f)
        physics.update(0.05f)
        assertTrue("Velocity should reflect leftward after hitting right wall", physics.body(1)!!.velocity.velocityX < 0f)

        repeat(90) { physics.update(1f / 60f) }
        assertEquals(0f, physics.body(1)!!.velocity.velocityX, 0.001f)
        assertTrue(node.x in 0f..170f)
    }
}
