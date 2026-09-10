/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package spacewar.ca.pulse.view

import kotlin.math.sin
import kotlin.random.Random
import spacewar.ca.pulse.Updatable

/**
 * Adds decaying shake to a [Camera] after explosions.
 *
 * Typical use:
 * ```
 * val shake = CameraShake(camera)
 * pulse.addSystem(shake)
 * shake.burst(12f)
 * ```
 *
 * @param camera camera to offset
 * @param random noise source
 */
class CameraShake(
    private val camera: Camera,
    var random: Random = Random.Default,
) : Updatable {
    private var trauma = 0f
    private var restX = camera.centerX
    private var restY = camera.centerY
    private var time = 0f

    /** Peak offset in world units at trauma 1. */
    var magnitude: Float = 16f

    /** Trauma decay per second. */
    var decay: Float = 1.4f

    /**
     * Adds [amount] trauma, clamped to 0..1.
     *
     * @param amount 0..1 kick
     */
    fun burst(amount: Float) {
        restX = camera.centerX
        restY = camera.centerY
        trauma = (trauma + amount).coerceIn(0f, 1f)
    }

    override fun update(deltaSeconds: Float) {
        if (trauma <= 0f) return
        time += deltaSeconds
        val offset = trauma * trauma * magnitude
        val x = restX + (random.nextFloat() * 2f - 1f) * offset
        val y = restY + sin(time * 40f) * offset * 0.35f
        camera.setCenter(x, y)
        trauma = (trauma - decay * deltaSeconds).coerceAtLeast(0f)
        if (trauma == 0f) camera.setCenter(restX, restY)
    }
}

/**
 * Renders a stage twice with two cameras and scissors — split-screen without a second Engine.
 *
 * @param left left camera
 * @param right right camera
 */
class SplitView(
    val left: Camera,
    val right: Camera,
) {
    /**
     * Assigns left/right surface halves of [surfaceWidth] x [surfaceHeight].
     *
     * @param surfaceWidth full width
     * @param surfaceHeight full height
     */
    fun layout(surfaceWidth: Int, surfaceHeight: Int) {
        val half = (surfaceWidth / 2).coerceAtLeast(1)
        left.surfaceX = 0
        left.surfaceY = 0
        left.surfaceWidth = half
        left.surfaceHeight = surfaceHeight
        right.surfaceX = half
        right.surfaceY = 0
        right.surfaceWidth = surfaceWidth - half
        right.surfaceHeight = surfaceHeight
    }
}
