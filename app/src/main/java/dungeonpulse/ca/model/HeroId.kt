package dungeonpulse.ca.model

/** Playable Dungeon Pulse hero archetypes. */
enum class HeroId(val wireId: String) {
    Vanguard("vanguard"),
    Shadow("shadow"),
    Arcane("arcane");

    companion object {
        /** Resolves a hero [wireId], defaulting to [Vanguard] when unknown. */
        fun fromWireId(wireId: String?): HeroId =
            entries.firstOrNull { it.wireId.equals(wireId?.trim(), ignoreCase = true) } ?: Vanguard
    }
}
