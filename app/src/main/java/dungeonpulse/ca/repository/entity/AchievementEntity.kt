package dungeonpulse.ca.repository.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Persisted achievement unlock record. */
@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val unlockedAtEpochMs: Long,
)
