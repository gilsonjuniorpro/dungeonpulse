package dungeonpulse.ca.dungeon

import dungeonpulse.ca.util.DungeonSeed

/**
 * Live destructible dungeon prop (crate or urn) placed in world coordinates.
 */
class DestructibleProp(
    val id: Int,
    val kind: PropKind,
    val worldX: Float,
    val worldY: Float,
) {
    val spec: PropSpec = PropCatalog.spec(kind)

    /** Remaining durability points. */
    var hp: Int = spec.maxHp
        private set

    /** True once broken. */
    val isBroken: Boolean get() = spec.isDestructible && hp <= 0

    /**
     * Applies [damage] to this prop. Returns true only on the exact hit that breaks it.
     */
    fun takeDamage(damage: Int): Boolean {
        if (!spec.isDestructible || isBroken || damage <= 0) return false
        hp = (hp - damage).coerceAtLeast(0)
        return isBroken
    }

    /** Rolls deterministic bonus credits dropped upon destruction (0 if none). */
    fun rollCreditShardDrop(rng: DungeonSeed): Int {
        if (!isBroken) return 0
        return if (rng.chance(spec.creditDropChance)) rng.nextInt(3, 8) else 0
    }
}
