package dungeonpulse.ca.gameplay

import kotlin.math.hypot

/**
 * Pure aggro and leash evaluation for enemy AI controllers.
 */
object AggroLeashRules {
    /** Returns true when the hero at ([heroX], [heroY]) enters [enemy]'s aggro radius. */
    fun shouldAggro(enemy: EnemyEntity, heroX: Float, heroY: Float, hasLineOfSight: Boolean = true): Boolean {
        if (!enemy.isAlive || !hasLineOfSight) return false
        val dist = hypot((heroX - enemy.x).toDouble(), (heroY - enemy.y).toDouble()).toFloat()
        return dist <= enemy.spec.aggroRadius
    }

    /** Returns true when [enemy] has strayed beyond [EnemySpec.leashRadius] from its spawn anchor. */
    fun shouldLeash(enemy: EnemyEntity): Boolean {
        val distFromAnchor = hypot(
            (enemy.x - enemy.anchorX).toDouble(),
            (enemy.y - enemy.anchorY).toDouble(),
        ).toFloat()
        return distFromAnchor > enemy.spec.leashRadius
    }

    /** Returns true when a leashing enemy has returned close enough to its spawn anchor to idle. */
    fun reachedAnchor(enemy: EnemyEntity, tolerance: Float = 18f): Boolean {
        val dist = hypot(
            (enemy.x - enemy.anchorX).toDouble(),
            (enemy.y - enemy.anchorY).toDouble(),
        ).toFloat()
        return dist <= tolerance
    }
}
