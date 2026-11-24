package dungeonpulse.ca.dungeon

import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.TileKind
import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node

/** Gothic-tech fallback tile palette for [TileMapRenderer]. */
data class BiomeTilePalette(
    val floorPrimary: RgbaColor = RgbaColor(0.090f, 0.125f, 0.165f, 1f),
    val floorAlternate: RgbaColor = RgbaColor(0.105f, 0.145f, 0.188f, 1f),
    val wallFace: RgbaColor = RgbaColor(0.141f, 0.192f, 0.251f, 1f),
    val wallBevel: RgbaColor = RgbaColor(0.231f, 0.294f, 0.369f, 1f),
    val pillar: RgbaColor = RgbaColor(0.200f, 0.255f, 0.320f, 1f),
    val doorOpen: RgbaColor = RgbaColor(0.120f, 0.220f, 0.230f, 1f),
    val doorLocked: RgbaColor = RgbaColor(0.725f, 0.545f, 0.298f, 1f),
    val exitRune: RgbaColor = RgbaColor(0.220f, 0.910f, 0.839f, 1f),
    val hazard: RgbaColor = RgbaColor(0.550f, 0.180f, 0.240f, 0.9f),
)

/**
 * Camera-culled procedural tile renderer used before raster atlases load and in headless tests.
 */
class TileMapRenderer(
    private val blueprint: RoomBlueprint,
    private val tileSize: Float = DungeonPlayfield.TILE_SIZE,
    var palette: BiomeTilePalette = BiomeTilePalette(),
    private val isDoorOpen: (column: Int, row: Int) -> Boolean = { _, _ -> true },
) : Node() {
    init {
        zIndex = 0
    }

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        val startCol = (camera.minX / tileSize).toInt().coerceAtLeast(0)
        val startRow = (camera.minY / tileSize).toInt().coerceAtLeast(0)
        val endCol = (camera.maxX / tileSize).toInt().coerceAtMost(blueprint.columns - 1)
        val endRow = (camera.maxY / tileSize).toInt().coerceAtMost(blueprint.rows - 1)

        for (row in startRow..endRow) {
            for (col in startCol..endCol) {
                val kind = blueprint.tileAt(col, row)
                if (kind == TileKind.Empty || kind == TileKind.Pit) continue
                val x = col * tileSize
                val y = row * tileSize
                when (kind) {
                    TileKind.Floor -> {
                        val checker = ((col + row) and 1) == 0
                        drawContext.setColor(if (checker) palette.floorPrimary else palette.floorAlternate)
                        drawContext.fillRectangle(x, y, tileSize, tileSize)
                    }
                    TileKind.Wall, TileKind.Torch -> {
                        drawContext.setColor(palette.wallFace)
                        drawContext.fillRectangle(x, y, tileSize, tileSize)
                        drawContext.setColor(palette.wallBevel)
                        drawContext.fillRectangle(x, y, tileSize, 6f)
                    }
                    TileKind.Pillar -> {
                        drawContext.setColor(palette.floorPrimary)
                        drawContext.fillRectangle(x, y, tileSize, tileSize)
                        drawContext.setColor(palette.pillar)
                        drawContext.fillRectangle(x + 6f, y + 6f, tileSize - 12f, tileSize - 12f)
                    }
                    TileKind.Door -> {
                        drawContext.setColor(if (isDoorOpen(col, row)) palette.doorOpen else palette.doorLocked)
                        drawContext.fillRectangle(x, y, tileSize, tileSize)
                    }
                    TileKind.Exit -> {
                        drawContext.setColor(palette.floorPrimary)
                        drawContext.fillRectangle(x, y, tileSize, tileSize)
                        drawContext.setColor(palette.exitRune)
                        drawContext.fillCircle(x + tileSize * 0.5f, y + tileSize * 0.5f, tileSize * 0.34f)
                    }
                    TileKind.Hazard -> {
                        drawContext.setColor(palette.hazard)
                        drawContext.fillRectangle(x, y, tileSize, tileSize)
                    }
                    TileKind.Empty, TileKind.Pit -> Unit
                }
            }
        }
    }
}
