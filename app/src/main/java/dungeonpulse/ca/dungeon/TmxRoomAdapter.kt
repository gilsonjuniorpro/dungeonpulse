package dungeonpulse.ca.dungeon

import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.TileKind
import dungeonpulse.ca.pulse.gfx.TextureAtlas
import dungeonpulse.ca.pulse.gfx.TextureRegion
import dungeonpulse.ca.pulse.tile.TileMap
import dungeonpulse.ca.pulse.tile.TmxLoader
import dungeonpulse.ca.pulse.tile.TmxMap
import java.io.InputStream

/**
 * Bridges Pulse [TmxLoader] maps with Dungeon Pulse [RoomBlueprint] simulation grids and [TileMap] nodes.
 */
object TmxRoomAdapter {
    /** Parses TMX XML text into a [RoomBlueprint] using the first tile layer. */
    fun fromXml(xml: String): RoomBlueprint = fromTmxMap(TmxLoader.parse(xml))

    /** Parses a TMX XML stream into a [RoomBlueprint] using the first tile layer. */
    fun fromStream(stream: InputStream): RoomBlueprint = fromTmxMap(TmxLoader.parse(stream))

    /** Converts a parsed [TmxMap] into a [RoomBlueprint]. */
    fun fromTmxMap(tmx: TmxMap): RoomBlueprint {
        require(tmx.layers.isNotEmpty()) { "TMX map must declare at least one tile layer" }
        val layer = tmx.layers.first()
        val tiles = Array(layer.columns * layer.rows) { index ->
            val col = index % layer.columns
            val row = index / layer.columns
            TileKind.fromGid(layer.gid(col, row))
        }
        return RoomBlueprint(layer.columns, layer.rows, tiles)
    }

    /**
     * Builds a Pulse [TileMap] from a [RoomBlueprint].
     *
     * When [atlas] is null, fallback [TextureRegion] entries allow Pulse `TileMap` to draw
     * solid geometry in headless JVM tests and early graybox builds.
     */
    fun toTileMap(
        blueprint: RoomBlueprint,
        tileSize: Float = DungeonPlayfield.TILE_SIZE,
        tileset: Map<Int, TextureRegion> = defaultFallbackTileset(tileSize.toInt()),
        atlas: TextureAtlas? = null,
    ): TileMap = TileMap(
        tileWidth = tileSize,
        tileHeight = tileSize,
        layers = listOf(blueprint.toTileLayer("ground")),
        tileset = tileset,
        atlas = atlas,
    )

    /** Builds a synthetic tileset mapping every non-empty [TileKind] GID to a placeholder region. */
    fun defaultFallbackTileset(tileSizePx: Int = 48): Map<Int, TextureRegion> {
        val map = LinkedHashMap<Int, TextureRegion>()
        for (kind in TileKind.entries) {
            if (kind.gid == 0) continue
            map[kind.gid] = TextureRegion(
                x = (kind.gid - 1) * tileSizePx,
                y = 0,
                width = tileSizePx,
                height = tileSizePx,
                u0 = 0f,
                v0 = 0f,
                u1 = 1f,
                v1 = 1f,
                atlas = null,
            )
        }
        return map
    }
}
