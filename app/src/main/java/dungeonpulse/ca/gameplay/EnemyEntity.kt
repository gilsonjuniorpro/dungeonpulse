package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.pulse.pool.Pool
import dungeonpulse.ca.pulse.pool.Poolable
import dungeonpulse.ca.pulse.world.Node

/**
 * Poolable live enemy instance managed by [EnemyPool].
 */
class EnemyEntity : Poolable {
    var id: Int = 0
    var active: Boolean = false
    var kind: EnemyKind = EnemyKind.Bruiser
    var spec: EnemySpec = EnemyCatalog.spec(EnemyKind.Bruiser)
    var x: Float = 0f
    var y: Float = 0f
    var anchorX: Float = 0f
    var anchorY: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var hp: Int = 0
    var shield: Int = 0
    var attackCooldown: Float = 0f
    var windupRemaining: Float = 0f
    var recoverRemaining: Float = 0f
    var hitFlashRemaining: Float = 0f
    val node: Node = Node()

    /** True while active and above zero HP. */
    val isAlive: Boolean get() = active && hp > 0

    /** Initializes this enemy for a freshly spawned wave slot. */
    fun init(id: Int, kind: EnemyKind, spawnX: Float, spawnY: Float, hpScale: Float = 1f) {
        val base = EnemyCatalog.spec(kind)
        this.id = id
        this.active = true
        this.kind = kind
        this.spec = base
        this.x = spawnX
        this.y = spawnY
        this.anchorX = spawnX
        this.anchorY = spawnY
        this.vx = 0f
        this.vy = 0f
        this.hp = (base.maxHp * hpScale).toInt().coerceAtLeast(1)
        this.shield = (base.maxShield * hpScale).toInt().coerceAtLeast(0)
        this.attackCooldown = 0f
        this.windupRemaining = 0f
        this.recoverRemaining = 0f
        this.hitFlashRemaining = 0f
        this.node.setPosition(spawnX, spawnY)
    }

    /** Updates world coordinates and mirrors them to [node]. */
    fun setPosition(worldX: Float, worldY: Float) {
        x = worldX
        y = worldY
        node.setPosition(worldX, worldY)
    }

    /** Applies [damage] (shield absorbs first). Returns actual total damage dealt. */
    fun takeDamage(damage: Int): Int {
        if (!isAlive || damage <= 0) return 0
        var remaining = damage
        val absorbed = minOf(shield, remaining)
        shield -= absorbed
        remaining -= absorbed
        val hpLost = minOf(hp, remaining)
        hp -= hpLost
        val applied = absorbed + hpLost
        if (applied > 0) {
            hitFlashRemaining = 0.12f
        }
        return applied
    }

    override fun reset() {
        id = 0
        active = false
        kind = EnemyKind.Bruiser
        spec = EnemyCatalog.spec(EnemyKind.Bruiser)
        x = 0f
        y = 0f
        anchorX = 0f
        anchorY = 0f
        vx = 0f
        vy = 0f
        hp = 0
        shield = 0
        attackCooldown = 0f
        windupRemaining = 0f
        recoverRemaining = 0f
        hitFlashRemaining = 0f
        node.setPosition(0f, 0f)
    }
}

/**
 * Pool-backed registry for live enemies inside the current dungeon room.
 */
class EnemyPool(initialCapacity: Int = 24) {
    private val pool = Pool(factory = { EnemyEntity() })
    private val live = ArrayList<EnemyEntity>(initialCapacity)
    private var nextId: Int = 100

    init {
        pool.prefill(initialCapacity)
    }

    val activeEnemies: List<EnemyEntity> get() = live
    val createdCount: Int get() = pool.createdCount
    val idleCount: Int get() = pool.idleCount

    /** Acquires and initializes an [EnemyEntity] of [kind] at ([spawnX], [spawnY]). */
    fun spawn(kind: EnemyKind, spawnX: Float, spawnY: Float, hpScale: Float = 1f): EnemyEntity {
        val enemy = pool.obtain()
        enemy.init(nextId++, kind, spawnX, spawnY, hpScale)
        live += enemy
        return enemy
    }

    /** Recycles [enemy] back into the Pulse pool. */
    fun recycle(enemy: EnemyEntity) {
        if (live.remove(enemy)) {
            pool.recycle(enemy)
        }
    }

    /** Recycles all currently dead enemies, returning the count removed. */
    fun pruneDead(): Int {
        var removed = 0
        var idx = live.size - 1
        while (idx >= 0) {
            if (!live[idx].isAlive) {
                pool.recycle(live.removeAt(idx))
                removed++
            }
            idx--
        }
        return removed
    }

    /** Recycles every active enemy. */
    fun clearAll() {
        for (i in live.size - 1 downTo 0) {
            pool.recycle(live.removeAt(i))
        }
    }
}
