package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.dungeon.TileCollider
import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.pulse.path.BooleanGrid
import kotlin.math.hypot

/**
 * AI controller for [dungeonpulse.ca.model.EnemyKind.Cultist]: kiting distance + aimed enemy bolts.
 */
class CultistAi(
    val brain: EnemyAiBrain = EnemyAiBrain(),
    val navigator: PathNavigator = PathNavigator(),
    private val minPreferredDistance: Float = 130f,
    private val boltSpeed: Float = 290f,
) {
    /** Advances [enemy] and spawns a shadow bolt into [projectiles] when its windup completes. */
    fun update(
        enemy: EnemyEntity,
        hero: HeroState,
        blueprint: RoomBlueprint,
        grid: BooleanGrid,
        collider: TileCollider,
        projectiles: ProjectilePool,
        deltaSeconds: Float,
    ): Projectile? {
        val dt = deltaSeconds.coerceAtLeast(0f)
        if (brain.tickTimers(enemy, dt, recoverDuration = 0.35f)) {
            return projectiles.spawn(
                owner = ProjectileOwner.Enemy,
                x = enemy.x,
                y = enemy.y,
                dirX = hero.x - enemy.x,
                dirY = hero.y - enemy.y,
                speed = boltSpeed,
                damage = enemy.spec.attackDamage,
                radius = 6f,
                lifetimeSeconds = 2.0f,
            )
        }
        if (!enemy.isAlive) return null

        val dist = hypot((hero.x - enemy.x).toDouble(), (hero.y - enemy.y).toDouble()).toFloat()
        val hasLos = LineOfSight.hasClearSight(blueprint, enemy.x, enemy.y, hero.x, hero.y, DungeonPlayfield.TILE_SIZE)

        when (brain.phase) {
            EnemyAiPhase.Idle -> {
                if (AggroLeashRules.shouldAggro(enemy, hero.x, hero.y, hasLos)) {
                    brain.transitionTo(EnemyAiPhase.Chase)
                }
            }
            EnemyAiPhase.Chase -> {
                if (dist < minPreferredDistance && dist > 1f) {
                    // Retreat away from hero
                    val awayX = (enemy.x - hero.x) / dist
                    val awayY = (enemy.y - hero.y) / dist
                    val res = collider.move(
                        enemy.x,
                        enemy.y,
                        awayX * enemy.spec.moveSpeed * dt,
                        awayY * enemy.spec.moveSpeed * dt,
                        enemy.spec.radius,
                    )
                    enemy.setPosition(res.x, res.y)
                } else if (dist <= enemy.spec.attackRange && hasLos) {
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
