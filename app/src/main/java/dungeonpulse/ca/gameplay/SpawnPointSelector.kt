package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.TileKind
import dungeonpulse.ca.pulse.math.Vector2
import dungeonpulse.ca.util.DungeonSeed
import kotlin.math.hypot

/**
 * Selects valid walkable world spawn positions inside a room while honoring a safe radius around the hero.
 */
object SpawnPointSelector {
    /**
     * Picks up to [count] world spawn points inside [blueprint] offset by ([originWorldX], [originWorldY]).
     */
    fun select(
        blueprint: RoomBlueprint,
        count: Int,
        heroX: Float,
        heroY: Float,
        seed: Long,
        originWorldX: Float = 0f,
        originWorldY: Float = 0f,
        tileSize: Float = DungeonPlayfield.TILE_SIZE,
        heroSafeRadius: Float = 135f,
    ): List<Vector2> {
        if (count <= 0) return emptyList()
        val floorCells = blueprint.findTiles(TileKind.Floor)
        val candidates = floorCells.map { cell ->
            Vector2(
                originWorldX + (cell.column + 0.5f) * tileSize,
                originWorldY + (cell.row + 0.5f) * tileSize,
            )
        }
        val farCandidates = candidates.filter { pt ->
            hypot((pt.x - heroX).toDouble(), (pt.y - heroY).toDouble()) >= heroSafeRadius
        }.ifEmpty { candidates }.toMutableList()

        val rng = DungeonSeed(seed)
        val chosen = ArrayList<Vector2>(count)
        while (chosen.size < count && farCandidates.isNotEmpty()) {
            val idx = rng.nextInt(farCandidates.size)
            chosen += farCandidates.removeAt(idx)
        }
        return chosen
    }
}
