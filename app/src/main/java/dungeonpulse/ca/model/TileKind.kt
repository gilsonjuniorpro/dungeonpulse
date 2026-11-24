package dungeonpulse.ca.model

/**
 * Orthogonal dungeon tile taxonomy mapped directly to TMX GIDs.
 *
 * @property gid TMX global tile ID (0 = empty)
 * @property baseWalkable true when actors may stand on this tile without a door check
 * @property blocksProjectiles true when projectiles stop on impact with this tile
 * @property emitsLight true when this tile hosts a decorative torch or portal light
 */
enum class TileKind(
    val gid: Int,
    val baseWalkable: Boolean,
    val blocksProjectiles: Boolean,
    val emitsLight: Boolean = false,
) {
    Empty(gid = 0, baseWalkable = false, blocksProjectiles = false),
    Floor(gid = 1, baseWalkable = true, blocksProjectiles = false),
    Wall(gid = 2, baseWalkable = false, blocksProjectiles = true),
    Pit(gid = 3, baseWalkable = false, blocksProjectiles = false),
    Door(gid = 4, baseWalkable = true, blocksProjectiles = false),
    Torch(gid = 5, baseWalkable = false, blocksProjectiles = true, emitsLight = true),
    Pillar(gid = 6, baseWalkable = false, blocksProjectiles = true),
    Exit(gid = 7, baseWalkable = true, blocksProjectiles = false, emitsLight = true),
    Hazard(gid = 8, baseWalkable = true, blocksProjectiles = false);

    /** Returns true when an actor may walk onto this tile given [doorsOpen]. */
    fun isWalkable(doorsOpen: Boolean = true): Boolean = when (this) {
        Door -> doorsOpen
        else -> baseWalkable
    }

    /** Returns true when solid collision stops hero/enemy movement. */
    fun isSolid(doorsOpen: Boolean = true): Boolean = !isWalkable(doorsOpen)

    companion object {
        private val byGid: Map<Int, TileKind> = entries.associateBy { it.gid }

        /** Resolves a TMX [gid] to its [TileKind], defaulting unknown GIDs to [Floor]. */
        fun fromGid(gid: Int): TileKind = byGid[gid] ?: if (gid <= 0) Empty else Floor
    }
}
