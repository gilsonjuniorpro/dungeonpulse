package dungeonpulse.ca.viewmodel

import dungeonpulse.ca.gameplay.DailyChallengeGenerator
import dungeonpulse.ca.gameplay.DailyChallengeSpec
import dungeonpulse.ca.repository.DungeonRepository
import dungeonpulse.ca.repository.entity.DailyAttemptEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DailyChallengeUiState(
    val todaySpec: DailyChallengeSpec,
    val todayAttempt: DailyAttemptEntity? = null,
    val recentAttempts: List<DailyAttemptEntity> = emptyList(),
)

/** State holder backing the Daily Challenge screen. */
class DailyChallengeStateController(
    private val repository: DungeonRepository,
    dateKey: String,
) {
    private val _state = MutableStateFlow(
        DailyChallengeUiState(todaySpec = DailyChallengeGenerator.forDate(dateKey)),
    )
    val state: StateFlow<DailyChallengeUiState> = _state.asStateFlow()

    suspend fun load() {
        val dateKey = _state.value.todaySpec.dateKey
        _state.value = _state.value.copy(
            todayAttempt = repository.getDailyAttempt(dateKey),
            recentAttempts = repository.recentDailyAttempts(),
        )
    }
}
