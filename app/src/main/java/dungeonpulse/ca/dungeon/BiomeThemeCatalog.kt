package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.BiomeKind
import dungeonpulse.ca.pulse.math.RgbaColor

/** Visual palette and ambient light preset for one [BiomeKind]. */
data class BiomeVisualTheme(
    val biome: BiomeKind,
    val tilePalette: BiomeTilePalette,
    val torchTint: RgbaColor,
    val abyssColor: RgbaColor,
    val runeAccent: RgbaColor,
)

/** Pure catalog of gothic-tech visual themes across all 5 biomes. */
object BiomeThemeCatalog {
    private val themes: Map<BiomeKind, BiomeVisualTheme> = listOf(
        BiomeVisualTheme(
            biome = BiomeKind.Crypt,
            tilePalette = BiomeTilePalette(),
            torchTint = RgbaColor(0.95f, 0.65f, 0.35f, 0.55f),
            abyssColor = RgbaColor(0.039f, 0.055f, 0.075f, 1f),
            runeAccent = RgbaColor(0.220f, 0.910f, 0.839f, 1f),
        ),
        BiomeVisualTheme(
            biome = BiomeKind.Fungal,
            tilePalette = BiomeTilePalette(
                floorPrimary = RgbaColor(0.086f, 0.141f, 0.125f, 1f),
                floorAlternate = RgbaColor(0.102f, 0.165f, 0.145f, 1f),
                wallFace = RgbaColor(0.122f, 0.200f, 0.176f, 1f),
                exitRune = RgbaColor(0.282f, 0.941f, 0.706f, 1f),
            ),
            torchTint = RgbaColor(0.282f, 0.941f, 0.706f, 0.55f),
            abyssColor = RgbaColor(0.035f, 0.075f, 0.062f, 1f),
            runeAccent = RgbaColor(0.282f, 0.941f, 0.706f, 1f),
        ),
        BiomeVisualTheme(
            biome = BiomeKind.Forge,
            tilePalette = BiomeTilePalette(
                floorPrimary = RgbaColor(0.129f, 0.098f, 0.094f, 1f),
                floorAlternate = RgbaColor(0.153f, 0.114f, 0.106f, 1f),
                wallFace = RgbaColor(0.204f, 0.145f, 0.133f, 1f),
                exitRune = RgbaColor(1.000f, 0.478f, 0.220f, 1f),
            ),
            torchTint = RgbaColor(1.000f, 0.478f, 0.220f, 0.60f),
            abyssColor = RgbaColor(0.078f, 0.043f, 0.039f, 1f),
            runeAccent = RgbaColor(1.000f, 0.478f, 0.220f, 1f),
        ),
        BiomeVisualTheme(
            biome = BiomeKind.IceCatacombs,
            tilePalette = BiomeTilePalette(
                floorPrimary = RgbaColor(0.082f, 0.137f, 0.192f, 1f),
                floorAlternate = RgbaColor(0.098f, 0.161f, 0.224f, 1f),
                wallFace = RgbaColor(0.137f, 0.220f, 0.298f, 1f),
                exitRune = RgbaColor(0.478f, 0.843f, 1.000f, 1f),
            ),
            torchTint = RgbaColor(0.478f, 0.843f, 1.000f, 0.55f),
            abyssColor = RgbaColor(0.035f, 0.063f, 0.098f, 1f),
            runeAccent = RgbaColor(0.478f, 0.843f, 1.000f, 1f),
        ),
        BiomeVisualTheme(
            biome = BiomeKind.VoidVault,
            tilePalette = BiomeTilePalette(
                floorPrimary = RgbaColor(0.078f, 0.082f, 0.149f, 1f),
                floorAlternate = RgbaColor(0.098f, 0.102f, 0.176f, 1f),
                wallFace = RgbaColor(0.137f, 0.145f, 0.239f, 1f),
                exitRune = RgbaColor(0.337f, 0.941f, 1.000f, 1f),
            ),
            torchTint = RgbaColor(0.337f, 0.941f, 1.000f, 0.60f),
            abyssColor = RgbaColor(0.039f, 0.039f, 0.078f, 1f),
            runeAccent = RgbaColor(0.337f, 0.941f, 1.000f, 1f),
        ),
    ).associateBy { it.biome }

    fun theme(biome: BiomeKind): BiomeVisualTheme = themes.getValue(biome)
}
