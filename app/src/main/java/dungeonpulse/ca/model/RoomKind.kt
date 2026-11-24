package dungeonpulse.ca.model

/**
 * Functional room archetypes forming a dungeon floor graph.
 */
enum class RoomKind(
    val locksOnEntry: Boolean,
    val hasGuaranteedChest: Boolean,
    val hasRestShrine: Boolean,
    val clearScoreBonus: Int,
) {
    Start(locksOnEntry = false, hasGuaranteedChest = false, hasRestShrine = false, clearScoreBonus = 0),
    Combat(locksOnEntry = true, hasGuaranteedChest = false, hasRestShrine = false, clearScoreBonus = 150),
    Treasure(locksOnEntry = false, hasGuaranteedChest = true, hasRestShrine = false, clearScoreBonus = 100),
    Elite(locksOnEntry = true, hasGuaranteedChest = true, hasRestShrine = false, clearScoreBonus = 350),
    Rest(locksOnEntry = false, hasGuaranteedChest = false, hasRestShrine = true, clearScoreBonus = 50),
    Boss(locksOnEntry = true, hasGuaranteedChest = true, hasRestShrine = false, clearScoreBonus = 1000);

    /** True when the room hosts hostile waves that must be defeated to unlock exits. */
    val isHostile: Boolean get() = locksOnEntry
}
