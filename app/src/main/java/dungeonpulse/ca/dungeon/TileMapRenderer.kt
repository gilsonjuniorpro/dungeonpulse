package dungeonpulse.ca.dungeon

import dungeonpulse.ca.match.DungeonArtSheet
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
 * Camera-culled dungeon tile renderer using [DungeonArtSheet] when uploaded on GPU and graceful
 * gothic-tech geometric fallback in headless JVM tests.
 */
class TileMapRenderer(
    private val blueprint: RoomBlueprint,
    private val tileSize: Float = DungeonPlayfield.TILE_SIZE,
    var palette: BiomeTilePalette = BiomeTilePalette(),
    private val isDoorOpen: (column: Int, row: Int) -> Boolean = { _, _ -> true },
    private val art: DungeonArtSheet? = null,
    private val doorStateAt: ((column: Int, row: Int) -> DoorState)? = null,
) : Node() {
    private val white = RgbaColor.white()

    init {
        zIndex = 0
    }

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        val startCol = (camera.minX / tileSize).toInt().coerceAtLeast(0)
        val startRow = (camera.minY / tileSize).toInt().coerceAtLeast(0)
        val endCol = (camera.maxX / tileSize).toInt().coerceAtMost(blueprint.columns - 1)
        val endRow = (camera.maxY / tileSize).toInt().coerceAtMost(blueprint.rows - 1)

        val sheet = art
        val useAtlas = sheet != null && sheet.atlas.gpu?.isReady == true
        if (useAtlas) {
            drawContext.setColor(white)
        }

        for (row in startRow..endRow) {
            for (col in startCol..endCol) {
                val kind = blueprint.tileAt(col, row)
                if (kind == TileKind.Empty) continue
                val x = col * tileSize
                val y = row * tileSize

                if (useAtlas && sheet != null) {
                    val region = when (kind) {
                        TileKind.Floor -> {
                            val hash = (col * 31 + row * 17) and 15
                            when {
                                hash == 0 -> sheet.floorRune
                                ((col + row) and 1) == 0 -> sheet.floorA
                                else -> sheet.floorB
                            }
                        }
                        TileKind.Wall -> sheet.wall
                        TileKind.Torch -> sheet.torchWall
                        TileKind.Pillar -> sheet.pillar
                        TileKind.Pit -> sheet.pit
                        TileKind.Exit -> sheet.exitPortal
                        TileKind.Hazard -> sheet.hazard
                        TileKind.Door -> {
                            val state = doorStateAt?.invoke(col, row)
                                ?: if (isDoorOpen(col, row)) DoorState.Open else DoorState.LockedCombat
                            when (state) {
                                DoorState.Open -> sheet.doorOpen
                                DoorState.LockedCombat -> sheet.doorLockedCombat
                                DoorState.LockedKey -> sheet.doorLockedKey
                            }
                        }
                        TileKind.Empty -> continue
                    }
                    drawContext.drawAtlas(sheet.atlas, region, x, y, tileSize, tileSize)
                    continue
                }

                if (kind == TileKind.Pit) continue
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
