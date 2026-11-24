package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.dungeon.TileCollider
import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.pulse.light.PointLight
import dungeonpulse.ca.pulse.path.BooleanGrid
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Elite AI controller for [dungeonpulse.ca.model.EnemyKind.Warden]:
 * shielded aura, Pulse [PointLight] telegraph flare, and 3-bolt spread volley.
 */
class WardenAi(
    val brain: EnemyAiBrain = EnemyAiBrain(),
    val navigator: PathNavigator = PathNavigator(),
    private val spreadDegrees: Float = 18f,
    private val boltSpeed: Float = 320f,
) {
    /** Additive [PointLight] telegraphing elite presence and attack windup. */
    val telegraphLight: PointLight = PointLight(radius = 78f, rings = 5).apply {
        color.set(0.22f, 0.91f, 0.84f, 0.35f)
    }

    /** Advances [enemy], updates [telegraphLight], and returns any spawned fan projectiles. */
    fun update(
        enemy: EnemyEntity,
        hero: HeroState,
        blueprint: RoomBlueprint,
        grid: BooleanGrid,
        collider: TileCollider,
        projectiles: ProjectilePool,
        deltaSeconds: Float,
    ): List<Projectile> {
        val dt = deltaSeconds.coerceAtLeast(0f)
        telegraphLight.setPosition(enemy.x, enemy.y)

        if (brain.tickTimers(enemy, dt, recoverDuration = 0.45f)) {
            return fireTripleFan(enemy, hero, projectiles)
        }
        if (!enemy.isAlive) {
            telegraphLight.color.set(0f, 0f, 0f, 0f)
            return emptyList()
        }

        // Flare crimson during attack windup; calm cyan rune aura otherwise.
        if (brain.phase == EnemyAiPhase.Windup) {
            val alpha = 0.45f + brain.windupProgress * 0.45f
            telegraphLight.radius = 86f + brain.windupProgress * 34f
            telegraphLight.color.set(0.88f, 0.31f, 0.37f, alpha)
        } else {
            telegraphLight.radius = 78f
            telegraphLight.color.set(0.22f, 0.91f, 0.84f, 0.32f)
        }

        val dist = hypot((hero.x - enemy.x).toDouble(), (hero.y - enemy.y).toDouble()).toFloat()
        val hasLos = LineOfSight.hasClearSight(blueprint, enemy.x, enemy.y, hero.x, hero.y, DungeonPlayfield.TILE_SIZE)

        when (brain.phase) {
            EnemyAiPhase.Idle -> {
                if (AggroLeashRules.shouldAggro(enemy, hero.x, hero.y, hasLos)) {
                    brain.transitionTo(EnemyAiPhase.Chase)
                }
            }
            EnemyAiPhase.Chase -> {
                if (dist <= enemy.spec.attackRange && hasLos) {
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
        return emptyList()
    }

    private fun fireTripleFan(
        enemy: EnemyEntity,
        hero: HeroState,
        projectiles: ProjectilePool,
    ): List<Projectile> {
        val baseAngle = atan2((hero.y - enemy.y).toDouble(), (hero.x - enemy.x).toDouble())
        val spreadRad = Math.toRadians(spreadDegrees.toDouble())
        val angles = doubleArrayOf(baseAngle - spreadRad, baseAngle, baseAngle + spreadRad)
        return angles.map { ang ->
            projectiles.spawn(
                owner = ProjectileOwner.Enemy,
                x = enemy.x,
                y = enemy.y,
                dirX = cos(ang).toFloat(),
                dirY = sin(ang).toFloat(),
                speed = boltSpeed,
                damage = enemy.spec.attackDamage,
                radius = 7f,
                lifetimeSeconds = 2.0f,
            )
        }
    }
}
