package dungeonpulse.ca.model

/** Five gothic-tech dungeon biomes spanning the 15-level campaign. */
enum class BiomeKind(val index: Int) {
    Crypt(0),
    Fungal(1),
    Forge(2),
    IceCatacombs(3),
    VoidVault(4);

    companion object {
        fun fromIndex(index: Int): BiomeKind =
            entries.firstOrNull { it.index == index } ?: Crypt
    }
}
