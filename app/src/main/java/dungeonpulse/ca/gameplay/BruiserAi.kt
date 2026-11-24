package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.TileCollider
import dungeonpulse.ca.pulse.path.BooleanGrid
import kotlin.math.hypot

/**
 * AI controller for [dungeonpulse.ca.model.EnemyKind.Bruiser]: A* chase into short-windup melee strike.
 */
class BruiserAi(
    val brain: EnemyAiBrain = EnemyAiBrain(),
    val navigator: PathNavigator = PathNavigator(),
) {
    /**
     * Advances [enemy] for [deltaSeconds]. Returns melee damage dealt when a strike connects, else 0.
     */
    fun update(
        enemy: EnemyEntity,
        hero: HeroState,
        grid: BooleanGrid,
        collider: TileCollider,
        deltaSeconds: Float,
    ): Int {
        val dt = deltaSeconds.coerceAtLeast(0f)
        if (brain.tickTimers(enemy, dt)) {
            val dist = hypot((hero.x - enemy.x).toDouble(), (hero.y - enemy.y).toDouble()).toFloat()
            return if (dist <= enemy.spec.attackRange + hero.radius) enemy.spec.attackDamage else 0
        }
        if (!enemy.isAlive) return 0

        val distToHero = hypot((hero.x - enemy.x).toDouble(), (hero.y - enemy.y).toDouble()).toFloat()
        when (brain.phase) {
            EnemyAiPhase.Idle -> {
                if (AggroLeashRules.shouldAggro(enemy, hero.x, hero.y)) {
                    brain.transitionTo(EnemyAiPhase.Chase)
                }
            }
            EnemyAiPhase.Chase -> {
                if (AggroLeashRules.shouldLeash(enemy)) {
                    brain.transitionTo(EnemyAiPhase.Leash)
                    return 0
                }
                if (distToHero <= enemy.spec.attackRange) {
                    brain.startWindup(enemy)
                    return 0
                }
                val (dx, dy) = navigator.nextDirection(grid, enemy.x, enemy.y, hero.x, hero.y, dt)
                val step = collider.move(
                    enemy.x,
                    enemy.y,
                    dx * enemy.spec.moveSpeed * dt,
                    dy * enemy.spec.moveSpeed * dt,
                    enemy.spec.radius,
                )
                enemy.setPosition(step.x, step.y)
            }
            EnemyAiPhase.Leash -> {
                if (AggroLeashRules.reachedAnchor(enemy)) {
                    brain.transitionTo(EnemyAiPhase.Idle)
                    return 0
                }
                val (dx, dy) = navigator.nextDirection(grid, enemy.x, enemy.y, enemy.anchorX, enemy.anchorY, dt)
                val step = collider.move(
                    enemy.x,
                    enemy.y,
                    dx * enemy.spec.moveSpeed * dt,
                    dy * enemy.spec.moveSpeed * dt,
                    enemy.spec.radius,
                )
                enemy.setPosition(step.x, step.y)
            }
            else -> Unit
        }
        return 0
    }
}
