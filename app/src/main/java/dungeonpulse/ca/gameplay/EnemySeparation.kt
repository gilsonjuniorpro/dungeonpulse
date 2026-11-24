package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.TileCollider
import kotlin.math.hypot

/**
 * Soft pairwise separation steering so chasing enemies remain visually distinct silhouettes.
 */
object EnemySeparation {
    /**
     * Pushes overlapping [enemies] apart gently over [deltaSeconds], clamped by [collider].
     */
    fun resolve(
        enemies: List<EnemyEntity>,
        collider: TileCollider,
        deltaSeconds: Float,
        strength: Float = 90f,
    ) {
        val dt = deltaSeconds.coerceAtLeast(0f)
        val count = enemies.size
        if (count < 2) return

        for (i in 0 until count) {
            val a = enemies[i]
            if (!a.isAlive) continue
            var pushX = 0f
            var pushY = 0f
            for (j in 0 until count) {
                if (i == j) continue
                val b = enemies[j]
                if (!b.isAlive) continue
                val minDist = a.spec.radius + b.spec.radius + 4f
                val dx = a.x - b.x
                val dy = a.y - b.y
                val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                if (dist >= minDist) continue
                val nx: Float
                val ny: Float
                if (dist > 0.01f) {
                    nx = dx / dist
                    ny = dy / dist
                } else {
                    nx = if (i < j) -1f else 1f
                    ny = 0f
                }
                val overlapFraction = (minDist - dist) / minDist
                pushX += nx * overlapFraction * strength * dt
                pushY += ny * overlapFraction * strength * dt
            }
            if (pushX != 0f || pushY != 0f) {
                val res = collider.move(a.x, a.y, pushX, pushY, a.spec.radius)
                a.setPosition(res.x, res.y)
            }
        }
    }
}
