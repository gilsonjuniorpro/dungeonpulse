package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.pulse.world.Node
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * Live simulation state for the player-controlled hero.
 */
class HeroState(
    val spec: HeroSpec,
    val vitals: HeroVitals = HeroVitals.fromSpec(spec),
    val radius: Float = 15f,
    val node: Node = Node(),
) {
    /** World-space center X. */
    var x: Float = 0f
        private set

    /** World-space center Y. */
    var y: Float = 0f
        private set

    /** Current linear velocity X (world units/s). */
    var vx: Float = 0f

    /** Current linear velocity Y (world units/s). */
    var vy: Float = 0f

    /** Normalized horizontal aim/facing component. */
    var aimX: Float = 1f
        private set

    /** Normalized vertical aim/facing component. */
    var aimY: Float = 0f
        private set

    /** Facing angle in degrees from +X toward +Y. */
    val facingDegrees: Float
        get() = Math.toDegrees(atan2(aimY.toDouble(), aimX.toDouble())).toFloat()

    /** True when the hero has HP remaining. */
    val isAlive: Boolean get() = vitals.isAlive

    /** Updates world position and mirrors it onto [node]. */
    fun setPosition(worldX: Float, worldY: Float) {
        x = worldX
        y = worldY
        node.setPosition(worldX, worldY)
    }

    /** Updates facing direction from a non-zero input or target vector. */
    fun setAim(dx: Float, dy: Float) {
        val length = hypot(dx.toDouble(), dy.toDouble()).toFloat()
        if (length > 0.001f) {
            aimX = dx / length
            aimY = dy / length
        }
    }

    companion object {
        fun create(heroId: HeroId, startX: Float = 0f, startY: Float = 0f): HeroState =
            HeroState(HeroCatalog.spec(heroId)).apply { setPosition(startX, startY) }
    }
}
