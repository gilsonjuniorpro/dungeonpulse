package dungeonpulse.ca.gameplay

/** Five permanent hero upgrade tracks purchased with vault credits. */
enum class UpgradeKind(
    val wireId: String,
    val baseCost: Int,
    val costStep: Int,
) {
    Vitality("vitality", baseCost = 60, costStep = 45),
    Power("power", baseCost = 70, costStep = 55),
    Swiftness("swiftness", baseCost = 65, costStep = 45),
    Haste("haste", baseCost = 75, costStep = 55),
    Shield("shield", baseCost = 65, costStep = 50);

    companion object {
        fun fromWireId(id: String): UpgradeKind? =
            entries.firstOrNull { it.wireId.equals(id, ignoreCase = true) }
    }
}

/** Pure upgrade cost and cap catalog. */
object UpgradeCatalog {
    const val MAX_RANK: Int = 5

    /** Returns credit cost to upgrade from [currentRank] to `currentRank + 1`, or null if maxed. */
    fun nextCost(kind: UpgradeKind, currentRank: Int): Int? {
        if (currentRank < 0 || currentRank >= MAX_RANK) return null
        return kind.baseCost + currentRank * kind.costStep
    }
}
