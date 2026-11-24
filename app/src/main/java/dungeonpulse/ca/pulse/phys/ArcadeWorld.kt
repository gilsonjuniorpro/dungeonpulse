/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.phys

import dungeonpulse.ca.pulse.Updatable
import dungeonpulse.ca.pulse.collide.Collision
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.math.Circle
import dungeonpulse.ca.pulse.world.Node
import kotlin.math.abs

/** Shape used by an [ArcadeBody]. */
enum class BodyShape {
    /** Axis-aligned box using [ArcadeBody.width] x [ArcadeBody.height]. */
    Box,

    /** Circle of radius [ArcadeBody.width] / 2. */
    Circle,
}

/**
 * Arcade physics body. Faster and simpler than a Box2D world; enough for shooters and platformers.
 *
 * @param node transform
 * @param width box width or circle diameter
 * @param height box height (ignored for circles)
 */
class ArcadeBody(
    val node: Node,
    var width: Float,
    var height: Float,
    var shape: BodyShape = BodyShape.Box,
) {
    val velocity = Velocity(node)

    /** Mass used for push resolution. Static bodies keep [isDynamic] false. */
    var mass: Float = 1f

    /** 0 absorbs, 1 reflects. */
    var bounce: Float = 0f

    /** When false, the body is a solid that others bounce off. */
    var isDynamic: Boolean = true

    /** Collision group bit. */
    var layer: Int = 1

    /** Layers this body collides with. */
    var collidesWith: Int = 0x7FFFFFFF

    fun box(): BoundingBox {
        val origin = node.worldPoint()
        return BoundingBox(origin.x, origin.y, width, height)
    }

    fun circle(): Circle {
        val origin = node.worldPoint()
        val radius = width * 0.5f
        return Circle(origin.x + radius, origin.y + radius, radius)
    }
}

/**
 * Gravity, world bounds, and bounce for a set of [ArcadeBody]s.
 *
 * Typical use:
 * ```
 * val world = ArcadeWorld(gravityY = 980f)
 * world.add(playerBody)
 * pulse.addSystem(world)
 * ```
 *
 * @param gravityX horizontal gravity
 * @param gravityY vertical gravity (positive is down in y-down space)
 * @param bounds optional solid world rectangle
 */
class ArcadeWorld(
    var gravityX: Float = 0f,
    var gravityY: Float = 0f,
    var bounds: BoundingBox? = null,
) : Updatable {
    private val bodies = ArrayList<ArcadeBody>()

    fun add(body: ArcadeBody) {
        bodies += body
    }

    fun remove(body: ArcadeBody) {
        bodies.remove(body)
    }

    override fun update(deltaSeconds: Float) {
        val snapshot = bodies.toTypedArray()
        for (body in snapshot) {
            if (!body.isDynamic) continue
            body.velocity.accelerationX = gravityX
            body.velocity.accelerationY = gravityY
            body.velocity.update(deltaSeconds)
            val worldBounds = bounds
            if (worldBounds != null) {
                clampToWorld(body, worldBounds)
            }
        }
        for (index in 0 until bodies.size) {
            val first = bodies[index]
            for (other in index + 1 until bodies.size) {
                val second = bodies[other]
                if ((first.collidesWith and second.layer) == 0 && (second.collidesWith and first.layer) == 0) {
                    continue
                }
                resolve(first, second)
            }
        }
    }

    private fun clampToWorld(body: ArcadeBody, world: BoundingBox) {
        val box = body.box()
        var x = body.node.x
        var y = body.node.y
        if (box.left < world.left) {
            x += world.left - box.left
            body.velocity.velocityX = abs(body.velocity.velocityX) * body.bounce
        }
        if (box.right > world.right) {
            x -= box.right - world.right
            body.velocity.velocityX = -abs(body.velocity.velocityX) * body.bounce
        }
        if (box.top < world.top) {
            y += world.top - box.top
            body.velocity.velocityY = abs(body.velocity.velocityY) * body.bounce
        }
        if (box.bottom > world.bottom) {
            y -= box.bottom - world.bottom
            body.velocity.velocityY = -abs(body.velocity.velocityY) * body.bounce
        }
        body.node.setPosition(x, y)
    }

    private fun resolve(first: ArcadeBody, second: ArcadeBody) {
        val hit = if (first.shape == BodyShape.Circle && second.shape == BodyShape.Circle) {
            Collision.overlapsCircles(
                first.circle().x,
                first.circle().y,
                first.circle().radius,
                second.circle().x,
                second.circle().y,
                second.circle().radius,
            )
        } else {
            Collision.overlaps(first.box(), second.box())
        }
        if (!hit) return
        if (!first.isDynamic && !second.isDynamic) return
        val firstBox = first.box()
        val secondBox = second.box()
        val overlapX = minOf(firstBox.right, secondBox.right) - maxOf(firstBox.left, secondBox.left)
        val overlapY = minOf(firstBox.bottom, secondBox.bottom) - maxOf(firstBox.top, secondBox.top)
        if (overlapX <= 0f || overlapY <= 0f) return
        val firstMass = if (first.isDynamic) first.mass.coerceAtLeast(0.001f) else Float.POSITIVE_INFINITY
        val secondMass = if (second.isDynamic) second.mass.coerceAtLeast(0.001f) else Float.POSITIVE_INFINITY
        val total = firstMass + secondMass
        val firstShare = if (total.isInfinite()) {
            if (first.isDynamic) 1f else 0f
        } else {
            secondMass / total
        }
        val secondShare = 1f - firstShare
        if (overlapX < overlapY) {
            val sign = if (firstBox.centerX() < secondBox.centerX()) -1f else 1f
            separate(first, second, overlapX * sign * firstShare, 0f, overlapX * -sign * secondShare, 0f)
            bounceX(first, second)
        } else {
            val sign = if (firstBox.centerY() < secondBox.centerY()) -1f else 1f
            separate(first, second, 0f, overlapY * sign * firstShare, 0f, overlapY * -sign * secondShare)
            bounceY(first, second)
        }
    }

    private fun separate(
        first: ArcadeBody,
        second: ArcadeBody,
        dx1: Float,
        dy1: Float,
        dx2: Float,
        dy2: Float,
    ) {
        if (first.isDynamic) first.node.setPosition(first.node.x + dx1, first.node.y + dy1)
        if (second.isDynamic) second.node.setPosition(second.node.x + dx2, second.node.y + dy2)
    }

    private fun bounceX(first: ArcadeBody, second: ArcadeBody) {
        val bounce = maxOf(first.bounce, second.bounce)
        val firstCenter = first.box().centerX()
        val secondCenter = second.box().centerX()
        if (first.isDynamic && closing(first.velocity.velocityX, firstCenter, secondCenter)) {
            first.velocity.velocityX = -first.velocity.velocityX * bounce
        }
        if (second.isDynamic && closing(second.velocity.velocityX, secondCenter, firstCenter)) {
            second.velocity.velocityX = -second.velocity.velocityX * bounce
        }
    }

    private fun bounceY(first: ArcadeBody, second: ArcadeBody) {
        val bounce = maxOf(first.bounce, second.bounce)
        val firstCenter = first.box().centerY()
        val secondCenter = second.box().centerY()
        if (first.isDynamic && closing(first.velocity.velocityY, firstCenter, secondCenter)) {
            first.velocity.velocityY = -first.velocity.velocityY * bounce
        }
        if (second.isDynamic && closing(second.velocity.velocityY, secondCenter, firstCenter)) {
            second.velocity.velocityY = -second.velocity.velocityY * bounce
        }
    }
}

private fun BoundingBox.centerX(): Float = x + width * 0.5f

private fun BoundingBox.centerY(): Float = y + height * 0.5f

/**
 * True when [velocity] along an axis is moving [from] toward [toward].
 *
 * Skipping the bounce when already separating stops bodies from jittering on a contact.
 */
private fun closing(velocity: Float, from: Float, toward: Float): Boolean =
    velocity * (toward - from) > 0f
