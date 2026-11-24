package dungeonpulse.ca.viewmodel

import dungeonpulse.ca.gameplay.AchievementCatalog
import dungeonpulse.ca.gameplay.AchievementSpec
import dungeonpulse.ca.repository.DungeonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AchievementItemUi(
    val spec: AchievementSpec,
    val unlocked: Boolean,
)

data class AchievementsUiState(
    val items: List<AchievementItemUi> = emptyList(),
    val unlockedCount: Int = 0,
    val totalCount: Int = AchievementCatalog.all.size,
)

/** State holder backing the Achievements screen. */
class AchievementsStateController(
    private val repository: DungeonRepository,
) {
    private val _state = MutableStateFlow(AchievementsUiState())
    val state: StateFlow<AchievementsUiState> = _state.asStateFlow()

    suspend fun load() {
        val unlocked = repository.getUnlockedAchievements()
        val items = AchievementCatalog.all.map { AchievementItemUi(it, it.id in unlocked) }
        _state.value = AchievementsUiState(
            items = items,
            unlockedCount = items.count { it.unlocked },
            totalCount = items.size,
        )
    }
}
