package dungeonpulse.ca.viewmodel

import dungeonpulse.ca.gameplay.HeroSkinCatalog
import dungeonpulse.ca.gameplay.HeroSkinSpec
import dungeonpulse.ca.gameplay.HeroSpec
import dungeonpulse.ca.gameplay.HeroStatsCalculator
import dungeonpulse.ca.gameplay.PurchaseOutcome
import dungeonpulse.ca.gameplay.UpgradeKind
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.repository.DungeonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ArmoryUiState(
    val credits: Int = 0,
    val totalStars: Int = 0,
    val selectedHero: HeroId = HeroId.Vanguard,
    val upgradeRanks: Map<UpgradeKind, Int> = emptyMap(),
    val effectiveSpec: HeroSpec = HeroStatsCalculator.effectiveSpec(HeroId.Vanguard, emptyMap()),
    val skins: List<HeroSkinSpec> = HeroSkinCatalog.forHero(HeroId.Vanguard),
    val unlockedSkinIds: Set<String> = emptySet(),
    val equippedSkinId: String = "vanguard_default",
    val lastOutcome: PurchaseOutcome? = null,
)

/** State holder backing the Armory (Upgrades & Skins) Compose screen. */
class ArmoryStateController(
    private val repository: DungeonRepository,
) {
    private val _state = MutableStateFlow(ArmoryUiState())
    val state: StateFlow<ArmoryUiState> = _state.asStateFlow()

    suspend fun load(heroId: HeroId? = null) {
        val profile = repository.getProfile()
        val activeHero = heroId ?: HeroId.fromWireId(profile.selectedHeroId)
        val ranks = repository.getUpgradeRanks(activeHero)
        val equipped = when (activeHero) {
            HeroId.Vanguard -> profile.vanguardSkinId
            HeroId.Shadow -> profile.shadowSkinId
            HeroId.Arcane -> profile.arcaneSkinId
        }
        _state.value = ArmoryUiState(
            credits = profile.credits,
            totalStars = repository.totalStars(),
            selectedHero = activeHero,
            upgradeRanks = ranks,
            effectiveSpec = HeroStatsCalculator.effectiveSpec(activeHero, ranks),
            skins = HeroSkinCatalog.forHero(activeHero),
            unlockedSkinIds = repository.getUnlockedSkinIds(),
            equippedSkinId = equipped,
        )
    }

    suspend fun selectHero(heroId: HeroId) {
        repository.selectHero(heroId)
        load(heroId)
    }

    suspend fun buyUpgrade(kind: UpgradeKind): PurchaseOutcome {
        val hero = _state.value.selectedHero
        val outcome = repository.purchaseUpgrade(hero, kind)
        load(hero)
        _state.value = _state.value.copy(lastOutcome = outcome)
        return outcome
    }

    suspend fun buyOrEquipSkin(skinId: String): PurchaseOutcome {
        val hero = _state.value.selectedHero
        val outcome = repository.purchaseOrEquipSkin(skinId)
        load(hero)
        _state.value = _state.value.copy(lastOutcome = outcome)
        return outcome
    }
}
