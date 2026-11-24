package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.TileKind
import dungeonpulse.ca.pulse.path.BooleanGrid
import dungeonpulse.ca.pulse.path.GridCell
import dungeonpulse.ca.pulse.tile.TileLayer

/**
 * Immutable orthogonal tile grid describing one dungeon room or stitched floor.
 *
 * @property columns width in tiles
 * @property rows height in tiles
 * @property tiles row-major array of length `columns * rows`
 */
class RoomBlueprint(
    val columns: Int,
    val rows: Int,
    private val tiles: Array<TileKind>,
) {
    init {
        require(columns > 0 && rows > 0) { "Room dimensions must be positive: ${columns}x$rows" }
        require(tiles.size == columns * rows) {
            "Expected ${columns * rows} tiles, got ${tiles.size}"
        }
    }

    /** Returns the [TileKind] at ([column], [row]), or [TileKind.Empty] when out of bounds. */
    fun tileAt(column: Int, row: Int): TileKind {
        if (column !in 0 until columns || row !in 0 until rows) return TileKind.Empty
        return tiles[row * columns + column]
    }

    /** Returns true when ([column], [row]) is inside the grid bounds. */
    fun inBounds(column: Int, row: Int): Boolean =
        column in 0 until columns && row in 0 until rows

    /** Exports a Pulse [TileLayer] populated with each tile's TMX GID. */
    fun toTileLayer(name: String = "ground"): TileLayer = TileLayer(
        name = name,
        columns = columns,
        rows = rows,
        gids = IntArray(tiles.size) { index -> tiles[index].gid },
    )

    /** Exports a Pulse [BooleanGrid] usable directly by [dungeonpulse.ca.pulse.path.AStar]. */
    fun toBooleanGrid(doorsOpen: Boolean = true): BooleanGrid {
        val walkable = BooleanArray(tiles.size) { index -> tiles[index].isWalkable(doorsOpen) }
        return BooleanGrid(columns, rows, walkable)
    }

    /** Returns all [GridCell] coordinates matching [kind]. */
    fun findTiles(kind: TileKind): List<GridCell> {
        val result = ArrayList<GridCell>()
        for (row in 0 until rows) {
            for (column in 0 until columns) {
                if (tileAt(column, row) == kind) {
                    result += GridCell(column, row)
                }
            }
        }
        return result
    }

    /** Returns a copy of this blueprint with updated tiles from [mutations]. */
    fun withTiles(mutations: Map<GridCell, TileKind>): RoomBlueprint {
        val next = tiles.copyOf()
        for ((cell, kind) in mutations) {
            if (inBounds(cell.column, cell.row)) {
                next[cell.row * columns + cell.column] = kind
            }
        }
        return RoomBlueprint(columns, rows, next)
    }

    companion object {
        /**
         * Builds a standard walled room with corner torches and optional symmetric pillars.
         */
        fun walledRoom(
            columns: Int = 15,
            rows: Int = 9,
            pillars: Boolean = false,
        ): RoomBlueprint {
            require(columns >= 5 && rows >= 5) { "Walled room must be at least 5x5" }
            val tiles = Array(columns * rows) { index ->
                val c = index % columns
                val r = index / columns
                val isBorder = c == 0 || r == 0 || c == columns - 1 || r == rows - 1
                when {
                    isBorder -> TileKind.Wall
                    else -> TileKind.Floor
                }
            }
            // Place wall torches near the four corners for warm gothic lighting.
            fun set(c: Int, r: Int, kind: TileKind) {
                tiles[r * columns + c] = kind
            }
            set(2, 0, TileKind.Torch)
            set(columns - 3, 0, TileKind.Torch)
            set(2, rows - 1, TileKind.Torch)
            set(columns - 3, rows - 1, TileKind.Torch)

            if (pillars && columns >= 9 && rows >= 7) {
                set(3, 2, TileKind.Pillar)
                set(columns - 4, 2, TileKind.Pillar)
                set(3, rows - 3, TileKind.Pillar)
                set(columns - 4, rows - 3, TileKind.Pillar)
            }
            return RoomBlueprint(columns, rows, tiles)
        }
    }
}
