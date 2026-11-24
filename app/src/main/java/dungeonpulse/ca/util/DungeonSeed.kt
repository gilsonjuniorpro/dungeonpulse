package dungeonpulse.ca.util

/**
 * Deterministic SplitMix64 PRNG used for dungeon room layouts, enemy spawns, loot tables,
 * and repeatable test fixtures.
 */
class DungeonSeed(initialSeed: Long) {
    private var state: Long = initialSeed

    /** Returns the next unsigned 64-bit pseudo-random value. */
    fun nextLong(): Long {
        state += -0x61c8864680b583ebL
        var z = state
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        return z xor (z ushr 31)
    }

    /** Returns a uniform integer in `0 until bound`. */
    fun nextInt(bound: Int): Int {
        require(bound > 0) { "bound must be positive: $bound" }
        val positive = nextLong() ushr 1
        return (positive % bound.toLong()).toInt()
    }

    /** Returns a uniform integer in [minInclusive]..[maxInclusive]. */
    fun nextInt(minInclusive: Int, maxInclusive: Int): Int {
        require(maxInclusive >= minInclusive) { "Empty range: $minInclusive..$maxInclusive" }
        return minInclusive + nextInt(maxInclusive - minInclusive + 1)
    }

    /** Returns a uniform float in `[0f, 1f)`. */
    fun nextFloat(): Float {
        val bits = (nextLong() ushr 40).toInt()
        return bits / 16777216f
    }

    /** Returns true with probability [probability] clamped to `0f..1f`. */
    fun chance(probability: Float): Boolean {
        if (probability <= 0f) return false
        if (probability >= 1f) return true
        return nextFloat() < probability
    }

    /** Picks one deterministic element from a non-empty [items] list. */
    fun <T> pick(items: List<T>): T {
        require(items.isNotEmpty()) { "Cannot pick from an empty list" }
        return items[nextInt(items.size)]
    }

    /** Derives an independent child generator for a sub-system (e.g. loot vs rooms). */
    fun fork(salt: Long): DungeonSeed = DungeonSeed(nextLong() xor (salt * -0x61c8864680b583ebL))
}
