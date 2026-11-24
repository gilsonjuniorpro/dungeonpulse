package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.TileCollider
import dungeonpulse.ca.pulse.path.BooleanGrid
import kotlin.math.hypot

/** Emitted when an Iron Golem finishes its heavy ground slam windup. */
data class GolemSlamEvent(
    val centerX: Float,
    val centerY: Float,
    val radius: Float,
    val damage: Int,
    val knockbackForce: Float,
)

/**
 * AI controller for [dungeonpulse.ca.model.EnemyKind.Golem]: high poise advance and telegraphed AoE slam.
 */
class GolemAi(
    val brain: EnemyAiBrain = EnemyAiBrain(),
    val navigator: PathNavigator = PathNavigator(),
    val slamRadius: Float = 96f,
    private val slamKnockback: Float = 380f,
) {
    /** True while the ground slam telegraph warning ring should be drawn. */
    val isTelegraphing: Boolean get() = brain.phase == EnemyAiPhase.Windup

    /** Advances [enemy] and returns a [GolemSlamEvent] on the impact tick. */
    fun update(
        enemy: EnemyEntity,
        hero: HeroState,
        grid: BooleanGrid,
        collider: TileCollider,
        deltaSeconds: Float,
    ): GolemSlamEvent? {
        val dt = deltaSeconds.coerceAtLeast(0f)
        if (brain.tickTimers(enemy, dt, recoverDuration = 0.60f)) {
            return GolemSlamEvent(
                centerX = enemy.x,
                centerY = enemy.y,
                radius = slamRadius,
                damage = enemy.spec.attackDamage,
                knockbackForce = slamKnockback,
            )
        }
        if (!enemy.isAlive) return null

        val dist = hypot((hero.x - enemy.x).toDouble(), (hero.y - enemy.y).toDouble()).toFloat()
        when (brain.phase) {
            EnemyAiPhase.Idle -> {
                if (AggroLeashRules.shouldAggro(enemy, hero.x, hero.y)) {
                    brain.transitionTo(EnemyAiPhase.Chase)
                }
            }
            EnemyAiPhase.Chase -> {
                if (dist <= enemy.spec.attackRange) {
                    brain.startWindup(enemy)
                } else {
                    val (dx, dy) = navigator.nextDirection(grid, enemy.x, enemy.y, hero.x, hero.y, dt)
                    val res = collider.move(
                        enemy.x,
                        enemy.y,
                        dx * enemy.spec.moveSpeed * dt,
                        dy * enemy.spec.moveSpeed * dt,
                        enemy.spec.radius,
                    )
                    enemy.setPosition(res.x, res.y)
                }
            }
            else -> Unit
        }
        return null
    }
}
