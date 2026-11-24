package dungeonpulse.ca.viewmodel

import dungeonpulse.ca.gameplay.CampaignCatalog
import dungeonpulse.ca.model.BiomeKind
import dungeonpulse.ca.model.DifficultyMode
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.model.LevelSpec
import dungeonpulse.ca.repository.DungeonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LevelNodeUi(
    val spec: LevelSpec,
    val unlocked: Boolean,
    val cleared: Boolean,
    val bestStars: Int,
    val bestScore: Long,
)

data class LevelSelectUiState(
    val selectedBiome: BiomeKind = BiomeKind.Crypt,
    val selectedHero: HeroId = HeroId.Vanguard,
    val selectedDifficulty: DifficultyMode = DifficultyMode.Normal,
    val hardInsaneUnlocked: Boolean = false,
    val totalStars: Int = 0,
    val maxStars: Int = CampaignCatalog.TOTAL_LEVELS * 3,
    val credits: Int = 0,
    val levels: List<LevelNodeUi> = emptyList(),
)

/** State holder backing the 5-biome / 15-level campaign selection screen. */
class LevelSelectStateController(
    private val repository: DungeonRepository,
) {
    private val _state = MutableStateFlow(LevelSelectUiState())
    val state: StateFlow<LevelSelectUiState> = _state.asStateFlow()

    suspend fun load(biome: BiomeKind? = null) {
        val profile = repository.getProfile()
        val progressById = repository.getAllLevels().associateBy { it.levelId }
        val nodes = CampaignCatalog.levels.map { spec ->
            val p = progressById[spec.id]
            LevelNodeUi(
                spec = spec,
                unlocked = p?.unlocked ?: (spec.id == 1),
                cleared = p?.cleared ?: false,
                bestStars = p?.bestStars ?: 0,
                bestScore = p?.bestScore ?: 0L,
            )
        }
        _state.value = LevelSelectUiState(
            selectedBiome = biome ?: _state.value.selectedBiome,
            selectedHero = HeroId.fromWireId(profile.selectedHeroId),
            selectedDifficulty = DifficultyMode.fromWireId(profile.selectedDifficultyId),
            hardInsaneUnlocked = profile.hardInsaneUnlocked,
            totalStars = nodes.sumOf { it.bestStars },
            credits = profile.credits,
            levels = nodes,
        )
    }

    fun selectBiome(biome: BiomeKind) {
        _state.value = _state.value.copy(selectedBiome = biome)
    }

    suspend fun selectDifficulty(mode: DifficultyMode): Boolean {
        val ok = repository.selectDifficulty(mode)
        if (ok) {
            _state.value = _state.value.copy(selectedDifficulty = mode)
        }
        return ok
    }
}
