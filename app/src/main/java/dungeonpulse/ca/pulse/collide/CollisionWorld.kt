/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.collide

import dungeonpulse.ca.pulse.Updatable
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.world.Node

/** Contact phase for [CollisionWorld]. */
enum class ContactPhase {
    /** First frame of overlap. */
    Enter,

    /** Still overlapping. */
    Stay,

    /** First frame after overlap ended. */
    Exit,
}

/**
 * One tracked collider in a [CollisionWorld].
 *
 * @property id stable id
 * @property node transform source
 * @property width local width
 * @property height local height
 * @property mask groups this body belongs to
 * @property collidesWith groups this body tests against
 */
class Collider(
    val id: Int,
    val node: Node,
    var width: Float,
    var height: Float,
    var mask: Int = 1,
    var collidesWith: Int = 1,
) {
    /** World-space box rebuilt each update. */
    val box: BoundingBox = BoundingBox()

    fun rebuildBox() {
        val origin = node.worldPoint()
        box.x = origin.x
        box.y = origin.y
        box.width = width * node.scaleX
        box.height = height * node.scaleY
    }
}

/**
 * Broadphase + enter/stay/exit contacts, AndEngine CollisionHandler done properly.
 *
 * Typical use:
 * ```
 * val world = CollisionWorld()
 * world.add(Collider(1, ship, 32f, 24f, mask = PLAYER, collidesWith = ENEMY))
 * world.onContact = { a, b, phase -> if (phase == ContactPhase.Enter) hit() }
 * pulse.addSystem(world)
 * ```
 *
 * @param cellSize spatial-hash cell size
 */
class CollisionWorld(
    cellSize: Float = 64f,
) : Updatable {
    private val hash = SpatialHash(cellSize)
    private val colliders = LinkedHashMap<Int, Collider>()
    private val contacts = HashSet<Long>()

    /** Called for every pair that matches masks. */
    var onContact: (Collider, Collider, ContactPhase) -> Unit = { _, _, _ -> }

    /** Number of colliders. */
    val size: Int get() = colliders.size

    /**
     * Registers [collider].
     *
     * @param collider body
     */
    fun add(collider: Collider) {
        colliders[collider.id] = collider
    }

    /**
     * Removes the collider with [id].
     *
     * @param id body id
     */
    fun remove(id: Int) {
        val removed = colliders.remove(id) ?: return
        hash.remove(id)
        val iterator = contacts.iterator()
        while (iterator.hasNext()) {
            val key = iterator.next()
            val firstId = unpackFirst(key)
            val secondId = unpackSecond(key)
            if (firstId != id && secondId != id) continue
            iterator.remove()
            val otherId = if (firstId == id) secondId else firstId
            val other = colliders[otherId] ?: continue
            val first = if (firstId == id) removed else other
            val second = if (firstId == id) other else removed
            onContact(first, second, ContactPhase.Exit)
        }
    }

    override fun update(deltaSeconds: Float) {
        hash.clear()
        for (collider in colliders.values) {
            collider.rebuildBox()
            hash.insert(collider.id, collider.box)
        }
        val seen = HashSet<Long>()
        for (collider in colliders.values) {
            hash.query(collider.box) { otherId ->
                if (otherId <= collider.id) return@query true
                val other = colliders[otherId] ?: return@query true
                if ((collider.collidesWith and other.mask) == 0 && (other.collidesWith and collider.mask) == 0) {
                    return@query true
                }
                if (!Collision.overlaps(collider.box, other.box)) return@query true
                val key = pack(collider.id, other.id)
                seen += key
                val phase = if (contacts.add(key)) ContactPhase.Enter else ContactPhase.Stay
                onContact(collider, other, phase)
                true
            }
        }
        val iterator = contacts.iterator()
        while (iterator.hasNext()) {
            val key = iterator.next()
            if (key in seen) continue
            iterator.remove()
            val first = colliders[unpackFirst(key)] ?: continue
            val second = colliders[unpackSecond(key)] ?: continue
            onContact(first, second, ContactPhase.Exit)
        }
    }

    private fun pack(first: Int, second: Int): Long =
        (first.toLong() shl 32) xor (second.toLong() and 0xFFFFFFFFL)

    private fun unpackFirst(key: Long): Int = (key ushr 32).toInt()

    private fun unpackSecond(key: Long): Int = key.toInt()
}
