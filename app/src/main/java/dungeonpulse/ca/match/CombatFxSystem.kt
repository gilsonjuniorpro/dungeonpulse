package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.fx.Emitter
import dungeonpulse.ca.pulse.fx.ParticlePlan
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.math.Vector2
import dungeonpulse.ca.pulse.world.Node

/**
 * Container [Node] coordinating Pulse [Emitter] bursts for combat hits, chests, specials, and clears.
 */
class CombatFxSystem : Node() {
    val emitter: Emitter = Emitter(rate = 0f)

    val liveParticleCount: Int get() = emitter.count

    init {
        zIndex = 14
        this += emitter
    }

    fun spawnHitSparks(x: Float, y: Float, critical: Boolean = false) {
        emitter.origin = Vector2(x, y)
        emitter.plan = ParticlePlan(
            life = 0.16f..0.34f,
            speed = if (critical) 110f..240f else 70f..160f,
            angle = 0f..360f,
            size = if (critical) 4f..8f else 3f..6f,
            endSize = 0f..1f,
            color = if (critical) RgbaColor(0.95f, 0.68f, 0.32f, 1f) else RgbaColor(0.92f, 0.34f, 0.38f, 1f),
            endColor = RgbaColor(0.95f, 0.65f, 0.35f, 0f),
        )
        emitter.burst(if (critical) 14 else 7)
    }

    fun spawnChestBurst(x: Float, y: Float) {
        emitter.origin = Vector2(x, y)
        emitter.plan = ParticlePlan(
            life = 0.25f..0.55f,
            speed = 80f..190f,
            angle = 0f..360f,
            size = 4f..7f,
            endSize = 1f..2f,
            color = RgbaColor(0.95f, 0.78f, 0.36f, 1f),
            endColor = RgbaColor(0.72f, 0.54f, 0.30f, 0f),
        )
        emitter.burst(16)
    }

    fun spawnRoomClearWave(x: Float, y: Float) {
        emitter.origin = Vector2(x, y)
        emitter.plan = ParticlePlan(
            life = 0.30f..0.60f,
            speed = 110f..220f,
            angle = 0f..360f,
            size = 5f..9f,
            endSize = 0f..2f,
            color = RgbaColor(0.22f, 0.91f, 0.84f, 0.95f),
            endColor = RgbaColor(0.22f, 0.91f, 0.84f, 0f),
        )
        emitter.burst(22)
    }

    fun spawnSpecialAura(x: Float, y: Float, accent: RgbaColor) {
        emitter.origin = Vector2(x, y)
        emitter.plan = ParticlePlan(
            life = 0.22f..0.46f,
            speed = 90f..210f,
            angle = 0f..360f,
            size = 4f..8f,
            endSize = 1f..2f,
            color = accent.copy(),
            endColor = RgbaColor(accent.red, accent.green, accent.blue, 0f),
        )
        emitter.burst(18)
    }
}
