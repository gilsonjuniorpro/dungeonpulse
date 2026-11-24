package dungeonpulse.ca.gameplay

import dungeonpulse.ca.pulse.Updatable
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.phys.ArcadeBody
import dungeonpulse.ca.pulse.phys.ArcadeWorld
import dungeonpulse.ca.pulse.phys.BodyShape
import dungeonpulse.ca.pulse.world.Node
import kotlin.math.hypot

/**
 * Combat knockback and bounce simulation built directly on Pulse [ArcadeWorld].
 */
class KnockbackPhysics(
    roomBounds: BoundingBox? = null,
    private val defaultDrag: Float = 8.5f,
) : Updatable {
    /** Underlying Pulse [ArcadeWorld] (zero gravity for top-down play). */
    val world: ArcadeWorld = ArcadeWorld(gravityX = 0f, gravityY = 0f, bounds = roomBounds)
    private val bodies = LinkedHashMap<Int, ArcadeBody>()

    /** Registers a dynamic actor body in the knockback world. */
    fun registerActor(
        id: Int,
        node: Node,
        diameter: Float = 30f,
        mass: Float = 1f,
        bounce: Float = 0.35f,
    ): ArcadeBody {
        val body = ArcadeBody(node, width = diameter, height = diameter, shape = BodyShape.Circle).apply {
            this.mass = mass
            this.bounce = bounce
            velocity.drag = defaultDrag
        }
        bodies[id] = body
        world.add(body)
        return body
    }

    /** Removes actor [id] from the physics world. */
    fun unregisterActor(id: Int) {
        bodies.remove(id)?.let { world.remove(it) }
    }

    /** Applies a knockback impulse scaled inversely by actor mass. */
    fun applyImpulse(id: Int, dirX: Float, dirY: Float, force: Float) {
        val body = bodies[id] ?: return
        val mag = hypot(dirX.toDouble(), dirY.toDouble()).toFloat()
        if (mag <= 0.0001f) return
        val speed = force / body.mass.coerceAtLeast(0.25f)
        body.velocity.velocityX += (dirX / mag) * speed
        body.velocity.velocityY += (dirY / mag) * speed
    }

    /** Looks up a registered [ArcadeBody]. */
    fun body(id: Int): ArcadeBody? = bodies[id]

    override fun update(deltaSeconds: Float) {
        world.update(deltaSeconds)
        for (body in bodies.values) {
            if (hypot(body.velocity.velocityX.toDouble(), body.velocity.velocityY.toDouble()) < 2.0) {
                body.velocity.stop()
            }
        }
    }
}
