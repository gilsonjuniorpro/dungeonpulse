package dungeonpulse.ca.repository.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Persisted daily challenge result keyed by `YYYY-MM-DD`. */
@Entity(tableName = "daily_attempts")
data class DailyAttemptEntity(
    @PrimaryKey val dateKey: String,
    val completed: Boolean,
    val bestScore: Long,
    val heroId: String,
)
