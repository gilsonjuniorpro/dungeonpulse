package dungeonpulse.ca.dungeon

import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.pulse.Updatable
import dungeonpulse.ca.pulse.collide.Collider
import dungeonpulse.ca.pulse.collide.CollisionWorld
import dungeonpulse.ca.pulse.collide.ContactPhase
import dungeonpulse.ca.pulse.world.Node

/** Bitmask layers for [DungeonContactWorld] filtering. */
object CollisionLayers {
    const val HERO: Int = 1 shl 0
    const val ENEMY: Int = 1 shl 1
    const val PLAYER_SHOT: Int = 1 shl 2
    const val ENEMY_SHOT: Int = 1 shl 3
    const val DOOR_TRIGGER: Int = 1 shl 4
    const val LOOT: Int = 1 shl 5
    const val HAZARD: Int = 1 shl 6
}

/**
 * Contact dispatcher wrapping Pulse [CollisionWorld] with typed registration helpers.
 */
class DungeonContactWorld(
    cellSize: Float = DungeonPlayfield.TILE_SIZE * 2f,
) : Updatable {
    private val world = CollisionWorld(cellSize)

    /** Listener notified on [ContactPhase.Enter], [ContactPhase.Stay], and [ContactPhase.Exit]. */
    var onContact: (Collider, Collider, ContactPhase) -> Unit
        get() = world.onContact
        set(value) {
            world.onContact = value
        }

    /** Number of active colliders. */
    val size: Int get() = world.size

    /** Registers a node collider under [mask] testing against [collidesWith]. */
    fun register(
        id: Int,
        node: Node,
        width: Float,
        height: Float,
        mask: Int,
        collidesWith: Int,
    ): Collider {
        val collider = Collider(id, node, width, height, mask, collidesWith)
        world.add(collider)
        return collider
    }

    /** Removes collider [id], firing Exit for any active contacts. */
    fun unregister(id: Int) {
        world.remove(id)
    }

    override fun update(deltaSeconds: Float) {
        world.update(deltaSeconds)
    }
}
