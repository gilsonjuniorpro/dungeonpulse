package dungeonpulse.ca.repository.entity

import androidx.room.Entity

/** Persisted upgrade rank (`0..5`) for one hero + upgrade track. */
@Entity(
    tableName = "hero_upgrades",
    primaryKeys = ["heroId", "upgradeId"],
)
data class UpgradeEntity(
    val heroId: String,
    val upgradeId: String,
    val rank: Int,
)
