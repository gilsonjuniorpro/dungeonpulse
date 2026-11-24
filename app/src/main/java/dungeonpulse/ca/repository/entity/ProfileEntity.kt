package dungeonpulse.ca.repository.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Singleton player profile persisted locally in Room (`id = 1`). */
@Entity(tableName = "player_profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val credits: Int = 0,
    val selectedHeroId: String = "vanguard",
    val vanguardSkinId: String = "vanguard_default",
    val shadowSkinId: String = "shadow_default",
    val arcaneSkinId: String = "arcane_default",
    val selectedDifficultyId: String = "normal",
    val hardInsaneUnlocked: Boolean = false,
)
