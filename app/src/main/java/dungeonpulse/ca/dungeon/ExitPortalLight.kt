package dungeonpulse.ca.dungeon

import dungeonpulse.ca.pulse.light.PointLight
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.world.Node
import kotlin.math.sin

/**
 * Cyan rune-glow [PointLight] placed on a boss room exit portal.
 *
 * Remains dim while the boss is alive, then pulses brightly once unlocked.
 */
class ExitPortalLight(
    worldX: Float,
    worldY: Float,
    private val unlockedRadius: Float = 148f,
) : Node() {
    /** Underlying Pulse additive [PointLight]. */
    val light: PointLight = PointLight(radius = 36f, rings = 6).apply {
        color.set(0.22f, 0.91f, 0.84f, 0.12f)
    }

    /** True once the boss is defeated and the portal is active. */
    var isUnlocked: Boolean = false
        private set

    private var elapsed: Float = 0f

    init {
        zIndex = 22
        setPosition(worldX, worldY)
        this += light
    }

    /** Activates or seals the portal light aura. */
    fun setUnlocked(unlocked: Boolean) {
        isUnlocked = unlocked
        if (!unlocked) {
            light.radius = 36f
            light.color.set(0.22f, 0.91f, 0.84f, 0.12f)
        } else {
            light.radius = unlockedRadius
            light.color.set(0.22f, 0.91f, 0.84f, 0.72f)
        }
    }

    override fun update(deltaSeconds: Float) {
        super.update(deltaSeconds)
        if (!isUnlocked) return
        elapsed += deltaSeconds.coerceAtLeast(0f)
        val pulse = (sin(elapsed * 4.2).toFloat() + 1f) * 0.5f
        light.radius = unlockedRadius + pulse * 18f
        light.color.set(0.22f, 0.91f, 0.84f, 0.58f + pulse * 0.24f)
    }
}
