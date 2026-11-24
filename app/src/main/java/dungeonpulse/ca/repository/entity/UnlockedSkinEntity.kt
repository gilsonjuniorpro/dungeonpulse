package dungeonpulse.ca.repository.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Persisted record of an unlocked hero skin ID. */
@Entity(tableName = "unlocked_skins")
data class UnlockedSkinEntity(
    @PrimaryKey val skinId: String,
    val unlockedAtEpochMs: Long = 0L,
)
