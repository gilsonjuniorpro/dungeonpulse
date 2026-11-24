package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.TileCollider
import dungeonpulse.ca.pulse.path.BooleanGrid
import kotlin.math.hypot

/**
 * AI controller for [dungeonpulse.ca.model.EnemyKind.Runner]: swift pursuit into a burst lunge.
 */
class RunnerAi(
    val brain: EnemyAiBrain = EnemyAiBrain(),
    val navigator: PathNavigator = PathNavigator(),
    private val lungeTriggerDistance: Float = 135f,
    private val lungeSpeed: Float = 440f,
    private val lungeDuration: Float = 0.22f,
) {
    private var lungeRemaining: Float = 0f
    private var lungeDirX: Float = 1f
    private var lungeDirY: Float = 0f
    private var hitThisLunge: Boolean = false

    val isLunging: Boolean get() = lungeRemaining > 0f

    /** Advances [enemy]. Returns lunge contact damage when connecting, else 0. */
    fun update(
        enemy: EnemyEntity,
        hero: HeroState,
        grid: BooleanGrid,
        collider: TileCollider,
        deltaSeconds: Float,
    ): Int {
        val dt = deltaSeconds.coerceAtLeast(0f)
        if (!enemy.isAlive) {
            lungeRemaining = 0f
            return 0
        }

        if (isLunging) {
            val stepDt = minOf(dt, lungeRemaining)
            lungeRemaining = (lungeRemaining - dt).coerceAtLeast(0f)
            val res = collider.move(
                enemy.x,
                enemy.y,
                lungeDirX * lungeSpeed * stepDt,
                lungeDirY * lungeSpeed * stepDt,
                enemy.spec.radius,
            )
            enemy.setPosition(res.x, res.y)
            val dist = hypot((hero.x - enemy.x).toDouble(), (hero.y - enemy.y).toDouble()).toFloat()
            if (!hitThisLunge && dist <= enemy.spec.radius + hero.radius + 6f) {
                hitThisLunge = true
                return enemy.spec.attackDamage
            }
            if (lungeRemaining <= 0f) {
                enemy.recoverRemaining = 0.55f
                brain.transitionTo(EnemyAiPhase.Recover)
            }
            return 0
        }

        if (brain.tickTimers(enemy, dt, recoverDuration = 0.55f)) {
            val dx = hero.x - enemy.x
            val dy = hero.y - enemy.y
            val mag = hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(0.001f)
            lungeDirX = dx / mag
            lungeDirY = dy / mag
            lungeRemaining = lungeDuration
            hitThisLunge = false
            return 0
        }

        val dist = hypot((hero.x - enemy.x).toDouble(), (hero.y - enemy.y).toDouble()).toFloat()
        when (brain.phase) {
            EnemyAiPhase.Idle -> {
                if (AggroLeashRules.shouldAggro(enemy, hero.x, hero.y)) {
                    brain.transitionTo(EnemyAiPhase.Chase)
                }
            }
            EnemyAiPhase.Chase -> {
                if (dist <= lungeTriggerDistance) {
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
        return 0
    }
}
