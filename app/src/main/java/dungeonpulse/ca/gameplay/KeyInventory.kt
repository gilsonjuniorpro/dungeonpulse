package dungeonpulse.ca.gameplay

/** Tracks keys held during an active dungeon floor run. */
class KeyInventory {
    var vaultKeys: Int = 0
        private set

    var hasBossKey: Boolean = false
        private set

    fun addVaultKey(count: Int = 1) {
        if (count > 0) vaultKeys += count
    }

    fun grantBossKey() {
        hasBossKey = true
    }

    fun consumeVaultKey(): Boolean {
        if (vaultKeys <= 0) return false
        vaultKeys--
        return true
    }

    fun consumeBossKey(): Boolean {
        if (!hasBossKey) return false
        hasBossKey = false
        return true
    }
}
