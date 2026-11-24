package dungeonpulse.ca.dungeon

import dungeonpulse.ca.gameplay.CampaignCatalog
import dungeonpulse.ca.gameplay.DailyMutator
import dungeonpulse.ca.model.BiomeKind
import dungeonpulse.ca.pulse.math.RgbaColor

/** Resolved biome visual configuration passed into tile renderer, backdrop, and torch rig. */
data class BiomeRenderPreset(
    val biome: BiomeKind,
    val visualTheme: BiomeVisualTheme,
    val torchRadius: Float,
    val torchTint: RgbaColor,
)

/** Resolves [BiomeRenderPreset] for any campaign level and optional [DailyMutator]. */
object BiomeAtlasPalette {
    private const val DEFAULT_TORCH_RADIUS: Float = 132f

    fun forLevel(levelId: Int, mutator: DailyMutator? = null): BiomeRenderPreset {
        val spec = CampaignCatalog.level(levelId)
        val theme = BiomeThemeCatalog.theme(spec.biome)
        val radiusScale = mutator?.lightRadiusMultiplier ?: 1f
        return BiomeRenderPreset(
            biome = spec.biome,
            visualTheme = theme,
            torchRadius = (DEFAULT_TORCH_RADIUS * radiusScale).coerceIn(64f, 180f),
            torchTint = theme.torchTint.copy(),
        )
    }
}
