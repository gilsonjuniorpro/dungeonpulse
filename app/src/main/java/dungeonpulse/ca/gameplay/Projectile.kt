package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.pulse.pool.Pool
import dungeonpulse.ca.pulse.pool.Poolable
import kotlin.math.floor
import kotlin.math.hypot

/** Faction determining who a [Projectile] damages. */
enum class ProjectileOwner {
    Hero,
    Enemy,
}

/**
 * Reusable projectile entity managed by [ProjectilePool].
 */
class Projectile : Poolable {
    var active: Boolean = false
    var owner: ProjectileOwner = ProjectileOwner.Hero
    var x: Float = 0f
    var y: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var radius: Float = 6f
    var damage: Int = 10
    var knockbackForce: Float = 120f
    var remainingLifetime: Float = 0f
    var remainingPierces: Int = 0
    var homingTurnRate: Float = 0f
    val hitEntityIds: HashSet<Int> = HashSet()

    /** Configures this projectile for launch. */
    fun init(
        owner: ProjectileOwner,
        x: Float,
        y: Float,
        dirX: Float,
        dirY: Float,
        speed: Float,
        damage: Int,
        radius: Float = 6f,
        lifetimeSeconds: Float = 1.6f,
        pierces: Int = 0,
        knockbackForce: Float = 120f,
        homingTurnRate: Float = 0f,
    ) {
        val mag = hypot(dirX.toDouble(), dirY.toDouble()).toFloat().coerceAtLeast(0.0001f)
        this.active = true
        this.owner = owner
        this.x = x
        this.y = y
        this.vx = (dirX / mag) * speed
        this.vy = (dirY / mag) * speed
        this.radius = radius
        this.damage = damage
        this.knockbackForce = knockbackForce
        this.remainingLifetime = lifetimeSeconds
        this.remainingPierces = pierces
        this.homingTurnRate = homingTurnRate
        this.hitEntityIds.clear()
    }

    override fun reset() {
        active = false
        owner = ProjectileOwner.Hero
        x = 0f
        y = 0f
        vx = 0f
        vy = 0f
        radius = 6f
        damage = 10
        knockbackForce = 120f
        remainingLifetime = 0f
        remainingPierces = 0
        homingTurnRate = 0f
        hitEntityIds.clear()
    }
}

/**
 * Pool-backed manager for all active hero and enemy projectiles.
 */
class ProjectilePool(initialCapacity: Int = 32) {
    private val pool = Pool(factory = { Projectile() })
    private val live = ArrayList<Projectile>(initialCapacity)

    init {
        pool.prefill(initialCapacity)
    }

    /** Currently active projectiles. */
    val activeProjectiles: List<Projectile> get() = live

    /** Total instances ever allocated by the underlying Pulse [Pool]. */
    val createdCount: Int get() = pool.createdCount

    /** Idle recycled projectiles ready on the shelf. */
    val idleCount: Int get() = pool.idleCount

    /** Acquires a projectile from the pool, initializes it, and registers it as live. */
    fun spawn(
        owner: ProjectileOwner,
        x: Float,
        y: Float,
        dirX: Float,
        dirY: Float,
        speed: Float,
        damage: Int,
        radius: Float = 6f,
        lifetimeSeconds: Float = 1.6f,
        pierces: Int = 0,
        knockbackForce: Float = 120f,
        homingTurnRate: Float = 0f,
    ): Projectile {
        val shot = pool.obtain()
        shot.init(owner, x, y, dirX, dirY, speed, damage, radius, lifetimeSeconds, pierces, knockbackForce, homingTurnRate)
        live += shot
        return shot
    }

    /** Advances all active projectiles, recycling expired or wall-blocked shots. */
    fun update(
        deltaSeconds: Float,
        blueprint: RoomBlueprint? = null,
        tileSize: Float = DungeonPlayfield.TILE_SIZE,
    ) {
        val dt = deltaSeconds.coerceAtLeast(0f)
        var index = live.size - 1
        while (index >= 0) {
            val shot = live[index]
            shot.remainingLifetime -= dt
            shot.x += shot.vx * dt
            shot.y += shot.vy * dt
            val hitWall = blueprint != null && hitsBlockingTile(shot, blueprint, tileSize)
            if (!shot.active || shot.remainingLifetime <= 0f || hitWall) {
                live.removeAt(index)
                pool.recycle(shot)
            }
            index--
        }
    }

    /** Immediately recycles [shot] if currently live. */
    fun recycle(shot: Projectile) {
        if (live.remove(shot)) {
            pool.recycle(shot)
        }
    }

    /** Recycles all live projectiles (e.g. on room transition or reset). */
    fun clearAll() {
        for (i in live.size - 1 downTo 0) {
            pool.recycle(live.removeAt(i))
        }
    }

    private fun hitsBlockingTile(shot: Projectile, blueprint: RoomBlueprint, tileSize: Float): Boolean {
        val col = floor(shot.x / tileSize).toInt()
        val row = floor(shot.y / tileSize).toInt()
        if (!blueprint.inBounds(col, row)) return true
        return blueprint.tileAt(col, row).blocksProjectiles
    }
}
