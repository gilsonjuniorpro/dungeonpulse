package dungeonpulse.ca.gameplay

/** Result of attempting to buy an upgrade rank or skin. */
sealed interface PurchaseOutcome {
    data class Success(val remainingCredits: Int, val newRank: Int = 0) : PurchaseOutcome
    data class InsufficientCredits(val required: Int, val available: Int) : PurchaseOutcome
    data object AlreadyMaxedOrOwned : PurchaseOutcome
    data class LockedByStars(val requiredStars: Int, val currentStars: Int) : PurchaseOutcome
}

/** Pure purchase validation logic for the Armory. */
object EconomyManager {
    fun buyUpgrade(credits: Int, kind: UpgradeKind, currentRank: Int): PurchaseOutcome {
        val cost = UpgradeCatalog.nextCost(kind, currentRank) ?: return PurchaseOutcome.AlreadyMaxedOrOwned
        if (credits < cost) return PurchaseOutcome.InsufficientCredits(cost, credits)
        return PurchaseOutcome.Success(remainingCredits = credits - cost, newRank = currentRank + 1)
    }

    fun buySkin(
        credits: Int,
        totalStars: Int,
        skin: HeroSkinSpec,
        alreadyOwned: Boolean,
    ): PurchaseOutcome {
        if (alreadyOwned || skin.isDefault) return PurchaseOutcome.AlreadyMaxedOrOwned
        if (skin.requiredTotalStars > 0 && totalStars < skin.requiredTotalStars) {
            return PurchaseOutcome.LockedByStars(skin.requiredTotalStars, totalStars)
        }
        if (credits < skin.creditCost) {
            return PurchaseOutcome.InsufficientCredits(skin.creditCost, credits)
        }
        return PurchaseOutcome.Success(remainingCredits = credits - skin.creditCost)
    }
}
