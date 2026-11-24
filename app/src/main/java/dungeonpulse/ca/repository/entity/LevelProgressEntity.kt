package dungeonpulse.ca.repository.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Persisted progression state for one campaign vault (`levelId = 1..15`). */
@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelId: Int,
    val unlocked: Boolean = false,
    val cleared: Boolean = false,
    val bestStars: Int = 0,
    val bestScore: Long = 0L,
    val bestTimeSeconds: Float = 0f,
)
