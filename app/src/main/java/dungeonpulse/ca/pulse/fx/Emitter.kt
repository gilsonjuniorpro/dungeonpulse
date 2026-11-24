/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.fx

import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.math.Vector2
import dungeonpulse.ca.pulse.pool.Pool
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node
import kotlin.random.Random

/**
 * One particle recycled by [Emitter].
 *
 * You normally do not construct this; [Emitter.burst] and the emit [Emitter.rate] spawn them.
 * Read [x]/[y]/[color] only if you draw or query particles yourself.
 */
class Particle {
    /** World X. */
    var x: Float = 0f

    /** World Y. */
    var y: Float = 0f

    /** Horizontal speed in pixels per second. */
    var velocityX: Float = 0f

    /** Vertical speed in pixels per second. */
    var velocityY: Float = 0f

    /** Lifetime in seconds. */
    var life: Float = 1f

    /** Age in seconds. */
    var age: Float = 0f

    /** Draw size. */
    var size: Float = 2f

    /** Size at spawn. */
    var startSize: Float = 2f

    /** Size at death. */
    var endSize: Float = 2f

    /** Rotation in degrees. */
    var rotation: Float = 0f

    /** Spin in degrees per second. */
    var angularVelocity: Float = 0f

    /** Color at spawn. */
    val startColor: RgbaColor = RgbaColor.white()

    /** Color at death. */
    val endColor: RgbaColor = RgbaColor.white()

    /** Current tint, including fading alpha. */
    val color: RgbaColor = RgbaColor.white()

    /** True after spawn and before recycle. */
    var isLive: Boolean = false

    /** True while the particle should still be simulated and drawn. */
    val isAlive: Boolean get() = isLive && age < life

    /** Restores default values so the instance can be reused. */
    fun reset() {
        x = 0f
        y = 0f
        velocityX = 0f
        velocityY = 0f
        life = 1f
        age = 0f
        size = 2f
        startSize = 2f
        endSize = 2f
        rotation = 0f
        angularVelocity = 0f
        startColor.set(1f, 1f, 1f, 1f)
        endColor.set(1f, 1f, 1f, 0f)
        color.set(1f, 1f, 1f, 1f)
        isLive = false
    }
}

/**
 * How a new particle is born.
 *
 * Pass this to [Emitter.plan]. Each spawn picks a random life, speed, heading, and size in range.
 *
 * Typical use:
 * ```
 * ParticlePlan(life = 0.2f..0.5f, speed = 80f..160f, angle = 250f..290f, color = RgbaColor(1f, 0.6f, 0.2f))
 * ```
 *
 * @property life lifetime range in seconds
 * @property speed launch speed range in pixels per second
 * @property angle launch heading range in degrees
 * @property size draw-size range
 * @property color initial color
 */
data class ParticlePlan(
    val life: ClosedFloatingPointRange<Float> = 0.3f..0.8f,
    val speed: ClosedFloatingPointRange<Float> = 40f..120f,
    val angle: ClosedFloatingPointRange<Float> = 0f..360f,
    val size: ClosedFloatingPointRange<Float> = 2f..6f,
    val endSize: ClosedFloatingPointRange<Float> = 0f..2f,
    val spin: ClosedFloatingPointRange<Float> = 0f..0f,
    val color: RgbaColor = RgbaColor.white(),
    val endColor: RgbaColor = RgbaColor(1f, 1f, 1f, 0f),
    val offsetX: ClosedFloatingPointRange<Float> = 0f..0f,
    val offsetY: ClosedFloatingPointRange<Float> = 0f..0f,
    val radius: ClosedFloatingPointRange<Float> = 0f..0f,
)

/**
 * Point emitter that recycles particles.
 *
 * Attach it to a [Stage] like any node. Set [rate] for a continuous spray, or call [burst]
 * for explosions. Particles fade out over [ParticlePlan.life] and are drawn as small rectangles.
 *
 * Typical use:
 * ```
 * val exhaust = Emitter(origin = Vector2(ship.x, ship.y), rate = 40f, gravityY = 20f)
 * stage += exhaust
 * exhaust.burst(12)
 * ```
 *
 * @param origin spawn position
 * @param rate particles spawned per second while updating
 * @param plan spawn ranges
 * @param gravityX horizontal acceleration
 * @param gravityY vertical acceleration
 * @param random source used to sample [plan]
 */
class Emitter(
    var origin: Vector2 = Vector2(),
    var rate: Float = 0f,
    var plan: ParticlePlan = ParticlePlan(),
    var gravityX: Float = 0f,
    var gravityY: Float = 0f,
    var random: Random = Random.Default,
) : Node() {
    private val pool = Pool(factory = { Particle() }, onRecycle = { it.reset() })
    private val liveParticles = mutableListOf<Particle>()
    private var emitAccumulator = 0f
    private val heading = Vector2()

    /** Number of currently live particles. */
    val count: Int get() = liveParticles.size

    init {
        pool.prefill(32)
    }

    /**
     * Spawns [amount] particles immediately.
     *
     * @param amount how many to spawn
     */
    fun burst(amount: Int) {
        repeat(amount) { spawn() }
    }

    override fun onUpdate(deltaSeconds: Float) {
        if (rate > 0f) {
            emitAccumulator += rate * deltaSeconds
            while (emitAccumulator >= 1f) {
                spawn()
                emitAccumulator -= 1f
            }
        }
        val iterator = liveParticles.iterator()
        while (iterator.hasNext()) {
            val particle = iterator.next()
            particle.age += deltaSeconds
            val lifeFraction = (particle.age / particle.life).coerceIn(0f, 1f)
            particle.velocityX += gravityX * deltaSeconds
            particle.velocityY += gravityY * deltaSeconds
            particle.x += particle.velocityX * deltaSeconds
            particle.y += particle.velocityY * deltaSeconds
            particle.rotation += particle.angularVelocity * deltaSeconds
            particle.size = particle.startSize + (particle.endSize - particle.startSize) * lifeFraction
            particle.startColor.mix(particle.endColor, lifeFraction, particle.color)
            if (!particle.isAlive) {
                iterator.remove()
                pool.recycle(particle)
            }
        }
    }

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        for (particle in liveParticles) {
            drawContext.setColor(particle.color)
            drawContext.fillRectangle(particle.x, particle.y, particle.size, particle.size)
        }
    }

    /** Takes a particle from the pool, fills it from [plan], and adds it to the live list. */
    private fun spawn() {
        val particle = pool.obtain()
        particle.isLive = true
        particle.x = origin.x + plan.offsetX.sample(random)
        particle.y = origin.y + plan.offsetY.sample(random)
        val spawnRadius = plan.radius.sample(random)
        if (spawnRadius > 0f) {
            val heading = Vector2.fromAngle(random.nextFloat() * 360f, spawnRadius)
            particle.x += heading.x
            particle.y += heading.y
        }
        particle.life = plan.life.sample(random)
        particle.age = 0f
        particle.startSize = plan.size.sample(random)
        particle.endSize = plan.endSize.sample(random)
        particle.size = particle.startSize
        particle.angularVelocity = plan.spin.sample(random)
        particle.startColor.set(plan.color)
        particle.endColor.set(plan.endColor)
        particle.color.set(plan.color)
        heading.set(Vector2.fromAngle(plan.angle.sample(random), plan.speed.sample(random)))
        particle.velocityX = heading.x
        particle.velocityY = heading.y
        liveParticles.add(particle)
    }
}

/**
 * Picks a random value inside this range.
 *
 * @param random source of randomness
 */
private fun ClosedFloatingPointRange<Float>.sample(random: Random): Float {
    val span = endInclusive - start
    return if (span <= 0f) start else start + random.nextFloat() * span
}
