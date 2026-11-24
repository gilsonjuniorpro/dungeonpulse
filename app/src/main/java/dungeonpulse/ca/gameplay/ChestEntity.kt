package dungeonpulse.ca.gameplay

import dungeonpulse.ca.util.DungeonSeed
import kotlin.math.hypot

/** Visual and reward tier for a dungeon treasure chest. */
enum class ChestTier(val minCredits: Int, val maxCredits: Int, val healAmount: Int) {
    Wooden(minCredits = 18, maxCredits = 30, healAmount = 20),
    Bronze(minCredits = 35, maxCredits = 55, healAmount = 30),
    Runed(minCredits = 65, maxCredits = 95, healAmount = 45),
}

/**
 * Interactive dungeon treasure chest that opens once and emits deterministic [LootDrop] items.
 */
class ChestEntity(
    val id: Int,
    val tier: ChestTier,
    val x: Float,
    val y: Float,
    val containsVaultKey: Boolean = false,
) {
    var isOpened: Boolean = false
        private set

    /** Returns true when ([actorX], [actorY]) is within interaction reach. */
    fun isInReach(actorX: Float, actorY: Float, reach: Float = 44f): Boolean =
        hypot((actorX - x).toDouble(), (actorY - y).toDouble()) <= reach

    /** Opens this chest once and returns its loot payload (empty if already opened). */
    fun open(rng: DungeonSeed): List<LootDrop> {
        if (isOpened) return emptyList()
        isOpened = true
        val drops = ArrayList<LootDrop>()
        drops += LootDrop(LootKind.Credits, rng.nextInt(tier.minCredits, tier.maxCredits))
        drops += LootDrop(LootKind.HealthOrb, tier.healAmount)
        if (containsVaultKey) {
            drops += LootDrop(LootKind.VaultKey, 1)
        }
        return drops
    }
}
