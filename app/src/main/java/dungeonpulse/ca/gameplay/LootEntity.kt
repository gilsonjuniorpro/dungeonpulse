package dungeonpulse.ca.gameplay

import dungeonpulse.ca.pulse.pool.Pool
import dungeonpulse.ca.pulse.pool.Poolable
import kotlin.math.hypot

/** Collectible item categories dropped by enemies, destructible props, and chests. */
enum class LootKind {
    Credits,
    HealthOrb,
    EnergyOrb,
    VaultKey,
    BossKey,
    Relic,
}

/** Poolable world pickup with optional pop velocity and magnetic attraction. */
class LootEntity : Poolable {
    var active: Boolean = false
    var kind: LootKind = LootKind.Credits
    var amount: Int = 0
    var x: Float = 0f
    var y: Float = 0f
    var ageSeconds: Float = 0f

    fun init(kind: LootKind, amount: Int, x: Float, y: Float) {
        this.active = true
        this.kind = kind
        this.amount = amount
        this.x = x
        this.y = y
        this.ageSeconds = 0f
    }

    override fun reset() {
        active = false
        kind = LootKind.Credits
        amount = 0
        x = 0f
        y = 0f
        ageSeconds = 0f
    }
}

/**
 * Pool-backed loot manager supporting gentle magnetic attraction toward the hero.
 */
class LootPool(
    initialCapacity: Int = 32,
    private val magnetRadius: Float = 110f,
    private val pickupRadius: Float = 24f,
    private val magnetSpeed: Float = 290f,
) {
    private val pool = Pool(factory = { LootEntity() })
    private val live = ArrayList<LootEntity>(initialCapacity)

    init {
        pool.prefill(initialCapacity)
    }

    val activeLoot: List<LootEntity> get() = live
    val createdCount: Int get() = pool.createdCount

    fun spawn(kind: LootKind, amount: Int, x: Float, y: Float): LootEntity {
        val item = pool.obtain()
        item.init(kind, amount, x, y)
        live += item
        return item
    }

    /** Pulls nearby loot toward ([heroX], [heroY]) and notifies [onCollected] on pickup. */
    fun update(
        heroX: Float,
        heroY: Float,
        deltaSeconds: Float,
        onCollected: (LootKind, Int) -> Unit,
    ) {
        val dt = deltaSeconds.coerceAtLeast(0f)
        var i = live.size - 1
        while (i >= 0) {
            val item = live[i]
            item.ageSeconds += dt
            val dx = heroX - item.x
            val dy = heroY - item.y
            val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat()
            if (dist <= pickupRadius) {
                val kind = item.kind
                val amt = item.amount
                live.removeAt(i)
                pool.recycle(item)
                onCollected(kind, amt)
            } else if (dist <= magnetRadius && dist > 0.01f) {
                val step = minOf(dist, magnetSpeed * dt)
                item.x += (dx / dist) * step
                item.y += (dy / dist) * step
            }
            i--
        }
    }

    fun clearAll() {
        for (i in live.size - 1 downTo 0) {
            pool.recycle(live.removeAt(i))
        }
    }
}
