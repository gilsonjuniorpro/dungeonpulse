package dungeonpulse.ca.repository.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Local run history entry backing high-score leaderboards. */
@Entity(tableName = "run_records")
data class RunRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val levelId: Int,
    val heroId: String,
    val difficultyId: String,
    val victory: Boolean,
    val score: Long,
    val stars: Int,
    val elapsedSeconds: Float,
    val timestampEpochMs: Long,
)
