package dungeonpulse.ca.match

import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.model.RoomKind

/** High-level live objective shown in the top HUD banner so the player always knows what to do. */
enum class VaultObjective {
    ExploreRooms,
    DefeatRoomEnemies,
    UnlockBossDoor,
    DefeatBoss,
}

/**
 * Immutable snapshot read safely on the Android UI thread by [DungeonHudOverlay].
 */
data class DungeonHudState(
    val heroId: HeroId = HeroId.Vanguard,
    val levelId: Int = 1,
    val hp: Int = 100,
    val maxHp: Int = 100,
    val shield: Int = 0,
    val maxShield: Int = 40,
    val vaultKeys: Int = 0,
    val activeRoomNumber: Int = 1,
    val totalRooms: Int = 7,
    val activeRoomKind: RoomKind = RoomKind.Start,
    val aliveEnemies: Int = 0,
    val clearedRooms: Int = 1,
    val comboCount: Int = 0,
    val peakCombo: Int = 0,
    val damageTaken: Int = 0,
    val objective: VaultObjective = VaultObjective.ExploreRooms,
    val activeToast: HudToast? = null,
    val isPaused: Boolean = false,
    val phase: DungeonRunPhase = DungeonRunPhase.Running,
    val showOnboardingHint: Boolean = true,
) {
    /** Computes 1..3 stars for a victorious run. */
    fun victoryStars(): Int {
        if (phase != DungeonRunPhase.Victory) return 0
        var stars = 1
        if (damageTaken <= maxHp / 2) stars++
        if (clearedRooms >= totalRooms - 1) stars++
        return stars
    }
}
