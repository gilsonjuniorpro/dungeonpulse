package dungeonpulse.ca.dungeon

/** Interactive or decorative dungeon room prop archetypes. */
enum class PropKind {
    Crate,
    IronUrn,
    Brazier,
    Runestone,
    FloorCrack,
    Bones,
}

/** Static rules describing one [PropKind]. */
data class PropSpec(
    val kind: PropKind,
    val isSolid: Boolean,
    val isDestructible: Boolean,
    val maxHp: Int,
    val emitsLight: Boolean,
    val creditDropChance: Float,
)

/** Pure catalog of dungeon room props. */
object PropCatalog {
    private val specs: Map<PropKind, PropSpec> = listOf(
        PropSpec(PropKind.Crate, isSolid = true, isDestructible = true, maxHp = 20, emitsLight = false, creditDropChance = 0.45f),
        PropSpec(PropKind.IronUrn, isSolid = true, isDestructible = true, maxHp = 15, emitsLight = false, creditDropChance = 0.60f),
        PropSpec(PropKind.Brazier, isSolid = true, isDestructible = false, maxHp = 0, emitsLight = true, creditDropChance = 0f),
        PropSpec(PropKind.Runestone, isSolid = true, isDestructible = false, maxHp = 0, emitsLight = true, creditDropChance = 0f),
        PropSpec(PropKind.FloorCrack, isSolid = false, isDestructible = false, maxHp = 0, emitsLight = false, creditDropChance = 0f),
        PropSpec(PropKind.Bones, isSolid = false, isDestructible = false, maxHp = 0, emitsLight = false, creditDropChance = 0f),
    ).associateBy { it.kind }

    /** Returns the [PropSpec] for [kind]. */
    fun spec(kind: PropKind): PropSpec = specs.getValue(kind)

    /** Returns all destructible prop specs. */
    fun destructibles(): List<PropSpec> = specs.values.filter { it.isDestructible }
}
